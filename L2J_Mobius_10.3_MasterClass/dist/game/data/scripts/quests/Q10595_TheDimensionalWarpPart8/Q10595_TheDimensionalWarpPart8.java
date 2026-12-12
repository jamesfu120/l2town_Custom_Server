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
package quests.Q10595_TheDimensionalWarpPart8;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10807_TheDimensionalWarpPart7.Q10807_TheDimensionalWarpPart7;

/**
 * The Dimensional Warp, Part 8 (10595)
 * @author Altur
 */
public class Q10595_TheDimensionalWarpPart8 extends Quest
{
	// NPC
	private static final int RESED = 33974;
	
	// Monster
	private static final int NETHERWORLD_BUTCHER = 24100;
	
	// Rewards
	private static final int WARP_CRYSTAL = 39597;
	private static final int ENHANCEMENT_STONE_STR = 40041;
	private static final int ENHANCEMENT_STONE_DEX = 40042;
	private static final int ENHANCEMENT_STONE_CON = 40043;
	private static final int ENHANCEMENT_STONE_INT = 40044;
	private static final int ENHANCEMENT_STONE_MEN = 40045;
	private static final int ENHANCEMENT_STONE_WIT = 40046;
	private static final int ENHANCEMENT_STONE_LUC = 40047;
	private static final int ENHANCEMENT_STONE_CHA = 40048;
	
	// Misc
	private static final int MIN_LEVEL = 99;
	private static final int KILLS_REQUIRED = 100;
	private static final int WARP_CRYSTAL_COUNT = 300;
	private static final int ENHANCEMENT_STONE_COUNT = 5;
	private static final long EXP_REWARD = 110586317142L;
	private static final String KILL_COUNT_VAR = "killed_" + NETHERWORLD_BUTCHER;
	
	public Q10595_TheDimensionalWarpPart8()
	{
		super(10595);
		addStartNpc(RESED);
		addTalkId(RESED);
		addKillId(NETHERWORLD_BUTCHER);
		addCondMinLevel(MIN_LEVEL, "pd_suggester_q10595_02.htm");
		addCondCompletedQuest(Q10807_TheDimensionalWarpPart7.class.getSimpleName(), "pd_suggester_q10595_02.htm");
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
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "pd_suggester_q10595_03.htm";
				break;
			}
			case "stone_str":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_STR);
				break;
			}
			case "stone_dex":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_DEX);
				break;
			}
			case "stone_con":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_CON);
				break;
			}
			case "stone_int":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_INT);
				break;
			}
			case "stone_men":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_MEN);
				break;
			}
			case "stone_wit":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_WIT);
				break;
			}
			case "stone_luc":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_LUC);
				break;
			}
			case "stone_cha":
			{
				htmltext = rewardPlayer(player, qs, ENHANCEMENT_STONE_CHA);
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
				htmltext = "pd_suggester_q10595_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "pd_suggester_q10595_04.htm" : "pd_suggester_q10595_05.htm";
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
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		int kills = qs.getInt(KILL_COUNT_VAR);
		if (kills >= KILLS_REQUIRED)
		{
			return;
		}
		
		kills++;
		qs.set(KILL_COUNT_VAR, kills);
		if (kills >= KILLS_REQUIRED)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		sendNpcLogList(player);
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			holder.add(new NpcLogListHolder(NETHERWORLD_BUTCHER, false, qs.getInt(KILL_COUNT_VAR)));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
	
	private String rewardPlayer(Player player, QuestState qs, int stoneId)
	{
		if (!qs.isStarted() || !qs.isCond(2))
		{
			return null;
		}
		
		// Retail rechecks the minimum level before it pays the reward.
		if (player.getLevel() < MIN_LEVEL)
		{
			return getNoQuestLevelRewardMsg(player);
		}
		
		giveItems(player, stoneId, ENHANCEMENT_STONE_COUNT);
		addExpAndSp(player, EXP_REWARD, 0);
		giveItems(player, WARP_CRYSTAL, WARP_CRYSTAL_COUNT);
		qs.exitQuest(false, true);
		return "pd_suggester_q10595_06.htm";
	}
}
