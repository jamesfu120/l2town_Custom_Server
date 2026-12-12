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
package quests.Q00911_RequestFromTheRedLibraGuildLv2;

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
 * Request from the Red Libra Guild - Lv. 2 (911)
 * @author Altur
 */
public class Q00911_RequestFromTheRedLibraGuildLv2 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monster
	private static final int WILD_BOAR = 27205;
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 46645; // Red Libra Supplies Lv. 2
	
	// This branch's own pack block (quest_id = 911 inside this branch's own questdata.txt, not the soe-sourced block the sibling ports use) pays its bonus with a different item than every sibling branch: Sayha's Storm Lv. 3, not Sayha's Gust.
	// Own-pack block governs per this project's reconciliation rule.
	private static final int SAYHA_STORM = 91713; // Sayha's Storm Lv. 3 (Exchangeable), retail symbol @bm_2018sayha_storm
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 21;
	private static final int MAX_LEVEL = 40;
	private static final int MONSTER_COUNT = 50;
	private static final int KILL_LOG_ID = 91105; // Defeat Wild Boars
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 243000;
	private static final int SP_REWARD = 7200;
	
	// Handing over three of Sayha's Storm Lv. 3 pays exactly 19 times the base reward, the retail block's own numbers (OwnItemCount > 2, DeleteItem1 ... 3).
	// Unlike the sibling ports' soe-sourced block, this branch's own dialogue (ev_libra_blue_qdaily_12.htm, this branch's own pack) also asks for exactly 3, so there is no count/mechanism mismatch to document here.
	// That same dialogue's flavor line still says "Sayha's Gust" once before switching to "Sayha's Storm Lv. 3" for the actual ask; this branch's own retail page (html/ev_libra_blue_qdaily_12.htm) carries that exact wording in Korean too (사이하의 돌풍 then 사이하의 폭풍 Lv3), so it is a retail-authentic leftover from an older item name, not a translation slip, and is kept as-is.
	private static final long BONUS_EXP_REWARD = 4617000;
	private static final int BONUS_SP_REWARD = 136800;
	
	public Q00911_RequestFromTheRedLibraGuildLv2()
	{
		super(911);
		addStartNpc(BLUE);
		addTalkId(BLUE);
		addKillId(WILD_BOAR);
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
		if (event.equals("reply_1"))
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
			giveItems(player, PROOF_OF_RED, 1);
			giveItems(player, RED_LIBRA_SUPPLIES, 1);
			qs.exitQuest(QUEST_TYPE, true);
			htmltext = "ev_libra_blue_qdaily_08.htm";
		}
		else if (event.equals("reply_2"))
		{
			if (!qs.isCond(2))
			{
				return null;
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return getNoQuestLevelRewardMsg(player);
			}
			
			if (getQuestItemsCount(player, SAYHA_STORM) >= 3)
			{
				takeItems(player, SAYHA_STORM, 3);
				addExpAndSp(player, BONUS_EXP_REWARD, BONUS_SP_REWARD);
				giveItems(player, PROOF_OF_RED, 1);
				giveItems(player, RED_LIBRA_SUPPLIES, 1);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_09.htm";
			}
			else if (getQuestItemsCount(player, SAYHA_STORM) < 3)
			{
				htmltext = "ev_libra_blue_qdaily_10.htm";
			}
			
			// Unreachable in the retail block itself, since >=3 and <3 already cover every possible count.
			// It is a leftover of an older revision that also checked an adena amount, since removed, kept here for fidelity because the retail block still ships the page.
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
				// The retail block also gates this on a reward flag (@red_libra_reward) shared with the other Red Libra tiers (910/912/913/914), all of which are ported in this branch too.
				// That cross-quest flag is not modeled by any of them, so a player can currently clear every tier's daily in the same day; a known structural gap in the whole family, left for a future pass.
				if (!qs.isNowAvailable())
				{
					htmltext = "ev_libra_blue_q_flag_daily.htm";
					break;
				}
				
				// Unlike the Lv. 1 tier, this block ships two distinct out-of-range pages instead of one: too low (block line 6688, qdaily_02) and too high (block line 6710, ev_libra_q_40level).
				// Both are kept separate here rather than collapsed into a single message.
				if (level < MIN_LEVEL)
				{
					htmltext = "ev_libra_blue_qdaily_02.htm";
					break;
				}
				
				if (level > MAX_LEVEL)
				{
					htmltext = "ev_libra_q_40level.htm";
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
					htmltext = "ev_libra_q_40level.htm";
					break;
				}
				
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_03.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_12.htm";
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
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Defeat Wild Boars east of Talking Island Village
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
