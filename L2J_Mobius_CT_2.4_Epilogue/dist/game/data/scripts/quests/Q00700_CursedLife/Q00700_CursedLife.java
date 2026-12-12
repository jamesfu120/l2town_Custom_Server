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
package quests.Q00700_CursedLife;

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
 * Cursed Life (700)
 * @author Mobius
 */
public class Q00700_CursedLife extends Quest
{
	// NPC
	private static final int ORBYU = 32560;
	
	// Monsters
	private static final int ROK = 25624;
	
	// Items
	private static final int SWALLOWED_BONES = 13874;
	private static final int SWALLOWED_STERNUM = 13873;
	private static final int SWALLOWED_SKULL = 13872;
	
	// The birds roll once for the three bones in this order, rarest first.
	private static final int[] BIRD_DROPS =
	{
		SWALLOWED_SKULL,
		SWALLOWED_STERNUM,
		SWALLOWED_BONES
	};
	
	private static final Map<Integer, int[]> MONSTERS = new HashMap<>();
	// @formatter:off
	static
	{
		MONSTERS.put(22602, new int[]{15, 139, 965}); // Mutant Bird lvl 1
		MONSTERS.put(22603, new int[]{15, 143, 999}); // Mutant Bird lvl 2
		MONSTERS.put(25627, new int[]{14, 125, 993}); // Mutant Bird lvl 3
		MONSTERS.put(22604, new int[]{ 5,  94, 994}); // Dra Hawk lvl 1
		MONSTERS.put(22605, new int[]{ 5,  99, 993}); // Dra Hawk lvl 2
		MONSTERS.put(25628, new int[]{ 3,  73, 991}); // Dra Hawk lvl 3
	}
	
	// Rok rolls each bone separately, one row per rung: chance, spread, base.
	private static final int[][] ROK_SKULLS =
	{
		{ 700,  1,  1}, { 885,  1,  2}, { 949,  1,  3}, { 966,  5,  4}, { 985,  9,  4},
		{ 993,  7, 13}, { 997, 15,  9}, { 999, 23, 53}, {1000, 49, 76}
	};
	
	private static final int[][] ROK_STERNUMS =
	{
		{ 520,  1,  1}, { 771,  1,  2}, { 836,  1,  3}, { 985,  2,  4}, { 995,  4,  5},
		{1000,  8,  6}
	};
	
	private static final int[][] ROK_BONES =
	{
		{ 185,  2,  1}, { 370,  6,  2}, { 570,  6,  7}, { 850,  6, 12}, {1000,  6, 17}
	};
	// @formatter:on
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int SWALLOWED_BONES_ADENA = 500;
	private static final int SWALLOWED_STERNUM_ADENA = 5000;
	private static final int SWALLOWED_SKULL_ADENA = 50000;
	private static final int BONUS = 16670;
	private static final int BONUS_COUNT = 10;
	
	public Q00700_CursedLife()
	{
		super(700, "Cursed Life");
		addStartNpc(ORBYU);
		addTalkId(ORBYU);
		addKillId(ROK);
		addKillId(MONSTERS.keySet());
		registerQuestItems(SWALLOWED_BONES, SWALLOWED_STERNUM, SWALLOWED_SKULL);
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
			case "32560-02.htm":
			{
				return qs.isCreated() && canStart(player) ? event : "32560-03.htm";
			}
			case "32560-04.htm":
			{
				return qs.isCreated() && canStart(player) ? event : null;
			}
			case "32560-05.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32560-09.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32560-10.html":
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
			return "32560-01.htm";
		}
		
		if (!qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		final long bones = getQuestItemsCount(player, SWALLOWED_BONES);
		final long sternums = getQuestItemsCount(player, SWALLOWED_STERNUM);
		final long skulls = getQuestItemsCount(player, SWALLOWED_SKULL);
		final long sum = bones + sternums + skulls;
		if (sum < 1)
		{
			return "32560-06.html";
		}
		
		final boolean bonus = sum >= BONUS_COUNT;
		giveAdena(player, (bones * SWALLOWED_BONES_ADENA) + (sternums * SWALLOWED_STERNUM_ADENA) + (skulls * SWALLOWED_SKULL_ADENA) + (bonus ? BONUS : 0), true);
		takeItems(player, -1, SWALLOWED_BONES, SWALLOWED_STERNUM, SWALLOWED_SKULL);
		return bonus ? "32560-08.html" : "32560-07.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Rok pays every member who is on the quest and close enough to see him fall.
		final int npcId = npc.getId();
		if (npcId == ROK)
		{
			final Party party = killer.getParty();
			if (party == null)
			{
				rewardBones(killer, npc);
				return;
			}
			
			for (Player member : party.getMembers())
			{
				rewardBones(member, npc);
			}
			
			return;
		}
		
		// The birds pay one drawn member, the killer counting twice in the draw.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final int[] chances = MONSTERS.get(npcId);
		final int roll = getRandom(1000);
		for (int i = 0; i < chances.length; i++)
		{
			if (roll < chances[i])
			{
				final Player winner = qs.getPlayer();
				giveItems(winner, BIRD_DROPS[i], 1);
				playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				return;
			}
		}
	}
	
	private void rewardBones(Player player, Npc npc)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		giveLadderDrop(player, SWALLOWED_SKULL, ROK_SKULLS);
		giveLadderDrop(player, SWALLOWED_STERNUM, ROK_STERNUMS);
		giveLadderDrop(player, SWALLOWED_BONES, ROK_BONES);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private void giveLadderDrop(Player player, int itemId, int[][] ladder)
	{
		final int roll = getRandom(1000);
		for (int[] rung : ladder)
		{
			if (roll < rung[0])
			{
				giveItems(player, itemId, getRandom(rung[1]) + rung[2]);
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
