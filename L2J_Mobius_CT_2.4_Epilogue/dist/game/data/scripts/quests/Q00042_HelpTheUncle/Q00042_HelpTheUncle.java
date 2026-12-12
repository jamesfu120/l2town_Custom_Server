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
package quests.Q00042_HelpTheUncle;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Help The Uncle! (42)
 * @author malyelfik, Mobius
 */
public class Q00042_HelpTheUncle extends Quest
{
	// NPCs
	private static final int WATERS = 30828;
	private static final int SOPHYA = 30735;
	
	// Monsters
	private static final int MONSTER_EYE_DESTROYER = 20068;
	private static final int MONSTER_EYE_GAZER = 20266;
	
	// Items
	private static final int TRIDENT = 291;
	private static final int MAP_PIECE = 7548;
	private static final int MAP = 7549;
	private static final int PET_TICKET = 7583;
	
	public Q00042_HelpTheUncle()
	{
		super(42, "Help the Uncle!");
		addStartNpc(WATERS);
		addTalkId(WATERS, SOPHYA);
		addKillId(MONSTER_EYE_DESTROYER, MONSTER_EYE_GAZER);
		registerQuestItems(MAP, MAP_PIECE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30828-01.htm":
			{
				qs.startQuest();
				break;
			}
			case "30828-03.html":
			{
				if (!qs.isCond(1))
				{
					htmltext = null;
				}
				else if (hasQuestItems(player, TRIDENT))
				{
					takeItems(player, TRIDENT, 1);
					qs.setCond(2, true);
				}
				else
				{
					htmltext = "30828-03a.html";
				}
				break;
			}
			case "30828-06.html":
			{
				if (!qs.isCond(3))
				{
					htmltext = null;
				}
				else if (getQuestItemsCount(player, MAP_PIECE) >= 30)
				{
					takeItems(player, MAP_PIECE, 30);
					giveItems(player, MAP, 1);
					qs.setCond(4, true);
				}
				else
				{
					htmltext = "30828-06a.html";
				}
				break;
			}
			case "30735-02.html":
			{
				if (!qs.isCond(4))
				{
					htmltext = null;
				}
				else if (hasQuestItems(player, MAP))
				{
					takeItems(player, MAP, -1);
					qs.setCond(5, true);
				}
				else
				{
					htmltext = "30735-02a.html";
				}
				break;
			}
			case "30828-09.html":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
					break;
				}
				
				giveItems(player, PET_TICKET, 1);
				qs.exitQuest(false, true);
				break;
			}
			default:
			{
				htmltext = null;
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
		switch (npc.getId())
		{
			case WATERS:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= 25) ? "30828-00.htm" : "30828-00a.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = hasQuestItems(player, TRIDENT) ? "30828-02.html" : "30828-02a.html";
								break;
							}
							case 2:
							{
								htmltext = "30828-04.html";
								break;
							}
							case 3:
							{
								htmltext = (getQuestItemsCount(player, MAP_PIECE) >= 30) ? "30828-05.html" : "30828-04.html";
								break;
							}
							case 4:
							{
								htmltext = "30828-07.html";
								break;
							}
							case 5:
							{
								htmltext = "30828-08.html";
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
				break;
			}
			case SOPHYA:
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				switch (qs.getCond())
				{
					case 4:
					{
						if (hasQuestItems(player, MAP))
						{
							htmltext = "30735-01.html";
						}
						break;
					}
					case 5:
					{
						htmltext = "30735-03.html";
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(player, 2, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player looter = qs.getPlayer();
		giveItems(looter, MAP_PIECE, 1);
		if (getQuestItemsCount(looter, MAP_PIECE) >= 30)
		{
			qs.setCond(3, true);
		}
		else
		{
			playSound(looter, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
