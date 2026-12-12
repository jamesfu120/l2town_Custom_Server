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
package quests.Q00240_ImTheOnlyOneYouCanTrust;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * I'm the Only One You Can Trust (240)
 * @author malyelfik, Mobius
 */
public class Q00240_ImTheOnlyOneYouCanTrust extends Quest
{
	// NPC
	private static final int KINTAIJIN = 32640;
	
	// Monster id to stakato fang chance, per 1000 kills.
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(22617, 804);
		MOBS.put(22618, 804);
		MOBS.put(22619, 804);
		MOBS.put(22620, 830);
		MOBS.put(22621, 785);
		MOBS.put(22622, 170);
		MOBS.put(22623, 776);
		MOBS.put(22624, 785);
		MOBS.put(22625, 845);
		MOBS.put(22626, 170);
		MOBS.put(22627, 806);
		MOBS.put(22628, 806);
		MOBS.put(22629, 806);
		MOBS.put(22630, 796);
		MOBS.put(22631, 98);
		MOBS.put(22632, 899);
		MOBS.put(22633, 796);
	}
	
	// Item
	private static final int STAKATO_FANG = 14879;
	
	// Misc
	private static final int FANG_COUNT = 25;
	private static final int MIN_LEVEL = 81;
	
	public Q00240_ImTheOnlyOneYouCanTrust()
	{
		super(240, "I'm the Only One You Can Trust");
		addStartNpc(KINTAIJIN);
		addTalkId(KINTAIJIN);
		addKillId(MOBS.keySet());
		registerQuestItems(STAKATO_FANG);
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
			case "kintaijin_q0240_09.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "kintaijin_q0240_08.htm":
			case "kintaijin_q0240_04.htm":
			case "kintaijin_q0240_05.html":
			case "kintaijin_q0240_06.html":
			case "kintaijin_q0240_07.html":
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
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "kintaijin_q0240_01.htm" : "kintaijin_q0240_02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = hasQuestItems(player, STAKATO_FANG) ? "kintaijin_q0240_11.html" : "kintaijin_q0240_10.html";
				}
				else if (qs.isCond(2) && (getQuestItemsCount(player, STAKATO_FANG) >= FANG_COUNT))
				{
					giveAdena(player, 147200, true);
					takeItems(player, STAKATO_FANG, -1);
					addExpAndSp(player, 589542, 36800);
					qs.exitQuest(false, true);
					htmltext = "kintaijin_q0240_12.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "kintaijin_q0240_03.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(player, 1);
		if (partyMember == null)
		{
			return;
		}
		
		if (getRandom(1000) >= MOBS.get(npc.getId()).intValue())
		{
			return;
		}
		
		giveItems(partyMember, STAKATO_FANG, 1);
		if (getQuestItemsCount(partyMember, STAKATO_FANG) >= FANG_COUNT)
		{
			getQuestState(partyMember, false).setCond(2, true);
		}
		else
		{
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
