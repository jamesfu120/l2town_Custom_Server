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
package quests.Q00249_PoisonedPlainsOfTheLizardmen;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Poisoned Plains of the Lizardmen (249)
 * @author Gnacik, Mobius
 * @version 2010-08-04 Based on Freya PTS
 */
public class Q00249_PoisonedPlainsOfTheLizardmen extends Quest
{
	// NPCs
	private static final int MOUEN = 30196;
	private static final int JOHNNY = 32744;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00249_PoisonedPlainsOfTheLizardmen()
	{
		super(249);
		addStartNpc(MOUEN);
		addTalkId(MOUEN, JOHNNY);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "mouen_q0249_03.htm":
			case "johny_q0249_04.htm":
			{
				htmltext = event;
				break;
			}
			case "mouen_q0249_04.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "johny_q0249_05.htm":
			{
				if (qs.isCond(1))
				{
					giveAdena(player, 83056, true);
					addExpAndSp(player, 477496, 58743);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		if (npcId == MOUEN)
		{
			switch (qs.getState())
			{
				case State.CREATED:
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "mouen_q0249_01.htm" : "mouen_q0249_02.htm";
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						htmltext = "mouen_q0249_05.htm";
					}
					break;
				}
				case State.COMPLETED:
				{
					htmltext = "mouen_q0249_06.htm";
					break;
				}
			}
		}
		else if (npcId == JOHNNY)
		{
			if (qs.isCond(1))
			{
				htmltext = "johny_q0249_01.htm";
			}
			else if (qs.isCompleted())
			{
				htmltext = "johny_q0249_03.htm";
			}
		}
		
		return htmltext;
	}
}
