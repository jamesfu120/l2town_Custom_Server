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
package org.l2jmobius.gameserver.mechanics.skill.holders;

import java.util.Set;
import java.util.TreeMap;

import org.l2jmobius.gameserver.data.xml.EnchantSkillGroupsData;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillGroup.EnchantSkillHolder;

/**
 * This class handles the logic for learning enchantment skills.<br>
 * It manages how a {@code Player} acquires specific skill types related to enchanting.
 */
public class EnchantSkillLearn
{
	private final int _id;
	private final int _baseLevel;
	private final TreeMap<Integer, Integer> _enchantRoutes = new TreeMap<>();
	
	/**
	 * Creates a new instance of {@code EnchantSkillLearn}.<br>
	 * This constructor initializes the skill with its unique identifier and starting level.
	 * @param id The unique identification number for the skill.
	 * @param baseLevel The initial level assigned to the skill.
	 */
	public EnchantSkillLearn(int id, int baseLevel)
	{
		_id = id;
		_baseLevel = baseLevel;
	}
	
	/**
	 * Adds a new enchantment route to the skill.<br>
	 * This method maps a specific {@code route} ID to its corresponding {@code group}.
	 * @param route The unique identifier for the enchantment route.
	 * @param group The identifier for the enchantment group associated with this route.
	 */
	public void addNewEnchantRoute(int route, int group)
	{
		_enchantRoutes.put(route, group);
	}
	
	/**
	 * Retrieves the unique identifier for this {@code EnchantSkillLearn}.<br>
	 * This value is part of the primary key.
	 * @return The {@code int} id of the skill.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the base level of the skill.<br>
	 * This value represents the starting level for this {@code EnchantSkillLearn}.
	 * @return The base level as an {@code int}.
	 */
	public int getBaseLevel()
	{
		return _baseLevel;
	}
	
	/**
	 * Calculates the enchantment route based on a given skill level.<br>
	 * This method divides the {@code level} by {@code 100}.
	 * @param level The current skill level to check.
	 * @return The calculated enchantment route as an {@code int}.
	 */
	public static int getEnchantRoute(int level)
	{
		return level / 100;
	}
	
	/**
	 * Calculates the index for an enchantment based on a given level.<br>
	 * This method uses a modulo operation to determine the position.
	 * @param level The current skill level to check.
	 * @return The calculated enchantment index as an {@code int}.
	 */
	public static int getEnchantIndex(int level)
	{
		return (level % 100) - 1;
	}
	
	/**
	 * Calculates the enchantment type based on a given skill level.<br>
	 * This method uses a specific formula to determine the category.
	 * @param level The current skill level of the character.
	 * @return The calculated enchantment type as an {@code int}.
	 */
	public static int getEnchantType(int level)
	{
		return ((level - 1) / 100) - 1;
	}
	
	/**
	 * Retrieves the first group of skills for an enchantment route.<br>
	 * This method looks up the data based on the first entry in the internal routes map.
	 * @return The {@code EnchantSkillGroup} associated with the first route.
	 */
	public EnchantSkillGroup getFirstRouteGroup()
	{
		return EnchantSkillGroupsData.getInstance().getEnchantSkillGroupById(_enchantRoutes.firstEntry().getValue());
	}
	
	/**
	 * Retrieves all available enchantment routes.<br>
	 * This method returns the unique identifiers for every route defined in this object.
	 * @return a {@code Set<Integer>} containing all route IDs.
	 */
	public Set<Integer> getAllRoutes()
	{
		return _enchantRoutes.keySet();
	}
	
	/**
	 * Calculates the minimum skill level required for a specific level.<br>
	 * This method checks if the {@code level} is at the start of a new tier.<br>
	 * It returns either the {@code _baseLevel} or the previous level.
	 * @param level The current skill level to check.
	 * @return The minimum required skill level as an {@code int}.
	 */
	public int getMinSkillLevel(int level)
	{
		return (level % 100) == 1 ? _baseLevel : level - 1;
	}
	
	/**
	 * Checks if the current level has reached the maximum enchantment.<br>
	 * It verifies if the enchantment route exists and is at the final index.
	 * @param level The skill level to check.
	 * @return {@code true} if it is the maximum enchantment, {@code false} otherwise.
	 */
	public boolean isMaxEnchant(int level)
	{
		final int enchantType = getEnchantRoute(level);
		if ((enchantType < 1) || !_enchantRoutes.containsKey(enchantType))
		{
			return false;
		}
		
		final int index = getEnchantIndex(level);
		return (index + 1) >= EnchantSkillGroupsData.getInstance().getEnchantSkillGroupById(_enchantRoutes.get(enchantType)).getEnchantGroupDetails().size();
	}
	
	/**
	 * Retrieves the {@code EnchantSkillHolder} for a specific level.<br>
	 * This method calculates the correct skill based on the provided {@code level}.<br>
	 * It returns {@code null} if no valid route exists for that level.
	 * @param level The level to look up.
	 * @return The corresponding {@code EnchantSkillHolder} or {@code null}.
	 */
	public EnchantSkillHolder getEnchantSkillHolder(int level)
	{
		final int enchantType = getEnchantRoute(level);
		if ((enchantType < 1) || !_enchantRoutes.containsKey(enchantType))
		{
			return null;
		}
		
		final int index = getEnchantIndex(level);
		final EnchantSkillGroup group = EnchantSkillGroupsData.getInstance().getEnchantSkillGroupById(_enchantRoutes.get(enchantType));
		if (index < 0)
		{
			return group.getEnchantGroupDetails().get(0);
		}
		else if (index >= group.getEnchantGroupDetails().size())
		{
			return group.getEnchantGroupDetails().get(group.getEnchantGroupDetails().size() - 1);
		}
		
		return group.getEnchantGroupDetails().get(index);
	}
}
