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
package org.l2jmobius.gameserver.entity.item.enchant;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.EnchantItemData;
import org.l2jmobius.gameserver.data.xml.EnchantItemGroupsData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.ItemType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents an item used to apply enchantments to other equipment.<br>
 * This class handles the logic for processing enchantment scrolls within the game.
 * @author UnAfraid, Mobius
 */
public class EnchantScroll extends AbstractEnchantItem
{
	private final boolean _isWeapon;
	private final boolean _isBlessed;
	private final boolean _isSafe;
	private final int _scrollGroupId;
	private final Map<Integer, Integer> _items = new HashMap<>();
	
	/**
	 * Creates a new {@code EnchantScroll} instance using the provided stats.<br>
	 * This constructor initializes specific scroll properties based on the item type.<br>
	 * It sets flags for weapon, blessed, safe, and giant attributes.
	 * @param set The {@code StatSet} containing the scroll data.
	 */
	public EnchantScroll(StatSet set)
	{
		super(set);
		_scrollGroupId = set.getInt("scrollGroupId", 0);
		
		final ItemType type = getItem().getItemType();
		_isWeapon = (type == EtcItemType.ANCIENT_CRYSTAL_ENCHANT_WP) || (type == EtcItemType.BLESS_SCRL_ENCHANT_WP) || (type == EtcItemType.SCRL_ENCHANT_WP);
		_isBlessed = (type == EtcItemType.BLESS_SCRL_ENCHANT_AM) || (type == EtcItemType.BLESS_SCRL_ENCHANT_WP);
		_isSafe = (type == EtcItemType.ANCIENT_CRYSTAL_ENCHANT_AM) || (type == EtcItemType.ANCIENT_CRYSTAL_ENCHANT_WP);
	}
	
	/**
	 * Checks if this scroll is intended for weapons.
	 * @return {@code true} if the scroll is a weapon enchant, {@code false} otherwise.
	 */
	@Override
	public boolean isWeapon()
	{
		return _isWeapon;
	}
	
	/**
	 * Checks if this scroll is a blessed type.
	 * @return {@code true} if the scroll is blessed, {@code false} otherwise.
	 */
	public boolean isBlessed()
	{
		return _isBlessed;
	}
	
	/**
	 * Checks if the scroll is a safe enchantment.<br>
	 * This method returns {@code true} if the scroll is marked as safe.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the scroll is safe, {@code false} otherwise.
	 */
	public boolean isSafe()
	{
		return _isSafe;
	}
	
	/**
	 * Adds a specific item to the scroll's list.<br>
	 * It maps the {@code itemId} to a group ID.<br>
	 * If the provided {@code scrollGroupId} is less than 0, it uses the default value.
	 * @param itemId The unique identifier of the item to add.
	 * @param scrollGroupId The group ID for the item, or -1 to use the default.
	 */
	public void addItem(int itemId, int scrollGroupId)
	{
		_items.put(itemId, scrollGroupId > -1 ? scrollGroupId : _scrollGroupId);
	}
	
	/**
	 * Retrieves the list of item IDs associated with this scroll.<br>
	 * This method returns all keys from the internal {@code _items} map.
	 * @return a {@code Collection<Integer>} containing the item IDs.
	 */
	public Collection<Integer> getItems()
	{
		return _items.keySet();
	}
	
	/**
	 * Checks if the provided item can be enchanted by this scroll.<br>
	 * It verifies that the item is allowed based on specific group rules.<br>
	 * This method ensures the item is not restricted by other scrolls.
	 * @param itemToEnchant The {@code Item} to check for enchantment eligibility.
	 * @return {@code true} if the item can be enchanted, {@code false} otherwise.
	 */
	@Override
	public boolean isValid(Item itemToEnchant)
	{
		final int itemToEnchantId = itemToEnchant.getId();
		if (!_items.isEmpty() && !_items.containsKey(itemToEnchantId))
		{
			return false;
		}
		
		if (_items.isEmpty())
		{
			for (EnchantScroll scroll : EnchantItemData.getInstance().getScrolls())
			{
				if (scroll.getId() == getId())
				{
					continue;
				}
				
				final Collection<Integer> scrollItems = scroll.getItems();
				if (!scrollItems.isEmpty() && scrollItems.contains(itemToEnchantId))
				{
					return false;
				}
			}
		}
		
		return super.isValid(itemToEnchant);
	}
	
	/**
	 * Calculates the success chance for enchanting a specific item.<br>
	 * This method checks the scroll group and the current enchant level of the item.<br>
	 * It returns {@code 100} if the enchantment is safe.
	 * @param player The {@code Player} attempting the enchantment.
	 * @param enchantItem The {@code Item} being enchanted.
	 * @return The success chance as a double, or {@code -1} if an error occurs.
	 */
	public double getChance(Player player, Item enchantItem)
	{
		if (enchantItem == null)
		{
			return -1;
		}
		
		final int scrollGroupId = _items.getOrDefault(enchantItem.getId(), _scrollGroupId);
		final String className = getClass().getSimpleName();
		final int id = getId();
		
		if (EnchantItemGroupsData.getInstance().getScrollGroup(scrollGroupId) == null)
		{
			LOGGER.warning(className + ": Unexistent enchant scroll group specified for enchant scroll: " + id);
			return -1;
		}
		
		final EnchantItemGroup group = EnchantItemGroupsData.getInstance().getItemGroup(enchantItem.getTemplate(), scrollGroupId);
		if (group == null)
		{
			LOGGER.warning(className + ": Couldn't find enchant item group for scroll: " + id + " requested by: " + player);
			return -1;
		}
		
		return group.getChance(enchantItem.getEnchantLevel());
	}
	
	/**
	 * Determines the outcome of an enchantment attempt.<br>
	 * It checks if the item is valid for this scroll.<br>
	 * It calculates the final success chance based on player stats and bonuses.<br>
	 * It returns a result based on a random roll.
	 * @param player The {@code Player} attempting the enchantment.
	 * @param enchantItem The {@code Item} being enchanted.
	 * @return The {@code EnchantResultType} of the attempt.
	 */
	public EnchantResultType calculateSuccess(Player player, Item enchantItem)
	{
		if (!isValid(enchantItem))
		{
			return EnchantResultType.ERROR;
		}
		
		final double chance = getChance(player, enchantItem);
		if (chance == -1)
		{
			return EnchantResultType.ERROR;
		}
		
		final double bonusRate = getBonusRate();
		final double finalChance = Math.min(chance + bonusRate, 100);
		final double random = 100 * Rnd.nextDouble();
		final boolean success = (random < finalChance);
		return success ? EnchantResultType.SUCCESS : EnchantResultType.FAILURE;
	}
}
