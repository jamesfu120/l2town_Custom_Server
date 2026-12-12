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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.instance.Statue;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * StaticObject variant for museum clan statues, static object type 4.<br>
 * After the common fields it carries the statistic, the pedestal id, the clan id and the clan name.
 * @author Mobius
 */
public class ClanStatueInfo extends ServerPacket
{
	private static final int STATIC_OBJECT_TYPE_STATUE = 4;
	
	private final Statue _statue;
	
	public ClanStatueInfo(Statue statue)
	{
		_statue = statue;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		final StatueHolder holder = _statue.getHolder();
		final int holderId = holder.getId();
		ServerPackets.STATIC_OBJECT.writeId(this, buffer);
		buffer.writeInt(holderId);
		buffer.writeInt(_statue.getObjectId());
		buffer.writeInt(STATIC_OBJECT_TYPE_STATUE);
		buffer.writeInt(1); // Targetable.
		buffer.writeInt(0); // Mesh index.
		buffer.writeInt(0); // Closed.
		buffer.writeInt(0); // Enemy.
		buffer.writeInt(0); // Hp.
		buffer.writeInt(0); // Max hp.
		buffer.writeInt(0); // Show hp.
		buffer.writeInt(0); // Damage grade.
		buffer.writeInt(holder.getType().getId());
		buffer.writeInt(_statue.getClientParam());
		buffer.writeInt(holderId);
		buffer.writeInt(_statue.getClanId());
		buffer.writeString(_statue.getName());
	}
}
