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
package quests.Q10284_AcquisitionOfDivineSword;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10283_RequestOfIceMerchant.Q10283_RequestOfIceMerchant;

/**
 * Acquisition of Divine Sword (10284)
 * @author Mobius
 */
public class Q10284_AcquisitionOfDivineSword extends Quest
{
	// NPCs
	private static final int RAFFORTY = 32020;
	private static final int KRUN = 32653;
	private static final int TARUN = 32654;
	private static final int JINIA = 32760;
	
	// Item
	private static final int COLD_RESISTANCE_POTION = 15514;
	
	// Location
	private static final Location EXIT_LOC = new Location(113793, -109342, -845, 0);
	
	// Jinia names the tales still untold, so her page depends on which of the three she has given.
	private static final String[] TOLD =
	{
		"", // none
		"a", // the Ice Queen
		"b", // the guild
		"f", // the Ice Queen and the guild
		"c", // the sword
		"e", // the Ice Queen and the sword
		"d", // the guild and the sword
		"g" // all three
	};
	
	public Q10284_AcquisitionOfDivineSword()
	{
		super(10284);
		addStartNpc(RAFFORTY);
		addTalkId(RAFFORTY, JINIA, TARUN, KRUN);
		registerQuestItems(COLD_RESISTANCE_POTION);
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
			case "32020-02.html":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				return event;
			}
			case "32020-03.html":
			case "32760-02a.html":
			case "32760-02b.html":
			case "32760-03a.html":
			case "32760-03b.html":
			case "32760-04a.html":
			case "32760-04b.html":
			{
				return qs.isMemoState(1) ? event : null;
			}
			case "32760-02c.html":
			{
				return heard(qs, "ex1", event);
			}
			case "32760-03c.html":
			{
				return heard(qs, "ex2", event);
			}
			case "32760-04c.html":
			{
				return heard(qs, "ex3", event);
			}
			case "another_story":
			{
				if (!qs.isMemoState(1))
				{
					return null;
				}
				
				final int told = story(qs);
				return told == 0 ? null : "32760-05" + TOLD[told] + ".html";
			}
			case "32760-06.html":
			{
				return (qs.isMemoState(1) && (story(qs) == 7)) ? event : null;
			}
			case "32760-07.html":
			{
				if (!qs.isMemoState(1) || (story(qs) != 7))
				{
					return null;
				}
				
				qs.unset("ex1");
				qs.unset("ex2");
				qs.unset("ex3");
				qs.setCond(3, true);
				qs.setMemoState(2);
				
				final Instance world = InstanceManager.getInstance().getPlayerInstance(player, true);
				if (world != null)
				{
					world.finishInstance(0);
				}
				
				return event;
			}
			case "exit_instance":
			{
				if (qs.isMemoState(2))
				{
					player.teleToLocation(EXIT_LOC, 0);
				}
				
				return null;
			}
			case "32654-02.html":
			case "32654-03.html":
			case "32653-02.html":
			case "32653-03.html":
			{
				return qs.isMemoState(2) ? event : null;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (qs.isCompleted())
		{
			return npcId == RAFFORTY ? "32020-05.html" : getNoQuestMsg(player);
		}
		
		if (qs.isCreated())
		{
			if (npcId != RAFFORTY)
			{
				return getNoQuestMsg(player);
			}
			
			return canStart(player) ? "32020-01.htm" : "32020-04.html";
		}
		
		switch (npcId)
		{
			case RAFFORTY:
			{
				if (qs.isMemoState(1))
				{
					return "32020-06.html";
				}
				
				return qs.isMemoState(2) ? "32020-07.html" : getNoQuestMsg(player);
			}
			case JINIA:
			{
				if (!qs.isMemoState(1))
				{
					return getNoQuestMsg(player);
				}
				
				return "32760-01" + TOLD[story(qs)] + ".html";
			}
			case KRUN:
			{
				return mineGuard(qs, player, "32653-01.html", "32653-04.html");
			}
			case TARUN:
			{
				return mineGuard(qs, player, "32654-01.html", "32654-04.html");
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	private String mineGuard(QuestState qs, Player player, String directions, String reward)
	{
		if (qs.isMemoState(2))
		{
			return directions;
		}
		
		if (!qs.isMemoState(3))
		{
			return getNoQuestMsg(player);
		}
		
		giveAdena(player, 296425, true);
		addExpAndSp(player, 921805, 82230);
		qs.exitQuest(false, true);
		return reward;
	}
	
	private static String heard(QuestState qs, String tale, String page)
	{
		if (!qs.isMemoState(1))
		{
			return null;
		}
		
		qs.set(tale, 1);
		return page;
	}
	
	/**
	 * @param qs the quest state to read the three tale flags from
	 * @return an index into {@link #TOLD}, 1 for the Ice Queen, 2 for the guild and 4 for the sword
	 */
	private static int story(QuestState qs)
	{
		return qs.getInt("ex1") + (qs.getInt("ex2") * 2) + (qs.getInt("ex3") * 4);
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10283_RequestOfIceMerchant.class.getSimpleName());
		return (player.getLevel() >= 82) && (previous != null) && previous.isCompleted();
	}
}
