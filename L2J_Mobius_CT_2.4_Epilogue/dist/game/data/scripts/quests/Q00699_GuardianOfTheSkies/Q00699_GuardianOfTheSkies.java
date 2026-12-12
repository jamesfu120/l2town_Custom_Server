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
package quests.Q00699_GuardianOfTheSkies;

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
 * Guardian of the Skies (699)
 * @author Mobius
 */
public class Q00699_GuardianOfTheSkies extends Quest
{
	// NPC
	private static final int LEKON = 32557;
	
	// Monsters
	private static final int VALDSTONE = 25623;
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(22614, 840); // Vulture Rider lvl 1
		MONSTERS.put(22615, 857); // Vulture Rider lvl 2
		MONSTERS.put(25633, 719); // Vulture Rider lvl 3
	}
	
	// Item
	private static final int VULTURES_GOLDEN_FEATHER = 13871;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int VULTURES_GOLDEN_FEATHER_ADENA = 1500;
	private static final int BONUS = 8335;
	private static final int BONUS_COUNT = 10;
	
	public Q00699_GuardianOfTheSkies()
	{
		super(699, "Guardian of the Skies");
		addStartNpc(LEKON);
		addTalkId(LEKON);
		addKillId(VALDSTONE);
		addKillId(MONSTERS.keySet());
		registerQuestItems(VULTURES_GOLDEN_FEATHER);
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
			case "32557-03.htm":
			{
				return qs.isCreated() && canStart(player) ? event : null;
			}
			case "32557-04.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32557-08.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32557-09.html":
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
			return canStart(player) ? "32557-01.htm" : "32557-02.htm";
		}
		
		if (!qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		final long feathers = getQuestItemsCount(player, VULTURES_GOLDEN_FEATHER);
		if (feathers < 1)
		{
			return "32557-05.html";
		}
		
		final boolean bonus = feathers >= BONUS_COUNT;
		giveAdena(player, (feathers * VULTURES_GOLDEN_FEATHER_ADENA) + (bonus ? BONUS : 0), true);
		takeItems(player, VULTURES_GOLDEN_FEATHER, -1);
		return bonus ? "32557-07.html" : "32557-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The riders pay one drawn member, the killer counting twice in the draw.
		final int npcId = npc.getId();
		if (npcId != VALDSTONE)
		{
			final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
			if ((qs != null) && (getRandom(1000) < MONSTERS.get(npcId)))
			{
				final Player winner = qs.getPlayer();
				giveItems(winner, VULTURES_GOLDEN_FEATHER, 1);
				playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			
			return;
		}
		
		// Valdstone pays every member who is on the quest and close enough to see him fall.
		final Party party = killer.getParty();
		if (party == null)
		{
			rewardFeathers(killer, npc);
			return;
		}
		
		for (Player member : party.getMembers())
		{
			rewardFeathers(member, npc);
		}
	}
	
	private void rewardFeathers(Player player, Npc npc)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		final int chance = getRandom(1000);
		final int amount;
		if (chance < 215)
		{
			amount = getRandom(10) + 90;
		}
		else if (chance < 446)
		{
			amount = getRandom(10) + 80;
		}
		else if (chance < 715)
		{
			amount = getRandom(10) + 70;
		}
		else
		{
			amount = getRandom(10) + 60;
		}
		
		giveItems(player, VULTURES_GOLDEN_FEATHER, amount);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10273_GoodDayToFly.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
