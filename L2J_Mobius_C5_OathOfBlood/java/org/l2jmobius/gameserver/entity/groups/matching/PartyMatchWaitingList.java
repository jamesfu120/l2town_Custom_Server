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
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the queue of parties waiting to be matched in a game session.<br>
 * It tracks {@code Player} groups that are currently seeking opponents.<br>
 * This class ensures organized handling of matchmaking requests.
 * @author Gnacik
 */
public class PartyMatchWaitingList
{
	private final Collection<Player> _members;
	
	/**
	 * Initializes a new instance of the {@code PartyMatchWaitingList}.<br>
	 * This constructor sets up the internal collection for storing players.
	 */
	protected PartyMatchWaitingList()
	{
		_members = ConcurrentHashMap.newKeySet();
	}
	
	/**
	 * Adds a {@code Player} to the waiting list.<br>
	 * This method checks if the player is already in the collection before adding them.<br>
	 * It ensures that no duplicate players are added to the group.
	 * @param player The {@code Player} object to be added to the list.
	 */
	public void addPlayer(Player player)
	{
		// player.setPartyWait(1);
		if (!_members.contains(player))
		{
			_members.add(player);
		}
	}
	
	/**
	 * Removes a specific {@code Player} from the waiting list.<br>
	 * This method updates the internal collection of members.
	 * @param player The {@code Player} object to be removed.
	 */
	public void removePlayer(Player player)
	{
		// player.setPartyWait(0);
		_members.remove(player);
	}
	
	/**
	 * Retrieves all players currently in the waiting list.<br>
	 * This method returns a {@code Collection} of {@code Player} objects.
	 * @return A collection containing all {@code Player} instances.
	 */
	public Collection<Player> getPlayers()
	{
		return _members;
	}
	
	/**
	 * Provides the global instance of the {@code PartyMatchWaitingList}.<br>
	 * This method follows the singleton pattern.
	 * @return The single shared instance of {@code PartyMatchWaitingList}.
	 */
	public static PartyMatchWaitingList getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PartyMatchWaitingList INSTANCE = new PartyMatchWaitingList();
	}
}
