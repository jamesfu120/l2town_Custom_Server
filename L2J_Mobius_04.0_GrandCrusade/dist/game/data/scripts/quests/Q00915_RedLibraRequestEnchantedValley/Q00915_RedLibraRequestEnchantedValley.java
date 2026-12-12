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
package quests.Q00915_RedLibraRequestEnchantedValley;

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
 * Red Libra Request - Enchanted Valley (915)
 * @author Altur
 */
public class Q00915_RedLibraRequestEnchantedValley extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23566, // Nymph Rose
		23567, // Nymph Rose
		23568, // Nymph Lily
		23569, // Nymph Lily
		23570, // Nymph Tulip
		23571, // Nymph Tulip
		23572, // Nymph Cosmos
		23573, // Nymph Cosmos
		23582, // Nymph Rose
		23583, // Nymph Lily
		23584, // Nymph Tulip
		23585, // Nymph Cosmos
		23574, // Nymph Rose
		23575, // Nymph Lily
		23576, // Nymph Tulip
		23577, // Nymph Cosmos
		23786, // Nymph Rose
		23787, // Nymph Lily
		23788, // Nymph Tulip
		23789, // Nymph Cosmos
		23578, // Nymph Guardian
		23581, // Apherus
		23790 // Kimerian's Shadows
	};
	
	// Items
	private static final int REQUEST_PAPER = 47771; // Red Libra Request - Enchanted Valley, the request the player double clicks
	private static final int RED_LIBRA_REQUEST_ENCHANTED_VALLEY = 47783; // Red Libra Request - Enchanted Valley, handed out when the request is accepted
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 100;
	private static final int MONSTER_COUNT = 250;
	private static final int ADENA_COUNT = 5000000;
	private static final String KILL_COUNT_VAR = "KillCount";
	
	// This branch's own client dump (work/grandcrusade/915/client_04.0_GrandCrusade_915.txt) gives 40346120829/40346120 as the base reward.
	private static final long EXP_REWARD = 40346120829L;
	private static final int SP_REWARD = 40346120;
	
	// The Adena option pays 1.5 times the base pair, the ratio the live retail block uses between its two reply branches, off_915_block.txt, tag EP5.5_180829.
	// This is the same method 05.0_Salvation, 06.0_Fafurion and 07.0_PreludeOfWar already used for this same quest id.
	// 40346120829 * 3 / 2 = 60519181243.5, not a whole number on this branch's own base, unlike the three sibling chronicles.
	// Rounded up to the next Adena of EXP, the same rounding direction this branch's own Q00911 session used for the same kind of remainder.
	private static final long EXP_REWARD_ADENA = 60519181244L;
	private static final int SP_REWARD_ADENA = 60519180;
	
	public Q00915_RedLibraRequestEnchantedValley()
	{
		super(915);
		addTalkId(BLUE);
		addItemTalkId(REQUEST_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_ENCHANTED_VALLEY);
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
				giveItems(player, RED_LIBRA_REQUEST_ENCHANTED_VALLEY, 1);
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
			case "ev_libra_blue_qdaily_06_q0915.htm":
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
				
				takeItems(player, RED_LIBRA_REQUEST_ENCHANTED_VALLEY, -1);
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
					htmltext = "ev_libra_blue_qdaily_07_q0915.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_ENCHANTED_VALLEY, -1);
				addExpAndSp(player, EXP_REWARD_ADENA, SP_REWARD_ADENA);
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
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0915.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_ENCHANTED_VALLEY) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_ENCHANTED_VALLEY, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
