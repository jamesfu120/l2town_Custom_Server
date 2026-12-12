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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchRoom;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchRoomList;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to provide a list of available party matching rooms.<br>
 * It allows players to see which groups are currently waiting for members.
 * @author Gnacik
 */
public class ListPartyWating extends ServerPacket
{
	private final Player _player;
	private final int _loc;
	private final int _lim;
	private final List<PartyMatchRoom> _rooms;
	
	/**
	 * Creates a new {@code ListPartyWating} packet.<br>
	 * This packet sends the list of available party rooms to a player.<br>
	 * It initializes the room data based on specific location and limit filters.
	 * @param player The {@code Player} who will receive this packet.
	 * @param auto A value representing the auto-match status.
	 * @param location The specific map or area ID for filtering rooms.
	 * @param limit The maximum number of rooms to display in the list.
	 */
	public ListPartyWating(Player player, int auto, int location, int limit)
	{
		_player = player;
		_loc = location;
		_lim = limit;
		_rooms = new ArrayList<>();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		for (PartyMatchRoom room : PartyMatchRoomList.getInstance().getRooms())
		{
			if ((room.getMembers() < 1) || (room.getOwner() == null) || !room.getOwner().isOnline() || (room.getOwner().getPartyRoom() != room.getId()))
			{
				PartyMatchRoomList.getInstance().deleteRoom(room.getId());
				continue;
			}
			
			if ((_loc > 0) && (_loc != room.getLocation()))
			{
				continue;
			}
			
			final int playerLevel = _player.getLevel();
			if ((_lim == 0) && ((playerLevel < room.getMinLevel()) || (playerLevel > room.getMaxLevel())))
			{
				continue;
			}
			
			_rooms.add(room);
		}
		
		final int size = _rooms.size();
		ServerPackets.LIST_PARTY_WAITING.writeId(this, buffer);
		if (size > 0)
		{
			buffer.writeInt(1);
		}
		else
		{
			buffer.writeInt(0);
		}
		
		buffer.writeInt(_rooms.size());
		for (PartyMatchRoom room : _rooms)
		{
			buffer.writeInt(room.getId());
			buffer.writeString(room.getTitle());
			buffer.writeInt(room.getLocation());
			buffer.writeInt(room.getMinLevel());
			buffer.writeInt(room.getMaxLevel());
			buffer.writeInt(room.getMaxMembers());
			buffer.writeString(room.getOwner().getName());
			buffer.writeInt(room.getMembers());
			for (Player member : room.getPartyMembers())
			{
				if (member != null)
				{
					buffer.writeInt(member.getPlayerClass().getId());
					buffer.writeString(member.getName());
				}
				else
				{
					buffer.writeInt(0);
					buffer.writeString("Not Found");
				}
			}
		}
	}
}
