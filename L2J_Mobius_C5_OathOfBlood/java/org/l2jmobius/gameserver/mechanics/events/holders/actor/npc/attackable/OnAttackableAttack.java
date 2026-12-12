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
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class represents an event triggered instantly when an {@code Attackable} entity is attacked by a {@code Player}.<br>
 * It holds the necessary data for processing interactions between these two actors during an attack.
 * @author UnAfraid
 */
public class OnAttackableAttack implements IBaseEvent
{
	private final Player _attacker;
	private final Attackable _target;
	private final int _damage;
	private final Skill _skill;
	private final boolean _isSummon;
	
	/**
	 * Creates a new event for when an {@code Attackable} entity is hit by a {@code Player}.<br>
	 * This constructor initializes all necessary data for the attack.
	 * @param attacker The {@code Player} who performed the action.
	 * @param target The {@code Attackable} entity receiving the damage.
	 * @param damage The amount of damage dealt during this attack.
	 * @param skill The {@code Skill} used to perform the attack.
	 * @param isSummon A boolean indicating if the attack was performed by a summon.
	 */
	public OnAttackableAttack(Player attacker, Attackable target, int damage, Skill skill, boolean isSummon)
	{
		_attacker = attacker;
		_target = target;
		_damage = damage;
		_skill = skill;
		_isSummon = isSummon;
	}
	
	/**
	 * Retrieves the player who initiated the attack.<br>
	 * This method returns the {@code Player} object associated with this event.
	 * @return the {@code Player} who performed the attack.
	 */
	public Player getAttacker()
	{
		return _attacker;
	}
	
	/**
	 * Retrieves the {@code Attackable} entity that was attacked.<br>
	 * This method returns the target of the current event.
	 * @return the {@code Attackable} object being targeted
	 */
	public Attackable getTarget()
	{
		return _target;
	}
	
	/**
	 * Retrieves the amount of damage dealt in this attack.<br>
	 * This value represents the final damage calculated for the {@code Attackable} target.
	 * @return The total damage as an {@code int}.
	 */
	public int getDamage()
	{
		return _damage;
	}
	
	/**
	 * Retrieves the {@code Skill} used for this attack.<br>
	 * This method returns the skill object associated with the event.
	 * @return the {@code Skill} instance.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Checks if the attack was performed by a summon.
	 * @return {@code true} if the attack is from a summon, {@code false} otherwise.
	 */
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * This method returns a constant value from {@code EventType}.
	 * @return The {@code EventType} associated with this attack event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_ATTACKABLE_ATTACK;
	}
}
