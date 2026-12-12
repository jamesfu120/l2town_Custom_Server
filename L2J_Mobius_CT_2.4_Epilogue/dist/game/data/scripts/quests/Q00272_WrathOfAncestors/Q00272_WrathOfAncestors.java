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
package quests.Q00272_WrathOfAncestors;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Wrath of Ancestors (272)
 * @author xban1x, Mobius
 */
public class Q00272_WrathOfAncestors extends Quest
{
	// NPC
	private static final int LIVINA = 30572;
	
	// Items
	private static final int GRAVE_ROBBERS_HEAD = 1474;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20319, // Goblin Grave Robber
		20320, // Goblin Tomb Raider Leader
	};
	
	// Misc
	private static final int MIN_LEVEL = 5;
	private static final int REQUIRED_HEADS = 50;
	
	public Q00272_WrathOfAncestors()
	{
		super(272, "Wrath of Ancestors");
		addStartNpc(LIVINA);
		addTalkId(LIVINA);
		addKillId(MONSTERS);
		registerQuestItems(GRAVE_ROBBERS_HEAD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equalsIgnoreCase("30572-04.htm") || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated())
		{
			return null;
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			if (player.getRace() != Race.ORC)
			{
				return "30572-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30572-03.htm" : "30572-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the head count alone, not on the cond.
		if (getQuestItemsCount(player, GRAVE_ROBBERS_HEAD) < REQUIRED_HEADS)
		{
			return "30572-05.html";
		}
		
		giveAdena(player, 1500, true);
		qs.exitQuest(true, true);
		return "30572-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail gives the head to the killer alone, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		giveItems(killer, GRAVE_ROBBERS_HEAD, 1);
		if (getQuestItemsCount(killer, GRAVE_ROBBERS_HEAD) >= REQUIRED_HEADS)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
