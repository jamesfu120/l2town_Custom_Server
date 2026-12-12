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
package quests.Q10278_MutatedKaneusHeine;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Mutated Kaneus - Heine (10278)
 * @author Mobius
 */
public class Q10278_MutatedKaneusHeine extends Quest
{
	// NPCs
	private static final int GOSTA = 30916;
	private static final int MINEVIA = 30907;
	private static final int BLADE_OTIS = 18562;
	private static final int WEIRD_BUNEI = 18564;
	
	// Items
	private static final int TISSUE_BO = 13834;
	private static final int TISSUE_WB = 13835;
	
	// Misc
	private static final int MIN_LEVEL = 38;
	
	public Q10278_MutatedKaneusHeine()
	{
		super(10278, "Mutated Kaneus - Heine");
		addStartNpc(GOSTA);
		addTalkId(GOSTA, MINEVIA);
		addKillId(BLADE_OTIS, WEIRD_BUNEI);
		registerQuestItems(TISSUE_BO, TISSUE_WB);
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
			case "30916-02.htm":
			{
				return (qs.isCreated() && (player.getLevel() >= MIN_LEVEL)) ? event : null;
			}
			case "30916-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30907-03.htm":
			{
				if (!qs.isStarted() || !hasQuestItems(player, TISSUE_BO, TISSUE_WB))
				{
					return null;
				}
				
				giveAdena(player, 50000, true);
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
		if (npc.getId() == MINEVIA)
		{
			if (qs.isCompleted())
			{
				return getAlreadyCompletedMsg(player);
			}
			
			if (!qs.isStarted())
			{
				return getNoQuestMsg(player);
			}
			
			return hasQuestItems(player, TISSUE_BO, TISSUE_WB) ? "30907-02.htm" : "30907-01.htm";
		}
		
		if (qs.isCompleted())
		{
			return "30916-06.htm";
		}
		
		if (qs.isCreated())
		{
			return (player.getLevel() >= MIN_LEVEL) ? "30916-01.htm" : "30916-00.htm";
		}
		
		return hasQuestItems(player, TISSUE_BO, TISSUE_WB) ? "30916-05.htm" : "30916-04.htm";
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(1500, npc, player, false))
		{
			return;
		}
		
		final int tissue = (npc.getId() == BLADE_OTIS) ? TISSUE_BO : TISSUE_WB;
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
