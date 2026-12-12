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
package quests.Q00698_BlockTheLordsEscape;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Block the Lord's Escape (698)
 * @author Mobius
 */
public class Q00698_BlockTheLordsEscape extends Quest
{
	// NPC
	private static final int TEPIOS = 32603;
	
	// Item
	private static final int VESPER_STONE = 14052;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	private static final int RESURRECTION_STAGE = 6;
	
	public Q00698_BlockTheLordsEscape()
	{
		super(698, "Block the Lord's Escape");
		addStartNpc(TEPIOS);
		addTalkId(TEPIOS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		final boolean briefing = event.equals("32603-02.html");
		if (!briefing && !event.equals("32603-03.html"))
		{
			return null;
		}
		
		// Ekimus is only worth blocking while he is being resurrected.
		if (SeedOfInfinityManager.getCurrentStage() != RESURRECTION_STAGE)
		{
			return "32603-00a.html";
		}
		
		if (briefing)
		{
			return event;
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "32603-01.htm" : "32603-00.html";
		}
		
		if (!qs.isStarted() || !qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		if (qs.getInt("defenceDone") == 0)
		{
			return "32603-04.html";
		}
		
		// Half the runs pay off a narrow band and half off a wide one, plus a small flat roll.
		giveItems(player, VESPER_STONE, 8 + getRandom(getRandom(2) == 0 ? 5 : 19) + getRandom(4));
		qs.exitQuest(true, true);
		return "32603-05.html";
	}
}
