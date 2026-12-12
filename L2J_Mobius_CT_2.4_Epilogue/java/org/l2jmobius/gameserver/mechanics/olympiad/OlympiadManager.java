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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.AntiFeedManager;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Manages the logic and state for the {@code Olympiad} system.<br>
 * It handles player participation, scoring, and rewards during competitions.
 * @author GodKratos, Mobius
 */
class OlympiadManager implements Runnable
{
	protected static final Logger _log = Logger.getLogger(OlympiadManager.class.getName());
	private final Map<Integer, OlympiadGame> _olympiadInstances;
	
	protected static final OlympiadStadium[] STADIUMS =
	{
		new OlympiadStadium(-88000, -252637, -3331, 17100001, 17100002),
		new OlympiadStadium(-83760, -252637, -3331, 17100003, 17100004),
		new OlympiadStadium(-79600, -252637, -3331, 17100005, 17100006),
		new OlympiadStadium(-75648, -252637, -3331, 17100007, 17100008),
		new OlympiadStadium(-88000, -249762, -3331, 17100009, 17100010),
		new OlympiadStadium(-83760, -249762, -3331, 17100011, 17100012),
		new OlympiadStadium(-79600, -249762, -3331, 17100013, 17100014),
		new OlympiadStadium(-75648, -249762, -3331, 17100015, 17100016),
		new OlympiadStadium(-88000, -246951, -3331, 17100017, 17100018),
		new OlympiadStadium(-83760, -246951, -3331, 17100019, 17100020),
		new OlympiadStadium(-79600, -246951, -3331, 17100021, 17100022),
		new OlympiadStadium(-75648, -246951, -3331, 17100023, 17100024),
		new OlympiadStadium(-88000, -244290, -3331, 17100025, 17100026),
		new OlympiadStadium(-83760, -244290, -3331, 17100027, 17100028),
		new OlympiadStadium(-79600, -244290, -3331, 17100029, 17100030),
		new OlympiadStadium(-75648, -244290, -3331, 17100031, 17100032),
		new OlympiadStadium(-88000, -241490, -3331, 17100033, 17100034),
		new OlympiadStadium(-83760, -241490, -3331, 17100035, 17100036),
		new OlympiadStadium(-79600, -241490, -3331, 17100037, 17100038),
		new OlympiadStadium(-75648, -241490, -3331, 17100039, 17100040),
		new OlympiadStadium(-88000, -238825, -3331, 17100041, 17100042),
		new OlympiadStadium(-83760, -238825, -3331, 17100043, 17100044)
	};
	
	/**
	 * Initializes a new instance of the {@code OlympiadManager}.<br>
	 * This constructor sets up the internal storage for olympiad games.
	 */
	OlympiadManager()
	{
		_olympiadInstances = new HashMap<>();
	}
	
	/**
	 * Retrieves the singleton instance of {@code OlympiadManager}.<br>
	 * This method provides a global access point to the manager.<br>
	 * Use this to interact with olympiad mechanics throughout the server.
	 * @return The single instance of {@code OlympiadManager}.
	 */
	public static OlympiadManager getInstance()
	{
		return SingletonHolder._instance;
	}
	
	@Override
	public synchronized void run()
	{
		if (Olympiad.getInstance().isOlympiadEnd())
		{
			return;
		}
		
		final Map<Integer, OlympiadGameTask> gamesQueue = new HashMap<>();
		int delay = 0;
		while (Olympiad.getInstance().inCompPeriod())
		{
			if (Olympiad.getNobleCount() == 0)
			{
				try
				{
					wait(60000);
				}
				catch (InterruptedException ex)
				{
					return;
				}
				continue;
			}
			
			int gamesQueueSize = 0;
			
			// _compStarted = true;
			final List<Integer> readyClasses = Olympiad.hasEnoughRegisteredClassed();
			final boolean readyNonClassed = Olympiad.hasEnoughRegisteredNonClassed();
			if ((readyClasses != null) || readyNonClassed)
			{
				delay = 0;
				
				// set up the games queue
				for (int i = 0; i < STADIUMS.length; i++)
				{
					if (!existNextOpponents(Olympiad.getRegisteredNonClassBased()) && !existNextOpponents(getRandomClassList(Olympiad.getRegisteredClassBased(), readyClasses)))
					{
						break;
					}
					
					if (STADIUMS[i].isFreeToUse())
					{
						if (i < (STADIUMS.length / 2))
						{
							if (readyNonClassed && existNextOpponents(Olympiad.getRegisteredNonClassBased()))
							{
								try
								{
									_olympiadInstances.put(i, new OlympiadGame(i, CompetitionType.NON_CLASSED, nextOpponents(Olympiad.getRegisteredNonClassBased())));
									gamesQueue.put(i, new OlympiadGameTask(_olympiadInstances.get(i)));
									STADIUMS[i].setStadiaBusy();
								}
								catch (Exception ex)
								{
									if (_olympiadInstances.get(i) != null)
									{
										for (Player player : _olympiadInstances.get(i).getPlayers())
										{
											player.sendMessage("Your olympiad registration was canceled due to an error");
											player.setInOlympiadMode(false);
											player.setOlympiadStart(false);
											player.setOlympiadSide(-1);
											player.setOlympiadGameId(-1);
										}
										
										_olympiadInstances.remove(i);
									}
									
									if (gamesQueue.get(i) != null)
									{
										gamesQueue.remove(i);
									}
									
									STADIUMS[i].setStadiaFree();
									
									// try to reuse this stadia next time
									i--;
								}
							}
							else if ((readyClasses != null) && existNextOpponents(getRandomClassList(Olympiad.getRegisteredClassBased(), readyClasses)))
							{
								try
								{
									_olympiadInstances.put(i, new OlympiadGame(i, CompetitionType.CLASSED, nextOpponents(getRandomClassList(Olympiad.getRegisteredClassBased(), readyClasses))));
									gamesQueue.put(i, new OlympiadGameTask(_olympiadInstances.get(i)));
									STADIUMS[i].setStadiaBusy();
								}
								catch (Exception ex)
								{
									if (_olympiadInstances.get(i) != null)
									{
										for (Player player : _olympiadInstances.get(i).getPlayers())
										{
											player.sendMessage("Your olympiad registration was canceled due to an error");
											player.setInOlympiadMode(false);
											player.setOlympiadStart(false);
											player.setOlympiadSide(-1);
											player.setOlympiadGameId(-1);
										}
										
										_olympiadInstances.remove(i);
									}
									
									if (gamesQueue.get(i) != null)
									{
										gamesQueue.remove(i);
									}
									
									STADIUMS[i].setStadiaFree();
									
									// try to reuse this stadia next time
									i--;
								}
							}
						}
						else
						{
							if ((readyClasses != null) && existNextOpponents(getRandomClassList(Olympiad.getRegisteredClassBased(), readyClasses)))
							{
								try
								{
									_olympiadInstances.put(i, new OlympiadGame(i, CompetitionType.CLASSED, nextOpponents(getRandomClassList(Olympiad.getRegisteredClassBased(), readyClasses))));
									gamesQueue.put(i, new OlympiadGameTask(_olympiadInstances.get(i)));
									STADIUMS[i].setStadiaBusy();
								}
								catch (Exception ex)
								{
									if (_olympiadInstances.get(i) != null)
									{
										for (Player player : _olympiadInstances.get(i).getPlayers())
										{
											player.sendMessage("Your olympiad registration was canceled due to an error");
											player.setInOlympiadMode(false);
											player.setOlympiadStart(false);
											player.setOlympiadSide(-1);
											player.setOlympiadGameId(-1);
										}
										
										_olympiadInstances.remove(i);
									}
									
									if (gamesQueue.get(i) != null)
									{
										gamesQueue.remove(i);
									}
									
									STADIUMS[i].setStadiaFree();
									
									// try to reuse this stadia next time
									i--;
								}
							}
							else if (readyNonClassed && existNextOpponents(Olympiad.getRegisteredNonClassBased()))
							{
								try
								{
									_olympiadInstances.put(i, new OlympiadGame(i, CompetitionType.NON_CLASSED, nextOpponents(Olympiad.getRegisteredNonClassBased())));
									gamesQueue.put(i, new OlympiadGameTask(_olympiadInstances.get(i)));
									STADIUMS[i].setStadiaBusy();
								}
								catch (Exception ex)
								{
									if (_olympiadInstances.get(i) != null)
									{
										for (Player player : _olympiadInstances.get(i).getPlayers())
										{
											player.sendMessage("Your olympiad registration was canceled due to an error");
											player.setInOlympiadMode(false);
											player.setOlympiadStart(false);
											player.setOlympiadSide(-1);
											player.setOlympiadGameId(-1);
										}
										
										_olympiadInstances.remove(i);
									}
									
									if (gamesQueue.get(i) != null)
									{
										gamesQueue.remove(i);
									}
									
									STADIUMS[i].setStadiaFree();
									
									// try to reuse this stadia next time
									i--;
								}
							}
						}
					}
					else
					{
						if ((gamesQueue.get(i) == null) || gamesQueue.get(i).isTerminated() || (gamesQueue.get(i)._game == null))
						{
							try
							{
								_olympiadInstances.remove(i);
								gamesQueue.remove(i);
								STADIUMS[i].setStadiaFree();
								i--;
							}
							catch (Exception e)
							{
								_log.log(Level.WARNING, "Exception on OlympiadManager.run(): " + e.getMessage(), e);
							}
						}
					}
				}
				
				/*
				 * try { wait(30000); } catch (InterruptedException e) { }
				 */
				
				// Start games
				gamesQueueSize = gamesQueue.size();
				for (int i = 0; i < gamesQueueSize; i++)
				{
					if ((gamesQueue.get(i) != null) && !gamesQueue.get(i).isTerminated() && !gamesQueue.get(i).isStarted())
					{
						// start new games
						final Thread thread = new Thread(gamesQueue.get(i));
						thread.start();
					}
					
					// Pause one second between games starting to reduce OlympiadManager shout spam.
					try
					{
						wait(1000);
					}
					catch (InterruptedException e)
					{
						return;
					}
				}
			}
			else
			{
				// Games are delayed for lack of combatants, notify the waiting nobles every 5 minutes.
				delay++;
				if (delay >= 10)
				{
					for (Player noble : Olympiad.getRegisteredNonClassBased())
					{
						noble.sendPacket(SystemMessageId.THE_GAMES_MAY_BE_DELAYED_DUE_TO_AN_INSUFFICIENT_NUMBER_OF_PLAYERS_WAITING);
					}
					
					for (List<Player> classed : Olympiad.getRegisteredClassBased().values())
					{
						for (Player noble : classed)
						{
							noble.sendPacket(SystemMessageId.THE_GAMES_MAY_BE_DELAYED_DUE_TO_AN_INSUFFICIENT_NUMBER_OF_PLAYERS_WAITING);
						}
					}
					
					delay = 0;
				}
			}
			
			// wait 30 sec for !stress the server
			try
			{
				wait(30000);
			}
			catch (InterruptedException e)
			{
				return;
			}
		}
		
		// Wait for all games to terminate after competition time finishes before executing the cleanup code.
		boolean allGamesTerminated = false;
		
		// wait for all games terminated
		while (!allGamesTerminated)
		{
			try
			{
				wait(30000);
			}
			catch (InterruptedException e)
			{
				// Ignore.
			}
			
			if (gamesQueue.isEmpty())
			{
				allGamesTerminated = true;
			}
			else
			{
				for (OlympiadGameTask game : gamesQueue.values())
				{
					allGamesTerminated = allGamesTerminated || game.isTerminated();
				}
			}
		}
		
		// when all games terminated clear all
		gamesQueue.clear();
		_olympiadInstances.clear();
		Olympiad.clearRegistered();
		OlympiadGame._battleStarted = false;
		AntiFeedManager.getInstance().clear(AntiFeedManager.OLYMPIAD_ID);
	}
	
	/**
	 * Retrieves a specific {@code OlympiadGame} instance from the internal map.<br>
	 * It checks if any games are currently active before attempting to fetch the game.
	 * @param index The unique identifier for the requested game.
	 * @return The {@code OlympiadGame} at the given index, or {@code null} if no games exist.
	 */
	protected OlympiadGame getOlympiadGame(int index)
	{
		if ((_olympiadInstances != null) && !_olympiadInstances.isEmpty())
		{
			return _olympiadInstances.get(index);
		}
		
		return null;
	}
	
	/**
	 * Removes a specific game instance from the active list.<br>
	 * This method checks if the {@code _olympiadInstances} map is not empty.<br>
	 * It then iterates through the collection to find and remove the provided {@code OlympiadGame}.
	 * @param game The {@code OlympiadGame} instance to be removed.
	 */
	protected void removeGame(OlympiadGame game)
	{
		if ((_olympiadInstances != null) && !_olympiadInstances.isEmpty())
		{
			for (int i = 0; i < _olympiadInstances.size(); i++)
			{
				if (_olympiadInstances.get(i) == game)
				{
					_olympiadInstances.remove(i);
				}
			}
		}
	}
	
	/**
	 * Retrieves the current collection of active olympiad games.<br>
	 * Returns {@code null} if no instances exist.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is an {@code OlympiadGame}.
	 */
	protected Map<Integer, OlympiadGame> getOlympiadGames()
	{
		return (_olympiadInstances == null) ? null : _olympiadInstances;
	}
	
	/**
	 * Selects a random group of players based on a provided class list.<br>
	 * This method picks a random index from the {@code classList}.<br>
	 * It then retrieves the corresponding {@code List} of {@code Player} objects from the map.
	 * @param list A map where keys are class IDs and values are lists of players in that class.
	 * @param classList A list of class IDs to choose from randomly.
	 * @return A {@code List} of {@code Player} objects, or {@code null} if inputs are invalid.
	 */
	protected List<Player> getRandomClassList(Map<Integer, List<Player>> list, List<Integer> classList)
	{
		if ((list == null) || (classList == null) || list.isEmpty() || classList.isEmpty())
		{
			return null;
		}
		
		return list.get(classList.get(Rnd.get(classList.size())));
	}
	
	/**
	 * Selects two random players from the provided list to be the next opponents.<br>
	 * This method removes the selected players from the input list.<br>
	 * It returns an empty list if there are fewer than two players available.
	 * @param list The list of players to choose from.
	 * @return A list containing the two selected {@code Player} objects.
	 */
	protected List<Player> nextOpponents(List<Player> list)
	{
		final List<Player> opponents = new ArrayList<>();
		if (list.isEmpty())
		{
			return opponents;
		}
		
		final int listSize = list.size();
		final int loopCount = (listSize / 2);
		int first;
		int second;
		if (loopCount < 1)
		{
			return opponents;
		}
		
		first = Rnd.get(listSize);
		opponents.add(list.get(first));
		list.remove(first);
		
		second = Rnd.get(listSize);
		opponents.add(list.get(second));
		list.remove(second);
		
		return opponents;
	}
	
	/**
	 * Checks if there are enough players to form the next set of opponents.<br>
	 * This method verifies that the provided {@code List} is not {@code null}.<br>
	 * It also ensures the list contains at least two players.
	 * @param list The list of {@code Player} objects to check.
	 * @return {@code true} if a next set of opponents can be formed, otherwise {@code false}.
	 */
	protected boolean existNextOpponents(List<Player> list)
	{
		if (list == null)
		{
			return false;
		}
		
		if (list.isEmpty())
		{
			return false;
		}
		
		final int loopCount = list.size() >> 1;
		if (loopCount < 1)
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves all active olympiad titles.<br>
	 * This method filters for games that have already started.<br>
	 * It maps each stadium ID to its corresponding title.
	 * @return A {@code Map<Integer, String>} containing the stadium IDs and their titles.
	 */
	protected Map<Integer, String> getAllTitles()
	{
		final Map<Integer, String> titles = new HashMap<>();
		for (OlympiadGame instance : _olympiadInstances.values())
		{
			if (!instance._gamestarted)
			{
				continue;
			}
			
			titles.put(instance._stadiumID, instance.getTitle());
		}
		
		return titles;
	}
	
	private static class SingletonHolder
	{
		protected static final OlympiadManager _instance = new OlympiadManager();
	}
}
