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
package quests.Q10588_SpecialMissionDefeatBaylor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00180_InfernalFlamesBurningInCrystalPrison.Q00180_InfernalFlamesBurningInCrystalPrison;

/**
 * Special Mission: Defeat Baylor (10588)
 * @author Altur
 */
public class Q10588_SpecialMissionDefeatBaylor extends Quest
{
	// NPCs
	private static final int PENNY = 34413;
	private static final int FIOREN = 33044;
	
	// Reward
	private static final int SCROLL_OF_ESCAPE_PARNASSUS = 80314;
	
	// Misc
	private static final int MIN_LEVEL = 97;
	private static final int MAX_LEVEL = 99;
	private static final int FACTION_LEVEL = 5;
	
	public Q10588_SpecialMissionDefeatBaylor()
	{
		super(10588);
		addStartNpc(PENNY);
		addTalkId(PENNY, FIOREN);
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
			case "adventurer_penny_q10588_03.htm":
			case "adventurer_penny_q10588_04.htm":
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
				htmltext = "adventurer_penny_q10588_05.htm";
				break;
			}
			case "adventurer_penny_q10588_08.htm":
			{
				if (!qs.isStarted() || !qs.isCond(3))
				{
					break;
				}
				
				// Retail checks the minimum level again on the reward, to stop a level down or a class change from being abused.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 1346064975L, 1346055);
				addFactionPoints(player, Faction.ADVENTURE_GUILD, 140);
				giveItems(player, SCROLL_OF_ESCAPE_PARNASSUS, 1);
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
					htmltext = "adventurer_penny_q10588_01.htm";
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
						htmltext = "adventurer_penny_q10588_06.htm";
					}
					else if (qs.isCond(3))
					{
						htmltext = "adventurer_penny_q10588_07.htm";
					}
				}
				else if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = "priest_fioren_jewel_q10588_01.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "priest_fioren_jewel_q10588_02.htm";
				}
				else
				{
					htmltext = "priest_fioren_jewel_q10588_03.htm";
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
		final QuestState qs = player.getQuestState(Q00180_InfernalFlamesBurningInCrystalPrison.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
