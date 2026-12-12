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
package org.l2jmobius.gameserver.mechanics.options;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.util.Rnd;

/**
 * This class serves as a container for grouping related game options.<br>
 * It allows the server to manage and organize multiple {@code OptionData} objects together.
 * @author Pere, Mobius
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
	 * Retrieves a random {@code Options} object based on an item ID.<br>
	 * This method selects an effect from the available categories.<br>
	 * It ensures that only relevant categories for the given {@code itemId} are considered.
	 * @param itemId The unique identifier of the item to check.
	 * @return The randomly selected {@code Options} object, or {@code null} if no effect is found.
	 */
	Options getRandomEffect(int itemId)
	{
		final List<OptionDataCategory> exclutions = new ArrayList<>();
		Options result = null;
		do
		{
			double random = Rnd.nextDouble() * 100.0;
			for (OptionDataCategory category : _categories)
			{
				if (!category.getItemIds().isEmpty() && !category.getItemIds().contains(itemId))
				{
					if (!exclutions.contains(category))
					{
						exclutions.add(category);
					}
					continue;
				}
				
				final double chance = category.getChance();
				if (chance >= random)
				{
					result = category.getRandomOptions();
					break;
				}
				
				random -= chance;
			}
		}
		while ((result == null) && (exclutions.size() < _categories.size()));
		
		return result;
	}
}
