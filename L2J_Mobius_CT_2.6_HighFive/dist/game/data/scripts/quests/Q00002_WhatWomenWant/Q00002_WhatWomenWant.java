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
package quests.Q00002_WhatWomenWant;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * What Women Want (2)
 * @author malyelfik, Mobius
 */
public class Q00002_WhatWomenWant extends Quest
{
	// NPCs
	private static final int ARUJIEN = 30223;
	private static final int MIRABEL = 30146;
	private static final int HERBIEL = 30150;
	private static final int GREENIS = 30157;
	
	// Items
	private static final int ARUJIENS_LETTER1 = 1092;
	private static final int ARUJIENS_LETTER2 = 1093;
	private static final int ARUJIENS_LETTER3 = 1094;
	private static final int POETRY_BOOK = 689;
	private static final int GREENIS_LETTER = 693;
	private static final int EARRING = 113;
	
	// Misc
	private static final int MIN_LEVEL = 2;
	private static final int GUIDE_MISSION = 41;
	
	public Q00002_WhatWomenWant()
	{
		super(2);
		addStartNpc(ARUJIEN);
		addTalkId(ARUJIEN, MIRABEL, HERBIEL, GREENIS);
		registerQuestItems(ARUJIENS_LETTER1, ARUJIENS_LETTER2, ARUJIENS_LETTER3, POETRY_BOOK, GREENIS_LETTER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30223-04.htm":
			{
				if (!qs.isCreated())
				{
					htmltext = null;
					break;
				}
				
				qs.startQuest();
				giveItems(player, ARUJIENS_LETTER1, 1);
				break;
			}
			case "30223-08.html":
			{
				if (!qs.isCond(3))
				{
					htmltext = null;
					break;
				}
				
				takeItems(player, ARUJIENS_LETTER3, -1);
				giveItems(player, POETRY_BOOK, 1);
				qs.setCond(4, true);
				break;
			}
			case "30223-09.html":
			{
				if (!qs.isCond(3))
				{
					htmltext = null;
					break;
				}
				
				giveAdena(player, 450, true);
				rewardNewbieGuide(player);
				addExpAndSp(player, 4254, 335);
				giveAdena(player, 1850, true);
				qs.exitQuest(false, true);
				break;
			}
			case "30223-03.html":
			{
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
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case ARUJIEN:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						final Race race = player.getRace();
						htmltext = ((race != Race.ELF) && (race != Race.HUMAN)) ? "30223-00.htm" : (player.getLevel() >= MIN_LEVEL) ? "30223-02.htm" : "30223-01.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30223-05.html";
								break;
							}
							case 2:
							{
								htmltext = "30223-06.html";
								break;
							}
							case 3:
							{
								htmltext = "30223-07.html";
								break;
							}
							case 4:
							{
								htmltext = "30223-11.html";
								break;
							}
							case 5:
							{
								rewardNewbieGuide(player);
								giveItems(player, EARRING, 1);
								addExpAndSp(player, 4254, 335);
								giveAdena(player, 1850, true);
								qs.exitQuest(false, true);
								htmltext = "30223-10.html";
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
			case MIRABEL:
			{
				if (qs.isStarted())
				{
					if (qs.isCond(1))
					{
						qs.setCond(2, true);
						takeItems(player, ARUJIENS_LETTER1, -1);
						giveItems(player, ARUJIENS_LETTER2, 1);
						htmltext = "30146-01.html";
					}
					else
					{
						htmltext = "30146-02.html";
					}
				}
				break;
			}
			case HERBIEL:
			{
				if (qs.isStarted() && (qs.getCond() > 1))
				{
					if (qs.isCond(2))
					{
						qs.setCond(3, true);
						takeItems(player, ARUJIENS_LETTER2, -1);
						giveItems(player, ARUJIENS_LETTER3, 1);
						htmltext = "30150-01.html";
					}
					else
					{
						htmltext = "30150-02.html";
					}
				}
				break;
			}
			case GREENIS:
			{
				if (qs.isStarted())
				{
					if (qs.isCond(4))
					{
						qs.setCond(5, true);
						takeItems(player, POETRY_BOOK, -1);
						giveItems(player, GREENIS_LETTER, 1);
						htmltext = "30157-02.html";
					}
					else if (qs.isCond(5))
					{
						htmltext = "30157-03.html";
					}
					else
					{
						htmltext = "30157-01.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	private void rewardNewbieGuide(Player player)
	{
		final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
		if (newbieGuide == null)
		{
			return;
		}
		
		final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
		if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
		{
			setNRMemo(newbieGuideQs, GUIDE_MISSION);
			setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1);
			showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
			return;
		}
		
		final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
		if ((memoState % 10) != 1)
		{
			setNRMemo(newbieGuideQs, GUIDE_MISSION);
			setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 1);
			showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
		}
	}
}
