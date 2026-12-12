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
package quests.Q10726_TheMinstrelsSongPart5;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 5 (10726)
 * @author Altur
 */
public class Q10726_TheMinstrelsSongPart5 extends Quest
{
	// NPCs
	private static final int TULESIR = 33958;
	private static final int AGENT_GEORGIO = 33515;
	
	// Items
	private static final int MINSTREL_TELEPORT_SCROLL = 39557;
	private static final int STEEL_DOOR_GUILD_COIN = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 96;
	
	public Q10726_TheMinstrelsSongPart5()
	{
		super(10726);
		addStartNpc(TULESIR);
		addTalkId(TULESIR, AGENT_GEORGIO);
		registerQuestItems(MINSTREL_TELEPORT_SCROLL);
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
			case "troubadour_borematue_q10726_02.htm":
			{
				// Retail serves this page on every visit while the memo state is 11, not only on the first one.
				final boolean wasCreated = qs.isCreated();
				if (!wasCreated && !qs.isCond(1))
				{
					break;
				}
				
				final int level = player.getLevel();
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				if (wasCreated)
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "troubadour_borematue_q10726_03.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				final int level = player.getLevel();
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "ssq25_agent_dusk_q10726_02.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				// Retail only checks the minimum level on this reply.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				htmltext = event;
				break;
			}
			case "ssq25_agent_dusk_q10726_03.htm":
			{
				// Retail also gates the reward on the one-time quest flag, and isCond alone stays true once the quest is completed.
				if (!qs.isStarted() || !qs.isCond(2))
				{
					break;
				}
				
				final int level = player.getLevel();
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				// This block was extracted from a later chronicle pack (fafurion).
				// That block pays 66942396 exp, 63816 sp, 60810 adena and 5x item 47060.
				// Item 47060 does not exist anywhere in this branch's item data.
				// This branch's own client quest dump lists a different reward for the same quest id.
				// It lists 28428750 exp, 6822 sp and 30x Steel Door Guild Coin, with no adena or scroll.
				// This branch's own client rules, so that is what is granted here.
				addExpAndSp(player, 28428750, 6822);
				giveItems(player, STEEL_DOOR_GUILD_COIN, 30);
				takeItems(player, MINSTREL_TELEPORT_SCROLL, -1);
				qs.exitQuest(false, true);
				htmltext = event;
				break;
			}
			default:
			{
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
				if (npc.getId() == TULESIR)
				{
					htmltext = "troubadour_borematue_q10726_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail gates the three pages of this state on the same level band as the start condition.
				final int level = player.getLevel();
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					break;
				}
				
				if (npc.getId() == TULESIR)
				{
					htmltext = qs.isCond(1) ? "troubadour_borematue_q10726_01.htm" : "troubadour_borematue_q10726_04.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "ssq25_agent_dusk_q10726_01.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
}
