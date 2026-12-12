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
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class calculates the final evasion rate for a {@code Creature}.<br>
 * It applies specific logic to determine how evasion is processed during combat.
 * @author UnAfraid
 */
public class PEvasionRateFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = calcWeaponPlusBaseValue(creature, stat);
		
		final int level = creature.getLevel();
		if (creature.isPlayer())
		{
			// [Square(DEX)] * 6 + level.
			baseValue += (Math.sqrt(creature.getDEX()) * 6) + level;
			double diff = level - 69;
			if (level >= 78)
			{
				diff *= 1.2;
			}
			
			if (level >= 70)
			{
				baseValue += diff;
			}
		}
		else
		{
			// [Square(DEX)] * 6 + level.
			baseValue += (Math.sqrt(creature.getDEX()) * 6) + level;
			if (level > 69)
			{
				baseValue += (level - 69) + 2;
			}
		}
		
		return Stat.defaultValue(creature, stat, baseValue);
	}
}
