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

import org.l2jmobius.gameserver.entity.item.enums.ElementalItemType;

/**
 * This class acts as a data holder for items that possess elemental properties.<br>
 * It stores information related to {@code ElementalItemType} and associated attributes.
 * @author Mobius
 */
public class ElementalItemHolder
{
	private final int _itemId;
	private final byte _elementId;
	private final ElementalItemType _type;
	
	/**
	 * Creates a new instance of {@code ElementalItemHolder}.<br>
	 * This constructor initializes the item data.
	 * @param itemId The unique identifier for the item.
	 * @param elementId The numerical ID of the element.
	 * @param type The category of the elemental item.
	 */
	public ElementalItemHolder(int itemId, int elementId, ElementalItemType type)
	{
		_itemId = itemId;
		_elementId = (byte) elementId;
		_type = type;
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value is used to identify the specific item in the game database.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the element.<br>
	 * This value is stored as a {@code byte}.
	 * @return The element ID of this item.
	 */
	public byte getElementId()
	{
		return _elementId;
	}
	
	/**
	 * Retrieves the elemental type of this item.<br>
	 * This method returns the {@code ElementalItemType} associated with the holder.
	 * @return the {@code ElementalItemType} of the item.
	 */
	public ElementalItemType getType()
	{
		return _type;
	}
}
