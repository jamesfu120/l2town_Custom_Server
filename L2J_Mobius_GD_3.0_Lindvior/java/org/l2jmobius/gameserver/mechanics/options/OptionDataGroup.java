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
package org.l2jmobius.gameserver.mechanics.options;

import java.util.List;

import org.l2jmobius.commons.util.Rnd;

/**
 * This class serves as a container for grouping related game options.<br>
 * It allows the server to manage and organize multiple {@code OptionData} objects together.
 * @author Pere
 */
public class OptionDataGroup
{
	private final List<OptionDataCategory> _categories;
	
	/**
	 * Creates a new {@code OptionDataGroup} using a list of categories.<br>
	 * This constructor initializes the internal collection of {@code OptionDataCategory} objects.
	 * @param categories The list of categories to include in this group.
	 */
	public OptionDataGroup(List<OptionDataCategory> categories)
	{
		_categories = categories;
	}
	
	/**
	 * Selects a random effect from the available categories.<br>
	 * It uses weighted probabilities to determine which category is chosen.<br>
	 * The method ensures that an {@code Options} object is returned.
	 * @return the randomly selected {@code Options} object.
	 */
	Options getRandomEffect()
	{
		Options result = null;
		do
		{
			double random = Rnd.nextDouble() * 100.0;
			for (OptionDataCategory category : _categories)
			{
				final double chance = category.getChance();
				if (chance >= random)
				{
					result = category.getRandomOptions();
					break;
				}
				
				random -= chance;
			}
		}
		while (result == null);
		// Should never get there.
		return result;
	}
}
