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
package quests.Q00553_OlympiadUndefeated;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.olympiad.CompetitionType;
import org.l2jmobius.gameserver.mechanics.olympiad.Participant;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Olympiad Undefeated (553)
 * @author Mobius
 */
public class Q00553_OlympiadUndefeated extends Quest
{
	// NPC
	private static final int MANAGER = 31688;
	
	// Items
	private static final int WIN_CONF_2 = 17244;
	private static final int WIN_CONF_5 = 17245;
	private static final int WIN_CONF_10 = 17246;
	private static final int OLY_CHEST = 17169;
	private static final int MEDAL_OF_GLORY = 21874;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q00553_OlympiadUndefeated()
	{
		super(553);
		addStartNpc(MANAGER);
		addTalkId(MANAGER);
		registerQuestItems(WIN_CONF_2, WIN_CONF_5, WIN_CONF_10);
		addOlympiadMatchFinishId();
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		if (event.equalsIgnoreCase("31688-02.htm"))
		{
			return event;
		}
		
		if (event.equalsIgnoreCase("31688-03.html"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !player.isNoble())
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!event.equalsIgnoreCase("31688-04.html") || !qs.isStarted() || !hasQuestItems(player, WIN_CONF_2))
		{
			return null;
		}
		
		// Retail pays the partial reward off the two lowest confirmations: both are worth three
		// chests and a medal, the two win confirmation alone is worth a single chest.
		if (hasQuestItems(player, WIN_CONF_5))
		{
			giveItems(player, OLY_CHEST, 3);
			giveItems(player, MEDAL_OF_GLORY, 1);
		}
		else
		{
			giveItems(player, OLY_CHEST, 1);
		}
		
		qs.exitQuest(QuestFinishType.DAILY, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext;
		if ((player.getLevel() < MIN_LEVEL) || !player.isNoble())
		{
			htmltext = "31688-00.htm";
		}
		else if (qs.isCreated())
		{
			htmltext = "31688-01.htm";
		}
		else if (qs.isCompleted())
		{
			if (qs.isNowAvailable())
			{
				qs.setState(State.CREATED);
				htmltext = "31688-01.htm";
			}
			else
			{
				htmltext = "31688-05.html";
			}
		}
		else
		{
			final long count = getQuestItemsCount(player, WIN_CONF_2) + getQuestItemsCount(player, WIN_CONF_5) + getQuestItemsCount(player, WIN_CONF_10);
			if ((count == 3) && qs.isCond(2))
			{
				giveItems(player, OLY_CHEST, 6);
				giveItems(player, MEDAL_OF_GLORY, 10);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = "31688-04.html";
			}
			else
			{
				htmltext = "31688-w" + count + ".html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onOlympiadMatchFinish(Participant winner, Participant looser, CompetitionType type)
	{
		if (winner != null)
		{
			countWin(winner.getPlayer());
		}
		
		if (looser != null)
		{
			resetStreak(looser.getPlayer());
		}
	}
	
	/**
	 * Counts one Olympiad win, handing out the streak confirmations on the way.
	 * @param player the winner, {@code null} when they already left
	 */
	private void countWin(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(1))
		{
			return;
		}
		
		final int wins = qs.getInt("undefeatable") + 1;
		qs.set("undefeatable", wins);
		switch (wins)
		{
			case 2:
			{
				if (!hasQuestItems(player, WIN_CONF_2))
				{
					giveItems(player, WIN_CONF_2, 1);
				}
				break;
			}
			case 5:
			{
				if (!hasQuestItems(player, WIN_CONF_5))
				{
					giveItems(player, WIN_CONF_5, 1);
				}
				break;
			}
			case 10:
			{
				if (!hasQuestItems(player, WIN_CONF_10))
				{
					giveItems(player, WIN_CONF_10, 1);
					qs.setCond(2);
				}
				break;
			}
		}
	}
	
	/**
	 * Wipes the win streak and the confirmations earned with it after a defeat.
	 * @param player the loser, {@code null} when they already left
	 */
	private void resetStreak(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(1))
		{
			return;
		}
		
		qs.unset("undefeatable");
		takeItems(player, WIN_CONF_2, -1);
		takeItems(player, WIN_CONF_5, -1);
		takeItems(player, WIN_CONF_10, -1);
	}
}
