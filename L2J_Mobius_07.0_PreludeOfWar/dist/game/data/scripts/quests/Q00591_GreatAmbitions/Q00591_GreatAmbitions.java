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
package quests.Q00591_GreatAmbitions;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Great Ambitions (591)
 * @author Altur
 */
public class Q00591_GreatAmbitions extends Quest
{
	// NPC
	private static final int VALLERIA = 34435;
	
	// Items
	private static final int DEMON_CRYSTAL = 47256;
	private static final int LIFE_CRYSTAL = 47257;
	private static final int BLOOD_CRYSTAL = 47258;
	private static final int WIND_CRYSTAL = 47259;
	private static final int GIANTS_CRYSTAL = 47260;
	private static final int SOUL_QUARTZ = 48536;
	
	// Misc
	private static final int CRYSTAL_COUNT = 20;
	private static final int MIN_LEVEL = 99;
	
	public Q00591_GreatAmbitions()
	{
		super(591);
		addStartNpc(VALLERIA);
		addTalkId(VALLERIA);
		addCondMinLevel(MIN_LEVEL, "bb_raid_planner_q0591_02.htm");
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
			case "bb_raid_planner_q0591_03.htm":
			case "bb_raid_planner_q0591_04.htm":
			{
				if (qs.isCreated())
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
				htmltext = "bb_raid_planner_q0591_05.htm";
				break;
			}
			case "bb_raid_planner_q0591_07.htm":
			case "bb_raid_planner_q0591_05a.htm":
			case "bb_raid_planner_q0591_05b.htm":
			case "bb_raid_planner_q0591_05c.htm":
			case "bb_raid_planner_q0591_05d.htm":
			case "bb_raid_planner_q0591_05e.htm":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "bb_raid_planner_q0591_06a.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "bb_raid_planner_q0591_06b.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "bb_raid_planner_q0591_06c.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(4, true);
				htmltext = event;
				break;
			}
			case "bb_raid_planner_q0591_06d.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "bb_raid_planner_q0591_06e.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(6, true);
				htmltext = event;
				break;
			}
			case "bb_raid_planner_q0591_09.htm":
			{
				final int crystalId = getChosenCrystal(qs.getCond());
				if ((crystalId == 0) || (player.getLevel() < MIN_LEVEL) || (getQuestItemsCount(player, crystalId) < CRYSTAL_COUNT))
				{
					break;
				}
				
				takeItems(player, crystalId, CRYSTAL_COUNT);
				giveItems(player, SOUL_QUARTZ, 1);
				qs.exitQuest(QuestFinishType.DAILY, true);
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
				htmltext = "bb_raid_planner_q0591_01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "bb_raid_planner_q0591_06.htm";
						break;
					}
					case 2:
					{
						htmltext = getQuestItemsCount(player, DEMON_CRYSTAL) >= CRYSTAL_COUNT ? "bb_raid_planner_q0591_08a.htm" : "bb_raid_planner_q0591_07a.htm";
						break;
					}
					case 3:
					{
						htmltext = getQuestItemsCount(player, LIFE_CRYSTAL) >= CRYSTAL_COUNT ? "bb_raid_planner_q0591_08b.htm" : "bb_raid_planner_q0591_07b.htm";
						break;
					}
					case 4:
					{
						htmltext = getQuestItemsCount(player, GIANTS_CRYSTAL) >= CRYSTAL_COUNT ? "bb_raid_planner_q0591_08c.htm" : "bb_raid_planner_q0591_07c.htm";
						break;
					}
					case 5:
					{
						htmltext = getQuestItemsCount(player, WIND_CRYSTAL) >= CRYSTAL_COUNT ? "bb_raid_planner_q0591_08d.htm" : "bb_raid_planner_q0591_07d.htm";
						break;
					}
					case 6:
					{
						htmltext = getQuestItemsCount(player, BLOOD_CRYSTAL) >= CRYSTAL_COUNT ? "bb_raid_planner_q0591_08e.htm" : "bb_raid_planner_q0591_07e.htm";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
					break;
				}
				
				qs.setState(State.CREATED);
				htmltext = "bb_raid_planner_q0591_01.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Returns the crystal the player chose to collect.
	 * @param cond the current quest condition
	 * @return the item id of the chosen crystal, or 0 when no crystal was chosen yet
	 */
	private int getChosenCrystal(int cond)
	{
		switch (cond)
		{
			case 2:
			{
				return DEMON_CRYSTAL;
			}
			case 3:
			{
				return LIFE_CRYSTAL;
			}
			case 4:
			{
				return GIANTS_CRYSTAL;
			}
			case 5:
			{
				return WIND_CRYSTAL;
			}
			case 6:
			{
				return BLOOD_CRYSTAL;
			}
		}
		
		return 0;
	}
}
