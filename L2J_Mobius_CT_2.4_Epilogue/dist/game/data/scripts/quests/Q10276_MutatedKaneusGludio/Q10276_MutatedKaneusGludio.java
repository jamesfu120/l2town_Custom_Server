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
package quests.Q10276_MutatedKaneusGludio;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Mutated Kaneus - Gludio (10276)
 * @author Mobius
 */
public class Q10276_MutatedKaneusGludio extends Quest
{
	// NPCs
	private static final int BATHIS = 30332;
	private static final int ROHMER = 30344;
	private static final int TOMLAN_KAMOS = 18554;
	private static final int OL_ARIOSH = 18555;
	
	// Items
	private static final int TISSUE_TK = 13830;
	private static final int TISSUE_OA = 13831;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q10276_MutatedKaneusGludio()
	{
		super(10276, "Mutated Kaneus - Gludio");
		addStartNpc(BATHIS);
		addTalkId(BATHIS, ROHMER);
		addKillId(TOMLAN_KAMOS, OL_ARIOSH);
		registerQuestItems(TISSUE_TK, TISSUE_OA);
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
			case "30332-02.htm":
			{
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "30332-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30344-03.htm":
			{
				if (!qs.isStarted() || !hasQuestItems(player, TISSUE_TK, TISSUE_OA))
				{
					return null;
				}
				
				giveAdena(player, 8500, true);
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
		if (npc.getId() == ROHMER)
		{
			if (qs.isCompleted())
			{
				return getAlreadyCompletedMsg(player);
			}
			
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			return hasQuestItems(player, TISSUE_TK, TISSUE_OA) ? "30344-02.htm" : "30344-01.htm";
		}
		
		if (qs.isCompleted())
		{
			return "30332-06.htm";
		}
		
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "30332-01.htm" : "30332-00.htm";
		}
		
		return hasQuestItems(player, TISSUE_TK, TISSUE_OA) ? "30332-05.htm" : "30332-04.htm";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(1500, npc, player, false))
		{
			return;
		}
		
		final int tissue = (npc.getId() == TOMLAN_KAMOS) ? TISSUE_TK : TISSUE_OA;
		if (hasQuestItems(player, tissue))
		{
			return;
		}
		
		giveItems(player, tissue, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail walks the whole party rather than drawing one member, so everyone who still needs the tissue gets it.
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
}
