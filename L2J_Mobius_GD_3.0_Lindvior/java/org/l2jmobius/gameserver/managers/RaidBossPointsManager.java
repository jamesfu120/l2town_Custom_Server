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
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;

/**
 * Manages the collection and distribution of points earned from raiding bosses.<br>
 * This class handles point tracking for players and clans within the game world.
 * @author Kerberos, JIV, Mobius
 */
public class RaidBossPointsManager
{
	private static final Logger LOGGER = Logger.getLogger(RaidBossPointsManager.class.getName());
	
	private final Map<Integer, Map<Integer, Integer>> _list = new ConcurrentHashMap<>();
	
	/**
	 * Creates a new instance of the {@code RaidBossPointsManager}.<br>
	 * This constructor initializes the manager by calling the internal {@code init()} method.
	 */
	public RaidBossPointsManager()
	{
		init();
		
		// Start reset task at 05:00 and repeat every 24 hours.
		ThreadPool.scheduleAtFixedRate(this::resetRaidPoints, TimeUtil.getNextTime(5, 0).getTimeInMillis() - System.currentTimeMillis(), 86400000);
	}
	
	/**
	 * Initializes the manager by loading data from the database.<br>
	 * It populates the internal {@code _list} map with character raid points.<br>
	 * If a database error occurs, it logs a warning to the logger.
	 */
	private void init()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT `charId`,`boss_id`,`points` FROM `character_raid_points`"))
		{
			while (rs.next())
			{
				final int charId = rs.getInt("charId");
				final int bossId = rs.getInt("boss_id");
				final int points = rs.getInt("points");
				Map<Integer, Integer> values = _list.get(charId);
				if (values == null)
				{
					values = new HashMap<>();
				}
				
				values.put(bossId, points);
				_list.put(charId, values);
			}
			
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _list.size() + " Characters Raid Points.");
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load raid points ", e);
		}
	}
	
	/**
	 * Resets the raid points and distributes rewards.<br>
	 * This method runs only on the first day of the month.<br>
	 * It grants reputation scores to clans based on their ranking.<br>
	 * Finally, it calls {@code cleanUp()} to clear old data.
	 */
	private void resetRaidPoints()
	{
		final Calendar calendar = Calendar.getInstance();
		if (calendar.get(Calendar.DAY_OF_MONTH) != 1)
		{
			return;
		}
		
		// Reward clan reputation points.
		final Map<Integer, Integer> rankList = RaidBossPointsManager.getInstance().getRankList();
		for (Clan clan : ClanTable.getInstance().getClans())
		{
			for (Entry<Integer, Integer> entry : rankList.entrySet())
			{
				final int entryValue = entry.getValue();
				if ((entryValue <= 100) && clan.isMember(entry.getKey()))
				{
					int reputation = 0;
					switch (entryValue)
					{
						case 1:
						{
							reputation = FeatureConfig.RAID_RANKING_1ST;
							break;
						}
						case 2:
						{
							reputation = FeatureConfig.RAID_RANKING_2ND;
							break;
						}
						case 3:
						{
							reputation = FeatureConfig.RAID_RANKING_3RD;
							break;
						}
						case 4:
						{
							reputation = FeatureConfig.RAID_RANKING_4TH;
							break;
						}
						case 5:
						{
							reputation = FeatureConfig.RAID_RANKING_5TH;
							break;
						}
						case 6:
						{
							reputation = FeatureConfig.RAID_RANKING_6TH;
							break;
						}
						case 7:
						{
							reputation = FeatureConfig.RAID_RANKING_7TH;
							break;
						}
						case 8:
						{
							reputation = FeatureConfig.RAID_RANKING_8TH;
							break;
						}
						case 9:
						{
							reputation = FeatureConfig.RAID_RANKING_9TH;
							break;
						}
						case 10:
						{
							reputation = FeatureConfig.RAID_RANKING_10TH;
							break;
						}
						default:
						{
							if (entryValue <= 50)
							{
								reputation = FeatureConfig.RAID_RANKING_UP_TO_50TH;
							}
							else
							{
								reputation = FeatureConfig.RAID_RANKING_UP_TO_100TH;
							}
							break;
						}
					}
					
					clan.addReputationScore(reputation);
				}
			}
		}
		
		cleanUp();
		LOGGER.info(getClass().getSimpleName() + ": Reset task launched.");
	}
	
	/**
	 * Updates the raid points for a specific player in the database.<br>
	 * This method uses a {@code REPLACE INTO} query to save the new values.<br>
	 * If an error occurs, it logs a warning message.
	 * @param player The {@code Player} object whose points need updating.
	 * @param raidId The unique identifier for the specific raid.
	 * @param points The number of points to assign to the player for this raid.
	 */
	public void updatePointsInDB(Player player, int raidId, int points)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO character_raid_points (`charId`,`boss_id`,`points`) VALUES (?,?,?)"))
		{
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, raidId);
			ps.setInt(3, points);
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't update char raid points for player: " + player, e);
		}
	}
	
	/**
	 * Adds a specific amount of points to a {@code Player}.<br>
	 * This method updates the player's score for a specific {@code bossId}.<br>
	 * It also saves the new total to the database.
	 * @param player The {@code Player} receiving the points.
	 * @param bossId The unique identifier for the boss.
	 * @param points The number of points to add.
	 */
	public void addPoints(Player player, int bossId, int points)
	{
		final Map<Integer, Integer> tmpPoint = _list.computeIfAbsent(player.getObjectId(), _ -> new HashMap<>());
		updatePointsInDB(player, bossId, tmpPoint.merge(bossId, points, Integer::sum));
	}
	
	/**
	 * Retrieves the total points for a specific owner.<br>
	 * This method sums all points associated with the given {@code ownerId}.<br>
	 * It returns 0 if no points are found.
	 * @param ownerId The unique identifier of the owner to check.
	 * @return The total sum of points as an {@code int}.
	 */
	public int getPointsByOwnerId(int ownerId)
	{
		final Map<Integer, Integer> tmpPoint = _list.get(ownerId);
		int totalPoints = 0;
		if ((tmpPoint == null) || tmpPoint.isEmpty())
		{
			return 0;
		}
		
		for (int points : tmpPoint.values())
		{
			totalPoints += points;
		}
		
		return totalPoints;
	}
	
	/**
	 * Retrieves the points map for a specific player.<br>
	 * It uses the {@code Player} object ID as the key to find the data.
	 * @param player The {@code Player} whose points are being retrieved.
	 * @return A {@code Map<Integer, Integer>} containing the boss IDs and their corresponding points.
	 */
	public Map<Integer, Integer> getList(Player player)
	{
		return _list.get(player.getObjectId());
	}
	
	/**
	 * Removes all raid points from the database.<br>
	 * Clears the internal {@code _list} map.<br>
	 * Logs a warning if an error occurs during the process.
	 */
	public void cleanUp()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("DELETE from character_raid_points WHERE charId > 0"))
		{
			statement.executeUpdate();
			_list.clear();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't clean raid points", e);
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE characters SET raidbossPoints = 0 WHERE charId > 0"))
		{
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't update characters raid points.", e);
		}
	}
	
	/**
	 * Calculates the current rank for a specific player.<br>
	 * This method retrieves the ranking from the global list.<br>
	 * It returns {@code 0} if the player is not found.
	 * @param playerObjId The unique identifier of the player to rank.
	 * @return The numerical rank of the player.
	 */
	public int calculateRanking(int playerObjId)
	{
		return getRankList().getOrDefault(playerObjId, 0);
	}
	
	/**
	 * Retrieves the current leaderboard of players based on their total points.<br>
	 * The results are sorted from highest to lowest score.<br>
	 * Players with 0 points are excluded from this list.
	 * @return A {@code Map<Integer, Integer>} where the key is the player ID and the value is their rank.
	 */
	public Map<Integer, Integer> getRankList()
	{
		final Map<Integer, Integer> tmpPoints = new HashMap<>();
		for (int ownerId : _list.keySet())
		{
			final int totalPoints = getPointsByOwnerId(ownerId);
			if (totalPoints != 0)
			{
				tmpPoints.put(ownerId, totalPoints);
			}
		}
		
		final List<Entry<Integer, Integer>> list = new ArrayList<>(tmpPoints.entrySet());
		list.sort(Comparator.comparingInt(Entry<Integer, Integer>::getValue).reversed());
		int ranking = 1;
		final Map<Integer, Integer> tmpRanking = new HashMap<>();
		for (Entry<Integer, Integer> entry : list)
		{
			tmpRanking.put(entry.getKey(), ranking++);
		}
		
		return tmpRanking;
	}
	
	/**
	 * Retrieves the singleton instance of the {@code RaidBossPointsManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The active {@code RaidBossPointsManager} instance.
	 */
	public static RaidBossPointsManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RaidBossPointsManager INSTANCE = new RaidBossPointsManager();
	}
}
