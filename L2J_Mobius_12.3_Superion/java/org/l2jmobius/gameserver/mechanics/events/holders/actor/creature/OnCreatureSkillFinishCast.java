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

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This event is triggered instantly when a {@code Creature} finishes casting a {@code Skill}.<br>
 * It provides a hook to execute logic immediately after the skill completion.
 * @author Nik, JankisLT
 */
public class OnCreatureSkillFinishCast implements IBaseEvent
{
	private final Creature _caster;
	private final WorldObject _target;
	private final Skill _skill;
	private final boolean _simultaneously;
	
	/**
	 * Creates the event for one dispatch.
	 * @param caster The {@code Creature} that cast the skill.
	 * @param target The target of the skill.
	 * @param skill The {@code Skill} that was cast.
	 * @param simultaneously {@code true} if the skill is cast without action.
	 */
	public OnCreatureSkillFinishCast(Creature caster, WorldObject target, Skill skill, boolean simultaneously)
	{
		_caster = caster;
		_target = target;
		_skill = skill;
		_simultaneously = simultaneously;
	}
	
	/**
	 * Retrieves the creature that cast the skill.<br>
	 * This method returns the {@code Creature} associated with this event.
	 * @return the {@code Creature} who performed the action
	 */
	public Creature getCaster()
	{
		return _caster;
	}
	
	/**
	 * Retrieves the target of this skill event.<br>
	 * Returns the {@code WorldObject} that was affected by the skill.
	 * @return the {@code WorldObject} target or {@code null} if no target exists.
	 */
	public WorldObject getTarget()
	{
		return _target;
	}
	
	/**
	 * Retrieves the {@code Skill} associated with this event.<br>
	 * This method returns the skill used by the caster.
	 * @return the {@code Skill} object.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Checks if the skill was executed simultaneously.<br>
	 * This indicates whether the event happens at the same time as other actions.
	 * @return {@code true} if the action is simultaneous, {@code false} otherwise.
	 */
	public boolean isSimultaneously()
	{
		return _simultaneously;
	}
	
	/**
	 * Returns the type of this event.<br>
	 * This method identifies the specific {@code EventType} associated with the skill finish cast.
	 * @return The {@code EventType} for this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_SKILL_FINISH_CAST;
	}
}
