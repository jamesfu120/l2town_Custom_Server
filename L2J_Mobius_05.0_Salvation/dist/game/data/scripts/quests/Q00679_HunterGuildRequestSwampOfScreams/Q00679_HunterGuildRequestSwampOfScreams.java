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
package quests.Q00679_HunterGuildRequestSwampOfScreams;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Hunter Guild Request - Swamp of Screams (679)
 * @author Altur
 */
public class Q00679_HunterGuildRequestSwampOfScreams extends Quest
{
	// NPC
	private static final int ARCTURUS = 34267;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		26301, // Evil Spirit Knight Tretan
		26302, // Evil Spirit Knight Boros
		26303, // Evil Spirit Alusion
		26304, // Evil Spirit's Puppet Graff
	};
	
	// Items
	private static final int COMMISSION_PAPER = 48372;
	private static final int REQUEST_SWAMP_OF_SCREAMS = 48376;
	private static final int REWARD_FOR_DEFEATING_THE_GIANT_MONSTERS = 47570;
	
	// Misc
	private static final String KILL_COUNT_VAR = "KilledGiantMonsters";
	private static final int MONSTERS_TO_KILL = 1;
	private static final int MIN_LEVEL = 100;
	private static final int MAX_LEVEL = 110;
	private static final long EXP_REWARD = 27126697500L;
	private static final int SP_REWARD = 27126697;
	
	public Q00679_HunterGuildRequestSwampOfScreams()
	{
		super(679);
		addTalkId(ARCTURUS);
		addItemTalkId(COMMISSION_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(REQUEST_SWAMP_OF_SCREAMS);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = "hunter_commission_paper21_q0679_01.htm";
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
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
				}
				break;
			}
		}
		
		if (startQuest)
		{
			if ((player.getLevel() >= MIN_LEVEL) && (player.getLevel() <= MAX_LEVEL))
			{
				qs.startQuest();
				takeItems(player, COMMISSION_PAPER, 1);
				giveItems(player, REQUEST_SWAMP_OF_SCREAMS, 1);
				htmltext = "hunter_commission_paper21_q0679_03.htm";
			}
			else
			{
				htmltext = "hunter_commission_paper21_q0679_02.htm";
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
			htmltext = qs.isCond(2) ? "hunter_leader_arcturus_q0679_01.htm" : "hunter_leader_arcturus_q0679_02.htm";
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
			case "hunter_leader_arcturus_q0679_03.htm":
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
				
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				giveItems(player, REWARD_FOR_DEFEATING_THE_GIANT_MONSTERS, 1);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, true);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1) && hasQuestItems(player, REQUEST_SWAMP_OF_SCREAMS))
		{
			final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
			qs.set(KILL_COUNT_VAR, killCount);
			if (killCount >= MONSTERS_TO_KILL)
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEATING_THE_GIANT_MONSTERS, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
