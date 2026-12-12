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
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents an item that provides specific support for the enchantment system.<br>
 * This class handles logic for items used to enhance or modify enchantments.
 * @author UnAfraid
 */
public class EnchantSupportItem extends AbstractEnchantItem
{
	private final boolean _isWeapon;
	
	/**
	 * Creates a new {@code EnchantSupportItem} using the provided stats.<br>
	 * This constructor initializes the item type and its specific properties.<br>
	 * It determines if the item is a weapon, blessed, or giant based on its {@code ItemType}.
	 * @param set The {@code StatSet} containing the statistics for this item.
	 */
	public EnchantSupportItem(StatSet set)
	{
		super(set);
		_isWeapon = getItem().getItemType() == EtcItemType.SCRL_INC_ENCHANT_PROP_WP;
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
}
