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
package quests.Q10298_WastelandQueen;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Wasteland Queen (10298)
 * @author Altur
 */
public class Q10298_WastelandQueen extends Quest
{
	// NPC
	private static final int BATHIS = 30332;
	
	// Monster
	private static final int QUEEN_ANT = 29001;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL = 47;
	private static final int QUEEN_ANT_LOG_ID = 1029001;
	private static final int REWARD_RANGE = 8000;
	
	public Q10298_WastelandQueen()
	{
		super(10298);
		addStartNpc(BATHIS);
		addTalkId(BATHIS);
		addKillId(QUEEN_ANT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "captain_bathia_q10298_02.htm");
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
			case "captain_bathia_q10298_03.htm":
			case "captain_bathia_q10298_04.htm":
			case "captain_bathia_q10298_05.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "captain_bathia_q10298_06.htm":
			{
				final int playerLevel = player.getLevel();
				if (!qs.isCreated() || (playerLevel < MIN_LEVEL) || (playerLevel > MAX_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "captain_bathia_q10298_09.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				addExpAndSp(player, 8064000, 9676);
				giveAdena(player, 96732, true);
				qs.exitQuest(false, true);
				htmltext = event;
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
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The Queen Ant is an alliance target, so the credit goes to the command channel and never to a lone killer.
		if (!killer.isInParty())
		{
			return;
		}
		
		final Function<Player, Boolean> questUpdate = member ->
		{
			if (LocationUtil.checkIfInRange(REWARD_RANGE, npc, member, false))
			{
				final QuestState qs = getQuestState(member, false);
				if ((qs != null) && qs.isCond(1))
				{
					qs.setCond(2, true);
				}
			}
			
			return true;
		};
		
		final Party party = killer.getParty();
		if (party.isInCommandChannel())
		{
			party.getCommandChannel().forEachMember(questUpdate);
		}
		else
		{
			party.forEachMember(questUpdate);
		}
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
				htmltext = "captain_bathia_q10298_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "captain_bathia_q10298_07.htm" : "captain_bathia_q10298_08.htm";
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
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(1);
			holder.add(new NpcLogListHolder(QUEEN_ANT_LOG_ID, true, 0)); // Defeat the Queen Ant
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
