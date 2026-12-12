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
package quests.Q00701_ProofOfExistence;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10273_GoodDayToFly.Q10273_GoodDayToFly;

/**
 * Proof of Existence (701)
 * @author Mobius
 */
public class Q00701_ProofOfExistence extends Quest
{
	// NPC
	private static final int ARTIUS = 32559;
	
	// Items
	private static final int DEADMANS_REMAINS = 13875;
	private static final int BANSHEE_QUEENS_EYE = 13876;
	
	// Monsters
	private static final int ENIRA = 25625;
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(22606, 518); // Floating Skull
		MOBS.put(22607, 858); // Floating Skull
		MOBS.put(22608, 482); // Floating Zombie
		MOBS.put(22609, 466); // Floating Zombie
		MOBS.put(25629, 735); // Floating Skull (Enira's Evil Spirit)
		MOBS.put(25630, 391); // Floating Zombie (Enira's Evil Spirit)
	}
	
	// Enira rolls one row: chance, spread, base.
	private static final int[][] ENIRA_EYES =
	{
		// @formatter:off
		{ 708, 2,  1}, { 978, 3,  3}, { 994, 4,  6}, { 998, 4, 10}, {1000, 5, 14}
		// @formatter:on
	};
	
	// Misc
	private static final int MIN_LEVEL = 78;
	private static final int DEADMANS_REMAINS_ADENA = 2500;
	private static final int BANSHEE_QUEENS_EYE_ADENA = 50000;
	private static final int BONUS = 23835;
	
	public Q00701_ProofOfExistence()
	{
		super(701, "Proof of Existence");
		addStartNpc(ARTIUS);
		addTalkId(ARTIUS);
		addKillId(MOBS.keySet());
		addKillId(ENIRA);
		registerQuestItems(DEADMANS_REMAINS, BANSHEE_QUEENS_EYE);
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
			case "32559-03.htm":
			{
				return qs.isCreated() && canStart(player) ? event : null;
			}
			case "32559-04.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32559-08.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32559-09.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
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
			return canStart(player) ? "32559-01.htm" : "32559-02.htm";
		}
		
		if (!qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		final long remains = getQuestItemsCount(player, DEADMANS_REMAINS);
		if (hasQuestItems(player, BANSHEE_QUEENS_EYE))
		{
			giveAdena(player, (remains * DEADMANS_REMAINS_ADENA) + (getQuestItemsCount(player, BANSHEE_QUEENS_EYE) * BANSHEE_QUEENS_EYE_ADENA) + BONUS, true);
			takeItems(player, -1, BANSHEE_QUEENS_EYE, DEADMANS_REMAINS);
			return "32559-07.html";
		}
		
		if (remains < 1)
		{
			return "32559-05.html";
		}
		
		giveAdena(player, remains * DEADMANS_REMAINS_ADENA, true);
		takeItems(player, DEADMANS_REMAINS, -1);
		return "32559-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Enira pays every member who is on the quest and close enough to see her fall.
		final int npcId = npc.getId();
		if (npcId == ENIRA)
		{
			final Party party = killer.getParty();
			if (party == null)
			{
				rewardEye(killer, npc);
				return;
			}
			
			for (Player member : party.getMembers())
			{
				rewardEye(member, npc);
			}
			
			return;
		}
		
		// The lesser undead pay one drawn member, the killer counting twice in the draw.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if ((qs == null) || (getRandom(1000) >= MOBS.get(npcId)))
		{
			return;
		}
		
		final Player winner = qs.getPlayer();
		giveItems(winner, DEADMANS_REMAINS, 1);
		playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private void rewardEye(Player player, Npc npc)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		final int roll = getRandom(1000);
		for (int[] rung : ENIRA_EYES)
		{
			if (roll < rung[0])
			{
				giveItems(player, BANSHEE_QUEENS_EYE, getRandom(rung[1]) + rung[2]);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				return;
			}
		}
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10273_GoodDayToFly.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
