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
package org.l2jmobius.gameserver.entity.item.holders;

/**
 * This class serves as a data transfer object (DTO) for representing an item with a specific probability.<br>
 * It stores the {@code itemId}, the {@code count}, and the associated {@code chance} value.
 * @author xban1x
 */
public class ItemChanceHolder extends ItemHolder
{
	private final double _chance;
	
	/**
	 * Creates a new {@code ItemChanceHolder} with a default count of {@code 1}.<br>
	 * This constructor simplifies the creation of an item holder when only the ID and chance are known.
	 * @param id The unique identifier for the item.
	 * @param chance The probability of the item being selected as a double value.
	 */
	public ItemChanceHolder(int id, double chance)
	{
		this(id, chance, 1);
	}
	
	/**
	 * Creates a new {@code ItemChanceHolder} with a specific ID, chance, and count.<br>
	 * The enchantment level is set to {@code 0}.<br>
	 * The maintain ingredient flag is set to {@code false}.
	 * @param id The unique identifier for the item.
	 * @param chance The probability of the item dropping.
	 * @param count The number of items to drop.
	 */
	public ItemChanceHolder(int id, double chance, long count)
	{
		super(id, count);
		_chance = chance;
	}
	
	/**
	 * Retrieves the probability value for this item.<br>
	 * This value is stored as a {@code double}.
	 * @return The chance value.
	 */
	public double getChance()
	{
		return _chance;
	}
	
	/**
	 * Returns a string representation of this {@code ItemChanceHolder}.<br>
	 * It includes the class name, item ID, count, and chance.
	 * @return A formatted string describing the holder.
	 */
	@Override
	public String toString()
	{
		return "[" + getClass().getSimpleName() + "] ID: " + getId() + ", count: " + getCount() + ", chance: " + _chance;
	}
}
