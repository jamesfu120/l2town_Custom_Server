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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExManagePartyRoomMember;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages a temporary room for players who are looking to form a party.<br>
 * It handles the logic for grouping {@code Player} entities together during the matchmaking process.
 * @author Gnacik
 */
public class PartyMatchRoom
{
	private final int _id;
	private String _title;
	private int _loot;
	private int _minLevel;
	private int _maxLevel;
	private int _maxmem;
	private final List<Player> _members = new ArrayList<>();
	
	/**
	 * Creates a new {@code PartyMatchRoom} instance.<br>
	 * Initializes the room with specific settings and adds the owner to the member list.
	 * @param id The unique identifier for the room.
	 * @param title The display name of the room.
	 * @param loot The type of loot available in this room.
	 * @param minLevel The minimum level required to join.
	 * @param maxLevel The maximum level allowed in the room.
	 * @param maxmem The maximum number of members allowed.
	 * @param owner The {@code Player} who creates and owns the room.
	 */
	public PartyMatchRoom(int id, String title, int loot, int minLevel, int maxLevel, int maxmem, Player owner)
	{
		_id = id;
		_title = title;
		_loot = loot;
		_minLevel = minLevel;
		_maxLevel = maxLevel;
		_maxmem = maxmem;
		_members.add(owner);
	}
	
	/**
	 * Retrieves the list of all players currently in this party room.
	 * @return a {@code List} containing all {@code Player} objects in the group.
	 */
	public List<Player> getPartyMembers()
	{
		return _members;
	}
	
	/**
	 * Adds a new player to the party room.<br>
	 * The {@code Player} object is stored in the internal member list.
	 * @param player The {@code Player} to be added to the group.
	 */
	public void addMember(Player player)
	{
		_members.add(player);
	}
	
	/**
	 * Removes a {@code Player} from the current party match room.<br>
	 * This method handles leader transitions and room deletion if necessary.
	 * @param player The {@code Player} to be removed.
	 */
	public void deleteMember(Player player)
	{
		if (player != getOwner())
		{
			_members.remove(player);
			notifyMembersAboutExit(player);
		}
		else if (_members.size() == 1)
		{
			PartyMatchRoomList.getInstance().deleteRoom(_id);
		}
		else
		{
			changeLeader(_members.get(1));
			deleteMember(player);
		}
	}
	
	/**
	 * Sends a notification to all members of the room.<br>
	 * This method informs them that a specific player has left.<br>
	 * It also updates their client state regarding the member list.
	 * @param player The {@code Player} who is leaving the room.
	 */
	public void notifyMembersAboutExit(Player player)
	{
		for (Player _member : _members)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_LEFT_THE_PARTY_ROOM);
			sm.addString(player.getName());
			_member.sendPacket(sm);
			_member.sendPacket(new ExManagePartyRoomMember(player, this, 2));
		}
	}
	
	/**
	 * Updates the leader of the party room.<br>
	 * This method moves the {@code newLeader} to the first position in the member list.<br>
	 * It also notifies all members about the change.
	 * @param newLeader The {@code Player} who will become the new leader.
	 */
	public void changeLeader(Player newLeader)
	{
		// Get current leader
		final Player oldLeader = _members.get(0);
		
		// Remove new leader
		_members.remove(newLeader);
		
		// Move him to first position.
		_members.set(0, newLeader);
		
		// Add old leader as normal member.
		_members.add(oldLeader);
		
		// Broadcast change
		for (Player member : _members)
		{
			member.sendPacket(new ExManagePartyRoomMember(newLeader, this, 1));
			member.sendPacket(new ExManagePartyRoomMember(oldLeader, this, 1));
			member.sendPacket(SystemMessageId.THE_LEADER_OF_THE_PARTY_ROOM_HAS_CHANGED);
		}
	}
	
	/**
	 * Retrieves the unique identifier for this {@code PartyMatchRoom}.<br>
	 * This value is assigned when the room is created.
	 * @return The unique {@code int} ID of the room.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the loot type for this match room.<br>
	 * This value determines what rewards players can receive.
	 * @return The {@code int} value representing the loot type.
	 */
	public int getLootType()
	{
		return _loot;
	}
	
	/**
	 * Returns the minimum level required to join this room.<br>
	 * This value is used to filter eligible players.
	 * @return the minimum level as an {@code int}.
	 */
	public int getMinLevel()
	{
		return _minLevel;
	}
	
	/**
	 * Returns the maximum level allowed for this room.<br>
	 * This value is used to filter eligible players.
	 * @return the {@code int} representing the maximum level.
	 */
	public int getMaxLevel()
	{
		return _maxLevel;
	}
	
	/**
	 * Retrieves the current location of the match room.<br>
	 * This value is based on the first member in the {@code _members} list.<br>
	 * It returns the bounding box ID from {@code MapRegionData}.
	 * @return The integer ID representing the map region.
	 */
	public int getLocation()
	{
		return MapRegionData.getInstance().getBBs(_members.get(0));
	}
	
	/**
	 * Returns the current number of players in this room.<br>
	 * This count includes all members currently in the {@code _members} list.
	 * @return The total number of members as an {@code int}.
	 */
	public int getMembers()
	{
		return _members.size();
	}
	
	/**
	 * Retrieves the maximum number of members allowed in this room.<br>
	 * This value is stored in the {@code _maxmem} field.
	 * @return The maximum member limit as an {@code int}.
	 */
	public int getMaxMembers()
	{
		return _maxmem;
	}
	
	/**
	 * Retrieves the name of the match room.<br>
	 * This returns the {@code String} value stored in the {@code _title} field.
	 * @return The title of the party match room.
	 */
	public String getTitle()
	{
		return _title;
	}
	
	/**
	 * Retrieves the owner of this match room.<br>
	 * The owner is the first player in the {@code _members} list.
	 * @return the {@code Player} who owns the room.
	 */
	public Player getOwner()
	{
		return _members.get(0);
	}
	
	/* SET */
	
	/**
	 * Sets the minimum level required to join this room.<br>
	 * This value updates the {@code _minLevel} field.
	 * @param minLevel The new minimum level requirement.
	 */
	public void setMinLevel(int minLevel)
	{
		_minLevel = minLevel;
	}
	
	/**
	 * Sets the maximum level allowed for members in this room.<br>
	 * This value is used to filter eligible players.
	 * @param maxLevel The new maximum level limit.
	 */
	public void setMaxLevel(int maxLevel)
	{
		_maxLevel = maxLevel;
	}
	
	/**
	 * Sets the loot type for this party match room.<br>
	 * This updates the {@code _loot} field with a new value.
	 * @param loot The new loot type to assign.
	 */
	public void setLootType(int loot)
	{
		_loot = loot;
	}
	
	/**
	 * Sets the maximum number of members allowed in this room.<br>
	 * This updates the {@code _maxmem} field.
	 * @param maxmem The new limit for the total number of members.
	 */
	public void setMaxMembers(int maxmem)
	{
		_maxmem = maxmem;
	}
	
	/**
	 * Sets the display name for this match room.<br>
	 * This updates the {@code _title} field with a new value.
	 * @param title The new name to assign to the room.
	 */
	public void setTitle(String title)
	{
		_title = title;
	}
}
