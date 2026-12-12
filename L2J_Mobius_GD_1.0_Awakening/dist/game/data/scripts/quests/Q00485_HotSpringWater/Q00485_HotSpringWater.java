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
package quests.Q00485_HotSpringWater;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Hot Spring Water (485)
 * @author St3eT, Trevor The Third
 */
public class Q00485_HotSpringWater extends Quest
{
	// NPCs
	private static final int ADVENTURER = 33463;
	private static final int WALDERAL = 30844;
	private static final int HOT_SPRINGS_BANDERSNATCHLING = 21314;
	private static final int HOT_SPRINGS_BUFFALO = 21315;
	private static final int HOT_SPRINGS_FLAVA = 21316;
	private static final int HOT_SPRINGS_ATROXSPAWN = 21317;
	private static final int HOT_SPRINGS_ANTELOPE = 21318;
	private static final int HOT_SPRINGS_NEPENTHES = 21319;
	private static final int HOT_SPRINGS_YETI = 21320;
	private static final int HOT_SPRINGS_ATROX = 21321;
	private static final int HOT_SPRINGS_BANDERSNATCH = 21322;
	private static final int HOT_SPRINGS_GRENDEL = 21323;
	private static final int[] MONSTERS =
	{
		HOT_SPRINGS_BANDERSNATCHLING,
		HOT_SPRINGS_BUFFALO,
		HOT_SPRINGS_FLAVA,
		HOT_SPRINGS_ATROXSPAWN,
		HOT_SPRINGS_ANTELOPE,
		HOT_SPRINGS_NEPENTHES,
		HOT_SPRINGS_YETI,
		HOT_SPRINGS_ATROX,
		HOT_SPRINGS_BANDERSNATCH,
		HOT_SPRINGS_GRENDEL,
	};
	
	// Items
	private static final int HOT_SPRINGS_WATER_SAMPLE = 19497;
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int MAX_LEVEL = 74;
	
	// Rewards
	private static final int EXP_REWARD = 9483000;
	private static final int SP_REWARD = 9470430;
	private static final int ADENA_REWARD = 371745;
	
	public Q00485_HotSpringWater()
	{
		super(485);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, WALDERAL);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33463-07.htm");
		registerQuestItems(HOT_SPRINGS_WATER_SAMPLE);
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
					htmltext = "33463-01.html";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = npc.getId() == ADVENTURER ? "33463-05.html" : "30844-01.html";
				}
				else if (qs.isCond(2))
				{
					if (npc.getId() == ADVENTURER)
					{
						htmltext = "33463-06.html";
					}
					else if (npc.getId() == WALDERAL)
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "30844-02.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if ((npc.getId() == ADVENTURER) && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "33463-01.html";
				}
				else if ((npc.getId() == WALDERAL) && qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = "30844-03.html";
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
			if (giveItemRandomly(killer, HOT_SPRINGS_WATER_SAMPLE, 1, 40, 0.4, true))
			{
				qs.setCond(2, true);
			}
		}
	}
}
