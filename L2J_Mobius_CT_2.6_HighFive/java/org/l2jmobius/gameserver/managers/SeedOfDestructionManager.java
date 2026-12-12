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

import java.util.Calendar;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.GraciaSeedsConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.mechanics.script.Quest;

/**
 * Manages the logic and lifecycle for the Seed of Destruction event.<br>
 * This class handles the spawning, timing, and progression of the event within the {@code World}.
 */
public class SeedOfDestructionManager
{
	private static final Logger LOGGER = Logger.getLogger(SeedOfDestructionManager.class.getName());
	
	public static final String ENERGY_SEEDS = "EnergySeeds";
	
	private static final byte SOITYPE = 2;
	private static final byte SOATYPE = 3;
	
	// Seed of Destruction
	private static final byte SODTYPE = 1;
	private int _SoDTiatKilled = 0;
	private int _SoDState = 1;
	private final Calendar _SoDLastStateChangeDate;
	
	/**
	 * Initializes the {@code SeedOfDestructionManager}.<br>
	 * Sets the initial date for state changes.<br>
	 * Loads existing data from the database.<br>
	 * Processes the current stages of the event.
	 */
	protected SeedOfDestructionManager()
	{
		_SoDLastStateChangeDate = Calendar.getInstance();
		loadData();
		handleSodStages();
		LOGGER.info("Seed of Destruction Manager: Loaded. Current stage is: " + _SoDState);
	}
	
	/**
	 * Saves the current state of a specific seed to the global variables.<br>
	 * This method updates values based on the provided {@code seedType}.<br>
	 * It handles data for both Seed of Destruction and Seed of Infinity.
	 * @param seedType The type of seed to save as a {@code byte}.
	 */
	public void saveData(byte seedType)
	{
		switch (seedType)
		{
			case SODTYPE:
			{
				// Seed of Destruction.
				GlobalVariablesManager.getInstance().set("SoDState", _SoDState);
				GlobalVariablesManager.getInstance().set("SoDTiatKilled", _SoDTiatKilled);
				GlobalVariablesManager.getInstance().set("SoDLSCDate", _SoDLastStateChangeDate.getTimeInMillis());
				break;
			}
			case SOITYPE:
			{
				// Seed of Infinity.
				break;
			}
			case SOATYPE:
			{
				// Seed of Annihilation.
				break;
			}
			default:
			{
				LOGGER.warning(getClass().getSimpleName() + ": Unknown SeedType in SaveData: " + seedType);
				break;
			}
		}
	}
	
	/**
	 * Loads the Seed of Destruction data from global variables.<br>
	 * It checks if the {@code SoDState} variable exists.<br>
	 * If it does not exist, it saves the initial values using {@code saveData}.
	 */
	public void loadData()
	{
		// Seed of Destruction variables
		if (GlobalVariablesManager.getInstance().hasVariable("SoDState"))
		{
			_SoDState = GlobalVariablesManager.getInstance().getInt("SoDState", 0);
			_SoDTiatKilled = GlobalVariablesManager.getInstance().getInt("SoDTiatKilled", 0);
			_SoDLastStateChangeDate.setTimeInMillis(GlobalVariablesManager.getInstance().getLong("SoDLSCDate", 0));
		}
		else
		{
			// save Initial values
			saveData(SODTYPE);
		}
	}
	
	/**
	 * Manages the progression logic for the Seed of Destruction event.<br>
	 * It checks the current {@code _SoDState} and updates it based on elapsed time.<br>
	 * This method also triggers the spawning of Edric.
	 */
	private void handleSodStages()
	{
		switch (_SoDState)
		{
			case 1:
			{
				// Do nothing players should kill Tiat a few times.
				break;
			}
			case 2:
			{
				// Conquest Complete state, if too much time is passed than change to defense state.
				final long timePast = System.currentTimeMillis() - _SoDLastStateChangeDate.getTimeInMillis();
				if (timePast >= GraciaSeedsConfig.SOD_STAGE_2_LENGTH)
				{
					// Change to Attack state because Defend statet is not implemented.
					setSoDState(1, true);
				}
				else
				{
					ThreadPool.schedule(() ->
					{
						setSoDState(1, true);
						updateSodState();
					}, GraciaSeedsConfig.SOD_STAGE_2_LENGTH - timePast);
				}
				break;
			}
			case 3:
			{
				// Not implemented.
				setSoDState(1, true);
				break;
			}
			default:
			{
				LOGGER.warning(getClass().getSimpleName() + ": Unknown Seed of Destruction state(" + _SoDState + ")! ");
				break;
			}
		}
		
		manageEdricSpawn();
	}
	
	/**
	 * Handles the spawning and removal of the NPC Edric.<br>
	 * Checks the current {@code _SoDState} to determine if the NPC should exist.<br>
	 * Spawns the NPC if it is missing during state 2.<br>
	 * Removes the NPC if it exists during any other state.
	 */
	private void manageEdricSpawn()
	{
		final Npc edric = World.getNpc(32527);
		if (_SoDState == 2)
		{
			if (edric == null)
			{
				Quest.addSpawn(32527, -248525, 250048, 4307, 24576);
			}
		}
		else if (edric != null)
		{
			edric.deleteMe();
		}
	}
	
	/**
	 * Updates the current state of the Seed of Destruction.<br>
	 * This method checks for the existence of the {@code EnergySeeds} quest.<br>
	 * If found, it notifies the quest to stop the AI.
	 */
	public void updateSodState()
	{
		final Quest quest = ScriptManager.getInstance().getScript(ENERGY_SEEDS);
		if (quest == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": missing EnergySeeds Quest!");
		}
		else
		{
			quest.notifyEvent("StopSoDAi", null, null);
		}
	}
	
	/**
	 * Increments the count of killed Tiats during the Seed of Destruction event.<br>
	 * Checks if the kill threshold defined in {@code GraciaSeedsConfig} has been reached.<br>
	 * Updates the current state and saves the progress to the database.<br>
	 * Notifies the {@code EnergySeeds} quest if it exists.
	 */
	public void increaseSoDTiatKilled()
	{
		if (_SoDState == 1)
		{
			_SoDTiatKilled++;
			if (_SoDTiatKilled >= GraciaSeedsConfig.SOD_TIAT_KILL_COUNT)
			{
				setSoDState(2, false);
			}
			
			saveData(SODTYPE);
			final Quest esQuest = ScriptManager.getInstance().getScript(ENERGY_SEEDS);
			if (esQuest == null)
			{
				LOGGER.warning(getClass().getSimpleName() + ": missing EnergySeeds Quest!");
			}
			else
			{
				esQuest.notifyEvent("StartSoDAi", null, null);
			}
		}
	}
	
	/**
	 * Retrieves the total number of {@code SoDTiat} units killed.<br>
	 * This value is used to track progress during the Seed of Destruction event.
	 * @return The current count of killed {@code SoDTiat}.
	 */
	public int getSoDTiatKilled()
	{
		return _SoDTiatKilled;
	}
	
	/**
	 * Updates the current state of the Seed of Destruction.<br>
	 * This method also updates the last change timestamp and resets Tiat kills if the new state is {@code 1}.<br>
	 * It triggers the stage handling logic automatically.
	 * @param value The new state integer to set.
	 * @param doSave Whether to persist the new state to the database.
	 */
	public void setSoDState(int value, boolean doSave)
	{
		LOGGER.info(getClass().getSimpleName() + ": New Seed of Destruction state -> " + value + ".");
		_SoDLastStateChangeDate.setTimeInMillis(System.currentTimeMillis());
		_SoDState = value;
		
		// Reset number of Tiat kills.
		if (_SoDState == 1)
		{
			_SoDTiatKilled = 0;
		}
		
		handleSodStages();
		
		if (doSave)
		{
			saveData(SODTYPE);
		}
	}
	
	/**
	 * Calculates the remaining time until the next Seed of Destruction state change.<br>
	 * It checks the current {@code _SoDState} to determine the calculation logic.<br>
	 * If the state is not valid or not yet reached, it returns -1.
	 * @return The remaining time in milliseconds, or -1 if no timer is active.
	 */
	public long getSoDTimeForNextStateChange()
	{
		switch (_SoDState)
		{
			case 1:
			{
				return -1;
			}
			case 2:
			{
				return ((_SoDLastStateChangeDate.getTimeInMillis() + GraciaSeedsConfig.SOD_STAGE_2_LENGTH) - System.currentTimeMillis());
			}
			case 3:
			{
				// Not implemented yet.
				return -1;
			}
			default:
			{
				// This should not happen!.
				return -1;
			}
		}
	}
	
	/**
	 * Retrieves the date when the {@code SeedOfDestruction} state last changed.<br>
	 * This value is stored as a {@code Calendar} object.
	 * @return The {@code Calendar} object representing the last state change date.
	 */
	public Calendar getSoDLastStateChangeDate()
	{
		return _SoDLastStateChangeDate;
	}
	
	/**
	 * Retrieves the current state of the Seed of Destruction.<br>
	 * This value determines which stage the event is currently in.
	 * @return The current {@code int} state of the Seed of Destruction.
	 */
	public int getSoDState()
	{
		return _SoDState;
	}
	
	/**
	 * Provides the global instance of the {@code SeedOfDestructionManager}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access the manager from anywhere in the code.
	 * @return The single instance of {@code SeedOfDestructionManager}.
	 */
	public static SeedOfDestructionManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SeedOfDestructionManager INSTANCE = new SeedOfDestructionManager();
	}
}
