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
package org.l2jmobius.gameserver.entity.item.enchant;

import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.ItemType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents an item that provides specific support for the enchantment system.<br>
 * This class handles logic for items used to enhance or modify enchantments.
 * @author UnAfraid
 */
public class EnchantSupportItem extends AbstractEnchantItem
{
	private final boolean _isWeapon;
	private final boolean _isBlessed;
	private final boolean _isGiant;
	private final ItemType type;
	
	/**
	 * Creates a new {@code EnchantSupportItem} using the provided stats.<br>
	 * This constructor initializes the item type and its specific properties.<br>
	 * It determines if the item is a weapon, blessed, or giant based on its {@code ItemType}.
	 * @param set The {@code StatSet} containing the statistics for this item.
	 */
	public EnchantSupportItem(StatSet set)
	{
		super(set);
		type = getItem().getItemType();
		_isWeapon = (type == EtcItemType.ENCHT_ATTR_INC_PROP_ENCHT_WP) || (type == EtcItemType.BLESSED_ENCHT_ATTR_INC_PROP_ENCHT_WP) || (type == EtcItemType.GIANT_ENCHT_ATTR_INC_PROP_ENCHT_WP) || (type == EtcItemType.BLESSED_GIANT_ENCHT_ATTR_INC_PROP_ENCHT_WP);
		_isBlessed = (type == EtcItemType.BLESSED_ENCHT_ATTR_INC_PROP_ENCHT_AM) || (type == EtcItemType.BLESSED_ENCHT_ATTR_INC_PROP_ENCHT_WP) || (type == EtcItemType.BLESSED_GIANT_ENCHT_ATTR_INC_PROP_ENCHT_AM) || (type == EtcItemType.BLESSED_GIANT_ENCHT_ATTR_INC_PROP_ENCHT_WP);
		_isGiant = (type == EtcItemType.GIANT_ENCHT_ATTR_INC_PROP_ENCHT_AM) || (type == EtcItemType.GIANT_ENCHT_ATTR_INC_PROP_ENCHT_WP) || (type == EtcItemType.BLESSED_GIANT_ENCHT_ATTR_INC_PROP_ENCHT_AM) || (type == EtcItemType.BLESSED_GIANT_ENCHT_ATTR_INC_PROP_ENCHT_WP);
	}
	
	/**
	 * Checks if the item is a weapon.<br>
	 * Returns {@code true} if it is a weapon.<br>
	 * Returns {@code false} otherwise.
	 * @return The weapon status of this item.
	 */
	@Override
	public boolean isWeapon()
	{
		return _isWeapon;
	}
	
	/**
	 * Checks if the item has the blessed property.<br>
	 * Returns {@code true} if it is blessed.<br>
	 * Returns {@code false} otherwise.
	 * @return The blessing status of the item.
	 */
	public boolean isBlessed()
	{
		return _isBlessed;
	}
	
	/**
	 * Checks if the item has the giant property.<br>
	 * Returns {@code true} if it is a giant item.<br>
	 * Returns {@code false} otherwise.
	 * @return The status of the giant property.
	 */
	public boolean isGiant()
	{
		return _isGiant;
	}
}
