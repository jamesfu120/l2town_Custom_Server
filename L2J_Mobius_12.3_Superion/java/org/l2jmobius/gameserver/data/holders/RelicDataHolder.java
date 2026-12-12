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
package org.l2jmobius.gameserver.data.holders;

/**
 * This class serves as a data container for {@code Relic} information.<br>
 * It stores and manages the properties associated with specific relics in the game world.
 * @author CostyKiller
 */
public class RelicDataHolder
{
	private final int _relicId;
	private final String _name;
	private final int _grade;
	private final int _skillId;
	private final int _enchantLevel;
	private final int _skillLevel;
	
	/**
	 * Creates a new instance of {@code RelicDataHolder}.<br>
	 * This constructor initializes all properties for a specific relic.
	 * @param relicId The unique identifier for the relic.
	 * @param name The display name of the relic.
	 * @param grade The quality grade of the relic.
	 * @param skillId The ID of the skill associated with this relic.
	 * @param enchantLevel The current enchantment level.
	 * @param skillLevel The current level of the relic's skill.
	 */
	public RelicDataHolder(int relicId, String name, int grade, int skillId, int enchantLevel, int skillLevel)
	{
		_relicId = relicId;
		_name = name;
		_grade = grade;
		_skillId = skillId;
		_enchantLevel = enchantLevel;
		_skillLevel = skillLevel;
	}
	
	/**
	 * Retrieves the unique identifier for this relic.<br>
	 * This value is used to identify the specific relic in the database.
	 * @return The {@code int} ID of the relic.
	 */
	public int getRelicId()
	{
		return _relicId;
	}
	
	/**
	 * Retrieves the name of the relic.<br>
	 * This method returns the {@code String} value stored in the holder.
	 * @return The name of the relic.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the grade of the relic.<br>
	 * This value is stored in the {@code RelicDataHolder}.
	 * @return The integer value representing the grade.
	 */
	public int getGrade()
	{
		return _grade;
	}
	
	/**
	 * Retrieves the unique identifier for the skill associated with this relic.<br>
	 * This value is used to identify which specific skill the relic provides.
	 * @return The {@code int} ID of the skill.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves the current enchantment level of the relic.<br>
	 * This value is stored in the {@code RelicDataHolder} instance.
	 * @return The integer value representing the enchantment level.
	 */
	public int getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	/**
	 * Retrieves the current skill level of the relic.<br>
	 * This value is stored in the {@code RelicDataHolder} instance.
	 * @return The integer value representing the skill level.
	 */
	public int getSkillLevel()
	{
		return _skillLevel;
	}
}
