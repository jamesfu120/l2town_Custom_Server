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
 * This event is triggered once when a {@code Creature} starts casting a {@code Skill}, after all use conditions passed.<br>
 * {@code OnCreatureSkillUse} is part of the condition check instead, so it also runs for casts that never start.
 * @author JankisLT
 */
public class OnCreatureSkillCast implements IBaseEvent
{
	private final Creature _caster;
	private final Skill _skill;
	private final WorldObject _target;
	
	/**
	 * Creates a new instance of the {@code OnCreatureSkillCast} event.
	 * @param caster The {@code Creature} that starts the cast.
	 * @param skill The {@code Skill} being cast.
	 * @param target The {@code WorldObject} the skill is aimed at.
	 */
	public OnCreatureSkillCast(Creature caster, Skill skill, WorldObject target)
	{
		_caster = caster;
		_skill = skill;
		_target = target;
	}
	
	/**
	 * Retrieves the creature that casts the skill.
	 * @return the {@code Creature} who started the cast.
	 */
	public Creature getCaster()
	{
		return _caster;
	}
	
	/**
	 * Retrieves the skill being cast.
	 * @return the {@code Skill} object.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Retrieves the target of the cast, which can differ from the selected target of the caster.
	 * @return the {@code WorldObject} the skill is aimed at.
	 */
	public WorldObject getTarget()
	{
		return _target;
	}
	
	/**
	 * Returns the type of this event.
	 * @return {@code EventType.ON_CREATURE_SKILL_CAST}.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_SKILL_CAST;
	}
}
