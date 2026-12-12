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
package quests.Q10559_OnwardToTheLeader;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10558_HiddenInChaos.Q10558_HiddenInChaos;

/**
 * Onward to the Leader (10559)
 * @author Altur
 */
public class Q10559_OnwardToTheLeader extends Quest
{
	// NPCs
	private static final int MONK_OF_CHAOS = 33880;
	private static final int HERPHAH = 34362;
	
	// Item
	private static final int BALTHUS_BRACELET = 48277;
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int HERPHAH_X = 146516;
	private static final int HERPHAH_Y = 26833;
	private static final int HERPHAH_Z = -2200;
	
	public Q10559_OnwardToTheLeader()
	{
		super(10559);
		addStartNpc(MONK_OF_CHAOS);
		addTalkId(MONK_OF_CHAOS, HERPHAH);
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
			case "monk_chaos_q10559_03.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "monk_chaos_q10559_04.htm";
				break;
			}
			case "send_to_herphah":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				player.teleToLocation(HERPHAH_X, HERPHAH_Y, HERPHAH_Z);
				break;
			}
			case "claim_reward":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				// Retail rechecks the minimum level before it pays the reward.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				giveItems(player, BALTHUS_BRACELET, 1);
				qs.exitQuest(false, true);
				htmltext = "herphah_q10559_03.htm";
				break;
			}
			default:
			{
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
				if (npc.getId() == MONK_OF_CHAOS)
				{
					htmltext = isCompleted(player, Q10558_HiddenInChaos.class.getSimpleName()) ? "monk_chaos_q10559_01.htm" : "monk_chaos_q10559_02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == MONK_OF_CHAOS)
				{
					htmltext = "monk_chaos_q10559_05.htm";
				}
				else if (npc.getId() == HERPHAH)
				{
					htmltext = "herphah_q10559_02.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
	}
}
