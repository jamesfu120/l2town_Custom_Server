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
package handlers.skill.effects;

import java.util.Collections;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.handler.AffectObjectHandler;
import org.l2jmobius.gameserver.handler.IAffectObjectHandler;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.SkillConditionScope;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the "Damage Over Time" (DoT) effect implementation.<br>
 * It triggers a specific skill action at defined time intervals during the effect's duration.
 * @author Mobius
 */
public class CallSkillOnActionTime extends AbstractEffect
{
	private final SkillHolder _skill;
	
	/**
	 * Initializes a new effect that triggers a skill over time.<br>
	 * This constructor extracts the required skill data from the provided {@code StatSet}.<br>
	 * It sets up the skill holder and the duration in ticks.
	 * @param params The {@code StatSet} containing configuration values like skill ID, level, and ticks.
	 */
	public CallSkillOnActionTime(StatSet params)
	{
		_skill = new SkillHolder(params.getInt("skillId"), params.getInt("skillLevel", 1), params.getInt("skillSubLevel", 0));
		setTicks(params.getInt("ticks"));
	}
	
	/**
	 * Handles the logic when this effect begins.<br>
	 * It stops and blocks the abnormal type of the called skill on the owner.<br>
	 * A debuff is for the enemies, blocking it would make the owner immune to every skill of that type.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature receiving the effect.
	 * @param skill The {@code Skill} being executed.
	 * @param item The {@code Item} associated with the action.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Skill calledSkill = _skill.getSkill();
		if (calledSkill.isDebuff())
		{
			return;
		}
		
		final AbnormalType abnormalType = calledSkill.getAbnormalType();
		effected.getEffectList().stopEffects(Collections.singleton(abnormalType));
		effected.getEffectList().addBlockedAbnormalTypes(Collections.singleton(abnormalType));
	}
	
	/**
	 * Handles the logic when an effect finishes.<br>
	 * It removes the abnormal type blocked on start, nothing if the called skill is a debuff.
	 * @param effector The creature that cast the effect.
	 * @param effected The creature that was affected by the effect.
	 * @param skill The skill used to trigger this effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		final Skill calledSkill = _skill.getSkill();
		if (!calledSkill.isDebuff())
		{
			effected.getEffectList().removeBlockedAbnormalTypes(Collections.singleton(calledSkill.getAbnormalType()));
		}
	}
	
	/**
	 * This method handles the logic for skills triggered over time.<br>
	 * It checks if the {@code effector} is alive before proceeding.<br>
	 * A synergy skill is applied to the owner and cast on every target around, any other skill is cast once, on the nearest valid target.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The primary skill being executed.
	 * @param item The item associated with the action.
	 * @return {@code true} if the skill is a toggle, otherwise {@code false}.
	 */
	@Override
	public boolean onActionTime(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effector.isDead())
		{
			return false;
		}
		
		final Skill triggerSkill = _skill.getSkill();
		if (triggerSkill != null)
		{
			if (!triggerSkill.isSynergySkill())
			{
				// The skill spreads to the others by itself, a cast on each of them would hit every target several times.
				// The player did not choose the main target, so it must pass the affect object check and the target conditions as well. A skill on the caster itself has no affect object check.
				final IAffectObjectHandler affectObject = (triggerSkill.getTargetType() == TargetType.SELF) ? null : AffectObjectHandler.getInstance().getHandler(triggerSkill.getAffectObject());
				final Creature nearest = World.getNearestVisibleObjectInRange(effector, Creature.class, triggerSkill.getAffectRange(), creature -> ((affectObject == null) || affectObject.checkAffectedObject(effector, creature)) && triggerSkill.checkConditions(SkillConditionScope.TARGET, effector, creature) && (triggerSkill.getTarget(effector, creature, false, false, false) != null));
				if (nearest != null)
				{
					// A skill on the caster itself resolves to the caster.
					final WorldObject target = triggerSkill.getTarget(effector, nearest, false, false, false);
					if ((target != null) && target.isCreature())
					{
						SkillCaster.triggerCast(effector, target.asCreature(), triggerSkill);
					}
				}
				
				return skill.isToggle();
			}
			
			triggerSkill.applyEffects(effector, effector);
			World.forEachVisibleObjectInRange(effector, Creature.class, triggerSkill.getAffectRange(), c ->
			{
				final WorldObject target = triggerSkill.getTarget(effector, c, false, false, false);
				if ((target != null) && target.isCreature())
				{
					SkillCaster.triggerCast(effector, target.asCreature(), triggerSkill);
				}
			});
		}
		else
		{
			LOGGER.warning("Skill not found effect called from " + skill);
		}
		
		return skill.isToggle();
	}
}
