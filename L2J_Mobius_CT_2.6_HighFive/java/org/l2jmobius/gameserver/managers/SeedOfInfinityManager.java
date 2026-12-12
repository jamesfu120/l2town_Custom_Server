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

import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.GraciaSeedsConfig;
import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the logic and spawning for the {@code SeedOfInfinity} item.<br>
 * This class handles related events and interactions within the game world.
 */
public class SeedOfInfinityManager
{
	protected static final Logger LOGGER = Logger.getLogger(SeedOfInfinityManager.class.getName());
	
	private static final long SOI_OPEN_TIME = 24 * 60 * 60 * 1000;
	
	private static final Location[] openSeedTeleportLocs =
	{
		new Location(-179537, 209551, -15504),
		new Location(-179779, 212540, -15520),
		new Location(-177028, 211135, -15520),
		new Location(-176355, 208043, -15520),
		new Location(-179284, 205990, -15520),
		new Location(-182268, 208218, -15520),
		new Location(-182069, 211140, -15520),
		new Location(-176036, 210002, -11948),
		new Location(-176039, 208203, -11949),
		new Location(-183288, 208205, -11939),
		new Location(-183290, 210004, -11939),
		new Location(-187776, 205696, -9536),
		new Location(-186327, 208286, -9536),
		new Location(-184429, 211155, -9536),
		new Location(-182811, 213871, -9504),
		new Location(-180921, 216789, -9536),
		new Location(-177264, 217760, -9536),
		new Location(-173727, 218169, -9536)
	};
	
	/**
	 * Initializes the {@code SeedOfInfinityManager}.<br>
	 * This constructor triggers the initial stage check and spawning logic.<br>
	 * It also logs the current stage to the server log.
	 */
	protected SeedOfInfinityManager()
	{
		checkStageAndSpawn();
		if (isSeedOpen())
		{
			openSeed(getOpenedTime());
		}
		
		LOGGER.info("Seed of Infinity Manager: Loaded. Current stage is: " + getCurrentStage());
	}
	
	/**
	 * Retrieves the current stage of the Seed of Infinity.<br>
	 * It fetches the value from the {@code GlobalVariablesManager}.<br>
	 * If no value is set, it defaults to {@code 1}.
	 * @return The current stage as an {@code int}.
	 */
	public static int getCurrentStage()
	{
		return GlobalVariablesManager.getInstance().getInt("SoI_stage", 1);
	}
	
	/**
	 * Returns the remaining time until the Seed of Infinity closes.<br>
	 * This method checks if the current stage is {@code 3}.<br>
	 * If the stage is not {@code 3}, it returns {@code 0}.<br>
	 * Otherwise, it calculates the difference between the opened timestamp and the current system time.
	 * @return The remaining time in milliseconds or {@code 0} if the seed is not open.
	 */
	public static long getOpenedTime()
	{
		if (getCurrentStage() != 3)
		{
			return 0;
		}
		
		return (GlobalVariablesManager.getInstance().getLong("SoI_opened", 0) * 1000) - System.currentTimeMillis();
	}
	
	/**
	 * Updates the current progress stage of the Seed of Infinity event.<br>
	 * This method resets boss counts and triggers opening or closing logic based on the new {@code stage}.<br>
	 * It also updates the global variable for the current stage.
	 * @param stage The new stage number to set.
	 */
	public static void setCurrentStage(int stage)
	{
		if (getCurrentStage() == stage)
		{
			return;
		}
		
		if (stage == 3)
		{
			openSeed(SOI_OPEN_TIME);
		}
		else if (isSeedOpen())
		{
			closeSeed();
		}
		
		GlobalVariablesManager.getInstance().set("SoI_stage", stage);
		setCohemenesCount(0);
		setEkimusCount(0);
		setHoEDefCount(0);
		checkStageAndSpawn();
		LOGGER.info("Seed of Infinity Manager: Set to stage " + stage);
	}
	
	/**
	 * Checks if the Seed of Infinity is currently open.<br>
	 * It returns {@code true} if the opening time is greater than {@code 0}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the seed is open, {@code false} otherwise.
	 */
	public static boolean isSeedOpen()
	{
		return getOpenedTime() > 0;
	}
	
	/**
	 * Opens the Seed of Infinity for a specific duration.<br>
	 * This method sets the closing time and spawns the seed.<br>
	 * It also schedules an automatic closure after the given time.
	 * @param time The duration in milliseconds to keep the seed open.
	 */
	public static void openSeed(long time)
	{
		if (time <= 0)
		{
			return;
		}
		
		final long closeTime = System.currentTimeMillis() + time;
		GlobalVariablesManager.getInstance().set("SoI_opened", closeTime / 1000);
		LOGGER.info("Seed of Infinity Manager: Opening the seed until " + TimeUtil.getDateTimeString(closeTime));
		spawnOpenedSeed();
		DoorData.getInstance().getDoor(14240102).openMe();
		
		ThreadPool.schedule(() ->
		{
			closeSeed();
			setCurrentStage(4);
		}, time);
	}
	
	/**
	 * Closes the Seed of Infinity event.<br>
	 * Removes the {@code SoI_opened} variable from {@code GlobalVariablesManager}.<br>
	 * Closes the specific door and teleports all players out of the zone.
	 */
	public static void closeSeed()
	{
		LOGGER.info("Seed of Infinity Manager: Closing the seed.");
		GlobalVariablesManager.getInstance().remove("SoI_opened");
		
		// EnergySeeds.SoiSeedStop();
		DoorData.getInstance().getDoor(14240102).closeMe();
		for (Player ch : ZoneManager.getInstance().getZoneById(60010).getPlayersInside())
		{
			if (ch != null)
			{
				ch.teleToLocation(-183285, 205996, -12896);
			}
		}
	}
	
	/**
	 * Checks the current stage of the Seed of Infinity.<br>
	 * Triggers specific spawning logic based on that stage.
	 */
	public static void checkStageAndSpawn()
	{
		// EnergySeeds.SoiCloseMouthStop();
		// EnergySeeds.SoiMouthStop();
		// EnergySeeds.SoiAbyssGaze2Stop();
		// EnergySeeds.SoiAbyssGaze1Stop();
		switch (getCurrentStage())
		{
			case 1:
			case 4:
			{
				// EnergySeeds.SoiMouthSpawn();
				// EnergySeeds.SoiAbyssGaze2Spawn();
				break;
			}
			case 5:
			{
				// EnergySeeds.SoiCloseMouthSpawn();
				// EnergySeeds.SoiAbyssGaze2Spawn();
				break;
			}
			default:
			{
				// EnergySeeds.SoiCloseMouthSpawn();
				// EnergySeeds.SoiAbyssGaze1Spawn();
				break;
			}
		}
	}
	
	/**
	 * This method is called when a Cohemenes boss is defeated.<br>
	 * It increments the current count of kills for stage 1.<br>
	 * If the kill count reaches the configured amount, it advances the game to stage 2.
	 */
	public static void notifyCohemenesKill()
	{
		if (getCurrentStage() == 1)
		{
			final int cohemenesCount = getCohemenesCount() + 1;
			if (cohemenesCount >= GraciaSeedsConfig.SOI_COHEMENES_KILL_COUNT)
			{
				setCurrentStage(2);
			}
			else
			{
				setCohemenesCount(cohemenesCount);
			}
		}
	}
	
	/**
	 * This method is called when a player kills an Ekimus.<br>
	 * It checks if the current stage is {@code 2}.<br>
	 * It increments the total count of Ekimus killed.<br>
	 * If the required kill count is reached, it advances the game to stage {@code 3}.
	 */
	public static void notifyEkimusKill()
	{
		if (getCurrentStage() == 2)
		{
			final int ekimusCount = getEkimusCount() + 1;
			if (ekimusCount >= GraciaSeedsConfig.SOI_EKIMUS_KILL_COUNT)
			{
				setCurrentStage(3);
			}
			else
			{
				setEkimusCount(ekimusCount);
			}
		}
	}
	
	/**
	 * This method is called when a player successfully defeats the HoE boss.<br>
	 * It increments the {@code HoEDefCount}.<br>
	 * If the count reaches the configured amount, it advances the current stage to 5.
	 */
	public static void notifyHoEDefSuccess()
	{
		if (getCurrentStage() == 4)
		{
			final int hoedefCount = getHoEDefCount() + 1;
			if (hoedefCount >= GraciaSeedsConfig.HALL_OF_EROSION_DEFENCES_COUNT)
			{
				setCurrentStage(5);
			}
			else
			{
				setHoEDefCount(hoedefCount);
			}
		}
	}
	
	/**
	 * Updates the current count of Cohemenes killed.<br>
	 * This value is stored in the global variables manager.
	 * @param i The new count to set.
	 */
	public static void setCohemenesCount(int i)
	{
		GlobalVariablesManager.getInstance().set("SoI_CohemenesCount", i);
	}
	
	/**
	 * Updates the current count of {@code Ekimus} kills.<br>
	 * This value is stored in the global variables.
	 * @param i The new count to set.
	 */
	public static void setEkimusCount(int i)
	{
		GlobalVariablesManager.getInstance().set("SoI_EkimusCount", i);
	}
	
	/**
	 * Sets the current kill count for the HoE defense.<br>
	 * This value is stored in the global variables manager.
	 * @param i The new kill count to set.
	 */
	public static void setHoEDefCount(int i)
	{
		GlobalVariablesManager.getInstance().set("SoI_hoedefkillcount", i);
	}
	
	/**
	 * Retrieves the current number of Cohemenes defeated.<br>
	 * This value is stored in the {@code GlobalVariablesManager}.
	 * @return The total count of Cohemenes as an {@code int}.
	 */
	public static int getCohemenesCount()
	{
		return GlobalVariablesManager.getInstance().getInt("SoI_CohemenesCount", 0);
	}
	
	/**
	 * Retrieves the current number of {@code Ekimus} defeated.<br>
	 * This value is fetched from the {@code GlobalVariablesManager}.
	 * @return The total count of {@code Ekimus} as an {@code int}.
	 */
	public static int getEkimusCount()
	{
		return GlobalVariablesManager.getInstance().getInt("SoI_EkimusCount", 0);
	}
	
	/**
	 * Retrieves the current count of HoE defense kills.<br>
	 * This value is fetched from the {@code GlobalVariablesManager}.
	 * @return The number of successful HoE defense kills as an {@code int}.
	 */
	public static int getHoEDefCount()
	{
		return GlobalVariablesManager.getInstance().getInt("SoI_hoedefkillcount", 0);
	}
	
	/**
	 * Spawns the opened seed entity in the game world.<br>
	 * This method is currently a placeholder for future implementation.
	 */
	private static void spawnOpenedSeed()
	{
		// EnergySeeds.SoiSeedSpawn();
	}
	
	/**
	 * Teleports the specified player to a random location within the Seed.<br>
	 * This method selects a random coordinate from the predefined list of teleport locations.
	 * @param player The {@code Player} object to be moved.
	 */
	public static void teleportInSeed(Player player)
	{
		player.teleToLocation(openSeedTeleportLocs[Rnd.get(openSeedTeleportLocs.length)], false);
	}
	
	/**
	 * Retrieves the singleton instance of the {@code SeedOfInfinityManager}.<br>
	 * This method provides a global access point to manage the Seed of Infinity events.
	 * @return The active {@code SeedOfInfinityManager} instance.
	 */
	public static SeedOfInfinityManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SeedOfInfinityManager INSTANCE = new SeedOfInfinityManager();
	}
}
