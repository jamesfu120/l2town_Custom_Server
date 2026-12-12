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
package quests.Q00537_SnowsPleaSuperion;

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
 * Snow's Plea - Superion (537)
 * @author Altur
 */
public class Q00537_SnowsPleaSuperion extends Quest
{
	// NPC
	private static final int BRIGHT_SNOW = 34497;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23774, // Delta Bathus
		23775, // Delta Carcass
		23776, // Delta Kshana
		23777, // Royal Templar
		23778, // Royal Shooter
		23779, // Royal Wizard
		23780, // Royal Templar Colonel
		23781, // Royal Sharpshooter
		23782, // Royal Archmage
		23783, // Royal Gatekeeper
	};
	
	// Items
	private static final int SNOWS_PLEA = 80556; // Snow's Plea for Help - Superion, the paper that starts the request
	private static final int SNOWS_PLEA_ACCEPTED = 80582; // Snow's Plea for Help - Superion, the paper held while the request is under way
	private static final int FIRECRACKER_BOX = 80609; // 15th Anniversary Firecracker Box
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 100;
	private static final int MONSTER_COUNT = 250;
	private static final int FIRECRACKER_BOX_COUNT = 3;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 75532291071L;
	private static final int SP_REWARD = 67979061;
	
	public Q00537_SnowsPleaSuperion()
	{
		super(537);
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
			if (!hasQuestItems(player, SNOWS_PLEA))
			{
				htmltext = "ev_15th_main_qdaily_01.htm";
			}
			else if (player.getLevel() < MIN_LEVEL)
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_SUPERION_MONSTERS, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
