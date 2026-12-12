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
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.holders.TradeItem;

/**
 * This packet is sent to the client to add an item owned by the player to a trade window.<br>
 * It allows for the visual update of items being moved into the trading interface.
 * @author Yme
 */
public class TradeOwnAdd extends ServerPacket
{
	private final TradeItem _item;
	
	/**
	 * This constructor initializes a new {@code TradeOwnAdd} packet.<br>
	 * It stores the specific {@code TradeItem} to be sent to the client.
	 * @param item The {@code TradeItem} object to include in the packet.
	 */
	public TradeOwnAdd(TradeItem item)
	{
		_item = item;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.TRADE_OWN_ADD.writeId(this, buffer);
		buffer.writeShort(1); // items added count
		final int type1 = _item.getItem().getType1();
		buffer.writeShort(type1); // item type1
		buffer.writeInt(_item.getObjectId());
		buffer.writeInt(_item.getItem().getDisplayId());
		final long count = _item.getCount();
		buffer.writeLong(count);
		final int type2 = _item.getItem().getType2();
		buffer.writeShort(type2); // item type2
		buffer.writeShort(_item.getCustomType1());
		buffer.writeInt(_item.getItem().getBodyPart().getMask()); // rev 415 slot 0006-lr.ear 0008-neck 0030-lr.finger 0040-head 0080-?? 0100-l.hand 0200-gloves 0400-chest 0800-pants 1000-feet 2000-?? 4000-r.hand 8000-r.hand
		buffer.writeShort(_item.getEnchant()); // enchant level
		buffer.writeShort(0);
		buffer.writeShort(_item.getCustomType2());
		
		// T1
		buffer.writeShort(_item.getAttackElementType());
		buffer.writeShort(_item.getAttackElementPower());
		for (byte i = 0; i < 6; i++)
		{
			buffer.writeShort(_item.getElementDefAttr(i));
		}
		
		for (int op : _item.getEnchantOptions())
		{
			buffer.writeShort(op);
		}
	}
}
