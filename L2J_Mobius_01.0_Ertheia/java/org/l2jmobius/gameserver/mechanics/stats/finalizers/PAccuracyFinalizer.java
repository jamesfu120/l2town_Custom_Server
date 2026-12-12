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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class handles the final calculation of the {@code PAccuracy} stat.<br>
 * It ensures that accuracy values are correctly processed before being applied to a {@code Creature}.
 * @author UnAfraid
 */
public class PAccuracyFinalizer implements IStatFunction
{
	/**
	 * Calculates the final accuracy value for a specific creature.<br>
	 * This method computes the value based on the creature's level and dexterity.<br>
	 * It also includes bonuses from weapons and enchanted gloves if applicable.
	 * @param creature The {@code Creature} instance to calculate stats for.
	 * @param base The {@code OptionalDouble} representing the base stat value.
	 * @param stat The {@code Stat} type being calculated.
	 * @return The final calculated accuracy as a {@code double}.
	 */
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponPlusBaseValue(creature, stat);
		
		// [Square(DEX)] * 5 + level + weapon hitbonus;
		final int level = creature.getLevel();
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
		
		if (creature.isPlayer())
		{
			// Enchanted gloves bonus
			baseValue += calcEnchantBodyPart(creature, BodyPart.GLOVES);
		}
		
		return Stat.defaultValue(creature, stat, baseValue);
	}
	
	/**
	 * Calculates the accuracy bonus for a body part based on its enchantment.<br>
	 * This method considers both the level and whether the item is blessed.
	 * @param enchantLevel The current level of the enchantment.
	 * @param isBlessed Whether the item has the blessed property.
	 * @return The calculated bonus as a {@code double}.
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
