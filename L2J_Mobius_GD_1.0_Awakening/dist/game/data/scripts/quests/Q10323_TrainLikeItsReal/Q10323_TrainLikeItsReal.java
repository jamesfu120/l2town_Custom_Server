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
package quests.Q10323_TrainLikeItsReal;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10322_SearchingForTheMysteriousPower.Q10322_SearchingForTheMysteriousPower;

/**
 * Train Like Its Real (10323)
 * @author Trevor The Third
 */
public class Q10323_TrainLikeItsReal extends Quest
{
	// NPCs
	private static final int EVAIN = 33464;
	private static final int HOLDEN = 33194;
	private static final int SHANNON = 32974;
	
	// Items
	private static final int UNDERGROUND_FACILITY_KEY = 17574;
	
	// Misc
	private static final int MAX_LEVEL = 20;
	
	// Rewards
	private static final int EXP_REWARD = 300;
	private static final int SP_REWARD = 1500;
	private static final int ADENA_REWARD = 9000;
	
	public Q10323_TrainLikeItsReal()
	{
		super(10323);
		addStartNpc(EVAIN);
		addTalkId(HOLDEN, EVAIN, SHANNON);
		addCondMaxLevel(MAX_LEVEL, "33464-05.html");
		addCondCompletedQuest(Q10322_SearchingForTheMysteriousPower.class.getSimpleName(), "33464-05.html");
		registerQuestItems(UNDERGROUND_FACILITY_KEY);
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
			case "33464-01.htm":
			case "33464-02.htm":
			case "33194-02.html":
			case "33194-04.html":
			case "33194-05.html":
			case "32974-01.html":
			case "32974-02.html":
			{
				htmltext = event;
				break;
			}
			case "33464-03.html":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				giveItems(player, UNDERGROUND_FACILITY_KEY, 1);
				htmltext = event;
				break;
			}
			case "32974-03.html":
			{
				if (qs.isCond(8))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == EVAIN)
				{
					htmltext = "33464-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == EVAIN)
				{
					if (!hasQuestItems(player, UNDERGROUND_FACILITY_KEY))
					{
						giveItems(player, UNDERGROUND_FACILITY_KEY, 1);
						htmltext = "33464-06.html";
					}
					else
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							case 3:
							case 4:
							case 5:
							case 6:
							case 7:
							{
								htmltext = "33464-03.html";
								break;
							}
							case 8:
							{
								htmltext = "33464-07.html";
								break;
							}
						}
					}
				}
				else if (npc.getId() == HOLDEN)
				{
					if (!hasQuestItems(player, UNDERGROUND_FACILITY_KEY))
					{
						htmltext = "33194-03.html";
					}
					else
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "33194-01.html";
								break;
							}
							case 2:
							case 3:
							case 4:
							case 5:
							case 6:
							case 7:
							{
								htmltext = "33194-02.html";
								break;
							}
							case 8:
							{
								htmltext = "33194-04.html";
								break;
							}
						}
					}
				}
				else if (npc.getId() == SHANNON)
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						case 5:
						case 6:
						case 7:
						{
							htmltext = "32974-01.html";
							break;
						}
						case 8:
						{
							htmltext = "32974-02.html";
							break;
						}
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == EVAIN)
				{
					htmltext = "33464-04.html";
				}
				else if (npc.getId() == SHANNON)
				{
					htmltext = "32974-04.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
