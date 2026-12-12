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

import java.util.Collection;
import java.util.List;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.ShortcutType;
import org.l2jmobius.gameserver.entity.actor.holders.player.AutoUseSettingsHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.Shortcut;
import org.l2jmobius.gameserver.entity.actor.transform.Transform;
import org.l2jmobius.gameserver.entity.actor.transform.TransformType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.AbnormalStatusUpdate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This effect replaces a skill with another specific skill.<br>
 * It is used to swap out active skills during gameplay events.
 * @author Mobius
 */
public class ReplaceSkillBySkill extends AbstractEffect
{
	private final SkillHolder _existingSkill;
	private final SkillHolder _replacementSkill;
	
	/**
	 * Creates a new instance of the {@code ReplaceSkillBySkill} effect.<br>
	 * It initializes the skills to be swapped using values from the provided parameters.
	 * @param params The {@code StatSet} containing the IDs and levels for both skills.
	 */
	public ReplaceSkillBySkill(StatSet params)
	{
		_existingSkill = new SkillHolder(params.getInt("existingSkillId"), params.getInt("existingSkillLevel", -1));
		_replacementSkill = new SkillHolder(params.getInt("replacementSkillId"), params.getInt("replacementSkillLevel", -1));
	}
	
	/**
	 * Checks if the effect can be applied to a target.<br>
	 * It returns {@code true} only if the target is a {@code Player}.<br>
	 * The target must not be in a transformed state.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the action.
	 * @param skill The skill being used.
	 * @return {@code true} if the effect can start, otherwise {@code false}.
	 */
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		final Transform transform = effected.getTransformation();
		return effected.isPlayer() && ((transform == null) || (transform.getType() == TransformType.MODE_CHANGE) || effected.hasAbnormalType(AbnormalType.KAMAEL_TRANSFORM));
	}
	
	/**
	 * Checks if the skill can be pumped based on specific conditions.<br>
	 * The skill must not be {@code null}.<br>
	 * The skill must be a passive type.<br>
	 * The target creature must be a {@code Player} and not transformed.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being evaluated.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	@Override
	public boolean canPump(Creature effector, Creature effected, Skill skill)
	{
		final Transform transform = effected.getTransformation();
		return (skill != null) && skill.isPassive() && effected.isPlayer() && ((transform == null) || (transform.getType() == TransformType.MODE_CHANGE) || effected.hasAbnormalType(AbnormalType.KAMAEL_TRANSFORM));
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It triggers the logic to apply the specific effect to the targets.
	 * @param effector The creature that initiates the action.
	 * @param effected The creature that receives the effect.
	 * @param skill The {@code Skill} being used.
	 * @param item The {@code Item} involved in the action.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		applyEffect(effector, effected, skill, item);
	}
	
	/**
	 * Applies the effect to the target creature.<br>
	 * This method uses the {@code skill} provided to determine the outcome.<br>
	 * It treats the {@code effected} creature as both the source and the target.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being used to trigger the effect.
	 */
	@Override
	public void pump(Creature effected, Skill skill)
	{
		applyEffect(effected, effected, skill, null);
	}
	
	/**
	 * Applies the skill replacement logic to a {@code Player}.<br>
	 * It replaces an existing skill with a new one and updates shortcuts.<br>
	 * This method also handles continuous effect transitions for abnormal statuses.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being processed.
	 * @param item The item involved in the transaction.
	 */
	private void applyEffect(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Player player = effected.asPlayer();
		final Skill knownSkill = player.getKnownSkill(_existingSkill.getSkillId());
		if ((knownSkill == null) || (knownSkill.getLevel() < _existingSkill.getSkillLevel()))
		{
			return;
		}
		
		final Skill addedSkill = SkillData.getInstance().getSkill(_replacementSkill.getSkillId(), _replacementSkill.getSkillLevel() < 1 ? knownSkill.getLevel() : _replacementSkill.getSkillLevel(), knownSkill.getSubLevel());
		player.addSkill(addedSkill, false);
		player.addReplacedSkill(_existingSkill.getSkillId(), _replacementSkill.getSkillId());
		for (Shortcut shortcut : player.getAllShortcuts())
		{
			if (shortcut.isAutoUse() && (shortcut.getType() == ShortcutType.SKILL) && (shortcut.getId() == knownSkill.getId()))
			{
				final AutoUseSettingsHolder autoUseSettings = player.getAutoUseSettings();
				if (knownSkill.hasNegativeEffect())
				{
					final List<Integer> autoSkills = autoUseSettings.getAutoSkills();
					final int knownSkillId = knownSkill.getId();
					if (autoSkills.contains(knownSkillId))
					{
						autoSkills.add(addedSkill.getId());
						autoSkills.remove(Integer.valueOf(knownSkillId));
					}
				}
				else
				{
					final Collection<Integer> autoBuffs = autoUseSettings.getAutoBuffs();
					final int knownSkillId = knownSkill.getId();
					if (autoBuffs.contains(knownSkillId))
					{
						autoBuffs.add(addedSkill.getId());
						autoBuffs.remove(knownSkillId);
					}
				}
			}
		}
		
		// Replace continuous effects.
		if (knownSkill.isContinuous() && player.isAffectedBySkill(knownSkill.getId()))
		{
			int abnormalTime = 0;
			final Collection<BuffInfo> effectList = player.getEffectList().getEffects();
			for (BuffInfo info : effectList)
			{
				if (info.getSkill().getId() == knownSkill.getId())
				{
					abnormalTime = info.getAbnormalTime();
					break;
				}
			}
			
			if (abnormalTime > 2000)
			{
				addedSkill.applyEffects(player, player);
				final AbnormalStatusUpdate asu = new AbnormalStatusUpdate();
				for (BuffInfo info : effectList)
				{
					if (info.getSkill().getId() == addedSkill.getId())
					{
						info.resetAbnormalTime(abnormalTime);
						asu.addSkill(info);
					}
				}
				
				player.sendPacket(asu);
			}
		}
		
		player.removeSkill(knownSkill, false);
		player.sendSkillList();
	}
	
	/**
	 * Handles the logic when a skill replacement effect ends.<br>
	 * This method updates the player's skills and shortcuts.<br>
	 * It also handles continuous effects and sends necessary packets to the client.
	 * @param effector The creature that cast the effect.
	 * @param effected The creature who received the effect.
	 * @param skill The skill associated with this effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		final Player player = effected.asPlayer();
		final int existingSkillId = _existingSkill.getSkillId();
		if (player.getReplacementSkill(existingSkillId) == existingSkillId)
		{
			return;
		}
		
		final Skill knownSkill = player.getKnownSkill(_replacementSkill.getSkillId());
		if (knownSkill == null)
		{
			return;
		}
		
		final Skill addedSkill = SkillData.getInstance().getSkill(existingSkillId, knownSkill.getLevel(), knownSkill.getSubLevel());
		player.addSkill(addedSkill, (knownSkill.getLevel() != _existingSkill.getSkillLevel()) && SkillTreeData.getInstance().isSkillAllowed(player, addedSkill));
		player.removeReplacedSkill(existingSkillId);
		for (Shortcut shortcut : player.getAllShortcuts())
		{
			if (shortcut.isAutoUse() && (shortcut.getType() == ShortcutType.SKILL) && (shortcut.getId() == addedSkill.getId()))
			{
				final AutoUseSettingsHolder autoUseSettings = player.getAutoUseSettings();
				if (knownSkill.hasNegativeEffect())
				{
					final List<Integer> autoSkills = autoUseSettings.getAutoSkills();
					final int knownSkillId = knownSkill.getId();
					if (autoSkills.contains(knownSkillId))
					{
						autoSkills.add(addedSkill.getId());
						autoSkills.remove(Integer.valueOf(knownSkillId));
					}
				}
				else
				{
					final Collection<Integer> autoBuffs = autoUseSettings.getAutoBuffs();
					final int knownSkillId = knownSkill.getId();
					if (autoBuffs.contains(knownSkillId))
					{
						autoBuffs.add(addedSkill.getId());
						autoBuffs.remove(knownSkillId);
					}
				}
			}
		}
		
		// Replace continuous effects.
		if (knownSkill.isContinuous() && player.isAffectedBySkill(knownSkill.getId()))
		{
			int abnormalTime = 0;
			final Collection<BuffInfo> effectList = player.getEffectList().getEffects();
			for (BuffInfo info : effectList)
			{
				if (info.getSkill().getId() == knownSkill.getId())
				{
					abnormalTime = info.getAbnormalTime();
					break;
				}
			}
			
			if (abnormalTime > 2000)
			{
				addedSkill.applyEffects(player, player);
				final AbnormalStatusUpdate asu = new AbnormalStatusUpdate();
				for (BuffInfo info : effectList)
				{
					if (info.getSkill().getId() == addedSkill.getId())
					{
						info.resetAbnormalTime(abnormalTime);
						asu.addSkill(info);
					}
				}
				
				player.sendPacket(asu);
			}
		}
		
		player.removeSkill(knownSkill, false);
		player.sendSkillList();
	}
}
