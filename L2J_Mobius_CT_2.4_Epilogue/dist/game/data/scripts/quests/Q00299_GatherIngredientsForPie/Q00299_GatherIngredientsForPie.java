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
package quests.Q00299_GatherIngredientsForPie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Gather Ingredients for Pie (299)
 * @author xban1x, Mobius
 */
public class Q00299_GatherIngredientsForPie extends Quest
{
	// NPCs
	private static final int LARS = 30063;
	private static final int BRIGHT = 30466;
	private static final int EMILLY = 30620;
	
	// Monsters
	private static final Map<Integer, Integer> MONSTERS_CHANCES = new HashMap<>(2);
	
	// Items
	private static final int FRUIT_BASKET = 7136;
	private static final int AVELLAN_SPICE = 7137;
	private static final int HONEY_POUCH = 7138;
	
	// Rewards
	private static final List<ItemChanceHolder> REWARDS = new ArrayList<>(5);
	
	// Misc
	private static final int MIN_LEVEL = 34;
	private static final int HONEY_COUNT = 100;
	static
	{
		MONSTERS_CHANCES.put(20934, 700); // Wasp Worker
		MONSTERS_CHANCES.put(20935, 770); // Wasp Leader
		REWARDS.add(new ItemChanceHolder(57, 400, 25000)); // Adena
		REWARDS.add(new ItemChanceHolder(1865, 550, 50)); // Varnish
		REWARDS.add(new ItemChanceHolder(1870, 700, 50)); // Coal
		REWARDS.add(new ItemChanceHolder(1869, 850, 50)); // Iron Ore
		REWARDS.add(new ItemChanceHolder(1871, 1000, 50)); // Charcoal
	}
	
	public Q00299_GatherIngredientsForPie()
	{
		super(299, "Gather Ingredients for Pie");
		addStartNpc(EMILLY);
		addTalkId(LARS, BRIGHT, EMILLY);
		addKillId(MONSTERS_CHANCES.keySet());
		registerQuestItems(FRUIT_BASKET, HONEY_POUCH, AVELLAN_SPICE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String html = null;
		
		switch (event)
		{
			case "30063-02.html":
			{
				if (qs.isCond(3))
				{
					giveItems(player, AVELLAN_SPICE, 1);
					qs.setCond(4, true);
					html = event;
				}
				break;
			}
			case "30466-02.html":
			{
				if (qs.isCond(5))
				{
					giveItems(player, FRUIT_BASKET, 1);
					qs.setCond(6, true);
					html = event;
				}
				break;
			}
			case "30620-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				html = event;
				break;
			}
			case "30620-06.html":
			{
				if (qs.isCond(2) && (getQuestItemsCount(player, HONEY_POUCH) >= HONEY_COUNT))
				{
					takeItems(player, HONEY_POUCH, -1);
					qs.setCond(3, true);
					html = event;
				}
				else
				{
					html = "30620-07.html";
				}
				break;
			}
			case "30620-10.html":
			{
				if (qs.isCond(4) && hasQuestItems(player, AVELLAN_SPICE))
				{
					takeItems(player, AVELLAN_SPICE, -1);
					qs.setCond(5, true);
					html = event;
				}
				else
				{
					html = "30620-11.html";
				}
				break;
			}
			case "30620-14.html":
			{
				if (qs.isCond(6) && hasQuestItems(player, FRUIT_BASKET))
				{
					takeItems(player, FRUIT_BASKET, -1);
					final int chance = getRandom(1000);
					for (ItemChanceHolder holder : REWARDS)
					{
						if (holder.getChance() > chance)
						{
							rewardItems(player, holder);
							break;
						}
					}
					
					qs.exitQuest(true, true);
					html = event;
				}
				else
				{
					html = "30620-15.html";
				}
				break;
			}
		}
		
		return html;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		final int npcId = npc.getId();
		if (npcId == LARS)
		{
			if (qs.isCond(3))
			{
				return "30063-01.html";
			}
			
			return qs.isCond(4) ? "30063-03.html" : getNoQuestMsg(talker);
		}
		
		if (npcId == BRIGHT)
		{
			if (qs.isCond(5))
			{
				return "30466-01.html";
			}
			
			return qs.isCond(6) ? "30466-03.html" : getNoQuestMsg(talker);
		}
		
		if (qs.isCreated())
		{
			return (talker.getLevel() >= MIN_LEVEL) ? "30620-01.htm" : "30620-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		switch (qs.getCond())
		{
			case 1:
			{
				return "30620-05.html";
			}
			case 2:
			{
				return (getQuestItemsCount(talker, HONEY_POUCH) >= HONEY_COUNT) ? "30620-04.html" : getNoQuestMsg(talker);
			}
			case 3:
			{
				return "30620-08.html";
			}
			case 4:
			{
				return hasQuestItems(talker, AVELLAN_SPICE) ? "30620-09.html" : getNoQuestMsg(talker);
			}
			case 5:
			{
				return "30620-12.html";
			}
			case 6:
			{
				return hasQuestItems(talker, FRUIT_BASKET) ? "30620-13.html" : getNoQuestMsg(talker);
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer once at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		if ((getRandom(1000) < MONSTERS_CHANCES.get(npc.getId()).intValue()) //
			&& (getQuestItemsCount(member, HONEY_POUCH) < HONEY_COUNT) //
			&& giveItemRandomly(member, npc, HONEY_POUCH, 1, HONEY_COUNT, 1, true))
		{
			qs.setCond(2);
		}
	}
}
