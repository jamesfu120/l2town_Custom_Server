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
package quests.Q00109_InSearchOfTheNest;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * In Search of the Nest (109)
 * @author Adry_85, Mobius
 */
public class Q00109_InSearchOfTheNest extends Quest
{
	// NPCs
	private static final int PIERCE = 31553;
	private static final int SCOUTS_CORPSE = 32015;
	private static final int KAHMAN = 31554;
	
	// Items
	private static final int SCOUTS_NOTE = 14858;
	
	public Q00109_InSearchOfTheNest()
	{
		super(109, "In Search of the Nest");
		addStartNpc(PIERCE);
		addTalkId(PIERCE, SCOUTS_CORPSE, KAHMAN);
		registerQuestItems(SCOUTS_NOTE);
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
			case "merc_cap_peace_q0109_0104.htm":
			{
				qs.startQuest();
				break;
			}
			case "corpse_of_scout_q0109_0201.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				giveItems(player, SCOUTS_NOTE, 1);
				qs.setCond(2, true);
				break;
			}
			case "merc_cap_peace_q0109_0301a.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				takeItems(player, SCOUTS_NOTE, -1);
				qs.setCond(3, true);
				break;
			}
			case "merc_kahmun_q0109_0401.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				giveAdena(player, 161500, true);
				addExpAndSp(player, 701500, 50000);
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
			case PIERCE:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() < 81) ? "merc_cap_peace_q0109_0103.htm" : "merc_cap_peace_q0109_0101.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "merc_cap_peace_q0109_0105.html";
								break;
							}
							case 2:
							{
								htmltext = "merc_cap_peace_q0109_0201.html";
								break;
							}
							case 3:
							{
								htmltext = "merc_cap_peace_q0109_0303.html";
								break;
							}
						}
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
			case SCOUTS_CORPSE:
			{
				if (qs.isStarted())
				{
					if (qs.isCond(1))
					{
						htmltext = "corpse_of_scout_q0109_0101.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "corpse_of_scout_q0109_0203.html";
					}
				}
				break;
			}
			case KAHMAN:
			{
				if (qs.isStarted() && qs.isCond(3))
				{
					htmltext = "merc_kahmun_q0109_0301.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
