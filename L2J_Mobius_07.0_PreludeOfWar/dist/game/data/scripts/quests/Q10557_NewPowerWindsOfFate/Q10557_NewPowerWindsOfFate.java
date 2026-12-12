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
package quests.Q10557_NewPowerWindsOfFate;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10555_ChargeTowardAntharas.Q10555_ChargeTowardAntharas;

/**
 * New Power, Winds of Fate (10557)
 * @author Altur
 */
public class Q10557_NewPowerWindsOfFate extends Quest
{
	// NPC
	private static final int STIG = 34361;
	
	// Misc
	private static final int ERTHEIA_AWAKENING_INSTANCE = 280;
	
	public Q10557_NewPowerWindsOfFate()
	{
		super(10557);
		addStartNpc(STIG);
		addTalkId(STIG);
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
			case "stig_q10557_03.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ERTHEIA))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getRace() != Race.ERTHEIA))
				{
					break;
				}
				
				qs.startQuest();
				
				// Retail only shows a follow-up page to the two Ertheia classes already awakened into their fourth class; any other class starts the quest with no page of its own, exactly as retail leaves it.
				if (player.getPlayerClass() == PlayerClass.EVISCERATOR)
				{
					htmltext = "stig_q10557_04a.htm";
				}
				else if (player.getPlayerClass() == PlayerClass.SAYHA_SEER)
				{
					htmltext = "stig_q10557_04b.htm";
				}
				break;
			}
			case "enter_awakening":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				// BLOCKER: retail hands the rest of this quest, including its completion, to EP50.ai, which this recovered material does not include (the block itself keeps that step commented out).
				// The instance is entered faithfully; nothing here can complete the quest without that missing script.
				final Instance world = InstanceManager.getInstance().createInstance(ERTHEIA_AWAKENING_INSTANCE, player);
				player.teleToLocation(world.getEnterLocation(), world);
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
				if (player.getRace() == Race.ERTHEIA)
				{
					htmltext = isCompleted(player, Q10555_ChargeTowardAntharas.class.getSimpleName()) ? "stig_q10557_01.htm" : "stig_q10557_02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (player.getPlayerClass() == PlayerClass.EVISCERATOR)
				{
					htmltext = "stig_q10557_05a.htm";
				}
				else if (player.getPlayerClass() == PlayerClass.SAYHA_SEER)
				{
					htmltext = "stig_q10557_05b.htm";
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
