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
package quests.Q00910_RequestFromTheRedLibraGuildBasic;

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
 * Request from the Red Libra Guild - Basic (910)
 * @author Altur
 */
public class Q00910_RequestFromTheRedLibraGuildBasic extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monster: retail symbol @red_libra_1 (pack 1027204, mobius 27204 by the -1000000 npc offset), the same id every sibling branch checked (Classic 2.0 Saviors, 2.7 Antharas, 2.9 SecretOfEmpire, 2.9.5 Saviors) uses for npc 27204 "Woopee", title "Quest Monster", level 10.
	// This branch's own datapack instead defines 27204 as a different, unrelated, fully statted monster ("Turek Orc Invader", data/stats/npcs/27200-27299.xml line 175, its own hp/collision, not a placeholder), confirmed current against SVN r21006 (2026-08-29).
	// No material available for this branch gives an alternate id for Woopee, so this constant keeps the retail-sourced id with no spawn added, see datapack/05_Q00910_TalkingIsland_27204_Woopee_no_spawn.txt.
	private static final int WOOPEE = 27204;
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 46644; // Red Libra Supplies Lv. 1
	private static final int SAYHA_GUST = 49851; // Sayha's Gust, retail symbol @bm_sayha_wind
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 1;
	private static final int MAX_LEVEL = 20;
	private static final int MONSTER_COUNT = 50;
	private static final int KILL_LOG_ID = 91005;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 66000;
	private static final int SP_REWARD = 2200;
	
	// Handing over one Sayha's Gust pays exactly 8 times the base reward, the retail block's own numbers.
	private static final long BONUS_EXP_REWARD = 528000;
	private static final int BONUS_SP_REWARD = 17600;
	
	public Q00910_RequestFromTheRedLibraGuildBasic()
	{
		super(910);
		addStartNpc(BLUE);
		addTalkId(BLUE);
		addKillId(WOOPEE);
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
		
		// The dialogue calls the item "Sayha's Gust Lv. 3" and asks for 3 of it.
		// The retail handler actually checks and consumes 1 of item 49851, which the datapack itself names "Sayha's Gust".
		// Its own comment marks this as a 2018-08-29 update that narrowed the requirement without touching the older dialogue text, ported as the handler actually behaves.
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
			
			if (getQuestItemsCount(player, SAYHA_GUST) > 0)
			{
				takeItems(player, SAYHA_GUST, 1);
				addExpAndSp(player, BONUS_EXP_REWARD, BONUS_SP_REWARD);
				giveItems(player, PROOF_OF_RED, 1);
				giveItems(player, RED_LIBRA_SUPPLIES, 1);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_09.htm";
			}
			else if (getQuestItemsCount(player, SAYHA_GUST) < 1)
			{
				htmltext = "ev_libra_blue_qdaily_10.htm";
			}
			
			// Unreachable in the retail block itself, since >0 and <1 already cover every possible count.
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
				// The retail block also gates this on a reward flag (@red_libra_reward) shared with the other Red Libra tiers (911/912/913), also part of this delivery.
				// That cross-quest flag is not modeled here, so a player can currently clear every tier's daily in the same day; a known structural gap in the whole family, left for a future pass.
				if (!qs.isNowAvailable())
				{
					htmltext = "ev_libra_blue_q_flag_daily.htm";
					break;
				}
				
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					htmltext = "ev_libra_q_20level.htm";
					break;
				}
				
				qs.setState(State.CREATED);
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_03.htm";
				break;
			}
			case State.CREATED:
			{
				if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
				{
					htmltext = "ev_libra_q_20level.htm";
					break;
				}
				
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_03.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_11.htm";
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
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Defeat Woopee around Talking Island Village
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
