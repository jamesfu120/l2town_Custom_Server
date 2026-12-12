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
package quests.Q00552_OlympiadVeteran;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.olympiad.CompetitionType;
import org.l2jmobius.gameserver.mechanics.olympiad.Participant;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Olympiad Veteran (552)
 * @author Mobius
 */
public class Q00552_OlympiadVeteran extends Quest
{
	// NPC
	private static final int MANAGER = 31688;
	
	// Items
	private static final int TEAM_EVENT_CERTIFICATE = 17241;
	private static final int CLASS_FREE_BATTLE_CERTIFICATE = 17242;
	private static final int CLASS_BATTLE_CERTIFICATE = 17243;
	private static final int OLY_CHEST = 17169;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int MATCHES_PER_CERTIFICATE = 5;
	
	public Q00552_OlympiadVeteran()
	{
		super(552);
		addStartNpc(MANAGER);
		addTalkId(MANAGER);
		registerQuestItems(TEAM_EVENT_CERTIFICATE, CLASS_FREE_BATTLE_CERTIFICATE, CLASS_BATTLE_CERTIFICATE);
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
		
		if (!event.equalsIgnoreCase("31688-04.html"))
		{
			return null;
		}
		
		// Retail pays one chest per certificate held, and only below the full set of three.
		final long count = certificateCount(player);
		if (!qs.isStarted() || (count < 1) || (count > 2))
		{
			return null;
		}
		
		giveItems(player, OLY_CHEST, count);
		qs.exitQuest(QuestFinishType.DAILY, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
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
		else if (qs.isStarted())
		{
			final long count = certificateCount(player);
			if (count == 3)
			{
				htmltext = "31688-04.html";
				giveItems(player, OLY_CHEST, 3);
				qs.exitQuest(QuestFinishType.DAILY, true);
			}
			else
			{
				htmltext = "31688-s" + count + ".html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onOlympiadMatchFinish(Participant winner, Participant looser, CompetitionType type)
	{
		if (winner != null)
		{
			countMatch(winner.getPlayer(), type);
		}
		
		if (looser != null)
		{
			countMatch(looser.getPlayer(), type);
		}
	}
	
	/**
	 * Counts one finished Olympiad match of the given type and hands out its certificate at five matches.
	 * @param player the participant, {@code null} when they already left
	 * @param type the competition the match was fought under
	 */
	private void countMatch(Player player, CompetitionType type)
	{
		if (player == null)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final String counter;
		final int certificate;
		switch (type)
		{
			case CLASSED:
			{
				counter = "classed";
				certificate = CLASS_BATTLE_CERTIFICATE;
				break;
			}
			case NON_CLASSED:
			{
				counter = "nonclassed";
				certificate = CLASS_FREE_BATTLE_CERTIFICATE;
				break;
			}
			case TEAMS:
			{
				counter = "teams";
				certificate = TEAM_EVENT_CERTIFICATE;
				break;
			}
			default:
			{
				return;
			}
		}
		
		final int matches = qs.getInt(counter) + 1;
		qs.set(counter, matches);
		if ((matches == MATCHES_PER_CERTIFICATE) && !hasQuestItems(player, certificate))
		{
			giveItems(player, certificate, 1);
		}
	}
	
	/**
	 * @param player the player to inspect
	 * @return how many of the three participation certificates the player holds
	 */
	private static long certificateCount(Player player)
	{
		return getQuestItemsCount(player, TEAM_EVENT_CERTIFICATE) + getQuestItemsCount(player, CLASS_FREE_BATTLE_CERTIFICATE) + getQuestItemsCount(player, CLASS_BATTLE_CERTIFICATE);
	}
}
