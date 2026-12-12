/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.siege.Fort;

/**
 * Manages the lifecycle and state of {@code Fort} objects within the game world.<br>
 * This class handles database interactions and provides access to active fort data.
 */
public class FortManager
{
	protected static final Logger LOGGER = Logger.getLogger(FortManager.class.getName());
	
	private static final List<Fort> _forts = new CopyOnWriteArrayList<>();
	
	/**
	 * Finds the index of the closest {@code Fort} to a given object.<br>
	 * This method searches all available forts in the world.<br>
	 * It returns the position of the nearest fort in the internal list.
	 * @param obj The {@code WorldObject} used as the starting point for the search.
	 * @return The index of the nearest {@code Fort}.
	 */
	public int findNearestFortIndex(WorldObject obj)
	{
		return findNearestFortIndex(obj, Long.MAX_VALUE);
	}
	
	/**
	 * Finds the index of the closest {@code Fort} to a given {@code WorldObject}.<br>
	 * It checks all forts within the specified {@code maxDistanceValue}.<br>
	 * If no fort is found, it returns -1.
	 * @param obj The {@code WorldObject} used as the starting point for the search.
	 * @param maxDistanceValue The maximum distance to consider when searching for a fort.
	 * @return The index of the nearest {@code Fort} in the internal list, or -1 if none are found.
	 */
	public int findNearestFortIndex(WorldObject obj, long maxDistanceValue)
	{
		int index = getFortIndex(obj);
		if (index < 0)
		{
			Fort fort;
			double distance;
			long maxDistance = maxDistanceValue;
			for (int i = 0; i < _forts.size(); i++)
			{
				fort = _forts.get(i);
				if (fort == null)
				{
					continue;
				}
				
				distance = fort.getDistance(obj);
				if (maxDistance > distance)
				{
					maxDistance = (long) distance;
					index = i;
				}
			}
		}
		
		return index;
	}
	
	/**
	 * Retrieves a {@code Fort} object based on its unique identifier.<br>
	 * This method searches through all loaded forts to find a match.<br>
	 * It returns {@code null} if no fort is found with the given ID.
	 * @param fortId The unique identification number of the fort.
	 * @return The matching {@code Fort} object or {@code null}.
	 */
	public Fort getFortById(int fortId)
	{
		for (Fort fort : _forts)
		{
			if (fort.getResidenceId() == fortId)
			{
				return fort;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code Fort} owned by a specific {@code Clan}.<br>
	 * This method searches through all active forts.<br>
	 * It returns {@code null} if no fort is found or if the input is {@code null}.
	 * @param clan The {@code Clan} that owns the fort.
	 * @return The {@code Fort} object owned by the provided {@code Clan}, or {@code null}.
	 */
	public Fort getFortByOwner(Clan clan)
	{
		if (clan == null)
		{
			return null;
		}
		
		for (Fort fort : _forts)
		{
			if (fort.getOwnerClan() == clan)
			{
				return fort;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a {@code Fort} object based on its name.<br>
	 * The search is case-insensitive and ignores leading or trailing spaces.<br>
	 * Returns {@code null} if no matching fort is found.
	 * @param name The name of the fort to search for.
	 * @return The matching {@code Fort} object, or {@code null}.
	 */
	public Fort getFort(String name)
	{
		for (Fort fort : _forts)
		{
			if (fort.getName().equalsIgnoreCase(name.trim()))
			{
				return fort;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a {@code Fort} based on its coordinates.<br>
	 * This method checks if any existing fort contains the specified location.
	 * @param x The x-coordinate of the position.
	 * @param y The y-coordinate of the position.
	 * @param z The z-coordinate of the position.
	 * @return The {@code Fort} at the location, or {@code null} if no fort is found.
	 */
	public Fort getFort(int x, int y, int z)
	{
		for (Fort fort : _forts)
		{
			if (fort.checkIfInZone(x, y, z))
			{
				return fort;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code Fort} located at the current position of a given object.<br>
	 * This method uses the coordinates of the {@code activeObject} to perform the lookup.
	 * @param activeObject The {@code WorldObject} used to determine the search location.
	 * @return The {@code Fort} found at those coordinates, or {@code null} if none exists.
	 */
	public Fort getFort(WorldObject activeObject)
	{
		return getFort(activeObject.getX(), activeObject.getY(), activeObject.getZ());
	}
	
	/**
	 * Retrieves the position of a fort in the internal list.<br>
	 * This method searches for a fort that matches the provided {@code fortId}.<br>
	 * It returns the index if found, or -1 if no match exists.
	 * @param fortId The unique identifier of the fort to locate.
	 * @return The zero-based index of the fort in the list, or -1 if not found.
	 */
	public int getFortIndex(int fortId)
	{
		Fort fort;
		for (int i = 0; i < _forts.size(); i++)
		{
			fort = _forts.get(i);
			if ((fort != null) && (fort.getResidenceId() == fortId))
			{
				return i;
			}
		}
		
		return -1;
	}
	
	/**
	 * Retrieves the index of the fort closest to a specific object.<br>
	 * This method uses the coordinates of the {@code WorldObject}.<br>
	 * It returns the position in the internal list of forts.
	 * @param activeObject The {@code WorldObject} used to determine the location.
	 * @return The index of the fort associated with the object's location.
	 */
	public int getFortIndex(WorldObject activeObject)
	{
		return getFortIndex(activeObject.getX(), activeObject.getY(), activeObject.getZ());
	}
	
	/**
	 * Finds the index of a {@code Fort} at specific coordinates.<br>
	 * It checks if any fort contains the provided {@code x}, {@code y}, and {@code z} positions.
	 * @param x The x-coordinate of the location.
	 * @param y The y-coordinate of the location.
	 * @param z The z-coordinate of the location.
	 * @return The index of the fort in the list, or -1 if no fort is found.
	 */
	public int getFortIndex(int x, int y, int z)
	{
		Fort fort;
		for (int i = 0; i < _forts.size(); i++)
		{
			fort = _forts.get(i);
			if ((fort != null) && fort.checkIfInZone(x, y, z))
			{
				return i;
			}
		}
		
		return -1;
	}
	
	/**
	 * Retrieves a list of all active forts.<br>
	 * This method returns the internal collection of {@code Fort} objects.
	 * @return A {@code List} containing all {@code Fort} instances.
	 */
	public List<Fort> getForts()
	{
		return _forts;
	}
	
	/**
	 * Loads all fortress data from the database.<br>
	 * Populates the internal map with {@code Fort} objects.<br>
	 * Initializes siege guards for every loaded fort.
	 */
	public void loadInstances()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT id FROM fort ORDER BY id"))
		{
			while (rs.next())
			{
				_forts.add(new Fort(rs.getInt("id")));
			}
			
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _forts.size() + " fortress");
			for (Fort fort : _forts)
			{
				fort.getSiege().getSiegeGuardManager().loadSiegeGuard();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: loadFortData(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * This method activates all loaded fort instances.<br>
	 * It iterates through the internal collection of {@code Fort} objects.<br>
	 * Each instance calls its own {@code activateInstance()} method.
	 */
	public void activateInstances()
	{
		for (Fort fort : _forts)
		{
			fort.activateInstance();
		}
	}
	
	/**
	 * Provides access to the singleton instance of {@code FortManager}.<br>
	 * Use this method to get the global manager for fort-related operations.
	 * @return The single instance of {@code FortManager}.
	 */
	public static FortManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final FortManager INSTANCE = new FortManager();
	}
}
