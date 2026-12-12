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
package quests.Q00520_RequestFromTheRedLibraGuildBrekasStronghold;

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
 * Request from the Red Libra Guild - Breka's Stronghold (520)
 * @author Altur
 */
public class Q00520_RequestFromTheRedLibraGuildBrekasStronghold extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		24415, // Breka Orc Scout
		24416, // Breka Orc Scout Captain
		24417, // Breka Orc Archer
		24418, // Breka Orc Shaman
		24419, // Breka Orc Slaughterer
		24420, // Breka Orc Prefect
	};
	
	// Items
	private static final int RED_LIBRA_REQUEST = 80915; // Red Libra Request - Breka's Stronghold, the paper that starts the request
	private static final int RED_LIBRA_REQUEST_ACCEPTED = 80918; // Red Libra Request - Breka's Stronghold, the paper held while the request is under way
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 100;
	private static final int MONSTER_COUNT = 250;
	private static final int ADENA_COUNT = 5000000;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 546770748600L;
	private static final int SP_REWARD = 492093673;
	private static final long EXP_REWARD_ADENA = 820156122900L;
	private static final int SP_REWARD_ADENA = 738140509;
	
	public Q00520_RequestFromTheRedLibraGuildBrekasStronghold()
	{
		super(520);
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
			if (!hasQuestItems(player, RED_LIBRA_REQUEST))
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
			case "ev_libra_blue_qdaily_06_q0520.htm":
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
				
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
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
					htmltext = "ev_libra_blue_qdaily_07_q0520.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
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
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0520.htm";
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_BREKA_S_STRONGHOLD, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
