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
package org.l2jmobius.gameserver.entity.cubic.conditions;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;

/**
 * This class handles conditions related to the {@code hp} of a {@link org.l2jmobius.gameserver.entity.actor.Creature}.<br>
 * It allows for checking and evaluating health-based requirements within the {@code Cubic} system.
 * @author UnAfraid
 */
public class HpCondition implements ICubicCondition
{
	private final HpConditionType _type;
	private final int _hpPercent;
	
	/**
	 * Creates a new {@code HpCondition} instance.<br>
	 * This constructor sets the required health type and percentage threshold.
	 * @param type The {@code HpConditionType} to use for this condition.
	 * @param hpPercent The integer value representing the health percentage.
	 */
	public HpCondition(HpConditionType type, int hpPercent)
	{
		_type = type;
		_hpPercent = hpPercent;
	}
	
	/**
	 * Checks if the target meets a specific health percentage requirement.<br>
	 * This method evaluates whether the current HP of a {@code Creature} or door is greater than or less than a defined value.<br>
	 * It returns {@code false} if the target is not a valid entity.
	 * @param cubic The {@code Cubic} object being processed.
	 * @param owner The {@code Creature} that owns the condition.
	 * @param target The {@code WorldObject} to check against the health requirement.
	 * @return {@code true} if the health condition is met, otherwise {@code false}.
	 */
	@Override
	public boolean test(Cubic cubic, Creature owner, WorldObject target)
	{
		if ((target == null) || (!target.isCreature() && !target.isDoor()))
		{
			return false;
		}
		
		final double hpPercent = (target.isDoor() ? target.asDoor() : target.asCreature()).getCurrentHpPercent();
		switch (_type)
		{
			case GREATER:
			{
				return hpPercent > _hpPercent;
			}
			case LESSER:
			{
				return hpPercent < _hpPercent;
			}
		}
		
		return false;
	}
	
	public enum HpConditionType
	{
		GREATER,
		LESSER;
	}
}
