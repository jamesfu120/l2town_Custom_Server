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

import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.PremiumItemList;
import org.l2jmobius.gameserver.entity.item.holders.PremiumItem;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to retrieve a list of premium items.<br>
 * It allows the game client to display available premium content to the player.
 * @author Gnacik
 */
public class ExGetPremiumItemList extends ServerPacket
{
	private final Player _player;
	
	/**
	 * This constructor initializes the packet for a specific player.<br>
	 * It retrieves the premium item list from the {@code Player} object.
	 * @param player The {@code Player} who is requesting their premium items.
	 */
	public ExGetPremiumItemList(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_GET_PREMIUM_ITEM_LIST.writeId(this, buffer);
		final PremiumItemList premiumItemList = _player.getPremiumItemList();
		buffer.writeInt(premiumItemList.getItems().size());
		for (Entry<Integer, PremiumItem> entry : premiumItemList.getItems().entrySet())
		{
			final PremiumItem item = entry.getValue();
			buffer.writeInt(entry.getKey());
			buffer.writeInt(_player.getObjectId());
			buffer.writeInt(item.getItemId());
			buffer.writeLong(item.getCount());
			buffer.writeInt(0); // ?
			buffer.writeString(item.getSender());
		}
	}
}
