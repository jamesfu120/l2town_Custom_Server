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
package handlers.skill.conditions;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.ISkillCondition;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Checks that hitting the target does not start the PvP flag of the caster.<br>
 * It is for skills cast by the server in a period, the player does not choose their targets.
 * @author JankisLT
 */
public class TargetNotStartingPvpFlagSkillCondition implements ISkillCondition
{
	/**
	 * Creates a new {@code TargetNotStartingPvpFlagSkillCondition}, it has no parameters.
	 * @param params The {@code StatSet} of the condition.
	 */
	public TargetNotStartingPvpFlagSkillCondition(StatSet params)
	{
	}
	
	/**
	 * Checks if the caster is already flagged or the target does not flag it.
	 * @param caster The {@code Creature} using the skill.
	 * @param skill The {@code Skill} being cast.
	 * @param target The {@code WorldObject} hit by the skill.
	 * @return {@code true} if the target can be hit without starting the PvP flag, {@code false} otherwise.
	 */
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target == null) || !target.isCreature())
		{
			return false;
		}
		
		final Player player = caster.asPlayer();
		return (player == null) || (player.getPvpFlag() > 0) || !player.isFlaggedByAttacking(target.asCreature());
	}
}
