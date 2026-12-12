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
package quests.Q00601_WatchingEyes;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Watching Eyes (601)
 * @author Mobius
 */
public class Q00601_WatchingEyes extends Quest
{
	// NPC
	private static final int EYE_OF_ARGOS = 31683;
	
	// Item
	private static final int PROOF_OF_AVENGER = 7188;
	
	// Misc
	private static final int MIN_LEVEL = 71;
	private static final int REQUIRED_PROOFS = 100;
	
	// Monsters
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(21308, 790);
		MOBS.put(21309, 820);
		MOBS.put(21306, 850);
		MOBS.put(21310, 680);
		MOBS.put(21311, 630);
	}
	
	// Reward: item, adena, and the exclusive upper bound of a getRandom(1000) roll.
	private static final int[][] REWARD =
	{
		// @formatter:off
		{ 6699, 90000, 200 },
		{ 6698, 80000, 400 },
		{ 6700, 40000, 500 },
		{ 0, 230000, 1000 }
		// @formatter:on
	};
	
	public Q00601_WatchingEyes()
	{
		super(601, "Watching Eyes");
		addStartNpc(EYE_OF_ARGOS);
		addTalkId(EYE_OF_ARGOS);
		addKillId(MOBS.keySet());
		registerQuestItems(PROOF_OF_AVENGER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("31683-02.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!event.equals("31683-05.html") || !qs.isStarted())
		{
			return null;
		}
		
		if (getQuestItemsCount(player, PROOF_OF_AVENGER) < REQUIRED_PROOFS)
		{
			return "31683-06.html";
		}
		
		final int roll = getRandom(1000);
		for (int[] reward : REWARD)
		{
			if (roll >= reward[2])
			{
				continue;
			}
			
			if (reward[0] != 0)
			{
				giveItems(player, reward[0], 5);
				addExpAndSp(player, 120000, 10000);
			}
			
			giveAdena(player, reward[1], true);
			break;
		}
		
		qs.exitQuest(true, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "31683-01.htm" : "31683-00.htm";
		}
		
		if (qs.isStarted())
		{
			return qs.isCond(1) ? "31683-03.html" : "31683-04.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || (getRandom(1000) >= MOBS.get(npc.getId())))
		{
			return;
		}
		
		giveItems(player, PROOF_OF_AVENGER, 1);
		if (getQuestItemsCount(player, PROOF_OF_AVENGER) >= REQUIRED_PROOFS)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
