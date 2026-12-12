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
package quests.Q00702_ATrapForRevenge;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10273_GoodDayToFly.Q10273_GoodDayToFly;

/**
 * A Trap for Revenge (702)
 * @author Mobius
 */
public class Q00702_ATrapForRevenge extends Quest
{
	// NPCs
	private static final int PLENOS = 32563;
	private static final int LEKON = 32557;
	private static final int TENIUS = 32555;
	
	// Monsters
	private static final int MUTANT_DRAKE_WING = 25626;
	
	// One row per drake: chance, count on a hit, count on a miss.
	private static final Map<Integer, int[]> DRAKES = new HashMap<>();
	// @formatter:off
	static
	{
		DRAKES.put(22612, new int[]{413, 2, 1}); // Drac lvl 1
		DRAKES.put(22613, new int[]{440, 2, 1}); // Drac lvl 2
		DRAKES.put(25632, new int[]{996, 1, 0}); // Drac lvl 3
		DRAKES.put(22610, new int[]{485, 2, 1}); // Drake Wing Knave lvl 1
		DRAKES.put(22611, new int[]{451, 2, 1}); // Drake Wing Knave lvl 2
		DRAKES.put(25631, new int[]{485, 2, 1}); // Drake Wing Knave lvl 3
	}
	
	// The mutant rolls one row: chance, spread, base.
	private static final int[][] MUTANT_HORNS =
	{
		{ 708, 2,  1}, { 978, 3,  3}, { 994, 4,  6}, { 998, 4, 10}, {1000, 5, 14}
	};
	
	// Tenius pays one row of crafting stones on top of the adena, three of each at most.
	private static final int[][] HORN_PRIZES =
	{
		{ 210},
		{ 340, 9628},
		{ 470, 9629},
		{ 600, 9630},
		{ 720, 9628, 9629},
		{ 840, 9629, 9630},
		{ 960, 9628, 9630},
		{1000, 9628, 9629, 9630}
	};
	// @formatter:on
	
	// Items
	private static final int DRAKES_FLESH = 13877;
	private static final int ROTTEN_BLOOD = 13878;
	private static final int BAIT_FOR_DRAKES = 13879;
	private static final int VARIANT_DRAKE_WING_HORNS = 13880;
	private static final int EXTRACTED_RED_STAR_STONE = 14009;
	
	// Misc
	private static final int MIN_LEVEL = 78;
	private static final int DRAKES_FLESH_ADENA = 100;
	private static final int VARIANT_DRAKE_WING_HORNS_ADENA = 200000;
	private static final int BAIT_INGREDIENT_COUNT = 100;
	
	public Q00702_ATrapForRevenge()
	{
		super(702, "A Trap for Revenge");
		addStartNpc(PLENOS);
		addTalkId(PLENOS, LEKON, TENIUS);
		addKillId(MUTANT_DRAKE_WING);
		addKillId(DRAKES.keySet());
		registerQuestItems(DRAKES_FLESH, ROTTEN_BLOOD, BAIT_FOR_DRAKES, VARIANT_DRAKE_WING_HORNS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		// Plenos explains the job on one page and takes the answer on the next.
		final boolean briefing = event.equals("32563-03.htm");
		if (briefing || event.equals("32563-04.htm"))
		{
			if (!qs.isCreated() || !canStart(player))
			{
				return null;
			}
			
			if (!briefing)
			{
				qs.startQuest();
			}
			
			return event;
		}
		
		// Tenius does the same before he sends anyone after the drakes.
		final boolean pitch = event.equals("32555-02.html");
		if (pitch || event.equals("32555-03.html"))
		{
			if (!qs.isCond(1))
			{
				return null;
			}
			
			if (!pitch)
			{
				qs.setCond(2, true);
			}
			
			return event;
		}
		
		// Every page below hangs off a hunt page, the trades and the abort chain alike.
		if (!qs.isCond(2))
		{
			return null;
		}
		
		switch (event)
		{
			case "32563-07.html":
			{
				return hasQuestItems(player, DRAKES_FLESH) ? "32563-08.html" : event;
			}
			case "32563-09.html":
			{
				final long flesh = getQuestItemsCount(player, DRAKES_FLESH);
				if (flesh < 1)
				{
					return null;
				}
				
				giveAdena(player, flesh * DRAKES_FLESH_ADENA, false);
				takeItems(player, DRAKES_FLESH, -1);
				return event;
			}
			case "32563-11.html":
			{
				final long horns = getQuestItemsCount(player, VARIANT_DRAKE_WING_HORNS);
				if (horns < 1)
				{
					return event;
				}
				
				giveAdena(player, horns * VARIANT_DRAKE_WING_HORNS_ADENA, false);
				takeItems(player, VARIANT_DRAKE_WING_HORNS, -1);
				return "32563-12.html";
			}
			case "32563-14.html":
			case "32555-05.html":
			{
				qs.exitQuest(true, true);
				return event;
			}
			case "32557-03.html":
			{
				final boolean blood = hasQuestItems(player, ROTTEN_BLOOD);
				if (getQuestItemsCount(player, EXTRACTED_RED_STAR_STONE) < BAIT_INGREDIENT_COUNT)
				{
					return blood ? "32557-04.html" : event;
				}
				
				if (!blood)
				{
					return "32557-05.html";
				}
				
				giveItems(player, BAIT_FOR_DRAKES, 1);
				takeItems(player, ROTTEN_BLOOD, -1);
				takeItems(player, EXTRACTED_RED_STAR_STONE, BAIT_INGREDIENT_COUNT);
				return "32557-06.html";
			}
			case "32555-06.html":
			{
				return getQuestItemsCount(player, DRAKES_FLESH) < BAIT_INGREDIENT_COUNT ? event : "32555-07.html";
			}
			case "32555-08.html":
			{
				if (getQuestItemsCount(player, DRAKES_FLESH) < BAIT_INGREDIENT_COUNT)
				{
					return null;
				}
				
				giveItems(player, ROTTEN_BLOOD, 1);
				takeItems(player, DRAKES_FLESH, BAIT_INGREDIENT_COUNT);
				return event;
			}
			case "32555-10.html":
			{
				return hasQuestItems(player, VARIANT_DRAKE_WING_HORNS) ? "32555-11.html" : event;
			}
			case "32555-15.html":
			{
				return hasQuestItems(player, VARIANT_DRAKE_WING_HORNS) ? gambleHorn(player) : null;
			}
			case "32563-10.html":
			{
				return hasQuestItems(player, DRAKES_FLESH) ? event : null;
			}
			case "32555-09.html":
			{
				return getQuestItemsCount(player, DRAKES_FLESH) < BAIT_INGREDIENT_COUNT ? null : event;
			}
			case "32555-12.html":
			case "32555-13.html":
			case "32555-14.html":
			{
				return hasQuestItems(player, VARIANT_DRAKE_WING_HORNS) ? event : null;
			}
			case "32563-13.html":
			{
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (qs.isCreated())
		{
			if (npcId != PLENOS)
			{
				return getNoQuestMsg(player);
			}
			
			return canStart(player) ? "32563-01.htm" : "32563-02.htm";
		}
		
		final boolean hunting = qs.isCond(2);
		if (!qs.isCond(1) && !hunting)
		{
			return getNoQuestMsg(player);
		}
		
		switch (npcId)
		{
			case PLENOS:
			{
				return hunting ? "32563-06.html" : "32563-05.html";
			}
			case LEKON:
			{
				return hunting ? "32557-02.html" : "32557-01.html";
			}
			case TENIUS:
			{
				return hunting ? "32555-04.html" : "32555-01.html";
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The mutant pays every member who is on the hunt and close enough to see it fall.
		final int npcId = npc.getId();
		if (npcId == MUTANT_DRAKE_WING)
		{
			final Party party = killer.getParty();
			if (party == null)
			{
				rewardHorns(killer, npc);
				return;
			}
			
			for (Player member : party.getMembers())
			{
				rewardHorns(member, npc);
			}
			
			return;
		}
		
		// The drakes pay one drawn member, the killer counting twice in the draw.
		final QuestState qs = getRandomPartyMemberState(killer, 2, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final int[] drop = DRAKES.get(npcId);
		final int count = getRandom(1000) < drop[0] ? drop[1] : drop[2];
		if (count < 1)
		{
			return;
		}
		
		final Player winner = qs.getPlayer();
		giveItems(winner, DRAKES_FLESH, count);
		playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private void rewardHorns(Player player, Npc npc)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(2) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		final int roll = getRandom(1000);
		for (int[] rung : MUTANT_HORNS)
		{
			if (roll < rung[0])
			{
				giveItems(player, VARIANT_DRAKE_WING_HORNS, getRandom(rung[1]) + rung[2]);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				return;
			}
		}
	}
	
	private String gambleHorn(Player player)
	{
		// One roll picks the purse, a second picks the stones and the page that reports them.
		final boolean rich = getRandom(1000) >= 500;
		final int roll = getRandom(1000);
		giveAdena(player, getRandom(49917) + (rich ? 125000 : 25000), false);
		for (int[] prize : HORN_PRIZES)
		{
			if (roll < prize[0])
			{
				for (int i = 1; i < prize.length; i++)
				{
					giveItems(player, prize[i], getRandom(3) + 1);
				}
				
				break;
			}
		}
		
		takeItems(player, VARIANT_DRAKE_WING_HORNS, 1);
		if (roll < 600)
		{
			return rich ? "32555-16.html" : "32555-18.html";
		}
		
		return rich ? "32555-15.html" : "32555-17.html";
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10273_GoodDayToFly.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
