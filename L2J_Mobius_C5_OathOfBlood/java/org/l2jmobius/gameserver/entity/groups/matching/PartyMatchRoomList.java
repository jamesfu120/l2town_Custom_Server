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
package org.l2jmobius.gameserver.entity.groups.matching;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExClosePartyRoom;

/**
 * Manages a collection of active party match rooms.<br>
 * It provides methods to track and organize {@code Player} groups during the matchmaking process.
 * @author Gnacik
 */
public class PartyMatchRoomList
{
	private int _maxid = 1;
	private final Map<Integer, PartyMatchRoom> _rooms;
	
	/**
	 * Initializes a new instance of the {@code PartyMatchRoomList} class.<br>
	 * This constructor sets up the internal room storage map.
	 */
	protected PartyMatchRoomList()
	{
		_rooms = new ConcurrentHashMap<>();
	}
	
	/**
	 * Adds a new {@code PartyMatchRoom} to the list.<br>
	 * This method assigns the room to the provided {@code id}.<br>
	 * It also increments the internal maximum ID counter.
	 * @param id The unique identifier for the room.
	 * @param room The {@code PartyMatchRoom} object to add.
	 */
	public synchronized void addPartyMatchRoom(int id, PartyMatchRoom room)
	{
		_rooms.put(id, room);
		_maxid++;
	}
	
	/**
	 * Removes a specific room from the list.<br>
	 * This method notifies all members that the room has been disbanded.<br>
	 * It also clears the room association for each player.
	 * @param id The unique identifier of the room to delete.
	 */
	public void deleteRoom(int id)
	{
		for (Player _member : getRoom(id).getPartyMembers())
		{
			if (_member == null)
			{
				continue;
			}
			
			_member.sendPacket(new ExClosePartyRoom());
			_member.sendPacket(SystemMessageId.THE_PARTY_ROOM_HAS_BEEN_DISBANDED);
			
			_member.setPartyRoom(0);
			// _member.setPartyMatching(0);
			_member.broadcastUserInfo();
		}
		
		_rooms.remove(id);
	}
	
	/**
	 * Retrieves a specific room from the list.<br>
	 * It uses the provided unique identifier to find the match.
	 * @param id The unique ID of the room to find.
	 * @return The {@code PartyMatchRoom} object, or {@code null} if no room exists with that ID.
	 */
	public PartyMatchRoom getRoom(int id)
	{
		return _rooms.get(id);
	}
	
	/**
	 * Retrieves all active party match rooms.<br>
	 * This method returns the collection of {@code PartyMatchRoom} objects currently stored in the list.
	 * @return A {@code Collection} containing all {@code PartyMatchRoom} instances.
	 */
	public Collection<PartyMatchRoom> getRooms()
	{
		return _rooms.values();
	}
	
	/**
	 * Gets the total number of active party match rooms.<br>
	 * This method returns the size of the internal room collection.
	 * @return The current count of {@code PartyMatchRoom} objects.
	 */
	public int getPartyMatchRoomCount()
	{
		return _rooms.size();
	}
	
	/**
	 * Retrieves the highest unique identifier assigned to a room.<br>
	 * This value is used to track the range of IDs in the {@code PartyMatchRoomList}.
	 * @return The current maximum ID as an {@code int}.
	 */
	public int getMaxId()
	{
		return _maxid;
	}
	
	/**
	 * Finds the {@code PartyMatchRoom} associated with a specific player.<br>
	 * It searches through all active rooms to find a match.
	 * @param player The {@code Player} object to search for.
	 * @return The matching {@code PartyMatchRoom} or {@code null} if no room is found.
	 */
	public PartyMatchRoom getPlayerRoom(Player player)
	{
		for (PartyMatchRoom _room : _rooms.values())
		{
			for (Player member : _room.getPartyMembers())
			{
				if (member.equals(player))
				{
					return _room;
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Finds the unique ID of the room for a specific player.<br>
	 * It searches through all active rooms to find a match.<br>
	 * Returns -1 if the player is not in any room.
	 * @param player The {@code Player} object to check.
	 * @return The integer ID of the room or -1.
	 */
	public int getPlayerRoomId(Player player)
	{
		for (PartyMatchRoom _room : _rooms.values())
		{
			for (Player member : _room.getPartyMembers())
			{
				if (member.equals(player))
				{
					return _room.getId();
				}
			}
		}
		
		return -1;
	}
	
	/**
	 * Provides the global instance of {@code PartyMatchRoomList}.<br>
	 * This method follows the singleton pattern.
	 * @return The single instance of {@code PartyMatchRoomList}.
	 */
	public static PartyMatchRoomList getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PartyMatchRoomList INSTANCE = new PartyMatchRoomList();
	}
}
