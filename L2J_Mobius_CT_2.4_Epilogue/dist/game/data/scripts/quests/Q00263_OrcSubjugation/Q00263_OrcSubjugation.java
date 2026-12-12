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
package quests.Q00263_OrcSubjugation;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Orc Subjugation (263)
 * @author ivantotov, Mobius
 */
public class Q00263_OrcSubjugation extends Quest
{
	// NPCs
	private static final int KAYLEEN = 30346;
	
	// Items
	private static final int ORC_AMULET = 1116;
	private static final int ORC_NECKLACE = 1117;
	
	// Misc
	private static final int MIN_LEVEL = 8;
	
	// Monsters
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(20385, ORC_AMULET); // Balor Orc Archer
		MONSTERS.put(20386, ORC_NECKLACE); // Balor Orc Fighter
		MONSTERS.put(20387, ORC_NECKLACE); // Balor Orc Fighter Leader
		MONSTERS.put(20388, ORC_NECKLACE); // Balor Orc Lieutenant
	}
	
	public Q00263_OrcSubjugation()
	{
		super(263, "Orc Subjugation");
		addStartNpc(KAYLEEN);
		addTalkId(KAYLEEN);
		addKillId(MONSTERS.keySet());
		registerQuestItems(ORC_AMULET, ORC_NECKLACE);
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
			case "30346-04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.DARK_ELF) && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "30346-07.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					return event;
				}
				break;
			}
			case "30346-08.html":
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
			if (player.getRace() != Race.DARK_ELF)
			{
				return "30346-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30346-03.htm" : "30346-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final int[] itemIds = getRegisteredItemIds();
		if (!hasAtLeastOneQuestItem(player, itemIds))
		{
			return "30346-05.html";
		}
		
		final long amulets = getQuestItemsCount(player, ORC_AMULET);
		final long necklaces = getQuestItemsCount(player, ORC_NECKLACE);
		giveAdena(player, ((amulets * 20) + (necklaces * 30) + (((amulets + necklaces) >= 10) ? 1100 : 0)), true);
		takeItems(player, -1, itemIds);
		return "30346-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(10) <= 4)
		{
			return;
		}
		
		// Retail hands the proof to one party member near the kill who is on the quest.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, MONSTERS.get(npc.getId()), 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
