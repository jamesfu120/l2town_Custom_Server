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
package quests.Q00378_GrandFeast;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Grand Feast (378)
 * @author Adry_85, Mobius
 */
public class Q00378_GrandFeast extends Quest
{
	// NPC
	private static final int RANSPO = 30594;
	
	// Items
	private static final int JONAS_SALAD_RECIPE = 1455;
	private static final int JONAS_SAUCE_RECIPE = 1456;
	private static final int JONAS_STEAK_RECIPE = 1457;
	private static final int THEME_OF_THE_FEAST = 4421;
	private static final int OLD_WINE_15_YEAR = 5956;
	private static final int OLD_WINE_30_YEAR = 5957;
	private static final int OLD_WINE_60_YEAR = 5958;
	private static final int RITRONS_DESSERT_RECIPE = 5959;
	
	// Rewards
	private static final int CORAL_EARRING = 846;
	private static final int RED_CRESCENT_EARRING = 847;
	private static final int ENCHANTED_EARRING = 848;
	private static final int ENCHANTED_RING = 879;
	private static final int RING_OF_DEVOTION = 890;
	private static final int BLUE_DIAMOND_NECKLACE = 909;
	private static final int NECKLACE_OF_DEVOTION = 910;
	
	// Misc
	private static final int MIN_LEVEL = 20;
	
	public Q00378_GrandFeast()
	{
		super(378, "Magnificent Feast");
		addStartNpc(RANSPO);
		addTalkId(RANSPO);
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
			case "warehouse_chief_ranspo_q0378_03.htm":
			{
				qs.setMemoStateEx(1, 0);
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "warehouse_chief_ranspo_q0378_05.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, OLD_WINE_15_YEAR))
				{
					takeItems(player, OLD_WINE_15_YEAR, 1);
					qs.setMemoStateEx(1, i0 + 10);
					qs.setCond(2, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_08.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_06.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, OLD_WINE_30_YEAR))
				{
					takeItems(player, OLD_WINE_30_YEAR, 1);
					qs.setMemoStateEx(1, i0 + 20);
					qs.setCond(2, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_08.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_07.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, OLD_WINE_60_YEAR))
				{
					takeItems(player, OLD_WINE_60_YEAR, 1);
					qs.setMemoStateEx(1, i0 + 30);
					qs.setCond(2, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_08.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_09.html":
			case "warehouse_chief_ranspo_q0378_18.html":
			{
				htmltext = event;
				break;
			}
			case "warehouse_chief_ranspo_q0378_12.html":
			{
				if (hasQuestItems(player, THEME_OF_THE_FEAST))
				{
					takeItems(player, THEME_OF_THE_FEAST, 1);
					qs.setCond(3, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_08.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_14.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, JONAS_SALAD_RECIPE))
				{
					takeItems(player, JONAS_SALAD_RECIPE, 1);
					qs.setMemoStateEx(1, i0 + 1);
					qs.setCond(4, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_17.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_15.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, JONAS_SAUCE_RECIPE))
				{
					takeItems(player, JONAS_SAUCE_RECIPE, 1);
					qs.setMemoStateEx(1, i0 + 2);
					qs.setCond(4, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_17.html";
				}
				break;
			}
			case "warehouse_chief_ranspo_q0378_16.html":
			{
				final int i0 = qs.getMemoStateEx(1);
				if (hasQuestItems(player, JONAS_STEAK_RECIPE))
				{
					takeItems(player, JONAS_STEAK_RECIPE, 1);
					qs.setMemoStateEx(1, i0 + 3);
					qs.setCond(4, true);
					htmltext = event;
				}
				else
				{
					htmltext = "warehouse_chief_ranspo_q0378_17.html";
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
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "warehouse_chief_ranspo_q0378_02.htm" : "warehouse_chief_ranspo_q0378_01.html";
		}
		else if (qs.isStarted())
		{
			switch (qs.getCond())
			{
				case 1:
				{
					htmltext = "warehouse_chief_ranspo_q0378_04.html";
					break;
				}
				case 2:
				{
					htmltext = (hasQuestItems(player, THEME_OF_THE_FEAST)) ? "warehouse_chief_ranspo_q0378_11.html" : "warehouse_chief_ranspo_q0378_10.html";
					break;
				}
				case 3:
				{
					htmltext = "warehouse_chief_ranspo_q0378_13.html";
					break;
				}
				case 4:
				{
					if (hasQuestItems(player, RITRONS_DESSERT_RECIPE))
					{
						takeItems(player, RITRONS_DESSERT_RECIPE, 1);
						int item = 0;
						int adena = 0;
						long quantity = 0;
						switch (qs.getMemoStateEx(1))
						{
							case 11:
							{
								item = RED_CRESCENT_EARRING;
								quantity = 1;
								adena = 5700;
								break;
							}
							case 12:
							{
								item = CORAL_EARRING;
								quantity = 2;
								adena = 1200;
								break;
							}
							case 13:
							{
								item = ENCHANTED_RING;
								quantity = 1;
								adena = 8100;
								break;
							}
							case 21:
							{
								item = CORAL_EARRING;
								quantity = 2;
								break;
							}
							case 22:
							{
								item = ENCHANTED_RING;
								quantity = 1;
								adena = 6900;
								break;
							}
							case 23:
							{
								item = NECKLACE_OF_DEVOTION;
								quantity = 1;
								break;
							}
							case 31:
							{
								item = BLUE_DIAMOND_NECKLACE;
								quantity = 1;
								adena = 25400;
								break;
							}
							case 32:
							{
								item = RING_OF_DEVOTION;
								quantity = 2;
								adena = 8500;
								break;
							}
							case 33:
							{
								item = ENCHANTED_EARRING;
								quantity = 1;
								adena = 2200;
								break;
							}
						}
						
						giveItems(player, item, quantity);
						giveAdena(player, adena, true);
						qs.exitQuest(true, true);
						htmltext = "warehouse_chief_ranspo_q0378_20.html";
					}
					else
					{
						htmltext = "warehouse_chief_ranspo_q0378_19.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
}
