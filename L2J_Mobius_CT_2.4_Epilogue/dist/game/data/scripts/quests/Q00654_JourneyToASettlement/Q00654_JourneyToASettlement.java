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
package quests.Q00654_JourneyToASettlement;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00119_LastImperialPrince.Q00119_LastImperialPrince;

/**
 * Journey to a Settlement (654)
 * @author Mobius
 */
public class Q00654_JourneyToASettlement extends Quest
{
	// NPC
	private static final int NAMELESS_SPIRIT = 31453;
	
	// Items
	private static final int ANTELOPE_SKIN = 8072;
	private static final int FRINTEZZAS_SCROLL = 8073;
	
	// Misc
	private static final int MIN_LEVEL = 74;
	
	// The chance out of 1000 of the skin dropping.
	private static final Map<Integer, Integer> MOBS_SKIN = new HashMap<>();
	static
	{
		MOBS_SKIN.put(21294, 840); // Canyon Antelope
		MOBS_SKIN.put(21295, 893); // Canyon Antelope Slave
	}
	
	public Q00654_JourneyToASettlement()
	{
		super(654, "Journey to a Settlement");
		addStartNpc(NAMELESS_SPIRIT);
		addTalkId(NAMELESS_SPIRIT);
		addKillId(MOBS_SKIN.keySet());
		registerQuestItems(ANTELOPE_SKIN);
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
			case "31453-02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasLaidThePrinceToRest(player))
				{
					return null;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				return event;
			}
			case "31453-03.html":
			{
				if (!qs.isMemoState(1))
				{
					return null;
				}
				
				qs.setMemoState(2);
				qs.setCond(2, true);
				return event;
			}
			case "31453-07.html":
			{
				if (!qs.isMemoState(2) || !hasQuestItems(player, ANTELOPE_SKIN))
				{
					return null;
				}
				
				giveItems(player, FRINTEZZAS_SCROLL, 1);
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
			return (player.getLevel() >= MIN_LEVEL) && hasLaidThePrinceToRest(player) ? "31453-01.htm" : "31453-04.htm";
		}
		
		if (qs.isMemoState(1))
		{
			qs.setMemoState(2);
			qs.setCond(2, true);
			return "31453-03.html";
		}
		
		if (qs.isMemoState(2))
		{
			return hasQuestItems(player, ANTELOPE_SKIN) ? "31453-06.html" : "31453-05.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, 2, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		if (getRandom(1000) >= MOBS_SKIN.get(npc.getId()))
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, ANTELOPE_SKIN, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.setCond(3);
	}
	
	private static boolean hasLaidThePrinceToRest(Player player)
	{
		final QuestState qs = player.getQuestState(Q00119_LastImperialPrince.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
