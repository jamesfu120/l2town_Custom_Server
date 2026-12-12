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
package quests.Q00605_AllianceWithKetraOrcs;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Alliance with Ketra Orcs (605)
 * @author Mobius
 */
public class Q00605_AllianceWithKetraOrcs extends Quest
{
	// NPC
	private static final int WAHKAN = 31371;
	
	// Items
	private static final int VARKA_BADGE_SOLDIER = 7216;
	private static final int VARKA_BADGE_OFFICER = 7217;
	private static final int VARKA_BADGE_CAPTAIN = 7218;
	private static final int VALOR_TOTEM = 7219;
	private static final int WISDOM_TOTEM = 7220;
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
		MOBS.put(21350, new int[] { 500, 1, VARKA_BADGE_SOLDIER }); // Varka Silenos Recruit
		MOBS.put(21351, new int[] { 500, 1, VARKA_BADGE_SOLDIER }); // Varka Silenos Footman
		MOBS.put(21353, new int[] { 509, 1, VARKA_BADGE_SOLDIER }); // Varka Silenos Scout
		MOBS.put(21354, new int[] { 521, 1, VARKA_BADGE_SOLDIER }); // Varka Silenos Hunter
		MOBS.put(21355, new int[] { 519, 1, VARKA_BADGE_SOLDIER }); // Varka Silenos Shaman
		MOBS.put(21357, new int[] { 500, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Priest
		MOBS.put(21358, new int[] { 500, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Warrior
		MOBS.put(21360, new int[] { 509, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Medium
		MOBS.put(21361, new int[] { 518, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Magus
		MOBS.put(21362, new int[] { 518, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Officer
		MOBS.put(21364, new int[] { 527, 2, VARKA_BADGE_OFFICER }); // Varka Silenos Seer
		MOBS.put(21365, new int[] { 500, 3, VARKA_BADGE_CAPTAIN }); // Varka Silenos Great Magus
		MOBS.put(21366, new int[] { 500, 3, VARKA_BADGE_CAPTAIN }); // Varka Silenos General
		MOBS.put(21368, new int[] { 508, 3, VARKA_BADGE_CAPTAIN }); // Varka Silenos Great Seer
		MOBS.put(21369, new int[] { 628, 2, VARKA_BADGE_OFFICER }); // Varka's Commander
		MOBS.put(21370, new int[] { 604, 2, VARKA_BADGE_OFFICER }); // Varka's Elite Guard
		MOBS.put(21371, new int[] { 627, 3, VARKA_BADGE_CAPTAIN }); // Varka's Head Magus
		MOBS.put(21372, new int[] { 604, 3, VARKA_BADGE_CAPTAIN }); // Varka's Head Guard
		MOBS.put(21373, new int[] { 649, 3, VARKA_BADGE_CAPTAIN }); // Varka's Prophet
		MOBS.put(21374, new int[] { 626, 3, VARKA_BADGE_CAPTAIN }); // Prophet's Guard
		MOBS.put(21375, new int[] { 626, 3, VARKA_BADGE_CAPTAIN }); // Disciple of Prophet
		// @formatter:on
	}
	
	public Q00605_AllianceWithKetraOrcs()
	{
		super(605, "Alliance with Ketra Orcs");
		addStartNpc(WAHKAN);
		addTalkId(WAHKAN);
		addKillId(MOBS.keySet());
		registerQuestItems(VARKA_BADGE_SOLDIER, VARKA_BADGE_OFFICER, VARKA_BADGE_CAPTAIN);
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
			case "31371-12a.html":
			case "31371-12b.html":
			case "31371-25.html":
			{
				break;
			}
			case "31371-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				if (hasAtLeastOneQuestItem(player, VARKA_MARKS))
				{
					return "31371-03.htm";
				}
				
				qs.setState(State.STARTED);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
				for (int i = 0; i < KETRA_MARKS.length; i++)
				{
					if (hasQuestItems(player, KETRA_MARKS[i]))
					{
						qs.setCond(i + 2);
						return "31371-0" + (i + 5) + ".htm";
					}
				}
				
				qs.setCond(1);
				break;
			}
			case "31371-12.html":
			{
				if (!qs.isCond(1) || (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[0]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, VARKA_BADGE_SOLDIER, -1);
				giveItems(player, KETRA_MARKS[0], 1);
				qs.setCond(2, true);
				break;
			}
			case "31371-15.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, KETRA_MARKS[0]) || (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[1]) || (getQuestItemsCount(player, VARKA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[1]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, VARKA_BADGE_SOLDIER, VARKA_BADGE_OFFICER, KETRA_MARKS[0]);
				giveItems(player, KETRA_MARKS[1], 1);
				qs.setCond(3, true);
				break;
			}
			case "31371-18.html":
			{
				if (!qs.isCond(3) || !hasQuestItems(player, KETRA_MARKS[1]) || (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[2]) || (getQuestItemsCount(player, VARKA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[2]) || (getQuestItemsCount(player, VARKA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[2]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, VARKA_BADGE_SOLDIER, VARKA_BADGE_OFFICER, VARKA_BADGE_CAPTAIN, KETRA_MARKS[1]);
				giveItems(player, KETRA_MARKS[2], 1);
				qs.setCond(4, true);
				break;
			}
			case "31371-21.html":
			{
				if (!qs.isCond(4) || !hasQuestItems(player, KETRA_MARKS[2], VALOR_TOTEM) || (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[3]) || (getQuestItemsCount(player, VARKA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[3]) || (getQuestItemsCount(player, VARKA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[3]))
				{
					return getNoQuestMsg(player);
				}
				
				takeItems(player, -1, VARKA_BADGE_SOLDIER, VARKA_BADGE_OFFICER, VARKA_BADGE_CAPTAIN, VALOR_TOTEM, KETRA_MARKS[2]);
				giveItems(player, KETRA_MARKS[3], 1);
				qs.setCond(5, true);
				break;
			}
			case "31371-26.html":
			{
				if (!qs.isCond(6))
				{
					return null;
				}
				
				takeItems(player, -1, KETRA_MARKS);
				takeItems(player, -1, VALOR_TOTEM, WISDOM_TOTEM);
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
			return (player.getLevel() >= MIN_LEVEL) ? "31371-01.htm" : "31371-02.htm";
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
				htmltext = (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[0]) ? "31371-11.html" : "31371-10.html";
				break;
			}
			case 2:
			{
				htmltext = (hasQuestItems(player, KETRA_MARKS[0]) && (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[1]) && (getQuestItemsCount(player, VARKA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[1])) ? "31371-14.html" : "31371-13.html";
				break;
			}
			case 3:
			{
				htmltext = (hasQuestItems(player, KETRA_MARKS[1]) && (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[2]) && (getQuestItemsCount(player, VARKA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[2]) && (getQuestItemsCount(player, VARKA_BADGE_CAPTAIN) >= CAPTAIN_BADGE_COUNT[2])) ? "31371-17.html" : "31371-16.html";
				break;
			}
			case 4:
			{
				htmltext = (hasQuestItems(player, KETRA_MARKS[2], VALOR_TOTEM) && (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) >= SOLDIER_BADGE_COUNT[3]) && (getQuestItemsCount(player, VARKA_BADGE_OFFICER) >= OFFICER_BADGE_COUNT[3]) && (getQuestItemsCount(player, VARKA_BADGE_CAPTAIN) >= CAPTAIN_BADGE_COUNT[3])) ? "31371-20.html" : "31371-19.html";
				break;
			}
			case 5:
			{
				if (!hasQuestItems(player, KETRA_MARKS[3]) || !hasQuestItems(player, WISDOM_TOTEM) || (getQuestItemsCount(player, VARKA_BADGE_SOLDIER) < SOLDIER_BADGE_COUNT[4]) || (getQuestItemsCount(player, VARKA_BADGE_OFFICER) < OFFICER_BADGE_COUNT[4]) || (getQuestItemsCount(player, VARKA_BADGE_CAPTAIN) < CAPTAIN_BADGE_COUNT[4]))
				{
					return "31371-22.html";
				}
				
				qs.setCond(6, true);
				takeItems(player, -1, VARKA_BADGE_SOLDIER, VARKA_BADGE_OFFICER, VARKA_BADGE_CAPTAIN, WISDOM_TOTEM, KETRA_MARKS[3]);
				giveItems(player, KETRA_MARKS[4], 1);
				htmltext = "31371-23.html";
				break;
			}
			case 6:
			{
				if (hasQuestItems(player, KETRA_MARKS[4]))
				{
					htmltext = "31371-24.html";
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
			case VARKA_BADGE_SOLDIER:
			{
				count = SOLDIER_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
			case VARKA_BADGE_OFFICER:
			{
				count = OFFICER_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
			case VARKA_BADGE_CAPTAIN:
			{
				count = CAPTAIN_BADGE_COUNT[qs.getCond() - 1];
				break;
			}
		}
		
		return getQuestItemsCount(qs.getPlayer(), itemId) < count;
	}
}
