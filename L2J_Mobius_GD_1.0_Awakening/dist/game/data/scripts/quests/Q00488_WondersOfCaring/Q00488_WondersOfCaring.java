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
package quests.Q00488_WondersOfCaring;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Wonders of Caring (488)
 * @author St3eT, Trevor The Third
 */
public class Q00488_WondersOfCaring extends Quest
{
	// NPCs
	private static final int ADVENTURER = 33463;
	private static final int DOLPHREN = 32880;
	private static final int CHIMERA_PIECE = 20965;
	private static final int MUTATED_CREATION = 20966;
	private static final int CREATURE_OF_THE_PAST = 20967;
	private static final int FORGOTTEN_FACE = 20968;
	private static final int GIANTS_SHADOW = 20969;
	private static final int SOLDIER_OF_ANCIENT_TIMES = 20970;
	private static final int WARRIOR_OF_ANCIENT_TIMES = 20971;
	private static final int SHAMAN_OF_ANCIENT_TIMES = 20972;
	private static final int FORGOTTEN_ANCIENT_PEOPLE = 20973;
	
	private static final int[] MONSTERS =
	{
		CHIMERA_PIECE,
		MUTATED_CREATION,
		CREATURE_OF_THE_PAST,
		FORGOTTEN_FACE,
		GIANTS_SHADOW,
		SOLDIER_OF_ANCIENT_TIMES,
		WARRIOR_OF_ANCIENT_TIMES,
		SHAMAN_OF_ANCIENT_TIMES,
		FORGOTTEN_ANCIENT_PEOPLE,
	};
	
	// Items
	private static final int RELIC_BOX = 19500;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int MAX_LEVEL = 79;
	
	// Rewards
	private static final int EXP_REWARD = 22901550;
	private static final int SP_REWARD = 26024550;
	private static final int ADENA_REWARD = 490545;
	
	public Q00488_WondersOfCaring()
	{
		super(488);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, DOLPHREN);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33463-07.htm");
		registerQuestItems(RELIC_BOX);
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
			case "33463-02.htm":
			case "33463-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33463-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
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
				if (npc.getId() == ADVENTURER)
				{
					htmltext = "33463-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = npc.getId() == ADVENTURER ? "33463-05.html" : "32880-01.html";
				}
				else if (qs.isCond(2))
				{
					if (npc.getId() == ADVENTURER)
					{
						htmltext = "33463-05.html";
					}
					else if (npc.getId() == DOLPHREN)
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "32880-02.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if ((npc.getId() == ADVENTURER) && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "33463-01.htm";
				}
				else if ((npc.getId() == DOLPHREN) && qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = "32880-03.html";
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
		if ((qs != null) && qs.isCond(1))
		{
			if (giveItemRandomly(killer, RELIC_BOX, 1, 50, 0.4, true))
			{
				qs.setCond(2, true);
			}
		}
	}
}
