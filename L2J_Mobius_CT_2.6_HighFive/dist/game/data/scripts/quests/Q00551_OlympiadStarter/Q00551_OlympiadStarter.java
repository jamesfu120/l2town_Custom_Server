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
package quests.Q00551_OlympiadStarter;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.olympiad.CompetitionType;
import org.l2jmobius.gameserver.mechanics.olympiad.Participant;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Olympiad Starter (551)
 * @author Mobius
 */
public class Q00551_OlympiadStarter extends Quest
{
	private static final int MANAGER = 31688;
	
	private static final int CERT_3 = 17238;
	private static final int CERT_5 = 17239;
	private static final int CERT_10 = 17240;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	private static final int OLY_CHEST = 17169;
	private static final int MEDAL_OF_GLORY = 21874;
	
	public Q00551_OlympiadStarter()
	{
		super(551);
		addStartNpc(MANAGER);
		addTalkId(MANAGER);
		registerQuestItems(CERT_3, CERT_5, CERT_10);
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
		
		switch (event)
		{
			case "31688-02.htm":
			{
				break;
			}
			case "31688-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !player.isNoble())
				{
					return null;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				qs.setMemoStateEx(1, 0);
				break;
			}
			case "31688-04.html":
			{
				// Retail cashes the partial reward in one step: both certificates pay two chests and
				// two medals, the three match certificate alone pays a single chest.
				if (!qs.isStarted() || !hasQuestItems(player, CERT_3))
				{
					return null;
				}
				
				takeItems(player, CERT_3, -1);
				if (hasQuestItems(player, CERT_5))
				{
					takeItems(player, CERT_5, -1);
					giveItems(player, OLY_CHEST, 2);
					giveItems(player, MEDAL_OF_GLORY, 2);
				}
				else
				{
					giveItems(player, OLY_CHEST, 1);
				}
				
				qs.exitQuest(QuestFinishType.DAILY, true);
				break;
			}
			default:
			{
				return null;
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if ((player.getLevel() < MIN_LEVEL) || !player.isNoble())
		{
			return "31688-00.htm";
		}
		
		if (qs.isCompleted())
		{
			if (!qs.isNowAvailable())
			{
				return "31688-05.html";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			return "31688-01.htm";
		}
		
		String htmltext = getNoQuestMsg(player);
		if (qs.isMemoState(1))
		{
			htmltext = hasAtLeastOneQuestItem(player, CERT_3, CERT_5, CERT_10) ? "31688-07.html" : "31688-06.html";
		}
		else if (qs.isMemoState(2) && hasQuestItems(player, CERT_3, CERT_5, CERT_10))
		{
			giveItems(player, OLY_CHEST, 4);
			giveItems(player, MEDAL_OF_GLORY, 5);
			qs.exitQuest(QuestFinishType.DAILY, true);
			htmltext = "31688-04.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onOlympiadMatchFinish(Participant winner, Participant looser, CompetitionType type)
	{
		if (winner != null)
		{
			countMatch(winner.getPlayer());
		}
		
		if (looser != null)
		{
			countMatch(looser.getPlayer());
		}
	}
	
	/**
	 * Counts one finished Olympiad match, handing out the participation certificates on the way.
	 * @param player the participant, {@code null} when they already left
	 */
	private void countMatch(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isMemoState(1))
		{
			return;
		}
		
		final int matches = qs.getMemoStateEx(1);
		if (matches > 9)
		{
			return;
		}
		
		qs.setMemoStateEx(1, matches + 1);
		if (matches == 9)
		{
			qs.setMemoState(2);
			qs.setCond(2, true);
			giveItems(player, CERT_10, 1);
			return;
		}
		
		if (matches == 2)
		{
			giveItems(player, CERT_3, 1);
		}
		else if (matches == 4)
		{
			giveItems(player, CERT_5, 1);
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
