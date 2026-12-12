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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to notify that a fishing action has ended.<br>
 * It handles the completion of the fishing process for a {@code Player}.
 * @author -Wooden-
 */
public class ExFishingEnd extends ServerPacket
{
	private final boolean _win;
	private final Creature _creature;
	
	/**
	 * This packet handles the end of an exceptional fishing event.<br>
	 * It informs the client whether the player won or lost.
	 * @param win The result of the fishing event, either {@code true} or {@code false}.
	 * @param character The {@code Player} who participated in the event.
	 */
	public ExFishingEnd(boolean win, Player character)
	{
		_win = win;
		_creature = character;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_FISHING_END.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeByte(_win);
	}
}
