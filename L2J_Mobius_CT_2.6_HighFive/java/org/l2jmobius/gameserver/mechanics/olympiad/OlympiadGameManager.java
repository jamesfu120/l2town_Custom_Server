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
package org.l2jmobius.gameserver.mechanics.olympiad;

import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.type.OlympiadStadiumZone;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Manages the core logic and lifecycle of the {@code Olympiad} game mode.<br>
 * It handles event progression, participant tracking, and stadium state updates.
 * @author GodKratos, DS, Mobius
 */
public class OlympiadGameManager implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(OlympiadGameManager.class.getName());
	
	private volatile boolean _battleStarted = false;
	private int _delay = 0;
	private final OlympiadGameTask[] _tasks;
	
	/**
	 * Initializes the {@code OlympiadGameManager}.<br>
	 * This constructor loads all available {@code OlympiadStadiumZone} zones.<br>
	 * It populates the internal task list with a fixed number of stadiums.
	 */
	protected OlympiadGameManager()
	{
		final Collection<OlympiadStadiumZone> zones = ZoneManager.getInstance().getAllZones(OlympiadStadiumZone.class);
		if ((zones == null) || zones.isEmpty())
		{
			throw new Error("No olympiad stadium zones defined !");
		}
		
		_tasks = new OlympiadGameTask[zones.size()];
		int i = 0;
		int instanceId = 0;
		for (OlympiadStadiumZone zone : zones)
		{
			switch (zone.getName())
			{
				case "Grassy Arena":
				{
					instanceId = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(147), null).getId();
					break;
				}
				case "Three Bridges Arena":
				{
					instanceId = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(148), null).getId();
					break;
				}
				case "Heros's Vestiges Arena":
				{
					instanceId = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(149), null).getId();
					break;
				}
				case "Orbis Arena":
				{
					instanceId = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(150), null).getId();
					break;
				}
			}
			
			_tasks[i++] = new OlympiadGameTask(zone, instanceId);
		}
		
		LOGGER.log(Level.INFO, "Olympiad System: Loaded " + _tasks.length + " stadiums.");
	}
	
	/**
	 * Checks if the olympiad battle has begun.<br>
	 * Returns {@code true} if the battle is active.<br>
	 * Returns {@code false} otherwise.
	 * @return The current status of the battle.
	 */
	protected boolean isBattleStarted()
	{
		return _battleStarted;
	}
	
	/**
	 * Starts the olympiad battle.<br>
	 * Sets the {@code _battleStarted} flag to {@code true}.
	 */
	protected void startBattle()
	{
		_battleStarted = true;
	}
	
	@Override
	public void run()
	{
		if (Olympiad.getInstance().isOlympiadEnd())
		{
			return;
		}
		
		if (Olympiad.getInstance().inCompPeriod())
		{
			OlympiadGameTask task;
			AbstractOlympiadGame newGame;
			List<List<Integer>> readyClassed = OlympiadManager.getInstance().hasEnoughRegisteredClassed();
			boolean readyNonClassed = OlympiadManager.getInstance().hasEnoughRegisteredNonClassed();
			boolean readyTeams = OlympiadManager.getInstance().hasEnoughRegisteredTeams();
			if ((readyClassed != null) || readyNonClassed || readyTeams)
			{
				_delay = 0;
				
				// set up the games queue
				for (int i = 0; i < _tasks.length; i++)
				{
					task = _tasks[i];
					synchronized (task)
					{
						if (!task.isRunning())
						{
							// Check even-numbered arenas (0, 2, 4, 6, 8) for classes or teams first to ensure fair distribution.
							if (((readyClassed != null) || readyTeams) && ((i % 2) == 0))
							{
								// 0,4,8.. arenas checked for teams first
								if (readyTeams && ((i % 4) == 0))
								{
									newGame = OlympiadGameTeams.createGame(i, OlympiadManager.getInstance().getRegisteredTeamsBased());
									if (newGame != null)
									{
										task.attachGame(newGame);
										continue;
									}
									
									readyTeams = false;
								}
								
								// if no ready teams found check for classed
								if (readyClassed != null)
								{
									newGame = OlympiadGameClassed.createGame(i, readyClassed);
									if (newGame != null)
									{
										task.attachGame(newGame);
										continue;
									}
									
									readyClassed = null;
								}
							}
							
							// 1,3,5,7,9.. arenas used for non-classed.
							// Also other arenas will be used for non-classed if no classed or teams available.
							if (readyNonClassed)
							{
								newGame = OlympiadGameNonClassed.createGame(i, OlympiadManager.getInstance().getRegisteredNonClassBased());
								if (newGame != null)
								{
									task.attachGame(newGame);
									continue;
								}
								
								readyNonClassed = false;
							}
						}
					}
					
					// Stop generating games if no more participants.
					if ((readyClassed == null) && !readyNonClassed && !readyTeams)
					{
						break;
					}
				}
			}
			else
			{
				// Games are delayed for lack of combatants, notify the waiting nobles every 5 minutes.
				_delay++;
				if (_delay >= 10)
				{
					for (Integer id : OlympiadManager.getInstance().getRegisteredNonClassBased())
					{
						final Player noble = World.getPlayer(id);
						if (noble != null)
						{
							noble.sendPacket(SystemMessageId.THE_GAMES_MAY_BE_DELAYED_DUE_TO_AN_INSUFFICIENT_NUMBER_OF_PLAYERS_WAITING);
						}
					}
					
					for (List<Integer> classed : OlympiadManager.getInstance().getRegisteredClassBased().values())
					{
						for (Integer id : classed)
						{
							final Player noble = World.getPlayer(id);
							if (noble != null)
							{
								noble.sendPacket(SystemMessageId.THE_GAMES_MAY_BE_DELAYED_DUE_TO_AN_INSUFFICIENT_NUMBER_OF_PLAYERS_WAITING);
							}
						}
					}
					
					_delay = 0;
				}
			}
		}
		// not in competition period
		else if (isAllTasksFinished())
		{
			OlympiadManager.getInstance().clearRegistered();
			_battleStarted = false;
			// LOGGER.log(Level.INFO, "Olympiad System: All current games finished.");
		}
	}
	
	/**
	 * Checks if every olympiad task has completed.<br>
	 * It iterates through all stadiums to verify their status.
	 * @return {@code true} if no tasks are currently running, otherwise {@code false}.
	 */
	public boolean isAllTasksFinished()
	{
		for (OlympiadGameTask task : _tasks)
		{
			if (task.isRunning())
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Retrieves a specific task from the list of olympiad stadiums.<br>
	 * It uses the provided index to find the correct {@code OlympiadGameTask}.<br>
	 * Returns {@code null} if the ID is out of bounds.
	 * @param id The unique index of the stadium task.
	 * @return The {@code OlympiadGameTask} associated with the given ID, or {@code null}.
	 */
	public OlympiadGameTask getOlympiadTask(int id)
	{
		return (id < 0) || (id >= _tasks.length) ? null : _tasks[id];
	}
	
	/**
	 * Retrieves the total count of stadiums currently in the game.<br>
	 * This method returns the size of the internal {@code _tasks} list.
	 * @return The number of active stadiums as an {@code int}.
	 */
	public int getNumberOfStadiums()
	{
		return _tasks.length;
	}
	
	/**
	 * Updates the damage recorded for a specific player in an olympiad.<br>
	 * This method checks if the {@code Player} is part of a valid game task.<br>
	 * If valid, it adds the specified amount to that game's total damage.
	 * @param player The {@code Player} who dealt or received the damage.
	 * @param damage The amount of damage to record.
	 */
	public void notifyCompetitorDamage(Player player, int damage)
	{
		if (player == null)
		{
			return;
		}
		
		final int id = player.getOlympiadGameId();
		if ((id < 0) || (id >= _tasks.length))
		{
			return;
		}
		
		final AbstractOlympiadGame game = _tasks[id].getGame();
		if (game != null)
		{
			game.addDamage(player, damage);
		}
	}
	
	/**
	 * Retrieves the global instance of the {@code OlympiadGameManager}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access the manager from anywhere in the code.
	 * @return The single instance of {@code OlympiadGameManager}.
	 */
	public static OlympiadGameManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final OlympiadGameManager INSTANCE = new OlympiadGameManager();
	}
}
