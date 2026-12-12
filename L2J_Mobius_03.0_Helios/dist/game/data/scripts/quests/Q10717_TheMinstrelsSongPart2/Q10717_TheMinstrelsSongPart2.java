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
package quests.Q10717_TheMinstrelsSongPart2;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 2 (10717)
 * @author Altur
 */
public class Q10717_TheMinstrelsSongPart2 extends Quest
{
	// NPC
	private static final int LADA = 33100;
	
	// Item
	private static final int ARMS_OF_TIMINIEL_TELEPORT_SCROLL = 47054;
	
	// Misc
	private static final int MIN_LEVEL = 88;
	private static final int MAX_LEVEL = 89;
	
	public Q10717_TheMinstrelsSongPart2()
	{
		super(10717);
		addStartNpc(LADA);
		addTalkId(LADA);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, getNoQuestMsg(null));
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
			case "rada_q10717_02.htm":
			{
				// Retail serves this page on every visit while the memo state is unchanged, not only on the first one.
				if (!qs.isCreated() && !qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				if (qs.isCreated())
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "rada_q10717_03.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				htmltext = event;
				break;
			}
			case "rada_q10717_04.htm":
			{
				if (!qs.isStarted() || !qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				addExpAndSp(player, 16035654, 19242);
				giveAdena(player, 53652, true);
				giveItems(player, ARMS_OF_TIMINIEL_TELEPORT_SCROLL, 5);
				qs.exitQuest(false, true);
				htmltext = event;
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
			case State.CREATED:
			{
				htmltext = "rada_q10717_01.htm";
				break;
			}
			case State.STARTED:
			{
				// Retail gates the pages of this state on the same level band as the start condition.
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				if (qs.isCond(1))
				{
					htmltext = "rada_q10717_01.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
}
