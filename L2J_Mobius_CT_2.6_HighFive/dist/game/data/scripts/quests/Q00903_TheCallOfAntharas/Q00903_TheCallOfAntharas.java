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
package quests.Q00903_TheCallOfAntharas;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Call of Antharas (903)
 * @author Mobius
 */
public class Q00903_TheCallOfAntharas extends Quest
{
	// NPC
	private static final int THEODRIC = 30755;
	
	// Monsters
	private static final int BEHEMOTH_DRAGON = 29069;
	private static final int TARASK_DRAGON = 29190;
	
	// Items
	private static final int TARASK_DRAGONS_LEATHER_FRAGMENT = 21991;
	private static final int BEHEMOTH_DRAGON_LEATHER = 21992;
	private static final int SCROLL_ANTHARAS_CALL = 21897;
	private static final int PORTAL_STONE = 3865;
	
	// Misc
	private static final int MIN_LEVEL = 83;
	private static final int DRAGON_RANGE = 8000; // The whole command channel shares the kill.
	
	public Q00903_TheCallOfAntharas()
	{
		super(903);
		addStartNpc(THEODRIC);
		addTalkId(THEODRIC);
		addKillId(BEHEMOTH_DRAGON, TARASK_DRAGON);
		registerQuestItems(TARASK_DRAGONS_LEATHER_FRAGMENT, BEHEMOTH_DRAGON_LEATHER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, PORTAL_STONE))
		{
			return null;
		}
		
		if (event.equals("30755-05.htm"))
		{
			return event;
		}
		
		if (!event.equals("30755-06.html"))
		{
			return null;
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted())
		{
			if (!qs.isNowAvailable())
			{
				return "30755-02.html";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				return "30755-03.html";
			}
			
			return hasQuestItems(player, PORTAL_STONE) ? "30755-01.htm" : "30755-04.html";
		}
		
		if (qs.isCond(1))
		{
			return "30755-07.html";
		}
		
		if (!qs.isCond(2))
		{
			return getNoQuestMsg(player);
		}
		
		giveItems(player, SCROLL_ANTHARAS_CALL, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.exitQuest(QuestFinishType.DAILY, true);
		return "30755-08.html";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(DRAGON_RANGE, npc, player, true))
		{
			return;
		}
		
		final int leather = npc.getId() == BEHEMOTH_DRAGON ? BEHEMOTH_DRAGON_LEATHER : TARASK_DRAGONS_LEATHER_FRAGMENT;
		if (hasQuestItems(player, leather))
		{
			return;
		}
		
		giveItems(player, leather, 1);
		
		// The second hide is what Theodric is waiting for, so it announces itself.
		if (hasQuestItems(player, BEHEMOTH_DRAGON_LEATHER, TARASK_DRAGONS_LEATHER_FRAGMENT))
		{
			qs.setCond(2, true);
			return;
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, true);
	}
}
