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
package org.l2jmobius.gameserver.network.clientpackets.statistics;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.WorldStatisticsManager;
import org.l2jmobius.gameserver.managers.WorldStatisticsManager.Ranking;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.statistics.ExLoadStatWorldRank;

/**
 * Sent by the museum window when a statistic category is selected.<br>
 * Raid categories carry the npc id offset by 1000000 in the parameter.
 * @author Mobius
 */
public class RequestWorldStatistics extends ClientPacket
{
	private static final int RAID_PARAM_OFFSET = 1000000;
	
	private int _typeId;
	private int _param;
	
	@Override
	protected void readImpl()
	{
		_typeId = readInt();
		_param = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final StatisticType type = StatisticType.getById(_typeId);
		if (type == null)
		{
			return;
		}
		
		final Ranking ranking = WorldStatisticsManager.getInstance().getRanking(type, _param >= RAID_PARAM_OFFSET ? _param - RAID_PARAM_OFFSET : _param);
		player.sendPacket(new ExLoadStatWorldRank(_typeId, _param, ranking.getMonth(), ranking.getTotal()));
	}
}
