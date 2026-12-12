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
package quests.Q00766_10DayAdventure;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * 10-day Adventure (766)
 * @author Altur
 */
public class Q00766_10DayAdventure extends Quest
{
	// NPC
	private static final int TULESIR = 33958;
	
	// Items
	private static final int SUPPLY_ITEMS_FOR_ADVENTURER = 47006;
	private static final int OLD_ELEMENTAL_SHIRT = 47005;
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int TOTAL_DAYS = 10;
	private static final String DAY_VAR = "Q766_DAY";
	private static final String FIELD_VAR = "field";
	private static final String KARTIA_VAR = "kartia";
	private static final String[] DAY_SUFFIX =
	{
		"a",
		"b",
		"c",
		"d",
		"e",
		"f",
		"g",
		"h",
		"i",
		"j"
	};
	
	public Q00766_10DayAdventure()
	{
		super(766);
		addStartNpc(TULESIR);
		addTalkId(TULESIR);
		addCondMinLevel(MIN_LEVEL, "troubadour_borematue_q0766_02.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final int day = player.getVariables().getInt(DAY_VAR, 0);
		if (day >= TOTAL_DAYS)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "troubadour_borematue_q0766_04a.htm":
			{
				// Only the first day is greeted by page 01, whose button asks what the ten-day adventure is.
				if (qs.isCreated() && (day == 0))
				{
					htmltext = event;
				}
				break;
			}
			case "troubadour_borematue_q0766_05a.htm":
			case "troubadour_borematue_q0766_05b.htm":
			case "troubadour_borematue_q0766_05c.htm":
			case "troubadour_borematue_q0766_05d.htm":
			case "troubadour_borematue_q0766_05e.htm":
			case "troubadour_borematue_q0766_05f.htm":
			case "troubadour_borematue_q0766_05g.htm":
			case "troubadour_borematue_q0766_05h.htm":
			case "troubadour_borematue_q0766_05i.htm":
			case "troubadour_borematue_q0766_05j.htm":
			{
				// Each greeting page asks about the day at hand, so only that day's briefing answers.
				if (qs.isCreated() && event.equals(getBriefingHtml(day)))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				if (day == 0)
				{
					htmltext = "troubadour_borematue_q0766_06a.htm";
				}
				else if (day == (TOTAL_DAYS - 1))
				{
					htmltext = "troubadour_borematue_q0766_06c.htm";
				}
				else
				{
					htmltext = "troubadour_borematue_q0766_06b.htm";
				}
				break;
			}
			case "troubadour_borematue_q0766_09a.htm":
			case "troubadour_borematue_q0766_09b.htm":
			{
				// The last day is closed by page 08a and rewarded by 09b, every other day by 08b and 09a.
				if (qs.isCond(2) && event.equals(getRewardHtml(day)))
				{
					giveItems(player, SUPPLY_ITEMS_FOR_ADVENTURER, 1);
					if (day == (TOTAL_DAYS - 1))
					{
						giveItems(player, OLD_ELEMENTAL_SHIRT, 1);
					}
					
					player.getVariables().set(DAY_VAR, day + 1);
					player.getVariables().storeMe();
					qs.exitQuest(QuestFinishType.DAILY, true);
					htmltext = event;
				}
				break;
			}
			case "NOTIFY_FIELD_QUEST_DONE":
			{
				if (qs.isCond(1))
				{
					qs.set(FIELD_VAR, 1);
					if (qs.getInt(KARTIA_VAR) == 1)
					{
						qs.setCond(2, true);
					}
				}
				break;
			}
			case "NOTIFY_KARTIA_QUEST_DONE":
			{
				if (qs.isCond(1))
				{
					qs.set(KARTIA_VAR, 1);
					if (qs.getInt(FIELD_VAR) == 1)
					{
						qs.setCond(2, true);
					}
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
		final int day = player.getVariables().getInt(DAY_VAR, 0);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				if (day >= TOTAL_DAYS)
				{
					htmltext = "troubadour_borematue_q0766_02a.htm";
				}
				else if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
				}
				else
				{
					qs.setState(State.CREATED);
					htmltext = day == 0 ? "troubadour_borematue_q0766_01.htm" : getGreetingHtml(day);
				}
				break;
			}
			case State.CREATED:
			{
				htmltext = day == 0 ? "troubadour_borematue_q0766_01.htm" : getGreetingHtml(day);
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = getMissionHtml(player.getLevel());
				}
				else
				{
					htmltext = day == (TOTAL_DAYS - 1) ? "troubadour_borematue_q0766_08a.htm" : "troubadour_borematue_q0766_08b.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	private String getGreetingHtml(int day)
	{
		return "troubadour_borematue_q0766_04" + DAY_SUFFIX[day] + ".htm";
	}
	
	private String getBriefingHtml(int day)
	{
		return "troubadour_borematue_q0766_05" + DAY_SUFFIX[day] + ".htm";
	}
	
	private String getRewardHtml(int day)
	{
		return day == (TOTAL_DAYS - 1) ? "troubadour_borematue_q0766_09b.htm" : "troubadour_borematue_q0766_09a.htm";
	}
	
	private String getMissionHtml(int level)
	{
		// Each band ends where the minimum level of the next page's daily quest begins.
		if (level < 88) // 85 and above, Q00490 Duty of the Survivor
		{
			return "troubadour_borematue_q0766_07a.htm";
		}
		
		if (level < 90) // 88 and above, Q00773 To Calm the Flood
		{
			return "troubadour_borematue_q0766_07b.htm";
		}
		
		if (level < 93) // 90 and above, Q00774 Dreaming of Peace
		{
			return "troubadour_borematue_q0766_07c.htm";
		}
		
		if (level < 95) // 93 and above, Q00752 Uncover the Secret
		{
			return "troubadour_borematue_q0766_07d.htm";
		}
		
		if (level < 97) // 95 and above, Q00493 Kicking Out Unwelcome Guests
		{
			return "troubadour_borematue_q0766_07e.htm";
		}
		
		// 97 and above, Q00757 Triol's Movement, Q00758 The Fallen King's Men, Q00789 Waiting for Paagrio
		return "troubadour_borematue_q0766_07f.htm";
	}
}
