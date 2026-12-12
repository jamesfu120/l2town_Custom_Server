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
package quests.Q10269_ToTheSeedOfDestruction;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * To the Seed of Destruction (10269)
 * @author Mobius
 */
public class Q10269_ToTheSeedOfDestruction extends Quest
{
	// NPCs
	private static final int KEUCEREUS = 32548;
	private static final int ALLENOS = 32526;
	
	// Item
	private static final int INTRODUCTION = 13812;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q10269_ToTheSeedOfDestruction()
	{
		super(10269, "To the Seed of Destruction");
		addStartNpc(KEUCEREUS);
		addTalkId(KEUCEREUS, ALLENOS);
		registerQuestItems(INTRODUCTION);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		switch (event)
		{
			case "32548-02.htm":
			case "32548-03.html":
			case "32548-04.htm":
			{
				return event;
			}
			case "32548-05.html":
			{
				qs.startQuest();
				giveItems(player, INTRODUCTION, 1);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == ALLENOS)
		{
			if (qs.isCompleted())
			{
				return "32526-02.html";
			}
			
			// Allenos wants the introduction in hand before he takes anyone on.
			if (!qs.isCond(1) || !hasQuestItems(player, INTRODUCTION))
			{
				return getNoQuestMsg(player);
			}
			
			giveAdena(player, 29174, true);
			addExpAndSp(player, 176121, 17671);
			qs.exitQuest(false, true);
			return "32526-01.html";
		}
		
		if (qs.isCompleted())
		{
			return "32548-0a.html";
		}
		
		if (qs.isStarted())
		{
			return "32548-06.html";
		}
		
		return player.getLevel() < MIN_LEVEL ? "32548-00.html" : "32548-01.htm";
	}
}
