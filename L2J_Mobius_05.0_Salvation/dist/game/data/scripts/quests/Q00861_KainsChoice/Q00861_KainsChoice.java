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
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 99;
	private static final int LAST_COND = 8;
	private static final long EXP_REWARD = 6362541900L;
	private static final int SP_REWARD = 15270101;
	
	public Q00861_KainsChoice()
	{
		super(861);
		addStartNpc(GISELLE);
		addTalkId(GISELLE, SETTLEN);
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
			case "quest_accept":
			{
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
				if (!qs.isCond(LAST_COND))
				{
					break;
				}
				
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
				qs.exitQuest(QUEST_TYPE, true);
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
					htmltext = getAlreadyCompletedMsg(player, QUEST_TYPE);
					break;
				}
				
				qs.setState(State.CREATED);
				// fallthrough
			}
			case State.CREATED:
			{
				if ((npc.getId() == GISELLE) && (player.getLevel() >= MIN_LEVEL))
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
				else
				{
					htmltext = qs.isCond(LAST_COND) ? "ep_pub_settlen_q0861_02.htm" : "ep_pub_settlen_q0861_01.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
