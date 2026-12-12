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
package quests.Q00026_TiredOfWaiting;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Tired Of Waiting (26)
 * @author corbin12, Mobius
 */
public class Q00026_TiredOfWaiting extends Quest
{
	// NPCs
	private static final int ISAEL_SILVERSHADOW = 30655;
	private static final int KITZKA = 31045;
	
	// Items
	private static final int DELIVERY_BOX = 17281;
	
	// Rewards
	private static final int LARGE_DRAGON_BONE = 17248;
	private static final int WILL_OF_ANTHARAS = 17266;
	private static final int SEALED_BLOOD_CRYSTAL = 17267;
	
	public Q00026_TiredOfWaiting()
	{
		super(26);
		addStartNpc(ISAEL_SILVERSHADOW);
		addTalkId(ISAEL_SILVERSHADOW, KITZKA);
		registerQuestItems(DELIVERY_BOX);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "30655-02.htm":
			case "30655-03.htm":
			case "30655-05.html":
			case "30655-06.html":
			case "31045-02.html":
			case "31045-03.html":
			case "31045-05.html":
			case "31045-06.html":
			case "31045-07.html":
			case "31045-08.html":
			case "31045-09.html":
			{
				htmltext = event;
				break;
			}
			case "30655-04.html":
			{
				if (qs.isCreated())
				{
					giveItems(player, DELIVERY_BOX, 1);
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31045-04.html":
			{
				if (qs.isStarted())
				{
					takeItems(player, DELIVERY_BOX, -1);
					htmltext = event;
				}
				break;
			}
			case "31045-10.html":
			{
				if (qs.isStarted())
				{
					giveItems(player, LARGE_DRAGON_BONE, 1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "31045-11.html":
			{
				if (qs.isStarted())
				{
					giveItems(player, WILL_OF_ANTHARAS, 1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "31045-12.html":
			{
				if (qs.isStarted())
				{
					giveItems(player, SEALED_BLOOD_CRYSTAL, 1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		final int npcId = npc.getId();
		if (npcId == ISAEL_SILVERSHADOW)
		{
			if (qs.isCreated())
			{
				htmltext = (player.getLevel() >= 80) ? "30655-01.htm" : "30655-00.html";
			}
			else if (qs.isStarted())
			{
				htmltext = "30655-07.html";
			}
			else
			{
				htmltext = "30655-08.html";
			}
		}
		else if (npcId == KITZKA)
		{
			if (qs.isStarted())
			{
				htmltext = hasQuestItems(player, DELIVERY_BOX) ? "31045-01.html" : "31045-09.html";
			}
		}
		
		return htmltext;
	}
}
