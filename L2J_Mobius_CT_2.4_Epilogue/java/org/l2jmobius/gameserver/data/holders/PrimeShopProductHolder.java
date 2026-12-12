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

import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;

/**
 * This class acts as a data container for products sold in the {@code PrimeShop}.<br>
 * It holds the necessary information required to define and display shop items.
 * @author Mobius
 */
public class PrimeShopProductHolder
{
	private final int _productId;
	private final int _category;
	private final int _points;
	private final int _item;
	private final int _count;
	
	private final int _weight;
	private final boolean _tradable;
	
	/**
	 * Creates a new {@code PrimeShopProductHolder} instance.<br>
	 * This constructor initializes the product with basic shop data.<br>
	 * It also fetches weight and tradability from the item template.
	 * @param productId The unique identifier for the shop product.
	 * @param category The category group for this product.
	 * @param points The cost in points to purchase the item.
	 * @param item The ID of the item being sold.
	 * @param count The quantity of the item provided per purchase.
	 */
	public PrimeShopProductHolder(int productId, int category, int points, int item, int count)
	{
		_productId = productId;
		_category = category;
		_points = points;
		_item = item;
		_count = count;
		
		final ItemTemplate itemTemplate = ItemData.getInstance().getTemplate(item);
		if (itemTemplate != null)
		{
			_weight = itemTemplate.getWeight();
			_tradable = itemTemplate.isTradeable();
		}
		else
		{
			_weight = 0;
			_tradable = true;
		}
	}
	
	/**
	 * Retrieves the unique identifier for this product.<br>
	 * This ID corresponds to the entry in the shop data.
	 * @return The {@code int} value of the product ID.
	 */
	public int getProductId()
	{
		return _productId;
	}
	
	/**
	 * Retrieves the category of the product.<br>
	 * This value identifies which group the item belongs to in the shop.
	 * @return The integer ID representing the product category.
	 */
	public int getCategory()
	{
		return _category;
	}
	
	/**
	 * Retrieves the cost of the product.<br>
	 * This value represents the points required to purchase the item.
	 * @return The price of the product as an {@code int}.
	 */
	public int getPrice()
	{
		return _points;
	}
	
	/**
	 * Retrieves the unique identifier for the item. <br>
	 * This ID corresponds to the {@code ItemTemplate}.
	 * @return The integer ID of the item.
	 */
	public int getItemId()
	{
		return _item;
	}
	
	/**
	 * Retrieves the total number of items for this product.<br>
	 * This value corresponds to the {@code _count} field.
	 * @return The quantity of items available in this product.
	 */
	public int getItemCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the weight of the item.<br>
	 * This value is stored in the {@code PrimeShopProductHolder} instance.
	 * @return The weight as an {@code int}.
	 */
	public int getItemWeight()
	{
		return _weight;
	}
	
	/**
	 * Checks if the product can be traded.<br>
	 * Returns {@code true} if trading is allowed.<br>
	 * Returns {@code false} if trading is restricted.
	 * @return The trade status of the product.
	 */
	public boolean isTradable()
	{
		return _tradable;
	}
}
