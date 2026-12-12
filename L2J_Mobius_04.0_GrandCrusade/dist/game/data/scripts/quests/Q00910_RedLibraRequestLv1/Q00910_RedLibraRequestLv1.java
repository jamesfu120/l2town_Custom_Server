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
package quests.Q00910_RedLibraRequestLv1;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Red Libra Request - Lv. 1 (910)
 * @author Altur
 */
public class Q00910_RedLibraRequestLv1 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23246, // Spicula 1
		23247, // Spicula 2
		23248, // Spicula 3
		23249, // Spicula 4
		23250, // Spicula 5
		23251, // Spicula 6
		23254, // Yin Spicula
		23255, // Light Golem
		23257, // Twosword Golem
		23259, // Broken-bodied Golem
		23260, // Summoned Golem Body
		23261, // Broken Berserk Golem
		23262, // Spicula Elite Soldier
		23263, // Broken Golem of Repairs
		23264, // Broken Drill Golem
		23266, // Broken Pincer Golem
		23267, // Screw Golem
		23303 // Spicula Elite Guard
	};
	
	// Items
	private static final int REQUEST_PAPER = 47766; // Red Libra Request - Isle of Souls, the request the player double clicks
	private static final int RED_LIBRA_REQUEST_ISLE_OF_SOULS = 47778; // Red Libra Request - Isle of Souls, handed out when the request is accepted
	private static final int HONEY_VITALITY_BEER = 48317; // bm_royal_honey_beer; the live retail block (off_910_block.txt, tag EP5.5_180829) spends 1x of this, never Adena
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 90;
	private static final int MAX_LEVEL = 99;
	private static final int MONSTER_COUNT = 250;
	private static final String KILL_COUNT_VAR = "KillCount";
	
	// This branch's own client dump (work/grandcrusade/910/client_04.0_GrandCrusade_910.txt) gives 7955350200/7955350 as the base reward,
	// lower than 06.0_Fafurion's 11933025300/11933025 for the same quest.
	// Different chronicle, different EXP/SP table, re-read from this branch's own dump rather than copied.
	private static final long EXP_REWARD = 7955350200L;
	private static final int SP_REWARD = 7955350;
	
	// The bonus option pays 1.5 times the base pair, the ratio the live retail block (off_910_block.txt, tag EP5.5_180829) uses between its reply==1001 and reply==1002 branches.
	private static final long EXP_REWARD_BONUS = 11933025300L;
	private static final int SP_REWARD_BONUS = 11933025;
	
	public Q00910_RedLibraRequestLv1()
	{
		super(910);
		addTalkId(BLUE);
		addItemTalkId(REQUEST_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_ISLE_OF_SOULS);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				startQuest = true;
				break;
			}
			case State.COMPLETED:
			{
				if (qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					startQuest = true;
				}
				else
				{
					htmltext = getAlreadyCompletedMsg(player, QUEST_TYPE);
				}
				break;
			}
		}
		
		if (startQuest)
		{
			if (!hasQuestItems(player, REQUEST_PAPER))
			{
				htmltext = "ev_libra_blue_qdaily_01.htm";
			}
			else if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
			{
				htmltext = "ev_libra_blue_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, REQUEST_PAPER, 1);
				giveItems(player, RED_LIBRA_REQUEST_ISLE_OF_SOULS, 1);
				htmltext = "ev_libra_blue_qdaily_03.htm";
			}
		}
		
		return htmltext;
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
			case "ev_libra_blue_qdaily_06_q0910.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "reward_normal":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				takeItems(player, RED_LIBRA_REQUEST_ISLE_OF_SOULS, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
				break;
			}
			case "reward_bonus":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (getQuestItemsCount(player, HONEY_VITALITY_BEER) < 1)
				{
					htmltext = "ev_libra_blue_qdaily_07_q0910.htm";
					break;
				}
				
				takeItems(player, HONEY_VITALITY_BEER, 1);
				takeItems(player, RED_LIBRA_REQUEST_ISLE_OF_SOULS, -1);
				addExpAndSp(player, EXP_REWARD_BONUS, SP_REWARD_BONUS);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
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
		if (qs.isStarted())
		{
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0910.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_ISLE_OF_SOULS) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_ISLE_OF_SOULS, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
