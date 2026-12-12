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
package quests.Q00265_BondsOfSlavery;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Bonds of Slavery (265)
 * @author Mobius
 */
public class Q00265_BondsOfSlavery extends Quest
{
	// NPC
	private static final int KRISTIN = 30357;
	
	// Monsters
	private static final int IMP = 20004;
	private static final int IMP_ELDER = 20005;
	
	// Item
	private static final int SHACKLE = 1368;
	
	// Misc
	private static final int MIN_LEVEL = 5;
	
	public Q00265_BondsOfSlavery()
	{
		super(265, "Chains of Slavery");
		registerQuestItems(SHACKLE);
		addStartNpc(KRISTIN);
		addTalkId(KRISTIN);
		addKillId(IMP, IMP_ELDER);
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
			case "30357-07.htm":
			{
				return event;
			}
			case "30357-03.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.DARK_ELF) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30357-06.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
			default:
			{
				return null;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (player.getRace() != Race.DARK_ELF)
			{
				htmltext = "30357-00.htm";
			}
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "30357-01.htm";
			}
			else
			{
				htmltext = "30357-02.htm";
			}
		}
		else if (qs.isStarted())
		{
			final int shackles = getQuestItemsCount(player, SHACKLE);
			if (shackles == 0)
			{
				htmltext = "30357-04.htm";
			}
			else
			{
				htmltext = "30357-05.htm";
				takeItems(player, SHACKLE, -1);
				giveAdena(player, 13 * shackles, true);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || (getRandom(10) >= (npc.getId() == IMP ? 5 : 6)))
		{
			return;
		}
		
		giveItems(killer, SHACKLE, 1);
		playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
