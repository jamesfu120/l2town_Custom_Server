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
package quests.Q10372_PurgatoryVolvere;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10371_GraspThyPower.Q10371_GraspThyPower;

/**
 * Purgatory Volvere (10372)
 * @URL https://l2wiki.com/Purgatory_Volvere
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10372_PurgatoryVolvere extends Quest
{
	// NPCs
	private static final int GERKENSHTEIN = 33648;
	private static final int ANDREI = 31292;
	private static final int BLOODY_SUCCUBUS = 23185;
	
	// Items
	private static final int SUCCUBUS_ESENCE = 34766;
	private static final int GERKENSHTEINS_REPORT = 34767;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int MAX_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 23009000;
	private static final int SP_REWARD = 5522;
	
	public Q10372_PurgatoryVolvere()
	{
		super(10372);
		addStartNpc(GERKENSHTEIN);
		addTalkId(GERKENSHTEIN, ANDREI);
		addKillId(BLOODY_SUCCUBUS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "conditions.htm");
		addCondCompletedQuest(Q10371_GraspThyPower.class.getSimpleName(), "conditions.htm");
		registerQuestItems(SUCCUBUS_ESENCE, GERKENSHTEINS_REPORT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "33648-02.htm":
			case "33648-03.htm":
			case "31292-02.html":
			case "31292-03.html":
			{
				htmltext = event;
				break;
			}
			case "33648-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33648-07.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				takeItems(player, SUCCUBUS_ESENCE, -1);
				giveItems(player, GERKENSHTEINS_REPORT, 1);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			default:
			{
				if (event.startsWith("giveReward_") && qs.isCond(3))
				{
					final int itemId = Integer.parseInt(event.replace("giveReward_", ""));
					giveItems(player, itemId, 15);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = "31292-04.html";
					break;
				}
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
				if (npc.getId() == GERKENSHTEIN)
				{
					htmltext = "33648-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case GERKENSHTEIN:
					{
						if (qs.isCond(1))
						{
							htmltext = "33648-05.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "33648-06.html";
						}
						break;
					}
					case ANDREI:
					{
						if ((qs.isCond(3)) && (getQuestItemsCount(player, GERKENSHTEINS_REPORT) > 0))
						{
							htmltext = "31292-01.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == GERKENSHTEIN)
				{
					htmltext = "33648-complete.html";
				}
				else
				{
					htmltext = "31292-complete.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && (qs.isCond(1)))
		{
			if (giveItemRandomly(killer, npc, SUCCUBUS_ESENCE, 1, 10, 0.2, true))
			{
				qs.setCond(2, true);
			}
		}
	}
}
