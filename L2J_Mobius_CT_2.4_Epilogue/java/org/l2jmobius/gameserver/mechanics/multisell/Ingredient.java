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

import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.item.Armor;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents an item required as a component for the multisell mechanic.<br>
 * This class stores the necessary data to validate and consume items during crafting or selling processes.
 * @author DS
 */
public class Ingredient
{
	private int _itemId;
	private long _itemCount;
	private final int _enchantmentLevel;
	private boolean _isTaxIngredient;
	private boolean _maintainIngredient;
	private ItemTemplate _template = null;
	private ItemInfo _itemInfo = null;
	
	/**
	 * Creates a new {@code Ingredient} instance using values from a {@code StatSet}.<br>
	 * This constructor extracts the required properties to initialize the object.
	 * @param set The {@code StatSet} containing the ingredient data.
	 */
	public Ingredient(StatSet set)
	{
		this(set.getInt("id"), set.getLong("count"), set.getInt("enchantmentLevel", 0), set.getBoolean("isTaxIngredient", false), set.getBoolean("maintainIngredient", false));
	}
	
	/**
	 * Creates a new {@code Ingredient} instance.<br>
	 * This constructor initializes the basic properties of an ingredient.<br>
	 * It also loads the item template if the {@code itemId} is valid.
	 * @param itemId The unique identifier for the item.
	 * @param itemCount The total number of items in this stack.
	 * @param enchantmentLevel The current level of enchantment on the item.
	 * @param isTaxIngredient Determines if this item is used for tax purposes.
	 * @param maintainIngredient Determines if the ingredient should be preserved.
	 */
	public Ingredient(int itemId, long itemCount, int enchantmentLevel, boolean isTaxIngredient, boolean maintainIngredient)
	{
		_itemId = itemId;
		_itemCount = itemCount;
		_enchantmentLevel = enchantmentLevel;
		_isTaxIngredient = isTaxIngredient;
		_maintainIngredient = maintainIngredient;
		if (_itemId > 0)
		{
			_template = ItemData.getInstance().getTemplate(_itemId);
		}
	}
	
	/**
	 * Creates a new copy of this {@code Ingredient}.<br>
	 * The new object contains the same values as the current instance.<br>
	 * This is useful for cloning data without affecting the original object.
	 * @return A new {@code Ingredient} instance with identical properties.
	 */
	public Ingredient getCopy()
	{
		return new Ingredient(_itemId, _itemCount, _enchantmentLevel, _isTaxIngredient, _maintainIngredient);
	}
	
	/**
	 * Retrieves the {@code ItemTemplate} associated with this ingredient.<br>
	 * This method returns the base data for the item.
	 * @return The {@code ItemTemplate} of the ingredient, or {@code null} if it has not been set.
	 */
	public ItemTemplate getTemplate()
	{
		return _template;
	}
	
	/**
	 * Updates the {@code _itemInfo} field with data from a provided {@code Item}.<br>
	 * This method creates a new {@code ItemInfo} object based on the input.
	 * @param item The {@code Item} instance to use for updating information.
	 */
	public void setItemInfo(Item item)
	{
		_itemInfo = new ItemInfo(item);
	}
	
	/**
	 * Updates the {@code ItemInfo} for this ingredient.<br>
	 * This method assigns the provided {@code info} object to the internal field.
	 * @param info The {@code ItemInfo} data to set.
	 */
	public void setItemInfo(ItemInfo info)
	{
		_itemInfo = info;
	}
	
	/**
	 * Retrieves the {@code ItemInfo} associated with this ingredient.<br>
	 * This method returns the current information for the item.
	 * @return the {@code ItemInfo} object or {@code null} if it has not been set.
	 */
	public ItemInfo getItemInfo()
	{
		return _itemInfo;
	}
	
	/**
	 * Retrieves the current enchantment level of this ingredient.<br>
	 * It checks if {@code _itemInfo} is {@code null}.<br>
	 * If it is {@code null}, it returns the internal {@code _enchantmentLevel}.<br>
	 * Otherwise, it returns the value from {@code _itemInfo.getEnchantLevel()}.
	 * @return The enchantment level as an {@code int}.
	 */
	public int getEnchantLevel()
	{
		return _itemInfo == null ? _enchantmentLevel : _itemInfo.getEnchantLevel();
	}
	
	/**
	 * Sets the unique identifier for this ingredient.<br>
	 * This updates the internal {@code _itemId} field.
	 * @param itemId The new ID to assign to the item.
	 */
	public void setItemId(int itemId)
	{
		_itemId = itemId;
	}
	
	/**
	 * Retrieves the unique identifier for this ingredient.<br>
	 * This value corresponds to the {@code itemId} defined in the data files.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Updates the total number of items for this {@code Ingredient}.<br>
	 * This method sets the internal count to the provided value.
	 * @param itemCount The new quantity of items to set.
	 */
	public void setItemCount(long itemCount)
	{
		_itemCount = itemCount;
	}
	
	/**
	 * Returns the total number of items in this ingredient.<br>
	 * This value represents the quantity of the item being used.
	 * @return The current count of the item as a {@code long}.
	 */
	public long getItemCount()
	{
		return _itemCount;
	}
	
	/**
	 * Sets whether this ingredient is considered a tax item.<br>
	 * Use {@code true} if the item should be taxed.<br>
	 * Use {@code false} if it should not be taxed.
	 * @param isTaxIngredient The tax status of the ingredient.
	 */
	public void setTaxIngredient(boolean isTaxIngredient)
	{
		_isTaxIngredient = isTaxIngredient;
	}
	
	/**
	 * Checks if the ingredient is used for tax purposes.<br>
	 * Returns {@code true} if it is a tax ingredient.<br>
	 * Returns {@code false} otherwise.
	 * @return The tax status of this ingredient.
	 */
	public boolean isTaxIngredient()
	{
		return _isTaxIngredient;
	}
	
	/**
	 * Sets whether the ingredient should be maintained.<br>
	 * This updates the {@code _maintainIngredient} field.
	 * @param maintainIngredient The value to set for maintaining the ingredient.
	 */
	public void setMaintainIngredient(boolean maintainIngredient)
	{
		_maintainIngredient = maintainIngredient;
	}
	
	/**
	 * Checks if the ingredient is maintained.<br>
	 * Returns the current status of the {@code maintainIngredient} flag.
	 * @return {@code true} if the ingredient is maintained, {@code false} otherwise.
	 */
	public boolean getMaintainIngredient()
	{
		return _maintainIngredient;
	}
	
	/**
	 * Checks if this ingredient can be stacked.<br>
	 * It returns {@code true} if the template is missing or allows stacking.<br>
	 * Otherwise, it follows the rules of the associated {@code ItemTemplate}.
	 * @return {@code true} if stackable, {@code false} otherwise.
	 */
	public boolean isStackable()
	{
		return _template == null ? true : _template.isStackable();
	}
	
	/**
	 * Checks if the item template belongs to an armor or weapon type.<br>
	 * Returns {@code false} if the template is {@code null}.
	 * @return {@code true} if the item is an instance of {@code Armor} or {@code Weapon}, otherwise {@code false}.
	 */
	public boolean isArmorOrWeapon()
	{
		return _template == null ? false : (_template instanceof Armor) || (_template instanceof Weapon);
	}
	
	/**
	 * Returns the weight of this ingredient.<br>
	 * If no {@code ItemTemplate} is assigned, it returns {@code 0}.
	 * @return The weight as an {@code int}.
	 */
	public int getWeight()
	{
		return _template == null ? 0 : _template.getWeight();
	}
}
