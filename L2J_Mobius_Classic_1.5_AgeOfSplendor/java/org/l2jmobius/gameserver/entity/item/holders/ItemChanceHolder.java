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

import java.util.List;

import org.l2jmobius.commons.util.Rnd;

/**
 * This class serves as a data transfer object (DTO) for representing an item with a specific probability.<br>
 * It stores the {@code itemId}, the {@code count}, and the associated {@code chance} value.
 * @author xban1x
 */
public class ItemChanceHolder extends ItemHolder
{
	private final double _chance;
	private final byte _enchantmentLevel;
	private final boolean _maintainIngredient;
	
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
		_enchantmentLevel = 0;
		_maintainIngredient = false;
	}
	
	/**
	 * Creates a new {@code ItemChanceHolder} with specific drop properties.<br>
	 * This constructor sets the item ID, count, chance, and enchantment level.<br>
	 * The ingredient maintenance flag is set to {@code false} by default.
	 * @param id The unique identifier for the item.
	 * @param chance The probability of the item dropping.
	 * @param count The number of items to drop.
	 * @param enchantmentLevel The level of enchantment applied to the item.
	 */
	public ItemChanceHolder(int id, double chance, long count, byte enchantmentLevel)
	{
		super(id, count);
		_chance = chance;
		_enchantmentLevel = enchantmentLevel;
		_maintainIngredient = false;
	}
	
	/**
	 * Creates a new {@code ItemChanceHolder} with specific drop properties.<br>
	 * This constructor initializes all fields including the item ID and count.
	 * @param id The unique identifier for the item.
	 * @param chance The probability of the item dropping.
	 * @param count The amount of items to give.
	 * @param enchantmentLevel The level of enchantment on the item.
	 * @param maintainIngredient Whether the ingredient is kept after use.
	 */
	public ItemChanceHolder(int id, double chance, long count, byte enchantmentLevel, boolean maintainIngredient)
	{
		super(id, count);
		_chance = chance;
		_enchantmentLevel = enchantmentLevel;
		_maintainIngredient = maintainIngredient;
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
	 * Retrieves the enchantment level of the item.<br>
	 * This value is stored as a {@code byte}.
	 * @return The current enchantment level.
	 */
	public byte getEnchantmentLevel()
	{
		return _enchantmentLevel;
	}
	
	/**
	 * Checks if the item is used as a maintenance ingredient.<br>
	 * Returns {@code true} if it is an ingredient.<br>
	 * Returns {@code false} otherwise.
	 * @return The maintenance status of the item.
	 */
	public boolean isMaintainIngredient()
	{
		return _maintainIngredient;
	}
	
	/**
	 * Selects a random {@code ItemChanceHolder} from a provided list.<br>
	 * It uses a weighted random system based on the chance values.<br>
	 * If no item is selected, it returns {@code null}.
	 * @param holders The list of {@code ItemChanceHolder} objects to choose from.
	 * @return A randomly selected {@code ItemChanceHolder} or {@code null}.
	 */
	public static ItemChanceHolder getRandomHolder(List<ItemChanceHolder> holders)
	{
		double itemRandom = 100 * Rnd.nextDouble();
		for (ItemChanceHolder holder : holders)
		{
			// Any mathmatical expression including NaN will result in either NaN or 0 of converted to something other than double.
			// We would usually want to skip calculating any holders that include NaN as a chance, because that ruins the overall process.
			final double chance = holder.getChance();
			if (!Double.isNaN(chance))
			{
				// Calculate chance
				if (chance > itemRandom)
				{
					return holder;
				}
				
				itemRandom -= chance;
			}
		}
		
		return null;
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
