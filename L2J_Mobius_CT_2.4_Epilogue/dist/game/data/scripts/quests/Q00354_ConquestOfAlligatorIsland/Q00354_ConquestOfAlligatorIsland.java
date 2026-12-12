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
package quests.Q00354_ConquestOfAlligatorIsland;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Conquest of Alligator Island (354)
 * @author Adry_85, Mobius
 */
public class Q00354_ConquestOfAlligatorIsland extends Quest
{
	// NPC
	private static final int KLUCK = 30895;
	
	// Items
	private static final int ALLIGATOR_TOOTH = 5863;
	private static final int MYSTERIOUS_MAP_PIECE = 5864;
	private static final int PIRATES_TREASURE_MAP = 5915;
	
	// Misc
	private static final int MIN_LEVEL = 38;
	
	// Mobs
	private static final Map<Integer, Double> MOB1 = new HashMap<>();
	private static final Map<Integer, Integer> MOB2 = new HashMap<>();
	static
	{
		MOB1.put(20804, 0.84); // crokian_lad
		MOB1.put(20805, 0.91); // dailaon_lad
		MOB1.put(20806, 0.88); // crokian_lad_warrior
		MOB1.put(20807, 0.92); // farhite_lad
		MOB2.put(20808, 14); // nos_lad
		MOB2.put(20991, 69); // tribe_of_swamp
	}
	
	public Q00354_ConquestOfAlligatorIsland()
	{
		super(354, "Conquest of Alligator Island");
		addStartNpc(KLUCK);
		addTalkId(KLUCK);
		addKillId(MOB1.keySet());
		addKillId(MOB2.keySet());
		registerQuestItems(ALLIGATOR_TOOTH, MYSTERIOUS_MAP_PIECE);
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
			case "warehouse_keeper_kluck_q0354_04.html":
			case "warehouse_keeper_kluck_q0354_04a.html":
			case "warehouse_keeper_kluck_q0354_07.html":
			{
				htmltext = event;
				break;
			}
			case "warehouse_keeper_kluck_q0354_03.html":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "ADENA":
			{
				final long count = getQuestItemsCount(player, ALLIGATOR_TOOTH);
				if (count >= 100)
				{
					giveAdena(player, (count * 220) + 10700, true);
					takeItems(player, ALLIGATOR_TOOTH, -1);
					htmltext = "warehouse_keeper_kluck_q0354_06b.html";
				}
				else if (count > 0)
				{
					giveAdena(player, (count * 220) + 3100, true);
					takeItems(player, ALLIGATOR_TOOTH, -1);
					htmltext = "warehouse_keeper_kluck_q0354_06a.html";
				}
				else
				{
					htmltext = "warehouse_keeper_kluck_q0354_06.html";
				}
				break;
			}
			case "warehouse_keeper_kluck_q0354_08.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "REWARD":
			{
				final long count = getQuestItemsCount(player, MYSTERIOUS_MAP_PIECE);
				if (count >= 10)
				{
					giveItems(player, PIRATES_TREASURE_MAP, 1);
					takeItems(player, MYSTERIOUS_MAP_PIECE, 10);
					htmltext = "warehouse_keeper_kluck_q0354_10.html";
				}
				else if (count > 0)
				{
					htmltext = "warehouse_keeper_kluck_q0354_09.html";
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
		if (qs.isCreated())
		{
			htmltext = ((player.getLevel() >= MIN_LEVEL) ? "warehouse_keeper_kluck_q0354_02.htm" : "warehouse_keeper_kluck_q0354_01.html");
		}
		else if (qs.isStarted())
		{
			htmltext = (hasQuestItems(player, MYSTERIOUS_MAP_PIECE) ? "warehouse_keeper_kluck_q0354_05.html" : "warehouse_keeper_kluck_q0354_04.html");
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		// The draw picks who the teeth belong to, so the reward follows it rather than the killer.
		final Player rewarded = qs.getPlayer();
		final int npcId = npc.getId();
		final Double mob1Chance = MOB1.get(npcId);
		if (mob1Chance != null)
		{
			giveItemRandomly(rewarded, npc, ALLIGATOR_TOOTH, 1, 0, mob1Chance, true);
		}
		else
		{
			giveItemRandomly(rewarded, npc, ALLIGATOR_TOOTH, (getRandom(100) < MOB2.get(npcId)) ? 2 : 1, 0, 1, true);
		}
		
		giveItemRandomly(rewarded, npc, MYSTERIOUS_MAP_PIECE, 1, 0, 0.1, false);
	}
}
