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
package ai.areas.Hellbound;

import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class serves as the core engine for the {@code Hellbound} area.<br>
 * It manages the logic and behaviors specific to this game region.
 * @author Zoey76
 */
public class HellboundEngine extends Script
{
	private static final int[][] DOOR_LIST =
	{
		// @formatter:off
		{ 19250001, 5 },
		{ 19250002, 5 },
		{ 20250001, 9 },
		{ 20250002, 7 }
	};
	private static final int[] MAX_TRUST =
	{
		0, 300000, 600000, 1000000, 1010000, 1400000, 1490000, 2000000, 2000001, 2500000, 4000000, 0
		// @formatter:on
	};
	
	// Monsters
	private static final int DEREK = 18465;
	
	// Engine
	private static final String ANNOUNCEMENT = "Hellbound has reached level: %lvl%";
	private static final int UPDATE_INTERVAL = 60000; // 1 minute.
	private static final String UPDATE_EVENT = "UPDATE";
	private int _cachedLevel = -1;
	private int _maxTrust = 0;
	private int _minTrust = 0;
	
	/**
	 * Initializes the {@code HellboundEngine} instance.<br>
	 * This constructor registers required kill IDs and starts the update timer.<br>
	 * It also logs the initial level, trust, and lock status to the console.
	 */
	public HellboundEngine()
	{
		addKillId(HellboundPointData.getInstance().getPointsInfo().keySet());
		
		startScriptTimer(UPDATE_EVENT, 1000);
		
		final String simpleName = HellboundEngine.class.getSimpleName();
		LOGGER.info(simpleName + ": Level: " + getLevel());
		LOGGER.info(simpleName + ": Trust: " + getTrust());
		LOGGER.info(simpleName + ": Status: " + (isLocked() ? "locked." : "unlocked."));
	}
	
	/**
	 * Handles specific events for the {@code HellboundEngine}.<br>
	 * This method checks if the event is an {@code UPDATE} to progress the level.<br>
	 * It also manages quest timers and calls the parent class logic.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals(UPDATE_EVENT))
		{
			int level = getLevel();
			if ((level > 0) && (level == _cachedLevel))
			{
				if ((getTrust() == _maxTrust) && (level != 4)) // Only exclusion is kill of Derek.
				{
					level++;
					setLevel(level);
					onLevelChange(level);
				}
			}
			else
			{
				onLevelChange(level); // First run or changed by administrator.
			}
			
			startScriptTimer(UPDATE_EVENT, UPDATE_INTERVAL);
		}
	}
	
	/**
	 * Updates the active spawns based on the current level.<br>
	 * It checks if each {@code Spawn} is valid for the current level.<br>
	 * Spawns outside the allowed range are stopped and their NPCs are removed.<br>
	 * Valid spawns are started or revived with full health and mana.
	 */
	private void doSpawn()
	{
		int added = 0;
		int deleted = 0;
		final HellboundSpawns hellboundSpawns = HellboundSpawns.getInstance();
		for (Spawn spawn : hellboundSpawns.getSpawns())
		{
			final Npc npc = spawn.getLastSpawn();
			if ((getLevel() < hellboundSpawns.getSpawnMinLevel(spawn)) || (getLevel() > hellboundSpawns.getSpawnMaxLevel(spawn)))
			{
				spawn.stopRespawn();
				
				if ((npc != null) && npc.isSpawned())
				{
					npc.deleteMe();
					deleted++;
				}
			}
			else
			{
				spawn.startRespawn();
				if (npc == null)
				{
					spawn.doSpawn();
					added++;
				}
				else
				{
					if (npc.isDecayed())
					{
						npc.setDecayed(false);
					}
					
					if (npc.isDead())
					{
						npc.doRevive();
					}
					
					if (!npc.isSpawned())
					{
						npc.setSpawned(true);
						added++;
					}
					
					npc.setCurrentHp(npc.getMaxHp());
					npc.setCurrentMp(npc.getMaxMp());
				}
			}
		}
		
		if (added > 0)
		{
			LOGGER.info(getClass().getSimpleName() + ": Spawned " + added + " NPCs.");
		}
		
		if (deleted > 0)
		{
			LOGGER.info(getClass().getSimpleName() + ": Removed " + deleted + " NPCs.");
		}
	}
	
	/**
	 * Retrieves the current level of the {@code HellboundEngine}.<br>
	 * This value is fetched from the global variables.
	 * @return The current level as an {@code int}.
	 */
	public int getLevel()
	{
		return GlobalVariablesManager.getInstance().getInt("HBLevel", 0);
	}
	
	/**
	 * Updates the current engine level.<br>
	 * This method checks if the new value is different from the current one.<br>
	 * It updates the global variable {@code HBLevel} and logs the change.
	 * @param lvl The new level to set for the engine.
	 */
	public void setLevel(int lvl)
	{
		final int currentLvl = getLevel();
		if (lvl == currentLvl)
		{
			return;
		}
		
		LOGGER.info(HellboundEngine.class.getSimpleName() + ": Changing level from " + currentLvl + " to " + lvl + ".");
		
		GlobalVariablesManager.getInstance().set("HBLevel", lvl);
	}
	
	/**
	 * Retrieves the level currently stored in the cache.<br>
	 * This value is updated by the engine during its lifecycle.
	 * @return The current cached level as an {@code int}.
	 */
	public int getCachedLevel()
	{
		return _cachedLevel;
	}
	
	/**
	 * Retrieves the current maximum trust value.<br>
	 * This value is used to determine the upper limit for trust levels.
	 * @return The current {@code _maxTrust} value as an {@code int}.
	 */
	public int getMaxTrust()
	{
		return _maxTrust;
	}
	
	/**
	 * Retrieves the minimum trust value.<br>
	 * This value is used to determine the lower bound of trust for the engine.
	 * @return The current {@code _minTrust} value as an {@code int}.
	 */
	public int getMinTrust()
	{
		return _minTrust;
	}
	
	/**
	 * Retrieves the current trust value for the Hellbound engine.<br>
	 * This value is fetched from the {@code GlobalVariablesManager}.<br>
	 * It returns a default value of {@code 0} if no value is found.
	 * @return The current trust level as an {@code int}.
	 */
	public int getTrust()
	{
		return GlobalVariablesManager.getInstance().getInt("HBTrust", 0);
	}
	
	/**
	 * Updates the global trust value for the engine.<br>
	 * This method saves the {@code trust} value to the {@code GlobalVariablesManager}.
	 * @param trust The new trust value to set.
	 */
	private void setTrust(int trust)
	{
		GlobalVariablesManager.getInstance().set("HBTrust", trust);
	}
	
	/**
	 * Checks if the engine is currently locked.<br>
	 * The engine is considered locked if the level is less than or equal to {@code 0}.
	 * @return {@code true} if the engine is locked, {@code false} otherwise.
	 */
	public boolean isLocked()
	{
		return getLevel() <= 0;
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the trust level based on the kill.<br>
	 * It also handles specific level progression for certain NPCs.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		final HellboundPointData hellboundPointData = HellboundPointData.getInstance();
		if (hellboundPointData.getPointsInfo().containsKey(npcId))
		{
			final int level = getLevel();
			final int lowestTrustLimit = hellboundPointData.getLowestTrustLimit(npcId);
			if ((level >= hellboundPointData.getMinHbLvl(npcId)) && (level <= hellboundPointData.getMaxHbLvl(npcId)) && ((lowestTrustLimit == 0) || (getTrust() > lowestTrustLimit)))
			{
				updateTrust(hellboundPointData.getPointsAmount(npcId), true);
			}
			
			if ((npcId == DEREK) && (level == 4))
			{
				setLevel(5);
			}
		}
	}
	
	/**
	 * Updates the engine state when the level changes.<br>
	 * This method adjusts trust limits and updates door statuses based on the {@code newLevel}.<br>
	 * It also broadcasts an announcement to all players if a previous level was cached.
	 * @param newLevel The new level value to apply to the engine.
	 */
	public void onLevelChange(int newLevel)
	{
		try
		{
			setMaxTrust(MAX_TRUST[newLevel]);
			setMinTrust(MAX_TRUST[newLevel - 1]);
		}
		catch (Exception e)
		{
			setMaxTrust(0);
			setMinTrust(0);
		}
		
		updateTrust(0, false);
		
		doSpawn();
		
		for (int[] doorData : DOOR_LIST)
		{
			try
			{
				final Door door = DoorData.getInstance().getDoor(doorData[0]);
				if (door.isOpen())
				{
					if (newLevel < doorData[1])
					{
						door.closeMe();
					}
				}
				else
				{
					if (newLevel >= doorData[1])
					{
						door.openMe();
					}
				}
			}
			catch (Exception e)
			{
				LOGGER.warning(getClass().getSimpleName() + " : Doors problem!" + e.getMessage());
			}
		}
		
		if (_cachedLevel > 0)
		{
			World.broadcastToAllOnlinePlayers(ANNOUNCEMENT.replace("%lvl%", String.valueOf(newLevel)));
			LOGGER.info(HellboundEngine.class.getSimpleName() + ": New level: " + newLevel);
		}
		
		_cachedLevel = newLevel;
	}
	
	/**
	 * Updates the maximum allowed trust value.<br>
	 * This method sets {@code _maxTrust} to the provided value.<br>
	 * It also caps the current trust if it exceeds the new limit.
	 * @param trust The new maximum trust value to set.
	 */
	private void setMaxTrust(int trust)
	{
		_maxTrust = trust;
		if ((_maxTrust > 0) && (getTrust() > _maxTrust))
		{
			setTrust(_maxTrust);
		}
	}
	
	/**
	 * Updates the minimum trust value.<br>
	 * This method also resets the current trust to {@code _minTrust} if it exceeds {@code _maxTrust}.
	 * @param trust The new minimum trust value to set.
	 */
	private void setMinTrust(int trust)
	{
		_minTrust = trust;
		
		if (getTrust() >= _maxTrust)
		{
			setTrust(_minTrust);
		}
	}
	
	/**
	 * Stops the engine and cleans up active tasks.<br>
	 * This method cancels all timers associated with the {@code UPDATE_EVENT}.
	 */
	@Override
	public void unload()
	{
		cancelScriptTimers(UPDATE_EVENT);
		// super.unload(); ?
	}
	
	/**
	 * Updates the current trust value of the engine.<br>
	 * This method checks if the engine is locked before proceeding.<br>
	 * It applies optional multipliers from {@code RatesConfig} based on the {@code useRates} flag.<br>
	 * The final value is clamped between {@code _minTrust} and {@code _maxTrust}.
	 * @param trust The base amount of trust to add or subtract.
	 * @param useRates Whether to apply global rate multipliers to the trust change.
	 */
	public synchronized void updateTrust(int trust, boolean useRates)
	{
		if (isLocked())
		{
			return;
		}
		
		int reward = trust;
		if (useRates)
		{
			reward = (int) (trust * (trust > 0 ? RatesConfig.RATE_HB_TRUST_INCREASE : RatesConfig.RATE_HB_TRUST_DECREASE));
		}
		
		final int finalTrust = Math.max(getTrust() + reward, _minTrust);
		if (_maxTrust > 0)
		{
			setTrust(Math.min(finalTrust, _maxTrust));
		}
		else
		{
			setTrust(finalTrust);
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code HellboundEngine}.<br>
	 * This provides a global point of access to the engine.
	 * @return The active {@code HellboundEngine} instance.
	 */
	public static HellboundEngine getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HellboundEngine INSTANCE = new HellboundEngine();
	}
}
