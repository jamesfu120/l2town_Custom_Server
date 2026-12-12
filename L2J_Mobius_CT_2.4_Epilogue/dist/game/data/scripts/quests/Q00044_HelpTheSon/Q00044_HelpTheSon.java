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
package quests.Q00044_HelpTheSon;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Help The Son! (44)
 * @author malyelfik, Mobius
 */
public class Q00044_HelpTheSon extends Quest
{
	// NPCs
	private static final int LUNDY = 30827;
	private static final int DRIKUS = 30505;
	
	// Monsters
	private static final int MAILLE_GUARD = 20921;
	private static final int MAILLE_SCOUT = 20920;
	private static final int MAILLE_LIZARDMAN = 20919;
	
	// Items
	private static final int WORK_HAMMER = 168;
	private static final int GEMSTONE_FRAGMENT = 7552;
	private static final int GEMSTONE = 7553;
	private static final int PET_TICKET = 7585;
	
	public Q00044_HelpTheSon()
	{
		super(44, "Help the Son!");
		addStartNpc(LUNDY);
		addTalkId(LUNDY, DRIKUS);
		addKillId(MAILLE_GUARD, MAILLE_LIZARDMAN, MAILLE_SCOUT);
		registerQuestItems(GEMSTONE, GEMSTONE_FRAGMENT);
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
			case "30827-01.htm":
			{
				qs.startQuest();
				break;
			}
			case "30827-03.html":
			{
				if (!qs.isCond(1))
				{
					htmltext = null;
				}
				else if (hasQuestItems(player, WORK_HAMMER))
				{
					takeItems(player, WORK_HAMMER, 1);
					qs.setCond(2, true);
				}
				else
				{
					htmltext = "30827-03a.html";
				}
				break;
			}
			case "30827-06.html":
			{
				if (!qs.isCond(3))
				{
					htmltext = null;
				}
				else if (getQuestItemsCount(player, GEMSTONE_FRAGMENT) >= 30)
				{
					takeItems(player, GEMSTONE_FRAGMENT, 30);
					giveItems(player, GEMSTONE, 1);
					qs.setCond(4, true);
				}
				else
				{
					htmltext = "30827-06a.html";
				}
				break;
			}
			case "30505-02.html":
			{
				if (!qs.isCond(4))
				{
					htmltext = null;
				}
				else if (hasQuestItems(player, GEMSTONE))
				{
					takeItems(player, GEMSTONE, -1);
					qs.setCond(5, true);
				}
				else
				{
					htmltext = "30505-02a.html";
				}
				break;
			}
			case "30827-09.html":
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
			case LUNDY:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= 24) ? "30827-00.htm" : "30827-00a.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = hasQuestItems(player, WORK_HAMMER) ? "30827-02.html" : "30827-02a.html";
								break;
							}
							case 2:
							{
								htmltext = "30827-04.html";
								break;
							}
							case 3:
							{
								htmltext = (getQuestItemsCount(player, GEMSTONE_FRAGMENT) >= 30) ? "30827-05.html" : "30827-04.html";
								break;
							}
							case 4:
							{
								htmltext = "30827-07.html";
								break;
							}
							case 5:
							{
								htmltext = "30827-08.html";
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
			case DRIKUS:
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				switch (qs.getCond())
				{
					case 4:
					{
						if (hasQuestItems(player, GEMSTONE))
						{
							htmltext = "30505-01.html";
						}
						break;
					}
					case 5:
					{
						htmltext = "30505-03.html";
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
		giveItems(looter, GEMSTONE_FRAGMENT, 1);
		if (getQuestItemsCount(looter, GEMSTONE_FRAGMENT) >= 30)
		{
			qs.setCond(3, true);
		}
		else
		{
			playSound(looter, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
