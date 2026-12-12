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
package quests.Q10580_SpecialMissionDefeatSpezion;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10316_UndecayingMemoryOfThePast.Q10316_UndecayingMemoryOfThePast;

/**
 * Special Mission: Defeat Spezion (10580)
 * @author Altur
 */
public class Q10580_SpecialMissionDefeatSpezion extends Quest
{
	// NPCs
	private static final int PENNY = 34413;
	private static final int OPERA = 32946;
	
	// Reward
	private static final int SCROLL_OF_ESCAPE_PRISON_OF_DARKNESS = 39500;
	
	// Misc
	private static final int MIN_LEVEL = 90;
	private static final int MAX_LEVEL = 94;
	private static final int REWARD_MIN_LEVEL = 85;
	private static final int FACTION_LEVEL = 4;
	
	public Q10580_SpecialMissionDefeatSpezion()
	{
		super(10580);
		addStartNpc(PENNY);
		addTalkId(PENNY, OPERA);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "");
		addFactionLevel(Faction.ADVENTURE_GUILD, FACTION_LEVEL, "");
		// Retail only offers this one-time mission while the daily quest it wraps has not been finished yet.
		addCondStart(p -> !isMissionDone(p), "");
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
			case "adventurer_penny_q10580_03.htm":
			case "adventurer_penny_q10580_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "adventurer_penny_q10580_05.htm";
				break;
			}
			case "adventurer_penny_q10580_08.htm":
			{
				if (!qs.isStarted() || !qs.isCond(3))
				{
					break;
				}
				
				// Retail rechecks the level on the reward against a lower bound than the one that starts the quest.
				if (player.getLevel() < REWARD_MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 646727130L, 646710);
				addFactionPoints(player, Faction.ADVENTURE_GUILD, 125);
				giveItems(player, SCROLL_OF_ESCAPE_PRISON_OF_DARKNESS, 1);
				qs.exitQuest(false, true);
				htmltext = event;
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
				if (npc.getId() == PENNY)
				{
					htmltext = "adventurer_penny_q10580_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail moves this journal step forward from inside the daily quest, which cannot be reached from here.
				if (qs.isCond(2) && isMissionDone(player))
				{
					qs.setCond(3, true);
				}
				
				if (npc.getId() == PENNY)
				{
					if (qs.isCond(1))
					{
						htmltext = "adventurer_penny_q10580_06.htm";
					}
					else if (qs.isCond(3))
					{
						htmltext = "adventurer_penny_q10580_07.htm";
					}
				}
				else if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = "mde_ug_cat_opera_q10580_01.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "mde_ug_cat_opera_q10580_02.htm";
				}
				else
				{
					htmltext = "mde_ug_cat_opera_q10580_03.htm";
				}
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
	
	private static boolean isMissionDone(Player player)
	{
		final QuestState qs = player.getQuestState(Q10316_UndecayingMemoryOfThePast.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
