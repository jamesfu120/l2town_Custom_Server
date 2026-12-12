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
package quests.Q00901_HowLavasaurusesAreMade;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * How Lavasauruses Are Made (901)
 * @author Mobius
 */
public class Q00901_HowLavasaurusesAreMade extends Quest
{
	// NPC
	private static final int ROONEY = 32049;
	
	// Monsters
	// The older the lavasaurus, the likelier it leaves something behind.
	private static final Map<Integer, Integer> LAVASAURUSES = new HashMap<>();
	static
	{
		LAVASAURUSES.put(18799, 20); // Lavasaurus Newborn
		LAVASAURUSES.put(18800, 30); // Lavasaurus Fledgling
		LAVASAURUSES.put(18801, 50); // Lavasaurus Adult
		LAVASAURUSES.put(18802, 60); // Lavasaurus Elderly
	}
	
	// Items
	private static final int FRAGMENT_STONE = 21909;
	private static final int FRAGMENT_HEAD = 21910;
	private static final int FRAGMENT_BODY = 21911;
	private static final int FRAGMENT_HORN = 21912;
	
	// Whichever fragment the roll lands on is the one that drops, whatever died.
	private static final int[] FRAGMENTS =
	{
		FRAGMENT_STONE,
		FRAGMENT_HEAD,
		FRAGMENT_BODY,
		FRAGMENT_HORN
	};
	
	// Rewards
	private static final int TOTEM_OF_BODY = 21899;
	private static final int TOTEM_OF_SPIRIT = 21900;
	private static final int TOTEM_OF_COURAGE = 21901;
	private static final int TOTEM_OF_FORTITUDE = 21902;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int FRAGMENT_COUNT = 10;
	
	public Q00901_HowLavasaurusesAreMade()
	{
		super(901);
		addStartNpc(ROONEY);
		addTalkId(ROONEY);
		addKillId(LAVASAURUSES.keySet());
		registerQuestItems(FRAGMENTS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32049-03.htm"))
		{
			return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
		}
		
		if (event.equals("32049-04.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		// Rooney only offers a totem once the fragments are on his bench.
		if (!qs.isCond(2) || hasAtLeastOneQuestItem(player, FRAGMENTS))
		{
			return null;
		}
		
		switch (event)
		{
			case "32049-08.html":
			case "32049-09.html":
			case "32049-10.html":
			case "32049-11.html":
			{
				return event;
			}
			case "32049-12.html":
			{
				giveTotem(qs, TOTEM_OF_BODY);
				return event;
			}
			case "32049-13.html":
			{
				giveTotem(qs, TOTEM_OF_SPIRIT);
				return event;
			}
			case "32049-14.html":
			{
				giveTotem(qs, TOTEM_OF_FORTITUDE);
				return event;
			}
			case "32049-15.html":
			{
				giveTotem(qs, TOTEM_OF_COURAGE);
				return event;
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
				return "32049-16.html";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "32049-01.htm" : "32049-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Rooney counts the fragments himself rather than trusting the journal.
		if (!hasAllFragments(player))
		{
			return qs.isCond(2) ? "32049-07.html" : "32049-05.html";
		}
		
		qs.setCond(2, true);
		takeItems(player, -1, FRAGMENTS);
		return "32049-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Every member on the hunt rolls for a fragment of their own.
		final Integer chance = LAVASAURUSES.get(npc.getId());
		final Party party = player.getParty();
		if (party == null)
		{
			rollFragment(player, npc, chance);
			return;
		}
		
		for (Player member : party.getMembers())
		{
			rollFragment(member, npc, chance);
		}
	}
	
	private void rollFragment(Player player, Npc npc, int chance)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		if (hasAllFragments(player) || (getRandom(100) >= chance))
		{
			return;
		}
		
		// The roll picks the fragment, and a full pile of that one wastes the drop.
		final int fragment = FRAGMENTS[getRandom(FRAGMENTS.length)];
		if (getQuestItemsCount(player, fragment) >= FRAGMENT_COUNT)
		{
			return;
		}
		
		giveItems(player, fragment, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		if (hasAllFragments(player))
		{
			qs.setCond(2, true);
		}
	}
	
	private void giveTotem(QuestState qs, int totemId)
	{
		giveItems(qs.getPlayer(), totemId, 1);
		qs.exitQuest(QuestFinishType.DAILY, true);
	}
	
	private boolean hasAllFragments(Player player)
	{
		for (int fragment : FRAGMENTS)
		{
			if (getQuestItemsCount(player, fragment) < FRAGMENT_COUNT)
			{
				return false;
			}
		}
		
		return true;
	}
}
