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
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.zone.type.BossZone;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the lifecycle and state of {@code GrandBoss} entities.<br>
 * This class handles the spawning, tracking, and data management for all grand bosses in the game world.
 * @author DaRkRaGe, Emperorc
 */
public class GrandBossManager
{
	// SQL queries
	private static final String DELETE_GRAND_BOSS_LIST = "DELETE FROM grandboss_list";
	private static final String INSERT_GRAND_BOSS_LIST = "INSERT INTO grandboss_list (player_id,zone) VALUES (?,?)";
	private static final String UPDATE_GRAND_BOSS_DATA = "UPDATE grandboss_data set loc_x = ?, loc_y = ?, loc_z = ?, heading = ?, respawn_time = ?, currentHP = ?, currentMP = ?, status = ? where boss_id = ?";
	private static final String UPDATE_GRAND_BOSS_DATA2 = "UPDATE grandboss_data set status = ? where boss_id = ?";
	
	protected static final Logger LOGGER = Logger.getLogger(GrandBossManager.class.getName());
	
	protected static final Map<Integer, GrandBoss> BOSSES = new ConcurrentHashMap<>();
	
	protected static Map<Integer, StatSet> _storedInfo = new HashMap<>();
	
	private final Map<Integer, Integer> _bossStatus = new ConcurrentHashMap<>();
	
	private final Map<Integer, BossZone> _zones = new ConcurrentHashMap<>();
	
	/**
	 * Initializes the {@code GrandBossManager}.<br>
	 * This constructor calls the internal {@code init()} method.<br>
	 * It prepares the manager for use by loading necessary data.
	 */
	protected GrandBossManager()
	{
		init();
	}
	
	/**
	 * Initializes the manager by loading data from the database.<br>
	 * It populates the internal maps with boss information for faster access.<br>
	 * This method also schedules a periodic task to save data every 5 minutes.
	 */
	private void init()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * from grandboss_data ORDER BY boss_id"))
		{
			while (rs.next())
			{
				// Read all info from DB, and store it for AI to read and decide what to do.
				// faster than accessing DB in real time
				final StatSet info = new StatSet();
				final int bossId = rs.getInt("boss_id");
				info.set("loc_x", rs.getInt("loc_x"));
				info.set("loc_y", rs.getInt("loc_y"));
				info.set("loc_z", rs.getInt("loc_z"));
				info.set("heading", rs.getInt("heading"));
				info.set("respawn_time", rs.getLong("respawn_time"));
				info.set("currentHP", rs.getDouble("currentHP"));
				info.set("currentMP", rs.getDouble("currentMP"));
				final int status = rs.getInt("status");
				_bossStatus.put(bossId, status);
				_storedInfo.put(bossId, info);
				final String templateName = NpcData.getInstance().getTemplate(bossId).getName();
				LOGGER.info(getClass().getSimpleName() + ": " + templateName + "(" + bossId + ") status is " + status + ".");
				if (status > 0)
				{
					LOGGER.info(getClass().getSimpleName() + ": Next spawn date of " + templateName + " is " + new Date(info.getLong("respawn_time")) + ".");
				}
			}
			
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _storedInfo.size() + " Instances");
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load grandboss_data table: " + e.getMessage(), e);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error while initializing GrandBossManager: " + e.getMessage(), e);
		}
		
		ThreadPool.scheduleAtFixedRate(this::storeMe, 5 * 60 * 1000, 5 * 60 * 1000);
	}
	
	/**
	 * Initializes the grand boss zones from the database.<br>
	 * This method loads player IDs into their respective {@code BossZone} objects.<br>
	 * It populates the allowed players list for each zone based on the {@code grandboss_list} table.
	 */
	public void initZones()
	{
		final Map<Integer, List<Integer>> zones = new HashMap<>();
		for (Integer zoneId : _zones.keySet())
		{
			zones.put(zoneId, new ArrayList<>());
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * from grandboss_list ORDER BY player_id"))
		{
			while (rs.next())
			{
				zones.get(rs.getInt("zone")).add(rs.getInt("player_id"));
			}
			
			LOGGER.info(getClass().getSimpleName() + ": Initialized " + _zones.size() + " Grand Boss Zones");
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load grandboss_list table: " + e.getMessage(), e);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error while initializing GrandBoss zones: " + e.getMessage(), e);
		}
		
		for (Entry<Integer, BossZone> e : _zones.entrySet())
		{
			e.getValue().setAllowedPlayers(zones.get(e.getKey()));
		}
		
		zones.clear();
	}
	
	/**
	 * Adds a new {@code BossZone} to the internal list of zones.<br>
	 * This method registers the zone using its unique ID.
	 * @param zone The {@code BossZone} object to be added.
	 */
	public void addZone(BossZone zone)
	{
		_zones.put(zone.getId(), zone);
	}
	
	/**
	 * Retrieves a {@code BossZone} based on the provided ID.<br>
	 * This method looks up the zone in the internal map.
	 * @param zoneId The unique identifier for the zone.
	 * @return The {@code BossZone} associated with the ID, or {@code null} if not found.
	 */
	public BossZone getZone(int zoneId)
	{
		return _zones.get(zoneId);
	}
	
	/**
	 * Finds the {@code BossZone} that contains a specific creature.<br>
	 * It checks all registered zones to see if the {@code creature} is inside.
	 * @param creature The {@code Creature} to check for zone membership.
	 * @return The matching {@code BossZone}, or {@code null} if no zone is found.
	 */
	public BossZone getZone(Creature creature)
	{
		for (BossZone zone : _zones.values())
		{
			if (zone.isCharacterInZone(creature))
			{
				return zone;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code BossZone} at a specific location.<br>
	 * This method uses the coordinates from the provided {@code Location}.
	 * @param loc The {@code Location} to check for a zone.
	 * @return The {@code BossZone} found at that location, or {@code null} if none exists.
	 */
	public BossZone getZone(Location loc)
	{
		return getZone(loc.getX(), loc.getY(), loc.getZ());
	}
	
	/**
	 * Finds the {@code BossZone} at a specific set of coordinates.<br>
	 * It checks all registered zones to see if they contain the given position.
	 * @param x The X coordinate.
	 * @param y The Y coordinate.
	 * @param z The Z coordinate.
	 * @return The {@code BossZone} containing the coordinates, or {@code null} if none is found.
	 */
	public BossZone getZone(int x, int y, int z)
	{
		for (BossZone zone : _zones.values())
		{
			if (zone.isInsideZone(x, y, z))
			{
				return zone;
			}
		}
		
		return null;
	}
	
	/**
	 * Checks if a specific object is located within a zone of a certain type.<br>
	 * It retrieves the zone at the object's coordinates and compares its name.
	 * @param zoneType The name of the zone type to check for.
	 * @param obj The {@code WorldObject} to verify the location of.
	 * @return {@code true} if the object is in a matching zone, otherwise {@code false}.
	 */
	public boolean checkIfInZone(String zoneType, WorldObject obj)
	{
		final BossZone temp = getZone(obj.getX(), obj.getY(), obj.getZ());
		return (temp != null) && temp.getName().equalsIgnoreCase(zoneType);
	}
	
	/**
	 * Checks if a {@code Player} is currently inside a valid zone.<br>
	 * It verifies that the {@code Player} object is not {@code null}.<br>
	 * It also checks if the coordinates of the {@code Player} belong to any zone.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the {@code Player} is in a zone, otherwise {@code false}.
	 */
	public boolean checkIfInZone(Player player)
	{
		return (player != null) && (getZone(player.getX(), player.getY(), player.getZ()) != null);
	}
	
	/**
	 * Retrieves the current status of a specific boss.<br>
	 * This method looks up the value in the internal status map.
	 * @param bossId The unique identifier for the boss.
	 * @return The integer status associated with the given {@code bossId}.
	 */
	public int getStatus(int bossId)
	{
		return _bossStatus.get(bossId);
	}
	
	/**
	 * Updates the current status of a specific grand boss.<br>
	 * This method saves the new value to the internal map and the database.
	 * @param bossId The unique identifier for the boss.
	 * @param status The new status value to assign.
	 */
	public void setStatus(int bossId, int status)
	{
		_bossStatus.put(bossId, status);
		LOGGER.info(getClass().getSimpleName() + ": Updated " + NpcData.getInstance().getTemplate(bossId).getName() + "(" + bossId + ") status to " + status);
		updateDb(bossId, true);
	}
	
	/**
	 * Adds a new {@code GrandBoss} to the manager.<br>
	 * This method updates the internal map of active bosses.<br>
	 * It checks if the provided {@code boss} is not {@code null}.
	 * @param boss The {@code GrandBoss} instance to add.
	 */
	public void addBoss(GrandBoss boss)
	{
		if (boss != null)
		{
			BOSSES.put(boss.getId(), boss);
		}
	}
	
	/**
	 * Retrieves a {@code GrandBoss} object based on its unique ID.<br>
	 * This method looks up the boss in the internal manager map.<br>
	 * It returns {@code null} if no boss is found for the given ID.
	 * @param bossId The unique identifier of the boss to retrieve.
	 * @return The {@code GrandBoss} instance, or {@code null} if not found.
	 */
	public GrandBoss getBoss(int bossId)
	{
		return BOSSES.get(bossId);
	}
	
	/**
	 * Retrieves the {@code StatSet} for a specific boss.<br>
	 * This method looks up the data using the provided {@code bossId}.<br>
	 * It returns {@code null} if no stats are found.
	 * @param bossId The unique identifier of the boss.
	 * @return The {@code StatSet} associated with the boss, or {@code null}.
	 */
	public StatSet getStatSet(int bossId)
	{
		return _storedInfo.get(bossId);
	}
	
	/**
	 * Updates the statistics for a specific boss.<br>
	 * This method saves the {@code StatSet} data to the internal map.<br>
	 * It also triggers a database update for the provided {@code bossId}.
	 * @param bossId The unique identifier of the boss.
	 * @param info The new {@code StatSet} information to apply.
	 */
	public void setStatSet(int bossId, StatSet info)
	{
		_storedInfo.put(bossId, info);
		updateDb(bossId, false);
	}
	
	/**
	 * Saves the current state of all grand bosses to the database.<br>
	 * This method iterates through {@code _storedInfo} and updates their coordinates, health, and status.<br>
	 * It returns {@code true} if the operation succeeds.<br>
	 * It returns {@code false} if a {@code SQLException} occurs during the process.
	 * @return {@code true} if the data was saved successfully; {@code false} otherwise.
	 */
	public boolean storeMe()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement())
		{
			s.executeUpdate(DELETE_GRAND_BOSS_LIST);
			
			try (PreparedStatement insert = con.prepareStatement(INSERT_GRAND_BOSS_LIST))
			{
				for (Entry<Integer, BossZone> e : _zones.entrySet())
				{
					final List<Integer> list = e.getValue().getAllowedPlayers();
					if ((list == null) || list.isEmpty())
					{
						continue;
					}
					
					for (Integer player : list)
					{
						insert.setInt(1, player);
						insert.setInt(2, e.getKey());
						insert.executeUpdate();
						insert.clearParameters();
					}
				}
			}
			
			for (Entry<Integer, StatSet> e : _storedInfo.entrySet())
			{
				final GrandBoss boss = BOSSES.get(e.getKey());
				final StatSet info = e.getValue();
				if ((boss == null) || (info == null))
				{
					try (PreparedStatement update = con.prepareStatement(UPDATE_GRAND_BOSS_DATA2))
					{
						update.setInt(1, _bossStatus.get(e.getKey()));
						update.setInt(2, e.getKey());
						update.executeUpdate();
						update.clearParameters();
					}
				}
				else
				{
					try (PreparedStatement update = con.prepareStatement(UPDATE_GRAND_BOSS_DATA))
					{
						update.setInt(1, boss.getX());
						update.setInt(2, boss.getY());
						update.setInt(3, boss.getZ());
						update.setInt(4, boss.getHeading());
						update.setLong(5, info.getLong("respawn_time"));
						double hp = boss.getCurrentHp();
						double mp = boss.getCurrentMp();
						if (boss.isDead())
						{
							hp = boss.getMaxHp();
							mp = boss.getMaxMp();
						}
						
						update.setDouble(6, hp);
						update.setDouble(7, mp);
						update.setInt(8, _bossStatus.get(e.getKey()));
						update.setInt(9, e.getKey());
						update.executeUpdate();
						update.clearParameters();
					}
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't store grandbosses to database:" + e.getMessage(), e);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Updates the boss information in the database.<br>
	 * It saves coordinates and stats unless only the status is requested.
	 * @param bossId The unique identifier of the boss to update.
	 * @param statusOnly If {@code true}, only the status field will be updated.
	 */
	private void updateDb(int bossId, boolean statusOnly)
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			final GrandBoss boss = BOSSES.get(bossId);
			final StatSet info = _storedInfo.get(bossId);
			if (statusOnly || (boss == null) || (info == null))
			{
				try (PreparedStatement ps = con.prepareStatement(UPDATE_GRAND_BOSS_DATA2))
				{
					ps.setInt(1, _bossStatus.get(bossId));
					ps.setInt(2, bossId);
					ps.executeUpdate();
				}
			}
			else
			{
				try (PreparedStatement ps = con.prepareStatement(UPDATE_GRAND_BOSS_DATA))
				{
					ps.setInt(1, boss.getX());
					ps.setInt(2, boss.getY());
					ps.setInt(3, boss.getZ());
					ps.setInt(4, boss.getHeading());
					ps.setLong(5, info.getLong("respawn_time"));
					double hp = boss.getCurrentHp();
					double mp = boss.getCurrentMp();
					if (boss.isDead())
					{
						hp = boss.getMaxHp();
						mp = boss.getMaxMp();
					}
					
					ps.setDouble(6, hp);
					ps.setDouble(7, mp);
					ps.setInt(8, _bossStatus.get(bossId));
					ps.setInt(9, bossId);
					ps.executeUpdate();
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't update grandbosses to database:" + e.getMessage(), e);
		}
	}
	
	/**
	 * Performs a cleanup of the manager's internal data.<br>
	 * This method calls {@code storeMe()} to save current progress.<br>
	 * It then clears all entries from the {@code BOSSES}, {@code _storedInfo}, {@code _bossStatus}, and {@code _zones} maps.
	 */
	public void cleanUp()
	{
		storeMe();
		
		BOSSES.clear();
		_storedInfo.clear();
		_bossStatus.clear();
		_zones.clear();
	}
	
	/**
	 * Retrieves all registered boss zones.
	 * @return A {@code Map} where the key is the zone ID and the value is a {@code BossZone}.
	 */
	public Map<Integer, BossZone> getZones()
	{
		return _zones;
	}
	
	/**
	 * Retrieves the singleton instance of the {@code GrandBossManager}.<br>
	 * Use this method to access the global manager for all grand boss logic.
	 * @return The active {@code GrandBossManager} instance.
	 */
	public static GrandBossManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final GrandBossManager INSTANCE = new GrandBossManager();
	}
}
