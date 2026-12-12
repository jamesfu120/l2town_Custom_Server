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
package quests.Q10281_MutatedKaneusRune;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Mutated Kaneus - Rune (10281)
 * @author Mobius
 */
public class Q10281_MutatedKaneusRune extends Quest
{
	// NPCs
	private static final int MATHIAS = 31340;
	private static final int KAYAN = 31335;
	private static final int WHITE_ALLOSCE = 18577;
	
	// Item
	private static final int TISSUE_WA = 13840;
	
	// Misc
	private static final int MIN_LEVEL = 68;
	
	public Q10281_MutatedKaneusRune()
	{
		super(10281, "Mutated Kaneus - Rune");
		addStartNpc(MATHIAS);
		addTalkId(MATHIAS, KAYAN);
		addKillId(WHITE_ALLOSCE);
		registerQuestItems(TISSUE_WA);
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
			case "31340-02.htm":
			{
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "31340-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "31335-03.htm":
			{
				if (!qs.isStarted() || !hasQuestItems(player, TISSUE_WA))
				{
					return null;
				}
				
				giveAdena(player, 360000, true);
				qs.exitQuest(false, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == KAYAN)
		{
			if (qs.isCompleted())
			{
				return getAlreadyCompletedMsg(player);
			}
			
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			return hasQuestItems(player, TISSUE_WA) ? "31335-02.htm" : "31335-01.htm";
		}
		
		if (qs.isCompleted())
		{
			return "31340-06.htm";
		}
		
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "31340-01.htm" : "31340-00.htm";
		}
		
		return hasQuestItems(player, TISSUE_WA) ? "31340-05.htm" : "31340-04.htm";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || hasQuestItems(player, TISSUE_WA) || !LocationUtil.checkIfInRange(1500, npc, player, false))
		{
			return;
		}
		
		giveItems(player, TISSUE_WA, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail walks the whole party rather than drawing one member, so everyone who still needs the tissue gets it.
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
}
