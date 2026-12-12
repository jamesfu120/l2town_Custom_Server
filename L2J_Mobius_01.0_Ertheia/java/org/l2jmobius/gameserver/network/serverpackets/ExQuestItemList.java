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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send a list of items associated with an exceptional quest.<br>
 * It allows the client to display the required items for specific quest objectives.
 * @author JIV
 */
public class ExQuestItemList extends AbstractItemPacket
{
	private final Player _player;
	private final List<Item> _items = new ArrayList<>();
	
	/**
	 * Creates a new {@code ExQuestItemList} for a specific player.<br>
	 * This constructor identifies all quest items in the player's inventory.<br>
	 * It populates the internal list with these items.
	 * @param player The {@code Player} whose inventory will be checked.
	 */
	public ExQuestItemList(Player player)
	{
		_player = player;
		for (Item item : player.getInventory().getItems())
		{
			if (item.isQuestItem())
			{
				_items.add(item);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_QUEST_ITEM_LIST.writeId(this, buffer);
		buffer.writeShort(_items.size());
		for (Item item : _items)
		{
			writeItem(item, buffer);
		}
		
		writeInventoryBlock(_player.getInventory(), buffer);
	}
}
