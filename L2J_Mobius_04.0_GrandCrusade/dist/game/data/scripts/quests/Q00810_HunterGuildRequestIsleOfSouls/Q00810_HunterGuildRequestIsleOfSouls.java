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
package quests.Q00810_HunterGuildRequestIsleOfSouls;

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
 * Hunter Guild Request - Isle of Souls (810)
 * @author Altur
 */
public class Q00810_HunterGuildRequestIsleOfSouls extends Quest
{
	// NPC
	private static final int ARCTURUS = 34267;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		25956, // Vengeful Eligos
		25957, // Vengeful Agarez
		25958, // Vengeful Lerazia
		25959, // Vengeful Oretross
		25960, // Vengeful Edaire
		25961, // Vengeful Agonia
	};
	
	// Items
	private static final int COMMISSION_PAPER = 47523;
	private static final int REQUEST_ISLE_OF_SOULS = 47540;
	private static final int REWARD_FOR_DEFEATING_THE_GIANT_MONSTERS = 47568;
	
	// Misc
	private static final int MIN_LEVEL = 93;
	private static final int MAX_LEVEL = 103;
	private static final long EXP_REWARD = 3692960730L;
	private static final int SP_REWARD = 8863020;
	
	public Q00810_HunterGuildRequestIsleOfSouls()
	{
		super(810);
		addTalkId(ARCTURUS);
		addItemTalkId(COMMISSION_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(REQUEST_ISLE_OF_SOULS);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = "hunter_commission_paper11_q0810_01.htm";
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
				giveItems(player, REQUEST_ISLE_OF_SOULS, 1);
				htmltext = "hunter_commission_paper11_q0810_03.htm";
			}
			else
			{
				htmltext = "hunter_commission_paper11_q0810_02.htm";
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
			htmltext = qs.isCond(2) ? "hunter_leader_arcturus_q0810_01.htm" : "hunter_leader_arcturus_q0810_02.htm";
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
			case "hunter_leader_arcturus_q0810_03.htm":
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
		if ((qs != null) && qs.isCond(1) && hasQuestItems(player, REQUEST_ISLE_OF_SOULS))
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
