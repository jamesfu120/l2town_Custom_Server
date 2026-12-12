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
package org.l2jmobius.gameserver.entity.item.holders;

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Pet;
import org.l2jmobius.gameserver.entity.groups.Party;

/**
 * This class handles the logic for protecting items dropped by entities.<br>
 * It ensures that items are not lost or stolen under specific conditions.<br>
 * The {@code DropProtection} task is executed periodically to manage these protections.
 * @author DrHouse, Mobius
 */
public class DropProtection implements Runnable
{
	private volatile boolean _isProtected = false;
	private Creature _owner = null;
	private ScheduledFuture<?> _task = null;
	
	private static final long PROTECTED_MILLIS_TIME = 15000;
	
	@Override
	public synchronized void run()
	{
		_isProtected = false;
		_owner = null;
		_task = null;
	}
	
	/**
	 * Checks if the item is currently protected.<br>
	 * This method returns {@code true} if protection is active.<br>
	 * It returns {@code false} otherwise.
	 * @return The current protection status of the item.
	 */
	public boolean isProtected()
	{
		return _isProtected;
	}
	
	/**
	 * Returns the {@code Creature} that owns this protection.<br>
	 * This is the entity currently associated with the drop protection.
	 * @return the {@code Creature} owner, or {@code null} if no owner exists.
	 */
	public Creature getOwner()
	{
		return _owner;
	}
	
	/**
	 * Checks if a {@code Player} is allowed to pick up an item.<br>
	 * This method returns {@code true} if the player is not blocked by protection rules.<br>
	 * It allows the owner, party members, or unprotected players to succeed.
	 * @param actor The {@code Player} attempting to pick up the item.
	 * @return {@code true} if the pickup is successful, {@code false} otherwise.
	 */
	public synchronized boolean tryPickUp(Player actor)
	{
		if (!_isProtected)
		{
			return true;
		}
		
		if (_owner == actor)
		{
			return true;
		}
		
		final Party ownerParty = _owner.getParty();
		if ((ownerParty != null) && (ownerParty == actor.getParty()))
		{
			return true;
		}
		
		/*
		 * if (_owner.getClan() != null && _owner.getClan() == actor.getClan()) return true;
		 */
		
		return false;
	}
	
	/**
	 * Attempts to pick up an item for a {@code Pet}.<br>
	 * This method delegates the action to the owner of the {@code Pet}.
	 * @param pet The {@code Pet} trying to pick up the item.
	 * @return {@code true} if the pickup was successful, {@code false} otherwise.
	 */
	public boolean tryPickUp(Pet pet)
	{
		return tryPickUp(pet.getOwner());
	}
	
	/**
	 * Removes the protection status from this item.<br>
	 * This method cancels any active scheduled tasks.<br>
	 * It resets the {@code _isProtected} flag to {@code false}.<br>
	 * The owner and task references are set to {@code null}.
	 */
	public synchronized void unprotect()
	{
		if (_task != null)
		{
			_task.cancel(false);
		}
		
		_isProtected = false;
		_owner = null;
		_task = null;
	}
	
	/**
	 * Sets the current owner of the protected item.<br>
	 * This method enables protection for a specific {@code Creature}.<br>
	 * It also schedules an automatic unprotection after a delay.
	 * @param creature The {@code Creature} that will own the protected item.
	 */
	public synchronized void protect(Creature creature)
	{
		protect(creature, false);
	}
	
	/**
	 * Sets the current owner of the protected item.<br>
	 * Boss drops stay protected for {@link NpcConfig#RAID_DROP_PROTECTION_TIME}, other items for 15 seconds.
	 * @param creature The {@code Creature} that will own the protected item.
	 * @param isBossDrop {@code true} if the item was dropped by a boss, {@code false} otherwise.
	 */
	public synchronized void protect(Creature creature, boolean isBossDrop)
	{
		unprotect();
		
		_isProtected = true;
		_owner = creature;
		if (_owner == null)
		{
			throw new NullPointerException("Trying to protect dropped item to null owner");
		}
		
		_task = ThreadPool.schedule(this, isBossDrop ? NpcConfig.RAID_DROP_PROTECTION_TIME : PROTECTED_MILLIS_TIME);
	}
}
