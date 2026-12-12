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
package quests.Q00368_TrespassingIntoTheHolyGround;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Trespassing into the Holy Ground (368)
 * @author Adry_85, Mobius
 */
public class Q00368_TrespassingIntoTheHolyGround extends Quest
{
	// NPC
	private static final int RESTINA = 30926;
	
	// Item
	private static final int BLADE_STAKATO_FANG = 5881;
	
	// Misc
	private static final int MIN_LEVEL = 36;
	
	// Mobs
	private static final Map<Integer, Double> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20794, 0.60); // blade_stakato
		MOBS.put(20795, 0.57); // blade_stakato_worker
		MOBS.put(20796, 0.61); // blade_stakato_soldier
		MOBS.put(20797, 0.93); // blade_stakato_drone
	}
	
	public Q00368_TrespassingIntoTheHolyGround()
	{
		super(368, "Trespassing into the Sacred Area");
		addStartNpc(RESTINA);
		addTalkId(RESTINA);
		addKillId(MOBS.keySet());
		registerQuestItems(BLADE_STAKATO_FANG);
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
			case "priestess_restina_q0368_03.htm":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "priestess_restina_q0368_06.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "priestess_restina_q0368_07.html":
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = ((player.getLevel() >= MIN_LEVEL) ? "priestess_restina_q0368_01.htm" : "priestess_restina_q0368_02.html");
		}
		else if (qs.isStarted())
		{
			if (hasQuestItems(player, BLADE_STAKATO_FANG))
			{
				final long count = getQuestItemsCount(player, BLADE_STAKATO_FANG);
				final long bonus = (count >= 10 ? 9450 : 2000);
				giveAdena(player, (count * 250) + bonus, true);
				takeItems(player, BLADE_STAKATO_FANG, -1);
				htmltext = "priestess_restina_q0368_05.html";
			}
			else
			{
				htmltext = "priestess_restina_q0368_04.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final int i;
		switch (npc.getId())
		{
			case 20795:
			case 20797:
			{
				i = 1;
				break;
			}
			default:
			{
				i = 3;
				break;
			}
		}
		
		final QuestState qs = getRandomPartyMemberState(player, -1, i, npc);
		if (qs != null)
		{
			// The fang belongs to whoever the draw picked, not to the killer.
			giveItemRandomly(qs.getPlayer(), npc, BLADE_STAKATO_FANG, 1, 0, MOBS.get(npc.getId()), true);
		}
	}
}
