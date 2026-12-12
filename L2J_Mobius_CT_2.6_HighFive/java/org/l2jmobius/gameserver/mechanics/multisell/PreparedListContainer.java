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
package org.l2jmobius.gameserver.mechanics.multisell;

import java.util.ArrayList;
import java.util.Collection;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;

/**
 * This class manages a collection of items prepared for a multi-sell transaction.<br>
 * It acts as a temporary container to hold {@code Item} instances before they are processed by the server.
 */
public class PreparedListContainer extends ListContainer
{
	private int _npcObjectId = 0;
	
	/**
	 * Creates a new {@code PreparedListContainer} based on a provided template.<br>
	 * This constructor initializes the container with specific tax and inventory rules.<br>
	 * It handles special logic for items when {@code inventoryOnly} is set to {@code true}.
	 * @param template The {@code ListContainer} used as a base for this instance.
	 * @param inventoryOnly If {@code true}, the container will only include items from the player's inventory.
	 * @param player The {@code Player} whose inventory is checked if {@code inventoryOnly} is enabled.
	 * @param npc The {@code Npc} associated with this container, used to determine tax rates.
	 */
	public PreparedListContainer(ListContainer template, boolean inventoryOnly, Player player, Npc npc)
	{
		super(template.getListId());
		setMaintainEnchantment(template.getMaintainEnchantment());
		setNoAugmented(template.isNoAugmented());
		setApplyTaxes(false);
		double taxRate = 0;
		if (npc != null)
		{
			_npcObjectId = npc.getObjectId();
			if (template.getApplyTaxes() && npc.isInTown() && (npc.getCastle().getOwnerId() > 0))
			{
				setApplyTaxes(true);
				taxRate = npc.getCastle().getTaxRate();
			}
		}
		
		if (inventoryOnly)
		{
			if (player == null)
			{
				return;
			}
			
			final Collection<Item> items;
			if (isNoAugmented())
			{
				// Every copy is checked, so an augmented copy does not hide a clean one.
				items = player.getInventory().getItems();
			}
			else if (getMaintainEnchantment())
			{
				items = player.getInventory().getUniqueItemsByEnchantLevel(false, false, false);
			}
			else
			{
				items = player.getInventory().getUniqueItems(false, false, false, true);
			}
			
			_entries = new ArrayList<>();
			for (Entry entry : template.getEntries())
			{
				if (!entry.getIngredients().isEmpty())
				{
					final int ingredientId = entry.getIngredients().get(0).getItemId();
					for (Item item : items)
					{
						if (!item.isEquipped() && (item.getId() == ingredientId) && (!isNoAugmented() || !item.isAugmented()))
						{
							_entries.add(new PreparedEntry(entry, item, getApplyTaxes(), getMaintainEnchantment(), taxRate));
							break;
						}
					}
				}
			}
		}
		else
		{
			_entries = new ArrayList<>(template.getEntries().size());
			for (Entry ent : template.getEntries())
			{
				_entries.add(new PreparedEntry(ent, null, getApplyTaxes(), false, taxRate));
			}
		}
		
		_npcsAllowed = template._npcsAllowed;
	}
	
	/**
	 * Checks if the provided ID matches the current NPC object ID.<br>
	 * It returns {@code true} if the internal ID is {@code 0}.<br>
	 * Otherwise, it compares the values for equality.
	 * @param npcObjectId The ID to check against the container's stored ID.
	 * @return {@code true} if the IDs match or are default, {@code false} otherwise.
	 */
	public boolean checkNpcObjectId(int npcObjectId)
	{
		return (_npcObjectId == 0) || (_npcObjectId == npcObjectId);
	}
}
