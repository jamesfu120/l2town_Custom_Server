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
package quests.Q00681_HunterGuildRequestShadowOfTheMotherTree;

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
 * Hunter Guild Request - Shadow of the Mother Tree (681)
 * @author Altur
 */
public class Q00681_HunterGuildRequestShadowOfTheMotherTree extends Quest
{
	// NPC
	private static final int ARCTURUS = 34267;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		26380, // Spirit of Time Arachine
		26381, // Spirit of Time Tisraki
		26382, // Spirit of Time Nympia
		26383, // Spirit of Time Lafros
	};
	
	// Items
	private static final int COMMISSION_PAPER = 48880;
	private static final int REQUEST_SHADOW_OF_THE_MOTHER_TREE = 48882;
	private static final int REWARD_FOR_DEFEATING_THE_GIANT_MONSTERS = 47570;
	
	// Misc
	private static final String KILL_COUNT_VAR = "KilledGiantMonsters";
	private static final int MONSTERS_TO_KILL = 1;
	private static final int MIN_LEVEL = 102;
	private static final long EXP_REWARD = 60847329690L;
	private static final int SP_REWARD = 60847290;
	
	public Q00681_HunterGuildRequestShadowOfTheMotherTree()
	{
		super(681);
		addTalkId(ARCTURUS);
		addItemTalkId(COMMISSION_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(REQUEST_SHADOW_OF_THE_MOTHER_TREE);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = "hunter_commission_paper23_q0681_01.htm";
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
			if (player.getLevel() >= MIN_LEVEL)
			{
				qs.startQuest();
				takeItems(player, COMMISSION_PAPER, 1);
				giveItems(player, REQUEST_SHADOW_OF_THE_MOTHER_TREE, 1);
				htmltext = "hunter_commission_paper23_q0681_03.htm";
			}
			else
			{
				htmltext = "hunter_commission_paper23_q0681_02.htm";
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
			htmltext = qs.isCond(2) ? "hunter_leader_arcturus_q0681_01.htm" : "hunter_leader_arcturus_q0681_02.htm";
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
			case "hunter_leader_arcturus_q0681_03.htm":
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
		if ((qs != null) && qs.isCond(1) && hasQuestItems(player, REQUEST_SHADOW_OF_THE_MOTHER_TREE))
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEATING_GIANT_MONSTERS_6, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
