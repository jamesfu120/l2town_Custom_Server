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
package quests.Q00644_GraveRobberAnnihilation;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Grave Robber Annihilation (644)
 * @author Mobius
 */
public class Q00644_GraveRobberAnnihilation extends Quest
{
	// NPC
	private static final int KARUDA = 32017;
	
	// Item
	private static final int ORC_GOODS = 8088;
	
	// Misc
	private static final int MIN_LEVEL = 20;
	private static final int ORC_GOODS_REQUIRED_COUNT = 120;
	
	// Monsters
	private static final Map<Integer, Double> MONSTER_DROP_CHANCES = new HashMap<>();
	static
	{
		MONSTER_DROP_CHANCES.put(22003, 0.714); // Grave Robber Scout
		MONSTER_DROP_CHANCES.put(22004, 0.841); // Grave Robber Lookout
		MONSTER_DROP_CHANCES.put(22005, 0.746); // Grave Robber Guard
		MONSTER_DROP_CHANCES.put(22006, 0.778); // Grave Robber Ranger
		MONSTER_DROP_CHANCES.put(22008, 0.810); // Grave Robber Fighter
	}
	
	// Rewards
	private static final Map<String, ItemHolder> REWARDS = new HashMap<>();
	static
	{
		REWARDS.put("varnish", new ItemHolder(1865, 30)); // Varnish
		REWARDS.put("animalskin", new ItemHolder(1867, 40)); // Animal Skin
		REWARDS.put("animalbone", new ItemHolder(1872, 40)); // Animal Bone
		REWARDS.put("charcoal", new ItemHolder(1871, 30)); // Charcoal
		REWARDS.put("coal", new ItemHolder(1870, 30)); // Coal
		REWARDS.put("ironore", new ItemHolder(1869, 30)); // Iron Ore
	}
	
	public Q00644_GraveRobberAnnihilation()
	{
		super(644, "Grave Robber Annihilation");
		addStartNpc(KARUDA);
		addTalkId(KARUDA);
		addKillId(MONSTER_DROP_CHANCES.keySet());
		registerQuestItems(ORC_GOODS);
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
			case "32017-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32017-06.html":
			{
				return qs.isCond(2) && (getQuestItemsCount(player, ORC_GOODS) >= ORC_GOODS_REQUIRED_COUNT) ? event : null;
			}
			case "varnish":
			case "animalskin":
			case "animalbone":
			case "charcoal":
			case "coal":
			case "ironore":
			{
				if (!qs.isCond(2) || (getQuestItemsCount(player, ORC_GOODS) < ORC_GOODS_REQUIRED_COUNT))
				{
					return null;
				}
				
				final ItemHolder reward = REWARDS.get(event);
				giveItems(player, reward.getId(), reward.getCount());
				qs.exitQuest(true, true);
				return "32017-07.html";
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
			return player.getLevel() >= MIN_LEVEL ? "32017-01.htm" : "32017-02.htm";
		}
		
		if (qs.isStarted())
		{
			return qs.isCond(2) && (getQuestItemsCount(player, ORC_GOODS) >= ORC_GOODS_REQUIRED_COUNT) ? "32017-04.html" : "32017-05.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		// The helper plays the middle sound itself once the last of the goods lands.
		if (giveItemRandomly(qs.getPlayer(), npc, ORC_GOODS, 1, ORC_GOODS_REQUIRED_COUNT, MONSTER_DROP_CHANCES.get(npc.getId()), true))
		{
			qs.setCond(2);
		}
	}
}
