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
package quests.Q00269_InventionAmbition;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Invention Ambition (269)
 * @author xban1x, Mobius
 */
public class Q00269_InventionAmbition extends Quest
{
	// NPC
	private static final int INVENTOR_MARU = 32486;
	
	// Items
	private static final int ENERGY_ORE = 10866;
	
	// Monsters
	private static final Map<Integer, Double> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(21124, 0.46); // Red Eye Barbed Bat
		MONSTERS.put(21125, 0.48); // Northern Trimden
		MONSTERS.put(21126, 0.5); // Kerope Werewolf
		MONSTERS.put(21127, 0.64); // Northern Goblin
		MONSTERS.put(21128, 0.66); // Spine Golem
		MONSTERS.put(21129, 0.68); // Kerope Werewolf Chief
		MONSTERS.put(21130, 0.76); // Northern Goblin Leader
		MONSTERS.put(21131, 0.78); // Enchanted Spine Golem
	}
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q00269_InventionAmbition()
	{
		super(269, "Invention Ambition");
		addStartNpc(INVENTOR_MARU);
		addTalkId(INVENTOR_MARU);
		addKillId(MONSTERS.keySet());
		registerQuestItems(ENERGY_ORE);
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
			case "32486-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					return event;
				}
				break;
			}
			case "32486-04.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "32486-07.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					return event;
				}
				break;
			}
			case "32486-08.html":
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
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "32486-01.htm" : "32486-02.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long count = getQuestItemsCount(player, ENERGY_ORE);
		if (count == 0)
		{
			return "32486-05.html";
		}
		
		giveAdena(player, (count * 50) + ((count >= 10) ? 2044 : 0), true);
		takeItems(player, ENERGY_ORE, -1);
		return "32486-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer three times against one entry per party member, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		giveItemRandomly(qs.getPlayer(), npc, ENERGY_ORE, 1, 0, MONSTERS.get(npc.getId()).doubleValue(), true);
	}
}
