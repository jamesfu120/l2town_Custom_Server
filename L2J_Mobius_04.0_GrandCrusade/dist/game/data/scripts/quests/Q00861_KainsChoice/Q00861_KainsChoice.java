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
package quests.Q00861_KainsChoice;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Kain's Choice (861)
 * @author Altur
 */
public class Q00861_KainsChoice extends Quest
{
	// NPCs
	private static final int GISELLE = 34333;
	private static final int SETTLEN = 34180;
	
	// Items
	private static final int MYSTIC_ARMOR_PIECE = 46587;
	private static final int SOE_MYSTIC_TAVERN = 46564;
	private static final int FRENZIED_TAUTIS_FRAGMENT = 47884;
	private static final int INSANE_KELBIMS_FRAGMENT = 47885;
	
	// Misc
	private static final int MIN_LEVEL = 99;
	private static final long EXP_REWARD = 6362541900L;
	private static final int SP_REWARD = 15270101;
	
	public Q00861_KainsChoice()
	{
		super(861);
		addStartNpc(GISELLE);
		addTalkId(GISELLE, SETTLEN);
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
			case "NOTIFY_Q861":
			{
				// Kain van Halter falls inside the Story of Kain chapter of the Mystic Tavern (instantzonedata.txt id 267, epic_kain_choice), the same style of hook StoryOfFreya already fires for NOTIFY_Q835.
				// That chapter does not exist in this branch: Kain is not even listed as a commented-out candidate in instances/MysticTavern/MysticTavern.java, unlike Kelbim, which at least has that much scaffolding for quest 834.
				// So nothing sends this event yet.
				if (qs.isCond(1))
				{
					qs.setCond(8, true);
				}
				break;
			}
			case "quest_accept":
			{
				// Giselle is the only start; her dialogue only offers this choice once the daily flag that GetDailyQuestFlag guards in the retail script is already up.
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "ep_giselle_human_q0861_03.htm";
				break;
			}
			case "ep_pub_settlen_q0861_03.htm":
			{
				// The daily flag is already spent, as GetDailyQuestFlag guards in the retail script.
				if (qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
					break;
				}
				
				if (!qs.isStarted() || !qs.isCond(8))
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
				
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				playSound(player, (getRandom(2) == 0) ? "Npcdialog1.settlen_ep41_quest_1" : "Npcdialog1.settlen_ep41_quest_2");
				
				// The retail script also rolls a "Collection of Legend" (Q10882) storybook page here, gated on that quest's own memo.
				// Unlike every sibling chronicle shipping this quest, Q10882 does exist here as Q10882_VictoryCollection (registered in QuestMasterHandler.java) -- but it is a differently designed kill-based "covered page" collection feeding Q10879, its own TODO admitting the storybook drop was never wired to any source, so it neither grants nor expects the four retail storybook items this block hands out. Still nothing compatible to hook into.
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = event;
				break;
			}
			default:
			{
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
				// Fallthrough.
			}
			case State.CREATED:
			{
				if (npc.getId() == GISELLE)
				{
					htmltext = "ep_giselle_human_q0861_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == GISELLE)
				{
					if (qs.isCond(1))
					{
						htmltext = "ep_giselle_human_q0861_04.htm";
					}
				}
				else if (npc.getId() == SETTLEN)
				{
					htmltext = qs.isCond(8) ? "ep_pub_settlen_q0861_02.htm" : "ep_pub_settlen_q0861_01.htm";
				}
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
}
