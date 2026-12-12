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
package org.l2jmobius.gameserver.data.sql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.residences.AuctionableHall;
import org.l2jmobius.gameserver.entity.residences.ClanHall;
import org.l2jmobius.gameserver.entity.residences.ClanHallAuction;
import org.l2jmobius.gameserver.entity.zone.type.ClanHallZone;
import org.l2jmobius.gameserver.managers.CHSiegeManager;
import org.l2jmobius.gameserver.managers.ClanHallAuctionManager;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class loads and tracks every clan hall in the world.<br>
 * It maintains registries for owned and free auctionable halls while providing spatial and ownership lookups. It serves as a central repository for all clan halls, including conquerable siegable ones.
 * @author Steuf, Mobius
 */
public class ClanHallTable
{
	protected static final Logger LOGGER = Logger.getLogger(ClanHallTable.class.getName());
	
	// Auctionable clan halls partitioned by ownership state.
	private final Map<Integer, AuctionableHall> _ownedClanHalls = new ConcurrentHashMap<>();
	private final Map<Integer, AuctionableHall> _freeClanHalls = new ConcurrentHashMap<>();
	private final Map<Integer, AuctionableHall> _allAuctionableClanHalls = new ConcurrentHashMap<>();
	// Aggregate registry of every clan hall, including conquerable halls registered by CHSiegeManager.
	private final Map<Integer, ClanHall> _allClanHalls = new ConcurrentHashMap<>();
	// Load state flag.
	private boolean _loaded = false;
	
	/**
	 * Checks if the data has been loaded into memory.<br>
	 * Returns {@code true} if the table is ready for use.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean indicating the loading status
	 */
	public boolean loaded()
	{
		return _loaded;
	}
	
	/**
	 * Initializes a new instance of the {@code ClanHallTable}.<br>
	 * This constructor triggers the initial loading of all clan hall data.
	 */
	protected ClanHallTable()
	{
		load();
	}
	
	/**
	 * Loads all clan hall data from the database.<br>
	 * Populates internal maps for owned and free auctionable halls.<br>
	 * Initializes auctioneers for eligible unowned halls.<br>
	 * Sets the {@code _loaded} flag to {@code true} upon successful completion.
	 */
	private void load()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement statement = con.createStatement();
			ResultSet rs = statement.executeQuery("SELECT * FROM clanhall ORDER BY id"))
		{
			int id;
			int ownerId;
			int lease;
			while (rs.next())
			{
				final StatSet set = new StatSet();
				id = rs.getInt("id");
				ownerId = rs.getInt("ownerId");
				lease = rs.getInt("lease");
				set.set("id", id);
				set.set("name", rs.getString("name"));
				set.set("ownerId", ownerId);
				set.set("lease", lease);
				set.set("desc", rs.getString("desc"));
				set.set("location", rs.getString("location"));
				set.set("paidUntil", rs.getLong("paidUntil"));
				set.set("grade", rs.getInt("Grade"));
				set.set("paid", rs.getBoolean("paid"));
				
				final AuctionableHall hall = new AuctionableHall(set);
				_allAuctionableClanHalls.put(id, hall);
				addClanHall(hall);
				
				if (hall.getOwnerId() > 0)
				{
					_ownedClanHalls.put(id, hall);
					continue;
				}
				
				_freeClanHalls.put(id, hall);
				
				// Spawn an auctioneer for unowned, leasable halls that are not already up for auction.
				if ((ClanHallAuctionManager.getInstance().getAuction(id) == null) && (lease > 0))
				{
					ClanHallAuctionManager.getInstance().initNPC(id);
				}
			}
			
			final String simpleName = getClass().getSimpleName();
			LOGGER.info(simpleName + ": Loaded " + _ownedClanHalls.size() + " owned clan halls.");
			LOGGER.info(simpleName + ": Loaded " + _freeClanHalls.size() + " free clan halls.");
			_loaded = true;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to load clan halls: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves all registered clan halls.<br>
	 * This method returns a map of every {@code ClanHall} in the game world.
	 * @return A {@code Map} where the key is the unique ID and the value is the {@code ClanHall} object.
	 */
	public Map<Integer, ClanHall> getAllClanHalls()
	{
		return _allClanHalls;
	}
	
	/**
	 * Retrieves a map of all currently free clan halls.<br>
	 * These are auctionable halls that do not have an owner.
	 * @return A {@code Map} where the key is the hall ID and the value is the {@code AuctionableHall}.
	 */
	public Map<Integer, AuctionableHall> getFreeClanHalls()
	{
		return _freeClanHalls;
	}
	
	/**
	 * Retrieves all auctionable halls that are currently owned by a clan.
	 * @return A {@code Map} where the key is the hall ID and the value is the {@code AuctionableHall}.
	 */
	public Map<Integer, AuctionableHall> getClanHalls()
	{
		return _ownedClanHalls;
	}
	
	/**
	 * Retrieves all halls that are eligible for auction.<br>
	 * This includes both owned and free {@code AuctionableHall} instances.
	 * @return A {@code Map} where the key is the hall ID and the value is the {@code AuctionableHall}.
	 */
	public Map<Integer, AuctionableHall> getAllAuctionableClanHalls()
	{
		return _allAuctionableClanHalls;
	}
	
	/**
	 * Adds a new {@code ClanHall} to the internal registry.<br>
	 * This method stores the hall using its unique ID as the key.
	 * @param hall The {@code ClanHall} object to be added.
	 */
	public void addClanHall(ClanHall hall)
	{
		_allClanHalls.put(hall.getId(), hall);
	}
	
	/**
	 * Checks if a specific clan hall is currently free.<br>
	 * It looks for the {@code clanHallId} in the internal registry of free halls.
	 * @param clanHallId The unique identifier of the clan hall to check.
	 * @return {@code true} if the hall is free, otherwise {@code false}.
	 */
	public boolean isFree(int clanHallId)
	{
		return _freeClanHalls.containsKey(clanHallId);
	}
	
	/**
	 * Marks a specific clan hall as free.<br>
	 * This method removes the hall from the owned collection and adds it to the free collection.<br>
	 * It also clears the hideout ID of the owner if the owner still exists.
	 * @param clanHallId The unique identifier of the clan hall to be freed.
	 */
	public synchronized void setFree(int clanHallId)
	{
		final AuctionableHall hall = _ownedClanHalls.remove(clanHallId);
		if (hall == null)
		{
			return;
		}
		
		_freeClanHalls.put(clanHallId, hall);
		
		// Owner clan may have been destroyed before the hall is freed.
		final Clan owner = ClanTable.getInstance().getClan(hall.getOwnerId());
		if (owner != null)
		{
			owner.setHideoutId(0);
		}
		
		hall.free();
	}
	
	/**
	 * Sets the owner of a specific clan hall.<br>
	 * This method updates the ownership status in the internal registry.<br>
	 * It handles moving a hall from the free list to the owned list if necessary.
	 * @param clanHallId The unique identifier for the clan hall.
	 * @param clan The {@code Clan} object that will own the hall.
	 */
	public synchronized void setOwner(int clanHallId, Clan clan)
	{
		AuctionableHall hall = _ownedClanHalls.get(clanHallId);
		if (hall != null)
		{
			// Hall already owned; free the previous owner before reassigning.
			final Clan previousOwner = ClanTable.getInstance().getClan(hall.getOwnerId());
			if (previousOwner != null)
			{
				previousOwner.setHideoutId(0);
			}
			
			hall.free();
		}
		else
		{
			hall = _freeClanHalls.remove(clanHallId);
			if (hall == null)
			{
				return;
			}
			
			_ownedClanHalls.put(clanHallId, hall);
		}
		
		// A clan that gets a clan hall loses its bid on another one, refunded minus the tax.
		final ClanHallAuction auction = ClanHallAuctionManager.getInstance().getAuction(clan.getAuctionBiddedAt());
		if (auction != null)
		{
			auction.cancelBid(clan.getId());
		}
		
		clan.setHideoutId(clanHallId);
		hall.setOwner(clan);
	}
	
	/**
	 * Retrieves a {@code ClanHall} object using its unique identifier.<br>
	 * This method looks up the hall in the internal registry.
	 * @param clanHallId The unique ID of the clan hall to find.
	 * @return The {@code ClanHall} associated with the provided ID, or {@code null} if not found.
	 */
	public ClanHall getClanHallById(int clanHallId)
	{
		return _allClanHalls.get(clanHallId);
	}
	
	/**
	 * Retrieves an {@code AuctionableHall} using its unique identifier.<br>
	 * This method looks up the hall in the internal registry.
	 * @param clanHallId The unique ID of the clan hall to find.
	 * @return The {@code AuctionableHall} associated with the provided ID, or {@code null} if not found.
	 */
	public AuctionableHall getAuctionableHallById(int clanHallId)
	{
		return _allAuctionableClanHalls.get(clanHallId);
	}
	
	/**
	 * Finds a {@code ClanHall} at the specified coordinates.<br>
	 * It checks all registered halls to see if they contain the given position.
	 * @param x The X coordinate.
	 * @param y The Y coordinate.
	 * @param z The Z coordinate.
	 * @return The {@code ClanHall} at the location, or {@code null} if none is found.
	 */
	public ClanHall getClanHall(int x, int y, int z)
	{
		for (ClanHall hall : _allClanHalls.values())
		{
			if (hall.checkIfInZone(x, y, z))
			{
				return hall;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code ClanHall} at the location of a specific object.<br>
	 * This method uses the coordinates of the provided {@code WorldObject}.
	 * @param activeObject The {@code WorldObject} used to determine the current position.
	 * @return The {@code ClanHall} located at the object's position, or {@code null} if none exists.
	 */
	public ClanHall getClanHall(WorldObject activeObject)
	{
		return getClanHall(activeObject.getX(), activeObject.getY(), activeObject.getZ());
	}
	
	/**
	 * Finds an {@code AuctionableHall} near a specific location.<br>
	 * It searches through both owned and free halls within the given distance.
	 * @param x The x-coordinate of the search center.
	 * @param y The y-coordinate of the search center.
	 * @param maxDist The maximum distance to search from the coordinates.
	 * @return The first {@code AuctionableHall} found, or {@code null} if none exist.
	 */
	public AuctionableHall getNearbyClanHall(int x, int y, int maxDist)
	{
		ClanHallZone zone = null;
		for (Entry<Integer, AuctionableHall> entry : _ownedClanHalls.entrySet())
		{
			final AuctionableHall hall = entry.getValue();
			zone = hall.getZone();
			if ((zone != null) && (zone.getDistanceToZone(x, y) < maxDist))
			{
				return hall;
			}
		}
		
		for (Entry<Integer, AuctionableHall> entry : _freeClanHalls.entrySet())
		{
			final AuctionableHall hall = entry.getValue();
			zone = hall.getZone();
			if ((zone != null) && (zone.getDistanceToZone(x, y) < maxDist))
			{
				return hall;
			}
		}
		
		return null;
	}
	
	/**
	 * Finds a {@code ClanHall} near the specified coordinates.<br>
	 * It checks all registered halls to see if they are within the maximum distance.
	 * @param x The x-coordinate of the search center.
	 * @param y The y-coordinate of the search center.
	 * @param maxDist The maximum distance to search from the coordinates.
	 * @return The first {@code ClanHall} found within range, or {@code null} if none exist.
	 */
	public ClanHall getNearbyAbstractHall(int x, int y, int maxDist)
	{
		ClanHallZone zone = null;
		for (Entry<Integer, ClanHall> entry : _allClanHalls.entrySet())
		{
			final ClanHall hall = entry.getValue();
			zone = hall.getZone();
			if ((zone != null) && (zone.getDistanceToZone(x, y) < maxDist))
			{
				return hall;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code AuctionableHall} owned by a specific clan.<br>
	 * It searches through all owned halls to find a match for the {@code Clan}.
	 * @param clan The {@code Clan} that owns the hall.
	 * @return The {@code AuctionableHall} belonging to the clan, or {@code null} if none is found.
	 */
	public AuctionableHall getClanHallByOwner(Clan clan)
	{
		final int clanId = clan.getId();
		for (Entry<Integer, AuctionableHall> entry : _ownedClanHalls.entrySet())
		{
			final AuctionableHall hall = entry.getValue();
			if (clanId == hall.getOwnerId())
			{
				return hall;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code ClanHall} owned by a specific clan.<br>
	 * This method searches through both auctionable and conquerable halls.<br>
	 * It returns {@code null} if no hall is found for the given owner.
	 * @param clan The {@code Clan} object to check for ownership.
	 * @return The {@code ClanHall} owned by the clan, or {@code null}.
	 */
	public ClanHall getAbstractHallByOwner(Clan clan)
	{
		final int clanId = clan.getId();
		// Separate loops to avoid iterating over free clan halls.
		for (Entry<Integer, AuctionableHall> entry : _ownedClanHalls.entrySet())
		{
			final AuctionableHall hall = entry.getValue();
			if (clanId == hall.getOwnerId())
			{
				return hall;
			}
		}
		
		for (Entry<Integer, SiegableHall> entry : CHSiegeManager.getInstance().getConquerableHalls().entrySet())
		{
			final SiegableHall hall = entry.getValue();
			if (clanId == hall.getOwnerId())
			{
				return hall;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the singleton instance of {@code ClanHallTable}.<br>
	 * This provides a global access point to the clan hall registry.
	 * @return The single shared instance of {@code ClanHallTable}.
	 */
	public static ClanHallTable getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final ClanHallTable INSTANCE = new ClanHallTable();
	}
}
