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
import org.l2jmobius.gameserver.network.serverpackets.ReplyStopAllianceWar;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * The answer of an alliance leader to a ceasefire request (client popup 666).
 * @author Mobius
 */
public class RequestReplyStopAllianceWar extends ClientPacket
{
	private int _answer;
	
	@Override
	protected void readImpl()
	{
		readString(); // Enemy alliance leader name.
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
		
		final Clan requestorClan = requestor.getClan();
		final Clan playerClan = player.getClan();
		final int requestorAllyId = requestorClan != null ? requestorClan.getAllyId() : 0;
		final int playerAllyId = playerClan != null ? playerClan.getAllyId() : 0;
		if ((_answer == 1) && (requestorClan != null) && (playerClan != null) && (requestorAllyId != 0) && (playerAllyId != 0) && ClanTable.getInstance().isAtAllyWar(requestorAllyId, playerAllyId))
		{
			ClanTable.getInstance().deleteAllyWar(requestorAllyId, playerAllyId);
			requestor.sendPacket(new ReplyStopAllianceWar(ReplyStopAllianceWar.ACCEPTED));
			
			final SystemMessage requestorMessage = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_IS_OVER);
			requestorMessage.addString(playerClan.getAllyName());
			requestorClan.broadcastToOnlineAllyMembers(requestorMessage);
			
			final SystemMessage playerMessage = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_IS_OVER);
			playerMessage.addString(requestorClan.getAllyName());
			playerClan.broadcastToOnlineAllyMembers(playerMessage);
			
			ClanTable.getInstance().refreshAllyMembers(requestorAllyId);
			ClanTable.getInstance().refreshAllyMembers(playerAllyId);
		}
		else
		{
			requestor.sendPacket(SystemMessageId.YOUR_REQUEST_FOR_ALLIANCE_BATTLE_TRUCE_HAS_BEEN_DENIED);
			requestor.sendPacket(new ReplyStopAllianceWar(ReplyStopAllianceWar.REFUSED));
		}
		
		player.setActiveRequester(null);
		requestor.onTransactionResponse();
	}
}
