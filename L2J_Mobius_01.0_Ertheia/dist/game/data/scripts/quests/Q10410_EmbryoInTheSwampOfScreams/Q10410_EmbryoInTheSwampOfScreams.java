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
package quests.Q10410_EmbryoInTheSwampOfScreams;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q10409_ASuspiciousVagabondInTheSwamp.Q10409_ASuspiciousVagabondInTheSwamp;

/**
 * Embryo in the Swamp of Screams (10410)
 * @author St3eT, Trevor The Third
 */
public class Q10410_EmbryoInTheSwampOfScreams extends Quest
{
	// NPCs
	private static final int DOKARA = 33847;
	private static final int EMBRYO = 27508;
	private static final int SPLINTER_STAKATO = 21508;
	private static final int SPLINTER_STAKATO_WORKER = 21509;
	private static final int SPLINTER_STAKATO_SOLDIER = 21510;
	private static final int SPLINTER_STAKATO_DRONE = 21511;
	private static final int NEEDLE_STAKATO = 21513;
	private static final int NEEDLE_STAKATO_WORKER = 21514;
	private static final int NEEDLE_STAKATO_SOLDIER = 21515;
	private static final int NEEDLE_STAKATO_DRONE = 21516;
	private static final int NEEDLE_STAKATO_DRONE_II = 21517;
	private static final int FRENZIED_STAKATO_SOLDIER = 21518;
	private static final int[] MONSTERS =
	{
		SPLINTER_STAKATO,
		SPLINTER_STAKATO_WORKER,
		SPLINTER_STAKATO_SOLDIER,
		SPLINTER_STAKATO_DRONE,
		NEEDLE_STAKATO,
		NEEDLE_STAKATO_WORKER,
		NEEDLE_STAKATO_SOLDIER,
		NEEDLE_STAKATO_DRONE,
		NEEDLE_STAKATO_DRONE_II,
		FRENZIED_STAKATO_SOLDIER,
	};
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int MAX_LEVEL = 70;
	
	// Rewards
	private static final int EXP_REWARD = 16968420;
	private static final int SP_REWARD = 4072;
	private static final int GUILD_COINS_REWARD = 63;
	
	public Q10410_EmbryoInTheSwampOfScreams()
	{
		super(10410);
		addStartNpc(DOKARA);
		addTalkId(DOKARA);
		addKillId(MONSTERS);
		addKillId(EMBRYO);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33847-08.htm");
		addCondInCategory(CategoryType.FIGHTER_GROUP, "33847-08.htm");
		addCondCompletedQuest(Q10409_ASuspiciousVagabondInTheSwamp.class.getSimpleName(), "33847-08.htm");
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
			case "33847-02.htm":
			case "33847-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33847-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33847-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "33847-01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "33847-05.html" : "33847-06.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			if (npc.getId() == EMBRYO)
			{
				final int count = qs.getInt("KillCount");
				
				if (count >= 50)
				{
					qs.setCond(2, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					qs.set("KillCount", count + 1);
				}
			}
			else
			{
				final Npc embryo = addSpawn(EMBRYO, npc, false, 60000);
				addAttackPlayerDesire(embryo, killer);
				embryo.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_DARE_INTERFERE_WITH_EMBRYO_SURELY_YOU_WISH_FOR_DEATH);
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
			npcLogList.add(new NpcLogListHolder(EMBRYO, false, qs.getInt("KillCount")));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}