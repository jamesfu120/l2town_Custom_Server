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

import java.util.Calendar;

import org.l2jmobius.gameserver.config.AttendanceRewardsConfig;
import org.l2jmobius.gameserver.data.xml.AttendanceRewardData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;

/**
 * Manages the attendance reward state of a {@code Player}.<br>
 * It tracks the current reward index and the delay before the next claim.<br>
 * The state lives in player and account variables rather than its own table.
 * @author Mobius
 */
public class Attendance
{
	private final Player _player;
	
	/**
	 * Creates a new {@code Attendance} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public Attendance(Player player)
	{
		_player = player;
	}
	
	/**
	 * Retrieves the current attendance information for the player.<br>
	 * This method calculates if a reward is available based on the last claim time.<br>
	 * It also determines the next reward index to be granted.
	 * @return an {@code AttendanceProgress} containing the reward index and eligibility status.
	 */
	public AttendanceProgress getProgress()
	{
		// Get reset time.
		final Calendar calendar = Calendar.getInstance();
		if ((calendar.get(Calendar.HOUR_OF_DAY) < 6) || ((calendar.get(Calendar.HOUR_OF_DAY) == 6) && (calendar.get(Calendar.MINUTE) < 30)))
		{
			calendar.add(Calendar.DAY_OF_MONTH, -1);
		}
		
		calendar.set(Calendar.HOUR_OF_DAY, 6);
		calendar.set(Calendar.MINUTE, 30);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		
		// Get last player reward time.
		final long receiveDate;
		int rewardIndex;
		if (AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT)
		{
			final AccountVariables accountVars = _player.getAccountVariables();
			receiveDate = accountVars.getLong(PlayerVariables.ATTENDANCE_DATE, 0);
			rewardIndex = accountVars.getInt(PlayerVariables.ATTENDANCE_INDEX, 0);
		}
		else
		{
			final PlayerVariables vars = _player.getVariables();
			receiveDate = vars.getLong(PlayerVariables.ATTENDANCE_DATE, 0);
			rewardIndex = vars.getInt(PlayerVariables.ATTENDANCE_INDEX, 0);
		}
		
		// Check if player can receive reward today.
		boolean canBeRewarded = false;
		if (calendar.getTimeInMillis() > receiveDate)
		{
			canBeRewarded = true;
			
			// Reset index if max is reached.
			if (rewardIndex >= AttendanceRewardData.getInstance().getRewardsCount())
			{
				rewardIndex = 0;
			}
		}
		
		return new AttendanceProgress(rewardIndex, canBeRewarded);
	}
	
	/**
	 * Updates the attendance information for the player.<br>
	 * This method calculates the time for the next available reward.<br>
	 * It saves the new date and index to either account or character variables.
	 * @param rewardIndex The index of the reward to be granted.
	 */
	public void setProgress(int rewardIndex)
	{
		// At 6:30 next day, another reward may be taken.
		final Calendar nextReward = Calendar.getInstance();
		nextReward.set(Calendar.MINUTE, 30);
		if (nextReward.get(Calendar.HOUR_OF_DAY) >= 6)
		{
			nextReward.add(Calendar.DATE, 1);
		}
		
		nextReward.set(Calendar.HOUR_OF_DAY, 6);
		final long nextRewardTime = nextReward.getTimeInMillis();
		if (AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT)
		{
			_player.getAccountVariables().set(PlayerVariables.ATTENDANCE_DATE, nextRewardTime);
			_player.getAccountVariables().set(PlayerVariables.ATTENDANCE_INDEX, rewardIndex);
		}
		else
		{
			_player.getVariables().set(PlayerVariables.ATTENDANCE_DATE, nextRewardTime);
			_player.getVariables().set(PlayerVariables.ATTENDANCE_INDEX, rewardIndex);
		}
	}
}
