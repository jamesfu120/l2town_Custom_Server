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
package quests.Q00280_TheFoodChain;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Food Chain (280)
 * @author xban1x, Mobius
 */
public class Q00280_TheFoodChain extends Quest
{
	// Npc
	private static final int BIXON = 32175;
	
	// Items
	private static final int GREY_KELTIR_TOOTH = 9809;
	private static final int BLACK_WOLF_TOOTH = 9810;
	
	// Monster id to the tooth it yields, and to the tiers tested in order against one roll out of 1000.
	private static final Map<Integer, Integer> MONSTER_ITEM = new HashMap<>();
	private static final Map<Integer, List<ToothDrop>> MONSTER_CHANCE = new HashMap<>();
	static
	{
		MONSTER_ITEM.put(22229, GREY_KELTIR_TOOTH);
		MONSTER_ITEM.put(22230, GREY_KELTIR_TOOTH);
		MONSTER_ITEM.put(22231, GREY_KELTIR_TOOTH);
		MONSTER_ITEM.put(22232, BLACK_WOLF_TOOTH);
		MONSTER_ITEM.put(22233, BLACK_WOLF_TOOTH);
		MONSTER_CHANCE.put(22229, Arrays.asList(new ToothDrop(1000, 1)));
		MONSTER_CHANCE.put(22230, Arrays.asList(new ToothDrop(500, 1), new ToothDrop(1000, 2)));
		MONSTER_CHANCE.put(22231, Arrays.asList(new ToothDrop(1000, 2)));
		MONSTER_CHANCE.put(22232, Arrays.asList(new ToothDrop(1000, 3)));
		MONSTER_CHANCE.put(22233, Arrays.asList(new ToothDrop(500, 3), new ToothDrop(1000, 4)));
	}
	
	// Rewards
	private static final int[] REWARDS =
	{
		28,
		35,
		41,
		48,
		116,
	};
	
	// Misc
	private static final int MIN_LEVEL = 3;
	private static final int TEETH_COUNT = 25;
	
	public Q00280_TheFoodChain()
	{
		super(280, "The Food Chain");
		addStartNpc(BIXON);
		addTalkId(BIXON);
		addKillId(MONSTER_ITEM.keySet());
		registerQuestItems(GREY_KELTIR_TOOTH, BLACK_WOLF_TOOTH);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "32175-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "32175-06.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (hasAtLeastOneQuestItem(player, getRegisteredItemIds()))
				{
					giveAdena(player, 2 * (getQuestItemsCount(player, GREY_KELTIR_TOOTH) + getQuestItemsCount(player, BLACK_WOLF_TOOTH)), true);
					takeItems(player, -1, GREY_KELTIR_TOOTH, BLACK_WOLF_TOOTH);
					htmltext = event;
				}
				else
				{
					htmltext = "32175-07.html";
				}
				break;
			}
			case "32175-08.html":
			{
				htmltext = event;
				break;
			}
			case "32175-09.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "32175-11.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				final long greyTeeth = getQuestItemsCount(player, GREY_KELTIR_TOOTH);
				if ((greyTeeth + getQuestItemsCount(player, BLACK_WOLF_TOOTH)) < TEETH_COUNT)
				{
					htmltext = "32175-10.html";
					break;
				}
				
				// Retail spends the grey teeth first and tops the twenty five up from the black ones.
				if (greyTeeth >= TEETH_COUNT)
				{
					takeItems(player, GREY_KELTIR_TOOTH, TEETH_COUNT);
				}
				else
				{
					takeItems(player, GREY_KELTIR_TOOTH, greyTeeth);
					takeItems(player, BLACK_WOLF_TOOTH, TEETH_COUNT - greyTeeth);
				}
				
				rewardItems(player, REWARDS[getRandom(REWARDS.length)], 1);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCreated())
		{
			return (talker.getLevel() >= MIN_LEVEL) ? "32175-01.htm" : "32175-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		return hasAtLeastOneQuestItem(talker, getRegisteredItemIds()) ? "32175-05.html" : "32175-04.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers only the killer for this quest, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final int npcId = npc.getId();
		final int chance = getRandom(1000);
		for (ToothDrop drop : MONSTER_CHANCE.get(npcId))
		{
			if (chance < drop.getRollCeiling())
			{
				giveItemRandomly(killer, MONSTER_ITEM.get(npcId).intValue(), drop.getCount(), 0, 1, true);
				return;
			}
		}
	}
	
	private static class ToothDrop
	{
		private final int _rollCeiling;
		private final int _count;
		
		public ToothDrop(int rollCeiling, int count)
		{
			_rollCeiling = rollCeiling;
			_count = count;
		}
		
		public int getRollCeiling()
		{
			return _rollCeiling;
		}
		
		public int getCount()
		{
			return _count;
		}
	}
}
