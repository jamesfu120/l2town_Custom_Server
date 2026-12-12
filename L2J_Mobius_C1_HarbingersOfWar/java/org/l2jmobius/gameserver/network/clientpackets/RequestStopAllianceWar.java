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
import org.l2jmobius.gameserver.network.serverpackets.StopAllianceWar;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * /allywarstop: an alliance leader asks the enemy alliance leader for a ceasefire.
 * @author Mobius
 */
public class RequestStopAllianceWar extends ClientPacket
{
	private String _allianceName;
	
	@Override
	protected void readImpl()
	{
		_allianceName = readString();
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
			player.sendPacket(SystemMessageId.NO_CURRENT_ALLIANCES);
			return;
		}
		
		final int allyId = playerClan.getAllyId();
		if (allyId == 0)
		{
			player.sendPacket(SystemMessageId.NO_CURRENT_ALLIANCES);
			return;
		}
		
		if (!player.isClanLeader() || (playerClan.getId() != allyId))
		{
			player.sendPacket(SystemMessageId.FEATURE_AVAILABLE_TO_ALLIANCE_LEADERS_ONLY);
			return;
		}
		
		final Clan enemyClan = ClanTable.getInstance().getAllyLeaderClan(_allianceName);
		if ((enemyClan == null) || !ClanTable.getInstance().isAtAllyWar(allyId, enemyClan.getAllyId()))
		{
			player.sendPacket(SystemMessageId.NOT_INVOLVED_IN_CLAN_WAR_2);
			return;
		}
		
		final Player leader = enemyClan.getLeader().getPlayer();
		if (leader == null)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CLAN_LEADER_IS_NOT_CURRENTLY_CONNECTED_TO_THE_GAME_SERVER);
			sm.addString(enemyClan.getName());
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
		leader.sendPacket(new StopAllianceWar(playerClan.getAllyName(), player.getName()));
	}
}
