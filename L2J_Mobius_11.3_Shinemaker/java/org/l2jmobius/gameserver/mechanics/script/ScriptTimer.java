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
package org.l2jmobius.gameserver.mechanics.script;

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * A named timer of a script, fired once after a delay or repeatedly at a fixed rate.<br>
 * It fires the script's timer event, and an NPC or a player it is bound to cancels it when they leave.
 * @author Mobius
 */
public class ScriptTimer
{
	private final Quest _script;
	private final String _name;
	private final StatSet _params;
	private final Npc _npc;
	private final Player _player;
	private final ScriptTimerKey _key;
	private final boolean _repeating;
	private final ScheduledFuture<?> _task;
	
	/**
	 * Creates and schedules a script timer.
	 * @param script the script the timer belongs to
	 * @param name the timer name
	 * @param params the timer parameters, or {@code null}
	 * @param delay the delay in milliseconds before the first run
	 * @param period the period in milliseconds between runs of a repeating timer, or {@code 0} for a one-shot timer
	 * @param npc the NPC the timer is bound to, or {@code null}
	 * @param player the player the timer is bound to, or {@code null}
	 */
	public ScriptTimer(Quest script, String name, StatSet params, long delay, long period, Npc npc, Player player)
	{
		_script = script;
		_name = name;
		_params = params;
		_npc = npc;
		_player = player;
		_key = new ScriptTimerKey(npc, player);
		_repeating = period > 0;
		_task = _repeating ? ThreadPool.scheduleAtFixedRate(this::run, delay, period) : ThreadPool.schedule(this::run, delay);
		
		if (npc != null)
		{
			npc.addScriptTimer(this);
		}
		
		if (player != null)
		{
			player.addScriptTimer(this);
		}
	}
	
	/**
	 * Identifies a timer among the timers of its name by the NPC and player it is bound to.
	 * @param npc the NPC, or {@code null}
	 * @param player the player, or {@code null}
	 */
	public record ScriptTimerKey(Npc npc, Player player)
	{
	}
	
	/**
	 * Fires the timer, a one-shot timer leaves its script, NPC and player first.
	 */
	private void run()
	{
		if (!_repeating)
		{
			release();
		}
		
		_script.onTimerEvent(_name, _params, _npc, _player);
	}
	
	/**
	 * Removes the timer from its script, NPC and player.
	 */
	private void release()
	{
		_script.removeScriptTimer(this);
		if (_npc != null)
		{
			_npc.removeScriptTimer(this);
		}
		
		if (_player != null)
		{
			_player.removeScriptTimer(this);
		}
	}
	
	/**
	 * Stops the timer and removes it from its script, NPC and player.
	 */
	public void cancel()
	{
		stopTask();
		release();
	}
	
	/**
	 * Stops the timer and removes it from its script only, for an NPC or player clearing its own timer list.
	 */
	public void cancelTask()
	{
		stopTask();
		_script.removeScriptTimer(this);
	}
	
	/**
	 * Stops the scheduled task.
	 */
	private void stopTask()
	{
		if (!_task.isDone())
		{
			_task.cancel(false);
		}
	}
	
	/**
	 * @return the NPC and player this timer is bound to, which identify it among the timers of its name
	 */
	public ScriptTimerKey getKey()
	{
		return _key;
	}
	
	/**
	 * @return the timer name
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * @return the timer parameters, or {@code null}
	 */
	public StatSet getParams()
	{
		return _params;
	}
	
	/**
	 * @return the NPC the timer is bound to, or {@code null}
	 */
	public Npc getNpc()
	{
		return _npc;
	}
	
	/**
	 * @return the player the timer is bound to, or {@code null}
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * @return {@code true} while the timer is scheduled
	 */
	public boolean isActive()
	{
		return !_task.isDone();
	}
	
	/**
	 * @return {@code true} when the timer fires again after every period
	 */
	public boolean isRepeating()
	{
		return _repeating;
	}
	
	@Override
	public String toString()
	{
		return "ScriptTimer[" + _name + " script: " + _script.getClass().getSimpleName() + " npc: " + _npc + " player: " + _player + " repeating: " + _repeating + "]";
	}
}
