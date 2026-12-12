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
package org.l2jmobius.gameserver.network.serverpackets.relics;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.RelicSystemConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of available relic summons to the client.<br>
 * It contains data for various {@code RelicData} entries categorized by their summon types.
 * @author Brado
 */
public class ExRelicsSummonList extends ServerPacket
{
	/**
	 * Creates a new {@code ExRelicsSummonList} packet for a specific player.<br>
	 * This packet is used to send the list of available summons to the client.
	 * @param player The {@code Player} object who will receive this packet.
	 */
	public ExRelicsSummonList(Player player)
	{
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		if (!RelicSystemConfig.RELIC_SYSTEM_ENABLED)
		{
			return;
		}
		
		ServerPackets.EX_RELICS_SUMMON_LIST.writeId(this, buffer);
		buffer.writeInt(10);
		
		// Shining Relics
		buffer.writeInt(1);
		buffer.writeInt(-1);
		buffer.writeInt(2);
		buffer.writeInt(-1);
		
		// Relics
		buffer.writeInt(3);
		buffer.writeInt(-1);
		buffer.writeInt(4);
		buffer.writeInt(-1);
		
		// Guaranteed Relics
		buffer.writeInt(5);
		buffer.writeInt(-1);
		buffer.writeInt(6);
		buffer.writeInt(-1);
		buffer.writeInt(7);
		buffer.writeInt(-1);
		
		// Attempt Relics
		buffer.writeInt(8);
		buffer.writeInt(-1);
		buffer.writeInt(9);
		buffer.writeInt(-1);
		buffer.writeInt(10);
		buffer.writeInt(-1);
	}
}
