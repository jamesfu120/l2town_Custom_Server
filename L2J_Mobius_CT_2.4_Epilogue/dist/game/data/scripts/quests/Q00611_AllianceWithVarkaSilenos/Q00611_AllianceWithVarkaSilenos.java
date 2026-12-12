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
package quests.Q00611_AllianceWithVarkaSilenos;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Alliance with Varka Silenos (611)
 * @author Mobius
 */
public class Q00611_AllianceWithVarkaSilenos extends Quest
{
	// NPC
	private static final int NARAN_ASHANUK = 31378;
	
	// Items
	private static final int KETRA_BADGE_SOLDIER = 7226;
	private static final int KETRA_BADGE_OFFICER = 7227;
	private static final int KETRA_BADGE_CAPTAIN = 7228;
	private static final int VALOR_FEATHER = 7229;
	private static final int WISDOM_FEATHER = 7230;
	private static final int[] KETRA_MARKS =
	{
		7211, // Mark of Ketra's Alliance - Level 1
		7212, // Mark of Ketra's Alliance - Level 2
		7213, // Mark of Ketra's Alliance - Level 3
		7214, // Mark of Ketra's Alliance - Level 4
		7215, // Mark of Ketra's Alliance - Level 5
	};
	private static final int[] VARKA_MARKS =
	{
		7221, // Mark of Varka's Alliance - Level 1
		7222, // Mark of Varka's Alliance - Level 2
		7223, // Mark of Varka's Alliance - Level 3
		7224, // Mark of Varka's Alliance - Level 4
		7225, // Mark of Varka's Alliance - Level 5
	};
	
	// Misc
	private static final int MIN_LEVEL = 74;
	private static final int[] SOLDIER_BADGE_COUNT =
	{
		100, // cond 1
		200, // cond 2
		300, // cond 3
		300, // cond 4
		400, // cond 5
	};
	private static final int[] OFFICER_BADGE_COUNT =
	{
		0, // cond 1
		100, // cond 2
		200, // cond 3
		300, // cond 4
		400, // cond 5
	};
	private static final int[] CAPTAIN_BADGE_COUNT =
	{
		0, // cond 1
		0, // cond 2
		100, // cond 3
		200, // cond 4
		200, // cond 5
	};
	
	// Monsters
	// Chance out of 1000, the cond the badge starts dropping at, then the badge itself.
	private static final Map<Integer, int[]> MOBS = new HashMap<>();
	static
	{
		// @formatter:off
		MOBS.put(21324, new int[] { 500, 1, KETRA_BADGE_SOLDIER }); // Ketra Orc Footman
		MOBS.put(21325, new int[] { 500, 1, KETRA_BADGE_SOLDIER }); // Ketra's War Hound
		MOBS.put(21327, new int[] { 509, 1, KETRA_BADGE_SOLDIER }); // Ketra Orc Raider
		MOBS.put(21328, new int[] { 521, 1, KETRA_BADGE_SOLDIER }); // Ketra Orc Scout
		MOBS.put(21329, new int[] { 519, 1, KETRA_BADGE_SOLDIER }); // Ketra Orc Shaman
		MOBS.put(21331, new int[] { 500, 2, KETRA_BADGE_OFFICER }); // Ketra Orc Warrior
		MOBS.put(21332, new int[] { 500, 2, KETRA_BADGE_OFFICER }); // Ketra Orc Lieutenant
		MOBS.put(21334, new int[] { 509, 2, KETRA_BADGE_OFFICER }); // Ketra Orc Medium
		MOBS.put(21335, new int[] { 518, 2, KETRA_BADGE_OFFICER }); // Ketra Orc Elite Soldier
		MOBS.put(21336, new int[] { 518, 2, KETRA_BADGE_OFFICER }); // Ketra Orc White Captain
		MOBS.put(21338, new int[] { 527, 2, KETRA_BADGE_OFFICER }); // Ketra Orc Seer
		MOBS.put(21339, new int[] { 500, 3, KETRA_BADGE_CAPTAIN }); // Ketra Orc General
		MOBS.put(21340, new int[] { 500, 3, KETRA_BADGE_CAPTAIN }); // Ketra Orc Battalion Commander
		MOBS.put(21342, new int[] { 508, 3, KETRA_BADGE_CAPTAIN }); // Ketra Orc Grand Seer
		MOBS.put(21343, new int[] { 628, 2, KETRA_BADGE_OFFICER }); // Ketra Commander
		MOBS.put(21344, new int[] { 604, 2, KETRA_BADGE_OFFICER }); // Ketra Elite Guard
		MOBS.put(21345, new int[] { 627, 3, KETRA_BADGE_CAPTAIN }); // Ketra's Head Shaman
		MOBS.put(21346, new int[] { 604, 3, KETRA_BADGE_CAPTAIN }); // Ketra's Head Guard
		MOBS.put(21347, new int[] { 649, 3, KETRA_BADGE_CAPTAIN }); // Ketra Prophet
		MOBS.put(21348, new int[] { 626, 3, KETRA_BADGE_CAPTAIN }); // Prophet's Guard
		MOBS.put(21349, new int[] { 626, 3, KETRA_BADGE_CAPTAIN }); // Prophet's Aide
		// @formatter:on
	}
	
	public Q00611_AllianceWithVarkaSilenos()
	{
		super(611, "Alliance with Varka Silenos");
		addStartNpc(NARAN_ASHANUK);
		addTalkId(NARAN_ASHANUK);
		addKillId(MOBS.keySet());
		registerQuestItems(KETRA_BADGE_CAPTAIN, KETRA_BADGE_OFFICER, KETRA_BADGE_SOLDIER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "31378-12a.html":
			case "31378-12b.html":
			case "31378-25.html":
			{
				break;
			}
			case "31378-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				if (hasAtLeastOneQuestItem(player, KETRA_MARKS))
				{
					return "31378-03.htm";
				}
				
				qs.setState(State.STARTED);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
				for (int i = 0; i < VARKA_MARKS.length; i++)
				{
					if (hasQuestItems(player, VARKA_MARKS[i]))
					{
						qs.setCond(i + 2);
						return "31378-0" + (i + 5) + ".htm";
					}
				}
				
				qs.setCond(1);
				break;
			}
			case "31378-12.html":
			{
				if (!qs.isCond(1) || (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[0]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, KETRA_BADGE_SOLDIER, -1);
				giveItems(player, VARKA_MARKS[0], 1);
				qs.setCond(2, true);
				break;
			}
			case "31378-15.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, VARKA_MARKS[0]) || (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[1]) || (getQuestItemsCount(player, KETRA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[1]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, KETRA_BADGE_SOLDIER, KETRA_BADGE_OFFICER, VARKA_MARKS[0]);
				giveItems(player, VARKA_MARKS[1], 1);
				qs.setCond(3, true);
				break;
			}
			case "31378-18.html":
			{
				if (!qs.isCond(3) || !hasQuestItems(player, VARKA_MARKS[1]) || (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[2]) || (getQuestItemsCount(player, KETRA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[2]) || (getQuestItemsCount(player, KETRA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[2]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, KETRA_BADGE_SOLDIER, KETRA_BADGE_OFFICER, KETRA_BADGE_CAPTAIN, VARKA_MARKS[1]);
				giveItems(player, VARKA_MARKS[2], 1);
				qs.setCond(4, true);
				break;
			}
			case "31378-21.html":
			{
				if (!qs.isCond(4) || !hasQuestItems(player, VARKA_MARKS[2], VALOR_FEATHER) || (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[3]) || (getQuestItemsCount(player, KETRA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[3]) || (getQuestItemsCount(player, KETRA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[3]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, KETRA_BADGE_SOLDIER, KETRA_BADGE_OFFICER, KETRA_BADGE_CAPTAIN, VALOR_FEATHER, VARKA_MARKS[2]);
				giveItems(player, VARKA_MARKS[3], 1);
				qs.setCond(5, true);
				break;
			}
			case "31378-26.html":
			{
				if (!qs.isCond(6))
				{
					return null;
				}
				
				takeItems(player, -1, VARKA_MARKS);
				takeItems(player, -1, VALOR_FEATHER, WISDOM_FEATHER);
				qs.exitQuest(true, true);
				break;
			}
			default:
			{
				htmltext = null;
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
			return (player.getLevel() >= MIN_LEVEL) ? "31378-01.htm" : "31378-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = getNoQuestMsg(player);
		switch (qs.getCond())
		{
			case 1:
			{
				htmltext = (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[0]) ? "31378-11.html" : "31378-10.html";
				break;
			}
			case 2:
			{
				htmltext = (hasQuestItems(player, VARKA_MARKS[0]) && (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[1]) && (getQuestItemsCount(player, KETRA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[1])) ? "31378-14.html" : "31378-13.html";
				break;
			}
			case 3:
			{
				htmltext = (hasQuestItems(player, VARKA_MARKS[1]) && (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[2]) && (getQuestItemsCount(player, KETRA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[2]) && (getQuestItemsCount(player, KETRA_BADGE_CAPTAIN) >= CAPTAIN_BADGE_COUNT[2])) ? "31378-17.html" : "31378-16.html";
				break;
			}
			case 4:
			{
				htmltext = (hasQuestItems(player, VARKA_MARKS[2], VALOR_FEATHER) && (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[3]) && (getQuestItemsCount(player, KETRA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[3]) && (getQuestItemsCount(player, KETRA_BADGE_CAPTAIN) >= CAPTAIN_BADGE_COUNT[3])) ? "31378-20.html" : "31378-19.html";
				break;
			}
			case 5:
			{
				if (!hasQuestItems(player, VARKA_MARKS[3]) || !hasQuestItems(player, WISDOM_FEATHER) || (getQuestItemsCount(player, KETRA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[4]) || (getQuestItemsCount(player, KETRA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[4]) || (getQuestItemsCount(player, KETRA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[4]))
				{
					return "31378-22.html";
				}
				
				qs.setCond(6, true);
				takeItems(player, -1, KETRA_BADGE_SOLDIER, KETRA_BADGE_OFFICER, KETRA_BADGE_CAPTAIN, WISDOM_FEATHER, VARKA_MARKS[3]);
				giveItems(player, VARKA_MARKS[4], 1);
				htmltext = "31378-23.html";
				break;
			}
			case 6:
			{
				if (hasQuestItems(player, VARKA_MARKS[4]))
				{
					htmltext = "31378-24.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player member = getRandomPartyMemberState(killer, State.STARTED);
		if (member == null)
		{
			return;
		}
		
		final QuestState qs = getQuestState(member, false);
		final int[] info = MOBS.get(npc.getId());
		final int cond = qs.getCond();
		final int badgeId = info[2];
		if ((cond >= info[1]) && (cond < 6) && canGetItem(qs, badgeId) && (getRandom(1000) < info[0]))
		{
			giveItems(member, badgeId, 1);
		}
	}
	
	private boolean canGetItem(QuestState qs, int itemId)
	{
		int count = 0;
		switch (itemId)
		{
			case KETRA_BADGE_SOLDIER:
			{
				count = SOLDIER_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
			case KETRA_BADGE_OFFICER:
			{
				count = OFFICER_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
			case KETRA_BADGE_CAPTAIN:
			{
				count = CAPTAIN_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
		}
		
		return getQuestItemsCount(qs.getPlayer(), itemId) < count;
	}
}
