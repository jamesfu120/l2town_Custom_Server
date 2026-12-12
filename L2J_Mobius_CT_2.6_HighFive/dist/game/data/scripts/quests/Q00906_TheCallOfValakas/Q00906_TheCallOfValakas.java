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
package quests.Q00906_TheCallOfValakas;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Call of Valakas (906)
 * @author Mobius
 */
public class Q00906_TheCallOfValakas extends Quest
{
	// NPC
	private static final int KLEIN = 31540;
	
	// Monster
	private static final int LAVASAURUS_ALPHA = 29029;
	
	// Items
	private static final int LAVASAURUS_ALPHA_FRAGMENT = 21993;
	private static final int SCROLL_VALAKAS_CALL = 21895;
	private static final int VACUALITE_FLOATING_STONE = 7267;
	
	// Misc
	private static final int MIN_LEVEL = 83;
	private static final int DRAGON_RANGE = 8000; // The whole command channel shares the kill.
	
	public Q00906_TheCallOfValakas()
	{
		super(906);
		addStartNpc(KLEIN);
		addTalkId(KLEIN);
		addKillId(LAVASAURUS_ALPHA);
		registerQuestItems(LAVASAURUS_ALPHA_FRAGMENT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, VACUALITE_FLOATING_STONE))
		{
			return null;
		}
		
		if (event.equals("31540-05.htm"))
		{
			return event;
		}
		
		if (!event.equals("31540-06.html"))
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
				return "31540-02.html";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				return "31540-03.html";
			}
			
			return hasQuestItems(player, VACUALITE_FLOATING_STONE) ? "31540-01.htm" : "31540-04.html";
		}
		
		if (qs.isCond(1))
		{
			return "31540-07.html";
		}
		
		if (!qs.isCond(2))
		{
			return getNoQuestMsg(player);
		}
		
		giveItems(player, SCROLL_VALAKAS_CALL, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.exitQuest(QuestFinishType.DAILY, true);
		return "31540-08.html";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || hasQuestItems(player, LAVASAURUS_ALPHA_FRAGMENT) || !LocationUtil.checkIfInRange(DRAGON_RANGE, npc, player, true))
		{
			return;
		}
		
		giveItems(player, LAVASAURUS_ALPHA_FRAGMENT, 1);
		qs.setCond(2, true);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, true);
	}
}
