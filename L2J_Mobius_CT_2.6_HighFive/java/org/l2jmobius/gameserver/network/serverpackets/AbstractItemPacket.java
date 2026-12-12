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
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.holders.ItemInfo;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.network.holders.TradeItem;

/**
 * This class serves as a base for all network packets related to items.<br>
 * It provides common functionality for handling {@code ItemListType} data.<br>
 * Subclasses should extend this to implement specific item-related communications.
 * @author UnAfraid
 */
public abstract class AbstractItemPacket extends ServerPacket
{
	/**
	 * Writes the data of a {@code TradeItem} into the provided {@code WriteBuffer}.<br>
	 * This method converts the item to an {@code ItemInfo} object before writing.
	 * @param item The {@code TradeItem} to be written.
	 * @param buffer The {@code WriteBuffer} where the data will be stored.
	 */
	protected void writeItem(TradeItem item, WriteBuffer buffer)
	{
		writeItem(new ItemInfo(item), buffer);
	}
	
	/**
	 * Writes the data of an {@code Item} into the provided {@code WriteBuffer}.<br>
	 * This method converts the {@code Item} into an {@code ItemInfo} object before writing.
	 * @param item The {@code Item} instance to be written.
	 * @param buffer The {@code WriteBuffer} where the data will be stored.
	 */
	protected void writeItem(Item item, WriteBuffer buffer)
	{
		writeItem(new ItemInfo(item), buffer);
	}
	
	/**
	 * Writes the data of a {@code TradeItem} into the provided {@code WriteBuffer}.<br>
	 * This method serializes item details like type, ID, count, and enchant level.<br>
	 * It also calls {@code writeItemElementalAndEnchant} to include extra properties.
	 * @param item The {@code TradeItem} object containing the data to be written.
	 * @param buffer The {@code WriteBuffer} used to store the serialized data.
	 */
	protected void writeTradeItem(TradeItem item, WriteBuffer buffer)
	{
		buffer.writeShort(item.getItem().getType1());
		buffer.writeInt(item.getObjectId()); // ObjectId
		buffer.writeInt(item.getItem().getDisplayId()); // ItemId
		buffer.writeLong(item.getCount()); // Quantity
		buffer.writeShort(item.getItem().getType2()); // Item Type 2 : 00-weapon, 01-shield/armor, 02-ring/earring/necklace, 03-questitem, 04-adena, 05-item
		buffer.writeShort(item.getCustomType1()); // Filler (always 0)
		buffer.writeInt(item.getItem().getBodyPart().getMask()); // Slot : 0006-lr.ear, 0008-neck, 0030-lr.finger, 0040-head, 0100-l.hand, 0200-gloves, 0400-chest, 0800-pants, 1000-feet, 4000-r.hand, 8000-r.hand
		buffer.writeShort(item.getEnchant()); // Enchant level (pet level shown in control item).
		buffer.writeShort(0); // Equipped : 00-No, 01-yes
		buffer.writeShort(item.getCustomType2());
		writeItemElementalAndEnchant(new ItemInfo(item), buffer);
	}
	
	/**
	 * Writes the data of an {@code ItemInfo} object into a {@code WriteBuffer}.<br>
	 * This method handles basic item properties and conditional attributes.
	 * @param item The {@code ItemInfo} object containing the item data to write.
	 * @param buffer The {@code WriteBuffer} used to store the serialized data.
	 */
	protected void writeItem(ItemInfo item, WriteBuffer buffer)
	{
		final ItemTemplate template = item.getItem();
		buffer.writeInt(item.getObjectId()); // ObjectId
		buffer.writeInt(template.getDisplayId()); // ItemId
		buffer.writeInt(item.getLocation()); // T1
		buffer.writeLong(item.getCount()); // Quantity
		buffer.writeShort(template.getType2()); // Item Type 2 : 00-weapon, 01-shield/armor, 02-ring/earring/necklace, 03-questitem, 04-adena, 05-item
		buffer.writeShort(item.getCustomType1()); // Filler (always 0)
		buffer.writeShort(item.getEquipped()); // Equipped : 00-No, 01-yes
		buffer.writeInt(template.getBodyPart().getMask()); // Slot : 0006-lr.ear, 0008-neck, 0030-lr.finger, 0040-head, 0100-l.hand, 0200-gloves, 0400-chest, 0800-pants, 1000-feet, 4000-r.hand, 8000-r.hand
		buffer.writeShort(item.getEnchant()); // Enchant level (pet level shown in control item).
		buffer.writeShort(item.getCustomType2()); // Pet name exists or not shown in control item.
		buffer.writeInt(item.getAugmentationBonus());
		buffer.writeInt(item.getMana());
		buffer.writeInt(item.getTime());
		writeItemElementalAndEnchant(item, buffer);
	}
	
	/**
	 * Writes the elemental and enchantment data for an item to the buffer.<br>
	 * This method calls {@code writeItemElemental} and {@code writeItemEnchantEffect}.
	 * @param item The {@code ItemInfo} object containing the item details.
	 * @param buffer The {@code WriteBuffer} used to store the serialized data.
	 */
	protected void writeItemElementalAndEnchant(ItemInfo item, WriteBuffer buffer)
	{
		buffer.writeShort(item.getAttackElementType());
		buffer.writeShort(item.getAttackElementPower());
		for (byte i = 0; i < 6; i++)
		{
			buffer.writeShort(item.getElementDefAttr(i));
		}
		
		// Enchant Effects
		for (int op : item.getEnchantOptions())
		{
			buffer.writeShort(op);
		}
	}
	
	/**
	 * Writes the inventory block data to the provided buffer.<br>
	 * This method checks if the {@code PlayerInventory} contains any blocked items.<br>
	 * It writes the count, client ID, and item IDs into the {@code WriteBuffer}.
	 * @param inventory The {@code PlayerInventory} containing the items to write.
	 * @param buffer The {@code WriteBuffer} used to store the packet data.
	 */
	protected void writeInventoryBlock(PlayerInventory inventory, WriteBuffer buffer)
	{
		if (inventory.hasInventoryBlock())
		{
			buffer.writeShort(inventory.getBlockItems().length);
			buffer.writeByte(inventory.getBlockMode());
			for (int i : inventory.getBlockItems())
			{
				buffer.writeInt(i);
			}
		}
		else
		{
			buffer.writeShort(0);
		}
	}
}
