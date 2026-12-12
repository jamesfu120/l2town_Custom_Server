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
package quests.Q00632_NecromancersRequest;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Necromancer's Request (632)
 * @author Mobius
 */
public class Q00632_NecromancersRequest extends Quest
{
	// NPC
	private static final int MYSTERIOUS_WIZARD = 31522;
	
	// Items
	private static final int VAMPIRES_HEART = 7542;
	private static final int ZOMBIES_BRAIN = 7543;
	
	// Misc
	private static final int MIN_LEVEL = 63;
	private static final int REQUIRED_ITEM_COUNT = 200;
	
	// Monsters
	private static final Map<Integer, Double> BRAIN_MONSTERS = new HashMap<>();
	private static final Map<Integer, Double> HEART_MONSTERS = new HashMap<>();
	static
	{
		BRAIN_MONSTERS.put(21547, 0.565); // Corrupted Knight
		BRAIN_MONSTERS.put(21548, 0.484); // Resurrected Knight
		BRAIN_MONSTERS.put(21549, 0.585); // Corrupted Guard
		BRAIN_MONSTERS.put(21550, 0.597); // Corrupted Guard
		BRAIN_MONSTERS.put(21551, 0.673); // Resurrected Guard
		BRAIN_MONSTERS.put(21552, 0.637); // Resurrected Guard
		BRAIN_MONSTERS.put(21555, 0.575); // Slaughter Executioner
		BRAIN_MONSTERS.put(21556, 0.560); // Slaughter Executioner
		BRAIN_MONSTERS.put(21562, 0.631); // Guillotine's Ghost
		BRAIN_MONSTERS.put(21571, 0.758); // Ghost of Rebellion Soldier
		BRAIN_MONSTERS.put(21576, 0.647); // Ghost of Guillotine
		BRAIN_MONSTERS.put(21577, 0.625); // Ghost of Guillotine
		BRAIN_MONSTERS.put(21579, 0.766); // Ghost of Rebellion Leader
		
		HEART_MONSTERS.put(21568, 0.452); // Devil Bat
		HEART_MONSTERS.put(21569, 0.342); // Devil Bat
		HEART_MONSTERS.put(21573, 0.499); // Atrox
		HEART_MONSTERS.put(21582, 0.522); // Vampire Soldier
		HEART_MONSTERS.put(21585, 0.413); // Vampire Magician
		HEART_MONSTERS.put(21586, 0.496); // Vampire Adept
		HEART_MONSTERS.put(21587, 0.519); // Vampire Warrior
		HEART_MONSTERS.put(21588, 0.428); // Vampire Wizard
		HEART_MONSTERS.put(21589, 0.439); // Vampire Wizard
		HEART_MONSTERS.put(21590, 0.428); // Vampire Magister
		HEART_MONSTERS.put(21591, 0.502); // Vampire Magister
		HEART_MONSTERS.put(21592, 0.370); // Vampire Magister
		HEART_MONSTERS.put(21593, 0.592); // Vampire Warlord
		HEART_MONSTERS.put(21594, 0.554); // Vampire Warlord
		HEART_MONSTERS.put(21595, 0.392); // Vampire Warlord
	}
	
	public Q00632_NecromancersRequest()
	{
		super(632, "Necromancer's Request");
		addStartNpc(MYSTERIOUS_WIZARD);
		addTalkId(MYSTERIOUS_WIZARD);
		addKillId(BRAIN_MONSTERS.keySet());
		addKillId(HEART_MONSTERS.keySet());
		registerQuestItems(VAMPIRES_HEART);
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
			case "31522-104.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					qs.setMemoState(11);
					htmltext = event;
				}
				break;
			}
			case "31522-201.html":
			{
				htmltext = event;
				break;
			}
			case "31522-202.html":
			{
				if (qs.isStarted() && (getQuestItemsCount(player, VAMPIRES_HEART) >= REQUIRED_ITEM_COUNT))
				{
					takeItems(player, VAMPIRES_HEART, -1);
					giveAdena(player, 120000, true);
					qs.setMemoState(11);
					htmltext = event;
				}
				else
				{
					htmltext = "31522-203.html";
				}
				break;
			}
			case "31522-204.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				takeItems(player, VAMPIRES_HEART, -1);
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
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = player.getLevel() >= MIN_LEVEL ? "31522-101.htm" : "31522-103.htm";
		}
		else if (qs.isStarted())
		{
			if (qs.isMemoState(11))
			{
				htmltext = "31522-106.html";
			}
			else if (qs.isMemoState(12) && (getQuestItemsCount(player, VAMPIRES_HEART) >= REQUIRED_ITEM_COUNT))
			{
				htmltext = "31522-105.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Retail draws the killer and every party member holding the quest at the same weight.
		final QuestState qs = getRandomPartyMemberState(player, -1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final Integer npcId = npc.getId();
		final Double brainChance = BRAIN_MONSTERS.get(npcId);
		if (brainChance != null)
		{
			giveItemRandomly(member, npc, ZOMBIES_BRAIN, 1, 0, brainChance, true);
			return;
		}
		
		if (giveItemRandomly(member, npc, VAMPIRES_HEART, 1, REQUIRED_ITEM_COUNT, HEART_MONSTERS.get(npcId), true))
		{
			qs.setCond(2);
			qs.setMemoState(12);
		}
	}
}
