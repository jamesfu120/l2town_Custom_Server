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
package quests.Q00239_WontYouJoinUs;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00237_WindsOfChange.Q00237_WindsOfChange;

/**
 * Won't You Join Us (239)
 * @author Joxit, Trevor The Third
 */
public class Q00239_WontYouJoinUs extends Quest
{
	// NPCs
	private static final int ATHENIA = 32643;
	private static final int WASTE_LANDFILL_MACHINE = 18805;
	private static final int SUPPRESSOR = 22656;
	private static final int EXECUTIONER = 22657;
	
	// Items
	private static final int SUPPORT_CERTIFICATE_ATHENIA = 14866;
	private static final int DESTROYED_MACHINE_PIECE = 14869;
	private static final int REINFORCED_GOLEM_SHARD = 14870;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int DESTROYED_MACHINE_PIECE_NEEDED = 10;
	private static final int REINFORCED_GOLEM_SHARD_NEEDED = 20;
	private static final double CHANCE_FOR_MACHINE_PIECE_FRAGMENT = 1;
	private static final double CHANCE_FOR_GOLEM_SHARD = 0.8;
	
	// Rewards
	private static final int EXP_REWARD = 21843270;
	private static final int SP_REWARD = 2508012;
	private static final int ADENA_REWARD = 4498920;
	
	public Q00239_WontYouJoinUs()
	{
		super(239);
		addStartNpc(ATHENIA);
		addTalkId(ATHENIA);
		addKillId(WASTE_LANDFILL_MACHINE, SUPPRESSOR, EXECUTIONER);
		addCondMinLevel(MIN_LEVEL, "32643-00.htm");
		addCondCompletedQuest(Q00237_WindsOfChange.class.getSimpleName(), "32643-00.htm");
		registerQuestItems(DESTROYED_MACHINE_PIECE, REINFORCED_GOLEM_SHARD);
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
			case "32643-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32643-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "32643-07.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = hasQuestItems(player, SUPPORT_CERTIFICATE_ATHENIA) ? "32643-01.htm" : "32643-12.html";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = hasQuestItems(player, DESTROYED_MACHINE_PIECE) ? "32643-05.html" : "32643-04.html";
						break;
					}
					case 2:
					{
						if (getQuestItemsCount(player, DESTROYED_MACHINE_PIECE) >= DESTROYED_MACHINE_PIECE_NEEDED)
						{
							htmltext = "32643-06.html";
							takeItems(player, DESTROYED_MACHINE_PIECE, -1);
						}
						break;
					}
					case 3:
					{
						htmltext = hasQuestItems(player, REINFORCED_GOLEM_SHARD) ? "32643-08.html" : "32643-09.html";
						break;
					}
					case 4:
					{
						if (getQuestItemsCount(player, REINFORCED_GOLEM_SHARD) >= REINFORCED_GOLEM_SHARD_NEEDED)
						{
							htmltext = "32643-10.html";
							giveAdena(player, ADENA_REWARD, true);
							takeItems(player, SUPPORT_CERTIFICATE_ATHENIA, 1);
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
							qs.exitQuest(false, true);
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "32643-11.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	private void giveItem(Npc npc, Player player, int item, int itemLimit, double dropChance)
	{
		final QuestState qs = getQuestState(player, false);
		final Player member = getRandomPartyMember(player);
		if (LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, false))
		{
			if (giveItemRandomly(member, item, 1, itemLimit, dropChance, true))
			{
				qs.setCond(qs.getCond() + 1);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && (qs.isCond(1)))
		{
			if (npc.getId() == WASTE_LANDFILL_MACHINE)
			{
				giveItem(npc, killer, DESTROYED_MACHINE_PIECE, DESTROYED_MACHINE_PIECE_NEEDED, CHANCE_FOR_MACHINE_PIECE_FRAGMENT);
			}
		}
		else if ((qs != null) && (qs.isCond(3)))
		{
			if ((npc.getId() == SUPPRESSOR) || (npc.getId() == EXECUTIONER))
			{
				giveItem(npc, killer, REINFORCED_GOLEM_SHARD, REINFORCED_GOLEM_SHARD_NEEDED, CHANCE_FOR_GOLEM_SHARD);
			}
		}
	}
}
