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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.siege.Castle;

/**
 * Manages the spawning and behavior of siege guards within castles.<br>
 * This class handles the lifecycle of {@code Defender} entities during siege events.
 */
public class SiegeGuardManager
{
	private static final Logger LOGGER = Logger.getLogger(SiegeGuardManager.class.getName());
	
	private final Castle _castle;
	private final List<Spawn> _siegeGuardSpawn = new ArrayList<>();
	
	/**
	 * Creates a new instance of {@code SiegeGuardManager}.<br>
	 * This constructor initializes the manager with a specific {@code Castle}.
	 * @param castle The {@code Castle} associated with this manager.
	 */
	public SiegeGuardManager(Castle castle)
	{
		_castle = castle;
	}
	
	/**
	 * Adds a new siege guard to the castle.<br>
	 * This method uses the current position and heading of the {@code Player}.<br>
	 * It will not perform any action if the {@code player} is {@code null}.
	 * @param player The {@code Player} whose location will be used for the spawn.
	 * @param npcId The unique identifier for the NPC to be spawned.
	 */
	public void addSiegeGuard(Player player, int npcId)
	{
		if (player == null)
		{
			return;
		}
		
		addSiegeGuard(player.getX(), player.getY(), player.getZ(), player.getHeading(), npcId);
	}
	
	/**
	 * Adds a new siege guard to the castle.<br>
	 * This method saves the guard's position and orientation to the database.
	 * @param x The X coordinate of the spawn location.
	 * @param y The Y coordinate of the spawn location.
	 * @param z The Z coordinate of the spawn location.
	 * @param heading The direction the guard faces.
	 * @param npcId The unique identifier for the NPC type.
	 */
	public void addSiegeGuard(int x, int y, int z, int heading, int npcId)
	{
		saveSiegeGuard(x, y, z, heading, npcId, 0);
	}
	
	/**
	 * This method hires a mercenary for a specific {@code Player}.<br>
	 * It uses the current position and heading of the {@code Player} to spawn the NPC.<br>
	 * If the {@code Player} is {@code null}, the method does nothing.
	 * @param player The {@code Player} who is hiring the mercenary.
	 * @param npcId The unique identifier for the NPC type to be hired.
	 */
	public void hireMerc(Player player, int npcId)
	{
		if (player == null)
		{
			return;
		}
		
		hireMerc(player.getX(), player.getY(), player.getZ(), player.getHeading(), npcId);
	}
	
	/**
	 * This method hires a mercenary at a specific location.<br>
	 * It saves the new mercenary to the database with an active status.
	 * @param x The X coordinate of the spawn point.
	 * @param y The Y coordinate of the spawn point.
	 * @param z The Z coordinate of the spawn point.
	 * @param heading The direction the mercenary faces.
	 * @param npcId The unique identifier for the NPC type.
	 */
	public void hireMerc(int x, int y, int z, int heading, int npcId)
	{
		saveSiegeGuard(x, y, z, heading, npcId, 1);
	}
	
	/**
	 * Removes a specific hired mercenary from the database.<br>
	 * This method deletes the record based on its unique location and ID.
	 * @param npcId The unique identifier of the NPC to remove.
	 * @param x The X coordinate of the NPC.
	 * @param y The Y coordinate of the NPC.
	 * @param z The Z coordinate of the NPC.
	 */
	public void removeMerc(int npcId, int x, int y, int z)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("Delete From castle_siege_guards Where npcId = ? And x = ? AND y = ? AND z = ? AND isHired = 1"))
		{
			ps.setInt(1, npcId);
			ps.setInt(2, x);
			ps.setInt(3, y);
			ps.setInt(4, z);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error deleting hired siege guard at " + x + ',' + y + ',' + z + ": " + e.getMessage(), e);
		}
	}
	
	/**
	 * Removes all hired siege guards from the database.<br>
	 * This method targets records where {@code isHired} is equal to {@code 1}.<br>
	 * It uses the {@code residenceId} of the current {@code Castle} to filter the deletion.
	 */
	public void removeMercs()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("Delete From castle_siege_guards Where castleId = ? And isHired = 1"))
		{
			ps.setInt(1, _castle.getResidenceId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error deleting hired siege guard for castle " + _castle.getName() + ": " + e.getMessage(), e);
		}
	}
	
	/**
	 * Spawns the siege guards for the current {@code Castle}.<br>
	 * This method loads all saved spawns and initializes them.<br>
	 * It checks if the castle is owned to determine hiring limits.
	 */
	public void spawnSiegeGuard()
	{
		try
		{
			int hiredCount = 0;
			final int hiredMax = MercTicketManager.getInstance().getMaxAllowedMerc(_castle.getResidenceId());
			final boolean isHired = _castle.getOwnerId() > 0;
			loadSiegeGuard();
			for (Spawn spawn : _siegeGuardSpawn)
			{
				if (spawn != null)
				{
					spawn.init();
					if (isHired)
					{
						spawn.stopRespawn();
						if (++hiredCount > hiredMax)
						{
							return;
						}
					}
					else if (spawn.getRespawnDelay() == 0)
					{
						spawn.stopRespawn();
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error spawning siege guards for castle " + _castle.getName(), e);
		}
	}
	
	/**
	 * Removes all active siege guards from the game world.<br>
	 * This method stops respawning for each spawn point in {@code _siegeGuardSpawn}.<br>
	 * It deletes the last spawned entity and clears the internal list.
	 */
	public void unspawnSiegeGuard()
	{
		for (Spawn spawn : _siegeGuardSpawn)
		{
			if ((spawn != null) && (spawn.getLastSpawn() != null))
			{
				spawn.stopRespawn();
				spawn.getLastSpawn().deleteMe();
			}
		}
		
		_siegeGuardSpawn.clear();
	}
	
	/**
	 * Loads the siege guards from the database.<br>
	 * It fetches all records associated with the current {@code Castle}.<br>
	 * The results are added to the internal {@code _siegeGuardSpawn} list.
	 */
	private void loadSiegeGuard()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM castle_siege_guards Where castleId = ? And isHired = ?"))
		{
			ps.setInt(1, _castle.getResidenceId());
			ps.setInt(2, _castle.getOwnerId() > 0 ? 1 : 0);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final Spawn spawn = new Spawn(rs.getInt("npcId"));
					spawn.setAmount(1);
					spawn.setXYZ(rs.getInt("x"), rs.getInt("y"), rs.getInt("z"));
					spawn.setHeading(rs.getInt("heading"));
					spawn.setRespawnDelay(rs.getInt("respawnDelay"));
					spawn.setLocationId(0);
					
					_siegeGuardSpawn.add(spawn);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error loading siege guard for castle " + _castle.getName() + ": " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves a new siege guard to the database.<br>
	 * This method inserts the guard's coordinates and properties into the {@code castle_siege_guards} table.
	 * @param x The X coordinate of the guard.
	 * @param y The Y coordinate of the guard.
	 * @param z The Z coordinate of the guard.
	 * @param heading The facing direction of the guard.
	 * @param npcId The unique identifier for the NPC type.
	 * @param isHire A flag indicating if the guard is hired.
	 */
	private void saveSiegeGuard(int x, int y, int z, int heading, int npcId, int isHire)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("Insert Into castle_siege_guards (castleId, npcId, x, y, z, heading, respawnDelay, isHired) Values (?, ?, ?, ?, ?, ?, ?, ?)"))
		{
			ps.setInt(1, _castle.getResidenceId());
			ps.setInt(2, npcId);
			ps.setInt(3, x);
			ps.setInt(4, y);
			ps.setInt(5, z);
			ps.setInt(6, heading);
			ps.setInt(7, isHire == 1 ? 0 : 600);
			ps.setInt(8, isHire);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error adding siege guard for castle " + _castle.getName() + ": " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the {@code Castle} associated with this manager.<br>
	 * This method returns the current siege castle object.
	 * @return The {@code Castle} instance.
	 */
	public Castle getCastle()
	{
		return _castle;
	}
	
	/**
	 * Retrieves the list of current siege guard spawn locations.<br>
	 * This method returns all {@code Spawn} objects associated with the castle.
	 * @return a {@code List} of {@code Spawn} objects.
	 */
	public List<Spawn> getSiegeGuardSpawn()
	{
		return _siegeGuardSpawn;
	}
}
