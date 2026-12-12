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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * This class acts as a wrapper for managing collections of items within the multisell mechanic.<br>
 * It provides helper methods to handle lists and sets of objects efficiently.
 * @author DS, Mobius
 */
public class ListContainer
{
	private final int _listId;
	private boolean _applyTaxes = false;
	private boolean _maintainEnchantment = false;
	private boolean _noAugmented = false;
	private double _useRate = 1.0;
	
	protected List<Entry> _entries = new ArrayList<>();
	protected Set<Integer> _npcsAllowed = null;
	
	/**
	 * Creates a new instance of {@code ListContainer}.<br>
	 * This constructor initializes the container with a specific ID.
	 * @param listId The unique identifier for this list.
	 */
	public ListContainer(int listId)
	{
		_listId = listId;
	}
	
	/**
	 * Retrieves the list of entries associated with this container.<br>
	 * This method returns the internal {@code _entries} list.
	 * @return a {@code List} of {@code Entry} objects.
	 */
	public List<Entry> getEntries()
	{
		return _entries;
	}
	
	/**
	 * Retrieves the unique identifier for this list.<br>
	 * This ID distinguishes different {@code ListContainer} instances.
	 * @return The integer value of the {@code _listId}.
	 */
	public int getListId()
	{
		return _listId;
	}
	
	/**
	 * Sets whether taxes should be applied to the list.<br>
	 * Use {@code true} to enable tax calculation.<br>
	 * Use {@code false} to disable tax calculation.
	 * @param applyTaxes The boolean value determining if taxes are applied.
	 */
	public void setApplyTaxes(boolean applyTaxes)
	{
		_applyTaxes = applyTaxes;
	}
	
	/**
	 * Checks if taxes should be applied to the list.<br>
	 * Returns {@code true} if taxes are enabled.<br>
	 * Returns {@code false} if taxes are disabled.
	 * @return The current tax status as a {@code boolean}.
	 */
	public boolean getApplyTaxes()
	{
		return _applyTaxes;
	}
	
	/**
	 * Sets whether enchantments are kept when using this container.<br>
	 * Use {@code true} to preserve enchantments.<br>
	 * Use {@code false} to remove them.
	 * @param maintainEnchantment The boolean value to set for enchantment maintenance.
	 */
	public void setMaintainEnchantment(boolean maintainEnchantment)
	{
		_maintainEnchantment = maintainEnchantment;
	}
	
	/**
	 * Retrieves the current usage rate of this container.<br>
	 * This value determines how often the container's effects are applied.
	 * @return The {@code double} value representing the use rate.
	 */
	public double getUseRate()
	{
		return _useRate;
	}
	
	/**
	 * Sets the usage rate for this container.<br>
	 * This value determines how often items are used.
	 * @param rate The new {@code double} value for the use rate.
	 */
	public void setUseRate(double rate)
	{
		_useRate = rate;
	}
	
	/**
	 * Checks if the enchantment should be maintained.<br>
	 * Returns {@code true} if it is enabled.<br>
	 * Returns {@code false} if it is disabled.
	 * @return The current state of the maintain enchantment flag.
	 */
	public boolean getMaintainEnchantment()
	{
		return _maintainEnchantment;
	}
	
	/**
	 * Sets whether augmented items are refused as ingredients of this container.
	 * @param noAugmented {@code true} to refuse augmented items.
	 */
	public void setNoAugmented(boolean noAugmented)
	{
		_noAugmented = noAugmented;
	}
	
	/**
	 * Checks if augmented items are refused as ingredients of this container.
	 * @return {@code true} if augmented items cannot be exchanged.
	 */
	public boolean isNoAugmented()
	{
		return _noAugmented;
	}
	
	/**
	 * Adds a specific NPC to the allowed list.<br>
	 * This method ensures that the NPC with the given ID can interact with this container.
	 * @param npcId The unique identifier of the NPC to allow.
	 */
	public void allowNpc(int npcId)
	{
		if (_npcsAllowed == null)
		{
			_npcsAllowed = new HashSet<>();
		}
		
		_npcsAllowed.add(npcId);
	}
	
	/**
	 * Checks if a specific NPC is allowed in the list.<br>
	 * This method verifies if the {@code npcId} exists within the {@code _npcsAllowed} set.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return {@code true} if the NPC is allowed, otherwise {@code false}.
	 */
	public boolean isNpcAllowed(int npcId)
	{
		return (_npcsAllowed != null) && _npcsAllowed.contains(npcId);
	}
}
