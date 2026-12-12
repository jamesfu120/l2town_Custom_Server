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
package org.l2jmobius.gameserver.mechanics.siege;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a ward object used in territory wars.<br>
 * This class handles the logic for placing and interacting with wards to claim or defend areas.<br>
 * It manages the lifecycle of the ward entity within the {@code TerritoryWarManager}.
 */
public class TerritoryWard
{
	protected Player _player = null;
	public int playerId = 0;
	private Item _item = null;
	private Npc _npc = null;
	
	private Location _location;
	private Location _oldLocation;
	
	private final int _itemId;
	private int _ownerCastleId;
	
	private final int _territoryId;
	
	/**
	 * Creates a new instance of a {@code TerritoryWard}.<br>
	 * This constructor initializes the ward with its location and owner details.
	 * @param territoryId The unique identifier for the territory.
	 * @param x The X coordinate of the ward's location.
	 * @param y The Y coordinate of the ward's location.
	 * @param z The Z coordinate of the ward's location.
	 * @param heading The rotation angle of the ward.
	 * @param itemId The item ID associated with this ward.
	 * @param castleId The ID of the castle that owns the territory.
	 * @param npc The {@code Npc} object representing the ward entity.
	 */
	public TerritoryWard(int territoryId, int x, int y, int z, int heading, int itemId, int castleId, Npc npc)
	{
		_territoryId = territoryId;
		_location = new Location(x, y, z, heading);
		_itemId = itemId;
		_ownerCastleId = castleId;
		_npc = npc;
	}
	
	/**
	 * Retrieves the unique identifier for this territory.<br>
	 * This value is assigned when the {@code TerritoryWard} is created.
	 * @return The {@code int} ID of the territory.
	 */
	public int getTerritoryId()
	{
		return _territoryId;
	}
	
	/**
	 * Retrieves the unique identifier of the castle that owns this territory.<br>
	 * This value is stored in the {@code _ownerCastleId} field.
	 * @return The {@code int} ID of the owner castle.
	 */
	public int getOwnerCastleId()
	{
		return _ownerCastleId;
	}
	
	/**
	 * Updates the ID of the castle that owns this territory.<br>
	 * This method sets the internal {@code _ownerCastleId} field.
	 * @param newOwner The new unique identifier for the owner castle.
	 */
	public void setOwnerCastleId(int newOwner)
	{
		_ownerCastleId = newOwner;
	}
	
	/**
	 * Retrieves the {@code Npc} associated with this territory ward.<br>
	 * Returns the current {@code Npc} instance.
	 * @return the {@code Npc} object.
	 */
	public Npc getNpc()
	{
		return _npc;
	}
	
	/**
	 * Sets the {@code Npc} associated with this territory ward.<br>
	 * This method updates the internal {@code _npc} field.
	 * @param npc The {@code Npc} object to assign.
	 */
	public void setNpc(Npc npc)
	{
		_npc = npc;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this ward.<br>
	 * Returns {@code null} if no player is currently assigned.
	 * @return The {@code Player} object or {@code null}.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Re-spawns the ward in the world.<br>
	 * This method drops the item if a {@code Player} is currently holding it.<br>
	 * It creates a new {@code Npc} at the previous location using {@code TerritoryWarManager}.
	 */
	public synchronized void spawnBack()
	{
		if (_player != null)
		{
			dropIt();
		}
		
		// Init the dropped WardInstance and add it in the world as a visible object at the position where last Pc got it.
		_npc = TerritoryWarManager.getInstance().spawnNPC(36491 + _territoryId, _oldLocation);
	}
	
	/**
	 * Spawns the ward instance into the game world.<br>
	 * This method creates a visible {@code Npc} at the current location.<br>
	 * It also drops the item if a {@code Player} is currently associated with it.
	 */
	public synchronized void spawnMe()
	{
		if (_player != null)
		{
			dropIt();
		}
		
		// Init the dropped WardInstance and add it in the world as a visible object at the position where Pc was last.
		_npc = TerritoryWarManager.getInstance().spawnNPC(36491 + _territoryId, _location);
	}
	
	/**
	 * Removes this ward from the game world.<br>
	 * It drops the associated {@code Item} if a {@code Player} is linked.<br>
	 * It deletes the associated {@code Npc} if it still exists.
	 */
	public synchronized void unSpawnMe()
	{
		if (_player != null)
		{
			dropIt();
		}
		
		if ((_npc != null) && !_npc.isDecayed())
		{
			_npc.deleteMe();
		}
	}
	
	/**
	 * Activates the territory ward for a specific player.<br>
	 * Checks if the player meets all requirements to equip the item.<br>
	 * Updates the player inventory and grants territory points.
	 * @param player The {@code Player} attempting to activate the ward.
	 * @param item The {@code Item} being used for activation.
	 * @return {@code true} if activation was successful, otherwise {@code false}.
	 */
	public boolean activate(Player player, Item item)
	{
		if (player.isMounted())
		{
			player.sendPacket(SystemMessageId.YOU_DO_NOT_MEET_THE_REQUIRED_CONDITION_TO_EQUIP_THAT_ITEM);
			player.destroyItem(ItemProcessType.DESTROY, item, null, true);
			spawnMe();
			return false;
		}
		else if (TerritoryWarManager.getInstance().getRegisteredTerritoryId(player) == 0)
		{
			player.sendMessage("Non participants can't pickup Territory Wards!");
			player.destroyItem(ItemProcessType.DESTROY, item, null, true);
			spawnMe();
			return false;
		}
		
		// Player holding it data.
		_player = player;
		playerId = _player.getObjectId();
		_oldLocation = new Location(_npc.getX(), _npc.getY(), _npc.getZ(), _npc.getHeading());
		_npc = null;
		
		// Equip with the weapon.
		if (item == null)
		{
			_item = ItemManager.createItem(ItemProcessType.PICKUP, _itemId, 1, null, null);
		}
		else
		{
			_item = item;
		}
		
		_player.getInventory().equipItem(_item);
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EQUIPPED_YOUR_S1);
		sm.addItemName(_item);
		_player.sendPacket(sm);
		
		// Refresh inventory
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addItem(_item);
		_player.sendInventoryUpdate(iu);
		
		// Refresh player stats
		_player.broadcastUserInfo();
		_player.setCombatFlagEquipped(true);
		_player.sendPacket(SystemMessageId.YOU_VE_ACQUIRED_THE_WARD_MOVE_QUICKLY_TO_YOUR_FORCES_OUTPOST);
		TerritoryWarManager.getInstance().giveTWPoint(player, _territoryId, 5);
		return true;
	}
	
	/**
	 * This method handles the logic for dropping a territory ward.<br>
	 * It resets the {@code Player} stats and removes the associated item from their inventory.<br>
	 * The internal references to the player and item are then cleared.
	 */
	public void dropIt()
	{
		// Reset player stats
		_player.setCombatFlagEquipped(false);
		final BodyPart bodyPart = BodyPart.fromItem(_item);
		_player.getInventory().unEquipItemInBodySlot(bodyPart);
		_player.destroyItem(ItemProcessType.DESTROY, _item, null, true);
		_item = null;
		_player.broadcastUserInfo();
		_location = new Location(_player.getX(), _player.getY(), _player.getZ(), _player.getHeading());
		_player = null;
		playerId = 0;
	}
}
