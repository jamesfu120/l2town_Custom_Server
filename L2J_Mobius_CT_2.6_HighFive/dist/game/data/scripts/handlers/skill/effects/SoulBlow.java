/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code SoulBlow} skill effect.<br>
 * It defines how the effect interacts with targets and applies its specific mechanics.
 * @author Adry_85
 */
public class SoulBlow extends AbstractEffect
{
	/**
	 * Creates a new instance of the {@code SoulBlow} effect.<br>
	 * This constructor initializes the effect with specific conditions and statistics.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public SoulBlow(StatSet params)
	{
	}
	
	/**
	 * Determines if the effect successfully hits the target.<br>
	 * It checks if the attack bypasses evasion and meets the success chance.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the action.
	 * @param skill The {@code Skill} being used.
	 * @return {@code true} if the hit is successful, {@code false} otherwise.
	 */
	@Override
	public boolean calcSuccess(Creature effector, Creature effected, Skill skill)
	{
		return !Formulas.calcPhysicalSkillEvasion(effector, effected, skill) && Formulas.calcBlowSuccess(effector, effected, skill);
	}
	
	/**
	 * Retrieves the category of this effect.<br>
	 * This method identifies how the effect behaves in the game engine.
	 * @return The {@code EffectType} associated with this effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.PHYSICAL_ATTACK;
	}
	
	/**
	 * Checks if this effect is triggered instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Handles the initial logic when the effect starts.<br>
	 * It calculates and applies damage to the target creature.<br>
	 * This method also manages attack breaks and damage messages.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The {@code Skill} being used.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effector.isAlikeDead())
		{
			return;
		}
		
		final boolean ss = skill.useSoulShot() && effector.isChargedShot(ShotType.SOULSHOTS);
		final byte shld = Formulas.calcShldUse(effector, effected, skill);
		double damage = Formulas.calcBlowDamage(effector, effected, skill, shld, ss);
		if (skill.getMaxSoulConsumeCount() > 0 && effector.isPlayer())
		{
			// Souls Formula (each soul increase +4.8%).
			final int maxSoulConsumeCount = skill.getMaxSoulConsumeCount();
			final Player player = effector.asPlayer();
			final int chargedSouls = (player.getChargedSouls() <= maxSoulConsumeCount) ? player.getChargedSouls() : maxSoulConsumeCount;
			damage *= 1 + (chargedSouls * 0.048);
		}
		
		effected.reduceCurrentHp(damage, effector, skill);
		effected.notifyDamageReceived(damage, effector, skill, false, false);
		
		// Manage attack or cast break of the target (calculating rate, sending message...)
		if (!effected.isRaid() && Formulas.calcAtkBreak(effected, damage))
		{
			effected.breakAttack();
			effected.breakCast();
		}
		
		if (effector.isPlayer())
		{
			final Player activePlayer = effector.asPlayer();
			activePlayer.sendDamageMessage(effected, (int) damage, false, true, false);
		}
		
		// Check if damage should be reflected.
		Formulas.calcDamageReflected(effector, effected, skill, true);
	}
}
