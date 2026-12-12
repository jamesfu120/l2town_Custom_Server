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
package quests.Q00278_HomeSecurity;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Home Security (278)
 * @author malyelfik, Mobius
 */
public class Q00278_HomeSecurity extends Quest
{
	// NPC
	private static final int TUNATUN = 31537;
	
	// Monsters
	private static final int FARM_RAVAGER = 18905;
	private static final int FARM_BANDIT = 18906;
	private static final int BEAST_DEVOURER = 18907;
	
	// Items
	private static final int SEL_MAHUM_MANE = 15531;
	
	// Rewards
	private static final int ENCHANT_WEAPON_S = 959;
	private static final int ENCHANT_ARMOR_S = 960;
	private static final int HIGH_GRADE_WATER_ORE = 9553;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int SEL_MAHUM_MANE_COUNT = 300;
	
	public Q00278_HomeSecurity()
	{
		super(278);
		addStartNpc(TUNATUN);
		addTalkId(TUNATUN);
		addKillId(FARM_RAVAGER, FARM_BANDIT, BEAST_DEVOURER);
		registerQuestItems(SEL_MAHUM_MANE);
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
			case "31537-02.htm":
			{
				if (qs.isCreated())
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "31537-02.htm" : "31537-03.html";
				}
				break;
			}
			case "31537-04.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31537-07.html":
			{
				// Retail pays out only on cond 2 with the full three hundred manes in hand.
				if (!qs.isCond(2) || (getQuestItemsCount(player, SEL_MAHUM_MANE) < SEL_MAHUM_MANE_COUNT))
				{
					break;
				}
				
				final int roll = getRandom(100);
				if (roll < 10)
				{
					giveItems(player, ENCHANT_ARMOR_S, 1);
				}
				else if (roll < 19)
				{
					giveItems(player, ENCHANT_ARMOR_S, 2);
				}
				else if (roll < 27)
				{
					giveItems(player, ENCHANT_ARMOR_S, 3);
				}
				else if (roll < 34)
				{
					giveItems(player, ENCHANT_ARMOR_S, 4);
				}
				else if (roll < 40)
				{
					giveItems(player, ENCHANT_ARMOR_S, 5);
				}
				else if (roll < 45)
				{
					giveItems(player, ENCHANT_ARMOR_S, 6);
				}
				else if (roll < 49)
				{
					giveItems(player, ENCHANT_ARMOR_S, 7);
				}
				else if (roll < 52)
				{
					giveItems(player, ENCHANT_ARMOR_S, 8);
				}
				else if (roll < 54)
				{
					giveItems(player, ENCHANT_ARMOR_S, 9);
				}
				else if (roll < 55)
				{
					giveItems(player, ENCHANT_ARMOR_S, 10);
				}
				else if (roll < 75)
				{
					giveItems(player, HIGH_GRADE_WATER_ORE, 1);
				}
				else if (roll < 90)
				{
					giveItems(player, HIGH_GRADE_WATER_ORE, 2);
				}
				else
				{
					giveItems(player, ENCHANT_WEAPON_S, 1);
				}
				
				qs.exitQuest(true, true);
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
		if (qs.isCreated())
		{
			return "31537-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in page on the mane count alone, not on the cond.
		return (getQuestItemsCount(player, SEL_MAHUM_MANE) >= SEL_MAHUM_MANE_COUNT) ? "31537-05.html" : "31537-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Retail registers the killer three times against one entry per party member, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(player, 1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		// The ravager yields a handful of manes, the other two only one and rarely.
		if (npc.getId() == FARM_RAVAGER)
		{
			final int itemCount = (getRandom(1000) < 486) ? getRandom(6) + 1 : getRandom(5) + 1;
			if (giveItemRandomly(qs.getPlayer(), npc, SEL_MAHUM_MANE, itemCount, SEL_MAHUM_MANE_COUNT, 1, true))
			{
				qs.setCond(2, true);
			}
			return;
		}
		
		if (giveItemRandomly(qs.getPlayer(), npc, SEL_MAHUM_MANE, 1, SEL_MAHUM_MANE_COUNT, 0.085, true))
		{
			qs.setCond(2, true);
		}
	}
}
