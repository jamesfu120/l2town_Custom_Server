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
package quests.Q00691_MatrasSuspiciousRequest;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Matras' Suspicious Request (691)
 * @author Mobius
 */
public class Q00691_MatrasSuspiciousRequest extends Quest
{
	// NPC
	private static final int MATRAS = 32245;
	
	// Items
	private static final int RED_GEM = 10372;
	private static final int DYNASTY_SOUL_II = 10413;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int GEMS_PER_SOUL = 744;
	private static final int ADENA_PER_GEM = 10000;
	private static final String SUBMITTED_GEMS = "submitted_gems";
	
	// The roll is inclusive here, so a row of N lands on N + 1 draws in 1000.
	// Then how many gems drop when it lands, and when it fails.
	private static final Map<Integer, int[]> MONSTERS = new HashMap<>();
	static
	{
		// @formatter:off
		MONSTERS.put(22363, new int[] { 897, 1, 0 }); // Destroyed Corpse
		MONSTERS.put(22364, new int[] { 261, 1, 0 }); // Soul Invader
		MONSTERS.put(22365, new int[] { 560, 1, 0 }); // Guard of the Maze
		MONSTERS.put(22366, new int[] { 560, 1, 0 }); // Guard of the Maze
		MONSTERS.put(22367, new int[] { 190, 1, 0 }); // Mage of the Maze
		MONSTERS.put(22368, new int[] { 129, 3, 2 }); // Guard Captain of the Maze
		MONSTERS.put(22369, new int[] { 210, 1, 0 }); // Bishop of the Maze
		MONSTERS.put(22370, new int[] { 787, 1, 0 }); // Guard Captain of the Pathway
		MONSTERS.put(22371, new int[] { 257, 1, 0 }); // Guard of the Pathway
		MONSTERS.put(22372, new int[] { 656, 1, 0 }); // Mage of the Pathway
		// @formatter:on
	}
	
	public Q00691_MatrasSuspiciousRequest()
	{
		super(691, "Matras' Suspicious Request");
		addStartNpc(MATRAS);
		addTalkId(MATRAS);
		addKillId(MONSTERS.keySet());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32245-02.htm") || event.equals("32245-04.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			// The first page only puts the case; the accept lands on the second.
			if (event.equals("32245-04.htm"))
			{
				qs.startQuest();
			}
			
			return event;
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		switch (event)
		{
			case "32245-11.html":
			{
				return event;
			}
			case "32245-08.html":
			{
				final long brought = getQuestItemsCount(player, RED_GEM);
				final int submitted = qs.getInt(SUBMITTED_GEMS) + (int) brought;
				takeItems(player, RED_GEM, brought);
				qs.set(SUBMITTED_GEMS, Integer.toString(submitted));
				return getHtm(player, event).replace("%itemcount%", Integer.toString(submitted));
			}
			case "take_reward":
			{
				final int submitted = qs.getInt(SUBMITTED_GEMS);
				if (submitted < GEMS_PER_SOUL)
				{
					return getHtm(player, "32245-10.html").replace("%itemcount%", Integer.toString(submitted));
				}
				
				qs.set(SUBMITTED_GEMS, Integer.toString(submitted - GEMS_PER_SOUL));
				giveItems(player, DYNASTY_SOUL_II, 1);
				return "32245-09.html";
			}
			case "32245-12.html":
			{
				giveAdena(player, (long) qs.getInt(SUBMITTED_GEMS) * ADENA_PER_GEM, true);
				qs.exitQuest(true, true);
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
			return player.getLevel() >= MIN_LEVEL ? "32245-01.htm" : "32245-03.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (hasQuestItems(player, RED_GEM))
		{
			return "32245-05.html";
		}
		
		final int submitted = qs.getInt(SUBMITTED_GEMS);
		if (submitted == 0)
		{
			return "32245-06.html";
		}
		
		return getHtm(player, "32245-07.html").replace("%itemcount%", Integer.toString(submitted));
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		// A failed roll still pays on the maze captain, so it never drops nothing.
		final int[] drop = MONSTERS.get(npc.getId());
		final int count = getRandom(1000) <= drop[0] ? drop[1] : drop[2];
		if (count == 0)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, RED_GEM, count);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
