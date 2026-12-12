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
 * Represents a fishing rod used by players to perform the fishing mechanic.<br>
 * This class handles the logic and properties associated with the fishing tool.
 * @author nonom
 */
public class FishingRod
{
	private final int _fishingRodId;
	private final int _fishingRodItemId;
	private final int _fishingRodLevel;
	private final String _fishingRodName;
	private final double _fishingRodDamage;
	
	/**
	 * Creates a new {@code FishingRod} instance.<br>
	 * This constructor initializes the rod properties from a {@code StatSet}.
	 * @param set The {@code StatSet} containing all required fishing rod data.
	 */
	public FishingRod(StatSet set)
	{
		_fishingRodId = set.getInt("fishingRodId");
		_fishingRodItemId = set.getInt("fishingRodItemId");
		_fishingRodLevel = set.getInt("fishingRodLevel");
		_fishingRodName = set.getString("fishingRodName");
		_fishingRodDamage = set.getDouble("fishingRodDamage");
	}
	
	/**
	 * Retrieves the unique identifier for this fishing rod.<br>
	 * This ID is used to distinguish different types of rods in the system.
	 * @return The {@code int} ID of the fishing rod.
	 */
	public int getFishingRodId()
	{
		return _fishingRodId;
	}
	
	/**
	 * Retrieves the unique item ID for this fishing rod.<br>
	 * This value is used to identify the specific item in the game database.
	 * @return The {@code int} representing the fishing rod's item ID.
	 */
	public int getFishingRodItemId()
	{
		return _fishingRodItemId;
	}
	
	/**
	 * Retrieves the current level of the fishing rod.<br>
	 * This value determines the effectiveness of the rod.
	 * @return The integer level of the {@code FishingRod}.
	 */
	public int getFishingRodLevel()
	{
		return _fishingRodLevel;
	}
	
	/**
	 * Retrieves the display name of the fishing rod.<br>
	 * This method returns the {@code String} value stored in the private field.
	 * @return The name of the fishing rod.
	 */
	public String getFishingRodItemName()
	{
		return _fishingRodName;
	}
	
	/**
	 * Returns the damage value of the fishing rod.<br>
	 * This value is used to calculate combat stats.
	 * @return The {@code double} damage value.
	 */
	public double getFishingRodDamage()
	{
		return _fishingRodDamage;
	}
}
