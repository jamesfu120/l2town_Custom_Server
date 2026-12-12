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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.attackable;

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This event is triggered instantly when an {@code Attackable} entity is killed by a {@code Player}.<br>
 * It provides the necessary context for handling logic related to kill rewards or notifications.
 * @author UnAfraid
 */
public class OnAttackableKill implements IBaseEvent
{
	private final Player _attacker;
	private final Attackable _target;
	private final boolean _isSummon;
	
	/**
	 * Creates a new event for when an {@code Attackable} is killed by a {@code Player}.<br>
	 * This constructor initializes the attacker, the target, and the summon status.
	 * @param attacker The {@code Player} who performed the kill.
	 * @param target The {@code Attackable} entity that was killed.
	 * @param isSummon Set to {@code true} if the target was a summon, otherwise {@code false}.
	 */
	public OnAttackableKill(Player attacker, Attackable target, boolean isSummon)
	{
		_attacker = attacker;
		_target = target;
		_isSummon = isSummon;
	}
	
	/**
	 * Retrieves the {@code Player} who performed the attack.<br>
	 * This method returns the attacker associated with this kill event.
	 * @return the {@code Player} who killed the target.
	 */
	public Player getAttacker()
	{
		return _attacker;
	}
	
	/**
	 * Retrieves the {@code Attackable} entity that was killed.
	 * @return the {@code Attackable} target of this event.
	 */
	public Attackable getTarget()
	{
		return _target;
	}
	
	/**
	 * Checks if the killed target was a summon.<br>
	 * This helps identify if the kill should trigger specific rewards or logic.
	 * @return {@code true} if the target is a summon, {@code false} otherwise.
	 */
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * This method returns a constant from the {@code EventType} enum.
	 * @return The {@code EventType} associated with this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_ATTACKABLE_KILL;
	}
}
