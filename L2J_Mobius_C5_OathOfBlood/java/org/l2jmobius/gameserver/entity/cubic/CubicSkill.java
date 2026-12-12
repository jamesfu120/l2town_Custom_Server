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
package org.l2jmobius.gameserver.entity.cubic;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;
import org.l2jmobius.gameserver.entity.cubic.conditions.ICubicCondition;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a skill within the {@code cubic} system.<br>
 * This class handles the logic and conditions required for executing specific skills.
 * @author UnAfraid, Mobius
 */
public class CubicSkill extends SkillHolder implements ICubicConditionHolder
{
	private final int _triggerRate;
	private final CubicTargetType _targetType;
	private final boolean _targetDebuff;
	private final boolean _priority;
	private final List<ICubicCondition> _conditions = new ArrayList<>();
	
	/**
	 * Creates a new {@code CubicSkill} instance using the provided data.<br>
	 * This constructor initializes all skill properties from a {@code StatSet}.<br>
	 * It sets default values if specific keys are missing in the set.
	 * @param set The {@code StatSet} containing the skill configuration data.
	 */
	public CubicSkill(StatSet set)
	{
		super(set.getInt("id"), set.getInt("level"));
		_triggerRate = set.getInt("triggerRate", 100);
		_targetType = set.getEnum("target", CubicTargetType.class, CubicTargetType.TARGET);
		_targetDebuff = set.getBoolean("targetDebuff", false);
		_priority = set.getBoolean("priority", false);
	}
	
	/**
	 * Retrieves the trigger rate for this {@code CubicSkill}.<br>
	 * This value determines how often the skill is activated.
	 * @return The current trigger rate as an {@code int}.
	 */
	public int getTriggerRate()
	{
		return _triggerRate;
	}
	
	/**
	 * Retrieves the target type for this {@code CubicSkill}.<br>
	 * This determines what kind of entity can be targeted.
	 * @return the {@code CubicTargetType} associated with this skill.
	 */
	public CubicTargetType getTargetType()
	{
		return _targetType;
	}
	
	/**
	 * Checks if this skill is marked as a priority.<br>
	 * This determines the order of execution for cubic skills.
	 * @return {@code true} if the skill has priority, {@code false} otherwise.
	 */
	public boolean isPriority()
	{
		return _priority;
	}
	
	/**
	 * Checks if all requirements for using a {@code Cubic} skill are met.<br>
	 * It verifies the target's status and evaluates every registered condition.
	 * @param cubic The {@code Cubic} object associated with the skill.
	 * @param owner The {@code Creature} who is attempting to use the skill.
	 * @param target The {@code WorldObject} being targeted by the skill.
	 * @return {@code true} if all conditions pass, otherwise {@code false}.
	 */
	@Override
	public boolean validateConditions(Cubic cubic, Creature owner, WorldObject target)
	{
		if (target == null)
		{
			return false;
		}
		
		if (_targetDebuff && !hasDispellableDebuff(target))
		{
			return false;
		}
		
		if (_conditions.isEmpty())
		{
			return true;
		}
		
		for (ICubicCondition condition : _conditions)
		{
			if (!condition.test(cubic, owner, target))
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if the target has any debuffs that can be dispelled.<br>
	 * This method returns {@code false} if the target is not a {@code Creature}.<br>
	 * It iterates through all active debuffs on the creature.
	 * @param target The {@code WorldObject} to check for debuffs.
	 * @return {@code true} if at least one dispellable debuff exists, otherwise {@code false}.
	 */
	private boolean hasDispellableDebuff(WorldObject target)
	{
		if (!target.isCreature())
		{
			return false;
		}
		
		for (BuffInfo info : target.asCreature().getEffectList().getDebuffs())
		{
			if (info.getSkill().canBeDispelled())
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Adds a new condition to the skill.<br>
	 * This method stores the provided {@code ICubicCondition} in the internal list.
	 * @param condition The {@code ICubicCondition} to be added.
	 */
	@Override
	public void addCondition(ICubicCondition condition)
	{
		_conditions.add(condition);
	}
}
