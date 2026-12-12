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
package quests.Q00110_ToThePrimevalIsle;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * To the Primeval Isle (110)
 * @author Adry_85, Mobius, Altur
 */
public class Q00110_ToThePrimevalIsle extends Quest
{
	// NPCs
	private static final int ANTON = 31338;
	private static final int MARQUEZ = 32113;
	
	// Item
	private static final int ANCIENT_BOOK = 8777;
	
	public Q00110_ToThePrimevalIsle()
	{
		super(110, "To the Primeval Isle");
		addStartNpc(ANTON);
		addTalkId(ANTON, MARQUEZ);
		registerQuestItems(ANCIENT_BOOK);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "scroll_seller_anton_q0110_03.htm":
			case "scroll_seller_anton_q0110_04.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				break;
			}
			case "scroll_seller_anton_q0110_05.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				giveItems(player, ANCIENT_BOOK, 1);
				qs.startQuest();
				break;
			}
			case "marquez_q0110_03.html":
			case "marquez_q0110_04.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				break;
			}
			case "marquez_q0110_05.html":
			case "marquez_q0110_06.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				giveAdena(player, 191678, true);
				addExpAndSp(player, 251602, 25245);
				qs.exitQuest(false, true);
				break;
			}
			default:
			{
				return null;
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case ANTON:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() < 75) ? "scroll_seller_anton_q0110_02.htm" : "scroll_seller_anton_q0110_01.htm";
						break;
					}
					case State.STARTED:
					{
						htmltext = "scroll_seller_anton_q0110_07.html";
						break;
					}
					case State.COMPLETED:
					{
						htmltext = getAlreadyCompletedMsg(player);
						break;
					}
				}
				break;
			}
			case MARQUEZ:
			{
				if (qs.isCond(1))
				{
					htmltext = "marquez_q0110_01.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
