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
package quests.Q00192_SevenSignsSeriesOfDoubt;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.enums.Movie;

/**
 * Seven Signs, Series of Doubt (192)
 * @author Adry_85, Mobius
 */
public class Q00192_SevenSignsSeriesOfDoubt extends Quest
{
	// NPCs
	private static final int HOLLINT = 30191;
	private static final int HECTOR = 30197;
	private static final int STAN = 30200;
	private static final int CROOP = 30676;
	private static final int UNIDENTIFIED_BODY = 32568;
	
	// Items
	private static final int CROOPS_INTRODUCTION = 13813;
	private static final int JACOBS_NECKLACE = 13814;
	private static final int CROOPS_LETTER = 13815;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	
	public Q00192_SevenSignsSeriesOfDoubt()
	{
		super(192);
		addStartNpc(CROOP, UNIDENTIFIED_BODY);
		addTalkId(CROOP, STAN, UNIDENTIFIED_BODY, HECTOR, HOLLINT);
		registerQuestItems(CROOPS_INTRODUCTION, JACOBS_NECKLACE, CROOPS_LETTER);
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
			case "warehouse_chief_croop_q0192_04.htm":
			{
				htmltext = event;
				break;
			}
			case "warehouse_chief_croop_q0192_05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "video":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					playMovie(player, Movie.SSQ_SUSPICIOUS_DEATHS);
					startScriptTimer("back", 32000, npc, player);
					return "";
				}
				break;
			}
			case "warehouse_chief_croop_q0192_11.html":
			case "warehouse_chief_croop_q0192_12.html":
			case "warehouse_chief_croop_q0192_13.html":
			case "warehouse_chief_croop_q0192_14.html":
			{
				if (qs.isCond(6) && hasQuestItems(player, JACOBS_NECKLACE))
				{
					htmltext = event;
				}
				break;
			}
			case "warehouse_chief_croop_q0192_15.html":
			{
				if (qs.isCond(6) && hasQuestItems(player, JACOBS_NECKLACE))
				{
					giveItems(player, CROOPS_LETTER, 1);
					takeItems(player, JACOBS_NECKLACE, -1);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "stan_q0192_02.html":
			case "stan_q0192_03.html":
			{
				if (qs.isCond(4))
				{
					htmltext = event;
				}
				break;
			}
			case "stan_q0192_04.html":
			{
				if (qs.isCond(4))
				{
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "contractor_jacob_q0192_02.html":
			{
				if (qs.isCond(5))
				{
					giveItems(player, JACOBS_NECKLACE, 1);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "heiac_q0192_02.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, CROOPS_INTRODUCTION))
				{
					htmltext = event;
				}
				break;
			}
			case "heiac_q0192_03.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, CROOPS_INTRODUCTION))
				{
					takeItems(player, CROOPS_INTRODUCTION, -1);
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "hollin_q0192_02.html":
			{
				if (qs.isCond(7) && hasQuestItems(player, CROOPS_LETTER))
				{
					htmltext = event;
				}
				break;
			}
			case "reward":
			{
				if (qs.isCond(7) && hasQuestItems(player, CROOPS_LETTER))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, 52518015, 5817677);
						qs.exitQuest(false, true);
						htmltext = "hollin_q0192_03.html";
					}
					else
					{
						htmltext = "level_check.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (getQuestState(player, false) == null)
		{
			return;
		}
		
		if (event.equals("back"))
		{
			player.teleToLocation(81654, 54851, -1513);
		}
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
				if (npc.getId() == CROOP)
				{
					htmltext = "warehouse_chief_croop_q0192_02.html";
				}
				else if (npc.getId() == UNIDENTIFIED_BODY)
				{
					htmltext = "contractor_jacob_q0192_04.html";
				}
				break;
			}
			case State.CREATED:
			{
				if (npc.getId() == CROOP)
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "warehouse_chief_croop_q0192_01.htm" : "warehouse_chief_croop_q0192_03.html";
				}
				else if (npc.getId() == UNIDENTIFIED_BODY)
				{
					htmltext = "contractor_jacob_q0192_04.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case CROOP:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "warehouse_chief_croop_q0192_16.html";
								break;
							}
							case 2:
							{
								giveItems(player, CROOPS_INTRODUCTION, 1);
								qs.setCond(3, true);
								htmltext = "warehouse_chief_croop_q0192_07.html";
								break;
							}
							case 3:
							case 4:
							case 5:
							{
								htmltext = "warehouse_chief_croop_q0192_09.html";
								break;
							}
							case 6:
							{
								if (hasQuestItems(player, JACOBS_NECKLACE))
								{
									htmltext = "warehouse_chief_croop_q0192_10.html";
								}
								break;
							}
						}
						break;
					}
					case HECTOR:
					{
						if (qs.isCond(3))
						{
							if (hasQuestItems(player, CROOPS_INTRODUCTION))
							{
								htmltext = "heiac_q0192_01.html";
							}
						}
						else if (qs.getCond() > 3)
						{
							htmltext = "heiac_q0192_04.html";
						}
						break;
					}
					case STAN:
					{
						if (qs.isCond(4))
						{
							htmltext = "stan_q0192_01.html";
						}
						else if (qs.getCond() > 4)
						{
							htmltext = "stan_q0192_05.html";
						}
						break;
					}
					case UNIDENTIFIED_BODY:
					{
						if (qs.isCond(5))
						{
							htmltext = "contractor_jacob_q0192_01.html";
						}
						else if (qs.getCond() < 5)
						{
							htmltext = "contractor_jacob_q0192_03.html";
						}
						break;
					}
					case HOLLINT:
					{
						if (qs.isCond(7) && hasQuestItems(player, CROOPS_LETTER))
						{
							htmltext = "hollin_q0192_01.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
