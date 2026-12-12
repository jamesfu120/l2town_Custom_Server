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
package quests.Q00631_DeliciousTopChoiceMeat;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Delicious Top Choice Meat (631)
 * @author Mobius
 */
public class Q00631_DeliciousTopChoiceMeat extends Quest
{
	// NPC
	private static final int TUNATUN = 31537;
	
	// Item
	private static final int PRIME_MEAT = 15534;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int PRIME_MEAT_COUNT = 120;
	
	// Rewards
	private static final int[] RECIPE =
	{
		10373, // Recipe - Icarus Sawsword (60%)
		10374, // Recipe - Icarus Disperser (60%)
		10375, // Recipe - Icarus Spirit (60%)
		10376, // Recipe - Icarus Heavy Arms (60%)
		10377, // Recipe - Icarus Trident (60%)
		10378, // Recipe - Icarus Hammer (60%)
		10379, // Recipe - Icarus Hand (60%)
		10380, // Recipe - Icarus Hall (60%)
		10381, // Recipe - Icarus Spitter (60%)
	};
	private static final int[] PIECE =
	{
		10397, // Icarus Sawsword Piece
		10398, // Icarus Disperser Piece
		10399, // Icarus Spirit Piece
		10400, // Icarus Heavy Arms Piece
		10401, // Icarus Trident Piece
		10402, // Icarus Hammer Piece
		10403, // Icarus Hand Piece
		10404, // Icarus Hall Piece
		10405, // Icarus Spitter Piece
	};
	private static final int GOLDEN_SPICE_CRATE = 15482;
	private static final int CRYSTAL_SPICE_COMPRESSED_PACK = 15483;
	private static final Map<Integer, Double> MOBS_MEAT = new HashMap<>();
	static
	{
		MOBS_MEAT.put(18878, 0.172); // Full Grown Kookaburra
		MOBS_MEAT.put(18879, 0.334); // Full Grown Kookaburra
		MOBS_MEAT.put(18885, 0.172); // Full Grown Cougar
		MOBS_MEAT.put(18886, 0.334); // Full Grown Cougar
		MOBS_MEAT.put(18892, 0.182); // Full Grown Buffalo
		MOBS_MEAT.put(18893, 0.349); // Full Grown Buffalo
		MOBS_MEAT.put(18899, 0.182); // Full Grown Grendel
		MOBS_MEAT.put(18900, 0.349); // Full Grown Grendel
	}
	
	public Q00631_DeliciousTopChoiceMeat()
	{
		super(631);
		addStartNpc(TUNATUN);
		addTalkId(TUNATUN);
		addKillId(MOBS_MEAT.keySet());
		registerQuestItems(PRIME_MEAT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("quest_accept"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return "31537-03.html";
			}
			
			qs.startQuest();
			return "31537-02.html";
		}
		
		if (!event.equals("31537-06.html") || !qs.isCond(2) || (getQuestItemsCount(player, PRIME_MEAT) < PRIME_MEAT_COUNT))
		{
			return null;
		}
		
		switch (getRandom(10))
		{
			case 0:
			{
				giveItems(player, getRandomEntry(RECIPE), 1);
				break;
			}
			case 1:
			{
				giveItems(player, getRandomEntry(PIECE), 1);
				break;
			}
			case 2:
			{
				giveItems(player, getRandomEntry(PIECE), 2);
				break;
			}
			case 3:
			{
				giveItems(player, getRandomEntry(PIECE), 3);
				break;
			}
			case 4:
			{
				giveItems(player, getRandomEntry(PIECE), getRandom(5) + 2);
				break;
			}
			case 5:
			{
				giveItems(player, getRandomEntry(PIECE), getRandom(7) + 2);
				break;
			}
			case 6:
			{
				giveItems(player, GOLDEN_SPICE_CRATE, 1);
				break;
			}
			case 7:
			{
				giveItems(player, GOLDEN_SPICE_CRATE, 2);
				break;
			}
			case 8:
			{
				giveItems(player, CRYSTAL_SPICE_COMPRESSED_PACK, 1);
				break;
			}
			case 9:
			{
				giveItems(player, CRYSTAL_SPICE_COMPRESSED_PACK, 2);
				break;
			}
		}
		
		qs.exitQuest(true, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = "31537-01.htm";
		}
		else if (qs.isStarted())
		{
			if (qs.isCond(1))
			{
				if (getQuestItemsCount(player, PRIME_MEAT) < PRIME_MEAT_COUNT)
				{
					htmltext = "31537-04.html";
				}
			}
			else if (qs.isCond(2) && (getQuestItemsCount(player, PRIME_MEAT) >= PRIME_MEAT_COUNT))
			{
				htmltext = "31537-05.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Retail pays whoever landed the kill, with no party draw.
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		if (giveItemRandomly(player, npc, PRIME_MEAT, 1, PRIME_MEAT_COUNT, MOBS_MEAT.get(npc.getId()), true))
		{
			qs.setCond(2, true);
		}
	}
}
