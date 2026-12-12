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
package org.l2jmobius.gameserver.network.clientpackets.pledge;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.clan.ClanRewardBonus;
import org.l2jmobius.gameserver.entity.clan.enums.ClanRewardType;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;

/**
 * This packet is sent by the client to request a pledge bonus reward.<br>
 * It handles the logic for granting rewards based on {@code ClanRewardType}.
 * @author UnAfraid
 */
public class RequestPledgeBonusReward extends ClientPacket
{
	private int _type;
	
	@Override
	protected void readImpl()
	{
		_type = readByte();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || (player.getClan() == null))
		{
			PacketLogger.warning("Player or clan is null. Exiting.");
			return;
		}
		
		if ((_type < 0) || (_type >= ClanRewardType.values().length))
		{
			PacketLogger.warning("Invalid type: " + _type + ". Exiting.");
			return;
		}
		
		final Clan clan = player.getClan();
		final ClanRewardType type = ClanRewardType.values()[_type];
		final String playerName = player.getName();
		final String clanName = clan.getName();
		PacketLogger.info("Processing reward type: " + type + " for player: " + playerName + " in clan: " + clanName);
		
		final ClanMember member = clan.getClanMember(player.getObjectId());
		PacketLogger.info("Attempting to claim reward for player: " + playerName);
		
		if (member == null)
		{
			PacketLogger.info("Clan member not found for player: " + playerName);
			return;
		}
		
		PacketLogger.info("Member found: " + member.getName() + " in clan: " + clanName);
		
		if (clan.canClaimBonusReward(player, type))
		{
			PacketLogger.info("Player: " + playerName + " is eligible to claim reward for type: " + type);
			
			final ClanRewardBonus bonus = type.getAvailableBonus(clan);
			if (bonus != null)
			{
				PacketLogger.info("Bonus available for player: " + playerName + " - Bonus Level: " + bonus.getLevel());
				
				final ItemHolder itemReward = bonus.getItemReward();
				final SkillHolder skillReward = bonus.getSkillReward();
				
				if (skillReward != null)
				{
					PacketLogger.info("Granting skill reward: " + skillReward.getSkill().getName() + " to player: " + playerName);
					skillReward.getSkill().activateSkill(player, player);
				}
				else
				{
					PacketLogger.info("No skill reward available for player: " + playerName);
				}
				
				if (itemReward != null)
				{
					final int itemRewardId = itemReward.getId();
					final long itemCount = itemReward.getCount();
					PacketLogger.info("Granting item reward: " + itemRewardId + " (count: " + itemCount + ") to player: " + playerName);
					player.addItem(ItemProcessType.REWARD, itemRewardId, itemCount, player, true);
				}
				else
				{
					PacketLogger.info("No item reward available for player: " + playerName);
				}
				
				member.setRewardClaimed(type);
				PacketLogger.info("Player: " + playerName + " has successfully claimed the reward for type: " + type);
			}
			else
			{
				PacketLogger.warning("Player: " + playerName + " is attempting to claim reward but no bonus available for type: " + type + " in clan: " + clanName);
			}
		}
		else
		{
			PacketLogger.warning("Player: " + playerName + " cannot claim the reward for type: " + type + ". Condition not met.");
			PacketLogger.info("Player details - Clan: " + clanName + ", Type: " + type + ", Can claim: " + clan.canClaimBonusReward(player, type));
		}
	}
}
