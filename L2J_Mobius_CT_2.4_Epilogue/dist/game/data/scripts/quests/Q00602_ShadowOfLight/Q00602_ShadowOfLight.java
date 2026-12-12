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
package quests.Q00602_ShadowOfLight;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Shadow of Light (602)
 * @author Mobius
 */
public class Q00602_ShadowOfLight extends Quest
{
	// NPC
	private static final int EYE_OF_ARGOS = 31683;
	
	// Item
	private static final int EYE_OF_DARKNESS = 7189;
	
	// Misc
	private static final int MIN_LEVEL = 68;
	private static final int REQUIRED_EYES = 100;
	
	// Monsters
	private static final int[] MOBS =
	{
		21299,
		21304
	};
	
	// Reward: item, adena, exp, sp, and the exclusive upper bound of a getRandom(1000) roll.
	private static final int[][] REWARD =
	{
		// @formatter:off
		{ 6699, 40000, 120000, 20000, 200 },
		{ 6698, 60000, 110000, 15000, 400 },
		{ 6700, 40000, 150000, 10000, 500 },
		{ 0, 100000, 140000, 11250, 1000 }
		// @formatter:on
	};
	
	public Q00602_ShadowOfLight()
	{
		super(602, "Shadow of Light");
		addStartNpc(EYE_OF_ARGOS);
		addTalkId(EYE_OF_ARGOS);
		addKillId(MOBS);
		registerQuestItems(EYE_OF_DARKNESS);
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
		
		if (getQuestItemsCount(player, EYE_OF_DARKNESS) < REQUIRED_EYES)
		{
			return "31683-06.html";
		}
		
		final int roll = getRandom(1000);
		for (int[] reward : REWARD)
		{
			if (roll >= reward[4])
			{
				continue;
			}
			
			if (reward[0] != 0)
			{
				giveItems(player, reward[0], 3);
			}
			
			giveAdena(player, reward[1], true);
			addExpAndSp(player, reward[2], reward[3]);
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
		if (qs == null)
		{
			return;
		}
		
		if (!qs.isCond(1) || (getRandom(1000) >= ((npc.getId() == MOBS[0]) ? 560 : 800)))
		{
			return;
		}
		
		giveItems(player, EYE_OF_DARKNESS, 1);
		if (getQuestItemsCount(player, EYE_OF_DARKNESS) >= REQUIRED_EYES)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
