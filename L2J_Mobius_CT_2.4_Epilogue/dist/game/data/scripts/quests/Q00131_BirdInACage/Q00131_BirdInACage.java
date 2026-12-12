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
package quests.Q00131_BirdInACage;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Bird in a Cage (131)
 * @author Mobius
 */
public class Q00131_BirdInACage extends Quest
{
	// NPCs
	private static final int KANIS = 32264;
	private static final int PARME = 32271;
	
	// Items
	private static final int ECHO_CRYSTAL_OF_FREE_THOUGHT = 9783;
	private static final int PARMES_LETTER = 9784;
	private static final int FIRE_STONE = 9546;
	
	// Locations
	private static final Location INSTANCE_EXIT = new Location(143281, 148843, -12004);
	
	// Misc
	private static final int MIN_LEVEL = 78;
	
	public Q00131_BirdInACage()
	{
		super(131, "Bird in a Cage");
		addStartNpc(KANIS);
		addTalkId(KANIS, PARME);
		registerQuestItems(ECHO_CRYSTAL_OF_FREE_THOUGHT, PARMES_LETTER);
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
			case "priest_kanis_q0131_04.html":
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_06.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_07.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2);
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_09.html":
			case "priest_kanis_q0131_10.html":
			case "priest_kanis_q0131_11.html":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_12.html":
			{
				if (qs.isCond(2))
				{
					giveItems(player, ECHO_CRYSTAL_OF_FREE_THOUGHT, 1);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_14.html":
			case "priest_kanis_q0131_15.html":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_17.html":
			{
				if (qs.isCond(4) && hasQuestItems(player, PARMES_LETTER))
				{
					takeItems(player, PARMES_LETTER, -1);
					qs.setCond(5);
					htmltext = event;
				}
				break;
			}
			case "priest_kanis_q0131_19.html":
			{
				if (qs.isCond(5) && hasQuestItems(player, ECHO_CRYSTAL_OF_FREE_THOUGHT))
				{
					addExpAndSp(player, 250677, 25019);
					giveItems(player, FIRE_STONE + getRandom(4), 4);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "parme_131y_q0131_03.html":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "parme_131y_q0131_04.html":
			{
				if (qs.isCond(3))
				{
					giveItems(player, PARMES_LETTER, 1);
					qs.setCond(4, true);
					player.setInstanceById(0);
					player.teleToLocation(INSTANCE_EXIT, true);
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
				if (npc.getId() == KANIS)
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "priest_kanis_q0131_01.htm" : "priest_kanis_q0131_02.html";
				}
				break;
			}
			case State.STARTED:
			{
				final int npcId = npc.getId();
				if (npcId == KANIS)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "priest_kanis_q0131_05.html";
							break;
						}
						case 2:
						{
							htmltext = "priest_kanis_q0131_08.html";
							break;
						}
						case 3:
						{
							htmltext = "priest_kanis_q0131_13.html";
							break;
						}
						case 4:
						{
							htmltext = "priest_kanis_q0131_16.html";
							break;
						}
						case 5:
						{
							htmltext = "priest_kanis_q0131_18.html";
							break;
						}
					}
				}
				else if (npcId == PARME)
				{
					if (qs.getCond() < 3)
					{
						htmltext = "parme_131y_q0131_01.html";
					}
					else if (qs.isCond(3))
					{
						htmltext = "parme_131y_q0131_02.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
