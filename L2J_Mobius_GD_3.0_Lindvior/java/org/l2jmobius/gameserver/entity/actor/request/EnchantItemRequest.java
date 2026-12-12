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
package org.l2jmobius.gameserver.entity.actor.request;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;

/**
 * Handles the request sent by a player to enchant an item.<br>
 * It validates the action and initiates the enchantment process for the specified {@code Item}.
 * @author UnAfraid
 */
public class EnchantItemRequest extends AbstractRequest
{
	private volatile int _enchantingItemObjectId;
	private volatile int _enchantingScrollObjectId;
	private volatile int _supportItemObjectId;
	
	/**
	 * Creates a new {@code EnchantItemRequest} for a specific player.<br>
	 * This constructor initializes the request with the required scroll ID.
	 * @param player The {@code Player} who is performing the action.
	 * @param enchantingScrollObjectId The unique identifier for the enchanting scroll.
	 */
	public EnchantItemRequest(Player player, int enchantingScrollObjectId)
	{
		super(player);
		_enchantingScrollObjectId = enchantingScrollObjectId;
	}
	
	/**
	 * Retrieves the item being enchanted.<br>
	 * This method looks up the {@code Item} using the stored object ID.
	 * @return the {@code Item} instance or {@code null} if not found.
	 */
	public Item getEnchantingItem()
	{
		return getPlayer().getInventory().getItemByObjectId(_enchantingItemObjectId);
	}
	
	/**
	 * Sets the unique identifier for the item being enchanted.<br>
	 * This value is used to identify which {@code Item} instance is targeted.
	 * @param objectId The unique ID of the enchanting item.
	 */
	public void setEnchantingItem(int objectId)
	{
		_enchantingItemObjectId = objectId;
	}
	
	/**
	 * Retrieves the enchanting scroll used in this request.<br>
	 * It looks up the item from the player's inventory.
	 * @return the {@code Item} object for the enchanting scroll, or {@code null} if not found.
	 */
	public Item getEnchantingScroll()
	{
		return getPlayer().getInventory().getItemByObjectId(_enchantingScrollObjectId);
	}
	
	/**
	 * Sets the unique identifier for the enchanting scroll.<br>
	 * This value is used to determine which scroll is being applied.
	 * @param objectId The {@code int} ID of the enchanting scroll.
	 */
	public void setEnchantingScroll(int objectId)
	{
		_enchantingScrollObjectId = objectId;
	}
	
	/**
	 * Retrieves the support item used for this enchantment.<br>
	 * This method looks up the {@code Item} based on the stored object ID.
	 * @return The {@code Item} associated with the support slot, or {@code null} if not found.
	 */
	public Item getSupportItem()
	{
		return getPlayer().getInventory().getItemByObjectId(_supportItemObjectId);
	}
	
	/**
	 * Sets the unique identifier for the support item.<br>
	 * This value is used to identify which item provides extra effects during enchanting.
	 * @param objectId The {@code int} ID of the support item.
	 */
	public void setSupportItem(int objectId)
	{
		_supportItemObjectId = objectId;
	}
	
	/**
	 * Checks if this request involves an item.<br>
	 * This method returns {@code true} for all {@code EnchantItemRequest} instances.
	 * @return {@code true} if the request is related to an item, otherwise {@code false}.
	 */
	@Override
	public boolean isItemRequest()
	{
		return true;
	}
	
	/**
	 * Checks if this request can be processed alongside another request.<br>
	 * It returns {@code true} if the provided request is not an item request.
	 * @param request The {@code AbstractRequest} to check.
	 * @return {@code true} if the request is compatible, otherwise {@code false}.
	 */
	@Override
	public boolean canWorkWith(AbstractRequest request)
	{
		return !request.isItemRequest();
	}
	
	/**
	 * Checks if the provided object ID belongs to an item involved in this request.<br>
	 * It returns {@code true} if the ID matches the enchanting item, scroll, or support item.
	 * @param objectId The unique identifier of the object to check.
	 * @return {@code true} if the ID is valid and matches any requested item; {@code false} otherwise.
	 */
	@Override
	public boolean isUsing(int objectId)
	{
		return (objectId > 0) && ((objectId == _enchantingItemObjectId) || (objectId == _enchantingScrollObjectId) || (objectId == _supportItemObjectId));
	}
}
