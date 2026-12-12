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
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to notify it that a specific event has been triggered.<br>
 * It allows the game client to execute corresponding visual or logic effects based on the received data.
 * @author Gnacik
 */
public class OnEventTrigger extends ServerPacket
{
	private final int _emitterId;
	private final boolean _enabled;
	
	/**
	 * Creates a new {@code OnEventTrigger} packet for a specific door.<br>
	 * This constructor extracts the emitter ID from the provided {@code Door} object.
	 * @param door The {@code Door} instance associated with this trigger.
	 * @param enabled Whether the event trigger is currently active.
	 */
	public OnEventTrigger(Door door, boolean enabled)
	{
		_emitterId = door.getEmitter();
		_enabled = enabled;
	}
	
	/**
	 * Creates a new {@code OnEventTrigger} packet.<br>
	 * This constructor sets the emitter identifier and its active status.
	 * @param id The unique identifier for the event emitter.
	 * @param enabled Whether the event trigger is currently active.
	 */
	public OnEventTrigger(int id, boolean enabled)
	{
		_emitterId = id;
		_enabled = enabled;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EVENT_TRIGGER.writeId(this, buffer);
		buffer.writeInt(_emitterId);
		buffer.writeByte(_enabled);
	}
}
