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
package quests.Q00461_RumbleInTheBase;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00252_ItSmellsDelicious.Q00252_ItSmellsDelicious;

/**
 * Rumble in the Base (461)
 * @author malyelfik, Mobius
 */
public class Q00461_RumbleInTheBase extends Quest
{
	// NPC
	private static final int STAN = 30200;
	
	// Items
	private static final int SHINY_SALMON = 15503;
	private static final int SHOES_STRING_OF_SEL_MAHUM = 16382;
	
	// Mobs
	private static final int SEL_MAHUM_COOKER = 18908;
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(22780, 581);
		MONSTERS.put(22781, 772);
		MONSTERS.put(22782, 581);
		MONSTERS.put(22783, 563);
		MONSTERS.put(22784, 581);
		MONSTERS.put(22785, 271);
		MONSTERS.put(SEL_MAHUM_COOKER, 782);
	}
	
	public Q00461_RumbleInTheBase()
	{
		super(461);
		addStartNpc(STAN);
		addTalkId(STAN);
		addSpawnId(MONSTERS.keySet());
		addKillId(MONSTERS.keySet());
		registerQuestItems(SHINY_SALMON, SHOES_STRING_OF_SEL_MAHUM);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		if (event.equalsIgnoreCase("30200-05.htm"))
		{
			qs.startQuest();
			htmltext = event;
		}
		else if (event.equalsIgnoreCase("30200-04.htm"))
		{
			htmltext = event;
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		final QuestState prev = player.getQuestState(Q00252_ItSmellsDelicious.class.getSimpleName());
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = ((player.getLevel() >= 82) && (prev != null) && prev.isCompleted()) ? "30200-01.htm" : "30200-02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "30200-06.html";
				}
				else
				{
					addExpAndSp(player, 224784, 342528);
					qs.exitQuest(QuestFinishType.DAILY, true);
					htmltext = "30200-07.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = "30200-03.htm";
				}
				else
				{
					qs.setState(State.CREATED);
					htmltext = ((player.getLevel() >= 82) && (prev != null) && (prev.getState() == State.COMPLETED)) ? "30200-01.htm" : "30200-02.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		// Retail marks about one recruit in eighteen when it spawns, and only a marked one carries a shoes string.
		if ((npc.getId() != SEL_MAHUM_COOKER) && (getRandom(18) < 1))
		{
			npc.setScriptValue(1);
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		QuestState qs = null;
		if (getRandom(1000) >= MONSTERS.get(npc.getId()))
		{
			return;
		}
		
		if (npc.getId() == SEL_MAHUM_COOKER)
		{
			qs = getQuestState(player, false);
			if ((qs != null) && qs.isCond(1) && (getQuestItemsCount(player, SHINY_SALMON) < 5))
			{
				giveItems(player, SHINY_SALMON, 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				if ((getQuestItemsCount(player, SHINY_SALMON) >= 5) && (getQuestItemsCount(player, SHOES_STRING_OF_SEL_MAHUM) >= 10))
				{
					qs.setCond(2, true);
				}
			}
		}
		else if (npc.isScriptValue(1))
		{
			final Player member = getRandomPartyMember(player, 1);
			if (member == null)
			{
				return;
			}
			
			qs = getQuestState(member, false);
			if (getQuestItemsCount(member, SHOES_STRING_OF_SEL_MAHUM) < 10)
			{
				giveItems(member, SHOES_STRING_OF_SEL_MAHUM, 1);
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				if ((getQuestItemsCount(member, SHINY_SALMON) >= 5) && (getQuestItemsCount(member, SHOES_STRING_OF_SEL_MAHUM) >= 10))
				{
					qs.setCond(2, true);
				}
			}
		}
	}
}
