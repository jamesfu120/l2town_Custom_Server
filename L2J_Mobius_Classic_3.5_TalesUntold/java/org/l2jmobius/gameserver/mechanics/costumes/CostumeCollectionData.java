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
package org.l2jmobius.gameserver.mechanics.costumes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This class manages the data related to a player's costume collection.<br>
 * It handles the retrieval and storage of costumes owned by a {@code Player}.
 * @author JoeAlisson, GolbergSoft
 */
public class CostumeCollectionData
{
	private static final Logger LOGGER = Logger.getLogger(CostumeCollectionData.class.getName());
	
	private static final String UPDATE_REUSE_TIME = "UPDATE character_costume_collection SET reuse=? WHERE player_id=? AND id=?";
	private static final String INSERT_COSTUME = "INSERT INTO character_costume_collection (player_id, id, reuse) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE reuse=VALUES(reuse)";
	
	private int _playerId;
	private int _id;
	private int _reuse;
	
	public static final CostumeCollectionData DEFAULT = new CostumeCollectionData();
	
	/**
	 * Creates a new {@code CostumeCollectionData} object.<br>
	 * This method initializes the data using the provided player and costume details.
	 * @param player The {@code Player} who owns the costume.
	 * @param id The unique identifier for the costume.
	 * @param reuseTime The time in seconds until the costume can be reused.
	 * @return A new instance of {@code CostumeCollectionData}.
	 */
	public static CostumeCollectionData of(Player player, int id, int reuseTime)
	{
		final CostumeCollectionData collection = new CostumeCollectionData();
		collection._playerId = player.getObjectId();
		collection._id = id;
		collection._reuse = reuseTime;
		return collection;
	}
	
	/**
	 * Returns the unique identifier for this costume.<br>
	 * This value corresponds to the {@code id} field in the database.
	 * @return The integer ID of the costume.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Updates the current reuse time for this costume.<br>
	 * It sets the new value to one second from the current time.<br>
	 * This method then saves the updated value to the database.
	 */
	public void updateReuseTime()
	{
		_reuse = (int) Instant.now().plus(Duration.ofSeconds(1)).getEpochSecond();
		updateReuseTimeInDB();
	}
	
	/**
	 * Updates the reuse time in the database.<br>
	 * This method uses the {@code UPDATE_REUSE_TIME} query to save changes.<br>
	 * It logs a warning if a {@code SQLException} occurs.
	 */
	private void updateReuseTimeInDB()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(UPDATE_REUSE_TIME))
		{
			ps.setInt(1, _reuse);
			ps.setInt(2, _playerId);
			ps.setInt(3, _id);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.warning("Error updating reuse time for player ID: " + _playerId + ", costume ID: " + _id + ", " + e.getMessage());
		}
	}
	
	/**
	 * Gets the remaining time until this costume can be reused.<br>
	 * It calculates the difference between the reuse timestamp and the current time.<br>
	 * The result will never be less than {@code 0}.
	 * @return The number of seconds remaining until the costume is available.
	 */
	public int getReuseTime()
	{
		return (int) Math.max(0, _reuse - Instant.now().getEpochSecond());
	}
	
	/**
	 * Saves a new costume to the database.<br>
	 * This method handles the insertion or update of costume data for a specific player.<br>
	 * It logs a warning if a {@code SQLException} occurs during the process.
	 * @param player The {@code Player} object who owns the costume.
	 * @param id The unique identifier for the costume.
	 * @param reuseTime The time in seconds before the costume can be reused.
	 */
	public static void createCostumeInDB(Player player, int id, int reuseTime)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(INSERT_COSTUME))
		{
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, id);
			ps.setInt(3, reuseTime);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.warning("Error creating costume in DB for player ID: " + player.getObjectId() + ", costume ID: " + id + ", " + e.getMessage());
		}
	}
}
