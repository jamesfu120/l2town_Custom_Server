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
package quests.Q00640_TheZeroHour;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00109_InSearchOfTheNest.Q00109_InSearchOfTheNest;

/**
 * The Zero Hour (640)
 * @author Mobius
 */
public class Q00640_TheZeroHour extends Quest
{
	// NPC
	private static final int KAHMAN = 31554;
	
	// Item
	private static final int FANG_OF_STAKATO = 8085;
	
	// The chance out of 1000 of the roll landing, then how many fangs drop when it lands and when it fails.
	private static final Map<Integer, int[]> MOBS = new HashMap<>();
	static
	{
		MOBS.put(22617, new int[]
		{
			727,
			1,
			0
		}); // Spiked Stakato
		MOBS.put(22618, new int[]
		{
			750,
			1,
			0
		}); // Spiked Stakato Worker
		MOBS.put(22619, new int[]
		{
			773,
			1,
			0
		}); // Spiked Stakato Guard
		MOBS.put(22620, new int[]
		{
			77,
			2,
			1
		}); // Female Spiked Stakato
		MOBS.put(22621, new int[]
		{
			63,
			2,
			1
		}); // Male Spiked Stakato
		MOBS.put(22622, new int[]
		{
			806,
			1,
			0
		}); // Male Spiked Stakato
		MOBS.put(22623, new int[]
		{
			776,
			1,
			0
		}); // Spiked Stakato Sorcerer
		MOBS.put(22625, new int[]
		{
			235,
			2,
			1
		}); // Cannibalistic Stakato Leader
		MOBS.put(22626, new int[]
		{
			829,
			1,
			0
		}); // Cannibalistic Stakato Leader
		MOBS.put(22627, new int[]
		{
			682,
			1,
			0
		}); // Spiked Stakato Soldier
		MOBS.put(22628, new int[]
		{
			702,
			1,
			0
		}); // Spiked Stakato Drone
		MOBS.put(22629, new int[]
		{
			723,
			1,
			0
		}); // Spiked Stakato Captain
		MOBS.put(22630, new int[]
		{
			982,
			1,
			0
		}); // Spike Stakato Nurse
		MOBS.put(22631, new int[]
		{
			727,
			1,
			0
		}); // Spike Stakato Nurse
		MOBS.put(22633, new int[]
		{
			704,
			1,
			0
		}); // Spiked Stakato Shaman
	}
	
	// What each reward costs in fangs, then the item it pays and how many.
	private static final Map<String, int[]> EXCHANGES = new HashMap<>();
	static
	{
		EXCHANGES.put("1", new int[]
		{
			12,
			4042,
			1
		}); // Enria
		EXCHANGES.put("2", new int[]
		{
			6,
			4043,
			1
		}); // Asofe
		EXCHANGES.put("3", new int[]
		{
			6,
			4044,
			1
		}); // Thons
		EXCHANGES.put("4", new int[]
		{
			81,
			1887,
			10
		}); // Varnish of Purity
		EXCHANGES.put("5", new int[]
		{
			33,
			1888,
			5
		}); // Synthetic Cokes
		EXCHANGES.put("6", new int[]
		{
			30,
			1889,
			10
		}); // Compound Braid
		EXCHANGES.put("7", new int[]
		{
			150,
			5550,
			10
		}); // Durable Metal Plate
		EXCHANGES.put("8", new int[]
		{
			131,
			1890,
			10
		}); // Mithril Alloy
		EXCHANGES.put("9", new int[]
		{
			123,
			1893,
			5
		}); // Oriharukon
	}
	
	// Misc
	private static final int MIN_LEVEL = 66;
	
	public Q00640_TheZeroHour()
	{
		super(640, "The Zero Hour");
		addStartNpc(KAHMAN);
		addTalkId(KAHMAN);
		addKillId(MOBS.keySet());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("31554-02.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasFoundTheNest(player))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!qs.isCond(1))
		{
			return null;
		}
		
		final int[] exchange = EXCHANGES.get(event);
		if (exchange != null)
		{
			if (getQuestItemsCount(player, FANG_OF_STAKATO) < exchange[0])
			{
				return "31554-06.htm";
			}
			
			takeItems(player, FANG_OF_STAKATO, exchange[0]);
			giveItems(player, exchange[1], exchange[2]);
			return "31554-09.htm";
		}
		
		if (event.equals("31554-08.htm"))
		{
			qs.exitQuest(true, true);
			return event;
		}
		
		if (event.equals("31554-05.htm") || event.equals("31554-07.htm"))
		{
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
			if (player.getLevel() < MIN_LEVEL)
			{
				return "31554-00.htm";
			}
			
			return hasFoundTheNest(player) ? "31554-01.htm" : "31554-10.htm";
		}
		
		if (qs.isCond(1))
		{
			return hasQuestItems(player, FANG_OF_STAKATO) ? "31554-04.htm" : "31554-03.htm";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		// A failed roll still pays a single fang on the three mobs that can drop a pair.
		final int[] drop = MOBS.get(npc.getId());
		final int count = getRandom(1000) < drop[0] ? drop[1] : drop[2];
		if (count == 0)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, FANG_OF_STAKATO, count);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private static boolean hasFoundTheNest(Player player)
	{
		final QuestState qs = player.getQuestState(Q00109_InSearchOfTheNest.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
