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
package quests.Q00474_WaitingForTheSummer;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Waiting for the Summer (474)
 * @author malyelfik, Trevor The Third
 */
public class Q00474_WaitingForTheSummer extends Quest
{
	// NPCs
	private static final int ADVENTURER = 33463;
	private static final int VISHOTSKY = 31981;
	private static final int LOST_BUFFALO = 22093;
	private static final int FROST_BUFFALO = 22094;
	private static final int URSUS_CUB = 22095;
	private static final int URSUS = 22096;
	private static final int LOST_YETI = 22097;
	private static final int FROST_YETI = 22098;
	
	// Items
	private static final int BUFFALO_MEAT = 19490;
	private static final int URSUS_MEAT = 19491;
	private static final int YETI_MEAT = 19492;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int MAX_LEVEL = 64;
	
	// Rewards
	private static final int EXP_REWARD = 1879400;
	private static final int SP_REWARD = 1782000;
	private static final int ADENA_REWARD = 194000;
	
	public Q00474_WaitingForTheSummer()
	{
		super(474);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, VISHOTSKY);
		addKillId(LOST_BUFFALO, FROST_BUFFALO, URSUS_CUB, URSUS, LOST_YETI, FROST_YETI);
		registerQuestItems(BUFFALO_MEAT, URSUS_MEAT, YETI_MEAT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33463-07.htm");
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
			case "33463-02.htm":
			case "33463-03.htm":
			{
				break;
			}
			case "33463-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			default:
			{
				htmltext = null;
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
				if (npc.getId() == ADVENTURER)
				{
					htmltext = "33463-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == ADVENTURER)
				{
					if (qs.isCond(1))
					{
						htmltext = "33463-05.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "33463-06.html";
					}
				}
				else if (npc.getId() == VISHOTSKY)
				{
					if (qs.isCond(1))
					{
						htmltext = "31981-01.html";
					}
					else if (qs.isCond(2))
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "31981-02.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if ((npc.getId() == ADVENTURER) && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "33463-01.htm";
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
		if ((qs != null) && qs.isCond(1))
		{
			switch (npc.getId())
			{
				case LOST_BUFFALO:
				case FROST_BUFFALO:
				{
					giveItemRandomly(killer, BUFFALO_MEAT, 1, 30, 0.16, true);
					break;
				}
				case URSUS:
				case URSUS_CUB:
				{
					giveItemRandomly(killer, URSUS_MEAT, 1, 30, 0.16, true);
					break;
				}
				case LOST_YETI:
				case FROST_YETI:
				{
					giveItemRandomly(killer, YETI_MEAT, 1, 30, 0.16, true);
					break;
				}
			}
			
			if ((getQuestItemsCount(killer, BUFFALO_MEAT) >= 30) && (getQuestItemsCount(killer, URSUS_MEAT) >= 30) && (getQuestItemsCount(killer, YETI_MEAT) >= 30))
			{
				qs.setCond(2);
			}
		}
	}
}
