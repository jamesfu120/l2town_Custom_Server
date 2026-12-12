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

import java.util.List;

import org.l2jmobius.gameserver.entity.item.holders.ItemEnchantHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class holds the data related to equipment upgrades.<br>
 * It stores information about the current upgrade level and status of an item.<br>
 * It is used by {@code ItemHolder} to manage enhancement properties.
 * @author Mobius
 */
public class EquipmentUpgradeHolder
{
	private final int _id;
	private final ItemEnchantHolder _requiredItem;
	private final long _adena;
	private final List<ItemEnchantHolder> _results;
	private final int _chance;
	private final List<ItemHolder> _materials;
	private final List<ItemEnchantHolder> _onFail;
	private final List<ItemEnchantHolder> _bonus;
	private final int _bonusChance;
	
	/**
	 * Creates a new {@code EquipmentUpgradeHolder} object.<br>
	 * This constructor initializes all upgrade requirements and outcomes.
	 * @param id The unique identifier for the upgrade.
	 * @param requiredItem The item needed to perform the upgrade.
	 * @param adena The amount of currency required.
	 * @param results The list of possible items received on success.
	 * @param chance The probability of a successful upgrade.
	 * @param materials The list of items consumed as materials.
	 * @param onFail The list of items received if the upgrade fails.
	 * @param bonus The list of potential bonus items.
	 * @param bonusChance The probability of receiving a bonus item.
	 */
	public EquipmentUpgradeHolder(int id, ItemEnchantHolder requiredItem, long adena, List<ItemEnchantHolder> results, int chance, List<ItemHolder> materials, List<ItemEnchantHolder> onFail, List<ItemEnchantHolder> bonus, int bonusChance)
	{
		_id = id;
		_requiredItem = requiredItem;
		_materials = materials;
		_adena = adena;
		_results = results;
		_chance = chance;
		_onFail = onFail;
		_bonus = bonus;
		_bonusChance = bonusChance;
	}
	
	/**
	 * Retrieves the unique identifier for this {@code EquipmentUpgradeHolder}.<br>
	 * This value is used to distinguish between different upgrades.
	 * @return The unique integer ID of the upgrade.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the list of materials required for an upgrade.<br>
	 * This method returns all items needed to complete the process.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getMaterials()
	{
		return _materials;
	}
	
	/**
	 * Retrieves the amount of {@code adena} required for this upgrade.
	 * @return The total cost in {@code adena}.
	 */
	public long getAdena()
	{
		return _adena;
	}
	
	/**
	 * Returns the list of possible results for an equipment upgrade.<br>
	 * This list contains {@code ItemEnchantHolder} objects.
	 * @return a {@code List} of {@code ItemEnchantHolder} objects representing the successful outcomes.
	 */
	public List<ItemEnchantHolder> getResult()
	{
		return _results;
	}
	
	/**
	 * Retrieves the success chance for this equipment upgrade.<br>
	 * The value is returned as an {@code int}.
	 * @return The success chance of the upgrade.
	 */
	public int getChance()
	{
		return _chance;
	}
	
	/**
	 * Retrieves the list of bonus items for this upgrade.<br>
	 * These items are granted if the upgrade succeeds and a random check passes.
	 * @return A {@code List} of {@code ItemEnchantHolder} objects representing the bonuses.
	 */
	public List<ItemEnchantHolder> getBonus()
	{
		return _bonus;
	}
	
	/**
	 * Retrieves the list of items granted when an upgrade fails.<br>
	 * This method returns the {@code _onFail} collection.
	 * @return a {@code List} of {@code ItemEnchantHolder} objects.
	 */
	public List<ItemEnchantHolder> getOnFail()
	{
		return _onFail;
	}
	
	/**
	 * Retrieves the probability of receiving a bonus during an upgrade.<br>
	 * This value is stored in the {@code _bonusChance} field.
	 * @return The chance as an {@code int}.
	 */
	public int getBonusChance()
	{
		return _bonusChance;
	}
	
	/**
	 * Retrieves the item required for this equipment upgrade.<br>
	 * This method returns the {@code ItemEnchantHolder} object associated with the upgrade.
	 * @return the {@code ItemEnchantHolder} required for the upgrade.
	 */
	public ItemEnchantHolder getRequiredItem()
	{
		return _requiredItem;
	}
}
