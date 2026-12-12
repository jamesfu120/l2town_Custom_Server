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
 * This class represents a {@code SoulCrystal} object within the game data.<br>
 * It holds the necessary properties and state for soul crystal mechanics.
 */
public final class SoulCrystal
{
	private final int _level;
	private final int _itemId;
	private final int _leveledItemId;
	
	/**
	 * Creates a new instance of {@code SoulCrystal}.<br>
	 * This constructor initializes the crystal with its required properties.
	 * @param level The power level of the crystal.
	 * @param itemId The base item identifier.
	 * @param leveledItemId The identifier for the upgraded version of the item.
	 */
	public SoulCrystal(int level, int itemId, int leveledItemId)
	{
		_level = level;
		_itemId = itemId;
		_leveledItemId = leveledItemId;
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value corresponds to the base {@code itemId}.
	 * @return The integer ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the current level of the {@code SoulCrystal}.<br>
	 * This value represents the progression state.
	 * @return The integer level of the crystal.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the unique identifier for the item at a specific level.<br>
	 * This value is used to identify the leveled version of the {@code SoulCrystal}.
	 * @return The {@code int} ID of the leveled item.
	 */
	public int getLeveledItemId()
	{
		return _leveledItemId;
	}
}
