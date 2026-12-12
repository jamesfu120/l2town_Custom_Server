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

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.mechanics.multisell.Entry;
import org.l2jmobius.gameserver.mechanics.multisell.Ingredient;
import org.l2jmobius.gameserver.mechanics.multisell.ListContainer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send a list of items from a multisell NPC to the client.<br>
 * It contains information about the available items and their respective quantities.
 * @author Mobius
 */
public class MultiSellList extends ServerPacket
{
	private final int _listId;
	private final List<Entry> _entries;
	private final int _size;
	
	/**
	 * Creates a new {@code MultiSellList} from a {@code ListContainer}.<br>
	 * This constructor initializes the internal list ID and entries.
	 * @param list The {@code ListContainer} used to populate this packet.
	 */
	public MultiSellList(ListContainer list)
	{
		_listId = list.getListId();
		_entries = list.getEntries();
		_size = _entries.size();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.MULTI_SELL_LIST.writeId(this, buffer);
		buffer.writeInt(_listId);
		buffer.writeInt(_size);
		for (int i = 0; i < _size; i++)
		{
			final Entry entry = _entries.get(i);
			buffer.writeInt(entry.getEntryId());
			final Ingredient prod = entry.getProducts().get(0); // C1 has only one product.
			final ItemTemplate prodTemplate = prod.getTemplate();
			if (prodTemplate != null)
			{
				buffer.writeInt(prodTemplate.getDisplayId());
				buffer.writeInt(prodTemplate.getBodyPart().getMask());
				buffer.writeInt(prodTemplate.getType2());
			}
			else
			{
				buffer.writeInt(prod.getItemId());
				buffer.writeInt(0);
				buffer.writeInt(65535);
			}
			buffer.writeInt(prod.getItemCount());
			
			final List<Ingredient> ingredients = entry.getIngredients();
			buffer.writeInt(ingredients.size());
			for (Ingredient ing : ingredients)
			{
				final ItemTemplate ingTemplate = ing.getTemplate();
				buffer.writeInt(ingTemplate != null ? ingTemplate.getDisplayId() : ing.getItemId());
				buffer.writeInt(ingTemplate != null ? ingTemplate.getType2() : 65535);
				buffer.writeInt(ing.getItemCount());
			}
		}
	}
}
