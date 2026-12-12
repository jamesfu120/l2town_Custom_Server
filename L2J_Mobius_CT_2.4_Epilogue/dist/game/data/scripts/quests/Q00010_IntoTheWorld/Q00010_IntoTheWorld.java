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
package quests.Q00010_IntoTheWorld;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Into the World (10)
 * @author malyelfik, Mobius
 */
public class Q00010_IntoTheWorld extends Quest
{
	// NPCs
	private static final int REED = 30520;
	private static final int BALANKI = 30533;
	private static final int GERALD = 30650;
	
	// Items
	private static final int VERY_EXPENSIVE_NECKLACE = 7574;
	private static final int SCROLL_OF_ESCAPE_GIRAN = 7559;
	private static final int MARK_OF_TRAVELER = 7570;
	
	// Misc
	private static final int MIN_LEVEL = 3;
	
	public Q00010_IntoTheWorld()
	{
		super(10, "Into the World");
		addStartNpc(BALANKI);
		addTalkId(BALANKI, REED, GERALD);
		registerQuestItems(VERY_EXPENSIVE_NECKLACE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30533-03.htm":
			{
				qs.startQuest();
				break;
			}
			case "30533-06.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				giveItems(player, MARK_OF_TRAVELER, 1);
				giveItems(player, SCROLL_OF_ESCAPE_GIRAN, 1);
				qs.exitQuest(false, true);
				break;
			}
			case "30520-02.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				giveItems(player, VERY_EXPENSIVE_NECKLACE, 1);
				qs.setCond(2, true);
				break;
			}
			case "30520-05.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				qs.setCond(4, true);
				break;
			}
			case "30650-02.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, VERY_EXPENSIVE_NECKLACE))
				{
					return "30650-03.html";
				}
				
				takeItems(player, VERY_EXPENSIVE_NECKLACE, -1);
				qs.setCond(3, true);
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
			case BALANKI:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = ((player.getLevel() >= MIN_LEVEL) && (player.getRace() == Race.DWARF)) ? "30533-01.htm" : "30533-02.html";
						break;
					}
					case State.STARTED:
					{
						if (qs.isCond(1))
						{
							htmltext = "30533-04.html";
						}
						else if (qs.isCond(4))
						{
							htmltext = "30533-05.html";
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
			case REED:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30520-01.html";
							break;
						}
						case 2:
						{
							htmltext = "30520-03.html";
							break;
						}
						case 3:
						{
							htmltext = "30520-04.html";
							break;
						}
						case 4:
						{
							htmltext = "30520-06.html";
							break;
						}
					}
				}
				break;
			}
			case GERALD:
			{
				if (qs.isStarted())
				{
					if (qs.isCond(2) && hasQuestItems(player, VERY_EXPENSIVE_NECKLACE))
					{
						htmltext = "30650-01.html";
					}
					else if (qs.isCond(3))
					{
						htmltext = "30650-04.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
