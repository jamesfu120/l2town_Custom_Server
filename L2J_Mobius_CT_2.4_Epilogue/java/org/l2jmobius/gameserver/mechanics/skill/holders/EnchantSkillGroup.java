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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class manages a collection of skills associated with an enchantment.<br>
 * It allows the game server to group and handle specific mechanics related to enchanted items.
 */
public class EnchantSkillGroup
{
	private final int _id;
	private final List<EnchantSkillHolder> _enchantDetails = new ArrayList<>();
	
	/**
	 * Creates a new {@code EnchantSkillGroup} instance.<br>
	 * This constructor initializes the group with a specific unique identifier.
	 * @param id The unique identification number for this skill group.
	 */
	public EnchantSkillGroup(int id)
	{
		_id = id;
	}
	
	/**
	 * Adds a new enchantment detail to the group.<br>
	 * This method stores the provided {@code EnchantSkillHolder} in the internal list.
	 * @param detail The {@code EnchantSkillHolder} object to be added.
	 */
	public void addEnchantDetail(EnchantSkillHolder detail)
	{
		_enchantDetails.add(detail);
	}
	
	/**
	 * Retrieves the unique identifier for this {@code EnchantSkillGroup}.<br>
	 * This value is assigned when the group is created.
	 * @return The {@code int} ID of the skill group.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the list of all enchantment details for this group.<br>
	 * This method returns the internal collection of {@code EnchantSkillHolder} objects.
	 * @return a {@code List} containing all {@code EnchantSkillHolder} details.
	 */
	public List<EnchantSkillHolder> getEnchantGroupDetails()
	{
		return _enchantDetails;
	}
	
	public static class EnchantSkillHolder
	{
		private final int _level;
		private final int _adenaCost;
		private final int _expCost;
		private final int _spCost;
		private final byte[] _rate;
		
		public EnchantSkillHolder(StatSet set)
		{
			_level = set.getInt("level");
			_adenaCost = set.getInt("adena", 0);
			_expCost = set.getInt("exp", 0);
			_spCost = set.getInt("sp", 0);
			_rate = new byte[24];
			for (int i = 0; i < 24; i++)
			{
				_rate[i] = set.getByte("chance" + (76 + i), (byte) 0);
			}
		}
		
		/**
		 * @return Returns the level.
		 */
		public int getLevel()
		{
			return _level;
		}
		
		/**
		 * @return Returns the spCost.
		 */
		public int getSpCost()
		{
			return _spCost;
		}
		
		public int getExpCost()
		{
			return _expCost;
		}
		
		public int getAdenaCost()
		{
			return _adenaCost;
		}
		
		public byte getRate(Player ply)
		{
			return ply.getLevel() < 76 ? 0 : _rate[ply.getLevel() - 76];
		}
	}
}
