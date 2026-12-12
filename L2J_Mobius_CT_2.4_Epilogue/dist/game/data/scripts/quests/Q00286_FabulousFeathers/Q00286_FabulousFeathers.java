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
package quests.Q00286_FabulousFeathers;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Fabulous Feathers (286).
 * @author xban1x, Mobius
 */
public class Q00286_FabulousFeathers extends Quest
{
	// NPC
	private static final int ERINU = 32164;
	
	// Item
	private static final ItemHolder COMMANDERS_FEATHER = new ItemHolder(9746, 80);
	
	// Monsters
	private static final Map<Integer, Double> MOB_DROP_CHANCES = new HashMap<>();
	static
	{
		MOB_DROP_CHANCES.put(22251, 0.748); // Shady Muertos Captain
		MOB_DROP_CHANCES.put(22253, 0.772); // Shady Muertos Warrior
		MOB_DROP_CHANCES.put(22254, 0.772); // Shady Muertos Archer
		MOB_DROP_CHANCES.put(22255, 0.796); // Shady Muertos Commander
		MOB_DROP_CHANCES.put(22256, 0.952); // Shady Muertos Wizard
	}
	
	// Misc
	private static final int MIN_LEVEL = 17;
	
	public Q00286_FabulousFeathers()
	{
		super(286, "Fabulous Feathers");
		addStartNpc(ERINU);
		addTalkId(ERINU);
		addKillId(MOB_DROP_CHANCES.keySet());
		registerQuestItems(COMMANDERS_FEATHER.getId());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32164-03.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (event.equals("32164-06.html"))
		{
			if (!qs.isCond(2) || !hasItem(player, COMMANDERS_FEATHER))
			{
				return "32164-07.html";
			}
			
			takeItem(player, COMMANDERS_FEATHER);
			giveAdena(player, 4160, true);
			qs.exitQuest(true, true);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "32164-01.htm" : "32164-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return (qs.isCond(2) && hasItem(player, COMMANDERS_FEATHER)) ? "32164-04.html" : "32164-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer once at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if ((qs != null) && giveItemRandomly(qs.getPlayer(), npc, COMMANDERS_FEATHER.getId(), 1, COMMANDERS_FEATHER.getCount(), MOB_DROP_CHANCES.get(npc.getId()).doubleValue(), true))
		{
			qs.setCond(2);
		}
	}
}
