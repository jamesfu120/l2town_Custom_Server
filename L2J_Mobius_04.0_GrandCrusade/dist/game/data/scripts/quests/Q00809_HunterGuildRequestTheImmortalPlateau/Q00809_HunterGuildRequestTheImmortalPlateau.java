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
package quests.Q00809_HunterGuildRequestTheImmortalPlateau;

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
 * Hunter Guild Request - The Immortal Plateau (809)
 * @author Altur
 */
public class Q00809_HunterGuildRequestTheImmortalPlateau extends Quest
{
	// NPC
	private static final int ARCTURUS = 34267;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		25945, // Megaloprepis
		25946, // Antharas' Herald Komabor
		25947, // Skellrus' Herald Iskios
		25948, // Valakas' Herald Potigia
		25949, // Lindvior's Herald Numa
		25950, // Fafurion's Herald Aquarion
	};
	
	// Items
	private static final int COMMISSION_PAPER = 47522;
	private static final int REQUEST_THE_IMMORTAL_PLATEAU = 47539;
	private static final int REWARD_FOR_DEFEATING_THE_GIANT_MONSTERS = 47568;
	
	// Misc
	private static final int MIN_LEVEL = 93;
	private static final int MAX_LEVEL = 103;
	private static final long EXP_REWARD = 3692960730L;
	private static final int SP_REWARD = 8863020;
	
	public Q00809_HunterGuildRequestTheImmortalPlateau()
	{
		super(809);
		addTalkId(ARCTURUS);
		addItemTalkId(COMMISSION_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(REQUEST_THE_IMMORTAL_PLATEAU);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = "hunter_commission_paper10_q0809_01.htm";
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
			final int level = player.getLevel();
			if ((level >= MIN_LEVEL) && (level <= MAX_LEVEL))
			{
				qs.startQuest();
				takeItems(player, COMMISSION_PAPER, 1);
				giveItems(player, REQUEST_THE_IMMORTAL_PLATEAU, 1);
				htmltext = "hunter_commission_paper10_q0809_03.htm";
			}
			else
			{
				htmltext = "hunter_commission_paper10_q0809_02.htm";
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
			htmltext = qs.isCond(2) ? "hunter_leader_arcturus_q0809_01.htm" : "hunter_leader_arcturus_q0809_02.htm";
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
			case "hunter_leader_arcturus_q0809_03.htm":
			{
				if (!qs.isCond(2) || (player.getLevel() < MIN_LEVEL))
				{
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
		if ((qs != null) && qs.isCond(1) && hasQuestItems(player, REQUEST_THE_IMMORTAL_PLATEAU))
		{
			qs.setCond(2, true);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEATING_THE_GIANT_MONSTERS, 0));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
