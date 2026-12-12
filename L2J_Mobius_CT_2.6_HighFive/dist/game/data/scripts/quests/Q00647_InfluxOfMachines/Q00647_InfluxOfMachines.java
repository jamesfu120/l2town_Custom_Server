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
package quests.Q00647_InfluxOfMachines;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Influx of Machines (647)
 * @author Mobius
 */
public class Q00647_InfluxOfMachines extends Quest
{
	// NPC
	private static final int GUTENHAGEN = 32069;
	
	// The chance out of 1000 of the fragment dropping.
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(22801, 280); // Cruel Pincer Golem
		MOBS.put(22802, 227); // Cruel Pincer Golem
		MOBS.put(22803, 286); // Cruel Pincer Golem
		MOBS.put(22804, 288); // Horrifying Jackhammer Golem
		MOBS.put(22805, 235); // Horrifying Jackhammer Golem
		MOBS.put(22806, 295); // Horrifying Jackhammer Golem
		MOBS.put(22807, 273); // Scout-type Golem No. 28
		MOBS.put(22808, 143); // Scout-type Golem No. 2
		MOBS.put(22809, 629); // Guard Golem
		MOBS.put(22810, 465); // Micro Scout Golem
		MOBS.put(22811, 849); // Great Chaos Golem
		MOBS.put(22812, 463); // Boom Golem
	}
	
	// Item
	private static final int BROKEN_GOLEM_FRAGMENT = 15521;
	private static final int[] RECIPES =
	{
		6881, // Recipe: Forgotten Blade (60%)
		6883, // Recipe: Basalt Battlehammer (60%)
		6885, // Recipe: Imperial Staff (60%)
		6887, // Recipe: Angel Slayer (60%)
		6891, // Recipe: Dragon Hunter Axe (60%)
		6893, // Recipe: Saint Spear (60%)
		6895, // Recipe: Demon Splinter (60%)
		6897, // Recipe: Heavens Divider (60%)
		6899, // Recipe: Arcana Mace (60%)
		7580, // Recipe: Draconic Bow (60%)
	};
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int FRAGMENT_COUNT = 500;
	
	public Q00647_InfluxOfMachines()
	{
		super(647);
		addStartNpc(GUTENHAGEN);
		addTalkId(GUTENHAGEN);
		addKillId(MOBS.keySet());
		registerQuestItems(BROKEN_GOLEM_FRAGMENT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32069-03.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (event.equals("32069-06.html"))
		{
			if (!qs.isStarted())
			{
				return null;
			}
			
			if (!qs.isCond(2) || (getQuestItemsCount(player, BROKEN_GOLEM_FRAGMENT) < FRAGMENT_COUNT))
			{
				return "32069-07.html";
			}
			
			giveItems(player, getRandomEntry(RECIPES), 1);
			qs.exitQuest(true, true);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "32069-01.htm" : "32069-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return qs.isCond(2) && (getQuestItemsCount(player, BROKEN_GOLEM_FRAGMENT) >= FRAGMENT_COUNT) ? "32069-05.html" : "32069-04.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		// The helper plays the middle sound itself once the last fragment lands.
		if (giveItemRandomly(qs.getPlayer(), npc, BROKEN_GOLEM_FRAGMENT, 1, FRAGMENT_COUNT, MOBS.get(npc.getId()) / 1000.0, true))
		{
			qs.setCond(2);
		}
	}
}
