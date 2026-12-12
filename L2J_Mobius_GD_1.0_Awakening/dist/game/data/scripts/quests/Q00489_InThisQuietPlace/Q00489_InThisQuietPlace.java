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
package quests.Q00489_InThisQuietPlace;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * In This Quiet Place (489)
 * @author St3eT, Trevor The Third
 */
public class Q00489_InThisQuietPlace extends Quest
{
	// NPCs
	private static final int ADVENTURER = 33463;
	private static final int BESTIAN = 31280;
	private static final int GRAVE_SCARAB = 21646;
	private static final int SCAVENGER_SCARAB = 21647;
	private static final int GRAVE_ANT = 21648;
	private static final int SCAVENGER_ANT = 21649;
	private static final int SHRINE_KNIGHT = 21650;
	private static final int SHRINE_ROYAL_GUARD = 21651;
	private static final int[] MONSTERS =
	{
		GRAVE_SCARAB,
		SCAVENGER_SCARAB,
		GRAVE_ANT,
		SCAVENGER_ANT,
		SHRINE_KNIGHT,
		SHRINE_ROYAL_GUARD,
	};
	
	// Items
	private static final int TRACE_OF_EVIL_SPIRIT = 19501;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int MAX_LEVEL = 79;
	
	// Rewards
	private static final int EXP_REWARD = 19890000;
	private static final int SP_REWARD = 22602330;
	private static final int ADENA_REWARD = 426045;
	
	public Q00489_InThisQuietPlace()
	{
		super(489);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, BESTIAN);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33463-07.htm");
		registerQuestItems(TRACE_OF_EVIL_SPIRIT);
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
			case "33463-02.htm":
			case "33463-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33463-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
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
				if (npc.getId() == ADVENTURER)
				{
					htmltext = "33463-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = npc.getId() == ADVENTURER ? "33463-05.html" : "31280-01.html";
				}
				else if (qs.isCond(2))
				{
					if (npc.getId() == ADVENTURER)
					{
						htmltext = "33463-06.html";
					}
					else if (npc.getId() == BESTIAN)
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "32180-02.html";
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
				else if ((npc.getId() == BESTIAN) && qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = "32180-03.html";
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
			if (giveItemRandomly(killer, TRACE_OF_EVIL_SPIRIT, 1, 77, 0.4, true))
			{
				qs.setCond(2, true);
			}
		}
	}
}
