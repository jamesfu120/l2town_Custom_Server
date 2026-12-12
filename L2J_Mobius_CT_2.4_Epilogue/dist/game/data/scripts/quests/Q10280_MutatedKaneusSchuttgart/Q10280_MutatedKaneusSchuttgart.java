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
package quests.Q10280_MutatedKaneusSchuttgart;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Mutated Kaneus - Schuttgart (10280)
 * @author Mobius
 */
public class Q10280_MutatedKaneusSchuttgart extends Quest
{
	// NPCs
	private static final int VISHOTSKY = 31981;
	private static final int ATRAXIA = 31972;
	private static final int VENOMOUS_STORACE = 18571;
	private static final int KEL_BILETTE = 18573;
	
	// Items
	private static final int TISSUE_VS = 13838;
	private static final int TISSUE_KB = 13839;
	
	// Misc
	private static final int MIN_LEVEL = 58;
	
	public Q10280_MutatedKaneusSchuttgart()
	{
		super(10280, "Mutated Kaneus - Schuttgart");
		addStartNpc(VISHOTSKY);
		addTalkId(VISHOTSKY, ATRAXIA);
		addKillId(VENOMOUS_STORACE, KEL_BILETTE);
		registerQuestItems(TISSUE_VS, TISSUE_KB);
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
			case "31981-02.htm":
			{
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "31981-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "31972-03.htm":
			{
				if (!qs.isStarted() || !hasQuestItems(player, TISSUE_VS, TISSUE_KB))
				{
					return null;
				}
				
				giveAdena(player, 210000, true);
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
		if (npc.getId() == ATRAXIA)
		{
			if (qs.isCompleted())
			{
				return getAlreadyCompletedMsg(player);
			}
			
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			return hasQuestItems(player, TISSUE_VS, TISSUE_KB) ? "31972-02.htm" : "31972-01.htm";
		}
		
		if (qs.isCompleted())
		{
			return "31981-06.htm";
		}
		
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "31981-01.htm" : "31981-00.htm";
		}
		
		return hasQuestItems(player, TISSUE_VS, TISSUE_KB) ? "31981-05.htm" : "31981-04.htm";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(1500, npc, player, false))
		{
			return;
		}
		
		final int tissue = (npc.getId() == VENOMOUS_STORACE) ? TISSUE_VS : TISSUE_KB;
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
