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
package quests.Q00905_RefinedDragonBlood;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Refined Dragon Blood (905)
 * @author Mobius
 */
public class Q00905_RefinedDragonBlood extends Quest
{
	// NPCs
	private static final int[] SEPARATED_SOULS =
	{
		32864,
		32865,
		32866,
		32867,
		32868,
		32869,
		32870,
		32891
	};
	
	// Items
	private static final int UNREFINED_RED_DRAGON_BLOOD = 21913;
	private static final int UNREFINED_BLUE_DRAGON_BLOOD = 21914;
	private static final int REFINED_RED_DRAGON_BLOOD = 21903;
	private static final int REFINED_BLUE_DRAGON_BLOOD = 21904;
	
	// Monsters
	// One row per drake: the blood it carries, the chance of it, and the range it bleeds over.
	private static final Map<Integer, int[]> MONSTERS = new HashMap<>();
	// @formatter:off
	static
	{
		MONSTERS.put(22844, new int[]{UNREFINED_BLUE_DRAGON_BLOOD, 20, 0}); // Dragon Knight
		MONSTERS.put(22845, new int[]{UNREFINED_BLUE_DRAGON_BLOOD, 20, 0}); // Dragon Knight
		MONSTERS.put(22846, new int[]{UNREFINED_BLUE_DRAGON_BLOOD, 20, 0}); // Elite Dragon Knight
		MONSTERS.put(22848, new int[]{UNREFINED_RED_DRAGON_BLOOD, 20, 0}); // Drake Leader
		MONSTERS.put(22849, new int[]{UNREFINED_RED_DRAGON_BLOOD, 20, 0}); // Drake Warrior
		MONSTERS.put(22850, new int[]{UNREFINED_RED_DRAGON_BLOOD, 20, 0}); // Drake Scout
		MONSTERS.put(22851, new int[]{UNREFINED_RED_DRAGON_BLOOD, 20, 0}); // Drake Mage
		MONSTERS.put(22852, new int[]{UNREFINED_BLUE_DRAGON_BLOOD, 20, 0}); // Dragon Guard
		MONSTERS.put(22853, new int[]{UNREFINED_BLUE_DRAGON_BLOOD, 30, 1500}); // Dragon Mage
	}
	// @formatter:on
	
	// Misc
	private static final int MIN_LEVEL = 83;
	private static final int DRAGON_BLOOD_COUNT = 10;
	
	public Q00905_RefinedDragonBlood()
	{
		super(905);
		addStartNpc(SEPARATED_SOULS);
		addTalkId(SEPARATED_SOULS);
		addKillId(MONSTERS.keySet());
		registerQuestItems(UNREFINED_RED_DRAGON_BLOOD, UNREFINED_BLUE_DRAGON_BLOOD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		switch (event)
		{
			case "32864-04.htm":
			{
				return qs.isCreated() ? event : null;
			}
			case "32864-05.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32864-09.html":
			case "32864-10.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "32864-11.html":
			{
				return refineBlood(qs, REFINED_RED_DRAGON_BLOOD, event);
			}
			case "32864-12.html":
			{
				return refineBlood(qs, REFINED_BLUE_DRAGON_BLOOD, event);
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted())
		{
			if (!qs.isNowAvailable())
			{
				return "32864-03.html";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			return player.getLevel() < MIN_LEVEL ? "32864-02.html" : "32864-01.htm";
		}
		
		if (qs.isCond(1))
		{
			return "32864-06.html";
		}
		
		if (!qs.isCond(2))
		{
			return getNoQuestMsg(player);
		}
		
		// The soul explains itself once, then gets to the point.
		if (qs.isSet("wait"))
		{
			return "32864-08.html";
		}
		
		qs.set("wait", 1);
		return "32864-07.html";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final int[] drop = MONSTERS.get(npc.getId());
		if ((drop[2] > 0) && !LocationUtil.checkIfInRange(drop[2], npc, player, true))
		{
			return;
		}
		
		if ((getRandom(100) >= drop[1]) || (getQuestItemsCount(player, drop[0]) >= DRAGON_BLOOD_COUNT))
		{
			return;
		}
		
		giveItems(player, drop[0], 1);
		if ((getQuestItemsCount(player, UNREFINED_RED_DRAGON_BLOOD) >= DRAGON_BLOOD_COUNT) && (getQuestItemsCount(player, UNREFINED_BLUE_DRAGON_BLOOD) >= DRAGON_BLOOD_COUNT))
		{
			qs.setCond(2, true);
			return;
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	private String refineBlood(QuestState qs, int itemId, String page)
	{
		if (!qs.isCond(2))
		{
			return null;
		}
		
		final Player player = qs.getPlayer();
		giveItems(player, itemId, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.exitQuest(QuestFinishType.DAILY, true);
		return page;
	}
}
