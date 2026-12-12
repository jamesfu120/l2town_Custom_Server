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
package quests.Q00652_AnAgedExAdventurer;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * An Aged Ex-Adventurer (652)
 * @author Mobius
 */
public class Q00652_AnAgedExAdventurer extends Quest
{
	// NPCs
	private static final int TANTAN = 32012;
	private static final int SARA = 30180;
	
	// Items
	private static final int SOULSHOT_C = 1464;
	private static final int ENCHANT_ARMOR_D = 956;
	
	// Misc
	private static final int MIN_LEVEL = 46;
	private static final int SOULSHOT_COUNT = 100;
	private static final int DESPAWN_DELAY = 3000;
	
	public Q00652_AnAgedExAdventurer()
	{
		super(652, "An Aged Ex-Adventurer");
		addStartNpc(TANTAN);
		addTalkId(TANTAN, SARA);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32012-03.html"))
		{
			return qs.isCreated() ? event : null;
		}
		
		if (!event.equals("32012-04.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated())
		{
			return null;
		}
		
		// Turning up empty handed reads differently to turning up short.
		final long soulshots = getQuestItemsCount(player, SOULSHOT_C);
		if (soulshots < SOULSHOT_COUNT)
		{
			return soulshots == 0 ? "32012-05.htm" : "32012-05a.htm";
		}
		
		// Tantan only listens to one adventurer, and lingers a moment before shuffling off.
		if (!npc.isScriptValue(0))
		{
			return "32012-06.htm";
		}
		
		npc.setScriptValue(1);
		takeItems(player, SOULSHOT_C, SOULSHOT_COUNT);
		qs.startQuest();
		startScriptTimer("DESPAWN", DESPAWN_DELAY, npc);
		return event;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("DESPAWN"))
		{
			npc.deleteMe();
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == SARA)
		{
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			// Tantan makes it home unscathed about half the time, and pays better when he does.
			final boolean unharmed = getRandom(10) <= 4;
			if (unharmed)
			{
				giveItems(player, ENCHANT_ARMOR_D, 1);
			}
			
			giveAdena(player, unharmed ? 5026 : 10000, true);
			qs.exitQuest(true, true);
			return unharmed ? "30180-01.html" : "30180-02.html";
		}
		
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "32012-01.htm" : "32012-01a.htm";
		}
		
		return qs.isStarted() ? "32012-02.html" : getNoQuestMsg(player);
	}
}
