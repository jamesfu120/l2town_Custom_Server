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
package org.l2jmobius.gameserver.data.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This class handles database operations for costumes.<br>
 * It provides methods to manage costume data within the {@code sql} system.
 * @author JoeAlisson, GolbergSoft
 */
public class CostumeTable
{
	private static final Logger LOGGER = Logger.getLogger(CostumeTable.class.getName());
	private int _playerId;
	private int _id;
	private long _amount;
	private boolean _locked;
	private boolean _isNew;
	
	/**
	 * Creates a new {@code CostumeTable} instance for a specific player.<br>
	 * This method initializes the table with the provided {@code costumeId}.<br>
	 * It automatically sets the player ID and marks the entry as new.
	 * @param costumeId The unique identifier of the costume.
	 * @param player The {@code Player} object associated with this costume.
	 * @return A new {@code CostumeTable} instance.
	 */
	public static CostumeTable of(int costumeId, Player player)
	{
		final CostumeTable data = new CostumeTable();
		data._playerId = player.getObjectId();
		data._id = costumeId;
		data._isNew = true;
		return data;
	}
	
	/**
	 * Increases the {@code _amount} value by 1.<br>
	 * This method also triggers an update to the database.
	 */
	public void increaseAmount()
	{
		_amount++;
		update();
	}
	
	/**
	 * Updates the locked status of this costume.<br>
	 * This method sets the {@code _locked} field to the provided value.<br>
	 * It then calls the internal {@code update()} method to save changes.
	 * @param lock The new lock state to apply.
	 */
	public void setLockedAndUpdate(boolean lock)
	{
		_locked = lock;
		update();
	}
	
	/**
	 * Sets the locked status of this costume.<br>
	 * This method updates the {@code _locked} field.
	 * @param lock The new lock state to apply. Use {@code true} to lock and {@code false} to unlock.
	 */
	public void setLocked(boolean lock)
	{
		_locked = lock;
	}
	
	/**
	 * Checks if the costume is currently locked.<br>
	 * This method returns the current status of the {@code _locked} field.
	 * @return {@code true} if the costume is locked, {@code false} otherwise.
	 */
	public boolean isLocked()
	{
		return _locked;
	}
	
	/**
	 * Decreases the current quantity of a costume.<br>
	 * This method updates the internal {@code _amount} field.<br>
	 * It also triggers an update to the database.
	 * @param amount The number to subtract from the total count.
	 */
	public void reduceCount(long amount)
	{
		_amount -= amount;
		update();
	}
	
	/**
	 * Retrieves the unique identifier for the player.<br>
	 * This value is stored in the {@code _playerId} field.
	 * @return The {@code int} ID of the player associated with this costume.
	 */
	public int getPlayerId()
	{
		return _playerId;
	}
	
	/**
	 * Sets the unique identifier for the player.<br>
	 * This value is stored in the {@code _playerId} field.
	 * @param playerId The unique ID of the player to associate with this costume.
	 */
	public void setPlayerId(int playerId)
	{
		_playerId = playerId;
	}
	
	/**
	 * Retrieves the unique identifier for this costume.<br>
	 * This value is used to identify the specific costume record.
	 * @return The {@code int} id of the costume.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Sets the unique identifier for this costume.<br>
	 * This updates the {@code _id} field of the {@code CostumeTable}.
	 * @param id The new integer ID to assign.
	 */
	public void setId(int id)
	{
		_id = id;
	}
	
	/**
	 * Retrieves the current amount of the costume.<br>
	 * This value represents the total count stored in the {@code CostumeTable}.
	 * @return The current amount as a {@code long}.
	 */
	public long getAmount()
	{
		return _amount;
	}
	
	/**
	 * Sets the total quantity of the costume.<br>
	 * This updates the {@code _amount} field for this {@code CostumeTable}.
	 * @param amount The new quantity to set.
	 */
	public void setAmount(long amount)
	{
		_amount = amount;
	}
	
	/**
	 * Updates the new status of the costume.<br>
	 * This method sets the {@code _isNew} field to the provided value.
	 * @param isNew The boolean value to set for the new status.
	 */
	public void setNew(boolean isNew)
	{
		_isNew = isNew;
	}
	
	/**
	 * Checks if the costume is marked as new.<br>
	 * It then updates the {@code _isNew} status to {@code false}.
	 * @return {@code true} if the costume was new before the change, otherwise {@code false}.
	 */
	public boolean checkIsNewAndChange()
	{
		final boolean ret = _isNew;
		_isNew = false;
		return ret;
	}
	
	/**
	 * Updates the costume data in the database.<br>
	 * It saves the current values of {@code _amount}, {@code _locked}, {@code _playerId}, and {@code _id}.<br>
	 * Any {@code SQLException} is logged as a warning.
	 */
	private void update()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE character_costumes SET amount = ?, locked = ? WHERE player_id = ? AND id = ?"))
		{
			ps.setLong(1, _amount);
			ps.setBoolean(2, _locked);
			ps.setInt(3, _playerId);
			ps.setInt(4, _id);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "update: ", e);
		}
	}
	
	/**
	 * Loads the costume data from the database.<br>
	 * It fetches the {@code amount} and {@code locked} status for a specific player.<br>
	 * If an error occurs, it logs a warning to the logger.
	 */
	public void load()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT amount, locked FROM character_costumes WHERE player_id = ? AND id = ?"))
		{
			ps.setInt(1, _playerId);
			ps.setInt(2, _id);
			try (ResultSet rs = ps.executeQuery())
			{
				if (rs.next())
				{
					_amount = rs.getLong("amount");
					_locked = rs.getBoolean("locked");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "load: ", e);
		}
	}
	
	/**
	 * Retrieves all costume records for a specific player from the database.<br>
	 * It fetches data based on the {@code Player} object ID.<br>
	 * If an error occurs, it logs a warning and returns an empty list.
	 * @param player The {@code Player} whose costumes need to be loaded.
	 * @return A {@code List} of {@code CostumeTable} objects associated with the player.
	 */
	public static List<CostumeTable> getCostumesForPlayer(Player player)
	{
		final List<CostumeTable> costumes = new ArrayList<>();
		final int playerId = player.getObjectId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT id, amount, locked FROM character_costumes WHERE player_id = ?"))
		{
			ps.setInt(1, playerId);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final CostumeTable data = new CostumeTable();
					data._playerId = playerId;
					data._id = rs.getInt("id");
					data._amount = rs.getLong("amount");
					data._locked = rs.getBoolean("locked");
					data._isNew = false; // Assume that costumes loaded from DB are not new.
					costumes.add(data);
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "getCostumesForPlayer: ", e);
		}
		
		return costumes;
	}
}
