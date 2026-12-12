/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanAccess;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.StartPledgeWar;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Handles the client request to initiate a pledge war.<br>
 * This packet is processed by the server to validate and start the {@code ClanWar} for a specific clan.
 */
public class RequestStartPledgeWar extends ClientPacket
{
	private String _pledgeName;
	
	@Override
	protected void readImpl()
	{
		_pledgeName = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Clan playerClan = player.getClan();
		if (playerClan == null)
		{
			return;
		}
		
		if ((playerClan.getLevel() < 3) || (playerClan.getMembersCount() < PlayerConfig.ALT_CLAN_MEMBERS_FOR_WAR))
		{
			player.sendMessage("A Clan War can be declared only if the clan is level three or above, and the number of clan members is fifteen or greater.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		else if (!player.hasAccess(ClanAccess.WAR_DECLARATION))
		{
			player.sendMessage("You are not authorized to do that.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final Clan clan = ClanTable.getInstance().getClanByName(_pledgeName);
		if (clan == null)
		{
			player.sendMessage("A Clan War cannot be declared because that clan does not exist!");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		else if (clan == playerClan)
		{
			player.sendMessage("The target for declaration is wrong.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		else if ((playerClan.getAllyId() == clan.getAllyId()) && (playerClan.getAllyId() != 0))
		{
			final int playerClanAllyId = playerClan.getAllyId();
			if ((playerClanAllyId == clan.getAllyId()) && (playerClanAllyId != 0))
			{
				player.sendMessage("A declaration of Clan War against an allied clan can't be made.");
				player.sendPacket(ActionFailed.STATIC_PACKET);
				return;
			}
		}
		else if ((clan.getLevel() < 3) || (clan.getMembersCount() < PlayerConfig.ALT_CLAN_MEMBERS_FOR_WAR))
		{
			player.sendMessage("A Clan War can be declared only if the clan is level three or above, and the number of clan members is fifteen or greater.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		else if (playerClan.isAtClanWarWith(clan.getId()))
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_ALREADY_BEEN_AT_WAR_WITH_THE_S1_CLAN_5_DAYS_MUST_PASS_BEFORE_YOU_CAN_DECLARE_WAR_AGAIN);
			sm.addString(clan.getName());
			player.sendPacket(sm);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// No clan war declarations while the alliance fights an alliance war.
		if ((playerClan.getAllyId() != 0) && (ClanTable.getInstance().getAllyWarCount(playerClan.getAllyId()) > 0))
		{
			player.sendPacket(SystemMessageId.YOU_MAY_NOT_MAKE_A_DECLARATION_OF_WAR_DURING_AN_ALLIANCE_BATTLE);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (playerClan.getWarList().size() >= ClanTable.MAX_CLAN_WARS)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_PROCLAIM_WAR_YOU_ARE_AT_WAR_WITH_ANOTHER_CLAN);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (clan.getWarList().size() >= ClanTable.MAX_CLAN_WARS)
		{
			player.sendPacket(SystemMessageId.THE_OTHER_CLAN_IS_CURRENTLY_AT_WAR);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// A clan war needs the consent of the enemy clan leader.
		final Player leader = clan.getLeader().getPlayer();
		if (leader == null)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_NOT_LOGGED_IN);
			sm.addString(clan.getLeaderName());
			player.sendPacket(sm);
			return;
		}
		
		if (leader.isProcessingRequest())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_BUSY_PLEASE_TRY_AGAIN_LATER);
			sm.addString(leader.getName());
			player.sendPacket(sm);
			return;
		}
		
		player.onTransactionRequest(leader);
		leader.sendPacket(new StartPledgeWar(playerClan.getName(), player.getName()));
	}
}
