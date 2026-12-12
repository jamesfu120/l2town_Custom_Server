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
import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client when a player chooses an item from their inventory to apply an attribute.<br>
 * It contains the necessary data for {@code ExChooseInventoryAttributeItem} to identify the selected item and its associated attributes.
 * @author Kerberos
 */
public class ExChooseInventoryAttributeItem extends ServerPacket
{
	private final int _itemId;
	private final byte _atribute;
	private final int _level;
	
	/**
	 * Creates a new {@code ExChooseInventoryAttributeItem} packet.<br>
	 * This constructor extracts the display ID from the provided {@code Item}.
	 * @param item The {@code Item} object used to set the internal ID.
	 */
	public ExChooseInventoryAttributeItem(Item item)
	{
		_itemId = item.getDisplayId();
		_atribute = Elementals.getItemElement(_itemId);
		if (_atribute == Elementals.NONE)
		{
			throw new IllegalArgumentException("Undefined Atribute item: " + item);
		}
		
		_level = Elementals.getMaxElementLevel(_itemId);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CHOOSE_INVENTORY_ATTRIBUTE_ITEM.writeId(this, buffer);
		buffer.writeInt(_itemId);
		
		// The structure must currently be 0x01 for the stone/crystal attribute type.
		buffer.writeInt(_atribute == Elementals.FIRE); // Fire
		buffer.writeInt(_atribute == Elementals.WATER); // Water
		buffer.writeInt(_atribute == Elementals.WIND); // Wind
		buffer.writeInt(_atribute == Elementals.EARTH); // Earth
		buffer.writeInt(_atribute == Elementals.HOLY); // Holy
		buffer.writeInt(_atribute == Elementals.DARK); // Unholy
		buffer.writeInt(_level); // Item max attribute level
	}
}
