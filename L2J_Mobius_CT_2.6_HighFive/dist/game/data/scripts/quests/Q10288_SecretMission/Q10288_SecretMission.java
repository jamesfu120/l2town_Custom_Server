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
package quests.Q10288_SecretMission;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Secret Mission (10288)
 * @author Mobius
 */
public class Q10288_SecretMission extends Quest
{
	// NPCs
	private static final int DOMINIC = 31350;
	private static final int AQUILANI = 32780;
	private static final int GREYMORE = 32757;
	
	// Item
	private static final int LETTER = 15529;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	// Location
	private static final Location TELEPORT = new Location(118833, -80589, -2688);
	
	public Q10288_SecretMission()
	{
		super(10288);
		addStartNpc(AQUILANI, DOMINIC);
		addFirstTalkId(AQUILANI);
		addTalkId(DOMINIC, GREYMORE, AQUILANI);
		registerQuestItems(LETTER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "31350-02.html":
			case "31350-04.htm":
			{
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "31350-03.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				// Dominic sizes the recruit up before he says anything useful.
				return (player.getLevel() >= MIN_LEVEL) ? event : "31350-02b.html";
			}
			case "31350-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, LETTER, 1);
				return event;
			}
			case "32780-02.html":
			{
				return (qs.isCond(1) && hasQuestItems(player, LETTER)) ? event : null;
			}
			case "32780-03.html":
			{
				if (!qs.isCond(1) || !hasQuestItems(player, LETTER))
				{
					return null;
				}
				
				qs.setCond(2, true);
				return event;
			}
			case "32780-06.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "32757-02.html":
			{
				return (qs.isCond(2) && hasQuestItems(player, LETTER)) ? event : null;
			}
			case "32757-03.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, LETTER))
				{
					return null;
				}
				
				giveAdena(player, 106583, true);
				addExpAndSp(player, 417788, 46320);
				qs.exitQuest(false, true);
				return event;
			}
			case "teleport":
			{
				if ((npc.getId() == AQUILANI) && qs.isCompleted())
				{
					player.teleToLocation(TELEPORT);
				}
				
				return null;
			}
		}
		
		return null;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		
		// dialog only changes when you talk to Aquilani after quest completion
		if ((qs != null) && qs.isCompleted())
		{
			return "32780-05.html";
		}
		
		return "32780.html";
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case DOMINIC:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = "31350-01.htm";
						break;
					}
					case State.STARTED:
					{
						if (qs.isCond(1))
						{
							htmltext = "31350-06.html";
						}
						break;
					}
					case State.COMPLETED:
					{
						htmltext = "31350-07.html";
						break;
					}
				}
				break;
			}
			case AQUILANI:
			{
				if (qs.isCond(1) && hasQuestItems(player, LETTER))
				{
					htmltext = "32780-01.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "32780-04.html";
				}
				break;
			}
			case GREYMORE:
			{
				if (qs.isStarted() && qs.isCond(2) && hasQuestItems(player, LETTER))
				{
					return "32757-01.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
