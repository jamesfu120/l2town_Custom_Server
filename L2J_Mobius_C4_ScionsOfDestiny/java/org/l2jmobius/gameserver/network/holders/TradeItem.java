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
package org.l2jmobius.gameserver.network.holders;

import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;

/**
 * Represents an item instance that is currently being held within a trade window.<br>
 * This class acts as a wrapper for {@code Item} objects to manage their state during the trading process.
 */
public class TradeItem
{
	private int _objectId;
	private final ItemTemplate _item;
	private final int _location;
	private int _enchant;
	private final int _type1;
	private final int _type2;
	private int _count;
	private int _storeCount;
	private int _price;
	
	/**
	 * Creates a new {@code TradeItem} from an existing {@code Item}.<br>
	 * This constructor copies the properties of the provided {@code item}.
	 * @param item The source {@code Item} to copy data from.
	 * @param count The quantity of the item.
	 * @param price The cost of the item in the trade.
	 */
	public TradeItem(Item item, int count, int price)
	{
		_objectId = item.getObjectId();
		_item = item.getTemplate();
		_location = item.getLocationSlot();
		_enchant = item.getEnchantLevel();
		_type1 = item.getCustomType1();
		_type2 = item.getCustomType2();
		_count = count;
		_price = price;
	}
	
	/**
	 * Creates a new {@code TradeItem} instance using an item template.<br>
	 * This constructor initializes the item with a specific quantity and price.
	 * @param item The {@code ItemTemplate} used to define the item properties.
	 * @param count The number of items in this trade entry.
	 * @param price The cost associated with this trade item.
	 */
	public TradeItem(ItemTemplate item, int count, int price)
	{
		_objectId = 0;
		_item = item;
		_location = 0;
		_enchant = 0;
		_type1 = 0;
		_type2 = 0;
		_count = count;
		_storeCount = count;
		_price = price;
	}
	
	/**
	 * Creates a new {@code TradeItem} based on an existing one.<br>
	 * This method copies the properties of the provided {@code item}.<br>
	 * It also updates the count and price values.
	 * @param item The source {@code TradeItem} to copy data from.
	 * @param count The new quantity for the trade item.
	 * @param price The new price for the trade item.
	 */
	public TradeItem(TradeItem item, int count, int price)
	{
		_objectId = item.getObjectId();
		_item = item.getItem();
		_location = item.getLocationSlot();
		_enchant = item.getEnchant();
		_type1 = item.getCustomType1();
		_type2 = item.getCustomType2();
		_count = count;
		_storeCount = count;
		_price = price;
	}
	
	/**
	 * Sets the unique identifier for this trade item.<br>
	 * This value is used to identify the specific instance in the game world.
	 * @param objectId The new {@code int} ID to assign to the object.
	 */
	public void setObjectId(int objectId)
	{
		_objectId = objectId;
	}
	
	/**
	 * Retrieves the unique identifier for this trade item.<br>
	 * This value is used to distinguish between different items in a trade.
	 * @return The {@code int} object ID.
	 */
	public int getObjectId()
	{
		return _objectId;
	}
	
	/**
	 * Retrieves the {@code ItemTemplate} associated with this trade item.<br>
	 * This method returns the base template used for the item.
	 * @return The {@code ItemTemplate} of the item.
	 */
	public ItemTemplate getItem()
	{
		return _item;
	}
	
	/**
	 * Retrieves the location slot of the trade item.<br>
	 * This value represents where the item is positioned in a trade window.
	 * @return The integer value of the location slot.
	 */
	public int getLocationSlot()
	{
		return _location;
	}
	
	/**
	 * Sets the enchantment level for this trade item.<br>
	 * This updates the internal {@code _enchant} value.
	 * @param enchant The new enchantment level to set.
	 */
	public void setEnchant(int enchant)
	{
		_enchant = enchant;
	}
	
	/**
	 * Retrieves the current enchantment level of the item.<br>
	 * This value represents the numeric strength of the enchant.
	 * @return The {@code int} value of the enchantment.
	 */
	public int getEnchant()
	{
		return _enchant;
	}
	
	/**
	 * Retrieves the first custom type value.<br>
	 * This value is stored in the {@code _type1} field.
	 * @return The integer value of {@code _type1}.
	 */
	public int getCustomType1()
	{
		return _type1;
	}
	
	/**
	 * Retrieves the second custom type value.<br>
	 * This value is stored in the {@code _type2} field.
	 * @return The integer value of the second custom type.
	 */
	public int getCustomType2()
	{
		return _type2;
	}
	
	/**
	 * Updates the quantity of the item.<br>
	 * This method sets the {@code _count} field to a new value.
	 * @param count The new number of items to set.
	 */
	public void setCount(int count)
	{
		_count = count;
	}
	
	/**
	 * Returns the current quantity of the item.<br>
	 * This value represents how many units are being traded.
	 * @return The total count of the item as an {@code int}.
	 */
	public int getCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the number of items currently in the store.<br>
	 * This value represents the quantity for the {@code TradeItem}.
	 * @return The total count of items in the store.
	 */
	public int getStoreCount()
	{
		return _storeCount;
	}
	
	/**
	 * Updates the price of this {@code TradeItem}.<br>
	 * This method sets the internal {@code _price} field.
	 * @param price The new price to assign.
	 */
	public void setPrice(int price)
	{
		_price = price;
	}
	
	/**
	 * Retrieves the current price of the trade item.<br>
	 * This value is stored as an {@code int}.
	 * @return The price of the item.
	 */
	public int getPrice()
	{
		return _price;
	}
}
