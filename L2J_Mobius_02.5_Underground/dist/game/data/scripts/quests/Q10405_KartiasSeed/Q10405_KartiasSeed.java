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
package quests.Q10405_KartiasSeed;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Kartia's Seed (10405)
 * @author St3eT, Trevor The Third
 */
public class Q10405_KartiasSeed extends Quest
{
	// NPCs
	private static final int SHUVANN = 33867;
	private static final int ARCHER_OF_DESTRUCTION = 21001;
	private static final int DOOM_SCOUT = 21002;
	private static final int GRAVEYARD_LICH = 21003;
	private static final int DISMAL_POLE = 21004;
	private static final int GRAVEYARD_PREDATOR = 21005;
	private static final int DOOM_SERVANT = 21006;
	private static final int DOOM_GUARD = 21007;
	private static final int DOOM_ARCHER = 21008;
	private static final int DOOM_TROOPER = 21009;
	private static final int DOOM_WARRIOR = 21010;
	private static final int DOOM_KNIGHT = 20674;
	private static final int SPITEFUL_SOUL_LEADER = 20974;
	private static final int SPITEFUL_SOUL_WIZARD = 20975;
	private static final int SPITEFUL_SOUL_WARRIOR = 20976;
	private static final int[] MONSTERS =
	{
		ARCHER_OF_DESTRUCTION,
		DOOM_SCOUT,
		GRAVEYARD_LICH,
		DISMAL_POLE,
		GRAVEYARD_PREDATOR,
		DOOM_SERVANT,
		DOOM_GUARD,
		DOOM_ARCHER,
		DOOM_TROOPER,
		DOOM_WARRIOR,
		DOOM_KNIGHT,
		SPITEFUL_SOUL_LEADER,
		SPITEFUL_SOUL_WIZARD,
		SPITEFUL_SOUL_WARRIOR,
	};
	
	// Items
	private static final int KARTIAS_MUTATED_SEED = 36714;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 61;
	private static final int MAX_LEVEL = 65;
	
	// Rewards
	private static final int EXP_REWARD = 6251174;
	private static final int SP_REWARD = 1500;
	private static final int GUILD_COINS_REWARD = 57;
	
	public Q10405_KartiasSeed()
	{
		super(10405);
		addStartNpc(SHUVANN);
		addTalkId(SHUVANN);
		addKillId(MONSTERS);
		registerQuestItems(KARTIAS_MUTATED_SEED);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33867-08.htm");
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
			case "33867-02.htm":
			case "33867-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33867-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33867-07.html":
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
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "33867-01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "33867-05.html" : "33867-06.html";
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
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			if (giveItemRandomly(killer, KARTIAS_MUTATED_SEED, 1, 50, 1, true))
			{
				qs.setCond(2);
			}
		}
	}
}