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
package org.l2jmobius.gameserver.entity.item.enchant;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.entity.item.type.CrystalType;

/**
 * This class handles the logic for granting items when an enchantment attempt fails.<br>
 * It defines which rewards are given based on specific failure conditions.
 * @author Index
 */
public class RewardItemsOnFailure
{
	private final Map<CrystalType, Map<Integer, ItemChanceHolder>> _rewards = new EnumMap<>(CrystalType.class);
	private int _minEnchantLevel = Integer.MAX_VALUE;
	private int _maxEnchantLevel = Integer.MIN_VALUE;
	
	/**
	 * Creates a new instance of the {@code RewardItemsOnFailure} class.<br>
	 * This constructor initializes an empty reward system for failed enchantments.
	 */
	public RewardItemsOnFailure()
	{
	}
	
	/**
	 * Adds a new reward item to the internal collection.<br>
	 * This method maps an item to a specific {@code CrystalType} and {@code enchantLevel}.<br>
	 * It also updates the minimum and maximum enchantment levels tracked by this class.
	 * @param itemId The unique identifier for the item.
	 * @param grade The {@code CrystalType} category for the reward.
	 * @param enchantLevel The specific level of enchantment associated with this reward.
	 * @param count The number of items to be awarded.
	 * @param chance The probability of awarding this item.
	 */
	public void addItemToHolder(int itemId, CrystalType grade, int enchantLevel, long count, double chance)
	{
		final ItemChanceHolder item = new ItemChanceHolder(itemId, chance, count);
		_rewards.computeIfAbsent(grade, _ -> new HashMap<>()).put(enchantLevel, item);
		_minEnchantLevel = Math.min(_minEnchantLevel, enchantLevel);
		_maxEnchantLevel = Math.max(_maxEnchantLevel, enchantLevel);
	}
	
	/**
	 * Retrieves the reward item holder for a specific crystal and enchantment level.<br>
	 * This method looks up the rewards based on the provided {@code grade} and {@code enchantLevel}.<br>
	 * It returns {@code null} if no rewards are defined for that combination.
	 * @param grade The type of crystal used to determine the reward category.
	 * @param enchantLevel The level of enchantment applied to the crystal.
	 * @return The {@code ItemChanceHolder} containing the rewards, or {@code null}.
	 */
	public ItemChanceHolder getRewardItem(CrystalType grade, int enchantLevel)
	{
		return _rewards.getOrDefault(grade, Collections.emptyMap()).get(enchantLevel);
	}
	
	/**
	 * Checks if a reward is missing for a specific crystal and level.<br>
	 * This method returns {@code true} if no reward exists for the given criteria.<br>
	 * It validates the enchantment level against the allowed range.
	 * @param grade The {@code CrystalType} of the item.
	 * @param enchantLevel The current level of the enchantment.
	 * @return {@code true} if no reward is available, otherwise {@code false}.
	 */
	public boolean checkIfRewardUnavailable(CrystalType grade, int enchantLevel)
	{
		// reversed available
		if (_minEnchantLevel > enchantLevel)
		{
			return true;
		}
		
		if (_maxEnchantLevel < enchantLevel)
		{
			return true;
		}
		
		if (!_rewards.containsKey(grade))
		{
			return true;
		}
		
		return !_rewards.get(grade).containsKey(enchantLevel);
	}
	
	/**
	 * Returns the total number of reward items.<br>
	 * This counts all entries across every {@code CrystalType}.
	 * @return The total size of the rewards map.
	 */
	public int size()
	{
		int count = 0;
		for (Map<Integer, ItemChanceHolder> rewards : _rewards.values())
		{
			count += rewards.size();
		}
		
		return count;
	}
	
	/**
	 * Checks if there are no rewards defined.<br>
	 * Returns {@code true} if the reward map is empty.<br>
	 * Returns {@code false} if there is at least one reward.
	 * @return a boolean indicating if the collection is empty.
	 */
	public boolean isEmpty()
	{
		return _rewards.isEmpty();
	}
}
