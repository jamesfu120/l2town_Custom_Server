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
package quests.Q10558_HiddenInChaos;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.ExTutorialShowId;

/**
 * Hidden in Chaos (10558)
 * @author Altur
 */
public class Q10558_HiddenInChaos extends Quest
{
	// NPC
	private static final int MONK_OF_CHAOS = 33880;
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int REVELATION_TUTORIAL_ID = 17;
	
	public Q10558_HiddenInChaos()
	{
		super(10558);
		addStartNpc(MONK_OF_CHAOS);
		addTalkId(MONK_OF_CHAOS);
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
			case "monk_chaos_q10558_03.htm":
			{
				if (qs.isCreated() && hasAwakenedFate(player))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || !hasAwakenedFate(player))
				{
					break;
				}
				
				qs.startQuest();
				player.sendPacket(new ExShowScreenMessage(NpcStringId.YOU_CAN_LEARN_2_REVELATION_SKILLS_BY_USING_2_CHAOS_POMANDERS, ExShowScreenMessage.TOP_CENTER, 10000));
				player.sendPacket(new ExTutorialShowId(REVELATION_TUTORIAL_ID));
				htmltext = "monk_chaos_q10558_04.htm";
				break;
			}
			case "monk_chaos_q10558_06.htm":
			{
				if (!qs.isStarted() || !qs.isCond(1))
				{
					break;
				}
				
				// Retail rechecks the minimum level before it pays the reward.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				qs.exitQuest(false, true);
				player.sendPacket(new ExShowScreenMessage(NpcStringId.LEARN_2_REVELATION_SKILLS_AND_TALK_TO_THE_MONK_OF_CHAOS_AGAIN, ExShowScreenMessage.TOP_CENTER, 10000));
				htmltext = event;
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
				htmltext = hasAwakenedFate(player) ? "monk_chaos_q10558_01.htm" : "monk_chaos_q10558_02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "monk_chaos_q10558_05.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean hasAwakenedFate(Player player)
	{
		// BLOCKER: retail gates this quest on completing Q10556 or Q10557.
		// Neither quest exists in this branch yet, so there is no class to reference.
		// The lookups below use the retail class name by string.
		// They will start working on their own once those quests are ported here.
		final QuestState startOfFate = player.getQuestState("Q10556_ForgottenPowerStartOfFate");
		if ((startOfFate != null) && startOfFate.isCompleted())
		{
			return true;
		}
		
		final QuestState windsOfFate = player.getQuestState("Q10557_NewPowerWindsOfFate");
		return (windsOfFate != null) && windsOfFate.isCompleted();
	}
}
