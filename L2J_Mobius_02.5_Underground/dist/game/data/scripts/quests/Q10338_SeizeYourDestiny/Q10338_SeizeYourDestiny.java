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
package quests.Q10338_SeizeYourDestiny;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Seize Your Destiny (10338)
 * @author Sdw, Mobius, Trevor The Third
 */
public class Q10338_SeizeYourDestiny extends Quest
{
	// NPCs
	private static final int CELLPHINE = 33477;
	private static final int HADEL = 33344;
	private static final int HERMUNCUS = 33340;
	private static final int HARNAKS_WRAITH = 27445;
	
	// Items
	private static final int SCROLL_OF_AFTERLIFE = 17600;
	
	// Locations
	private static final Location RELIQUARY_OF_THE_GIANT = new Location(-114962, 226564, -2864);
	
	// Misc
	private static final String STARTED_CLASS_VAR = "STARTED_CLASS";
	private static final int MIN_LEVEL = 85;
	
	// Rewards
	private static final int SCROLL_REWARD = 1;
	
	public Q10338_SeizeYourDestiny()
	{
		super(10338);
		addStartNpc(CELLPHINE);
		addTalkId(CELLPHINE, HADEL, HERMUNCUS);
		addKillId(HARNAKS_WRAITH);
		addCondIsNotSubClassActive("33477-07.html");
		addCondMinLevel(MIN_LEVEL, "33477-07.html");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "33477-07.html");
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
			case "TELEPORT":
			{
				if (player.isSubClassActive() && !player.isDualClassActive())
				{
					htmltext = "";
					break;
				}
				
				player.teleToLocation(RELIQUARY_OF_THE_GIANT, null);
				playMovie(player, Movie.SC_AWAKENING_VIEW);
				break;
			}
			case "33477-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < 85))
				{
					break;
				}
				
				if (!player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
				{
					qs.startQuest();
					qs.setCond(2); // arrow hack
					qs.setCond(1);
					qs.set(STARTED_CLASS_VAR, player.getActiveClass());
					htmltext = event;
				}
				break;
			}
			case "33344-05.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "33340-02.html":
			{
				if (qs.isCond(3))
				{
					showOnScreenMsg(player, NpcStringId.YOU_MAY_USE_SCROLL_OF_AFTERLIFE_FROM_HERMUNCUS_TO_AWAKEN, ExShowScreenMessage.TOP_CENTER, 10000);
					giveItems(player, SCROLL_OF_AFTERLIFE, SCROLL_REWARD);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "33344-02.html":
			case "33344-03.html":
			case "33344-04.html":
			case "33477-02.htm":
			{
				htmltext = event;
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
			case State.CREATED:
			{
				if (npc.getId() == CELLPHINE)
				{
					htmltext = "33477-01.htm";
					break;
				}
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case CELLPHINE:
					{
						{
							htmltext = "33477-06.html";
							break;
						}
					}
					case HADEL:
					{
						if (player.isInCategory(CategoryType.SIXTH_CLASS_GROUP) || hasQuestItems(player, SCROLL_OF_AFTERLIFE))
						{
							htmltext = "33344-07.html";
						}
						else if (player.getLevel() < 85)
						{
							htmltext = "33344-06.html";
						}
						else if ((qs.getInt(STARTED_CLASS_VAR) != player.getActiveClass()) || (player.isSubClassActive() && !player.isDualClassActive()))
						{
							htmltext = "33344-09.html";
						}
						else
						{
							switch (qs.getCond())
							{
								case 1:
								{
									htmltext = "33344-01.html";
									break;
								}
								case 2:
								{
									htmltext = "33344-08.html";
									break;
								}
								case 3:
								{
									htmltext = "33344-07.html";
									break;
								}
							}
						}
						break;
					}
					case HERMUNCUS:
					{
						if ((qs.getInt(STARTED_CLASS_VAR) != player.getActiveClass()) && !hasQuestItems(player, SCROLL_OF_AFTERLIFE))
						{
							htmltext = "33340-04.html";
						}
						else if (qs.isCond(3))
						{
							htmltext = "33340-01.html";
						}
						else if (hasQuestItems(player, SCROLL_OF_AFTERLIFE))
						{
							htmltext = "33340-03.html";
						}
						else
						{
							htmltext = "33340-02.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == CELLPHINE)
				{
					htmltext = "33477-05.html";
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(2) && (qs.getInt(STARTED_CLASS_VAR) == player.getActiveClass()))
		{
			qs.setCond(3, true);
		}
	}
}
