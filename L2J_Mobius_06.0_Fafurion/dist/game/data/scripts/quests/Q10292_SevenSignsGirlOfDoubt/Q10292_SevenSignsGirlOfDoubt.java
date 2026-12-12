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
package quests.Q10292_SevenSignsGirlOfDoubt;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q00198_SevenSignsEmbryo.Q00198_SevenSignsEmbryo;

/**
 * Seven Signs, Girl of Doubt (10292)
 * @author Mobius
 */
public class Q10292_SevenSignsGirlOfDoubt extends Quest
{
	// NPCs
	private static final int HARDIN = 30832;
	private static final int WOOD = 32593;
	private static final int FRANZ = 32597;
	private static final int ELCADIA = 32784;
	
	// Item
	private static final ItemHolder ELCADIAS_MARK = new ItemHolder(17226, 10);
	
	// Misc
	private static final int MIN_LEVEL = 81;
	
	// Variables
	private static final String I_QUEST1 = "I_QUEST1";
	
	// Monster
	private static final int CREATURE_OF_THE_DUSK1 = 27422;
	private static final int CREATURE_OF_THE_DUSK2 = 27424;
	private static final int[] MOBS =
	{
		22801, // Cruel Pincer Golem
		// 22802, // Cruel Pincer Golem
		// 22803, // Cruel Pincer Golem
		22804, // Horrifying Jackhammer Golem
		// 22805, // Horrifying Jackhammer Golem
		// 22806, // Horrifying Jackhammer Golem
	};
	
	public Q10292_SevenSignsGirlOfDoubt()
	{
		super(10292);
		addStartNpc(WOOD);
		addSpawnId(ELCADIA);
		addTalkId(WOOD, FRANZ, ELCADIA, HARDIN);
		addKillId(MOBS);
		addKillId(CREATURE_OF_THE_DUSK1, CREATURE_OF_THE_DUSK2);
		registerQuestItems(ELCADIAS_MARK.getId());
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
			case "32593-02.htm":
			case "32593-04.htm":
			{
				if (qs.isCreated() && canStart(player))
				{
					htmltext = event;
				}
				break;
			}
			case "32593-03.htm":
			{
				if (qs.isCreated() && canStart(player))
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "32597-02.html":
			case "32597-04.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "32597-03.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "32784-02.html":
			{
				if (qs.isMemoState(2))
				{
					htmltext = event;
				}
				break;
			}
			case "32784-03.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "32784-05.html":
			{
				if (qs.isMemoState(4))
				{
					htmltext = event;
				}
				break;
			}
			case "32784-06.html":
			{
				if (qs.isMemoState(4))
				{
					qs.setMemoState(5);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "SPAWN":
			{
				if (!qs.isMemoState(5))
				{
					break;
				}
				
				final StatSet variables = npc.getVariables();
				if (variables.getBoolean(I_QUEST1, false))
				{
					htmltext = "32784-07.html";
					break;
				}
				
				qs.set("killCount", 0);
				variables.set(I_QUEST1, true);
				
				final int instanceId = player.getInstanceId();
				addSpawn(CREATURE_OF_THE_DUSK1, 89440, -238016, -9632, getRandom(360), false, 0, false, instanceId);
				addSpawn(CREATURE_OF_THE_DUSK2, 89524, -238131, -9632, getRandom(360), false, 0, false, instanceId);
				break;
			}
			case "32784-11.html":
			case "32784-12.html":
			{
				if (qs.isMemoState(6))
				{
					htmltext = event;
				}
				break;
			}
			case "32784-13.html":
			{
				if (qs.isMemoState(6))
				{
					qs.setMemoState(7);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "30832-02.html":
			{
				if (qs.isMemoState(7))
				{
					qs.setMemoState(8);
					qs.setCond(8, true);
					htmltext = event;
				}
				break;
			}
			case "30832-03.html":
			{
				if (qs.isMemoState(8))
				{
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		if (ArrayUtil.contains(MOBS, npc.getId()))
		{
			if (giveItemRandomly(qs.getPlayer(), npc, ELCADIAS_MARK.getId(), 1, ELCADIAS_MARK.getCount(), 0.7, true) && qs.isMemoState(3))
			{
				qs.setCond(4, true);
			}
			
			return;
		}
		
		// Both creatures of the dusk have to fall before Elcadia will speak again.
		final int killCount = qs.getInt("killCount") + 1;
		qs.set("killCount", killCount);
		if (killCount == 2)
		{
			qs.setMemoState(6);
			qs.setCond(6);
		}
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		npc.getVariables().set(I_QUEST1, false);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCompleted())
		{
			if (npc.getId() == WOOD)
			{
				htmltext = "32593-05.html";
			}
		}
		else if (qs.isCreated())
		{
			htmltext = canStart(player) ? "32593-01.htm" : "32593-06.htm";
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case WOOD:
				{
					if (qs.isMemoState(1) || qs.isMemoState(3))
					{
						htmltext = "32593-07.html";
					}
					break;
				}
				case FRANZ:
				{
					final int memoState = qs.getMemoState();
					if (memoState == 1)
					{
						htmltext = "32597-01.html";
					}
					else if ((memoState >= 2) && (memoState < 7))
					{
						htmltext = "32597-05.html";
					}
					else if (memoState == 7)
					{
						htmltext = "32597-06.html";
					}
					break;
				}
				case ELCADIA:
				{
					switch (qs.getMemoState())
					{
						case 2:
						{
							htmltext = "32784-01.html";
							break;
						}
						case 3:
						{
							if (!hasItem(player, ELCADIAS_MARK))
							{
								htmltext = "32784-03.html";
							}
							else
							{
								takeItem(player, ELCADIAS_MARK);
								qs.setMemoState(4);
								qs.setCond(4, true);
								htmltext = "32784-04.html";
							}
							break;
						}
						case 4:
						{
							htmltext = "32784-08.html";
							break;
						}
						case 5:
						{
							htmltext = "32784-09.html";
							break;
						}
						case 6:
						{
							htmltext = "32784-10.html";
							break;
						}
						case 7:
						{
							htmltext = "32784-14.html";
							break;
						}
						case 8:
						{
							if (player.isSubClassActive())
							{
								htmltext = "32784-15.html";
							}
							else
							{
								addExpAndSp(player, 10000000, 2400);
								qs.exitQuest(false, true);
								htmltext = "32784-16.html";
							}
							break;
						}
					}
					break;
				}
				case HARDIN:
				{
					if (qs.isMemoState(7))
					{
						htmltext = "30832-01.html";
					}
					else if (qs.isMemoState(8))
					{
						htmltext = "30832-03.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q00198_SevenSignsEmbryo.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
