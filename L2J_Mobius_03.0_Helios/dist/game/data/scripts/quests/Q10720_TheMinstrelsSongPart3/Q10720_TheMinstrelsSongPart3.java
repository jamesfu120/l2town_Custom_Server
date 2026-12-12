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
package quests.Q10720_TheMinstrelsSongPart3;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 3 (10720)
 * @author Altur
 */
public class Q10720_TheMinstrelsSongPart3 extends Quest
{
	// NPCs
	private static final int MISO = 33956;
	private static final int NERUPA = 30370;
	
	// Item
	private static final int ARMS_OF_TIMINIEL_TELEPORT_SCROLL = 47055;
	
	// Location
	private static final Location ARMS_OF_TIMINIEL = new Location(215711, 79984, 824);
	
	// Misc
	private static final int MIN_LEVEL = 90;
	private static final int MAX_LEVEL = 92;
	
	public Q10720_TheMinstrelsSongPart3()
	{
		super(10720);
		addStartNpc(MISO);
		addTalkId(MISO, NERUPA);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, getNoQuestMsg(null));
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
			case "troubadour_nyangshire_q10720_02.htm":
			{
				// Retail serves this page on every visit while the memo state is unchanged, not only on the first one.
				if (!qs.isCreated() && !qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				if (qs.isCreated())
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "troubadour_nyangshire_q10720_03.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				htmltext = event;
				break;
			}
			case "troubadour_nyangshire_q10720_04.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "troubadour_nyangshire_q10720_05.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(2))
				{
					player.teleToLocation(ARMS_OF_TIMINIEL);
				}
				break;
			}
			case "nerupa_q10720_02.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				htmltext = event;
				break;
			}
			case "nerupa_q10720_03.htm":
			{
				if (!qs.isStarted() || !qs.isCond(2))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				addExpAndSp(player, 24144480, 27363);
				giveAdena(player, 55902, true);
				giveItems(player, ARMS_OF_TIMINIEL_TELEPORT_SCROLL, 5);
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
				if (npc.getId() == MISO)
				{
					htmltext = "troubadour_nyangshire_q10720_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail gates the pages of this state on the same level band as the start condition.
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				if (npc.getId() == MISO)
				{
					htmltext = qs.isCond(1) ? "troubadour_nyangshire_q10720_01.htm" : "troubadour_nyangshire_q10720_05.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "nerupa_q10720_01.htm";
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
}
