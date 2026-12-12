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
package org.l2jmobius.gameserver.mechanics.conditions;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This condition checks if the target of a mechanic is in an abnormal state.<br>
 * It is used to verify status effects or specific conditions on a {@code Creature}.
 * @author janiii, Stayway
 */
public class ConditionTargetAbnormal extends Condition
{
	private final int _abnormalId;
	
	/**
	 * Creates a new instance of {@code ConditionTargetAbnormal}.<br>
	 * This constructor sets the unique identifier for the abnormal status.
	 * @param abnormalId The unique ID of the abnormal condition.
	 */
	public ConditionTargetAbnormal(int abnormalId)
	{
		_abnormalId = abnormalId;
	}
	
	/**
	 * Checks if the target creature has a specific abnormal visual effect.<br>
	 * This method verifies if the {@code _abnormalId} bit is set in the target's effects.
	 * @param effector The creature performing the action.
	 * @param effected The creature being checked for the condition.
	 * @param skill The skill being used.
	 * @param item The item involved in the action.
	 * @return {@code true} if the effect is present, {@code false} otherwise.
	 */
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return (effected != null) && ((effected.getAbnormalVisualEffects() & _abnormalId) != 0);
	}
}
