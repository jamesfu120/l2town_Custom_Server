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
package quests.Q10392_FailureAndItsConsequences;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10391_ASuspiciousHelper.Q10391_ASuspiciousHelper;

/**
 * Failure and its Consequences (10392)
 * @author St3eT, Trevor The Third
 */
public class Q10392_FailureAndItsConsequences extends Quest
{
	// NPCs
	private static final int IASON = 33859;
	private static final int ELI = 33858;
	private static final int SWAMP_TRIBE = 20991;
	private static final int SWAMP_ALLIGATOR = 20992;
	private static final int SWAMP_WARRIOR = 20993;
	
	// Items
	private static final int SUSPICIOUS_FRAGMENT = 36709;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL = 46;
	
	// Rewards
	private static final int EXP_REWARD = 2329740;
	private static final int SP_REWARD = 559;
	private static final int GUILD_COINS_REWARD = 17;
	
	public Q10392_FailureAndItsConsequences()
	{
		super(10392);
		addStartNpc(IASON);
		addTalkId(IASON, ELI);
		addKillId(SWAMP_TRIBE, SWAMP_ALLIGATOR, SWAMP_WARRIOR);
		registerQuestItems(SUSPICIOUS_FRAGMENT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33859-09.htm");
		addCondCompletedQuest(Q10391_ASuspiciousHelper.class.getSimpleName(), "33859-09.htm");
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
			case "33859-02.htm":
			case "33859-03.htm":
			case "33858-02.html":
			case "33858-03.html":
			{
				htmltext = event;
				break;
			}
			case "33859-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33859-07.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "33858-04.html":
			{
				if (qs.isCond(3))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == IASON)
				{
					htmltext = "33859-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == IASON)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "33859-05.html";
							break;
						}
						case 2:
						{
							htmltext = "33859-06.html";
							break;
						}
						case 3:
						{
							htmltext = "33859-08.html";
							break;
						}
					}
				}
				else if (npc.getId() == ELI)
				{
					if (qs.isCond(3))
					{
						htmltext = "33858-01.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == IASON)
				{
					htmltext = getAlreadyCompletedMsg(player);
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
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			if (giveItemRandomly(killer, npc, SUSPICIOUS_FRAGMENT, 1, 4, 30, 0.8, true))
			{
				qs.setCond(2);
			}
		}
	}
}