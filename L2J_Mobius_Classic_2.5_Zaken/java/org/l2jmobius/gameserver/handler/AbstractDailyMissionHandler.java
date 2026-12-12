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
package org.l2jmobius.gameserver.handler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;

/**
 * This class serves as the base handler for managing daily missions in the game.<br>
 * It provides common functionality for tracking and processing mission progress for {@code Player} objects.
 * @author Sdw
 */
public abstract class AbstractDailyMissionHandler extends ListenersContainer
{
	protected Logger LOGGER = Logger.getLogger(getClass().getName());
	
	private final Map<Integer, DailyMissionPlayerEntry> _entries = new ConcurrentHashMap<>();
	private final DailyMissionDataHolder _holder;
	
	/**
	 * Initializes the handler with specific mission data.<br>
	 * This constructor sets up the {@code _holder} field.<br>
	 * It also calls the {@code init()} method to prepare the handler.
	 * @param holder The {@code DailyMissionDataHolder} containing the necessary mission information.
	 */
	protected AbstractDailyMissionHandler(DailyMissionDataHolder holder)
	{
		_holder = holder;
		init();
	}
	
	/**
	 * Retrieves the data holder for daily missions.<br>
	 * This provides access to the shared mission information.
	 * @return the {@code DailyMissionDataHolder} instance.
	 */
	public DailyMissionDataHolder getHolder()
	{
		return _holder;
	}
	
	public abstract boolean isAvailable(Player player);
	
	public abstract void init();
	
	/**
	 * Retrieves the current status of a daily mission for a specific player.<br>
	 * It returns the client ID associated with the mission status.<br>
	 * If no entry exists, it returns the ID for {@code NOT_AVAILABLE}.
	 * @param player The {@code Player} object to check.
	 * @return The integer client ID of the mission status.
	 */
	public int getStatus(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		return entry != null ? entry.getStatus().getClientId() : DailyMissionStatus.NOT_AVAILABLE.getClientId();
	}
	
	/**
	 * Retrieves the current progress of a player's daily mission.<br>
	 * It checks if the player has an active entry in the system.<br>
	 * If no entry exists, it returns {@code 0}.
	 * @param player The {@code Player} object to check.
	 * @return The current progress value as an {@code int}.
	 */
	public int getProgress(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		return entry != null ? entry.getProgress() : 0;
	}
	
	/**
	 * Checks if a player has finished a mission recently.<br>
	 * It retrieves the {@code DailyMissionPlayerEntry} for the given {@code Player}.<br>
	 * The method returns {@code true} only if the entry exists and was completed recently.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the mission was recently completed, otherwise {@code false}.
	 */
	public boolean isRecentlyCompleted(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		return (entry != null) && entry.isRecentlyCompleted();
	}
	
	/**
	 * Resets the daily mission progress for all players.<br>
	 * This method clears the internal {@code _entries} map.<br>
	 * It also removes completed rewards from the database if a reset is triggered.
	 */
	public synchronized void reset()
	{
		if (!_holder.dailyReset())
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM character_daily_rewards WHERE rewardId = ? AND status = ?"))
		{
			ps.setInt(1, _holder.getId());
			ps.setInt(2, DailyMissionStatus.COMPLETED.getClientId());
			ps.execute();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "Error while clearing data for: " + getClass().getSimpleName(), e);
		}
		finally
		{
			_entries.clear();
		}
	}
	
	/**
	 * Checks if a {@code Player} can claim their daily mission reward.<br>
	 * If the requirements are met, it grants the rewards and updates the player's status.
	 * @param player The {@code Player} requesting the reward.
	 * @return {@code true} if the reward was successfully given, or {@code false} otherwise.
	 */
	public boolean requestReward(Player player)
	{
		if (isAvailable(player))
		{
			giveRewards(player);
			
			final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
			entry.setStatus(DailyMissionStatus.COMPLETED);
			entry.setLastCompleted(System.currentTimeMillis());
			entry.setRecentlyCompleted(true);
			storePlayerEntry(entry);
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Grants all available rewards to the specified {@code Player}.<br>
	 * This method iterates through the rewards stored in the {@code DailyMissionDataHolder}.
	 * @param player The {@code Player} who will receive the items.
	 */
	protected void giveRewards(Player player)
	{
		_holder.getRewards().forEach(i -> player.addItem(ItemProcessType.REWARD, i, player, true));
	}
	
	/**
	 * Saves a {@code DailyMissionPlayerEntry} to the database.<br>
	 * This method updates the character daily rewards table.<br>
	 * It also adds the entry to the internal cache if it is missing.
	 * @param entry The {@code DailyMissionPlayerEntry} object containing the data to save.
	 */
	protected void storePlayerEntry(DailyMissionPlayerEntry entry)
	{
		final Integer entryObjectId = entry.getObjectId();
		final int rewardId = entry.getRewardId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO character_daily_rewards (charId, rewardId, status, progress, lastCompleted) VALUES (?, ?, ?, ?, ?)"))
		{
			ps.setInt(1, entryObjectId);
			ps.setInt(2, rewardId);
			ps.setInt(3, entry.getStatus().getClientId());
			ps.setInt(4, entry.getProgress());
			ps.setLong(5, entry.getLastCompleted());
			ps.execute();
			
			// Cache if not exists.
			_entries.computeIfAbsent(entryObjectId, _ -> entry);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error while saving reward " + rewardId + " for player: " + entryObjectId + " in database: ", e);
		}
	}
	
	/**
	 * Retrieves the {@code DailyMissionPlayerEntry} for a specific player.<br>
	 * It checks the internal cache before querying the database.<br>
	 * If no entry exists and {@code createIfNone} is {@code true}, it creates a new one.
	 * @param objectId The unique identifier of the player character.
	 * @param createIfNone Whether to create a new entry if none is found in the cache or database.
	 * @return The {@code DailyMissionPlayerEntry} for the given ID, or {@code null} if not found and creation is disabled.
	 */
	protected DailyMissionPlayerEntry getPlayerEntry(int objectId, boolean createIfNone)
	{
		DailyMissionPlayerEntry entry = _entries.get(objectId);
		if (entry != null)
		{
			return entry;
		}
		
		final int holderId = _holder.getId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM character_daily_rewards WHERE charId = ? AND rewardId = ?"))
		{
			ps.setInt(1, objectId);
			ps.setInt(2, holderId);
			try (ResultSet rs = ps.executeQuery())
			{
				if (rs.next())
				{
					entry = new DailyMissionPlayerEntry(rs.getInt("charId"), rs.getInt("rewardId"), rs.getInt("status"), rs.getInt("progress"), rs.getLong("lastCompleted"));
					_entries.put(objectId, entry);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error while loading reward " + holderId + " for player: " + objectId + " in database: ", e);
		}
		
		if ((entry == null) && createIfNone)
		{
			entry = new DailyMissionPlayerEntry(objectId, holderId);
			_entries.put(objectId, entry);
		}
		
		return entry;
	}
}
