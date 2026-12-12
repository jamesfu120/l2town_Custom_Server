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
package quests.Q00182_NewRecruits;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * New Recruits (182)
 * @author Gnacik, Mobius
 * @version 2010-10-15 Based on official server Naia
 */
public class Q00182_NewRecruits extends Quest
{
	// NPCs
	private static final int KEKROPUS = 32138;
	private static final int MENACING_MACHINE = 32258;
	
	// Rewards
	private static final int RED_CRESCENT_EARRING = 10122;
	private static final int RING_OF_DEVOTION = 10124;
	
	public Q00182_NewRecruits()
	{
		super(182, "New Recruits");
		addStartNpc(KEKROPUS);
		addTalkId(KEKROPUS, MENACING_MACHINE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (npc.getId() == KEKROPUS)
		{
			if (event.equals("kekrops_q0182_06.html"))
			{
				qs.startQuest();
				return event;
			}
			
			return null;
		}
		
		if ((npc.getId() != MENACING_MACHINE) || !qs.isCond(1))
		{
			return null;
		}
		
		if (event.equals("mother_nornil_q0182_04.html"))
		{
			giveItems(player, RED_CRESCENT_EARRING, 2);
			qs.exitQuest(false, true);
			return event;
		}
		
		if (event.equals("mother_nornil_q0182_05.html"))
		{
			giveItems(player, RING_OF_DEVOTION, 2);
			qs.exitQuest(false, true);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		final int npcId = npc.getId();
		if (npcId == KEKROPUS)
		{
			switch (qs.getState())
			{
				case State.CREATED:
				{
					final int level = player.getLevel();
					if (player.getRace() == Race.KAMAEL)
					{
						htmltext = "kekrops_q0182_03.html";
					}
					else if ((level >= 17) && (level <= 21) && (player.getPlayerClass().level() == 0))
					{
						htmltext = "kekrops_q0182_01.htm";
					}
					else
					{
						htmltext = "kekrops_q0182_02a.html";
					}
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						htmltext = "kekrops_q0182_05.html";
					}
					break;
				}
				case State.COMPLETED:
				{
					htmltext = getAlreadyCompletedMsg(player);
					break;
				}
			}
		}
		else if ((npcId == MENACING_MACHINE) && qs.isStarted())
		{
			htmltext = "mother_nornil_q0182_01.html";
		}
		
		return htmltext;
	}
}
