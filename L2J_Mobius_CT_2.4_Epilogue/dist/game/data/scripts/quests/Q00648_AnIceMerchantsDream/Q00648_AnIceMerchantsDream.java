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
package quests.Q00648_AnIceMerchantsDream;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00115_TheOtherSideOfTruth.Q00115_TheOtherSideOfTruth;

/**
 * An Ice Merchant's Dream (648)
 * @author Mobius
 */
public class Q00648_AnIceMerchantsDream extends Quest
{
	// NPCs
	private static final int RAFFORTY = 32020;
	private static final int ICE_SHELF = 32023;
	
	// Items
	private static final int SILVER_HEMOCYTE = 8057;
	private static final int SILVER_ICE_CRYSTAL = 8077;
	private static final int BLACK_ICE_CRYSTAL = 8078;
	
	// Misc
	private static final int MIN_LEVEL = 53;
	private static final int SILVER_PRICE = 300;
	private static final int BLACK_PRICE = 1200;
	
	// Monsters
	private static final Map<Integer, DropInfo> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(22080, new DropInfo(0.285, 0.048)); // Massive Maze Bandersnatch
		MONSTERS.put(22081, new DropInfo(0.443, 0)); // Lost Watcher
		MONSTERS.put(22082, new DropInfo(0.510, 0)); // Elder Lost Watcher
		MONSTERS.put(22084, new DropInfo(0.477, 0.049)); // Panthera
		MONSTERS.put(22085, new DropInfo(0.420, 0.043)); // Lost Gargoyle
		MONSTERS.put(22086, new DropInfo(0.490, 0.050)); // Lost Gargoyle Youngling
		MONSTERS.put(22087, new DropInfo(0.787, 0.081)); // Pronghorn Spirit
		MONSTERS.put(22088, new DropInfo(0.480, 0.049)); // Pronghorn
		MONSTERS.put(22089, new DropInfo(0.550, 0.056)); // Ice Tarantula
		MONSTERS.put(22090, new DropInfo(0.570, 0.058)); // Frost Tarantula
		MONSTERS.put(22092, new DropInfo(0.623, 0)); // Frost Iron Golem
		MONSTERS.put(22093, new DropInfo(0.910, 0.093)); // Lost Buffalo
		MONSTERS.put(22094, new DropInfo(0.553, 0.057)); // Frost Buffalo
		MONSTERS.put(22096, new DropInfo(0.593, 0.061)); // Ursus
		MONSTERS.put(22097, new DropInfo(0.693, 0.071)); // Lost Yeti
		MONSTERS.put(22098, new DropInfo(0.717, 0.074)); // Frost Yeti
	}
	
	public Q00648_AnIceMerchantsDream()
	{
		super(648, "An Ice Merchant's Dream");
		addStartNpc(RAFFORTY);
		addTalkId(RAFFORTY, ICE_SHELF);
		addKillId(MONSTERS.keySet());
		registerQuestItems(SILVER_HEMOCYTE, SILVER_ICE_CRYSTAL, BLACK_ICE_CRYSTAL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("ACCEPT"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			
			// Anyone who already knows the guild's plan is put straight onto the hemocytes.
			if (!hasHeardTheTruth(player))
			{
				return "32020-04.htm";
			}
			
			qs.setCond(2);
			return "32020-05.htm";
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		final boolean heard = hasHeardTheTruth(player);
		switch (event)
		{
			case "ASK":
			{
				return heard ? "32020-15.html" : "32020-14.html";
			}
			case "LATER":
			{
				return heard ? "32020-20.html" : "32020-19.html";
			}
			case "REWARD":
			{
				final long silver = getQuestItemsCount(player, SILVER_ICE_CRYSTAL);
				final long black = getQuestItemsCount(player, BLACK_ICE_CRYSTAL);
				if ((silver + black) == 0)
				{
					return "32020-18.html";
				}
				
				giveAdena(player, (silver * SILVER_PRICE) + (black * BLACK_PRICE), true);
				takeItems(player, -1, SILVER_ICE_CRYSTAL, BLACK_ICE_CRYSTAL);
				return heard ? "32020-17.html" : "32020-16.html";
			}
			case "QUIT":
			{
				// Rafforty only lets go of someone who never heard the plan; the rest get talked round.
				if (heard)
				{
					return "32020-22.html";
				}
				
				qs.exitQuest(true, true);
				return "32020-21.html";
			}
			case "32020-06.html":
			case "32020-07.html":
			case "32020-08.html":
			case "32020-09.html":
			{
				return event;
			}
			case "32020-23.html":
			{
				qs.exitQuest(true, true);
				return event;
			}
			case "101":
			{
				if (!hasQuestItems(player, SILVER_ICE_CRYSTAL))
				{
					return null;
				}
				
				// The crystal is spent whether or not the cut takes.
				takeItems(player, SILVER_ICE_CRYSTAL, 1);
				if (getRandom(1000) < 250)
				{
					giveItems(player, BLACK_ICE_CRYSTAL, 1);
					playSound(player, QuestSound.ITEMSOUND_ENCHANT_SUCCESS);
				}
				
				return "32023-03.html";
			}
			case "102":
			{
				if (getQuestItemsCount(player, SILVER_ICE_CRYSTAL) <= 10)
				{
					return null;
				}
				
				takeItems(player, SILVER_ICE_CRYSTAL, 10);
				final int roll = getRandom(1000);
				giveItems(player, BLACK_ICE_CRYSTAL, (roll < 30) ? 5 : (roll < 80) ? 3 : 2);
				playSound(player, QuestSound.ITEMSOUND_ENCHANT_SUCCESS);
				return "32023-03.html";
			}
			case "103":
			{
				final long silver = getQuestItemsCount(player, SILVER_ICE_CRYSTAL);
				if (silver == 0)
				{
					return null;
				}
				
				takeItems(player, SILVER_ICE_CRYSTAL, -1);
				final int roll = getRandom(1000);
				giveItems(player, BLACK_ICE_CRYSTAL, silver / ((roll < 30) ? 2 : (roll < 80) ? 3 : 5));
				playSound(player, QuestSound.ITEMSOUND_ENCHANT_SUCCESS);
				return "32023-03.html";
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == ICE_SHELF)
		{
			if (!qs.isStarted())
			{
				return "32023-01.html";
			}
			
			return hasQuestItems(player, SILVER_ICE_CRYSTAL) ? "32023-03.html" : "32023-02.html";
		}
		
		final boolean heard = hasHeardTheTruth(player);
		if (qs.isCreated())
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				return "32020-01.htm";
			}
			
			return heard ? "32020-02.htm" : "32020-03.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final boolean carrying = getQuestItemsCount(player, SILVER_ICE_CRYSTAL, BLACK_ICE_CRYSTAL) > 0;
		if (!heard)
		{
			return carrying ? "32020-12.html" : "32020-10.html";
		}
		
		// Finishing the other quest after starting this one moves the hunt on to the hemocytes.
		if (qs.isCond(1))
		{
			qs.setCond(2, true);
		}
		
		return carrying ? "32020-13.html" : "32020-11.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final DropInfo info = MONSTERS.get(npc.getId());
		giveItemRandomly(member, npc, SILVER_ICE_CRYSTAL, 1, 0, info.silverChance(), true);
		
		final double hemocyteChance = info.hemocyteChance();
		if ((hemocyteChance > 0) && qs.isCond(2) && hasHeardTheTruth(member))
		{
			giveItemRandomly(member, npc, SILVER_HEMOCYTE, 1, 0, hemocyteChance, true);
		}
	}
	
	private static boolean hasHeardTheTruth(Player player)
	{
		final QuestState qs = player.getQuestState(Q00115_TheOtherSideOfTruth.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
	
	private record DropInfo(double silverChance, double hemocyteChance)
	{
	}
}
