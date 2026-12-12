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
package org.l2jmobius.gameserver.mechanics.fishing;

import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a monster entity used within the fishing mechanics.<br>
 * This class handles the data and behavior of fish caught by players.
 * @author nonom
 */
public class FishingMonster
{
	private final int _userMinLevel;
	private final int _userMaxLevel;
	private final int _fishingMonsterId;
	private final int _probability;
	
	/**
	 * Creates a new {@code FishingMonster} instance.<br>
	 * This constructor initializes the monster using values from a {@code StatSet}.
	 * @param set The {@code StatSet} containing the required attributes.
	 */
	public FishingMonster(StatSet set)
	{
		_userMinLevel = set.getInt("userMinLevel");
		_userMaxLevel = set.getInt("userMaxLevel");
		_fishingMonsterId = set.getInt("fishingMonsterId");
		_probability = set.getInt("probability");
	}
	
	/**
	 * Retrieves the minimum level required for a user to interact with this monster.<br>
	 * This value is stored in the {@code _userMinLevel} field.
	 * @return The minimum level as an {@code int}.
	 */
	public int getUserMinLevel()
	{
		return _userMinLevel;
	}
	
	/**
	 * Retrieves the maximum level required for this fishing monster.<br>
	 * This value is used to check if a user can interact with the entity.
	 * @return The maximum level as an {@code int}.
	 */
	public int getUserMaxLevel()
	{
		return _userMaxLevel;
	}
	
	/**
	 * Retrieves the unique identifier for the fishing monster.<br>
	 * This ID is used to identify which monster is caught during a fishing action.
	 * @return The {@code int} ID of the fishing monster.
	 */
	public int getFishingMonsterId()
	{
		return _fishingMonsterId;
	}
	
	/**
	 * Retrieves the chance of this monster appearing.<br>
	 * The value is stored as an integer.
	 * @return the current probability value.
	 */
	public int getProbability()
	{
		return _probability;
	}
}
