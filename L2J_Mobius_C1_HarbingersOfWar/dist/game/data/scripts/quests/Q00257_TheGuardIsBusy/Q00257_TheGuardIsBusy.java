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
package quests.Q00257_TheGuardIsBusy;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * The Guard is Busy (257)
 * @author Mobius
 */
public class Q00257_TheGuardIsBusy extends Quest
{
	// NPC
	private static final int GILBERT = 30039;
	
	// Monsters
	private static final int ORC_ARCHER = 20006;
	private static final int ORC_FIGHTER = 20093;
	private static final int ORC_FIGHTER_SUB_LEADER = 20096;
	private static final int ORC_FIGHTER_LEADER = 20098;
	private static final int ORC = 20130;
	private static final int ORC_GRUNT = 20131;
	private static final int WEREWOLF = 20132;
	private static final int WEREWOLF_CHIEFTAIN = 20342;
	private static final int WEREWOLF_HUNTER = 20343;
	
	// Items
	private static final int ORC_AMULET = 752;
	private static final int GLUDIO_LORD_MARK = 1084;
	private static final int ORC_NECKLACE = 1085;
	private static final int WEREWOLF_FANG = 1086;
	
	// Misc
	private static final int MIN_LEVEL = 6;
	
	public Q00257_TheGuardIsBusy()
	{
		super(257, "The Guard is Busy");
		registerQuestItems(ORC_AMULET, ORC_NECKLACE, WEREWOLF_FANG, GLUDIO_LORD_MARK);
		addStartNpc(GILBERT);
		addTalkId(GILBERT);
		addKillId(ORC_ARCHER, ORC_FIGHTER, ORC_FIGHTER_SUB_LEADER, ORC_FIGHTER_LEADER, ORC, ORC_GRUNT, WEREWOLF, WEREWOLF_CHIEFTAIN, WEREWOLF_HUNTER);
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
			case "30039-06.htm":
			{
				return event;
			}
			case "30039-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, GLUDIO_LORD_MARK, 1);
				return event;
			}
			case "30039-05.htm":
			{
				if (!qs.isStarted() || !hasQuestItems(player, GLUDIO_LORD_MARK))
				{
					return null;
				}
				
				takeItems(player, GLUDIO_LORD_MARK, -1);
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
			htmltext = player.getLevel() < MIN_LEVEL ? "30039-01.htm" : "30039-02.htm";
		}
		else if (qs.isStarted())
		{
			final int amulets = getQuestItemsCount(player, ORC_AMULET);
			final int necklaces = getQuestItemsCount(player, ORC_NECKLACE);
			final int fangs = getQuestItemsCount(player, WEREWOLF_FANG);
			if ((amulets + necklaces + fangs) == 0)
			{
				htmltext = "30039-04.htm";
			}
			else
			{
				htmltext = "30039-07.htm";
				takeItems(player, ORC_AMULET, -1);
				takeItems(player, ORC_NECKLACE, -1);
				takeItems(player, WEREWOLF_FANG, -1);
				giveAdena(player, (5 * amulets) + (15 * necklaces) + (10 * fangs), true);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !hasQuestItems(killer, GLUDIO_LORD_MARK))
		{
			return;
		}
		
		switch (npc.getId())
		{
			case ORC_ARCHER:
			case ORC:
			case ORC_GRUNT:
			{
				if (getRandom(10) < 5)
				{
					giveItems(killer, ORC_AMULET, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case ORC_FIGHTER:
			case ORC_FIGHTER_SUB_LEADER:
			case ORC_FIGHTER_LEADER:
			{
				if (getRandom(10) < 5)
				{
					giveItems(killer, ORC_NECKLACE, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case WEREWOLF:
			{
				if (getRandom(10) < 5)
				{
					giveItems(killer, WEREWOLF_FANG, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case WEREWOLF_CHIEFTAIN:
			{
				if (getRandom(10) < 2)
				{
					giveItems(killer, WEREWOLF_FANG, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case WEREWOLF_HUNTER:
			{
				if (getRandom(10) < 4)
				{
					giveItems(killer, WEREWOLF_FANG, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
}
