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
package quests.Q00260_OrcHunting;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Orc Hunting (260)
 * @author Mobius
 */
public class Q00260_OrcHunting extends Quest
{
	// NPC
	private static final int RAYEN = 30221;
	
	// Monsters
	private static final int KABOO_ORC = 20468;
	private static final int KABOO_ORC_ARCHER = 20469;
	private static final int KABOO_ORC_GRUNT = 20470;
	private static final int KABOO_ORC_FIGHTER = 20471;
	private static final int KABOO_ORC_FIGHTER_LEADER = 20472;
	private static final int KABOO_ORC_FIGHTER_LIEUTENANT = 20473;
	
	// Items
	private static final int ORC_AMULET = 1114;
	private static final int ORC_NECKLACE = 1115;
	
	// Misc
	private static final int MIN_LEVEL = 6;
	
	public Q00260_OrcHunting()
	{
		super(260, "Hunt the Orcs");
		registerQuestItems(ORC_AMULET, ORC_NECKLACE);
		addStartNpc(RAYEN);
		addTalkId(RAYEN);
		addKillId(KABOO_ORC, KABOO_ORC_ARCHER, KABOO_ORC_GRUNT, KABOO_ORC_FIGHTER, KABOO_ORC_FIGHTER_LEADER, KABOO_ORC_FIGHTER_LIEUTENANT);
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
			case "30221-07.htm":
			{
				return event;
			}
			case "30221-03.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.ELF) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30221-06.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
			default:
			{
				return null;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (player.getRace() != Race.ELF)
			{
				htmltext = "30221-00.htm";
			}
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "30221-01.htm";
			}
			else
			{
				htmltext = "30221-02.htm";
			}
		}
		else if (qs.isStarted())
		{
			final int amulets = getQuestItemsCount(player, ORC_AMULET);
			final int necklaces = getQuestItemsCount(player, ORC_NECKLACE);
			if ((amulets + necklaces) == 0)
			{
				htmltext = "30221-04.htm";
			}
			else
			{
				htmltext = "30221-05.htm";
				takeItems(player, ORC_AMULET, -1);
				takeItems(player, ORC_NECKLACE, -1);
				giveAdena(player, (8 * amulets) + (15 * necklaces), true);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || (getRandom(10) <= 4))
		{
			return;
		}
		
		switch (npc.getId())
		{
			case KABOO_ORC:
			case KABOO_ORC_ARCHER:
			case KABOO_ORC_GRUNT:
			{
				giveItems(killer, ORC_AMULET, 1);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				break;
			}
			case KABOO_ORC_FIGHTER:
			case KABOO_ORC_FIGHTER_LEADER:
			case KABOO_ORC_FIGHTER_LIEUTENANT:
			{
				giveItems(killer, ORC_NECKLACE, 1);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				break;
			}
			default:
			{
				break;
			}
		}
	}
}
