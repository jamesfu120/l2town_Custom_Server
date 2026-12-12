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
package quests.Q00294_CovertBusiness;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Covert Business (294)
 * @author xban1x, Mobius
 */
public class Q00294_CovertBusiness extends Quest
{
	// NPC
	private static final int KEEF = 30534;
	
	// Item
	private static final int BAT_FANG = 1491;
	
	// Monsters
	private static final Map<Integer, List<Integer>> MONSTER_DROP_CHANCE = new HashMap<>();
	static
	{
		MONSTER_DROP_CHANCE.put(20370, Arrays.asList(6, 3, 1, -1));
		MONSTER_DROP_CHANCE.put(20480, Arrays.asList(5, 2, -1));
	}
	
	// Reward
	private static final int RING_OF_RACCOON = 1508;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	private static final int FANG_COUNT = 100;
	
	public Q00294_CovertBusiness()
	{
		super(294, "Covert Business");
		addStartNpc(KEEF);
		addTalkId(KEEF);
		addKillId(MONSTER_DROP_CHANCE.keySet());
		registerQuestItems(BAT_FANG);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("30534-03.htm"))
		{
			return null;
		}
		
		// Retail only ever offers this from the page it serves to a dwarf of the right level.
		if (!qs.isCreated() || (player.getRace() != Race.DWARF) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCreated())
		{
			if (talker.getRace() != Race.DWARF)
			{
				return "30534-00.htm";
			}
			
			return (talker.getLevel() >= MIN_LEVEL) ? "30534-02.htm" : "30534-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		if (!qs.isCond(2))
		{
			return "30534-04.html";
		}
		
		// Retail hands the ring over once and settles in adena on every later run.
		final String htmltext;
		if (hasQuestItems(talker, RING_OF_RACCOON))
		{
			giveAdena(talker, 2400, true);
			htmltext = "30534-06.html";
		}
		else
		{
			giveItems(talker, RING_OF_RACCOON, 1);
			htmltext = "30534-05.html";
		}
		
		addExpAndSp(talker, 0, 600);
		qs.exitQuest(true, true);
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final int chance = getRandom(10);
		int count = 0;
		for (int rollFloor : MONSTER_DROP_CHANCE.get(npc.getId()))
		{
			count++;
			if (chance > rollFloor)
			{
				if (giveItemRandomly(killer, npc, BAT_FANG, count, FANG_COUNT, 1, true))
				{
					qs.setCond(2);
				}
				
				break;
			}
		}
	}
}
