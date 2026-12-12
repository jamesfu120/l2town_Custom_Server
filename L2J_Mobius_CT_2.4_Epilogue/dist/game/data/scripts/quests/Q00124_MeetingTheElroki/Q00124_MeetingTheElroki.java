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
package quests.Q00124_MeetingTheElroki;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Meeting the Elroki (124)
 * @author Adry_85, Mobius, Altur
 */
public class Q00124_MeetingTheElroki extends Quest
{
	// NPCs
	private static final int MARQUEZ = 32113;
	private static final int MUSHIKA = 32114;
	private static final int ASAMAH = 32115;
	private static final int KARAKAWEI = 32117;
	private static final int MANTARASA = 32118;
	
	// Item
	private static final int MANTARASA_EGG = 8778;
	
	public Q00124_MeetingTheElroki()
	{
		super(124, "Meeting the Elroki");
		addStartNpc(MARQUEZ);
		addTalkId(MARQUEZ, MUSHIKA, ASAMAH, KARAKAWEI, MANTARASA);
		registerQuestItems(MANTARASA_EGG);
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
			case "32113-02.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				break;
			}
			case "32113-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < 75))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "32113-04.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2, true);
				break;
			}
			case "32114-04.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3, true);
				break;
			}
			case "32115-03.html":
			case "32115-04.html":
			case "32115-05.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				break;
			}
			case "32115-06.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				qs.setCond(4, true);
				break;
			}
			case "32117-03.html":
			case "32117-04.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				break;
			}
			case "32117-05.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				qs.setCond(5, true);
				break;
			}
			case "32118-04.html":
			{
				if (!qs.isCond(5))
				{
					return null;
				}
				
				giveItems(player, MANTARASA_EGG, 1);
				qs.setCond(6, true);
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
			case MARQUEZ:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() < 75) ? "32113-01a.htm" : "32113-01.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "32113-05.html";
								break;
							}
							case 2:
							{
								htmltext = "32113-06.html";
								break;
							}
							case 3:
							case 4:
							case 5:
							{
								htmltext = "32113-07.html";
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
			case MUSHIKA:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "32114-01.html";
							break;
						}
						case 2:
						{
							htmltext = "32114-02.html";
							break;
						}
						default:
						{
							htmltext = "32114-03.html";
							break;
						}
					}
					break;
				}
				break;
			}
			case ASAMAH:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						{
							htmltext = "32115-01.html";
							break;
						}
						case 3:
						{
							htmltext = "32115-02.html";
							break;
						}
						case 4:
						{
							htmltext = "32115-07.html";
							break;
						}
						case 5:
						{
							htmltext = "32115-08.html";
							break;
						}
						case 6:
						{
							if (hasQuestItems(player, MANTARASA_EGG))
							{
								htmltext = "32115-09.html";
								giveAdena(player, 100013, true);
								addExpAndSp(player, 301922, 30294);
								qs.exitQuest(false, true);
							}
							break;
						}
					}
				}
				break;
			}
			case KARAKAWEI:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						{
							htmltext = "32117-01.html";
							break;
						}
						case 4:
						{
							htmltext = "32117-02.html";
							break;
						}
						case 5:
						{
							htmltext = "32117-07.html";
							break;
						}
						case 6:
						{
							htmltext = "32117-06.html";
							break;
						}
					}
				}
				break;
			}
			case MANTARASA:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						{
							htmltext = "32118-01.html";
							break;
						}
						case 5:
						{
							htmltext = "32118-03.html";
							break;
						}
						case 6:
						{
							htmltext = "32118-02.html";
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
