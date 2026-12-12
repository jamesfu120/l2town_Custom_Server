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
package quests.Q00179_IntoTheLargeCavern;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00178_IconicTrinity.Q00178_IconicTrinity;

/**
 * Into the Large Cavern (179)
 * @author Gnacik, Mobius
 * @version 2010-10-15 Based on official server Naia
 */
public class Q00179_IntoTheLargeCavern extends Quest
{
	// NPCs
	private static final int KEKROPUS = 32138;
	private static final int MENACING_MACHINE = 32258;
	
	// Rewards
	private static final int PUMA_SKIN_SHIRT = 10021;
	private static final int PUMA_SKIN_GAITERS = 10022;
	private static final int RED_CRESCENT_EARRING = 10122;
	private static final int NECKLACE_OF_DEVOTION = 10123;
	private static final int RING_OF_DEVOTION = 10124;
	
	// Misc
	private static final int MIN_LEVEL = 17;
	private static final int MAX_LEVEL = 21;
	
	public Q00179_IntoTheLargeCavern()
	{
		super(179, "Into the Large Cavern");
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
			if (event.equals("kekrops_q0179_06.html"))
			{
				qs.startQuest();
				return event;
			}
			
			return (event.equals("kekrops_q0179_08.html") && qs.isCond(1)) ? event : null;
		}
		
		if ((npc.getId() != MENACING_MACHINE) || !qs.isCond(1))
		{
			return null;
		}
		
		if (event.equals("mother_nornil_q0179_08.html"))
		{
			giveItems(player, PUMA_SKIN_SHIRT, 1);
			giveItems(player, PUMA_SKIN_GAITERS, 1);
			qs.exitQuest(false, true);
			return event;
		}
		
		if (event.equals("mother_nornil_q0179_09.html"))
		{
			giveItems(player, RED_CRESCENT_EARRING, 2);
			giveItems(player, NECKLACE_OF_DEVOTION, 1);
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
		if (npc.getId() == KEKROPUS)
		{
			switch (qs.getState())
			{
				case State.CREATED:
				{
					if (player.getRace() != Race.KAMAEL)
					{
						htmltext = "kekrops_q0179_04.html";
					}
					else
					{
						final QuestState prev = player.getQuestState(Q00178_IconicTrinity.class.getSimpleName());
						final int level = player.getLevel();
						if ((prev != null) && prev.isCompleted() && (level >= MIN_LEVEL) && (level <= MAX_LEVEL) && (player.getPlayerClass().level() == 0))
						{
							htmltext = "kekrops_q0179_01.htm";
						}
						else if (level < 17)
						{
							htmltext = "kekrops_q0179_02.html";
						}
						else
						{
							htmltext = "kekrops_q0179_02a.html";
						}
					}
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						htmltext = "kekrops_q0179_07.html";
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
		else if ((npc.getId() == MENACING_MACHINE) && (qs.getState() == State.STARTED))
		{
			htmltext = "mother_nornil_q0179_01.html";
		}
		
		return htmltext;
	}
}
