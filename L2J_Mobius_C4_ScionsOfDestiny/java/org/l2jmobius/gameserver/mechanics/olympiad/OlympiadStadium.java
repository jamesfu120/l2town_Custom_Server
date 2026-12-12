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

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the logic and state of an {@code OlympiadStadium} instance.<br>
 * This class handles the initialization, progression, and completion of olympiad matches.
 * @author GodKratos
 */
class OlympiadStadium
{
	private boolean _freeToUse = true;
	private final int[] _coords = new int[3];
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
	 * Creates a new {@code OlympiadStadium} instance.<br>
	 * Initializes the stadium with specific coordinates.<br>
	 * Sets up an empty list for spectators.
	 * @param x The x-coordinate of the stadium.
	 * @param y The y-coordinate of the stadium.
	 * @param z The z-coordinate of the stadium.
	 */
	public OlympiadStadium(int x, int y, int z)
	{
		_coords[0] = x;
		_coords[1] = y;
		_coords[2] = z;
		_spectators = new CopyOnWriteArrayList<>();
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
		final Location loc = new Location(coords[0], coords[1], coords[2]);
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
