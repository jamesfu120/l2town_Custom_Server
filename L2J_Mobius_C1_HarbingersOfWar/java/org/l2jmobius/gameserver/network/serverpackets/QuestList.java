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
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to provide a list of available quests.<br>
 * It contains information regarding the current quest status for the player.
 * @author Mobius
 */
public class QuestList extends ServerPacket
{
	final Player _player;
	
	/**
	 * Creates a new {@code QuestList} for a specific player.<br>
	 * This method initializes the active quests and one-time quest masks.<br>
	 * It filters all quest states belonging to the provided {@code Player}.
	 * @param player The {@code Player} whose quest data will be loaded.
	 */
	public QuestList(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		final List<Quest> quests = _player.getAllActiveQuests();
		ServerPackets.QUEST_LIST.writeId(this, buffer);
		buffer.writeShort(quests.size());
		for (Quest quest : quests)
		{
			buffer.writeInt(quest.getId());
			final QuestState questState = _player.getQuestState(quest.getName());
			if (questState == null)
			{
				buffer.writeInt(0);
				continue;
			}
			
			final int states = questState.getInt("__compltdStateFlags");
			if (states > 0)
			{
				buffer.writeInt(states);
			}
			else
			{
				buffer.writeInt(questState.getCond());
			}
		}
		
		final Collection<Item> questItems = _player.getInventory().getQuestItems();
		buffer.writeShort(questItems.size());
		for (Item item : questItems)
		{
			buffer.writeInt(item.getObjectId());
			buffer.writeInt(item.getId());
			buffer.writeInt(item.getCount());
			buffer.writeInt(item.getTemplate().getBodyPart().getMask());
		}
	}
}
