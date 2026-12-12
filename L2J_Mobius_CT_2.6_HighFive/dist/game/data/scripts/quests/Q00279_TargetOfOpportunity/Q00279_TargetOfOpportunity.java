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
package quests.Q00279_TargetOfOpportunity;

import java.util.Arrays;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Target of Opportunity (279)
 * @author GKR, Mobius
 */
public class Q00279_TargetOfOpportunity extends Quest
{
	// NPCs
	private static final int JERIAN = 32302;
	private static final int[] MONSTERS =
	{
		22373,
		22374,
		22375,
		22376
	};
	
	// Items
	private static final int[] SEAL_COMPONENTS =
	{
		15517,
		15518,
		15519,
		15520
	};
	private static final int[] SEAL_BREAKERS =
	{
		15515,
		15516
	};
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int COMPONENT_CHANCE = 311;
	
	public Q00279_TargetOfOpportunity()
	{
		super(279);
		addStartNpc(JERIAN);
		addTalkId(JERIAN);
		addKillId(MONSTERS);
		registerQuestItems(SEAL_COMPONENTS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equalsIgnoreCase("32302-05.html"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			qs.set("progress", "1");
			return "32302-05.html";
		}
		
		if (event.equalsIgnoreCase("32302-08.html"))
		{
			if (!qs.isStarted() || (qs.getInt("progress") != 1) || !hasAllComponents(player))
			{
				return null;
			}
			
			giveItems(player, SEAL_BREAKERS[0], 1);
			giveItems(player, SEAL_BREAKERS[1], 1);
			qs.exitQuest(true, true);
			return "32302-08.html";
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "32302-01.htm" : "32302-02.html";
		}
		
		if (!qs.isStarted() || (qs.getInt("progress") != 1))
		{
			return getNoQuestMsg(player);
		}
		
		return hasAllComponents(player) ? "32302-07.html" : "32302-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final int idx = Arrays.binarySearch(MONSTERS, npc.getId());
		if ((idx < 0) || (getRandom(1000) >= COMPONENT_CHANCE))
		{
			return;
		}
		
		// Retail registers the killer three times against one entry per party member, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		if (hasQuestItems(member, SEAL_COMPONENTS[idx]))
		{
			return;
		}
		
		// The component just granted completes the set, so this is the plain four-way test.
		giveItems(member, SEAL_COMPONENTS[idx], 1);
		if (hasAllComponents(member))
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static boolean hasAllComponents(Player player)
	{
		for (int component : SEAL_COMPONENTS)
		{
			if (!hasQuestItems(player, component))
			{
				return false;
			}
		}
		
		return true;
	}
}
