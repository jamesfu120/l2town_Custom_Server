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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the recommendation state of a {@code Player}.<br>
 * It tracks how many recommendations the player has received and can still give, and drives the periodic task that refills the giveable amount.
 * @author Mobius
 */
public class Recommendations
{
	private static final Logger LOGGER = Logger.getLogger(Recommendations.class.getName());
	
	private static final String RESTORE_CHAR_RECOMS = "SELECT charId,target_id FROM character_recommends WHERE charId=?";
	private static final String ADD_CHAR_RECOM = "INSERT INTO character_recommends (charId,target_id) VALUES (?,?)";
	private static final String DELETE_CHAR_RECOMS = "DELETE FROM character_recommends WHERE charId=?";
	
	private final Player _player;
	private int _have; // How much I was recommended by others.
	private int _left; // How many recommendations I can give to others.
	private long _lastUpdate;
	private final Collection<Integer> _recommended = ConcurrentHashMap.newKeySet();
	
	/**
	 * Creates a new {@code Recommendations} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public Recommendations(Player player)
	{
		_player = player;
	}
	
	/**
	 * Retrieves the current recommendation count.
	 * @return The number of recommendations held.
	 */
	public int getHave()
	{
		return _have;
	}
	
	/**
	 * Increments the recommendation count.<br>
	 * The value is capped at a maximum of {@code 255}.
	 */
	protected void increaseHave()
	{
		if (_have < 255)
		{
			_have++;
		}
	}
	
	/**
	 * Sets the recommendation value for the actor.<br>
	 * The input {@code value} is clamped between {@code 0} and {@code 255}.
	 * @param value The new recommendation value to set.
	 */
	public void setHave(int value)
	{
		_have = Math.clamp(value, 0, 255);
	}
	
	/**
	 * Retrieves the current amount of left recommendations.
	 * @return The number of remaining recommendations as an {@code int}.
	 */
	public int getLeft()
	{
		return _left;
	}
	
	/**
	 * Decreases the remaining recommendation count.<br>
	 * This method reduces {@code _left} by 1 if it is greater than 0.
	 */
	protected void decreaseLeft()
	{
		if (_left > 0)
		{
			_left--;
		}
	}
	
	/**
	 * Retrieves the timestamp of the last recommendation update.
	 * @return The {@code long} value representing the last update time.
	 */
	public long getLastUpdate()
	{
		return _lastUpdate;
	}
	
	/**
	 * Updates the timestamp of the last recommendation update.<br>
	 * This method sets the internal {@code _lastUpdate} field.
	 * @param date The new timestamp to set for the last recommendation update.
	 */
	public void setLastUpdate(long date)
	{
		_lastUpdate = date;
	}
	
	/**
	 * Gives a recommendation to the target player.<br>
	 * This method increases the recommendation count for the {@code target}.<br>
	 * It also decreases the remaining recommendations for the current actor.
	 * @param target The {@code Player} who receives the recommendation.
	 */
	public void give(Player target)
	{
		target.getRecommendations().increaseHave();
		decreaseLeft();
		
		final int objectId = target.getObjectId();
		_recommended.add(objectId);
		if (!PlayerConfig.ALT_RECOMMEND)
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement(ADD_CHAR_RECOM))
			{
				ps.setInt(1, _player.getObjectId());
				ps.setInt(2, objectId);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "Failed updating character recommendations for player: " + _player.getObjectId(), e);
			}
		}
	}
	
	/**
	 * Checks if the player is allowed to be recommended.<br>
	 * It returns {@code false} if the target character is in the recommendation list.<br>
	 * Otherwise, it returns {@code true}.
	 * @param target The {@code Player} to check.
	 * @return {@code true} if the player can be recommended, {@code false} otherwise.
	 */
	public boolean canGive(Player target)
	{
		return !_recommended.contains(target.getObjectId());
	}
	
	/**
	 * Restores the character recommendations from the database.<br>
	 * This method fetches all target IDs associated with the current object ID.<br>
	 * It populates the {@code _recommended} collection with these values.
	 */
	public void restore()
	{
		final int objectId = _player.getObjectId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_CHAR_RECOMS))
		{
			ps.setInt(1, objectId);
			final ResultSet rset = ps.executeQuery();
			while (rset.next())
			{
				_recommended.add(rset.getInt("target_id"));
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore Recommendations for player: " + objectId, e);
		}
	}
	
	/**
	 * Validates the recommendation status for a player.<br>
	 * This method checks if the player meets the level and time requirements to update recommendations.<br>
	 * If all conditions are met, it triggers a restart of the recommendation process.
	 * @param recsHave The number of recommendations currently held by the player.
	 * @param recsLeft The number of recommendations remaining for the player.
	 */
	public void check(int recsHave, int recsLeft)
	{
		final Calendar check = Calendar.getInstance();
		check.setTimeInMillis(_lastUpdate);
		check.add(Calendar.DAY_OF_MONTH, 1);
		
		final Calendar min = Calendar.getInstance();
		_have = recsHave;
		_left = recsLeft;
		if ((_player.getStat().getLevel() < 10) || check.after(min))
		{
			return;
		}
		
		restart();
	}
	
	/**
	 * Resets the character recommendation data for the player.<br>
	 * Clears existing recommendations and updates the remaining count based on level.<br>
	 * Updates the last recommendation timestamp to 13:00 of the current or previous day.
	 */
	public void restart()
	{
		_recommended.clear();
		
		if (!PlayerConfig.ALT_RECOMMEND)
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement(DELETE_CHAR_RECOMS))
			{
				ps.setInt(1, _player.getObjectId());
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "Failed cleaning character recommendations for player: " + _player.getObjectId(), e);
			}
		}
		
		final int level = _player.getStat().getLevel();
		// Below level 10 there is nothing to give and nothing drops.
		if (level < 10)
		{
			_left = 0;
		}
		else if (level < 20)
		{
			_left = 3;
			_have--;
		}
		else if (level < 40)
		{
			_left = 6;
			_have -= 2;
		}
		else
		{
			_left = 9;
			_have -= 3;
		}
		
		if (_have < 0)
		{
			_have = 0;
		}
		
		// If we have to update last update time, but it's now before 13, we should set it to yesterday.
		final Calendar update = Calendar.getInstance();
		if (update.get(Calendar.HOUR_OF_DAY) < 13)
		{
			update.add(Calendar.DAY_OF_MONTH, -1);
		}
		
		update.set(Calendar.HOUR_OF_DAY, 13);
		_lastUpdate = update.getTimeInMillis();
	}
}
