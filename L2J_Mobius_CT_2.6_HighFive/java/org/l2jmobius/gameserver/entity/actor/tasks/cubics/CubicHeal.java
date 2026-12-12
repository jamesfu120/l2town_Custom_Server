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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;
import org.l2jmobius.gameserver.entity.actor.templates.CubicTemplate;
import org.l2jmobius.gameserver.entity.cubic.CubicSkill;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * This class handles the execution of healing actions for a {@code Cubic} entity.<br>
 * It processes the logic required to apply healing effects to nearby targets.
 * @author UnAfraid, BazookaRpm
 */
public class CubicHeal implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(CubicHeal.class.getName());
	
	private final Cubic _cubic;
	
	/**
	 * Creates a new {@code CubicHeal} instance.<br>
	 * This constructor initializes the task with a specific {@code Cubic} object.
	 * @param cubic The {@code Cubic} instance to be associated with this heal task.
	 */
	public CubicHeal(Cubic cubic)
	{
		_cubic = cubic;
	}
	
	@Override
	public void run()
	{
		if (_cubic == null)
		{
			return;
		}
		
		final Player owner = _cubic.getOwner();
		if (owner.isDead() || !owner.isOnline())
		{
			_cubic.getOwner().getCubicList().remove(_cubic.getId());
			_cubic.getOwner().broadcastUserInfo();
			return;
		}
		
		try
		{
			// A cubic that spent its uses keeps healing until its duration ends, only slower.
			if (_cubic.isCountExhausted())
			{
				final CubicTemplate template = _cubic.getTemplate();
				if ((template != null) && (template.getUseUp() > 0))
				{
					owner.getCubicList().remove(_cubic.getId());
					owner.broadcastUserInfo();
					return;
				}
				
				_cubic.slowAction();
			}
			
			_cubic.cubicTargetForHeal();
			final Creature target = _cubic.getTarget();
			if ((target == null) || target.isDead())
			{
				return;
			}
			
			final CubicSkill cubicSkill = getHealSkill(target);
			if (cubicSkill == null)
			{
				return;
			}
			
			final Skill skill = cubicSkill.getSkill();
			if ((skill == null) || ((target.getMaxHp() - target.getCurrentHp()) <= skill.getPower()))
			{
				return;
			}
			
			skill.activateSkill(_cubic, Collections.singletonList(target));
			_cubic.getOwner().broadcastPacket(new MagicSkillUse(_cubic.getOwner(), target, skill.getId(), skill.getLevel(), 0, 0));
			_cubic.incrementCurrentCount();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Cubic heal failed. cubicId: " + _cubic.getId() + " ownerId: " + _cubic.getOwner().getObjectId(), e);
		}
	}
	
	/**
	 * Finds the appropriate healing skill for a specific target.<br>
	 * This method checks if the {@code Cubic} template conditions are met.<br>
	 * It searches through all available skills to find the one matching {@code Cubic.SKILL_CUBIC_HEAL}.
	 * @param target The {@code Creature} that will receive the heal.
	 * @return The matching {@code CubicSkill} object or {@code null} if no valid skill is found.
	 */
	private CubicSkill getHealSkill(Creature target)
	{
		if ((_cubic.getTemplate() != null) && !_cubic.getTemplate().validateConditions(_cubic, _cubic.getOwner(), target))
		{
			return null;
		}
		
		for (CubicSkill cubicSkill : _cubic.getCubicSkills())
		{
			final Skill skill = cubicSkill.getSkill();
			if ((skill != null) && (skill.getId() == Cubic.SKILL_CUBIC_HEAL) && cubicSkill.validateConditions(_cubic, _cubic.getOwner(), target))
			{
				return cubicSkill;
			}
		}
		
		return null;
	}
}
