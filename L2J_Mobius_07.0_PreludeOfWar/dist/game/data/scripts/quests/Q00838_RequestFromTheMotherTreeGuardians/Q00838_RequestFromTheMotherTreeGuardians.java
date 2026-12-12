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
package quests.Q00838_RequestFromTheMotherTreeGuardians;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Request from the Mother Tree Guardians (838)
 * @author Altur
 */
public class Q00838_RequestFromTheMotherTreeGuardians extends Quest
{
	// NPC
	private static final int MARIENNE = 36752;
	
	// Item
	private static final int MOTHER_TREE_GUARDIANS_MEDAL = 47133;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	
	public Q00838_RequestFromTheMotherTreeGuardians()
	{
		super(838);
		addStartNpc(MARIENNE);
		addTalkId(MARIENNE);
		addCondMinLevel(MIN_LEVEL, "res_envoy_tg_q0838_02.htm");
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
			case "res_envoy_tg_q0838_03.htm":
			case "res_envoy_tg_q0838_04.htm":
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
				htmltext = "res_envoy_tg_q0838_05.htm";
				break;
			}
			case "res_envoy_tg_q0838_08.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				giveItems(player, MOTHER_TREE_GUARDIANS_MEDAL, 1);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = event;
				break;
			}
			case "NOTIFY_QUEST_DONE":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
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
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
				}
				else
				{
					qs.setState(State.CREATED);
					htmltext = "res_envoy_tg_q0838_01.htm";
				}
				break;
			}
			case State.CREATED:
			{
				htmltext = "res_envoy_tg_q0838_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "res_envoy_tg_q0838_06.htm" : "res_envoy_tg_q0838_07.htm";
				break;
			}
		}
		
		return htmltext;
	}
}
