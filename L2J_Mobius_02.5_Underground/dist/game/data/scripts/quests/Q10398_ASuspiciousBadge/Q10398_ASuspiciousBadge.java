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
package quests.Q10398_ASuspiciousBadge;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * A Suspicious Badge (10398)
 * @author St3eT, Trevor The Third
 */
public class Q10398_ASuspiciousBadge extends Quest
{
	// NPCs
	private static final int ANDY = 33845;
	private static final int BACON = 33846;
	private static final int GIANT_FUNGUS = 20555;
	private static final int ROTTING_TREE = 20558;
	private static final int CORRODED_SKELETON = 23305;
	private static final int ROTTEN_CORPSE = 23306;
	private static final int CORPSE_SPIDER = 23307;
	private static final int EXPLOSIVE_SPIDER = 23308;
	private static final int[] MONSTERS =
	{
		GIANT_FUNGUS,
		ROTTING_TREE,
		CORRODED_SKELETON,
		ROTTEN_CORPSE,
		CORPSE_SPIDER,
		EXPLOSIVE_SPIDER,
	};
	
	// Items
	private static final int UNIDENTIFIED_SUSPICIOUS_BADGE = 36666;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 52;
	private static final int MAX_LEVEL = 58;
	
	// Rewards
	private static final int EXP_REWARD = 3811500;
	private static final int SP_REWARD = 914;
	private static final int GUILD_COINS_REWARD = 36;
	
	public Q10398_ASuspiciousBadge()
	{
		super(10398);
		addStartNpc(ANDY);
		addTalkId(ANDY, BACON);
		addKillId(MONSTERS);
		registerQuestItems(UNIDENTIFIED_SUSPICIOUS_BADGE);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33845-04.htm");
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
			case "33845-02.htm":
			{
				htmltext = event;
				break;
			}
			case "33845-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33846-03.html":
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
				if (npc.getId() == ANDY)
				{
					htmltext = "33845-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = npc.getId() == ANDY ? "33845-03.html" : "33846-01.html";
				}
				else if (qs.isCond(2) && (npc.getId() == BACON))
				{
					htmltext = "33846-02.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == ANDY)
				{
					htmltext = getAlreadyCompletedMsg(player);
				}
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
			if (giveItemRandomly(killer, npc, UNIDENTIFIED_SUSPICIOUS_BADGE, 1, 20, 0.75, true))
			{
				qs.setCond(2);
			}
		}
	}
}
