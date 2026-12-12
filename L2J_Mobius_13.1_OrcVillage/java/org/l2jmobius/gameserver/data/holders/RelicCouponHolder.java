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
 * This class acts as a data container for {@code RelicCoupon} objects.<br>
 * It manages the collection of coupons associated with a specific entity.
 * @author Liamxroy
 */
public class RelicCouponHolder
{
	private final int _itemId;
	private final int _relicId;
	
	/**
	 * Creates a new instance of {@code RelicCouponHolder}.<br>
	 * This constructor initializes the item and relic identifiers.
	 * @param itemId The unique identifier for the item.
	 * @param dollId The unique identifier for the doll.
	 */
	public RelicCouponHolder(int itemId, int dollId)
	{
		_itemId = itemId;
		_relicId = dollId;
	}
	
	/**
	 * Retrieves the unique identifier for the item.<br>
	 * This value is stored in the {@code _itemId} field.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the relic.<br>
	 * This value is stored within the {@code RelicCouponHolder}.
	 * @return The {@code int} ID of the relic.
	 */
	public int getRelicId()
	{
		return _relicId;
	}
}
