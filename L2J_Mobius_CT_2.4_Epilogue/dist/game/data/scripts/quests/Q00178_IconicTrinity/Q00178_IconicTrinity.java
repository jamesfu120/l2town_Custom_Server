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
package quests.Q00178_IconicTrinity;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Iconic Trinity (178)
 * @author ivantotov, Mobius
 */
public class Q00178_IconicTrinity extends Quest
{
	// NPCs
	private static final int HIERARCH_KEKROPUS = 32138;
	private static final int ICON_OF_THE_PAST = 32255;
	private static final int ICON_OF_THE_PRESENT = 32256;
	private static final int ICON_OF_THE_FUTURE = 32257;
	
	// Reward
	private static final int SCROLL_ENCHANT_ARMOR_D_GRADE = 956;
	
	// Misc
	private static final int MIN_LEVEL = 17;
	private static final int TWENTY_LEVEL = 20;
	
	public Q00178_IconicTrinity()
	{
		super(178, "Iconic Trinity");
		addStartNpc(HIERARCH_KEKROPUS);
		addTalkId(HIERARCH_KEKROPUS, ICON_OF_THE_PAST, ICON_OF_THE_PRESENT, ICON_OF_THE_FUTURE);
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
			case "kekrops_q0178_05.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "past_statue_q0178_11.html":
			case "present_statue_q0178_11.html":
			case "present_statue_q0178_12.html":
			case "present_statue_q0178_13.html":
			{
				htmltext = getHtm(player, event);
				htmltext = htmltext.replace("%name1%", player.getName());
				break;
			}
			case "kekrops_q0178_14.html":
			{
				if (qs.isMemoState(10) && (player.getLevel() <= TWENTY_LEVEL) && ((player.getPlayerClass() == PlayerClass.MALE_SOLDIER) || (player.getPlayerClass() == PlayerClass.FEMALE_SOLDIER)))
				{
					giveItems(player, SCROLL_ENCHANT_ARMOR_D_GRADE, 1);
					addExpAndSp(player, 20123, 976);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "kekrops_q0178_17.html":
			{
				if (qs.isMemoState(10) && ((player.getLevel() > TWENTY_LEVEL) || ((player.getPlayerClass() != PlayerClass.MALE_SOLDIER) && (player.getPlayerClass() != PlayerClass.FEMALE_SOLDIER))))
				{
					giveItems(player, SCROLL_ENCHANT_ARMOR_D_GRADE, 1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "past_statue_q0178_02.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					htmltext = event;
				}
				break;
			}
			case "past_statue_q0178_03.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoStateEx(1, 0);
					htmltext = event;
				}
				break;
			}
			case "PASS1_1":
			{
				if (qs.isMemoState(2))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 1);
					htmltext = "past_statue_q0178_04.html";
				}
				break;
			}
			case "PASS1_2":
			{
				if (qs.isMemoState(2))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 10);
					htmltext = "past_statue_q0178_05.html";
				}
				break;
			}
			case "PASS1_3":
			{
				if (qs.isMemoState(2))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 100);
					htmltext = "past_statue_q0178_06.html";
				}
				break;
			}
			case "PASS1_4":
			{
				if (qs.isMemoState(2))
				{
					if (qs.getMemoStateEx(1) == 111)
					{
						qs.setMemoState(3);
						qs.setMemoStateEx(1, 0);
						htmltext = "past_statue_q0178_07.html";
					}
					else if (qs.getMemoStateEx(1) != 111)
					{
						htmltext = "past_statue_q0178_08.html";
					}
				}
				break;
			}
			case "past_statue_q0178_13.html":
			{
				if (qs.isMemoState(3))
				{
					qs.setMemoState(4);
					qs.setCond(2, true);
					htmltext = getHtm(player, event);
					htmltext = htmltext.replace("%name1%", player.getName());
				}
				break;
			}
			case "present_statue_q0178_02.html":
			{
				if (qs.isMemoState(4))
				{
					qs.setMemoState(5);
					htmltext = event;
				}
				break;
			}
			case "present_statue_q0178_03.html":
			{
				if (qs.isMemoState(5))
				{
					qs.setMemoStateEx(1, 0);
					htmltext = event;
				}
				break;
			}
			case "PASS2_1":
			{
				if (qs.isMemoState(5))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 1);
					htmltext = "present_statue_q0178_04.html";
				}
				break;
			}
			case "PASS2_2":
			{
				if (qs.isMemoState(5))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 10);
					htmltext = "present_statue_q0178_05.html";
				}
				break;
			}
			case "PASS2_3":
			{
				if (qs.isMemoState(5))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 100);
					htmltext = "present_statue_q0178_06.html";
				}
				break;
			}
			case "PASS2_4":
			{
				if (qs.isMemoState(5))
				{
					if (qs.getMemoStateEx(1) == 111)
					{
						qs.setMemoState(6);
						qs.setMemoStateEx(1, 0);
						htmltext = "present_statue_q0178_07.html";
					}
					else if (qs.getMemoStateEx(1) != 111)
					{
						htmltext = "present_statue_q0178_08.html";
					}
				}
				break;
			}
			case "present_statue_q0178_14.html":
			{
				if (qs.isMemoState(6))
				{
					qs.setMemoState(7);
					qs.setCond(3, true);
					htmltext = getHtm(player, event);
					htmltext = htmltext.replace("%name1%", player.getName());
				}
				break;
			}
			case "future_statue_q0178_02.html":
			{
				if (qs.isMemoState(7))
				{
					qs.setMemoState(8);
					htmltext = event;
				}
				break;
			}
			case "future_statue_q0178_03.html":
			{
				if (qs.isMemoState(8))
				{
					qs.setMemoStateEx(1, 0);
					htmltext = event;
				}
				break;
			}
			case "PASS3_1":
			{
				if (qs.isMemoState(8))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 1);
					htmltext = "future_statue_q0178_04.html";
				}
				break;
			}
			case "PASS3_2":
			{
				if (qs.isMemoState(8))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 10);
					htmltext = "future_statue_q0178_05.html";
				}
				break;
			}
			case "PASS3_3":
			{
				if (qs.isMemoState(8))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 100);
					htmltext = "future_statue_q0178_06.html";
				}
				break;
			}
			case "PASS3_4":
			{
				if (qs.isMemoState(8))
				{
					final int i0 = qs.getMemoStateEx(1);
					qs.setMemoStateEx(1, i0 + 1000);
					htmltext = "future_statue_q0178_07.html";
				}
				break;
			}
			case "PASS3_5":
			{
				if (qs.isMemoState(8))
				{
					if (qs.getMemoStateEx(1) == 1111)
					{
						qs.setMemoState(9);
						qs.setMemoStateEx(1, 0);
						htmltext = "future_statue_q0178_08.html";
					}
					else if (qs.getMemoStateEx(1) != 1111)
					{
						htmltext = "future_statue_q0178_09.html";
					}
				}
				break;
			}
			case "future_statue_q0178_12.html":
			{
				if (qs.isMemoState(9))
				{
					qs.setMemoState(10);
					qs.setCond(4, true);
					htmltext = getHtm(player, event);
					htmltext = htmltext.replace("%name1%", player.getName());
				}
				break;
			}
			case "kekrops_q0178_13.html":
			case "kekrops_q0178_16.html":
			case "past_statue_q0178_04.html":
			case "past_statue_q0178_05.html":
			case "past_statue_q0178_06.html":
			case "past_statue_q0178_07.html":
			case "past_statue_q0178_08.html":
			case "past_statue_q0178_09.html":
			case "past_statue_q0178_10.html":
			case "past_statue_q0178_12.html":
			case "present_statue_q0178_04.html":
			case "present_statue_q0178_05.html":
			case "present_statue_q0178_06.html":
			case "present_statue_q0178_07.html":
			case "present_statue_q0178_08.html":
			case "present_statue_q0178_09.html":
			case "present_statue_q0178_10.html":
			case "future_statue_q0178_04.html":
			case "future_statue_q0178_05.html":
			case "future_statue_q0178_06.html":
			case "future_statue_q0178_07.html":
			case "future_statue_q0178_08.html":
			case "future_statue_q0178_09.html":
			case "future_statue_q0178_10.html":
			case "future_statue_q0178_11.html":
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
		if (qs.isCreated())
		{
			if (npc.getId() == HIERARCH_KEKROPUS)
			{
				if (player.getRace() != Race.KAMAEL)
				{
					htmltext = "kekrops_q0178_03.htm";
				}
				else if (player.getLevel() >= MIN_LEVEL)
				{
					htmltext = "kekrops_q0178_01.htm";
				}
				else
				{
					htmltext = "kekrops_q0178_02.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case HIERARCH_KEKROPUS:
				{
					switch (qs.getMemoState())
					{
						case 1:
						case 2:
						{
							htmltext = "kekrops_q0178_06.html";
							break;
						}
						case 3:
						{
							htmltext = "kekrops_q0178_07.html";
							break;
						}
						case 4:
						case 5:
						{
							htmltext = "kekrops_q0178_08.html";
							break;
						}
						case 6:
						{
							htmltext = "kekrops_q0178_09.html";
							break;
						}
						case 7:
						case 8:
						{
							htmltext = "kekrops_q0178_10.html";
							break;
						}
						case 9:
						{
							htmltext = "kekrops_q0178_11.html";
							break;
						}
						case 10:
						{
							if ((player.getLevel() <= TWENTY_LEVEL) && ((player.getPlayerClass() == PlayerClass.MALE_SOLDIER) || (player.getPlayerClass() == PlayerClass.FEMALE_SOLDIER)))
							{
								htmltext = "kekrops_q0178_12.html";
							}
							else
							{
								htmltext = "kekrops_q0178_15.html";
							}
							break;
						}
					}
					break;
				}
				case ICON_OF_THE_PAST:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "past_statue_q0178_01.html";
							break;
						}
						case 2:
						{
							qs.setMemoStateEx(1, 0);
							htmltext = "past_statue_q0178_03.html";
							break;
						}
						case 3:
						{
							htmltext = "past_statue_q0178_09.html";
							break;
						}
						case 4:
						case 5:
						{
							htmltext = "past_statue_q0178_14.html";
							break;
						}
					}
					break;
				}
				case ICON_OF_THE_PRESENT:
				{
					switch (qs.getMemoState())
					{
						case 4:
						{
							htmltext = "present_statue_q0178_01.html";
							break;
						}
						case 5:
						{
							qs.setMemoStateEx(1, 0);
							htmltext = "present_statue_q0178_03.html";
							break;
						}
						case 6:
						{
							htmltext = "present_statue_q0178_09.html";
							break;
						}
						case 7:
						case 8:
						{
							htmltext = "present_statue_q0178_15.html";
							break;
						}
					}
					break;
				}
				case ICON_OF_THE_FUTURE:
				{
					switch (qs.getMemoState())
					{
						case 7:
						{
							htmltext = "future_statue_q0178_01.html";
							break;
						}
						case 8:
						{
							qs.setMemoStateEx(1, 0);
							htmltext = "future_statue_q0178_03.html";
							break;
						}
						case 9:
						{
							htmltext = "future_statue_q0178_10.html";
							break;
						}
						case 10:
						{
							htmltext = "future_statue_q0178_13.html";
							break;
						}
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == HIERARCH_KEKROPUS)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		
		return htmltext;
	}
}
