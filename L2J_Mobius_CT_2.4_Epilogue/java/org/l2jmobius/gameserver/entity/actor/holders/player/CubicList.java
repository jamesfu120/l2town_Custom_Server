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

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentSkipListMap;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;

/**
 * Manages the cubics of a {@code Player}.<br>
 * It handles summoning, lookup and stopping the active cubics.
 * @author Mobius
 */
public class CubicList
{
	private final Player _player;
	private final Map<Integer, Cubic> _entries = new ConcurrentSkipListMap<>();
	private final ConcurrentLinkedDeque<Integer> _order = new ConcurrentLinkedDeque<>();
	
	/**
	 * Creates a new {@code CubicList} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public CubicList(Player player)
	{
		_player = player;
	}
	
	/**
	 * Adds a new {@code Cubic} object to the actor and manages its order.<br>
	 * This method creates a new instance, stores it in the internal map, and updates the sequence.
	 * @param cubicId The unique identifier for the {@code Cubic}.
	 * @param level The level of the {@code Cubic}.
	 * @param cubicPower The power value of the {@code Cubic}.
	 * @param cubicDelay The delay time for the {@code Cubic}.
	 * @param cubicSkillChance The chance to trigger a skill.
	 * @param cubicMaxCount The maximum count allowed for this {@code Cubic}.
	 * @param cubicDuration The duration of the {@code Cubic} effect.
	 * @param givenByOther A boolean indicating if the {@code Cubic} was provided by another entity.
	 * @return The previous {@code Cubic} associated with the given {@code cubicId}, or {@code null} if none existed.
	 */
	public Cubic add(int cubicId, int level, double cubicPower, int cubicDelay, int cubicSkillChance, int cubicMaxCount, int cubicDuration, boolean givenByOther)
	{
		final Cubic cubic = new Cubic(_player, cubicId, level, (int) cubicPower, cubicDelay, cubicSkillChance, cubicMaxCount, cubicDuration, givenByOther);
		final Cubic oldCubic = _entries.put(cubicId, cubic);
		_order.remove(cubicId);
		_order.add(cubicId);
		return oldCubic;
	}
	
	/**
	 * Retrieves the collection of cubic items.
	 * @return a {@code Map} where the key is an {@code Integer} and the value is a {@code Cubic}.
	 */
	public Map<Integer, Cubic> getCubics()
	{
		return Collections.unmodifiableMap(_entries);
	}
	
	/**
	 * Retrieves a {@code Cubic} object based on its unique identifier.<br>
	 * This method looks up the cubic in the internal collection.
	 * @param cubicId The unique ID of the cubic to find.
	 * @return The {@code Cubic} object associated with the provided ID, or {@code null} if not found.
	 */
	public Cubic getById(int cubicId)
	{
		return _entries.get(cubicId);
	}
	
	/**
	 * Removes a specific {@code Cubic} from the active collection.<br>
	 * This method stops all actions and cancels disappearance for the removed object.
	 * @param cubicId The unique identifier of the {@code Cubic} to remove.
	 * @return The {@code Cubic} object that was removed, or {@code null} if it did not exist.
	 */
	public Cubic remove(int cubicId)
	{
		final Cubic cubic = _entries.remove(cubicId);
		_order.remove(cubicId);
		if (cubic != null)
		{
			cubic.stopAction();
			cubic.cancelDisappear();
		}
		return cubic;
	}
	
	/**
	 * Removes and returns the first {@code Cubic} from the order queue.<br>
	 * This method stops all actions and cancels disappearance for the removed object.<br>
	 * It returns {@code null} if the queue is empty or no valid cubic is found.
	 * @return The first {@code Cubic} object, or {@code null} if none exist.
	 */
	public Cubic removeFirst()
	{
		while (!_order.isEmpty())
		{
			final Integer cubicId = _order.poll();
			if (cubicId == null)
			{
				return null;
			}
			
			final Cubic cubic = _entries.remove(cubicId);
			if (cubic != null)
			{
				cubic.stopAction();
				cubic.cancelDisappear();
				return cubic;
			}
		}
		return null;
	}
	
	/**
	 * Stops all active cubics for the player.<br>
	 * This method deactivates every cubic in the {@code _entries} collection.<br>
	 * It then clears the internal map of cubics.
	 */
	public void stopAll()
	{
		if (_entries.isEmpty())
		{
			return;
		}
		
		for (Cubic cubic : _entries.values())
		{
			cubic.stopAction();
			cubic.cancelDisappear();
		}
		
		_entries.clear();
		_order.clear();
		_player.broadcastUserInfo();
	}
	
	/**
	 * Stops all cubic effects that were given by other players.<br>
	 * This method removes these cubics from the internal collection.<br>
	 * It also sends a packet to update the user information if any changes occur.
	 */
	public void stopByOthers()
	{
		if (_entries.isEmpty())
		{
			return;
		}
		
		boolean broadcast = false;
		for (Cubic cubic : _entries.values())
		{
			if (cubic.givenByOther())
			{
				remove(cubic.getId());
				broadcast = true;
			}
		}
		
		if (broadcast)
		{
			_player.broadcastUserInfo();
		}
	}
	
	/**
	 * Checks whether the player has no active cubic.
	 * @return {@code true} if there is no active cubic, {@code false} otherwise.
	 */
	public boolean isEmpty()
	{
		return _entries.isEmpty();
	}
	
	/**
	 * Retrieves how many cubics are active.
	 * @return The number of active cubics.
	 */
	public int size()
	{
		return _entries.size();
	}
	
	/**
	 * Removes every cubic from the list without deactivating them.
	 */
	public void clear()
	{
		_entries.clear();
	}
	
	/**
	 * Clears the summon order queue.
	 */
	public void clearOrder()
	{
		_order.clear();
	}
}
