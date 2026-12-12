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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.creature;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This event is triggered instantly when a {@code Creature} fails to hit another {@code Creature}.<br>
 * It allows for custom logic to be executed specifically during an attack miss.
 * @author Zealar
 */
public class OnCreatureAttackAvoid implements IBaseEvent
{
	private final Creature _attacker;
	private final Creature _target;
	private final boolean _damageOverTime;
	
	/**
	 * Creates the event for one dispatch.
	 * @param attacker the attacking creature
	 * @param target the creature that is attacked
	 * @param damageOverTime whether the damage came from a damage over time effect
	 */
	public OnCreatureAttackAvoid(Creature attacker, Creature target, boolean damageOverTime)
	{
		_attacker = attacker;
		_target = target;
		_damageOverTime = damageOverTime;
	}
	
	/**
	 * Retrieves the {@code Creature} that initiated the attack.<br>
	 * This method returns the attacker associated with this event.
	 * @return the {@code Creature} who performed the attack.
	 */
	public Creature getAttacker()
	{
		return _attacker;
	}
	
	/**
	 * Retrieves the creature that was targeted by the attack.<br>
	 * Returns the {@code Creature} object associated with this event.
	 * @return The target {@code Creature}.
	 */
	public Creature getTarget()
	{
		return _target;
	}
	
	/**
	 * Checks if the event represents a damage over time effect.<br>
	 * Returns {@code true} if it is a damage over time effect.<br>
	 * Returns {@code false} otherwise.
	 * @return The status of the damage over time flag.
	 */
	public boolean isDamageOverTime()
	{
		return _damageOverTime;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * It returns the {@code EventType} associated with an attack being avoided.
	 * @return the {@code EventType} for this specific event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_ATTACK_AVOID;
	}
}
