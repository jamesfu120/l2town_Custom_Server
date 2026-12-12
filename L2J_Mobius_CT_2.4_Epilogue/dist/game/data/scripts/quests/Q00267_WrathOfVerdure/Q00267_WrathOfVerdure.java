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
package quests.Q00267_WrathOfVerdure;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Wrath of Verdure (267)
 * @author xban1x, Mobius
 */
public class Q00267_WrathOfVerdure extends Quest
{
	// NPC
	private static final int TREANT_BREMEC = 31853;
	
	// Item
	private static final int GOBLIN_CLUB = 1335;
	
	// Monster
	private static final int GOBLIN_RAIDER = 20325;
	
	// Reward
	private static final int SILVERY_LEAF = 1340;
	
	// Misc
	private static final int MIN_LEVEL = 4;
	
	public Q00267_WrathOfVerdure()
	{
		super(267, "Wrath of Verdure");
		addStartNpc(TREANT_BREMEC);
		addTalkId(TREANT_BREMEC);
		addKillId(GOBLIN_RAIDER);
		registerQuestItems(GOBLIN_CLUB);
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
			case "31853-04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ELF) && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "31853-07.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					return event;
				}
				break;
			}
			case "31853-08.html":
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
			if (player.getRace() != Race.ELF)
			{
				return "31853-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "31853-03.htm" : "31853-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long count = getQuestItemsCount(player, GOBLIN_CLUB);
		if (count == 0)
		{
			return "31853-05.html";
		}
		
		rewardItems(player, SILVERY_LEAF, count);
		if (count >= 10)
		{
			giveAdena(player, 600, true);
		}
		
		takeItems(player, GOBLIN_CLUB, -1);
		return "31853-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail gives the club to the killer alone, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || (getRandom(10) >= 5))
		{
			return;
		}
		
		giveItems(killer, GOBLIN_CLUB, 1);
		playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
