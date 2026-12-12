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
package quests.Q10460_ReturnOfTheAlligatorHunter;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Return of the Alligator Hunter (10460)
 * @author St3eT, Trevor The Third
 */
public class Q10460_ReturnOfTheAlligatorHunter extends Quest
{
	// NPCs
	private static final int ENRON = 33860;
	private static final int ALLIGATOR = 20135;
	private static final int CROKIAN_LAD = 20804;
	private static final int DAILAON_LAD = 20805;
	private static final int CROKIAN_LAD_WARRIOR = 20806;
	private static final int FARHITE_LAD = 20807;
	private static final int NOS_LAD = 20808;
	
	// Items
	private static final int ALLIGATOR_LEATHER = 36710;
	private static final int BLUE_ALLIGATOR_LEATHER = 36711;
	private static final int BEJEWELED_ALLIGATOR_LEATHER = 36712;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL = 46;
	
	// Rewards
	private static final int EXP_REWARD = 4980172;
	private static final int SP_REWARD = 670;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	public Q10460_ReturnOfTheAlligatorHunter()
	{
		super(10460);
		addStartNpc(ENRON);
		addTalkId(ENRON);
		addKillId(ALLIGATOR, CROKIAN_LAD, DAILAON_LAD, CROKIAN_LAD_WARRIOR, FARHITE_LAD, NOS_LAD);
		registerQuestItems(ALLIGATOR_LEATHER, BLUE_ALLIGATOR_LEATHER, BEJEWELED_ALLIGATOR_LEATHER);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33860-08.htm");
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
			case "33860-02.htm":
			case "33860-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33860-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33860-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, 26);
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
				htmltext = "33860-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "33860-05.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "33860-06.html";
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
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			int itemId = 0;
			int itemCount = 0;
			
			final int chance = getRandom(100);
			if (chance < 10)
			{
				itemId = BEJEWELED_ALLIGATOR_LEATHER;
				itemCount = 10;
			}
			else if (chance < 40)
			{
				itemId = BLUE_ALLIGATOR_LEATHER;
				itemCount = 20;
			}
			else
			{
				itemId = ALLIGATOR_LEATHER;
				itemCount = 30;
			}
			
			giveItemRandomly(killer, npc, itemId, 1, 2, itemCount, 1, true);
			if (getQuestItemsCount(killer, BEJEWELED_ALLIGATOR_LEATHER, BLUE_ALLIGATOR_LEATHER, ALLIGATOR_LEATHER) >= 60)
			{
				qs.setCond(2);
			}
		}
	}
}
