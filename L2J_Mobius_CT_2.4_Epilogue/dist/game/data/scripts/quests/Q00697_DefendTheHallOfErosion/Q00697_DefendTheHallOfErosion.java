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
package quests.Q00697_DefendTheHallOfErosion;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Defend the Hall of Erosion (697)
 * @author Mobius
 */
public class Q00697_DefendTheHallOfErosion extends Quest
{
	// NPC
	private static final int TEPIOS = 32603;
	
	// Item
	private static final int VESPER_STONE = 14052;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	private static final int DEFENCE_STAGE = 5;
	
	public Q00697_DefendTheHallOfErosion()
	{
		super(697, "Defend the Hall of Erosion");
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
		
		// Tepios only sends anyone in while the seed is being defended.
		if (SeedOfInfinityManager.getCurrentStage() != DEFENCE_STAGE)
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
		
		// Two reward bands, the smaller one a shade more likely.
		giveItems(player, VESPER_STONE, (getRandom(1000) < 542 ? 14 : 18) + getRandom(5));
		qs.exitQuest(true, true);
		return "32603-05.html";
	}
}
