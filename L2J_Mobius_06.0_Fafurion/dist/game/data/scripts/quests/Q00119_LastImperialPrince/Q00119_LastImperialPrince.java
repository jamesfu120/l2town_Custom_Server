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
package quests.Q00119_LastImperialPrince;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Last Imperial Prince (119)
 * @author Adry_85, Mobius
 */
public class Q00119_LastImperialPrince extends Quest
{
	// NPCs
	private static final int NAMELESS_SPIRIT = 31453;
	private static final int DEVORIN = 32009;
	
	// Item
	private static final int ANTIQUE_BROOCH = 7262;
	
	// Misc
	private static final int MIN_LEVEL = 74;
	
	public Q00119_LastImperialPrince()
	{
		super(119);
		addStartNpc(NAMELESS_SPIRIT);
		addTalkId(NAMELESS_SPIRIT, DEVORIN);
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
			case "printessa_spirit_q0119_04.htm":
			case "printessa_spirit_q0119_05.htm":
			case "printessa_spirit_q0119_09.html":
			{
				htmltext = event;
				break;
			}
			case "printessa_spirit_q0119_06.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "printessa_spirit_q0119_10.html":
			{
				if (qs.isCond(2))
				{
					giveAdena(player, 407970, true);
					addExpAndSp(player, 1919448, 460);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "brooch":
			{
				htmltext = hasQuestItems(player, ANTIQUE_BROOCH) ? "frintessa_nurse_q0119_02.html" : "frintessa_nurse_q0119_02a.html";
				break;
			}
			case "frintessa_nurse_q0119_03.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, ANTIQUE_BROOCH))
				{
					qs.setCond(2, true);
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
				if (npc.getId() == NAMELESS_SPIRIT)
				{
					htmltext = "printessa_spirit_q0119_03.html";
				}
				break;
			}
			case State.CREATED:
			{
				htmltext = ((player.getLevel() >= MIN_LEVEL) && hasQuestItems(player, ANTIQUE_BROOCH)) ? "printessa_spirit_q0119_01.htm" : "printessa_spirit_q0119_02.html";
				break;
			}
			case State.STARTED:
			{
				final int npcId = npc.getId();
				if (npcId == NAMELESS_SPIRIT)
				{
					if (qs.isCond(1))
					{
						if (hasQuestItems(player, ANTIQUE_BROOCH))
						{
							htmltext = "printessa_spirit_q0119_07.html";
						}
						else
						{
							htmltext = "printessa_spirit_q0119_07a.html";
							qs.exitQuest(true, true);
						}
					}
					else if (qs.isCond(2))
					{
						htmltext = "printessa_spirit_q0119_08.html";
					}
				}
				else if (npcId == DEVORIN)
				{
					if (qs.isCond(1))
					{
						htmltext = "frintessa_nurse_q0119_01.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "frintessa_nurse_q0119_04.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
