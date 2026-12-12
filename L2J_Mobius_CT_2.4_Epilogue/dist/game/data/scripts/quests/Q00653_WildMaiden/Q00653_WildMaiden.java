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
package quests.Q00653_WildMaiden;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Wild Maiden (653)
 * @author Mobius
 */
public class Q00653_WildMaiden extends Quest
{
	// NPCs
	private static final int GALIBREDO = 30181;
	private static final int SUKI = 32013;
	
	// Item
	private static final int SOE = 736;
	
	// Misc
	private static final int MIN_LEVEL = 36;
	private static final int ADENA_REWARD = 2553;
	private static final int DESPAWN_DELAY = 3000;
	
	public Q00653_WildMaiden()
	{
		super(653, "Wild Maiden");
		addStartNpc(SUKI);
		addTalkId(GALIBREDO, SUKI);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32013-03.html"))
		{
			return qs.isCreated() ? event : null;
		}
		
		if (!event.equals("32013-04.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated())
		{
			return null;
		}
		
		if (!hasQuestItems(player, SOE))
		{
			return "32013-05.htm";
		}
		
		// Suki only listens to one adventurer, and lingers a moment before setting off.
		if (!npc.isScriptValue(0))
		{
			return "32013-06.htm";
		}
		
		npc.setScriptValue(1);
		takeItems(player, SOE, 1);
		qs.startQuest();
		startScriptTimer("DESPAWN", DESPAWN_DELAY, npc);
		return getRandom(2) == 0 ? event : "32013-04a.htm";
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("DESPAWN"))
		{
			npc.deleteMe();
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == GALIBREDO)
		{
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			giveAdena(player, ADENA_REWARD, true);
			qs.exitQuest(true, true);
			return "30181-01.html";
		}
		
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "32013-01.htm" : "32013-01a.htm";
		}
		
		return qs.isStarted() ? "32013-02.htm" : getNoQuestMsg(player);
	}
}
