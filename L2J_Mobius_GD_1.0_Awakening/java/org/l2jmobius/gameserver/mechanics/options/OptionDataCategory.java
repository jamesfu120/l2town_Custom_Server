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

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.util.Rnd;

/**
 * This class defines categories for grouping different game mechanics options.<br>
 * It helps organize configuration data into logical sets for easier management.<br>
 * Use {@code OptionDataCategory} to classify various server-side settings.
 * @author Pere
 */
public class OptionDataCategory
{
	private final Map<Options, Double> _options;
	private final double _chance;
	
	/**
	 * Creates a new {@code OptionDataCategory} instance.<br>
	 * This constructor initializes the category with specific options and a trigger chance.
	 * @param options A {@code Map} containing {@code Options} keys and their corresponding {@code Double} values.
	 * @param chance The probability value used to determine if this category is selected.
	 */
	public OptionDataCategory(Map<Options, Double> options, double chance)
	{
		_options = options;
		_chance = chance;
	}
	
	/**
	 * Selects a random option from the available categories.<br>
	 * This method uses {@code Rnd.nextDouble()} to determine the result.<br>
	 * It ensures that a valid {@code Options} value is always returned.
	 * @return The randomly selected {@code Options} object.
	 */
	Options getRandomOptions()
	{
		Options result = null;
		do
		{
			double random = Rnd.nextDouble() * 100.0;
			for (Entry<Options, Double> entry : _options.entrySet())
			{
				if (entry.getValue() >= random)
				{
					result = entry.getKey();
					break;
				}
				
				random -= entry.getValue();
			}
		}
		while (result == null);
		return result;
	}
	
	/**
	 * Retrieves the probability value for this category.<br>
	 * This value represents the likelihood of an option being selected.
	 * @return The chance as a {@code double}.
	 */
	public double getChance()
	{
		return _chance;
	}
}
