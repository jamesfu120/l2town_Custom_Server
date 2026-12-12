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
package org.l2jmobius.gameserver.network.serverpackets.statistics;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.mechanics.statistics.RankEntry;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Museum ranking lists for one statistic category.<br>
 * The client accepts at most 200 entries per list and 47 characters per name.
 * @author Mobius
 */
public class ExLoadStatWorldRank extends ServerPacket
{
	private final int _typeId;
	private final int _param;
	private final List<RankEntry> _month;
	private final List<RankEntry> _total;
	
	/**
	 * @param typeId The statistic id as received from the client.
	 * @param param The statistic parameter as received from the client.
	 * @param month The current month ranking.
	 * @param total The all time ranking.
	 */
	public ExLoadStatWorldRank(int typeId, int param, List<RankEntry> month, List<RankEntry> total)
	{
		_typeId = typeId;
		_param = param;
		_month = month;
		_total = total;
	}
	
	protected ServerPackets getPacketId()
	{
		return ServerPackets.EX_LOAD_STAT_WORLD_RANK;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		getPacketId().writeId(this, buffer);
		buffer.writeInt(_typeId);
		buffer.writeInt(_param);
		writeList(buffer, _month);
		writeList(buffer, _total);
	}
	
	private void writeList(WriteBuffer buffer, List<RankEntry> entries)
	{
		buffer.writeInt(entries.size());
		for (RankEntry entry : entries)
		{
			buffer.writeShort(entry.getRank());
			buffer.writeInt(entry.getId());
			buffer.writeString(entry.getName());
			buffer.writeLong(entry.getValue());
			buffer.writeShort(entry.getDiff());
			buffer.writeInt(entry.getClanId());
			buffer.writeInt(entry.getCrestId());
		}
	}
}
