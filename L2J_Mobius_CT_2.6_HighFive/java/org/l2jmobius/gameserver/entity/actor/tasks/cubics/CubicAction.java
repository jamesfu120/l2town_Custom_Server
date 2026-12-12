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
package org.l2jmobius.gameserver.entity.actor.tasks.cubics;

import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CubicList;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;
import org.l2jmobius.gameserver.entity.actor.templates.CubicTemplate;
import org.l2jmobius.gameserver.entity.cubic.CubicSkill;
import org.l2jmobius.gameserver.entity.cubic.CubicTargetType;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.taskmanagers.AttackStanceTaskManager;

/**
 * This class handles the execution of offensive and mixed actions for {@code Cubic} entities.<br>
 * It supports both template-level and skill-level target routing.
 * @author UnAfraid, Mobius
 */
public class CubicAction implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(CubicAction.class.getName());
	
	private final Cubic _cubic;
	private final int _chance;
	
	/**
	 * Creates a new {@code CubicAction} instance.<br>
	 * This constructor initializes the action with a specific {@code Cubic} and success rate.
	 * @param cubic The {@code Cubic} object associated with this action.
	 * @param chance The probability chance for the action to occur.
	 */
	public CubicAction(Cubic cubic, int chance)
	{
		_cubic = cubic;
		_chance = chance;
	}
	
	@Override
	public void run()
	{
		if (_cubic == null)
		{
			return;
		}
		
		final Player owner = _cubic.getOwner();
		final CubicList cubicList = owner.getCubicList();
		if (owner.isDead() || !owner.isOnline())
		{
			cubicList.remove(_cubic.getId());
			owner.broadcastUserInfo();
			return;
		}
		
		try
		{
			if (!AttackStanceTaskManager.getInstance().hasAttackStanceTask(owner))
			{
				if (owner.hasSummon())
				{
					if (!AttackStanceTaskManager.getInstance().hasAttackStanceTask(owner.getSummon()))
					{
						_cubic.stopAction();
						return;
					}
				}
				else
				{
					_cubic.stopAction();
					return;
				}
			}
			
			// A cubic that spent its uses keeps acting until its duration ends, only slower.
			if (_cubic.isCountExhausted())
			{
				final CubicTemplate template = _cubic.getTemplate();
				if ((template != null) && (template.getUseUp() > 0))
				{
					cubicList.remove(_cubic.getId());
					owner.broadcastUserInfo();
					return;
				}
				
				_cubic.slowAction();
			}
			
			if (tryUsePrioritySkill())
			{
				_cubic.incrementCurrentCount();
				return;
			}
			
			if (Rnd.get(100) >= _chance)
			{
				return;
			}
			
			if (tryUseSkill(_cubic.getCubicSkill()))
			{
				_cubic.incrementCurrentCount();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Cubic action failed. cubicId: " + _cubic.getId() + " ownerId: " + owner.getObjectId(), e);
		}
	}
	
	/**
	 * Checks if any priority skills can be used.<br>
	 * It iterates through all skills associated with the {@code Cubic}.<br>
	 * It attempts to execute each skill marked as a priority.
	 * @return {@code true} if a priority skill was successfully used, otherwise {@code false}.
	 */
	private boolean tryUsePrioritySkill()
	{
		for (CubicSkill cubicSkill : _cubic.getCubicSkills())
		{
			if (cubicSkill.isPriority() && tryUseSkill(cubicSkill))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Attempts to execute a specific {@code CubicSkill}.<br>
	 * It validates the skill requirements and finds a valid target.<br>
	 * If all conditions are met, it activates the skill.
	 * @param cubicSkill The {@code CubicSkill} to attempt using.
	 * @return {@code true} if the skill was successfully activated, otherwise {@code false}.
	 */
	private boolean tryUseSkill(CubicSkill cubicSkill)
	{
		if (cubicSkill == null)
		{
			return false;
		}
		
		final Skill skill = cubicSkill.getSkill();
		if (skill == null)
		{
			return false;
		}
		
		final Creature target = resolveTarget(cubicSkill);
		if ((target == null) || target.isDead())
		{
			return false;
		}
		
		final CubicTemplate template = _cubic.getTemplate();
		if ((template != null) && !template.validateConditions(_cubic, _cubic.getOwner(), target))
		{
			return false;
		}
		
		if (!cubicSkill.validateConditions(_cubic, _cubic.getOwner(), target))
		{
			return false;
		}
		
		activateSkill(skill, target);
		return true;
	}
	
	/**
	 * Determines the target creature for a specific cubic skill.<br>
	 * It checks the target type from either the template or the skill itself.<br>
	 * The method handles different logic for healing, master, and standard targets.
	 * @param cubicSkill The {@code CubicSkill} being used to resolve the target.
	 * @return The resulting {@code Creature} target or {@code null}.
	 */
	private Creature resolveTarget(CubicSkill cubicSkill)
	{
		CubicTargetType targetType = _cubic.getTemplate() != null ? _cubic.getTemplate().getTargetType() : CubicTargetType.TARGET;
		if (targetType == CubicTargetType.BY_SKILL)
		{
			targetType = cubicSkill.getTargetType();
		}
		
		switch (targetType)
		{
			case HEAL:
			{
				_cubic.cubicTargetForHeal();
				return _cubic.getTarget();
			}
			case MASTER:
			{
				final Creature owner = _cubic.getOwner();
				_cubic.setTarget(owner);
				return owner;
			}
			case TARGET:
			default:
			{
				_cubic.getCubicTarget();
				if (!Cubic.isInCubicRange(_cubic.getOwner(), _cubic.getTarget()))
				{
					_cubic.setTarget(null);
				}
				return _cubic.getTarget();
			}
		}
	}
	
	/**
	 * Activates a specific skill on a target creature.<br>
	 * This method broadcasts the skill packet to the owner and target.<br>
	 * It determines the correct cubic action based on the {@code Skill} effect types.
	 * @param skill The {@code Skill} object to be activated.
	 * @param target The {@code Creature} that will receive the skill.
	 */
	private void activateSkill(Skill skill, Creature target)
	{
		final Player owner = _cubic.getOwner();
		owner.broadcastSkillPacket(new MagicSkillUse(owner, target, skill.getId(), skill.getLevel(), 0, 0), target);
		if (skill.isContinuous())
		{
			_cubic.useCubicContinuous(skill, Collections.singletonList(target));
		}
		else
		{
			if (skill.hasEffectType(EffectType.MAGICAL_ATTACK))
			{
				_cubic.useCubicMdam(skill, Collections.singletonList(target));
			}
			else if (skill.hasEffectType(EffectType.HP_DRAIN))
			{
				_cubic.useCubicDrain(skill, Collections.singletonList(target));
			}
			else if (skill.hasEffectType(EffectType.STUN, EffectType.ROOT, EffectType.PARALYZE))
			{
				_cubic.useCubicDisabler(skill, Collections.singletonList(target));
			}
			else if (skill.hasEffectType(EffectType.DMG_OVER_TIME, EffectType.DMG_OVER_TIME_PERCENT))
			{
				_cubic.useCubicContinuous(skill, Collections.singletonList(target));
			}
			else if (skill.hasEffectType(EffectType.AGGRESSION))
			{
				_cubic.useCubicDisabler(skill, Collections.singletonList(target));
			}
			else
			{
				skill.activateSkill(_cubic, Collections.singletonList(target));
			}
		}
	}
}
