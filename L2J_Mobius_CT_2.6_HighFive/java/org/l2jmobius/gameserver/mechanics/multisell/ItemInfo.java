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
package org.l2jmobius.gameserver.mechanics.multisell;

import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.item.instance.Item;

/**
 * This class holds the data required for a {@code multisell} operation.<br>
 * It stores information about specific items involved in the transaction.
 * @author DS
 */
public class ItemInfo
{
	private final int _enchantLevel;
	private final int _augmentId;
	private final byte _elementId;
	private final int _elementPower;
	private final int[] _elementals = new int[6];
	
	/**
	 * Creates a new {@code ItemInfo} instance from an existing {@code Item}.<br>
	 * This constructor extracts the enchantment level from the provided object.
	 * @param item The {@code Item} to use for initialization.
	 */
	public ItemInfo(Item item)
	{
		_enchantLevel = item.getEnchantLevel();
		_augmentId = item.getAugmentation() != null ? item.getAugmentation().getAugmentationId() : 0;
		_elementId = item.getAttackElementType();
		_elementPower = item.getAttackElementPower();
		_elementals[0] = item.getElementDefAttr(Elementals.FIRE);
		_elementals[1] = item.getElementDefAttr(Elementals.WATER);
		_elementals[2] = item.getElementDefAttr(Elementals.WIND);
		_elementals[3] = item.getElementDefAttr(Elementals.EARTH);
		_elementals[4] = item.getElementDefAttr(Elementals.HOLY);
		_elementals[5] = item.getElementDefAttr(Elementals.DARK);
	}
	
	/**
	 * Creates a new {@code ItemInfo} instance.<br>
	 * Sets the enchantment level for the item.
	 * @param enchantLevel The integer value of the enchantment level.
	 */
	public ItemInfo(int enchantLevel)
	{
		_enchantLevel = enchantLevel;
		_augmentId = 0;
		_elementId = Elementals.NONE;
		_elementPower = 0;
		_elementals[0] = 0;
		_elementals[1] = 0;
		_elementals[2] = 0;
		_elementals[3] = 0;
		_elementals[4] = 0;
		_elementals[5] = 0;
	}
	
	/**
	 * Retrieves the current enchantment level of the item.<br>
	 * This value is stored in the {@code _enchantLevel} field.
	 * @return The integer value representing the enchantment level.
	 */
	public int getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	/**
	 * Retrieves the unique identifier for the item augment.<br>
	 * This value is used to identify which specific augment is applied.
	 * @return The {@code int} ID of the augment.
	 */
	public int getAugmentId()
	{
		return _augmentId;
	}
	
	/**
	 * Retrieves the unique identifier for the element.<br>
	 * This value is stored as a {@code byte}.
	 * @return The {@code byte} ID of the element.
	 */
	public byte getElementId()
	{
		return _elementId;
	}
	
	/**
	 * Retrieves the power level of the element.<br>
	 * This value is stored in the {@code _elementPower} field.
	 * @return The current element power as an {@code int}.
	 */
	public int getElementPower()
	{
		return _elementPower;
	}
	
	/**
	 * Retrieves the array of elemental values for this item.<br>
	 * This method returns the internal {@code _elementals} data.
	 * @return an {@code int[]} containing the elemental values.
	 */
	public int[] getElementals()
	{
		return _elementals;
	}
}
