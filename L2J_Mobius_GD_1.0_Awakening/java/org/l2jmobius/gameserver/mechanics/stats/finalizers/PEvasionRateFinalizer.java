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
package org.l2jmobius.gameserver.mechanics.stats.finalizers;

import java.util.OptionalDouble;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class calculates the final evasion rate for a {@code Creature}.<br>
 * It applies specific logic to determine how evasion is processed during combat.
 * @author UnAfraid
 */
public class PEvasionRateFinalizer implements IStatFunction
{
	/**
	 * Calculates the final evasion rate for a given {@code Creature}.<br>
	 * This method applies bonuses based on level and dexterity.<br>
	 * It also handles specific logic for players and enchanted gear.
	 * @param creature The {@code Creature} to calculate the stat for.
	 * @param base The {@code OptionalDouble} containing the base value.
	 * @param stat The {@code Stat} type being calculated.
	 * @return The final calculated evasion rate as a {@code double}.
	 */
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponPlusBaseValue(creature, stat);
		
		final int level = creature.getLevel();
		if (creature.isPlayer())
		{
			// [Square(DEX)] * 5 + level;
			baseValue += (Math.sqrt(creature.getDEX()) * 5) + level;
			if (level > 69)
			{
				baseValue += level - 69;
			}
			
			if (level > 77)
			{
				baseValue += 1;
			}
			
			if (level > 80)
			{
				baseValue += 2;
			}
			
			if (level > 87)
			{
				baseValue += 2;
			}
			
			if (level > 92)
			{
				baseValue += 1;
			}
			
			if (level > 97)
			{
				baseValue += 1;
			}
			
			// Enchanted helm bonus
			baseValue += calcEnchantBodyPart(creature, BodyPart.HEAD);
		}
		else
		{
			// [Square(DEX)] * 5 + level;
			baseValue += (Math.sqrt(creature.getDEX()) * 5) + level;
			if (level > 69)
			{
				baseValue += (level - 69) + 2;
			}
		}
		
		return validateValue(creature, Stat.defaultValue(creature, stat, baseValue), Double.NEGATIVE_INFINITY, creature.isPlayable() ? PlayerConfig.MAX_EVASION : Double.MAX_VALUE);
	}
	
	/**
	 * Calculates the bonus for a body part based on its enchantment.<br>
	 * This method considers both the level and whether it is blessed.
	 * @param enchantLevel The current level of the enchantment.
	 * @param isBlessed Whether the item has the blessed property.
	 * @return The calculated bonus value as a {@code double}.
	 */
	@Override
	public double calcEnchantBodyPartBonus(int enchantLevel, boolean isBlessed)
	{
		if (isBlessed)
		{
			return (0.3 * Math.max(enchantLevel - 3, 0)) + (0.3 * Math.max(enchantLevel - 6, 0));
		}
		
		return (0.2 * Math.max(enchantLevel - 3, 0)) + (0.2 * Math.max(enchantLevel - 6, 0));
	}
}
