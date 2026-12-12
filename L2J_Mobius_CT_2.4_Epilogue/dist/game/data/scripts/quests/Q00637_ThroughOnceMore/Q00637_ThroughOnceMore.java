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
package quests.Q00637_ThroughOnceMore;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Through the Gate Once More (637)
 * @author Mobius
 */
public class Q00637_ThroughOnceMore extends Quest
{
	private static final int FLAURON = 32010;
	
	// The chance out of 100 of the heart dropping.
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(21565, 84); // Bone Animator
		MOBS.put(21566, 92); // Skull Animator
		MOBS.put(21567, 100); // Bone Slayer
	}
	private static final int VISITOR_MARK = 8064;
	private static final int FADED_MARK = 8065;
	private static final int NECRO_HEART = 8066;
	private static final int SCROLL_OF_ESCAPE_PAGAN_TEMPLE = 8273;
	private static final int MARK = 8067;
	
	private static final int MIN_LEVEL = 73;
	private static final int REQUIRED_HEART_COUNT = 10;
	
	public Q00637_ThroughOnceMore()
	{
		super(637, "Through the Gate Once More");
		addStartNpc(FLAURON);
		addTalkId(FLAURON);
		addKillId(MOBS.keySet());
		registerQuestItems(NECRO_HEART);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32010-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, FADED_MARK) || hasQuestItems(player, MARK))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32010-10.htm":
			{
				qs.exitQuest(true);
				return event;
			}
			case "32010-06.htm":
			case "32010-07.htm":
			case "32010-08.htm":
			case "32010-09.htm":
			{
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			if (hasQuestItems(player, MARK))
			{
				return "32010-0.htm";
			}
			
			if (hasQuestItems(player, FADED_MARK))
			{
				return (player.getLevel() >= MIN_LEVEL) ? "32010-02.htm" : "32010-01b.htm";
			}
			
			if (hasQuestItems(player, VISITOR_MARK))
			{
				return "32010-01a.htm";
			}
			
			return "32010-01.htm";
		}
		
		if (qs.isStarted())
		{
			if (!qs.isCond(2) || (getQuestItemsCount(player, NECRO_HEART) < REQUIRED_HEART_COUNT))
			{
				return "32010-04.htm";
			}
			
			takeItems(player, NECRO_HEART, REQUIRED_HEART_COUNT);
			takeItems(player, FADED_MARK, 1);
			giveItems(player, MARK, 1);
			giveItems(player, SCROLL_OF_ESCAPE_PAGAN_TEMPLE, 10);
			qs.exitQuest(true, true);
			return "32010-05.htm";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final long count = getQuestItemsCount(player, NECRO_HEART);
		if ((count >= REQUIRED_HEART_COUNT) || (getRandom(100) >= MOBS.get(npc.getId())))
		{
			return;
		}
		
		giveItems(player, NECRO_HEART, 1);
		if ((count + 1) < REQUIRED_HEART_COUNT)
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			return;
		}
		
		qs.setCond(2, true);
	}
}
