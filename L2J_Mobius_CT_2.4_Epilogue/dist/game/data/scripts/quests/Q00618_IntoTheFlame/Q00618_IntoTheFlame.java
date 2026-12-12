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
package quests.Q00618_IntoTheFlame;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Into The Flame (618)
 * @author Mobius
 */
public class Q00618_IntoTheFlame extends Quest
{
	// NPCs
	private static final int KLEIN = 31540;
	private static final int HILDA = 31271;
	
	// Monsters: the chance out of 1000 of the ore dropping.
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(21274, 630);
		MONSTERS.put(21276, 630);
		MONSTERS.put(21282, 670);
		MONSTERS.put(21283, 670);
		MONSTERS.put(21284, 670);
		MONSTERS.put(21290, 710);
		MONSTERS.put(21291, 710);
		MONSTERS.put(21292, 710);
	}
	
	// Items
	private static final int VACUALITE_ORE = 7265;
	private static final int VACUALITE = 7266;
	private static final int VACUALITE_FLOATING_STONE = 7267;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int REQUIRED_COUNT = 50;
	
	public Q00618_IntoTheFlame()
	{
		super(618, "Into the Flame");
		addStartNpc(KLEIN);
		addTalkId(HILDA, KLEIN);
		addKillId(MONSTERS.keySet());
		registerQuestItems(VACUALITE_ORE, VACUALITE);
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
			case "31540-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "31540-05.html":
			{
				if (!qs.isCond(4) || !hasQuestItems(player, VACUALITE))
				{
					htmltext = "31540-03.htm";
				}
				else
				{
					giveItems(player, VACUALITE_FLOATING_STONE, 1);
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "31271-02.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "31271-05.html":
			{
				if ((getQuestItemsCount(player, VACUALITE_ORE) >= REQUIRED_COUNT) && qs.isCond(3))
				{
					takeItems(player, VACUALITE_ORE, -1);
					giveItems(player, VACUALITE, 1);
					qs.setCond(4, true);
					htmltext = event;
				}
				else
				{
					htmltext = "31271-03.html";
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
		if (npc.getId() == KLEIN)
		{
			if (qs.isCreated())
			{
				htmltext = (player.getLevel() < MIN_LEVEL) ? "31540-01.html" : "31540-02.htm";
			}
			else if (qs.isStarted())
			{
				htmltext = qs.isCond(4) ? "31540-04.html" : "31540-03.htm";
			}
		}
		else
		{
			switch (qs.getCond())
			{
				case 1:
				{
					htmltext = "31271-01.html";
					break;
				}
				case 2:
				{
					htmltext = "31271-03.html";
					break;
				}
				case 3:
				{
					htmltext = "31271-04.html";
					break;
				}
				case 4:
				{
					htmltext = "31271-06.html";
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		final Player member = getRandomPartyMember(player, 2);
		if (member == null)
		{
			return;
		}
		
		if ((getQuestItemsCount(member, VACUALITE_ORE) >= REQUIRED_COUNT) || (getRandom(1000) >= MONSTERS.get(npc.getId())))
		{
			return;
		}
		
		giveItems(member, VACUALITE_ORE, 1);
		if (getQuestItemsCount(member, VACUALITE_ORE) >= REQUIRED_COUNT)
		{
			getQuestState(member, false).setCond(3, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
