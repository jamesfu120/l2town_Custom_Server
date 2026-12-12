/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.clientpackets;

import java.util.Set;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.IllegalActionPunishmentType;
import org.l2jmobius.gameserver.entity.actor.instance.Fisherman;
import org.l2jmobius.gameserver.entity.actor.instance.Folk;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.PunishmentManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerSkillLearn;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.AcquireSkillType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExStorageMaxCount;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Handles the request from a client to acquire a new skill.<br>
 * This packet processes the logic for learning skills based on various requirements.<br>
 * It validates player eligibility and updates the {@code SkillHolder} accordingly.
 * @author Zoey76
 */
public class RequestAcquireSkill extends ClientPacket
{
	private int _id;
	private int _level;
	private AcquireSkillType _skillType;
	
	@Override
	protected void readImpl()
	{
		_id = readInt();
		_level = readInt();
		_skillType = AcquireSkillType.getAcquireSkillType(readInt());
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_level < 1) || (_level > 1000) || (_id < 1))
		{
			PunishmentManager.handleIllegalPlayerAction(player, "Wrong Packet Data in Aquired Skill", GeneralConfig.DEFAULT_PUNISH);
			PacketLogger.warning("Recived Wrong Packet Data in Aquired Skill - id: " + _id + " level: " + _level + " for " + player);
			return;
		}
		
		final Npc trainer = player.getLastFolkNPC();
		if ((trainer == null) || !trainer.isNpc() || (!trainer.canInteract(player) && !player.isGM()))
		{
			return;
		}
		
		final Skill skill = SkillData.getInstance().getSkill(_id, _level);
		if (skill == null)
		{
			PacketLogger.warning(RequestAcquireSkill.class.getSimpleName() + ": " + player + " is trying to learn a null skill Id: " + _id + " level: " + _level + "!");
			return;
		}
		
		final SkillLearn s = SkillTreeData.getInstance().getSkillLearn(_skillType, _id, _level, player);
		if (s == null)
		{
			return;
		}
		
		switch (_skillType)
		{
			case CLASS:
			{
				if (checkPlayerSkill(player, trainer, s))
				{
					giveSkill(player, trainer, skill);
				}
				break;
			}
			case FISHING:
			{
				if (checkPlayerSkill(player, trainer, s))
				{
					giveSkill(player, trainer, skill);
				}
				break;
			}
			
			// case PLEDGE:
			// {
			// if (!player.isClanLeader())
			// {
			// return;
			// }
			//
			// final Clan clan = player.getClan();
			// final int repCost = s.getLevelUpSp();
			// if (clan.getReputationScore() >= repCost)
			// {
			// clan.takeReputationScore(repCost);
			// player.sendMessage(repCost + " points have been deducted from the clan's reputation score.");
			// clan.addNewSkill(skill);
			//
			// clan.broadcastToOnlineMembers(new PledgeSkillList(clan));
			// // player.sendPacket(new AcquireSkillDone());
			// VillageMaster.showPledgeSkillList(player);
			// }
			// else
			// {
			// player.sendMessage("The attempt to acquire the skill has failed because of an insufficient Clan Reputation Score.");
			// VillageMaster.showPledgeSkillList(player);
			// }
			// break;
			// }
			default:
			{
				PacketLogger.warning("Recived Wrong Packet Data in Aquired Skill, unknown skill type:" + _skillType);
				break;
			}
		}
	}
	
	/**
	 * Validates if a {@code Player} meets all requirements to learn a specific skill.<br>
	 * This method checks the player level, dual class level, SP, prerequisites, and required items.<br>
	 * It also handles the consumption of items and SP upon successful validation.
	 * @param player The {@code Player} attempting to learn the skill.
	 * @param trainer The {@code Npc} providing the training service.
	 * @param skillLearn The {@code SkillLearn} data object containing requirements for the skill.
	 * @return {@code true} if all requirements are met and the skill can be learned, otherwise {@code false}.
	 */
	private boolean checkPlayerSkill(Player player, Npc trainer, SkillLearn skillLearn)
	{
		if ((skillLearn != null) && (skillLearn.getSkillId() == _id) && (skillLearn.getSkillLevel() == _level))
		{
			// Hack check.
			final int playerLevel = player.getLevel();
			final int skillGetLevel = skillLearn.getGetLevel();
			if (skillGetLevel > playerLevel)
			{
				player.sendMessage("You do not meet the skill level requirements.");
				PunishmentManager.handleIllegalPlayerAction(player, player + ", level " + playerLevel + " is requesting skill Id: " + _id + " level " + _level + " without having minimum required level, " + skillGetLevel + "!", IllegalActionPunishmentType.NONE);
				return false;
			}
			
			// First it checks that the skill require SP and the player has enough SP to learn it.
			final int levelUpSp = skillLearn.getCalculatedLevelUpSp(player.getPlayerClass(), player.getLearningClass());
			final long playerSp = player.getSp();
			if ((levelUpSp > 0) && (levelUpSp > playerSp))
			{
				player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_SP_TO_LEARN_SKILLS);
				showSkillList(trainer, player);
				return false;
			}
			
			// Check for required skills.
			final Set<SkillHolder> preReqSkills = skillLearn.getPreReqSkills();
			if (!preReqSkills.isEmpty())
			{
				for (SkillHolder skill : preReqSkills)
				{
					if (player.getSkillLevel(skill.getSkillId()) < skill.getSkillLevel())
					{
						player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ITEMS_TO_LEARN_SKILLS);
						return false;
					}
				}
			}
			
			// Check for required items.
			final Set<ItemHolder> requiredItems = skillLearn.getRequiredItems();
			if (!requiredItems.isEmpty())
			{
				// Then checks that the player has all the items.
				long reqItemCount = 0;
				for (ItemHolder item : requiredItems)
				{
					reqItemCount = player.getInventory().getInventoryItemCount(item.getId(), -1);
					if (reqItemCount < item.getCount())
					{
						// Player doesn't have required item.
						player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ITEMS_TO_LEARN_SKILLS);
						showSkillList(trainer, player);
						return false;
					}
				}
				
				// If the player has all required items, they are consumed.
				for (ItemHolder itemIdCount : requiredItems)
				{
					if (!player.destroyItemByItemId(ItemProcessType.FEE, itemIdCount.getId(), itemIdCount.getCount(), trainer, true))
					{
						PunishmentManager.handleIllegalPlayerAction(player, "Somehow " + player + ", level " + playerLevel + " lose required item Id: " + itemIdCount.getId() + " to learn skill while learning skill Id: " + _id + " level " + _level + "!", IllegalActionPunishmentType.NONE);
					}
				}
			}
			
			// If the player has SP and all required items then consume SP.
			if (levelUpSp > 0)
			{
				player.setSp(playerSp - levelUpSp);
				player.updateUserInfo();
			}
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Grants a specific skill to a {@code Player}.<br>
	 * This method handles the logic for teaching a skill via an {@code Npc} trainer.<br>
	 * It automatically stores the skill in the player's data.
	 * @param player The {@code Player} who will receive the new skill.
	 * @param trainer The {@code Npc} acting as the skill instructor.
	 * @param skill The {@code Skill} object to be granted.
	 */
	private void giveSkill(Player player, Npc trainer, Skill skill)
	{
		// Send message.
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S1);
		sm.addSkillName(skill);
		player.sendPacket(sm);
		
		// player.sendPacket(new AcquireSkillDone());
		player.addSkill(skill, true);
		player.sendSkillList();
		
		player.updateShortcuts(_id, _level);
		showSkillList(trainer, player);
		
		// If skill is expand type then sends packet:
		if ((_id >= 1368) && (_id <= 1372))
		{
			player.sendPacket(new ExStorageMaxCount(player));
		}
		
		// Notify scripts of the skill learn.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_SKILL_LEARN, trainer))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerSkillLearn(trainer, player, skill, _skillType), trainer);
		}
	}
	
	/**
	 * Displays the appropriate skill list to the player based on the trainer type.<br>
	 * This method checks the {@code _skillType} and handles specific logic for subclasses, dual classes, or fishermen.
	 * @param trainer The {@code Npc} acting as the skill trainer.
	 * @param player The {@code Player} who will view the skills.
	 */
	private void showSkillList(Npc trainer, Player player)
	{
		if (trainer instanceof Fisherman)
		{
			Fisherman.showFishSkillList(player);
		}
		else
		{
			Folk.showSkillList(player, trainer, player.getLearningClass());
		}
	}
}
