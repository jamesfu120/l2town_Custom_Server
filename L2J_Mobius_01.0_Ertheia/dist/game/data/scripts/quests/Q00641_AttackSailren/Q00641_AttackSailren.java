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
package quests.Q00641_AttackSailren;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00126_TheNameOfEvil2.Q00126_TheNameOfEvil2;

/**
 * Attack Sailren! (641)
 * @author Mobius
 */
public class Q00641_AttackSailren extends Quest
{
	// NPC
	private static final int SHILENS_STONE_STATUE = 32109;
	
	// Items
	private static final int GAZKH_FRAGMENT = 8782;
	private static final int GAZKH = 8784;
	
	// Monsters
	private static final int[] MOBS =
	{
		22196, // Velociraptor
		22197, // Velociraptor
		22198, // Velociraptor
		22218, // Velociraptor
		22223, // Velociraptor
		22199, // Pterosaur
	};
	
	// Misc
	private static final int MIN_LEVEL = 77;
	private static final int GAZKH_FRAGMENT_COUNT = 30;
	
	public Q00641_AttackSailren()
	{
		super(641);
		addStartNpc(SHILENS_STONE_STATUE);
		addTalkId(SHILENS_STONE_STATUE);
		addKillId(MOBS);
		registerQuestItems(GAZKH_FRAGMENT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32109-0c.htm") || event.equals("32109-1.html"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasSpokenTheNameOfEvil(player))
			{
				return null;
			}
			
			// The first page only puts the question; the accept lands on the second.
			if (event.equals("32109-1.html"))
			{
				qs.startQuest();
			}
			
			return event;
		}
		
		if (event.equals("32109-2a.html"))
		{
			if (!qs.isCond(2) || (getQuestItemsCount(player, GAZKH_FRAGMENT) < GAZKH_FRAGMENT_COUNT))
			{
				return null;
			}
			
			giveItems(player, GAZKH, 1);
			addExpAndSp(player, 1500000, 360);
			qs.exitQuest(true, true);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			// The statue ignores anyone who is both too weak and a stranger to Asamah.
			final boolean spoken = hasSpokenTheNameOfEvil(player);
			if (player.getLevel() < MIN_LEVEL)
			{
				return spoken ? "32109-0.htm" : getNoQuestMsg(player);
			}
			
			return spoken ? "32109-0a.htm" : "32109-0b.htm";
		}
		
		if (qs.isStarted())
		{
			return qs.isCond(1) ? "32109-1a.html" : "32109-2.html";
		}
		
		return getNoQuestMsg(player);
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
		
		// The helper plays the middle sound itself once the thirtieth fragment lands.
		if (giveItemRandomly(qs.getPlayer(), npc, GAZKH_FRAGMENT, 1, GAZKH_FRAGMENT_COUNT, 1, true) && qs.isCond(1))
		{
			qs.setCond(2);
		}
	}
	
	private static boolean hasSpokenTheNameOfEvil(Player player)
	{
		final QuestState qs = player.getQuestState(Q00126_TheNameOfEvil2.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
