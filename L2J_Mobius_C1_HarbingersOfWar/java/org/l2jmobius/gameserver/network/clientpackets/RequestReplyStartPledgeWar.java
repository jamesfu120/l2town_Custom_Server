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

import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Handles the client request to initiate a pledge war.<br>
 * This packet processes the transition of a {@code Clan} into a {@code ClanWar} state.
 */
public class RequestReplyStartPledgeWar extends ClientPacket
{
	private int _answer;
	
	@Override
	protected void readImpl()
	{
		readString(); // _reqName
		_answer = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Player requestor = player.getActiveRequester();
		if (requestor == null)
		{
			return;
		}
		
		// Accepting is allowed during an alliance battle, only declaring is blocked.
		final Clan requestorClan = requestor.getClan();
		final Clan playerClan = player.getClan();
		if ((_answer == 1) && (requestorClan != null) && (playerClan != null) && !requestorClan.isAtClanWarWith(playerClan.getId()) && (requestorClan.getWarList().size() < ClanTable.MAX_CLAN_WARS) && (playerClan.getWarList().size() < ClanTable.MAX_CLAN_WARS))
		{
			ClanTable.getInstance().storeClanWars(requestor.getClanId(), player.getClanId());
			requestor.sendPacket(SystemMessageId.CLAN_WAR_HAS_BEEN_ACCEPTED);
			for (Player member : requestorClan.getOnlineMembers(0))
			{
				member.broadcastUserInfo();
			}
			
			for (Player member : playerClan.getOnlineMembers(0))
			{
				member.broadcastUserInfo();
			}
		}
		else
		{
			requestor.sendPacket(SystemMessageId.CLAN_WAR_HAS_BEEN_REFUSED);
		}
		
		player.setActiveRequester(null);
		requestor.onTransactionResponse();
	}
}
