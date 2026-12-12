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
package org.l2jmobius.gameserver.mechanics.olympiad;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the logic and state of an {@code OlympiadStadium} instance.<br>
 * This class handles the initialization, progression, and completion of olympiad matches.
 * @author GodKratos
 */
class OlympiadStadium
{
	private static final Logger _log = Logger.getLogger(OlympiadStadium.class.getName());
	
	private boolean _freeToUse = true;
	private static DoorData _doorTable;
	private final int[] _coords = new int[3];
	private final int[] _doors = new int[2];
	private final List<Player> _spectators;
	
	/**
	 * Checks if the stadium is currently available for use.<br>
	 * Returns {@code true} if it is free.<br>
	 * Returns {@code false} if it is busy.
	 * @return The current availability status of the stadium.
	 */
	public boolean isFreeToUse()
	{
		return _freeToUse;
	}
	
	/**
	 * Marks the stadium as currently occupied.<br>
	 * This sets the {@code _freeToUse} flag to {@code false}.<br>
	 * Use this when an event is starting.
	 */
	public void setStadiaBusy()
	{
		_freeToUse = false;
	}
	
	/**
	 * Sets the stadium status to free.<br>
	 * This method updates the {@code _freeToUse} flag to {@code true}.<br>
	 * It allows other players to enter the stadium area.
	 */
	public void setStadiaFree()
	{
		_freeToUse = true;
	}
	
	/**
	 * Retrieves the 3D coordinates of the stadium.<br>
	 * The values are stored in an array format.
	 * @return an {@code int[]} containing the x, y, and z coordinates.
	 */
	public int[] getCoordinates()
	{
		return _coords;
	}
	
	/**
	 * Retrieves the unique identifiers for the stadium doors.<br>
	 * These IDs are used to identify which doors belong to this stadium.
	 * @return an {@code int[]} containing the door IDs.
	 */
	public int[] getDoorID()
	{
		return _doors;
	}
	
	/**
	 * Creates a new {@code OlympiadStadium} instance.<br>
	 * Initializes the stadium with specific coordinates and door IDs.<br>
	 * Sets up an empty list for spectators.
	 * @param x The X coordinate of the stadium.
	 * @param y The Y coordinate of the stadium.
	 * @param z The Z coordinate of the stadium.
	 * @param d1 The ID of the first door.
	 * @param d2 The ID of the second door.
	 */
	public OlympiadStadium(int x, int y, int z, int d1, int d2)
	{
		_coords[0] = x;
		_coords[1] = y;
		_coords[2] = z;
		_doors[0] = d1;
		_doors[1] = d2;
		_spectators = new CopyOnWriteArrayList<>();
	}
	
	/**
	 * Opens the doors associated with this stadium.<br>
	 * It retrieves the door IDs from {@code getDoorID()}.<br>
	 * It calls the {@code openMe} method on each door found in the {@code DoorData} table.
	 */
	public void openDoors()
	{
		_doorTable = DoorData.getInstance();
		try
		{
			final int[] doorIds = getDoorID();
			_doorTable.getDoor(doorIds[0]).openMe();
			_doorTable.getDoor(doorIds[1]).openMe();
		}
		catch (Exception e)
		{
			_log.log(Level.WARNING, "", e);
		}
	}
	
	/**
	 * Closes the doors associated with this stadium.<br>
	 * It retrieves the door IDs from {@code getDoorID()}.<br>
	 * It calls the {@code closeMe} method on each door found in {@code DoorData}.
	 */
	public void closeDoors()
	{
		_doorTable = DoorData.getInstance();
		try
		{
			final int[] doorIds = getDoorID();
			_doorTable.getDoor(doorIds[0]).closeMe();
			_doorTable.getDoor(doorIds[1]).closeMe();
		}
		catch (Exception e)
		{
			_log.log(Level.WARNING, "", e);
		}
	}
	
	/**
	 * Adds a new spectator to the stadium.<br>
	 * This method updates the player's observer mode and adds them to the list.
	 * @param id The unique identifier for the spectator.
	 * @param spec The {@code Player} object representing the spectator.
	 * @param storeCoords Whether to save the coordinates of the spectator.
	 */
	protected void addSpectator(int id, Player spec, boolean storeCoords)
	{
		final int[] coords = getCoordinates();
		final Location loc = new Location(coords[0] + 1200, coords[1], coords[2]);
		spec.getObserverMode().enterOlympiad(loc, id, storeCoords);
		_spectators.add(spec);
	}
	
	/**
	 * Retrieves the list of players currently watching the olympiad.<br>
	 * This method returns all {@code Player} objects in the spectator list.
	 * @return A {@code List} of {@code Player} objects who are spectating.
	 */
	protected List<Player> getSpectators()
	{
		return _spectators;
	}
	
	/**
	 * Removes a specific player from the list of spectators.<br>
	 * This method checks if the spectator list exists before trying to remove the {@code Player}.
	 * @param spec The {@code Player} object to be removed.
	 */
	protected void removeSpectator(Player spec)
	{
		if (_spectators != null)
		{
			_spectators.remove(spec);
		}
	}
}
