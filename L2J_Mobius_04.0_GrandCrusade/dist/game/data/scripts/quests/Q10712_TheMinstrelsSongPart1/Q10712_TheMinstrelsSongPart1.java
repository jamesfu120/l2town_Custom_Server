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
package quests.Q10712_TheMinstrelsSongPart1;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 1 (10712)
 * @author Altur
 */
public class Q10712_TheMinstrelsSongPart1 extends Quest
{
	// NPCs
	private static final int LIBERATTO = 33955;
	private static final int HADEL = 33344;
	private static final int VOLLODOS = 30137;
	private static final int KARTIA_RESEARCHER = 33647;
	private static final int TULESIR = 33958;
	
	// Items
	private static final int HARNAK_UNDERGROUND_RUINS_TELEPORT_SCROLL = 47056;
	private static final int BLOODY_SWAMPLAND_TELEPORT_SCROLL = 47057;
	private static final int KARTIAS_LABYRINTH_TELEPORT_SCROLL = 47058;
	
	// Locations
	private static final Location YE_SAGIRA_EXPLORATION_ZONE = new Location(-116205, 236409, -3088);
	private static final Location BLOODY_SWAMPLAND = new Location(-15801, 30787, -3624);
	private static final Location TOWN_OF_ADEN = new Location(147539, 27361, -2160);
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int MAX_LEVEL = 87;
	
	public Q10712_TheMinstrelsSongPart1()
	{
		super(10712);
		addStartNpc(LIBERATTO);
		addTalkId(LIBERATTO, HADEL, VOLLODOS, KARTIA_RESEARCHER, TULESIR);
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
			case "troubadour_riberado_q10712_02.htm":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // Journal step 1 is the invitation itself, delivered outside this quest, so it opens on step 2.
				htmltext = event;
				break;
			}
			case "troubadour_riberado_q10712_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(2))
				{
					player.teleToLocation(YE_SAGIRA_EXPLORATION_ZONE);
				}
				break;
			}
			case "hadel_q10712_02.htm":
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
				
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "hadel_q10712_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(3))
				{
					player.teleToLocation(BLOODY_SWAMPLAND);
				}
				break;
			}
			case "vollodos_q10712_02.htm":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				qs.setCond(4, true);
				htmltext = event;
				break;
			}
			case "vollodos_q10712_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(4))
				{
					player.teleToLocation(TOWN_OF_ADEN);
				}
				break;
			}
			case "agent_cartia_aden_q10712_02.htm":
			{
				if (!qs.isCond(4))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				// The Kartia Researcher and Tulesir both stand in the Town of Aden, so retail sends the player up the stairs on foot.
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "troubadour_borematue_q10712_03.htm":
			{
				if (!qs.isStarted() || !qs.isCond(5))
				{
					break;
				}
				
				if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				addExpAndSp(player, 8656128, 10386);
				giveAdena(player, 50508, true);
				giveItems(player, HARNAK_UNDERGROUND_RUINS_TELEPORT_SCROLL, 5);
				giveItems(player, BLOODY_SWAMPLAND_TELEPORT_SCROLL, 5);
				giveItems(player, KARTIAS_LABYRINTH_TELEPORT_SCROLL, 5);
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
				if (npc.getId() == LIBERATTO)
				{
					htmltext = "troubadour_riberado_q10712_01.htm";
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
				
				switch (npc.getId())
				{
					case LIBERATTO:
					{
						if (qs.isCond(2))
						{
							htmltext = "troubadour_riberado_q10712_03.htm";
						}
						break;
					}
					case HADEL:
					{
						if (qs.isCond(2))
						{
							htmltext = "hadel_q10712_01.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "hadel_q10712_03.htm";
						}
						break;
					}
					case VOLLODOS:
					{
						if (qs.isCond(3))
						{
							htmltext = "vollodos_q10712_01.htm";
						}
						else if (qs.isCond(4))
						{
							htmltext = "vollodos_q10712_03.htm";
						}
						break;
					}
					case KARTIA_RESEARCHER:
					{
						if (qs.isCond(4))
						{
							htmltext = "agent_cartia_aden_q10712_01.htm";
						}
						else if (qs.isCond(5))
						{
							htmltext = "agent_cartia_aden_q10712_03.htm";
						}
						break;
					}
					case TULESIR:
					{
						// Retail keeps a page of its own for the player who reaches Tulesir before the round of visits is over.
						htmltext = qs.isCond(5) ? "troubadour_borematue_q10712_02.htm" : "troubadour_borematue_q10712_01.htm";
						break;
					}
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
