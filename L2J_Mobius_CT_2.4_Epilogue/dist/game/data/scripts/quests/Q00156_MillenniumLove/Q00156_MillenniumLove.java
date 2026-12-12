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
package quests.Q00156_MillenniumLove;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Millennium Love (156)
 * @author xban1x, Mobius
 */
public class Q00156_MillenniumLove extends Quest
{
	// NPCs
	private static final int LILITH = 30368;
	private static final int BAENEDES = 30369;
	
	// Items
	private static final int LILITHS_LETTER = 1022;
	private static final int THEONS_DIARY = 1023;
	private static final int GREATER_COMP_SOULSHOUT_PACKAGE_NO_GRADE = 5250;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00156_MillenniumLove()
	{
		super(156, "Millennium Love");
		addStartNpc(LILITH);
		addTalkId(LILITH, BAENEDES);
		registerQuestItems(LILITHS_LETTER, THEONS_DIARY);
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
			case "rylith_q0307_03.html":
			case "rylith_q0307_04.html":
			{
				htmltext = event;
				break;
			}
			case "rylith_q0307_06.htm":
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					qs.startQuest();
					giveItems(player, LILITHS_LETTER, 1);
					htmltext = event;
				}
				else
				{
					htmltext = "rylith_q0307_05.htm";
				}
				break;
			}
			case "master_baenedes_q0307_03.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, LILITHS_LETTER))
				{
					takeItems(player, LILITHS_LETTER, -1);
					if (!hasQuestItems(player, THEONS_DIARY))
					{
						giveItems(player, THEONS_DIARY, 1);
					}
					
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "master_baenedes_q0307_04.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, LILITHS_LETTER))
				{
					addExpAndSp(player, 3000, 0);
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
		if (npc.getId() == BAENEDES)
		{
			if (qs.isCond(1) && hasQuestItems(player, LILITHS_LETTER))
			{
				htmltext = "master_baenedes_q0307_02.html";
			}
			else if (qs.isCond(2) && hasQuestItems(player, THEONS_DIARY))
			{
				htmltext = "master_baenedes_q0307_05.html";
			}
			
			return htmltext;
		}
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "rylith_q0307_02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1) && hasQuestItems(player, LILITHS_LETTER))
				{
					htmltext = "rylith_q0307_07.html";
				}
				else if (qs.isCond(2) && hasQuestItems(player, THEONS_DIARY))
				{
					giveItems(player, GREATER_COMP_SOULSHOUT_PACKAGE_NO_GRADE, 1);
					addExpAndSp(player, 3000, 0);
					qs.exitQuest(false, true);
					htmltext = "rylith_q0307_08.html";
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
