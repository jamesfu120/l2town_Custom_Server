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
package quests.Q00913_RequestFromTheRedLibraGuildLv4;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Request from the Red Libra Guild - Lv. 4 (913)
 * @author Altur
 */
public class Q00913_RequestFromTheRedLibraGuildLv4 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monster
	private static final int WHITE_WILD_BOAR = 27207;
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 46647; // Red Libra Supplies Lv. 4
	private static final int SAYHA_STORM = 91713; // Sayha's Storm Lv. 3, retail symbol @bm_2018sayha_storm (this branch's own questdata.txt block; the soe pack's block for this id uses a different item, @bm_sayha_wind, not this branch's own mechanic)
	private static final int SAYHA_STORM_COUNT = 3;
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 61;
	private static final int MAX_LEVEL = 78; // Retail rejects level 79+ with its own dedicated page, kept separate from the too-low page below
	private static final int MONSTER_COUNT = 50;
	private static final int KILL_LOG_ID = 91305;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 1320000;
	private static final int SP_REWARD = 40000;
	
	// Handing over 3 Sayha's Storm Lv. 3 pays exactly 19 times the base reward, this branch's own block's numbers.
	private static final long BONUS_EXP_REWARD = 25080000;
	private static final int BONUS_SP_REWARD = 760000;
	
	public Q00913_RequestFromTheRedLibraGuildLv4()
	{
		super(913);
		addStartNpc(BLUE);
		addTalkId(BLUE);
		addKillId(WHITE_WILD_BOAR);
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
		if (event.equals("reply_7"))
		{
			if (!qs.isCond(2))
			{
				return null;
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return getNoQuestLevelRewardMsg(player);
			}
			
			addExpAndSp(player, EXP_REWARD, SP_REWARD);
			giveItems(player, PROOF_OF_RED, 2);
			giveItems(player, RED_LIBRA_SUPPLIES, 1);
			qs.exitQuest(QUEST_TYPE, true);
			htmltext = "ev_libra_blue_qdaily_08.htm";
		}
		
		else if (event.equals("reply_8")) // "Give Sayha's Storm Lv. 3", requires and consumes 3 per this branch's own block
		{
			if (!qs.isCond(2))
			{
				return null;
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return getNoQuestLevelRewardMsg(player);
			}
			
			if (getQuestItemsCount(player, SAYHA_STORM) >= SAYHA_STORM_COUNT)
			{
				takeItems(player, SAYHA_STORM, SAYHA_STORM_COUNT);
				addExpAndSp(player, BONUS_EXP_REWARD, BONUS_SP_REWARD);
				giveItems(player, PROOF_OF_RED, 2);
				giveItems(player, RED_LIBRA_SUPPLIES, 1);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_09.htm";
			}
			else if (getQuestItemsCount(player, SAYHA_STORM) < SAYHA_STORM_COUNT)
			{
				htmltext = "ev_libra_blue_qdaily_10.htm";
			}
			
			// Unreachable in this branch's own block itself, since >=SAYHA_STORM_COUNT and <SAYHA_STORM_COUNT already cover every possible count.
			// It is a leftover of an older revision that also checked an adena amount, since removed, kept here for fidelity because the block still ships the page.
			else
			{
				htmltext = "ev_libra_blue_qdaily_10b.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
		if (killCount >= MONSTER_COUNT)
		{
			qs.set(KILL_COUNT_VAR, MONSTER_COUNT);
			qs.setCond(2, true);
		}
		else
		{
			qs.set(KILL_COUNT_VAR, killCount);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		sendNpcLogList(player);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int level = player.getLevel();
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				// The retail block also gates this on a reward flag (@red_libra_reward) shared with the other Red Libra tiers (910/911/912/914), none of which model that shared flag either.
				// That cross-quest flag is not modeled here, so a player can currently clear every tier's daily in the same day; a known structural gap in the whole family, left for a future pass.
				if (!qs.isNowAvailable())
				{
					htmltext = "ev_libra_blue_q_flag_daily.htm";
					break;
				}
				
				if (level < MIN_LEVEL)
				{
					htmltext = "ev_libra_blue_qdaily_02.htm";
					break;
				}
				
				// The retail block also allows this branch while the player is on one of the other Red Libra tiers.
				// That half of the check is not reachable without those sibling quests.
				if (level > MAX_LEVEL)
				{
					htmltext = "ev_libra_q_78level.htm";
					break;
				}
				
				qs.setState(State.CREATED);
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_03.htm";
				break;
			}
			case State.CREATED:
			{
				if (level < MIN_LEVEL)
				{
					htmltext = "ev_libra_blue_qdaily_02.htm";
					break;
				}
				
				if (level > MAX_LEVEL)
				{
					htmltext = "ev_libra_q_78level.htm";
					break;
				}
				
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_03.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_14.htm";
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
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Hunting target - White Wild Boar
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
