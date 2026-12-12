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
package quests.Q00455_WingsOfSand;

import java.util.Arrays;
import java.util.List;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Wings of Sand (455)
 * @author Zoey76, Mobius
 */
public class Q00455_WingsOfSand extends Quest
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
	
	// Monsters
	private static final int EMERALD_HORN = 25718;
	private static final int DUST_RIDER = 25719;
	private static final int BLEEDING_FLY = 25720;
	private static final int BLACK_DAGGER_WING = 25721;
	private static final int SHADOW_SUMMONER = 25722;
	private static final int SPIKE_SLASHER = 25723;
	private static final int MUSCLE_BOMBER = 25724;
	
	// Item
	private static final int LARGE_BABY_DRAGON = 17250;
	private static final List<Integer> ARMOR_PARTS = Arrays.asList(15660, 15661, 15662, 15663, 15664, 15665, 15666, 15667, 15668, 15669, 15670, 15671, 15672, 15673, 15674, 15675, 15691);
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	public Q00455_WingsOfSand()
	{
		super(455);
		addStartNpc(SEPARATED_SOULS);
		addTalkId(SEPARATED_SOULS);
		addKillId(EMERALD_HORN, DUST_RIDER, BLEEDING_FLY, BLACK_DAGGER_WING, SHADOW_SUMMONER, SPIKE_SLASHER, MUSCLE_BOMBER);
		registerQuestItems(LARGE_BABY_DRAGON);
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
		if (player.getLevel() >= MIN_LEVEL)
		{
			switch (event)
			{
				case "32864-02.htm":
				case "32864-03.htm":
				case "32864-04.htm":
				{
					htmltext = event;
					break;
				}
				case "32864-05.htm":
				{
					if (!qs.isCreated())
					{
						break;
					}
					
					qs.startQuest();
					htmltext = event;
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					htmltext = "32864-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "32864-06.html";
						break;
					}
					case 2:
					{
						giveItems(qs);
						htmltext = "32864-07.html";
						break;
					}
					case 3:
					{
						giveItems(qs);
						htmltext = "32864-07.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = "32864-08.html";
				}
				else
				{
					qs.setState(State.CREATED);
					if (player.getLevel() >= MIN_LEVEL)
					{
						htmltext = "32864-01.htm";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Reward the player.
	 * @param qs the quest state of the player to reward
	 */
	private void giveItems(QuestState qs)
	{
		final Player player = qs.getPlayer();
		int chance;
		int parts;
		for (int i = 1; i <= (qs.getCond() - 1); i++)
		{
			chance = getRandom(1000);
			parts = getRandom(1, 2);
			if (chance < 50)
			{
				giveItems(player, getRandom(15815, 15825), 1); // Weapon Recipes
			}
			else if (chance < 100)
			{
				giveItems(player, getRandom(15792, 15808), parts); // Armor Recipes
			}
			else if (chance < 150)
			{
				giveItems(player, getRandom(15809, 15811), parts); // Jewelry Recipes
			}
			else if (chance < 250)
			{
				giveItems(player, ARMOR_PARTS.get(getRandom(ARMOR_PARTS.size())), parts); // Armor Parts
			}
			else if (chance < 500)
			{
				giveItems(player, getRandom(15634, 15644), parts); // Weapon Parts
			}
			else if (chance < 750)
			{
				giveItems(player, getRandom(15769, 15771), parts); // Jewelry Parts
			}
			else if (chance < 900)
			{
				giveItems(player, getRandom(9552, 9557), 1); // Crystals
			}
			else if (chance < 970)
			{
				giveItems(player, 6578, 1); // Blessed Scroll: Enchant Armor (S-Grade)
			}
			else
			{
				giveItems(player, 6577, 1); // Blessed Scroll: Enchant Weapon (S-Grade)
			}
		}
		
		qs.exitQuest(QuestFinishType.DAILY, true);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		// Retail hands one to every member in range with room for it, no roll.
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || (getQuestItemsCount(player, LARGE_BABY_DRAGON) >= 2) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			return;
		}
		
		giveItems(player, LARGE_BABY_DRAGON, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.setCond((getQuestItemsCount(player, LARGE_BABY_DRAGON) >= 1) ? 2 : 3, true);
	}
}
