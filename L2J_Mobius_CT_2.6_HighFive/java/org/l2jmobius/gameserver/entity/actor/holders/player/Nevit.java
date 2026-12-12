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
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogout;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExNevitAdventEffect;
import org.l2jmobius.gameserver.network.serverpackets.ExNevitAdventPointInfoPacket;
import org.l2jmobius.gameserver.network.serverpackets.ExNevitAdventTimeChange;

/**
 * This class handles the logic for {@code Nevit}'s Blessing.<br>
 * It manages the progression and effects associated with this specific blessing type.
 * @author Janiko
 */
public class Nevit
{
	public Player _player;
	
	private ScheduledFuture<?> _adventTask;
	private ScheduledFuture<?> _nevitEffectTask;
	
	/**
	 * Creates a new {@code Nevit} instance for a specific player.<br>
	 * This constructor initializes the player reference and sets up login/logout listeners if enabled.
	 * @param player The {@code Player} object associated with this blessing.
	 */
	public Nevit(Player player)
	{
		_player = player;
		if (PlayerConfig.NEVIT_ENABLED)
		{
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_LOGIN, (OnPlayerLogin event) -> onPlayerLogin(event), this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_LOGOUT, (OnPlayerLogout event) -> onPlayerLogout(event), this));
		}
	}
	
	/**
	 * Handles the logic when a player logs into the game.<br>
	 * This method resets hunting time if necessary and sends initial blessing packets.<br>
	 * It also triggers visual effects and displays system messages based on current progress.
	 * @param event The {@code OnPlayerLogin} event containing login data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	private void onPlayerLogin(OnPlayerLogin event)
	{
		final Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 6);
		cal.set(Calendar.MINUTE, 30);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		
		// Reset Nevit's Blessing
		final long timeInMillis = cal.getTimeInMillis();
		if ((_player.getLastAccess() < (timeInMillis / 1000)) && (System.currentTimeMillis() > timeInMillis))
		{
			_player.getVariables().set("hunting_time", 0);
		}
		
		// Send Packets
		_player.sendPacket(new ExNevitAdventPointInfoPacket(getAdventPoints()));
		_player.sendPacket(new ExNevitAdventTimeChange(getAdventTime(), true));
		startNevitEffect(_player.getVariables().getInt("nevit_b", 0));
		
		// Set percent
		final int percent = calcPercent(_player.getVariables().getInt("hunting_points", 0));
		if ((percent >= 45) && (percent < 50))
		{
			_player.sendPacket(SystemMessageId.YOU_ARE_STARTING_TO_FEEL_THE_EFFECTS_OF_NEVIT_S_ADVENT_BLESSING);
		}
		else if ((percent >= 50) && (percent < 75))
		{
			_player.sendPacket(SystemMessageId.YOU_ARE_FURTHER_INFUSED_WITH_THE_BLESSINGS_OF_NEVIT_CONTINUE_TO_BATTLE_EVIL_WHEREVER_IT_MAY_LURK);
		}
		else if (percent >= 75)
		{
			_player.sendPacket(SystemMessageId.NEVIT_S_ADVENT_BLESSING_SHINES_STRONGLY_FROM_ABOVE_YOU_CAN_ALMOST_SEE_HIS_DIVINE_AURA);
		}
	}
	
	/**
	 * Handles the logic when a player logs out.<br>
	 * This method stops all active tasks related to Nevit's blessing.<br>
	 * It ensures that effects and timers are properly cleaned up.
	 * @param event The {@code OnPlayerLogout} event containing logout details.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGOUT)
	private void onPlayerLogout(OnPlayerLogout event)
	{
		stopNevitEffectTask(true);
		stopAdventTask(false);
	}
	
	/**
	 * Adds a specific amount of points to the current blessing.<br>
	 * This method updates the total points and checks for special effects.<br>
	 * It also sends relevant system messages based on the new point percentage.
	 * @param value The number of points to add to the current total.
	 */
	public void addPoints(int value)
	{
		if (getEffectTime() > 0)
		{
			setAdventPoints(0);
		}
		else
		{
			setAdventPoints(getAdventPoints() + value);
		}
		
		final int currentAdventPoints = getAdventPoints();
		if (currentAdventPoints > PlayerConfig.NEVIT_MAX_POINTS)
		{
			setAdventPoints(0);
			startNevitEffect(PlayerConfig.NEVIT_BONUS_EFFECT_TIME);
		}
		
		final int percent = calcPercent(currentAdventPoints);
		switch (percent)
		{
			case 45:
			{
				_player.sendPacket(SystemMessageId.YOU_ARE_STARTING_TO_FEEL_THE_EFFECTS_OF_NEVIT_S_ADVENT_BLESSING);
				break;
			}
			case 50:
			{
				_player.sendPacket(SystemMessageId.YOU_ARE_FURTHER_INFUSED_WITH_THE_BLESSINGS_OF_NEVIT_CONTINUE_TO_BATTLE_EVIL_WHEREVER_IT_MAY_LURK);
				break;
			}
			case 75:
			{
				_player.sendPacket(SystemMessageId.NEVIT_S_ADVENT_BLESSING_SHINES_STRONGLY_FROM_ABOVE_YOU_CAN_ALMOST_SEE_HIS_DIVINE_AURA);
				break;
			}
		}
		
		_player.sendPacket(new ExNevitAdventPointInfoPacket(currentAdventPoints));
	}
	
	/**
	 * Starts the periodic advent task for the player.<br>
	 * This method checks if the {@code _adventTask} is null and if the current time is valid.<br>
	 * It schedules a new {@code AdventTask} using the {@code ThreadPool}.<br>
	 * It also sends an {@code ExNevitAdventTimeChange} packet to the player.
	 */
	public void startAdventTask()
	{
		if (_adventTask == null)
		{
			synchronized (this)
			{
				final int adventTime = getAdventTime();
				if ((_adventTask == null) && (adventTime < PlayerConfig.NEVIT_ADVENT_TIME))
				{
					_adventTask = ThreadPool.schedule(new AdventTask(), 30000);
					_player.sendPacket(new ExNevitAdventTimeChange(adventTime, false));
				}
			}
		}
	}
	
	public class AdventTask implements Runnable
	{
		@Override
		public void run()
		{
			setAdventTime(getAdventTime() + 30);
			if (getAdventTime() >= PlayerConfig.NEVIT_ADVENT_TIME)
			{
				setAdventTime(PlayerConfig.NEVIT_ADVENT_TIME);
				stopAdventTask(true);
			}
			else
			{
				addPoints(72);
				if ((getAdventTime() % 60) == 0)
				{
					_player.sendPacket(new ExNevitAdventTimeChange(getAdventTime(), false));
				}
			}
			
			stopAdventTask(false);
		}
	}
	
	/**
	 * Stops the scheduled advent task for the player.<br>
	 * Cancels the {@code _adventTask} if it is currently running.<br>
	 * Optionally sends a packet to update the player's time.
	 * @param sendPacket Set to {@code true} to notify the player of the change via a packet.
	 */
	public synchronized void stopAdventTask(boolean sendPacket)
	{
		if (_adventTask != null)
		{
			_adventTask.cancel(true);
			_adventTask = null;
		}
		
		if (sendPacket)
		{
			_player.sendPacket(new ExNevitAdventTimeChange(getAdventTime(), true));
		}
	}
	
	/**
	 * Starts the Nevit blessing effect for the player.<br>
	 * This method updates the remaining time and sends the necessary packets to the client.<br>
	 * It also schedules a task to end the effect after the specified duration.
	 * @param timeValue The amount of time in seconds to apply the effect.
	 */
	public synchronized void startNevitEffect(int timeValue)
	{
		int time = timeValue;
		final int effectTime = getEffectTime();
		if (effectTime > 0)
		{
			stopNevitEffectTask(false);
			time += effectTime;
		}
		
		if ((PlayerConfig.NEVIT_IGNORE_ADVENT_TIME || (getAdventTime() < PlayerConfig.NEVIT_ADVENT_TIME)) && (time > 0))
		{
			_player.getVariables().set("nevit_b", time);
			_player.sendPacket(new ExNevitAdventEffect(time));
			_player.sendPacket(SystemMessageId.THE_ANGEL_NEVIT_HAS_BLESSED_YOU_FROM_ABOVE_YOU_ARE_IMBUED_WITH_FULL_VITALITY_AS_WELL_AS_A_VITALITY_REPLENISHING_EFFECT_AND_SHOULD_YOU_DIE_YOU_WILL_NOT_LOSE_EXP);
			_player.startAbnormalVisualEffect(true, AbnormalVisualEffect.NAVIT_ADVENT);
			_nevitEffectTask = ThreadPool.schedule(new NevitEffectEnd(), time * 1000);
		}
	}
	
	public class NevitEffectEnd implements Runnable
	{
		@Override
		public void run()
		{
			if (PlayerConfig.NEVIT_IGNORE_ADVENT_TIME)
			{
				setAdventTime(0);
			}
			
			_player.getVariables().remove("nevit_b");
			_player.sendPacket(new ExNevitAdventEffect(0));
			_player.sendPacket(new ExNevitAdventPointInfoPacket(getAdventPoints()));
			_player.sendPacket(SystemMessageId.NEVIT_S_ADVENT_BLESSING_HAS_ENDED_CONTINUE_YOUR_JOURNEY_AND_YOU_WILL_SURELY_MEET_HIS_FAVOR_AGAIN_SOMETIME_SOON);
			_player.stopAbnormalVisualEffect(true, AbnormalVisualEffect.NAVIT_ADVENT);
			stopNevitEffectTask(false);
		}
	}
	
	/**
	 * Stops the scheduled Nevit effect task.<br>
	 * This method cancels the active task and clears it from memory.<br>
	 * It can optionally save the remaining time to the player's variables.
	 * @param saveTime Set to {@code true} to persist the current effect time, or {@code false} to ignore saving.
	 */
	public synchronized void stopNevitEffectTask(boolean saveTime)
	{
		if (_nevitEffectTask != null)
		{
			if (saveTime)
			{
				final int time = getEffectTime();
				if (time > 0)
				{
					_player.getVariables().set("nevit_b", time);
				}
				else
				{
					_player.getVariables().remove("nevit_b");
				}
			}
			
			_nevitEffectTask.cancel(true);
			_nevitEffectTask = null;
		}
	}
	
	/**
	 * Retrieves the {@code Player} associated with this instance.
	 * @return the current {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the unique identifier of the associated player.<br>
	 * This method calls {@code getObjectId()} on the internal {@code Player} object.
	 * @return The unique ID of the player as an {@code int}.
	 */
	public int getObjectId()
	{
		return _player.getObjectId();
	}
	
	/**
	 * Retrieves the remaining time for the Nevit effect.<br>
	 * It checks if {@code _nevitEffectTask} is active.<br>
	 * If no task exists, it returns {@code 0}.<br>
	 * Otherwise, it returns the delay in seconds as an {@code int}.
	 * @return The remaining time of the Nevit effect in seconds.
	 */
	private int getEffectTime()
	{
		if (_nevitEffectTask == null)
		{
			return 0;
		}
		
		return (int) Math.max(0, _nevitEffectTask.getDelay(TimeUnit.SECONDS));
	}
	
	/**
	 * Checks if the Nevit's Blessing effect is currently active.<br>
	 * It verifies that the {@code _nevitEffectTask} exists and has a remaining delay.
	 * @return {@code true} if the blessing is active, {@code false} otherwise.
	 */
	public boolean isAdventBlessingActive()
	{
		return ((_nevitEffectTask != null) && (_nevitEffectTask.getDelay(TimeUnit.MILLISECONDS) > 0));
	}
	
	/**
	 * Calculates the percentage of current points relative to the maximum allowed.<br>
	 * This method uses {@code PlayerConfig.NEVIT_MAX_POINTS} as the base value.
	 * @param points The current number of points to calculate.
	 * @return The calculated percentage as an {@code int}.
	 */
	public static int calcPercent(int points)
	{
		return (int) ((100.0D / PlayerConfig.NEVIT_MAX_POINTS) * points);
	}
	
	/**
	 * Updates the hunting points for the player.<br>
	 * This method saves the provided value to the player's variables.
	 * @param points The new number of hunting points to set.
	 */
	public void setAdventPoints(int points)
	{
		_player.getVariables().set("hunting_points", points);
	}
	
	/**
	 * Sets the hunting time for the player.<br>
	 * This updates the {@code hunting_time} variable in the player's variables list.
	 * @param time The new time value to set.
	 */
	public void setAdventTime(int time)
	{
		_player.getVariables().set("hunting_time", time);
	}
	
	/**
	 * Retrieves the current number of advent points for the player.<br>
	 * This value is only returned if {@code PlayerConfig.NEVIT_ENABLED} is true.<br>
	 * If the feature is disabled, it returns 0.
	 * @return The amount of hunting points as an {@code int}.
	 */
	public int getAdventPoints()
	{
		return PlayerConfig.NEVIT_ENABLED ? _player.getVariables().getInt("hunting_points", 0) : 0;
	}
	
	/**
	 * Retrieves the current hunting time for the player.<br>
	 * This value is only returned if {@code PlayerConfig.NEVIT_ENABLED} is true.<br>
	 * If the feature is disabled, it returns {@code 0}.
	 * @return The integer value of the hunting time or {@code 0}.
	 */
	public int getAdventTime()
	{
		return PlayerConfig.NEVIT_ENABLED ? _player.getVariables().getInt("hunting_time", 0) : 0;
	}
}
