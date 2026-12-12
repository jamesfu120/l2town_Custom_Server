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
package quests.Q00173_ToTheIsleOfSouls;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00172_NewHorizons.Q00172_NewHorizons;

/**
 * To the Isle of Souls (173)
 * @author malyelfik, Mobius
 */
public class Q00173_ToTheIsleOfSouls extends Quest
{
	// NPCs
	private static final int GALLADUCCI = 30097;
	private static final int GENTLER = 30094;
	
	// Items
	private static final int GALLADUCCIS_ORDER = 7563;
	private static final int MAGIC_SWORD_HILT = 7568;
	private static final int MARK_OF_TRAVELER = 7570;
	private static final int SCROLL_OF_ESCAPE_KAMAEL_VILLAGE = 9716;
	
	public Q00173_ToTheIsleOfSouls()
	{
		super(173, "To the Isle of Souls");
		addStartNpc(GALLADUCCI);
		addTalkId(GALLADUCCI, GENTLER);
		registerQuestItems(GALLADUCCIS_ORDER, MAGIC_SWORD_HILT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "galladuchi_q0173_03.htm":
			{
				st.startQuest();
				giveItems(player, GALLADUCCIS_ORDER, 1);
				break;
			}
			case "galladuchi_q0173_06.html":
			{
				if (!st.isCond(2) || !hasQuestItems(player, MAGIC_SWORD_HILT))
				{
					htmltext = null;
					break;
				}
				
				giveItems(player, SCROLL_OF_ESCAPE_KAMAEL_VILLAGE, 1);
				takeItems(player, MARK_OF_TRAVELER, 1);
				st.exitQuest(false, true);
				break;
			}
			case "gentler_q0173_02.html":
			{
				if (!st.isCond(1) || !hasQuestItems(player, GALLADUCCIS_ORDER))
				{
					htmltext = null;
					break;
				}
				
				st.setCond(2, true);
				takeItems(player, GALLADUCCIS_ORDER, -1);
				giveItems(player, MAGIC_SWORD_HILT, 1);
				break;
			}
			default:
			{
				htmltext = null;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (npc.getId() == GENTLER)
		{
			return st.isStarted() ? (st.isCond(1) ? "gentler_q0173_01.html" : "gentler_q0173_03.html") : htmltext;
		}
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				final QuestState qs = player.getQuestState(Q00172_NewHorizons.class.getSimpleName());
				htmltext = ((qs != null) && qs.isCompleted() && (player.getRace() == Race.KAMAEL) && hasQuestItems(player, MARK_OF_TRAVELER)) ? "galladuchi_q0173_01.htm" : "galladuchi_q0173_02.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = (st.isCond(1)) ? "galladuchi_q0173_04.html" : "galladuchi_q0173_05.html";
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
