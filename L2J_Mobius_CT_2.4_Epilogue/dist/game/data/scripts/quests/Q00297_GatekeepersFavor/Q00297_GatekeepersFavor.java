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
package quests.Q00297_GatekeepersFavor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Gatekeeper's Favor (297)
 * @author malyelfik, Mobius
 */
public class Q00297_GatekeepersFavor extends Quest
{
	// NPC
	private static final int WIRPHY = 30540;
	
	// Monster
	private static final int WHINSTONE_GOLEM = 20521;
	
	// Items
	private static final int STARSTONE = 1573;
	private static final int GATEKEEPER_TOKEN = 1659;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	private static final int STARSTONE_COUNT = 20;
	
	public Q00297_GatekeepersFavor()
	{
		super(297, "Gatekeeper's Favor");
		addStartNpc(WIRPHY);
		addTalkId(WIRPHY);
		addKillId(WHINSTONE_GOLEM);
		registerQuestItems(STARSTONE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equalsIgnoreCase("30540-03.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated())
		{
			return null;
		}
		
		if (player.getLevel() < MIN_LEVEL)
		{
			return "30540-01.htm";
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
			return "30540-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (qs.isCond(1))
		{
			return "30540-04.html";
		}
		
		if (!qs.isCond(2) || (getQuestItemsCount(player, STARSTONE) < STARSTONE_COUNT))
		{
			return getNoQuestMsg(player);
		}
		
		giveItems(player, GATEKEEPER_TOKEN, 2);
		qs.exitQuest(true, true);
		return "30540-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || (getQuestItemsCount(killer, STARSTONE) >= STARSTONE_COUNT))
		{
			return;
		}
		
		// Retail rolls one in two for the starstone rather than handing one over on every kill.
		if (getRandom(2) != 0)
		{
			return;
		}
		
		giveItems(killer, STARSTONE, 1);
		if (getQuestItemsCount(killer, STARSTONE) >= STARSTONE_COUNT)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
