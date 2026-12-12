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
package features.SkillTransfer;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.IllegalActionPunishmentType;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.managers.PunishmentManager;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerProfessionCancel;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerProfessionChange;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;

/**
 * Handles the logic for the skill transfer feature.<br>
 * This class manages how skills are moved or shared between characters.<br>
 * It interacts with {@code Player} data and skill mechanics to process transfers.
 * @author Zoey76
 */
public class SkillTransfer extends Script
{
	private static final String HOLY_POMANDER = "HOLY_POMANDER_";
	private static final ItemHolder[] PORMANDERS =
	{
		// Cardinal (97)
		new ItemHolder(15307, 1),
		// Eva's Saint (105)
		new ItemHolder(15308, 1),
		// Shillen Saint (112)
		new ItemHolder(15309, 4)
	};
	
	/**
	 * Private constructor for the {@code SkillTransfer} class.<br>
	 * This constructor initializes the script by registering event listeners.<br>
	 * It sets up the required hooks for profession changes and world entry.
	 */
	private SkillTransfer()
	{
		setPlayerProfessionChangeId(this::onProfessionChange);
		setPlayerProfessionCancelId(this::onProfessionCancel);
		setOnEnterWorld(GeneralConfig.SKILL_CHECK_ENABLE);
	}
	
	/**
	 * Handles the logic when a player changes their profession.<br>
	 * This method checks if the player is eligible for skill transfer rewards.<br>
	 * It grants specific items to the player if they have not received them before.
	 * @param event The {@code OnPlayerProfessionChange} event containing the player data.
	 */
	public void onProfessionChange(OnPlayerProfessionChange event)
	{
		final Player player = event.getPlayer();
		final int index = getTransferClassIndex(player);
		if (index < 0)
		{
			return;
		}
		
		final String name = HOLY_POMANDER + player.getPlayerClass().getId();
		if (!player.getVariables().getBoolean(name, false))
		{
			player.getVariables().set(name, true);
			giveItems(player, PORMANDERS[index]);
		}
	}
	
	/**
	 * Handles the logic when a player cancels their profession.<br>
	 * This method removes unused Holy Pomanders from the inventory.<br>
	 * It also clears specific variables associated with the class ID.
	 * @param event The {@code OnPlayerProfessionCancel} event containing player data.
	 */
	public void onProfessionCancel(OnPlayerProfessionCancel event)
	{
		final PlayerClass playerClass = PlayerClass.getPlayerClass(event.getClassId());
		final int index = getTransferClassIndex(playerClass);
		
		// is a transfer class
		if (index < 0)
		{
			return;
		}
		
		final int pomanderId = PORMANDERS[index].getId();
		
		// remove unsused HolyPomander
		final Player player = event.getPlayer();
		final PlayerInventory inv = player.getInventory();
		for (Item itemI : inv.getAllItemsByItemId(pomanderId))
		{
			inv.destroyItem(ItemProcessType.DESTROY, itemI, player, null);
		}
		
		// remove holy pomander variable
		final String name = HOLY_POMANDER + event.getClassId();
		player.getVariables().remove(name);
	}
	
	/**
	 * Validates the skills and items of a {@code Player} when they enter the world.<br>
	 * This method checks if the player has exceeded the allowed number of transferred skills.<br>
	 * It also ensures the player has the required pomander item for their class.<br>
	 * If violations are found, it triggers a punishment or removes the extra skill.
	 * @param player The {@code Player} instance to check.
	 */
	@Override
	public void onEnterWorld(Player player)
	{
		if (!player.isGM() || GeneralConfig.SKILL_CHECK_GM)
		{
			final int index = getTransferClassIndex(player);
			if (index < 0)
			{
				return;
			}
			
			long count = PORMANDERS[index].getCount() - player.getInventory().getInventoryItemCount(PORMANDERS[index].getId(), -1, false);
			for (Skill sk : player.getAllSkills())
			{
				final int skId = sk.getId();
				for (SkillLearn s : SkillTreeData.getInstance().getTransferSkillTree(player.getPlayerClass()).values())
				{
					if (s.getSkillId() == skId)
					{
						// Holy Weapon allowed for Shilien Saint/Inquisitor stance
						if ((skId == 1043) && (index == 2) && player.isInStance())
						{
							continue;
						}
						
						count--;
						if (count < 0)
						{
							final String className = ClassListData.getInstance().getClass(player.getPlayerClass()).getClassName();
							PunishmentManager.handleIllegalPlayerAction(player, player + " has too many transfered skills or items, skill:" + s.getName() + " (" + skId + "/" + sk.getLevel() + "), class:" + className, IllegalActionPunishmentType.BROADCAST);
							if (GeneralConfig.SKILL_CHECK_REMOVE)
							{
								player.removeSkill(sk);
							}
						}
					}
				}
			}
			
			// SkillTransfer or HolyPomander missing
			if (count > 0)
			{
				player.getInventory().addItem(ItemProcessType.COMPENSATE, PORMANDERS[index].getId(), count, player, null);
			}
		}
	}
	
	/**
	 * Determines the index of the player's class for skill transfer.<br>
	 * It maps specific classes to their corresponding positions in a list.<br>
	 * Returns -1 if the class is not supported.
	 * @param player The {@code Player} object to check.
	 * @return The integer index of the class or -1.
	 */
	private static int getTransferClassIndex(Player player)
	{
		return getTransferClassIndex(player.getPlayerClass());
	}
	
	/**
	 * Retrieves the internal index for a specific {@code PlayerClass}.<br>
	 * This is used to map classes to their corresponding pomander types.
	 * @param playerClass The {@code PlayerClass} to check.
	 * @return The zero-based index of the class, or -1 if it is not supported.
	 */
	private static int getTransferClassIndex(PlayerClass playerClass)
	{
		switch (playerClass)
		{
			case CARDINAL:
			{
				return 0;
			}
			case EVA_SAINT:
			{
				return 1;
			}
			case SHILLIEN_SAINT:
			{
				return 2;
			}
			default:
			{
				return -1;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code SkillTransfer} script.<br>
	 * It initializes a new instance of the {@code SkillTransfer} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SkillTransfer();
	}
}
