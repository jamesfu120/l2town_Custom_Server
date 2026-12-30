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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.creature;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This event is triggered when a {@code Creature} attempts to use a {@code Skill}.<br>
 * It provides a hook for handling logic during the skill activation process.
 * @author UnAfraid, Nik, JankisLT
 */
public class OnCreatureSkillUse implements IBaseEvent
{
	private final Creature _caster;
	private final Skill _skill;
	private final boolean _simultaneously;
	
	/**
	 * Creates the event for one dispatch.
	 * @param caster The {@code Creature} that casts the skill.
	 * @param skill The {@code Skill} to be cast.
	 * @param simultaneously {@code true} if the skill is cast without action.
	 */
	public OnCreatureSkillUse(Creature caster, Skill skill, boolean simultaneously)
	{
		_caster = caster;
		_skill = skill;
		_simultaneously = simultaneously;
	}
	
	/**
	 * Retrieves the {@code Creature} that cast the skill.<br>
	 * This method returns the actor responsible for the event.
	 * @return the {@code Creature} who performed the action
	 */
	public Creature getCaster()
	{
		return _caster;
	}
	
	/**
	 * Retrieves the {@code Skill} associated with this event.<br>
	 * This method returns the skill used by the creature.
	 * @return the {@code Skill} object.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Checks if the skill is executed simultaneously.<br>
	 * This indicates whether multiple actions happen at once.
	 * @return {@code true} if the action is simultaneous, {@code false} otherwise.
	 */
	public boolean isSimultaneously()
	{
		return _simultaneously;
	}
	
	/**
	 * Returns the type of this event.<br>
	 * This method identifies the specific {@code EventType} associated with this instance.<br>
	 * It always returns {@code EventType.ON_CREATURE_SKILL_USE}.
	 * @return The {@code EventType} for this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_SKILL_USE;
	}
}
