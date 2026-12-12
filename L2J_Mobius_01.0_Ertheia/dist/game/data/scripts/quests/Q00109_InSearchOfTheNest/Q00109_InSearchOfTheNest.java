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
package quests.Q00109_InSearchOfTheNest;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * In Search of the Nest (109)
 * @author Adry_85, Trevor The Third, Mobius
 */
public class Q00109_InSearchOfTheNest extends Quest
{
	// NPCs
	private static final int PIERCE = 31553;
	private static final int SCOUTS_CORPSE = 32015;
	private static final int KAHMAN = 31554;
	
	// Items
	private static final int SCOUTS_NOTE = 14858;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 8550000;
	private static final int SP_REWARD = 2052;
	private static final int ADENA_REWARD = 1800000;
	
	public Q00109_InSearchOfTheNest()
	{
		super(109);
		addStartNpc(PIERCE);
		addTalkId(PIERCE, SCOUTS_CORPSE, KAHMAN);
		addCondMinLevel(MIN_LEVEL, "31553-0a.htm");
		registerQuestItems(SCOUTS_NOTE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "31553-0.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				break;
			}
			case "32015-2.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				giveItems(player, SCOUTS_NOTE, 1);
				qs.setCond(2, true);
				break;
			}
			case "31553-3.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, SCOUTS_NOTE))
				{
					break;
				}
				
				takeItems(player, SCOUTS_NOTE, -1);
				qs.setCond(3, true);
				break;
			}
			case "31554-2.html":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				giveAdena(player, ADENA_REWARD, true);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(false, true);
				break;
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == PIERCE)
				{
					htmltext = "31553-0b.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case PIERCE:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "31553-1.html";
								break;
							}
							case 2:
							{
								htmltext = "31553-2.html";
								break;
							}
							case 3:
							{
								htmltext = "31553-3a.html";
								break;
							}
						}
						break;
					}
					case SCOUTS_CORPSE:
					{
						if (qs.isCond(1))
						{
							htmltext = "32015-1.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "32015-3.html";
						}
						break;
					}
					case KAHMAN:
					{
						if (qs.isCond(3))
						{
							htmltext = "31554-1.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
}
