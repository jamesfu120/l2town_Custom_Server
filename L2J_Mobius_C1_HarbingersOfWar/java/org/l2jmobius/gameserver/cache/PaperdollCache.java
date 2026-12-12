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
package org.l2jmobius.gameserver.cache;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class manages the caching of armor sets for players.<br>
 * It provides quick access to {@code ArmorSetData} to optimize stat calculations.<br>
 * It helps reduce overhead when retrieving equipment information from the database.
 * @author Sahar
 */
public class PaperdollCache
{
	private final Set<Item> _paperdollItems = ConcurrentHashMap.newKeySet();
	
	private final Map<Stat, Double> _statValues = new ConcurrentHashMap<>();
	private final Map<Stat, Double> _mulStatValues = new ConcurrentHashMap<>();
	
	/**
	 * Retrieves the set of items currently equipped on the paperdoll.<br>
	 * This method returns a {@code Set} containing all {@code Item} objects.
	 * @return A {@code Set} of {@code Item} objects.
	 */
	public Set<Item> getPaperdollItems()
	{
		return _paperdollItems;
	}
	
	/**
	 * Clears all currently stored statistics from the cache.<br>
	 * This method empties both the additive and the multiplied stat values.
	 */
	public void clearCachedStats()
	{
		_statValues.clear();
		_mulStatValues.clear();
	}
	
	/**
	 * Retrieves the total additive value of a specific statistic.<br>
	 * This method checks the cache before calculating the sum from all items in the paperdoll.<br>
	 * It updates the internal cache if the value is not already present.
	 * @param stat The {@code Stat} to retrieve.
	 * @return The total calculated value as a {@code double}.
	 */
	public double getStats(Stat stat)
	{
		final Double statValue = _statValues.get(stat);
		if (statValue != null)
		{
			return statValue.doubleValue();
		}
		
		double value = 0;
		for (Item item : _paperdollItems)
		{
			value += item.getTemplate().getStats(stat, 0);
		}
		
		final Double result = value;
		_statValues.put(stat, result);
		return result.doubleValue();
	}
	
	/**
	 * Retrieves the total multiplied value of a specific statistic.<br>
	 * This method checks the cache before calculating the product from all items in the paperdoll.<br>
	 * It updates the internal cache if the value is not already present.
	 * @param stat The {@code Stat} to retrieve.
	 * @return The total calculated multiplier as a {@code double}.
	 */
	public double getMulStats(Stat stat)
	{
		final Double statValue = _mulStatValues.get(stat);
		if (statValue != null)
		{
			return statValue.doubleValue();
		}
		
		double value = 1;
		for (Item item : _paperdollItems)
		{
			value *= item.getTemplate().getMulStats(stat, 1);
		}
		
		final Double result = value;
		_mulStatValues.put(stat, result);
		return result.doubleValue();
	}
}
