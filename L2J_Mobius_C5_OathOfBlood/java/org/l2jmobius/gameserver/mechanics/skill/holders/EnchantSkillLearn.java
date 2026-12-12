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

import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This class handles the logic for learning enchantment skills.<br>
 * It manages how a {@code Player} acquires specific skill types related to enchanting.
 */
public class EnchantSkillLearn
{
	// These two build the primary key.
	private final int _id;
	private final int _level;
	
	// Not needed, just for easier debugging.
	private final String _name;
	private final int _spCost;
	private final int _baseLevel;
	private final int _minSkillLevel;
	private final int _exp;
	private final byte _rate76;
	private final byte _rate77;
	private final byte _rate78;
	private final byte _rate79;
	private final byte _rate80;
	
	/**
	 * Creates a new {@code EnchantSkillLearn} object.<br>
	 * This constructor initializes all skill properties and rates.
	 * @param id The unique identifier for the skill.
	 * @param level The current level of the skill.
	 * @param minSkillLevel The minimum required skill level to learn this.
	 * @param baseLevel The starting level of the skill.
	 * @param name The display name of the skill.
	 * @param spCost The skill point cost to learn the skill.
	 * @param exp The experience points required for the skill.
	 * @param rate76 The success rate for version 76.
	 * @param rate77 The success rate for version 77.
	 * @param rate78 The success rate for version 78.
	 * @param rate79 The success rate for version 79.
	 * @param rate80 The success rate for version 80.
	 */
	public EnchantSkillLearn(int id, int level, int minSkillLevel, int baseLevel, String name, int spCost, int exp, byte rate76, byte rate77, byte rate78, byte rate79, byte rate80)
	{
		_id = id;
		_level = level;
		_baseLevel = baseLevel;
		_minSkillLevel = minSkillLevel;
		_name = name.intern();
		_spCost = spCost;
		_exp = exp;
		_rate76 = rate76;
		_rate77 = rate77;
		_rate78 = rate78;
		_rate79 = rate79;
		_rate80 = rate80;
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
	 * Retrieves the current level of the skill.<br>
	 * This value is part of the primary key for {@code EnchantSkillLearn}.
	 * @return The integer level of the skill.
	 */
	public int getLevel()
	{
		return _level;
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
	 * Retrieves the minimum skill level required for this enchantment.<br>
	 * This value is used to check if a {@code Player} meets the requirements.
	 * @return The minimum skill level as an {@code int}.
	 */
	public int getMinSkillLevel()
	{
		return _minSkillLevel;
	}
	
	/**
	 * Retrieves the name of the enchantment skill.<br>
	 * This value is used for display purposes in the game.
	 * @return The {@code String} name of the skill.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the skill point cost for this enchantment.<br>
	 * This value represents how many {@code sp} are required to learn the skill.
	 * @return The total skill point cost as an {@code int}.
	 */
	public int getSpCost()
	{
		return _spCost;
	}
	
	/**
	 * Retrieves the experience points required for this skill.<br>
	 * This value is stored in the {@code _exp} field.
	 * @return The amount of experience required as an {@code int}.
	 */
	public int getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the specific rate for an enchantment skill.<br>
	 * The returned value depends on the level of the {@code Player}.
	 * @param player The {@code Player} whose level is checked.
	 * @return The applicable rate as a {@code byte}.
	 */
	public byte getRate(Player player)
	{
		switch (player.getLevel())
		{
			case 76:
			{
				return _rate76;
			}
			case 77:
			{
				return _rate77;
			}
			case 78:
			{
				return _rate78;
			}
			case 79:
			{
				return _rate79;
			}
			default:
			{
				return _rate80;
			}
		}
	}
}
