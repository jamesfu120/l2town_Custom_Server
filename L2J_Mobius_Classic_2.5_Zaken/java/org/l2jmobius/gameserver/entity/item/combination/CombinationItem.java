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
package org.l2jmobius.gameserver.entity.item.combination;

import java.util.EnumMap;
import java.util.Map;

import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents an item used in the combination system.<br>
 * This class stores data related to items that can be combined or crafted.<br>
 * It helps manage the requirements and results of specific combinations.
 * @author UnAfraid
 */
public class CombinationItem
{
	private final int _itemOne;
	private final int _itemTwo;
	private final int _chance;
	private final Map<CombinationItemType, CombinationItemReward> _rewards = new EnumMap<>(CombinationItemType.class);
	
	/**
	 * Creates a new {@code CombinationItem} using data from a {@code StatSet}.<br>
	 * This constructor initializes the required items and success chance.
	 * @param set The {@code StatSet} containing the configuration values.
	 */
	public CombinationItem(StatSet set)
	{
		_itemOne = set.getInt("one");
		_itemTwo = set.getInt("two");
		_chance = set.getInt("chance");
	}
	
	/**
	 * Retrieves the ID of the first item required for a combination.<br>
	 * This value is stored in the {@code _itemOne} field.
	 * @return The unique identifier for the first item as an {@code int}.
	 */
	public int getItemOne()
	{
		return _itemOne;
	}
	
	/**
	 * Retrieves the ID of the second item required for a combination.<br>
	 * This value is stored in the {@code _itemTwo} field.
	 * @return The integer ID of the second item.
	 */
	public int getItemTwo()
	{
		return _itemTwo;
	}
	
	/**
	 * Returns the success rate for this combination.<br>
	 * The value is represented as an {@code int}.
	 * @return The chance value.
	 */
	public int getChance()
	{
		return _chance;
	}
	
	/**
	 * Adds a new reward to the combination list.<br>
	 * This method maps the {@code CombinationItemReward} to its specific type.<br>
	 * It updates the internal rewards map used for processing combinations.
	 * @param item The {@code CombinationItemReward} object to be added.
	 */
	public void addReward(CombinationItemReward item)
	{
		_rewards.put(item.getType(), item);
	}
	
	/**
	 * Retrieves the reward associated with a specific combination type.<br>
	 * This method looks up the result in the internal rewards map.
	 * @param type The {@code CombinationItemType} to look up.
	 * @return The corresponding {@code CombinationItemReward} or {@code null}.
	 */
	public CombinationItemReward getReward(CombinationItemType type)
	{
		return _rewards.get(type);
	}
}
