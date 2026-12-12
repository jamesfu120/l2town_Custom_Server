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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.util.Calendar;
import java.util.List;
import java.util.function.Function;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.enums.player.MissionResetType;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.handler.DailyMissionHandler;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class stores the progress and state of daily missions for a {@code Player}.<br>
 * It manages data such as completion status, current progress, and reset information.<br>
 * Use this holder to access or update mission-related statistics during gameplay.
 * @author Sdw
 */
public class DailyMissionDataHolder
{
	private final int _id;
	private final List<ItemHolder> _rewardsItems;
	private final List<PlayerClass> _classRestriction;
	private final int _requiredCompletions;
	private final StatSet _params;
	private final boolean _dailyReset;
	private final boolean _isOneTime;
	private final AbstractDailyMissionHandler _handler;
	private final MissionResetType _missionResetSlot;
	
	/**
	 * Creates a new instance of {@code DailyMissionDataHolder}.<br>
	 * This constructor initializes the mission data using a {@code StatSet}.<br>
	 * It maps values from the set to internal fields like rewards and restrictions.
	 * @param set The {@code StatSet} containing all configuration data for the mission.
	 */
	public DailyMissionDataHolder(StatSet set)
	{
		final Function<DailyMissionDataHolder, AbstractDailyMissionHandler> handler = DailyMissionHandler.getInstance().getHandler(set.getString("handler"));
		_id = set.getInt("id");
		_requiredCompletions = set.getInt("requiredCompletion", 0);
		_rewardsItems = set.getList("items", ItemHolder.class);
		_classRestriction = set.getList("classRestriction", PlayerClass.class);
		_params = set.getObject("params", StatSet.class);
		_dailyReset = set.getBoolean("dailyReset", true);
		_isOneTime = set.getBoolean("isOneTime", true);
		_handler = handler != null ? handler.apply(this) : null;
		_missionResetSlot = set.getObject("duration", MissionResetType.class, MissionResetType.DAY);
	}
	
	/**
	 * Retrieves the unique identifier for this mission.<br>
	 * This value is used to distinguish between different missions.
	 * @return The {@code int} ID of the daily mission.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the list of classes restricted for this mission.<br>
	 * This method returns all {@code PlayerClass} types that are allowed or excluded.
	 * @return a {@code List} of {@code PlayerClass} objects.
	 */
	public List<PlayerClass> getClassRestriction()
	{
		return _classRestriction;
	}
	
	/**
	 * Retrieves the list of rewards for this mission.<br>
	 * Each reward is stored as an {@code ItemHolder}.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getRewards()
	{
		return _rewardsItems;
	}
	
	/**
	 * Retrieves the number of times a mission must be completed.<br>
	 * This value defines the goal for the daily mission.
	 * @return The total number of required completions.
	 */
	public int getRequiredCompletions()
	{
		return _requiredCompletions;
	}
	
	/**
	 * Retrieves the configuration parameters for this mission.<br>
	 * These values are stored in a {@code StatSet}.
	 * @return the {@code StatSet} containing the mission parameters.
	 */
	public StatSet getParams()
	{
		return _params;
	}
	
	/**
	 * Checks if the daily mission should be reset every day.<br>
	 * Returns {@code true} if it is a recurring daily mission.<br>
	 * Returns {@code false} if it is not a daily reset mission.
	 * @return the reset status of this mission.
	 */
	public boolean dailyReset()
	{
		return _dailyReset;
	}
	
	/**
	 * Checks if the mission is a one-time task.<br>
	 * Returns {@code true} if the mission can only be completed once.<br>
	 * Returns {@code false} if the mission repeats.
	 * @return The completion status of the one-time flag.
	 */
	public boolean isOneTime()
	{
		return _isOneTime;
	}
	
	/**
	 * Checks if the mission can be shown to a specific player.<br>
	 * It verifies if the mission is not completed or is repeatable.<br>
	 * It also checks if the player's class meets the requirements.
	 * @param player The {@code Player} to check against.
	 * @return {@code true} if the mission should be displayed, {@code false} otherwise.
	 */
	public boolean isDisplayable(Player player)
	{
		return (!_isOneTime || (getStatus(player) != DailyMissionStatus.COMPLETED.getClientId())) && (_classRestriction.isEmpty() || _classRestriction.contains(player.getPlayerClass()));
	}
	
	/**
	 * This method handles the request for a mission reward.<br>
	 * It checks if the {@code _handler} exists and if the player can see it.<br>
	 * If both conditions are met, it calls the handler's reward logic.
	 * @param player The {@code Player} who is requesting the reward.
	 */
	public void requestReward(Player player)
	{
		if ((_handler != null) && isDisplayable(player))
		{
			_handler.requestReward(player);
		}
	}
	
	/**
	 * Retrieves the current status of a daily mission for a specific player.<br>
	 * It uses the internal handler to determine the progress state.<br>
	 * If no handler exists, it returns the client ID for {@code DailyMissionStatus.NOT_AVAILABLE}.
	 * @param player The {@code Player} whose mission status is being checked.
	 * @return The integer client ID representing the current mission status.
	 */
	public int getStatus(Player player)
	{
		return _handler != null ? _handler.getStatus(player) : DailyMissionStatus.NOT_AVAILABLE.getClientId();
	}
	
	/**
	 * Retrieves the current progress of a daily mission for a specific player.<br>
	 * It uses the internal handler to calculate the value.<br>
	 * If no handler exists, it returns the client ID for {@code DailyMissionStatus.NOT_AVAILABLE}.
	 * @param player The {@code Player} whose progress is being checked.
	 * @return The current progress as an {@code int}.
	 */
	public int getProgress(Player player)
	{
		return _handler != null ? _handler.getProgress(player) : DailyMissionStatus.NOT_AVAILABLE.getClientId();
	}
	
	/**
	 * Resets the mission progress based on specific time conditions.<br>
	 * This method checks the {@code _missionResetSlot} and current date.<br>
	 * It triggers a reset via the {@code _handler} if requirements are met.
	 */
	public void reset()
	{
		if (_handler != null)
		{
			if ((_missionResetSlot == MissionResetType.WEEK) && (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY))
			{
				_handler.reset();
			}
			else if ((_missionResetSlot == MissionResetType.MONTH) && (Calendar.getInstance().get(Calendar.DAY_OF_MONTH) == 1))
			{
				_handler.reset();
			}
			else if ((_missionResetSlot == MissionResetType.WEEKEND) && (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY))
			{
				_handler.reset();
			}
			else if (_dailyReset)
			{
				_handler.reset();
			}
		}
	}
}
