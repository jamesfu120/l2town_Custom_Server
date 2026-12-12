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
package quests.Q00266_PleasOfPixies;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Pleas of Pixies (266)
 * @author xban1x, Mobius
 */
public class Q00266_PleasOfPixies extends Quest
{
	// NPC
	private static final int PIXY_MURIKA = 31852;
	
	// Items
	private static final int PREDATORS_FANG = 1334;
	
	// Monsters. Retail spreads these two over the party, the red keltirs go to the killer alone.
	private static final int ELDER_RED_KELTIR = 20537;
	private static final int GRAY_WOLF = 20525;
	
	// Monster id to fang tiers, tested in order against one roll out of 10.
	private static final Map<Integer, List<FangDrop>> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(ELDER_RED_KELTIR, Arrays.asList(new FangDrop(10, 2)));
		MONSTERS.put(GRAY_WOLF, Arrays.asList(new FangDrop(5, 2), new FangDrop(10, 3)));
		MONSTERS.put(20534, Arrays.asList(new FangDrop(6, 1))); // Red Keltir
		MONSTERS.put(20530, Arrays.asList(new FangDrop(8, 1))); // Young Red Keltir
	}
	
	// Rewards
	private static final Map<Integer, List<ItemHolder>> REWARDS = new HashMap<>();
	static
	{
		REWARDS.put(0, Arrays.asList(new ItemHolder(1337, 1), new ItemHolder(3032, 1))); // Emerald, Recipe: Spiritshot D
		REWARDS.put(1, Arrays.asList(new ItemHolder(2176, 1), new ItemHolder(1338, 1))); // Recipe: Leather Boots, Blue Onyx
		REWARDS.put(2, Arrays.asList(new ItemHolder(1339, 1), new ItemHolder(1061, 1))); // Onyx, Greater Healing Potion
		REWARDS.put(3, Arrays.asList(new ItemHolder(1336, 1), new ItemHolder(1060, 1))); // Glass Shard, Lesser Healing Potion
	}
	
	// Misc
	private static final int MIN_LEVEL = 3;
	private static final int REQUIRED_FANGS = 100;
	
	public Q00266_PleasOfPixies()
	{
		super(266, "Pleas of Pixies");
		addStartNpc(PIXY_MURIKA);
		addTalkId(PIXY_MURIKA);
		addKillId(MONSTERS.keySet());
		registerQuestItems(PREDATORS_FANG);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("31852-04.htm") || (player.getRace() != Race.ELF) || (player.getLevel() < MIN_LEVEL))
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
			if (player.getRace() != Race.ELF)
			{
				return "31852-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "31852-03.htm" : "31852-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the fang count alone, not on the cond.
		if (getQuestItemsCount(player, PREDATORS_FANG) < REQUIRED_FANGS)
		{
			return "31852-05.html";
		}
		
		final int chance = getRandom(100);
		final int reward;
		if (chance < 2)
		{
			reward = 0;
			playSound(player, QuestSound.ITEMSOUND_QUEST_JACKPOT);
		}
		else if (chance < 20)
		{
			reward = 1;
		}
		else if (chance < 45)
		{
			reward = 2;
		}
		else
		{
			reward = 3;
		}
		
		for (ItemHolder item : REWARDS.get(reward))
		{
			rewardItems(player, item);
		}
		
		qs.exitQuest(true, true);
		return "31852-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail spreads the elder keltir and gray wolf drops over the party, the red keltirs go to the killer alone.
		final int npcId = npc.getId();
		final QuestState qs = ((npcId == ELDER_RED_KELTIR) || (npcId == GRAY_WOLF)) ? getRandomPartyMemberState(killer, 1, 1, npc) : getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final int chance = getRandom(10);
		for (FangDrop drop : MONSTERS.get(npcId))
		{
			if (chance >= drop.getChance())
			{
				continue;
			}
			
			if (giveItemRandomly(qs.getPlayer(), npc, PREDATORS_FANG, drop.getCount(), REQUIRED_FANGS, 1, true))
			{
				qs.setCond(2);
			}
			break;
		}
	}
	
	private static class FangDrop
	{
		private final int _chance;
		private final int _count;
		
		public FangDrop(int chance, int count)
		{
			_chance = chance;
			_count = count;
		}
		
		public int getChance()
		{
			return _chance;
		}
		
		public int getCount()
		{
			return _count;
		}
	}
}
