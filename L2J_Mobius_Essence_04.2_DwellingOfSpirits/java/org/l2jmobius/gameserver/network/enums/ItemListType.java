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
package org.l2jmobius.gameserver.network.enums;

import org.l2jmobius.gameserver.interfaces.MaskComponent;

/**
 * Defines the different types of item lists used within the network protocol.<br>
 * This enum helps identify how specific collections of items should be handled or updated.
 * @author UnAfraid
 */
public enum ItemListType implements MaskComponent
{
	AUGMENT_BONUS(1),
	ELEMENTAL_ATTRIBUTE(2),
	ENCHANT_EFFECT(4),
	VISUAL_ID(8),
	SOUL_CRYSTAL(16),
	PET_EVOLVE(128),
	BLESSED(256);
	
	private final int _mask;
	
	/**
	 * Creates a new instance of {@code ItemListType}.<br>
	 * This constructor assigns the bitwise mask to the internal field.
	 * @param mask The integer value used to identify the specific item type.
	 */
	private ItemListType(int mask)
	{
		_mask = mask;
	}
	
	/**
	 * Retrieves the bitmask associated with this {@code ItemListType}.<br>
	 * This value is used to identify specific item types in bitwise operations.
	 * @return The integer mask value.
	 */
	@Override
	public int getMask()
	{
		return _mask;
	}
}
