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
package quests.Q00130_PathToHellbound;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import ai.areas.Hellbound.HellboundEngine;

/**
 * Path To Hellbound (130)
 * @author Zoey76, Mobius
 */
public class Q00130_PathToHellbound extends Quest
{
	// NPCs
	private static final int CASIAN = 30612;
	private static final int GALATE = 32292;
	
	// Item
	private static final int CASIANS_BLUE_CRYSTAL = 12823;
	
	// Misc
	private static final int MIN_LEVEL = 78;
	
	public Q00130_PathToHellbound()
	{
		super(130, "Path to Hellbound");
		addStartNpc(CASIAN);
		addTalkId(CASIAN, GALATE);
		registerQuestItems(CASIANS_BLUE_CRYSTAL);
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
			case "sage_kasian_q0130_04.htm":
			{
				htmltext = event;
				break;
			}
			case "galate_q0130_02.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "galate_q0130_06.html":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "sage_kasian_q0130_05.html":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "sage_kasian_q0130_08.html":
			{
				if (qs.isCond(2))
				{
					giveItems(player, CASIANS_BLUE_CRYSTAL, 1);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "galate_q0130_03.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "galate_q0130_07.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, CASIANS_BLUE_CRYSTAL))
				{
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
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			case State.CREATED:
			{
				if (npc.getId() == CASIAN)
				{
					if (!HellboundEngine.getInstance().isLocked())
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "sage_kasian_q0130_01.htm" : "sage_kasian_q0130_02.html";
					}
					else
					{
						htmltext = "sage_kasian_q0130_03.html";
					}
				}
				break;
			}
			case State.STARTED:
			{
				final int npcId = npc.getId();
				if (npcId == CASIAN)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "sage_kasian_q0130_06.html";
							break;
						}
						case 2:
						{
							htmltext = "sage_kasian_q0130_07.html";
							break;
						}
						case 3:
						{
							htmltext = "sage_kasian_q0130_09.html";
							break;
						}
					}
				}
				else if (npcId == GALATE)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "galate_q0130_01.html";
							break;
						}
						case 2:
						{
							htmltext = "galate_q0130_04.html";
							break;
						}
						case 3:
						{
							htmltext = "galate_q0130_05.html";
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
