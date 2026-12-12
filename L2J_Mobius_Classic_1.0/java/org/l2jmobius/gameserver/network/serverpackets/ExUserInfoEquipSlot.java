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
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.enums.InventorySlot;

/**
 * This packet is used to send information about a specific equipment slot to the client.<br>
 * It allows the game server to update the visual state of an item in a player's inventory.<br>
 * The packet contains data related to the {@code InventorySlot} being updated.
 * @author Sdw
 */
public class ExUserInfoEquipSlot extends AbstractComponentPacket<InventorySlot>
{
	private final Player _player;
	private final byte[] _masks =
	{
		(byte) 0x00,
		(byte) 0x00,
		(byte) 0x00,
		(byte) 0x00,
		(byte) 0x00
	};
	
	/**
	 * Creates a new {@code ExUserInfoEquipSlot} packet for a specific player.<br>
	 * This constructor automatically includes all equipment slots in the update.
	 * @param player The {@code Player} object associated with this packet.
	 */
	public ExUserInfoEquipSlot(Player player)
	{
		this(player, true);
	}
	
	/**
	 * Creates a new {@code ExUserInfoEquipSlot} packet for a specific player.<br>
	 * This constructor determines which inventory slots are included in the packet.<br>
	 * If {@code addAll} is {@code true}, it includes all available {@code InventorySlot} types.
	 * @param player The {@code Player} object associated with this packet.
	 * @param addAll Set to {@code true} to include every inventory slot, or {@code false} for default behavior.
	 */
	public ExUserInfoEquipSlot(Player player, boolean addAll)
	{
		_player = player;
		if (addAll)
		{
			addComponentType(InventorySlot.values());
		}
	}
	
	/**
	 * Retrieves the bitmask array for this packet.<br>
	 * This array defines which fields are included in the data.
	 * @return a {@code byte[]} containing the masks.
	 */
	@Override
	protected byte[] getMasks()
	{
		return _masks;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_USER_INFO_EQUIP_SLOT.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		buffer.writeShort(InventorySlot.values().length);
		buffer.writeBytes(_masks);
		final PlayerInventory inventory = _player.getInventory();
		for (InventorySlot slot : InventorySlot.values())
		{
			if (containsMask(slot))
			{
				final AugmentationInstance augment = inventory.getPaperdollAugmentation(slot.getSlot());
				buffer.writeShort(18); // 2 + 4 * 4
				buffer.writeInt(inventory.getPaperdollObjectId(slot.getSlot()));
				buffer.writeInt(inventory.getPaperdollItemId(slot.getSlot()));
				buffer.writeInt(augment != null ? augment.getOption1Id() : 0);
				
				// Mobius: Maybe use 2x writeH?
				// buffer.writeInt(augment != null ? augment.getOption2Id() : 0);
				buffer.writeInt(inventory.getPaperdollItemVisualId(slot.getSlot()));
			}
		}
	}
}
