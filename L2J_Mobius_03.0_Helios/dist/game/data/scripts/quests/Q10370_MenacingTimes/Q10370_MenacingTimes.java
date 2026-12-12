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
package quests.Q10370_MenacingTimes;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Menacing Times (10370)
 * @URL https://l2wiki.com/Menacing_Times
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10370_MenacingTimes extends Quest
{
	// NPCs
	private static final int ORVEN = 30857;
	private static final int WINONIN = 30856;
	private static final int OLTRAN = 30862;
	private static final int LADANZA = 30865;
	private static final int FERRIS = 30847;
	private static final int BROME = 32221;
	private static final int ANDREI = 31292;
	private static final int GERKENSHTEIN = 33648;
	private static final int GRAVE_SCARAB = 21646;
	private static final int SCAVENGER_SCARAB = 21647;
	private static final int GRAVE_ANT = 21648;
	private static final int SCAVENGER_ANT = 21649;
	private static final int SHRINE_KNIGHT = 21650;
	private static final int SHRINE_ROYAL_GUARD = 21651;
	private static final int[] MONSTERS =
	{
		GRAVE_SCARAB,
		SCAVENGER_SCARAB,
		GRAVE_ANT,
		SCAVENGER_ANT,
		SHRINE_KNIGHT,
		SHRINE_ROYAL_GUARD,
	};
	
	// Items
	private static final int REMNANT_ASHES = 34765;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int MAX_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 22451400;
	private static final int SP_REWARD = 5388;
	private static final int ADENA_REWARD = 479620;
	
	public Q10370_MenacingTimes()
	{
		super(10370);
		addStartNpc(ORVEN, WINONIN, OLTRAN, LADANZA, FERRIS, BROME);
		addTalkId(ORVEN, WINONIN, OLTRAN, LADANZA, FERRIS, BROME, ANDREI, GERKENSHTEIN);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "conditions.htm");
		registerQuestItems(REMNANT_ASHES);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "30857-02.htm":
			case "30856-02.htm":
			case "30862-02.htm":
			case "30865-02.htm":
			case "30847-02.htm":
			case "32221-02.htm":
			case "31292-02.html":
			{
				htmltext = event;
				break;
			}
			case "30857-03.htm":
			case "30856-03.htm":
			case "30862-03.htm":
			case "30865-03.htm":
			case "30847-03.htm":
			case "32221-03.htm":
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
			case "31292-03.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "33648-02.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.setCond(3, true);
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
				switch (npc.getId())
				{
					case ORVEN:
					case WINONIN:
					case OLTRAN:
					case LADANZA:
					case FERRIS:
					case BROME:
					{
						if (npc.getRace() == player.getRace())
						{
							htmltext = npc.getId() + "-01.htm";
						}
						else
						{
							htmltext = npc.getId() + "-noRace.htm";
						}
						break;
					}
				}
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ANDREI:
					{
						htmltext = (qs.isCond(1)) ? "31292-01.html" : "31292-04.html";
						break;
					}
					case GERKENSHTEIN:
					{
						if (qs.isCond(2))
						{
							htmltext = "33648-01.html";
						}
						else if (qs.getCond() == 3)
						{
							htmltext = "33648-03.html";
						}
						else if (qs.isCond(4))
						{
							giveAdena(player, ADENA_REWARD, true);
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
							qs.exitQuest(false, true);
							htmltext = "33648-04.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				switch (npc.getId())
				{
					case ANDREI:
					{
						htmltext = "31292-05.html";
						break;
					}
					case GERKENSHTEIN:
					{
						htmltext = "33648-05.html";
						break;
					}
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && (qs.isCond(3)))
		{
			if (giveItemRandomly(killer, npc, REMNANT_ASHES, 1, 30, 0.15, true))
			{
				qs.setCond(4, true);
			}
		}
	}
}
