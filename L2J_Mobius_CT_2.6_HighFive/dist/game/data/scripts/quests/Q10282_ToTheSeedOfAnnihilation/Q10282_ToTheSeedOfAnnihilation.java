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
package quests.Q10282_ToTheSeedOfAnnihilation;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * To the Seed of Destruction (10269)
 * @author Mobius
 */
public class Q10282_ToTheSeedOfAnnihilation extends Quest
{
	// NPCs
	private static final int KBALDIR = 32733;
	private static final int KLEMIS = 32734;
	
	// Item
	private static final int SOA_ORDERS = 15512;
	
	// Misc
	private static final int MIN_LEVEL = 84;
	
	public Q10282_ToTheSeedOfAnnihilation()
	{
		super(10282);
		addStartNpc(KBALDIR);
		addTalkId(KBALDIR, KLEMIS);
		registerQuestItems(SOA_ORDERS);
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
			case "32733-02.htm":
			case "32733-03.htm":
			case "32733-04.htm":
			case "32733-05.htm":
			case "32733-06.htm":
			{
				// Kbaldir keeps talking terms open only while the quest is still on offer.
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "32733-07.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, SOA_ORDERS, 1);
				return event;
			}
			case "32734-02.htm":
			{
				if (!qs.isCond(1) || !hasQuestItems(player, SOA_ORDERS))
				{
					return null;
				}
				
				giveAdena(player, 212182, true);
				addExpAndSp(player, 1148480, 99110);
				qs.exitQuest(false, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == KLEMIS)
		{
			if (qs.isCompleted())
			{
				return "32734-03.htm";
			}
			
			if (!qs.isCond(1))
			{
				return getNoQuestMsg(player);
			}
			
			// Klemis wants the orders in hand, not just the word of the man who sent them.
			return hasQuestItems(player, SOA_ORDERS) ? "32734-01.htm" : "32734-04.htm";
		}
		
		if (qs.isCompleted())
		{
			return "32733-09.htm";
		}
		
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "32733-01.htm" : "32733-00.htm";
		}
		
		return qs.isCond(1) ? "32733-08.htm" : getNoQuestMsg(player);
	}
}
