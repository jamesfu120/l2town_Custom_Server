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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to a {@code Player} when a Game Master views the warehouse withdrawal list.<br>
 * It contains a collection of {@code Item} instances that are currently being processed for withdrawal.
 */
public class GMViewWarehouseWithdrawList extends AbstractItemPacket
{
	private final Collection<Item> _items;
	private final String _playerName;
	private final int _money;
	
	/**
	 * Creates a packet to show the warehouse withdrawal list for a specific player.<br>
	 * This method retrieves all items and currency from the {@code Player} warehouse.
	 * @param player The {@code Player} whose warehouse data will be included in the packet.
	 */
	public GMViewWarehouseWithdrawList(Player player)
	{
		_items = player.getWarehouse().getItems();
		_playerName = player.getName();
		_money = player.getWarehouse().getAdena();
	}
	
	/**
	 * This constructor creates a packet to show warehouse withdrawal details.<br>
	 * It retrieves the items and money from the {@code Clan} warehouse.<br>
	 * The leader's name is used as the player name for this view.
	 * @param clan The {@code Clan} object containing the warehouse data.
	 */
	public GMViewWarehouseWithdrawList(Clan clan)
	{
		_playerName = clan.getLeaderName();
		_items = clan.getWarehouse().getItems();
		_money = clan.getWarehouse().getAdena();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.GM_VIEW_WAREHOUSE_WITHDRAW_LIST.writeId(this, buffer);
		buffer.writeString(_playerName);
		buffer.writeInt(_money);
		buffer.writeShort(_items.size());
		
		for (Item item : _items)
		{
			buffer.writeShort(item.getTemplate().getType1());
			buffer.writeInt(item.getObjectId());
			buffer.writeInt(item.getId());
			buffer.writeInt(item.getCount());
			buffer.writeShort(item.getTemplate().getType2());
			buffer.writeShort(item.getCustomType1());
			
			if (item.isEquipable())
			{
				buffer.writeInt(item.getTemplate().getBodyPart().getMask());
				buffer.writeShort(item.getEnchantLevel());
				
				if (item.isWeapon())
				{
					final Weapon weapon = (Weapon) item.getTemplate();
					buffer.writeShort(weapon.getSoulShotCount());
					buffer.writeShort(weapon.getSpiritShotCount());
					
					if (item.isAugmented())
					{
						final int augmentationId = item.getAugmentation().getAugmentationId();
						buffer.writeInt(0x0000FFFF & augmentationId);
						buffer.writeInt(augmentationId >> 16);
					}
					else
					{
						buffer.writeInt(0);
						buffer.writeInt(0);
					}
				}
				else
				{
					buffer.writeShort(0);
					buffer.writeShort(0);
					buffer.writeInt(0);
					buffer.writeInt(0);
				}
			}
			
			buffer.writeInt(0);
		}
	}
}
