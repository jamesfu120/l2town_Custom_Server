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
package quests.Q00645_GhostsOfBatur;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Ghosts of Batur (645)
 * @author Mobius
 */
public class Q00645_GhostsOfBatur extends Quest
{
	// NPC
	private static final int KARUDA = 32017;
	
	// Items
	private static final int CURSED_GRAVE_GOODS = 8089; // Old item
	private static final int CURSED_BURIAL_ITEMS = 14861; // New item
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	// The chance out of 1000 of the burial item dropping.
	private static final Map<Integer, Integer> MONSTER_DROP_CHANCES = new HashMap<>();
	static
	{
		MONSTER_DROP_CHANCES.put(22703, 516); // Contaminated Morek Warrior
		MONSTER_DROP_CHANCES.put(22704, 664); // Contaminated Batur Warrior
		MONSTER_DROP_CHANCES.put(22705, 686); // Contaminated Batur Commander
	}
	
	public Q00645_GhostsOfBatur()
	{
		super(645, "Ghosts of Batur");
		addStartNpc(KARUDA);
		addTalkId(KARUDA);
		addKillId(MONSTER_DROP_CHANCES.keySet());
		registerQuestItems(CURSED_GRAVE_GOODS);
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
			case "32017-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32017-06.html":
			case "32017-08.html":
			{
				return qs.isStarted() ? event : null;
			}
			case "32017-09.html":
			{
				if (!qs.isStarted())
				{
					return null;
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
			return player.getLevel() >= MIN_LEVEL ? "32017-01.htm" : "32017-02.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Support for old quest reward.
		final long count = getQuestItemsCount(player, CURSED_GRAVE_GOODS);
		if ((count > 0) && (count < 180))
		{
			giveAdena(player, 56000 + (count * 64), false);
			addExpAndSp(player, 138000, 7997);
			qs.exitQuest(true, true);
			return "32017-07.html";
		}
		
		return hasQuestItems(player, CURSED_BURIAL_ITEMS) ? "32017-04.html" : "32017-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		if (getRandom(1000) >= MONSTER_DROP_CHANCES.get(npc.getId()))
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, CURSED_BURIAL_ITEMS, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
