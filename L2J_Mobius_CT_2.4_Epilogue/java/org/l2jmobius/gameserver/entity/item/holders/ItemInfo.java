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
package org.l2jmobius.gameserver.entity.item.holders;

import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.holders.TradeItem;

/**
 * This class serves as a data container that aggregates all relevant properties of an {@code Item}.<br>
 * It is used to simplify the retrieval and handling of item information across different game systems.
 */
public class ItemInfo
{
	/** Identifier of the Item */
	private int _objectId;
	
	/** The Item template of the Item */
	private ItemTemplate _item;
	
	/** The level of enchant on the Item */
	private int _enchant;
	
	/** The augmentation of the item */
	private int _augmentation;
	
	/** The quantity of Item */
	private long _count;
	
	/** The price of the Item */
	private int _price;
	
	/** The custom Item types (used loto, race tickets) */
	private int _type1;
	private int _type2;
	
	/** If True the Item is equipped */
	private int _equipped;
	
	/** The action to do clientside (1=ADD, 2=MODIFY, 3=REMOVE) */
	private int _change;
	
	/** The mana of this item */
	private int _mana;
	private int _time;
	
	private int _location;
	
	private int _elemAtkType = -2;
	private int _elemAtkPower = 0;
	private final int[] _elemDefAttr =
	{
		0,
		0,
		0,
		0,
		0,
		0
	};
	
	private int[] _option;
	
	/**
	 * Creates a new {@code ItemInfo} instance from an {@code Item}.<br>
	 * This constructor copies all relevant data from the provided {@code Item} object.<br>
	 * The input {@code item} parameter must not be {@code null}.
	 * @param item The {@code Item} to extract information from.
	 */
	public ItemInfo(Item item)
	{
		if (item == null)
		{
			return;
		}
		
		// Get the Identifier of the Item.
		_objectId = item.getObjectId();
		
		// Get the Item of the Item.
		_item = item.getTemplate();
		
		// Get the enchant level of the Item.
		_enchant = item.getEnchantLevel();
		
		// Get the augmentation bonus.
		_augmentation = item.isAugmented() ? item.getAugmentation().getAugmentationId() : 0;
		
		// Get the quantity of the Item.
		_count = item.getCount();
		
		// Get custom item types (used loto, race tickets).
		_type1 = item.getCustomType1();
		_type2 = item.getCustomType2();
		
		// Verify if the Item is equipped.
		_equipped = item.isEquipped() ? 1 : 0;
		
		// Get the action to do clientside.
		switch (item.getLastChange())
		{
			case Item.ADDED:
			{
				_change = 1;
				break;
			}
			case Item.MODIFIED:
			{
				_change = 2;
				break;
			}
			case Item.REMOVED:
			{
				_change = 3;
				break;
			}
		}
		
		// Get shadow item mana.
		_mana = item.getMana();
		_time = item.isTimeLimitedItem() ? (int) (item.getRemainingTime() / 1000) : -9999;
		_location = item.getLocationSlot();
		_elemAtkType = item.getAttackElementType();
		_elemAtkPower = item.getAttackElementPower();
		for (byte i = 0; i < 6; i++)
		{
			_elemDefAttr[i] = item.getElementDefAttr(i);
		}
		
		_option = item.getEnchantOptions();
	}
	
	/**
	 * Creates a new {@code ItemInfo} object from an {@code Item}.<br>
	 * This constructor also sets the specific change action.<br>
	 * It calculates the visual expiration based on the item's life time.
	 * @param item The {@code Item} to use for creating the information.
	 * @param change The integer value representing the client-side action.
	 */
	public ItemInfo(Item item, int change)
	{
		this(item);
		_change = change;
	}
	
	/**
	 * Creates a new {@code ItemInfo} instance from a {@code TradeItem}.<br>
	 * This constructor extracts all necessary data from the provided {@code TradeItem}.<br>
	 * It handles null checks and populates fields like quantity, price, and attributes.
	 * @param item The {@code TradeItem} to copy information from.
	 */
	public ItemInfo(TradeItem item)
	{
		if (item == null)
		{
			return;
		}
		
		// Get the Identifier of the Item.
		_objectId = item.getObjectId();
		
		// Get the Item of the Item.
		_item = item.getItem();
		
		// Get the enchant level of the Item.
		_enchant = item.getEnchant();
		
		// Get the augmentation bonus.
		_augmentation = 0;
		
		// Get the quantity of the Item.
		_count = item.getCount();
		
		// Get custom item types (used loto, race tickets).
		_type1 = item.getCustomType1();
		_type2 = item.getCustomType2();
		
		// Verify if the Item is equipped.
		_equipped = 0;
		
		// Get the action to do clientside.
		_change = 0;
		
		// Get shadow item mana.
		_mana = -1;
		_time = -9999;
		_location = item.getLocationSlot();
		_elemAtkType = item.getAttackElementType();
		_elemAtkPower = item.getAttackElementPower();
		for (byte i = 0; i < 6; i++)
		{
			_elemDefAttr[i] = item.getElementDefAttr(i);
		}
		
		_option = item.getEnchantOptions();
	}
	
	/**
	 * Retrieves the unique identifier of the item.<br>
	 * This value corresponds to the {@code objectId} field.
	 * @return The integer ID of the item.
	 */
	public int getObjectId()
	{
		return _objectId;
	}
	
	/**
	 * Retrieves the {@code ItemTemplate} associated with this item.<br>
	 * This provides access to the base properties of the item.
	 * @return the {@code ItemTemplate} object.
	 */
	public ItemTemplate getItem()
	{
		return _item;
	}
	
	/**
	 * Retrieves the enchantment level of the item.<br>
	 * This value represents how many times the item has been enchanted.
	 * @return The current enchant level as an {@code int}.
	 */
	public int getEnchant()
	{
		return _enchant;
	}
	
	/**
	 * Retrieves the augmentation bonus of the item.<br>
	 * This value is stored in the {@code _augmentation} field.
	 * @return The integer value of the augmentation bonus.
	 */
	public int getAugmentationBonus()
	{
		return _augmentation;
	}
	
	/**
	 * Retrieves the total quantity of the item.
	 * @return The number of items as a {@code long}.
	 */
	public long getCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the price of the item.<br>
	 * This value is stored in the {@code _price} field.
	 * @return The current price as an {@code int}.
	 */
	public int getPrice()
	{
		return _price;
	}
	
	/**
	 * Retrieves the first custom type identifier for the item.<br>
	 * This value is used for specific items like loto or race tickets.
	 * @return The integer value of {@code _type1}.
	 */
	public int getCustomType1()
	{
		return _type1;
	}
	
	/**
	 * Retrieves the second custom type of the item.<br>
	 * This value is used for specific items like race tickets.
	 * @return the value of {@code _type2} as an {@code int}.
	 */
	public int getCustomType2()
	{
		return _type2;
	}
	
	/**
	 * Checks if the item is currently equipped.
	 * @return The equipment status of the item as an {@code int}.
	 */
	public int getEquipped()
	{
		return _equipped;
	}
	
	/**
	 * Retrieves the client-side action type for this item.<br>
	 * The value represents an action such as {@code 1} for ADD, {@code 2} for MODIFY, or {@code 3} for REMOVE.
	 * @return the integer value of the change action.
	 */
	public int getChange()
	{
		return _change;
	}
	
	/**
	 * Retrieves the mana value of this item.
	 * @return the current {@code int} mana value.
	 */
	public int getMana()
	{
		return _mana;
	}
	
	/**
	 * Retrieves the time value associated with this item.
	 * @return The current {@code _time} as an {@code int}.
	 */
	public int getTime()
	{
		return _time;
	}
	
	/**
	 * Retrieves the location of the item.<br>
	 * This value is stored in the {@code _location} field.
	 * @return The integer location of the item.
	 */
	public int getLocation()
	{
		return _location;
	}
	
	/**
	 * Retrieves the attack element type of the item.<br>
	 * This value is used to determine the elemental properties of an attack.
	 * @return The integer representation of the attack element type.
	 */
	public int getAttackElementType()
	{
		return _elemAtkType;
	}
	
	/**
	 * Retrieves the power of the attack element.<br>
	 * This value is used to calculate elemental damage.
	 * @return The integer value of the attack element power.
	 */
	public int getAttackElementPower()
	{
		return _elemAtkPower;
	}
	
	/**
	 * Retrieves a specific element defense attribute.<br>
	 * This method returns the value from the internal array based on the provided index.
	 * @param i The index of the attribute to retrieve.
	 * @return The integer value of the requested element defense attribute.
	 */
	public int getElementDefAttr(byte i)
	{
		return _elemDefAttr[i];
	}
	
	/**
	 * Retrieves the enchantment options for this item.<br>
	 * These values are used to determine how the item appears in the game.
	 * @return an {@code int[]} array containing the enchantment options.
	 */
	public int[] getEnchantOptions()
	{
		return _option;
	}
}
