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
package quests.Q00690_JudesRequest;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Jude's Request (690)
 * @author Mobius
 */
public class Q00690_JudesRequest extends Quest
{
	// NPCs
	private static final int JUDE = 32356;
	
	// Item
	private static final int EVIL_WEAPON = 10327;
	
	// Misc
	private static final int MIN_LEVEL = 78;
	private static final int BULK_COUNT = 200;
	private static final int SMALL_COUNT = 5;
	private static final int SMALL_REWARD_COUNT = 3;
	
	// The chance out of 1000 of the weapon dropping.
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(22398, 173); // Lesser Evil
		MONSTERS.put(22399, 246); // Greater Evil
	}
	
	// Two hundred weapons buy one of these.
	private static final int[] BULK_REWARDS =
	{
		10373,
		10374,
		10375,
		10376,
		10377,
		10378,
		10379,
		10380,
		10381
	};
	
	// Five weapons buy three of these.
	private static final int[] SMALL_REWARDS =
	{
		10397,
		10398,
		10399,
		10400,
		10401,
		10402,
		10403,
		10404,
		10405
	};
	
	public Q00690_JudesRequest()
	{
		super(690, "Jude's Request");
		addStartNpc(JUDE);
		addTalkId(JUDE);
		addKillId(MONSTERS.keySet());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32356-03.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		switch (event)
		{
			case "32356-06.htm":
			{
				return event;
			}
			case "32356-07.htm":
			{
				if (getQuestItemsCount(player, EVIL_WEAPON) < BULK_COUNT)
				{
					return "32356-07a.htm";
				}
				
				giveItems(player, getRandomEntry(BULK_REWARDS), 1);
				takeItems(player, EVIL_WEAPON, BULK_COUNT);
				playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				return event;
			}
			case "32356-09.htm":
			{
				if (getQuestItemsCount(player, EVIL_WEAPON) < SMALL_COUNT)
				{
					return "32356-09a.htm";
				}
				
				giveItems(player, getRandomEntry(SMALL_REWARDS), SMALL_REWARD_COUNT);
				takeItems(player, EVIL_WEAPON, SMALL_COUNT);
				playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				return event;
			}
			case "32356-08.htm":
			{
				takeItems(player, EVIL_WEAPON, -1);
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
			return player.getLevel() >= MIN_LEVEL ? "32356-01.htm" : "32356-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long weapons = getQuestItemsCount(player, EVIL_WEAPON);
		if (weapons >= BULK_COUNT)
		{
			return "32356-04.htm";
		}
		
		return weapons < SMALL_COUNT ? "32356-05a.htm" : "32356-05.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		if (getRandom(1000) >= MONSTERS.get(npc.getId()))
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, EVIL_WEAPON, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
