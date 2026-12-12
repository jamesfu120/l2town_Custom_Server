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
package quests.Q00636_TruthBeyond;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * The Truth Beyond the Gate (636)
 * @author Mobius
 */
public class Q00636_TruthBeyond extends Quest
{
	private static final int ELIYAH = 31329;
	private static final int FLAURON = 32010;
	private static final int ZONE = 30100;
	private static final int VISITOR_MARK = 8064;
	private static final int FADED_MARK = 8065;
	
	// Any of these means the temple has already been visited.
	private static final int[] MARKS =
	{
		8064, // Visitor's Mark
		8065, // Faded Visitor's Mark
		8067, // Pagan's Mark
	};
	
	private static final int MIN_LEVEL = 73;
	
	public Q00636_TruthBeyond()
	{
		super(636, "Truth Beyond the Gate");
		addStartNpc(ELIYAH);
		addTalkId(ELIYAH, FLAURON);
		addEnterZoneId(ZONE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("31329-04.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || hasAtLeastOneQuestItem(player, MARKS))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (event.equals("32010-02.htm"))
		{
			if (!qs.isStarted())
			{
				return null;
			}
			
			giveItems(player, VISITOR_MARK, 1);
			qs.exitQuest(true, true);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == ELIYAH)
		{
			if (hasAtLeastOneQuestItem(player, MARKS))
			{
				qs.exitQuest(true);
				return "31329-mark.htm";
			}
			
			if (qs.isCreated())
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					return "31329-02.htm";
				}
				
				qs.exitQuest(true);
				return "31329-01.htm";
			}
			
			if (qs.isStarted())
			{
				return "31329-05.htm";
			}
		}
		else if (qs.isStarted()) // Flauron only
		{
			return "32010-01.htm";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		// The quest is already over by the time the gate is crossed, so there is no state to read.
		if (!creature.isPlayer())
		{
			return;
		}
		
		final Player player = creature.asPlayer();
		if (player.destroyItemByItemId(ItemProcessType.FEE, VISITOR_MARK, 1, player, false))
		{
			player.addItem(ItemProcessType.QUEST, FADED_MARK, 1, player, true);
		}
	}
}
