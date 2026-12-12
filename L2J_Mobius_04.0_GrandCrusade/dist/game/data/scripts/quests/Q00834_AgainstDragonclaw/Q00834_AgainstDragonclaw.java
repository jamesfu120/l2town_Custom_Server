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
package quests.Q00834_AgainstDragonclaw;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Against Dragonclaw (834)
 * @author Altur
 */
public class Q00834_AgainstDragonclaw extends Quest
{
	// NPCs
	private static final int MOLLY = 34176;
	private static final int ANGORA = 34178;
	private static final int SETTLEN = 34180;
	
	// Items
	private static final int MYSTIC_ARMOR_PIECE = 46587;
	private static final int SOE_MYSTIC_TAVERN = 46564;
	private static final int FRENZIED_TAUTIS_FRAGMENT = 47884;
	private static final int INSANE_KELBIMS_FRAGMENT = 47885;
	private static final int GROWTH_ACCELERATOR_FEED = 46626;
	private static final int ALTAR_OF_EARTH_SEALING_STONE = 46555;
	private static final int ALTAR_OF_WIND_SEALING_STONE = 46556;
	
	// Misc
	private static final int MIN_LEVEL = 99;
	private static final long EXP_REWARD = 6_362_541_900L;
	private static final int SP_REWARD = 15_270_101;
	
	public Q00834_AgainstDragonclaw()
	{
		super(834);
		addStartNpc(ANGORA);
		addTalkId(ANGORA, MOLLY, SETTLEN);
		addCondMinLevel(MIN_LEVEL, getNoQuestMsg(null));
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
			case "NOTIFY_Q834":
			{
				// Kelbim falls inside the Story of Kelbim instance, the same hook StoryOfFreya uses to report to quest 835.
				// That instance is not implemented in this chronicle, so nothing sends this event yet.
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
				}
				break;
			}
			case "quest_accept":
			{
				// Angora is the only start that offers a choice; the tavern forces its own accept when talked to.
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "ep_dc_angora_q0834_03.htm";
				break;
			}
			case "ep_dc_molly_q0834_02.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "ep_pub_settlen_q0834_03.htm":
			{
				// The daily flag is already spent, as GetDailyQuestFlag guards in the retail script.
				if (qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
					break;
				}
				
				if (!qs.isStarted() || !qs.isCond(3))
				{
					break;
				}
				
				// Level down or subclass change, the reward is refused.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (getRandom(10000) < 5)
				{
					giveItems(player, MYSTIC_ARMOR_PIECE, 1);
				}
				
				if (getRandom(100) < 20)
				{
					giveItems(player, SOE_MYSTIC_TAVERN, 1);
				}
				
				if (getRandom(100000) < 1)
				{
					giveItems(player, FRENZIED_TAUTIS_FRAGMENT, 1);
				}
				
				if (getRandom(100000) < 1)
				{
					giveItems(player, INSANE_KELBIMS_FRAGMENT, 1);
				}
				
				takeItems(player, GROWTH_ACCELERATOR_FEED, -1);
				takeItems(player, ALTAR_OF_EARTH_SEALING_STONE, -1);
				takeItems(player, ALTAR_OF_WIND_SEALING_STONE, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
					break;
				}
				
				qs.setState(State.CREATED);
				// fallthrou
			}
			case State.CREATED:
			{
				if (npc.getId() == ANGORA)
				{
					htmltext = "ep_dc_angora_q0834_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ANGORA:
					{
						if (qs.isCond(1))
						{
							htmltext = "ep_dc_angora_q0834_04.htm";
						}
						break;
					}
					case MOLLY:
					{
						if (qs.isCond(1))
						{
							htmltext = "ep_dc_molly_q0834_01.htm";
						}
						break;
					}
					case SETTLEN:
					{
						htmltext = qs.isCond(3) ? "ep_pub_settlen_q0834_02.htm" : "ep_pub_settlen_q0834_01.htm";
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
