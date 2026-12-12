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
import org.l2jmobius.gameserver.mechanics.statistics.StatueAppearance;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * ServerObjectInfo variant for museum statues, object type 7.<br>
 * After the common fields it carries the statistic, the frozen social action and the look of the honored player.
 * @author Mobius
 */
public class StatueInfo extends ServerPacket
{
	private static final int OBJECT_TYPE_STATUE = 7;
	private static final double COLLISION_RADIUS = 8;
	private static final double COLLISION_HEIGHT = 23;
	
	private final Statue _statue;
	
	public StatueInfo(Statue statue)
	{
		_statue = statue;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		final StatueAppearance appearance = _statue.getAppearance();
		final StatueHolder holder = _statue.getHolder();
		ServerPackets.SERVER_OBJECT_INFO.writeId(this, buffer);
		buffer.writeInt(_statue.getObjectId());
		buffer.writeInt(0); // Npc class id.
		buffer.writeString(appearance.getName());
		buffer.writeInt(0); // Attackable.
		buffer.writeInt(_statue.getX());
		buffer.writeInt(_statue.getY());
		buffer.writeInt(_statue.getZ());
		buffer.writeInt(_statue.getHeading());
		buffer.writeDouble(1); // Movement multiplier.
		buffer.writeDouble(1); // Attack speed multiplier.
		buffer.writeDouble(COLLISION_RADIUS);
		buffer.writeDouble(COLLISION_HEIGHT);
		buffer.writeInt(0); // Hp.
		buffer.writeInt(0); // Max hp.
		buffer.writeInt(OBJECT_TYPE_STATUE);
		buffer.writeInt(0); // Special effects.
		buffer.writeInt(holder.getType().getId());
		buffer.writeInt(_statue.getClientParam());
		buffer.writeInt(holder.getSocialAction());
		buffer.writeInt(_statue.getActionFrame());
		buffer.writeInt(appearance.getClassId());
		buffer.writeInt(appearance.getRace());
		buffer.writeInt(appearance.getSex());
		buffer.writeInt(appearance.getHairStyle());
		buffer.writeInt(appearance.getHairColor());
		buffer.writeInt(appearance.getFace());
		for (int item : appearance.getItems())
		{
			buffer.writeInt(item);
		}
	}
}
