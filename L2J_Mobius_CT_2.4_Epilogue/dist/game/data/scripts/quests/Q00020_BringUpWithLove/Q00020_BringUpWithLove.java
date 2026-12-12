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
package quests.Q00020_BringUpWithLove;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Bring Up With Love (20)
 * @author Mobius
 */
public class Q00020_BringUpWithLove extends Quest
{
	// NPC
	private static final int TUNATUN = 31537;
	
	// Items
	private static final int INNOCENCE_JEWEL_OLD = 7185;
	private static final int WATER_CRYSTAL = 9553;
	private static final int BEAST_HANDLERS_WHIP = 15473;
	private static final int INNOCENCE_JEWEL = 15533;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00020_BringUpWithLove()
	{
		super(20, "Bring Up With Love");
		addStartNpc(TUNATUN);
		addTalkId(TUNATUN);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "31537-03.htm":
			case "31537-06.htm":
			case "31537-07.htm":
			case "31537-08.htm":
			case "31537-09.htm":
			case "31537-10.htm":
			case "31537-11.htm":
			case "31537-12.htm":
			case "31537-13.htm":
			{
				htmltext = event;
				break;
			}
			case "31537-04.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					if (hasQuestItems(player, BEAST_HANDLERS_WHIP))
					{
						htmltext = "31537-05.htm";
					}
					else
					{
						giveItems(player, BEAST_HANDLERS_WHIP, 1);
						htmltext = event;
					}
				}
				break;
			}
			case "31537-14.html":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31537-17.html":
			{
				if (qs.isStarted() && (hasQuestItems(player, INNOCENCE_JEWEL) || hasQuestItems(player, INNOCENCE_JEWEL_OLD)))
				{
					giveItems(player, WATER_CRYSTAL, 1);
					takeItems(player, INNOCENCE_JEWEL, -1);
					takeItems(player, INNOCENCE_JEWEL_OLD, -1);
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
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			case State.CREATED:
			{
				htmltext = player.getLevel() >= MIN_LEVEL ? "31537-01.htm" : "31537-02.html";
				break;
			}
			case State.STARTED:
			{
				htmltext = (hasQuestItems(player, INNOCENCE_JEWEL) || hasQuestItems(player, INNOCENCE_JEWEL_OLD)) ? "31537-16.html" : "31537-15.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	public static void checkJewelOfInnocence(Player player)
	{
		final QuestState qs = player.getQuestState(Q00020_BringUpWithLove.class.getSimpleName());
		if ((qs != null) && qs.isCond(1) && !hasQuestItems(player, INNOCENCE_JEWEL) && !hasQuestItems(player, INNOCENCE_JEWEL_OLD) && (getRandom(100) < 5))
		{
			giveItems(player, INNOCENCE_JEWEL, 1);
			qs.setCond(2, true);
		}
	}
}
