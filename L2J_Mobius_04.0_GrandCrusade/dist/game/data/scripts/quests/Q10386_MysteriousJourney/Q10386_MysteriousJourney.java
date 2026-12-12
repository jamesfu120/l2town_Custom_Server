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
package quests.Q10386_MysteriousJourney;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.enums.Movie;

/**
 * Mysterious Journey (10386)
 * @author St3eT, Mobius
 */
public class Q10386_MysteriousJourney extends Quest
{
	// NPCs
	private static final int TAPOY = 30499;
	private static final int HESED = 33780;
	private static final int SEAL_WATCHMAN = 33797;
	private static final int VERNA = 33796;
	
	// Items
	private static final int VACCINE_BOX = 36073; // Vaccine Box
	private static final int EWR = 17526; // Scroll: Enchant Weapon (R-grade)
	
	// Misc
	private static final int MIN_LEVEL = 93;
	
	public Q10386_MysteriousJourney()
	{
		super(10386);
		addStartNpc(TAPOY);
		addTalkId(TAPOY, HESED, SEAL_WATCHMAN, VERNA);
		registerQuestItems(VACCINE_BOX);
		addCondMinLevel(MIN_LEVEL, "30499-05.htm");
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
			case "30499-02.htm":
			case "33780-02.html":
			case "33780-03.html":
			case "33797-02.html":
			case "33796-02.html":
			{
				htmltext = event;
				break;
			}
			case "30499-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, VACCINE_BOX, 1);
				playMovie(player, Movie.SC_SOULISLAND_QUEST);
				htmltext = event;
				break;
			}
			case "33780-04.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "33797-03.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (qs.isCond(2))
				{
					qs.setCond(0);
					qs.setCond(3, true);
					takeItems(player, VACCINE_BOX, -1);
					htmltext = event;
				}
				break;
			}
			case "33796-03.html":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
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
				if (npc.getId() == TAPOY)
				{
					htmltext = "30499-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case TAPOY:
					{
						if (qs.isCond(1))
						{
							htmltext = "30499-04.html";
						}
						break;
					}
					case HESED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "33780-01.html";
								break;
							}
							case 2:
							{
								htmltext = "33780-05.html";
								break;
							}
							case 4:
							{
								giveAdena(player, 58_707, true);
								giveItems(player, EWR, 1);
								if (player.getLevel() >= MIN_LEVEL)
								{
									addExpAndSp(player, 27_244_350, 6_538);
								}
								
								qs.exitQuest(false, true);
								htmltext = "33780-06.html";
								break;
							}
						}
						break;
					}
					case SEAL_WATCHMAN:
					{
						if (qs.isCond(2))
						{
							htmltext = "33797-01.html";
						}
						else if (qs.isCond(3))
						{
							htmltext = "33797-03.html";
						}
						break;
					}
					case VERNA:
					{
						if (qs.isCond(3))
						{
							htmltext = "33796-01.html";
						}
						else if (qs.isCond(4))
						{
							htmltext = "33796-04.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == TAPOY)
				{
					htmltext = "30499-06.html";
				}
				else if (npc.getId() == HESED)
				{
					htmltext = "33780-07.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
