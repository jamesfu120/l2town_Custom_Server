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
package quests.Q10328_RequestToSealTheEvilFragment;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10327_IntruderWhoWantsTheBookOfGiants.Q10327_IntruderWhoWantsTheBookOfGiants;

/**
 * Request to Seal the Evil Fragment (10328)
 * @author Gladicek, Trevor The Third
 */
public class Q10328_RequestToSealTheEvilFragment extends Quest
{
	// NPCs
	private static final int PANTHEON = 32972;
	private static final int KAKAI = 30565;
	
	// Items
	private static final int EVIL_FRAGMENT = 17577;
	
	// Misc
	private static final int MAX_LEVEL = 20;
	
	// Rewards
	private static final int EXP_REWARD = 13000;
	private static final int SP_REWARD = 5;
	private static final int ADENA_REWARD = 20000;
	
	public Q10328_RequestToSealTheEvilFragment()
	{
		super(10328);
		addStartNpc(PANTHEON);
		addTalkId(PANTHEON, KAKAI);
		addCondMaxLevel(MAX_LEVEL, "32972-06.html");
		registerQuestItems(EVIL_FRAGMENT);
		addCondCompletedQuest(Q10327_IntruderWhoWantsTheBookOfGiants.class.getSimpleName(), "32972-06.html");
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
			case "32972-04.html":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				giveItems(player, EVIL_FRAGMENT, 1);
				htmltext = event;
				break;
			}
			case "32972-02.htm":
			case "32972-03.htm":
			case "30565-02.html":
			{
				htmltext = event;
				break;
			}
			case "30565-03.html":
			{
				if (qs.isStarted())
				{
					giveAdena(player, ADENA_REWARD, true);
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
				if (npc.getId() == PANTHEON)
				{
					htmltext = "32972-01.htm";
					break;
				}
				break;
			}
			case State.STARTED:
			{
				htmltext = npc.getId() == PANTHEON ? "32972-05.html" : "30565-01.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == PANTHEON ? "32972-07.html" : "30565-04.html";
				break;
			}
		}
		
		return htmltext;
	}
}
