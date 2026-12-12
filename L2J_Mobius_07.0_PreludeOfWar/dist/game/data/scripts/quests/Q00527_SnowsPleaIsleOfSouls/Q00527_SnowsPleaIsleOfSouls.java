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
package quests.Q00527_SnowsPleaIsleOfSouls;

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
 * Snow's Plea - Isle of Souls (527)
 * @author Altur
 */
public class Q00527_SnowsPleaIsleOfSouls extends Quest
{
	// NPC
	private static final int BRIGHT_SNOW = 34497;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23246, // Spicula No. 1
		23247, // Spicula No. 2
		23248, // Spicula No. 3
		23249, // Spicula No. 4
		23250, // Spicula No. 5
		23251, // Spicula No. 6
		23254, // In Spicula
		23255, // Light Golem
		23257, // Two-Sword Golem
		23259, // Broken Body Golem
		23260, // Body-Summoning Golem
		23261, // Broken Rampaging Golem
		23262, // Spicula Elite Soldier
		23263, // Broken Repair Golem
		23264, // Broken Drill Golem
		23266, // Broken Pincer Golem
		23267, // Screw Golem
		23303, // Spicula Elite Trooper
	};
	
	// Items
	private static final int SNOWS_PLEA = 80546; // Snow's Plea for Help - Isle of Souls, the paper that starts the request
	private static final int SNOWS_PLEA_ACCEPTED = 80572; // Snow's Plea for Help - Isle of Souls, the paper held while the request is under way
	private static final int FIRECRACKER_BOX = 80609; // 15th Anniversary Firecracker Box
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 90;
	private static final int MAX_LEVEL = 99;
	private static final int MONSTER_COUNT = 250;
	private static final int FIRECRACKER_BOX_COUNT = 1;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 9944187750L;
	private static final int SP_REWARD = 8949768;
	
	public Q00527_SnowsPleaIsleOfSouls()
	{
		super(527);
		addTalkId(BRIGHT_SNOW);
		addItemTalkId(SNOWS_PLEA);
		addKillId(MONSTERS);
		registerQuestItems(SNOWS_PLEA_ACCEPTED);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		if (qs.getState() == State.CREATED)
		{
			startQuest = true;
		}
		else if (qs.getState() == State.COMPLETED)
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
			if (!hasQuestItems(player, SNOWS_PLEA))
			{
				htmltext = "ev_15th_main_qdaily_01.htm";
			}
			else if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
			{
				htmltext = "ev_15th_main_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, SNOWS_PLEA, 1);
				giveItems(player, SNOWS_PLEA_ACCEPTED, 1);
				htmltext = "ev_15th_main_qdaily_03.htm";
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
			if (qs.isCond(1))
			{
				htmltext = "ev_15th_main_qdaily_04.htm";
			}
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = getNoQuestLevelRewardMsg(player);
			}
			else
			{
				takeItems(player, SNOWS_PLEA_ACCEPTED, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				giveItems(player, FIRECRACKER_BOX, FIRECRACKER_BOX_COUNT);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_15th_main_qdaily_05.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, SNOWS_PLEA_ACCEPTED) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
