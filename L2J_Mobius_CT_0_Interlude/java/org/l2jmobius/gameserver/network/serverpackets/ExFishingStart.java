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
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to initiate the fishing action.<br>
 * It informs the player that they have successfully started fishing.
 * @author -Wooden-
 */
public class ExFishingStart extends ServerPacket
{
	private final Creature _creature;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _fishType;
	private final boolean _isNightLure;
	
	/**
	 * This constructor initializes a new {@code ExFishingStart} packet.<br>
	 * It sets the data for a fishing action started by a creature.
	 * @param creature The {@code Creature} who is performing the action.
	 * @param fishType The unique identifier for the type of fish caught.
	 * @param x The X coordinate of the fishing location.
	 * @param y The Y coordinate of the fishing location.
	 * @param z The Z coordinate of the fishing location.
	 * @param isNightLure A boolean indicating if a night lure was used.
	 */
	public ExFishingStart(Creature creature, int fishType, int x, int y, int z, boolean isNightLure)
	{
		_creature = creature;
		_fishType = fishType;
		_x = x;
		_y = y;
		_z = z;
		_isNightLure = isNightLure;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_FISHING_START.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeInt(_fishType); // fish type
		buffer.writeInt(_x); // x position
		buffer.writeInt(_y); // y position
		buffer.writeInt(_z); // z position
		buffer.writeByte(_isNightLure); // night lure
		buffer.writeByte(0); // show fish rank result button
	}
}
