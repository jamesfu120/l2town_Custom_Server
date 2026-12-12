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
package quests.Q00913_RedLibraRequestRaidersCrossroads;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Red Libra Request - Raider's Crossroads (913)
 * @author Altur
 */
public class Q00913_RedLibraRequestRaidersCrossroads extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23314, // Nerva Orc Raider
		23315, // Nerva Orc Archer
		23316, // Nerva Orc Priest
		23317, // Nerva Orc Wizard
		23318, // Nerva Orc Assassin
		23319, // Nerva Orc Ambusher
		23320, // Nerva Orc Merchant
		23321, // Nerva Orc Warrior
		23322, // Nerva Orc Prefect
		23323, // Nerva Orc Elite
		23324, // Captain (Raiders Crossroads)
		23325, // Archer (Raiders Crossroads)
		23326, // Wizard (Raiders Crossroads)
		23327, // Soldier (Raiders Crossroads)
		23328, // Assassin (Raiders Crossroads)
		23329 // Nerva Kaiser
	};
	
	// Items
	private static final int RED_LIBRA_REQUEST = 47769; // Red Libra Request - Raider's Crossroads, the paper that starts the request
	private static final int RED_LIBRA_REQUEST_ACCEPTED = 47781; // Red Libra Request - Raider's Crossroads, the paper held while the request is under way
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 101;
	private static final int MONSTER_COUNT = 250;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final int ADENA_COUNT = 5000000;
	
	// This branch's own client reward rows give 21981909600 EXP, 21981909 SP for the base payout.
	private static final long EXP_REWARD = 21981909600L;
	private static final int SP_REWARD = 21981909;
	
	// The Adena option pays 1.5 times the base pair (the retail NASC ratio), rounded half up.
	private static final long EXP_REWARD_BONUS = 32972864400L;
	private static final int SP_REWARD_BONUS = 32972864;
	
	public Q00913_RedLibraRequestRaidersCrossroads()
	{
		super(913);
		addTalkId(BLUE);
		addItemTalkId(RED_LIBRA_REQUEST);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_ACCEPTED);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		final byte state = qs.getState();
		if (state == State.CREATED)
		{
			startQuest = true;
		}
		else if (state == State.COMPLETED)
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
		}
		
		if (startQuest)
		{
			final int level = player.getLevel();
			if (!hasQuestItems(player, RED_LIBRA_REQUEST))
			{
				htmltext = "ev_libra_blue_qdaily_01.htm";
			}
			else if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
			{
				htmltext = "ev_libra_blue_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, RED_LIBRA_REQUEST, 1);
				giveItems(player, RED_LIBRA_REQUEST_ACCEPTED, 1);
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
			case "ev_libra_blue_qdaily_06_q0913.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "reward_basic":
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
				
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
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
				
				if (player.getAdena() < ADENA_COUNT)
				{
					htmltext = "ev_libra_blue_qdaily_07_q0913.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
				addExpAndSp(player, EXP_REWARD_BONUS, SP_REWARD_BONUS);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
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
		if (qs.isStarted())
		{
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0913.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_ACCEPTED) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_RAIDER_S_CROSSROAD, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
