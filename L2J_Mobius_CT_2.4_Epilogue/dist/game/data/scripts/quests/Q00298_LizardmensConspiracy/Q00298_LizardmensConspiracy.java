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
package quests.Q00298_LizardmensConspiracy;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Lizardmen's Conspiracy (298)
 * @author xban1x, Mobius
 */
public class Q00298_LizardmensConspiracy extends Quest
{
	// NPCs
	private static final int GUARD_PRAGA = 30333;
	private static final int MAGISTER_ROHMER = 30344;
	
	// Items
	private static final int PATROLS_REPORT = 7182;
	private static final int SHINING_GEM = 7183;
	private static final int SHINING_RED_GEM = 7184;
	
	// Monsters
	private static final Map<Integer, ItemChanceHolder> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(20922, new ItemChanceHolder(SHINING_GEM, 0.49, 1)); // Maille Lizardman Warrior
		MONSTERS.put(20923, new ItemChanceHolder(SHINING_GEM, 0.70, 1)); // Maille Lizardman Shaman
		MONSTERS.put(20924, new ItemChanceHolder(SHINING_GEM, 0.75, 1)); // Maille Lizardman Matriarch
		MONSTERS.put(20926, new ItemChanceHolder(SHINING_RED_GEM, 0.54, 1)); // Giant Araneid
		MONSTERS.put(20927, new ItemChanceHolder(SHINING_RED_GEM, 0.54, 1)); // King Araneid
	}
	
	// Misc
	private static final int MIN_LEVEL = 25;
	private static final int GEM_COUNT = 50;
	
	public Q00298_LizardmensConspiracy()
	{
		super(298, "Lizardmen's Conspiracy");
		addStartNpc(GUARD_PRAGA);
		addTalkId(GUARD_PRAGA, MAGISTER_ROHMER);
		addKillId(MONSTERS.keySet());
		registerQuestItems(PATROLS_REPORT, SHINING_GEM, SHINING_RED_GEM);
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
			case "30333-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, PATROLS_REPORT, 1);
				return event;
			}
			case "30344-04.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				// Retail answers the empty handed case with its own page rather than staying silent.
				if (!hasQuestItems(player, PATROLS_REPORT))
				{
					return "30344-05.html";
				}
				
				takeItems(player, PATROLS_REPORT, -1);
				qs.setCond(2, true);
				return event;
			}
			case "30344-06.html":
			{
				if (!qs.isCond(3))
				{
					return "30344-07.html";
				}
				
				addExpAndSp(player, 0, 42000);
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCreated())
		{
			if (npc.getId() != GUARD_PRAGA)
			{
				return getNoQuestMsg(talker);
			}
			
			return (talker.getLevel() >= MIN_LEVEL) ? "30333-01.htm" : "30333-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		if (npc.getId() == GUARD_PRAGA)
		{
			return hasQuestItems(talker, PATROLS_REPORT) ? "30333-04.html" : getNoQuestMsg(talker);
		}
		
		switch (qs.getCond())
		{
			case 1:
			{
				return "30344-01.html";
			}
			case 2:
			{
				return "30344-02.html";
			}
			case 3:
			{
				return "30344-03.html";
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer once at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 2, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final ItemChanceHolder item = MONSTERS.get(npc.getId());
		final Player member = qs.getPlayer();
		if (giveItemRandomly(member, npc, item.getId(), item.getCount(), GEM_COUNT, item.getChance(), true) //
			&& (getQuestItemsCount(member, SHINING_GEM) >= GEM_COUNT) //
			&& (getQuestItemsCount(member, SHINING_RED_GEM) >= GEM_COUNT))
		{
			qs.setCond(3, true);
		}
	}
}
