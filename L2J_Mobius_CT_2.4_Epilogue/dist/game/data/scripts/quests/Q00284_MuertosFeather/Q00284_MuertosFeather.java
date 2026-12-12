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
package quests.Q00284_MuertosFeather;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Muertos Feather (284).
 * @author xban1x, Mobius
 */
public class Q00284_MuertosFeather extends Quest
{
	// NPC
	private static final int TREVOR = 32166;
	
	// Item
	private static final int MUERTOS_FEATHER = 9748;
	
	// Monsters
	private static final Map<Integer, Double> MOB_DROP_CHANCE = new HashMap<>();
	static
	{
		MOB_DROP_CHANCE.put(22239, 0.500); // Muertos Guard
		MOB_DROP_CHANCE.put(22240, 0.533); // Muertos Scout
		MOB_DROP_CHANCE.put(22242, 0.566); // Muertos Warrior
		MOB_DROP_CHANCE.put(22243, 0.600); // Muertos Captain
		MOB_DROP_CHANCE.put(22245, 0.633); // Muertos Lieutenant
		MOB_DROP_CHANCE.put(22246, 0.633); // Muertos Commander
	}
	
	// Misc
	private static final int FEATHER_PRICE = 45;
	private static final int MIN_LEVEL = 11;
	
	public Q00284_MuertosFeather()
	{
		super(284, "Muertos Feather");
		addStartNpc(TREVOR);
		addTalkId(TREVOR);
		addKillId(MOB_DROP_CHANCE.keySet());
		registerQuestItems(MUERTOS_FEATHER);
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
			case "32166-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "32166-06.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				return event;
			}
			case "32166-08.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (!hasQuestItems(player, MUERTOS_FEATHER))
				{
					return "32166-07.html";
				}
				
				giveAdena(player, getQuestItemsCount(player, MUERTOS_FEATHER) * FEATHER_PRICE, true);
				takeItems(player, MUERTOS_FEATHER, -1);
				return event;
			}
			case "32166-09.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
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
			return (player.getLevel() >= MIN_LEVEL) ? "32166-01.htm" : "32166-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return hasQuestItems(player, MUERTOS_FEATHER) ? "32166-05.html" : "32166-04.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer once at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		giveItemRandomly(qs.getPlayer(), npc, MUERTOS_FEATHER, 1, 0, MOB_DROP_CHANCE.get(npc.getId()).doubleValue(), true);
	}
}
