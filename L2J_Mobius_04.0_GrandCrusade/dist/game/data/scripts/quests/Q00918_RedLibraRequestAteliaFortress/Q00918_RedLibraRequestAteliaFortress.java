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
package quests.Q00918_RedLibraRequestAteliaFortress;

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
 * Red Libra Request - Atelia Fortress (918)
 * @author Altur
 */
public class Q00918_RedLibraRequestAteliaFortress extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23505, // Fortress Raider
		23506, // Fortress Guardian Captain
		23507, // Atelia Passionate Soldier
		23508, // Atelia Elite Captain
		23509, // Fortress Dark Wizard
		23510, // Atelia Flame Master
		23511, // Fortress Archon
		23512, // Atelia High Priest
		23530, // Fortress Guardian Captain
		23532, // Atelia Elite Captain
		23535, // Atelia Archon
		23536, // Atelia High Priest
		23537, // Atelia Elite Captain
		23538, // Atelia High Priest
		23539, // Atelia Trial Guardian Captain
		23586, // Geork
		23587, // Burnstein
		23588, // Hummel
		23589 // Fortress Spy
	};
	
	// Items
	private static final int REQUEST_PAPER = 47774; // Red Libra Request - Atelia Fortress, the request the player double clicks
	private static final int RED_LIBRA_REQUEST_ATELIA_FORTRESS = 47786; // Red Libra Request - Atelia Fortress, handed out when the request is accepted
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 100;
	private static final int MONSTER_COUNT = 250;
	private static final int ADENA_COUNT = 5000000;
	private static final String KILL_COUNT_VAR = "KillCount";
	
	// This branch's own client dump (work/grandcrusade/918/client_04.0_GrandCrusade_918.txt, step 1/2/-1, "rewards: {15623;15624} x {49380951086;49380951}") gives the base payout. Different chronicle, different EXP/SP table, re-read from this branch's own dump rather than copied from 06.0_Fafurion's 74071426628/74071426 for the same quest.
	private static final long EXP_REWARD = 49380951086L;
	private static final int SP_REWARD = 49380951;
	
	// The Adena option pays 1.5 times the base pair, the ratio the retail block (off_918_block.txt, quest_name red_libra_11) uses between its own reply==1001 and reply==1002 branches (92589283286 / 61726188857 = 1.5 exactly, 83330354 / 55553569 = 1.5 exactly). EXP divides cleanly on this branch's own base (49380951086 * 3 / 2 = 74071426629 exactly); SP does not (49380951 * 3 / 2 = 74071426.5), rounded up to 74071427, the same rounding direction this branch's own Q00911/Q00915 already use for their own SP remainder.
	private static final long EXP_REWARD_ADENA = 74071426629L;
	private static final int SP_REWARD_ADENA = 74071427;
	
	public Q00918_RedLibraRequestAteliaFortress()
	{
		super(918);
		addTalkId(BLUE);
		addItemTalkId(REQUEST_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_ATELIA_FORTRESS);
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
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "ev_libra_blue_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, REQUEST_PAPER, 1);
				giveItems(player, RED_LIBRA_REQUEST_ATELIA_FORTRESS, 1);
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
			case "ev_libra_blue_qdaily_06_q0918.htm":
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
				
				takeItems(player, RED_LIBRA_REQUEST_ATELIA_FORTRESS, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
				break;
			}
			case "reward_adena":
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
					htmltext = "ev_libra_blue_qdaily_07_q0918.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_ATELIA_FORTRESS, -1);
				addExpAndSp(player, EXP_REWARD_ADENA, SP_REWARD_ADENA);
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
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0918.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_ATELIA_FORTRESS) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_ATELIA_FORTRESS, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
