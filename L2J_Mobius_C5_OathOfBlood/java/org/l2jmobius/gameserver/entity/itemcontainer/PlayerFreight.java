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
package org.l2jmobius.gameserver.entity.itemcontainer;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.zone.type.TownZone;
import org.l2jmobius.gameserver.managers.TownManager;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * Represents the freight container associated with a {@code Player}.<br>
 * This class manages items stored in the player's cargo space.<br>
 * It extends {@code ItemContainer} to provide specific functionality for player-owned goods.
 */
public class PlayerFreight extends ItemContainer
{
	private final Player _owner;
	private final int _ownerId;
	private int _sendingLocation;
	
	/**
	 * Creates a new {@code PlayerFreight} instance.<br>
	 * This constructor initializes the freight with a specific owner ID.<br>
	 * It also calls the {@code restore()} method to load existing data.
	 * @param objectId The unique identifier of the player who owns this freight.
	 */
	public PlayerFreight(int objectId)
	{
		_owner = null;
		_ownerId = objectId;
		restore();
	}
	
	/**
	 * Creates a new {@code PlayerFreight} instance for a specific player.<br>
	 * This constructor sets the owner and their unique object ID.
	 * @param owner The {@code Player} who owns this freight container.
	 */
	public PlayerFreight(Player owner)
	{
		_owner = owner;
		_ownerId = owner.getObjectId();
	}
	
	/**
	 * Retrieves the unique identifier of the owner.<br>
	 * This ID belongs to the {@code Player} who owns this freight.
	 * @return The {@code int} ID of the owner.
	 */
	@Override
	public int getOwnerId()
	{
		return _ownerId;
	}
	
	/**
	 * Retrieves the {@code Player} who owns this freight.<br>
	 * This method returns the owner associated with the container.
	 * @return the {@code Player} owner of this freight.
	 */
	@Override
	public Player getOwner()
	{
		return _owner;
	}
	
	/**
	 * Returns the default location for this freight container.<br>
	 * This method always returns the {@code ItemLocation.FREIGHT} value.
	 * @return the base {@code ItemLocation} of the freight.
	 */
	@Override
	public ItemLocation getBaseLocation()
	{
		return ItemLocation.FREIGHT;
	}
	
	/**
	 * Returns the display name of this freight container.<br>
	 * The value returned is always {@code "Freight"}.
	 * @return The name of the freight.
	 */
	@Override
	public String getName()
	{
		return "Freight";
	}
	
	/**
	 * Checks if adding more items will exceed the maximum allowed capacity.<br>
	 * It compares the current size plus the new {@code slots} against a configuration limit.
	 * @param slots The number of additional slots to check.
	 * @return {@code true} if the total fits within the limit, otherwise {@code false}.
	 */
	@Override
	public boolean validateCapacity(long slots)
	{
		return (getSize() + slots) <= (_owner == null ? PlayerConfig.ALT_FREIGHT_SLOTS : PlayerConfig.ALT_FREIGHT_SLOTS + (int) _owner.getStat().getValue(Stat.FREIGHT_LIM, 0));
	}
	
	/**
	 * Recalculates the total weight of all items in this container.<br>
	 * This method updates the internal weight value based on current contents.
	 */
	@Override
	public void refreshWeight()
	{
	}
	
	/**
	 * While packages are sent, stackable packages only merge with packages waiting at the same warehouse.
	 * @param location the freight location of the sending warehouse, see {@code getFreightLocation(Npc)}
	 */
	public void setSendingLocation(int location)
	{
		_sendingLocation = location;
	}
	
	@Override
	public Item getItemByItemId(int itemId)
	{
		if (_sendingLocation == 0)
		{
			return super.getItemByItemId(itemId);
		}
		
		for (Item item : _items)
		{
			if ((item.getId() == itemId) && (item.getLocationSlot() == _sendingLocation))
			{
				return item;
			}
		}
		
		return null;
	}
	
	/**
	 * Checks whether any package of this freight can be collected at the given warehouse location.
	 * @param location the freight location of the warehouse, see {@code getFreightLocation(Npc)}
	 * @return {@code true} if at least one package waits at that warehouse
	 */
	public boolean hasPackagesAt(int location)
	{
		for (Item item : _items)
		{
			if (isCollectableAt(item, location))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Packages are collected at the warehouse they were sent from: the town of the warehouse keeper, or the keeper itself outside towns.
	 * @param npc the warehouse keeper
	 * @return the town id, the npc id outside towns, or 0 when unknown
	 */
	public static int getFreightLocation(Npc npc)
	{
		if (npc == null)
		{
			return 0;
		}
		
		final TownZone town = TownManager.getTown(npc.getX(), npc.getY(), npc.getZ());
		return town != null ? town.getTownId() : npc.getId();
	}
	
	/**
	 * Packages sent before towns were recorded, and lookups without a known warehouse, are collectable anywhere.
	 * @param item the freight package
	 * @param location the freight location of the warehouse
	 * @return {@code true} if the package can be collected at that warehouse
	 */
	public static boolean isCollectableAt(Item item, int location)
	{
		final int itemLocation = item.getLocationSlot();
		return (location == 0) || (itemLocation == 0) || (itemLocation == location);
	}
}
