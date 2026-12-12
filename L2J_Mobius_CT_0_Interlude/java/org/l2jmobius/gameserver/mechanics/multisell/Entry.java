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

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single item entry within a multi-sell system.<br>
 * It stores the specific data required to define an object for bulk selling.
 * @author DS
 */
public class Entry
{
	protected int _entryId;
	protected boolean _stackable = true;
	
	protected List<Ingredient> _products;
	protected List<Ingredient> _ingredients;
	
	/**
	 * Creates a new {@code Entry} object.<br>
	 * Initializes the internal lists for products and ingredients.
	 * @param entryId The unique identifier for this entry.
	 */
	public Entry(int entryId)
	{
		_entryId = entryId;
		_products = new ArrayList<>();
		_ingredients = new ArrayList<>();
	}
	
	/**
	 * Creates a new instance of the {@code Entry} class.<br>
	 * This constructor initializes an empty entry with default values.
	 */
	protected Entry()
	{
	}
	
	/**
	 * Sets the unique identifier for this {@code Entry}.<br>
	 * This value is used to identify specific items or entries in the system.
	 * @param id The new integer ID to assign to the entry.
	 */
	public void setEntryId(int id)
	{
		_entryId = id;
	}
	
	/**
	 * Retrieves the unique identifier for this entry.<br>
	 * This value was assigned when the {@code Entry} object was created.
	 * @return The {@code int} ID of the entry.
	 */
	public int getEntryId()
	{
		return _entryId;
	}
	
	/**
	 * Adds a new {@code Ingredient} to the product list.<br>
	 * This method updates the {@code _stackable} status if the new item is not stackable.
	 * @param product The {@code Ingredient} object to add.
	 */
	public void addProduct(Ingredient product)
	{
		_products.add(product);
		
		if (!product.isStackable())
		{
			_stackable = false;
		}
	}
	
	/**
	 * Retrieves the list of products associated with this entry.<br>
	 * This method returns all {@code Ingredient} objects stored in the internal list.
	 * @return a {@code List} of {@code Ingredient} objects.
	 */
	public List<Ingredient> getProducts()
	{
		return _products;
	}
	
	/**
	 * Adds a new {@code Ingredient} to the list of required ingredients.<br>
	 * This updates the internal collection used by this {@code Entry}.
	 * @param ingredient The {@code Ingredient} object to be added.
	 */
	public void addIngredient(Ingredient ingredient)
	{
		_ingredients.add(ingredient);
	}
	
	/**
	 * Retrieves the list of ingredients for this entry.<br>
	 * This method returns all {@code Ingredient} objects associated with the item.
	 * @return a {@code List} containing all {@code Ingredient} objects.
	 */
	public List<Ingredient> getIngredients()
	{
		return _ingredients;
	}
	
	/**
	 * Checks if this entry can be stacked.<br>
	 * Returns {@code true} if stacking is allowed.<br>
	 * Returns {@code false} if stacking is not allowed.
	 * @return the stackable status of the entry.
	 */
	public boolean isStackable()
	{
		return _stackable;
	}
	
	/**
	 * Retrieves the tax amount for this entry.<br>
	 * This value represents the fee applied to the transaction.
	 * @return The current tax amount as an {@code int}.
	 */
	public int getTaxAmount()
	{
		return 0;
	}
}
