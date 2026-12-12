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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send quest information to a {@code Player}.<br>
 * It allows game masters to view the current status of quests.<br>
 * The data includes details about {@code Quest} objects and their {@code QuestState}.
 * @author Tempy, Skache
 */
public class GmViewQuestInfo extends ServerPacket
{
	private final Player _player;
	private final List<Item> _questItems = new ArrayList<>();
	
	/**
	 * This constructor initializes the {@code GmViewQuestInfo} packet.<br>
	 * It captures the current quest data for a specific player.<br>
	 * It also collects the quest items the player is carrying.
	 * @param player The {@code Player} object whose quest information will be sent.
	 */
	public GmViewQuestInfo(Player player)
	{
		_player = player;
		for (Item item : player.getInventory().getItems())
		{
			if (item.isQuestItem())
			{
				_questItems.add(item);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.GM_VIEW_QUEST_INFO.writeId(this, buffer);
		buffer.writeString(_player.getName());
		final List<Quest> questList = _player.getAllActiveQuests();
		buffer.writeShort(questList.size()); // Quest count.
		for (Quest q : questList)
		{
			buffer.writeInt(q.getId());
			final QuestState qs = _player.getQuestState(q.getName());
			if (qs == null)
			{
				buffer.writeInt(0);
				continue;
			}
			
			buffer.writeInt(qs.getCond()); // Stage of quest progress.
		}
		
		buffer.writeShort(_questItems.size()); // Quest item count.
		for (Item item : _questItems)
		{
			final ItemTemplate template = item.getTemplate();
			buffer.writeInt(item.getObjectId());
			buffer.writeInt(template.getDisplayId());
			buffer.writeInt((int) item.getCount());
			buffer.writeInt(template.getBodyPart().getMask());
		}
	}
}
