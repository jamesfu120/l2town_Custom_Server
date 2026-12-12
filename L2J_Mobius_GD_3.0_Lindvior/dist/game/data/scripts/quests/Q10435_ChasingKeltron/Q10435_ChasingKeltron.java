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
package quests.Q10435_ChasingKeltron;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10434_TheSealOfPunishmentSelMahumTrainingGrounds.Q10434_TheSealOfPunishmentSelMahumTrainingGrounds;

/**
 * Chasing Keltron (10435)
 * @URL https://l2wiki.com/Chasing_Keltron
 * @author Gigi, Trevor The Third
 */
public class Q10435_ChasingKeltron extends Quest
{
	// NPCs
	private static final int RUA = 33841;
	private static final int SEL_MAHUM_CHIEF_KELTRON = 27498;
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	private static final Set<Integer> REGARDING_SEAL_CATEGORY = new HashSet<>();
	static
	{
		REGARDING_SEAL_CATEGORY.add(PlayerClass.DREADNOUGHT.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.TITAN.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.FORTUNE_SEEKER.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.MAESTRO.getId());
	}
	
	// Rewards
	private static final int EXP_REWARD = 28240800;
	private static final int SP_REWARD = 282408;
	private static final int GUILD_COINS_REWARD = 30;
	
	public Q10435_ChasingKeltron()
	{
		super(10435);
		addStartNpc(RUA);
		addTalkId(RUA);
		addKillId(SEL_MAHUM_CHIEF_KELTRON);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondStart(p -> REGARDING_SEAL_CATEGORY.contains(p.getPlayerClass().getId()), "conditions.htm");
		addCondCompletedQuest(Q10434_TheSealOfPunishmentSelMahumTrainingGrounds.class.getSimpleName(), "conditions.htm");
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
			case "33841-02.htm":
			case "33841-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33841-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "33841-07.html":
			{
				if (qs.isCond(2))
				{
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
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
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == RUA)
				{
					htmltext = "33841-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if ((qs.isCond(1)) && (npc.getId() == RUA))
				{
					htmltext = "33841-05.html";
					break;
				}
				else if (qs.isCond(2))
				{
					htmltext = "33841-06.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getNoQuestMsg(player);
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
			qs.setCond(2, true);
		}
	}
}
