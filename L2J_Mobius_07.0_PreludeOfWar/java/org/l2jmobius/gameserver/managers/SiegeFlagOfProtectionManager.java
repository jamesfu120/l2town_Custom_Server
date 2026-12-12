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

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.siege.Castle;

/**
 * Manages the logic and state for the {@code SiegeFlagOfProtection}.<br>
 * This class handles how protection flags interact with siege mechanics.<br>
 * It ensures that protected areas are correctly identified during siege events.
 * @author CostyKiller
 */
public class SiegeFlagOfProtectionManager
{
	private static final Logger LOGGER = Logger.getLogger(SiegeFlagOfProtectionManager.class.getName());
	
	private static final Map<Integer, Set<Spawn>> FLAG_SPAWNS = new ConcurrentHashMap<>();
	
	// Flag of Protection NPCs
	private static final int FLAG_GLUDIO = 36741; // 1 Gludio Castle
	private static final int FLAG_DION = 36742; // 2 Dion Castle
	private static final int FLAG_GIRAN = 36743; // 3 Giran Castle
	private static final int FLAG_OREN = 36744; // 4 Oren Castle
	private static final int FLAG_ADEN = 36745; // 5 Aden Castle
	private static final int FLAG_INNADRIL = 36746; // 6 Innadril Castle
	private static final int FLAG_GODDARD = 36747; // 7 Goddard Castle
	private static final int FLAG_RUNE = 36748; // 8 Rune Castle
	private static final int FLAG_SCHUTTGART = 36749; // 9 Schuttgart Castle
	
	// Flag Spawn Positions
	private static final Location[] FLAG_LOC_GLUDIO =
	{
		new Location(-18488, 111080, -2575), // Front
		new Location(-17736, 107272, -2567), // Back
		new Location(-18568, 112328, -2509) // Tower
	};
	private static final Location[] FLAG_LOC_DION =
	{
		new Location(22440, 158632, -2776), // Front
		new Location(21752, 162488, -2764), // Back
		new Location(22536, 157432, -2703) // Tower
	};
	private static final Location[] FLAG_LOC_GIRAN =
	{
		new Location(114840, 144712, -2641), // Front
		new Location(118664, 145432, -2646), // Back
		new Location(113608, 144632, -2576) // Tower
	};
	private static final Location[] FLAG_LOC_OREN =
	{
		new Location(80904, 36824, -2368), // Front
		new Location(84728, 37512, -2364), // Back
		new Location(79672, 36728, -2303) // Tower
	};
	private static final Location[] FLAG_LOC_ADEN =
	{
		new Location(147464, 7240, -472), // Front
		new Location(149608, 8296, -472), // Right
		new Location(145304, 8296, -472), // Left
		new Location(148696, 1832, -472), // Right back
		new Location(146136, 1848, -472) // Left back
	};
	private static final Location[] FLAG_LOC_INNADRIL =
	{
		new Location(116392, 247464, -864), // Front
		new Location(115704, 251272, -862), // Back
		new Location(116488, 246200, -799) // Tower
	};
	private static final Location[] FLAG_LOC_GODDARD =
	{
		new Location(147320, -46072, -2087), // Front
		new Location(148056, -46600, -2386), // Right
		new Location(146888, -46568, -2386) // Left
	};
	private static final Location[] FLAG_LOC_RUNE =
	{
		new Location(15960, -48840, -1072), // Front
		new Location(16616, -50328, -643), // Right
		new Location(16616, -47976, -642), // Left
		new Location(13768, -52120, -961), // Right back
		new Location(13720, -46184, -954) // Left back
	};
	private static final Location[] FLAG_LOC_SCHUTTGART =
	{
		new Location(77704, -150104, -355), // Front
		new Location(78168, -150680, -654), // Right
		new Location(76968, -150632, -654) // Left
	};
	
	/**
	 * Initializes a new instance of the {@code SiegeFlagOfProtectionManager}.<br>
	 * This constructor is protected to restrict instantiation.
	 */
	protected SiegeFlagOfProtectionManager()
	{
	}
	
	/**
	 * Loads the flag for a specific castle.<br>
	 * This method identifies the correct residence ID from the {@code Castle} object.<br>
	 * It then creates a new {@code Spawn} and adds it to the tracked flags.
	 * @param castle The {@code Castle} instance to load the flag for.
	 */
	public void loadFlags(Castle castle)
	{
		Spawn spawn = null;
		final int residenceId = castle.getResidenceId();
		switch (residenceId)
		{
			case 1:
			{
				try
				{
					spawn = new Spawn(FLAG_GLUDIO);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_GLUDIO));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 2:
			{
				try
				{
					spawn = new Spawn(FLAG_DION);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_DION));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 3:
			{
				try
				{
					spawn = new Spawn(FLAG_GIRAN);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_GIRAN));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 4:
			{
				try
				{
					spawn = new Spawn(FLAG_OREN);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_OREN));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 5:
			{
				try
				{
					spawn = new Spawn(FLAG_ADEN);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_ADEN));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 6:
			{
				try
				{
					spawn = new Spawn(FLAG_INNADRIL);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_INNADRIL));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 7:
			{
				try
				{
					spawn = new Spawn(FLAG_GODDARD);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_GODDARD));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 8:
			{
				try
				{
					spawn = new Spawn(FLAG_RUNE);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_RUNE));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
			case 9:
			{
				try
				{
					spawn = new Spawn(FLAG_SCHUTTGART);
					spawn.setXYZ(Quest.getRandomEntry(FLAG_LOC_SCHUTTGART));
					getSpawnedFlags(residenceId).add(spawn);
				}
				catch (ClassNotFoundException | NoSuchMethodException | ClassCastException e)
				{
					LOGGER.log(Level.WARNING, "loadFlags: ", e);
				}
				break;
			}
		}
	}
	
	/**
	 * Spawns the flag of protection for a specific castle.<br>
	 * This method loads the flag data and triggers the spawn process.<br>
	 * It handles errors by logging them to the server log.
	 * @param castle The {@code Castle} object for which to spawn the flag.
	 */
	public void spawnFlag(Castle castle)
	{
		try
		{
			loadFlags(castle);
			
			for (Spawn spawn : getSpawnedFlags(castle.getResidenceId()))
			{
				if (spawn != null)
				{
					spawn.doSpawn();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error spawning flag of protection for castle " + castle.getName(), e);
		}
	}
	
	/**
	 * Removes the protection flag from a specific castle.<br>
	 * This method stops respawning and kills any active flag NPCs.<br>
	 * It also clears the spawned flags for the castle's residence ID.
	 * @param castle The {@code Castle} object to remove the flag from.
	 */
	public void unspawnFlag(Castle castle)
	{
		final int residenceId = castle.getResidenceId();
		for (Spawn spawn : getSpawnedFlags(residenceId))
		{
			if ((spawn != null) && (spawn.getLastSpawn() != null))
			{
				spawn.stopRespawn();
				final Npc lastSpawn = spawn.getLastSpawn();
				lastSpawn.doDie(lastSpawn);
			}
		}
		
		getSpawnedFlags(residenceId).clear();
	}
	
	/**
	 * Retrieves the set of spawned flags for a specific castle.<br>
	 * This method returns an existing set or creates a new one if none exist.
	 * @param castleId The unique identifier for the castle.
	 * @return A {@code Set} of {@code Spawn} objects associated with the given ID.
	 */
	public Set<Spawn> getSpawnedFlags(int castleId)
	{
		return FLAG_SPAWNS.computeIfAbsent(castleId, _ -> ConcurrentHashMap.newKeySet());
	}
	
	/**
	 * Retrieves the singleton instance of the {@code SiegeFlagOfProtectionManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The active instance of {@code SiegeFlagOfProtectionManager}.
	 */
	public static SiegeFlagOfProtectionManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SiegeFlagOfProtectionManager INSTANCE = new SiegeFlagOfProtectionManager();
	}
}
