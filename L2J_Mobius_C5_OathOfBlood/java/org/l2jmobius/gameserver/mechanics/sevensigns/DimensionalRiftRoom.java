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
package org.l2jmobius.gameserver.mechanics.sevensigns;

import java.awt.Polygon;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.spawns.Spawn;

/**
 * Represents a specific room within the Dimensional Rift mechanic.<br>
 * This class manages the spatial boundaries and properties of the rift area.
 * @author xban1x
 */
public class DimensionalRiftRoom
{
	private final byte _type;
	private final byte _room;
	private final int _xMin;
	private final int _xMax;
	private final int _yMin;
	private final int _yMax;
	private final int _zMin;
	private final int _zMax;
	private final Location _teleportCoords;
	private final Shape _s;
	private final boolean _isBossRoom;
	private final List<Spawn> _roomSpawns = new ArrayList<>();
	private boolean _partyInside = false;
	
	/**
	 * Creates a new {@code DimensionalRiftRoom} instance.<br>
	 * This constructor initializes the room boundaries and teleport coordinates.<br>
	 * It also defines the shape of the room for collision or zone checks.
	 * @param type The category type of the rift room.
	 * @param room The specific room identifier.
	 * @param xMin The minimum X coordinate boundary.
	 * @param xMax The maximum X coordinate boundary.
	 * @param yMin The minimum Y coordinate boundary.
	 * @param yMax The maximum Y coordinate boundary.
	 * @param zMin The minimum Z coordinate boundary.
	 * @param zMax The maximum Z coordinate boundary.
	 * @param xT The X coordinate for the teleport location.
	 * @param yT The Y coordinate for the teleport location.
	 * @param zT The Z coordinate for the teleport location.
	 * @param isBossRoom Set to {@code true} if this room contains a boss, otherwise {@code false}.
	 */
	public DimensionalRiftRoom(byte type, byte room, int xMin, int xMax, int yMin, int yMax, int zMin, int zMax, int xT, int yT, int zT, boolean isBossRoom)
	{
		_type = type;
		_room = room;
		_xMin = (xMin + 128);
		_xMax = (xMax - 128);
		_yMin = (yMin + 128);
		_yMax = (yMax - 128);
		_zMin = zMin;
		_zMax = zMax;
		_teleportCoords = new Location(xT, yT, zT);
		_isBossRoom = isBossRoom;
		_s = new Polygon(new int[]
		{
			xMin,
			xMax,
			xMax,
			xMin
		}, new int[]
		{
			yMin,
			yMin,
			yMax,
			yMax
		}, 4);
	}
	
	/**
	 * Retrieves the type of the dimensional rift room.<br>
	 * This value identifies the specific category or variety of the room.
	 * @return the {@code byte} type of this room.
	 */
	public byte getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the unique identifier for this room.<br>
	 * This value represents the specific {@code byte} ID of the room.
	 * @return The room identifier.
	 */
	public byte getRoom()
	{
		return _room;
	}
	
	/**
	 * Generates a random X coordinate.<br>
	 * This value is chosen between {@code _xMin} and {@code _xMax}.<br>
	 * It uses the {@code Rnd} utility class to pick the number.
	 * @return The randomly generated integer for the X coordinate.
	 */
	public int getRandomX()
	{
		return Rnd.get(_xMin, _xMax);
	}
	
	/**
	 * Generates a random Y coordinate.<br>
	 * This value is chosen between {@code _yMin} and {@code _yMax}.<br>
	 * It uses the {@code Rnd} utility class to pick the number.
	 * @return The randomly selected integer for the Y axis.
	 */
	public int getRandomY()
	{
		return Rnd.get(_yMin, _yMax);
	}
	
	/**
	 * Retrieves the teleportation coordinates for this room.<br>
	 * This method returns the {@code Location} object stored in the internal field.
	 * @return the {@code Location} of the teleport point.
	 */
	public Location getTeleportCoorinates()
	{
		return _teleportCoords;
	}
	
	/**
	 * Checks if a specific set of coordinates is inside this room.<br>
	 * It validates the {@code x} and {@code y} values against the shape.<br>
	 * It also checks if the {@code z} value is within the allowed range.
	 * @param x The x-coordinate to check.
	 * @param y The y-coordinate to check.
	 * @param z The z-coordinate to check.
	 * @return {@code true} if the coordinates are inside the zone, otherwise {@code false}.
	 */
	public boolean checkIfInZone(int x, int y, int z)
	{
		return _s.contains(x, y) && (z >= _zMin) && (z <= _zMax);
	}
	
	/**
	 * Checks if this room is designated as a boss room.<br>
	 * This method returns the value of the internal {@code _isBossRoom} flag.
	 * @return {@code true} if it is a boss room, {@code false} otherwise.
	 */
	public boolean isBossRoom()
	{
		return _isBossRoom;
	}
	
	/**
	 * Retrieves the list of spawn points for this room.<br>
	 * This method returns all {@code Spawn} objects associated with the current area.
	 * @return a {@code List} of {@code Spawn} objects.
	 */
	public List<Spawn> getSpawns()
	{
		return _roomSpawns;
	}
	
	/**
	 * Activates all spawns within this room.<br>
	 * It calls {@code doSpawn(false)} and {@code startRespawn()} for every {@code Spawn} in the list.
	 */
	public void spawn()
	{
		for (Spawn spawn : _roomSpawns)
		{
			spawn.doSpawn(false);
			spawn.startRespawn();
		}
	}
	
	/**
	 * Removes all active entities from the room.<br>
	 * Stops respawning for all spawns in this room.<br>
	 * Deletes any existing last spawned entities.
	 * @return the current {@code DimensionalRiftRoom} instance.
	 */
	public DimensionalRiftRoom unspawn()
	{
		for (Spawn spawn : _roomSpawns)
		{
			spawn.stopRespawn();
			
			final Npc lastSpawn = spawn.getLastSpawn();
			if (lastSpawn != null)
			{
				lastSpawn.deleteMe();
			}
		}
		
		return this;
	}
	
	/**
	 * Checks if a party is currently inside this room.<br>
	 * This method returns the current state of the {@code _partyInside} flag.
	 * @return {@code true} if the party is inside, {@code false} otherwise.
	 */
	public boolean isPartyInside()
	{
		return _partyInside;
	}
	
	/**
	 * Updates the status of whether a party is currently inside this room.<br>
	 * This method sets the {@code _partyInside} flag to the provided value.
	 * @param partyInside The new status to set for the party's presence.
	 */
	public void setPartyInside(boolean partyInside)
	{
		_partyInside = partyInside;
	}
}
