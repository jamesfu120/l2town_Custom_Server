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
package quests.Q00190_LostDream;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00187_NikolasHeart.Q00187_NikolasHeart;

/**
 * Lost Dream (190)
 * @author ivantotov, Mobius
 */
public class Q00190_LostDream extends Quest
{
	// NPCs
	private static final int JURIS = 30113;
	private static final int HEAD_BLACKSMITH_KUSTO = 30512;
	private static final int MAESTRO_NIKOLA = 30621;
	private static final int RESEARCHER_LORAIN = 30673;
	
	// Misc
	private static final int MIN_LEVEL = 42;
	private static final int MAX_LEVEL_FOR_EXP_SP = 48;
	
	public Q00190_LostDream()
	{
		super(190, "Lost Dream");
		addStartNpc(HEAD_BLACKSMITH_KUSTO);
		addTalkId(HEAD_BLACKSMITH_KUSTO, RESEARCHER_LORAIN, MAESTRO_NIKOLA, JURIS);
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
			case "head_blacksmith_kusto_q0190_03.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "head_blacksmith_kusto_q0190_06.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "juria_q0190_02.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "juria_q0190_03.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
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
		final int memoState = qs.getMemoState();
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == HEAD_BLACKSMITH_KUSTO)
			{
				final QuestState q187 = player.getQuestState(Q00187_NikolasHeart.class.getSimpleName());
				if ((q187 != null) && q187.isCompleted())
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "head_blacksmith_kusto_q0190_01.htm" : "head_blacksmith_kusto_q0190_02.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case HEAD_BLACKSMITH_KUSTO:
				{
					if (memoState == 1)
					{
						htmltext = "head_blacksmith_kusto_q0190_04.html";
					}
					else if (memoState == 2)
					{
						htmltext = "head_blacksmith_kusto_q0190_05.html";
					}
					else if ((memoState >= 3) && (memoState <= 4))
					{
						htmltext = "head_blacksmith_kusto_q0190_07.html";
					}
					else if (memoState == 5)
					{
						htmltext = "head_blacksmith_kusto_q0190_08.html";
						giveAdena(player, 109427, true);
						if (player.getLevel() < MAX_LEVEL_FOR_EXP_SP)
						{
							addExpAndSp(player, 309467, 20614);
						}
						
						qs.exitQuest(false, true);
					}
					break;
				}
				case JURIS:
				{
					if (memoState == 1)
					{
						htmltext = "juria_q0190_01.html";
					}
					else if (memoState == 2)
					{
						htmltext = "juria_q0190_04.html";
					}
					break;
				}
				case MAESTRO_NIKOLA:
				{
					if (memoState == 4)
					{
						qs.setMemoState(5);
						qs.setCond(5, true);
						htmltext = "maestro_nikola_q0190_01.html";
					}
					else if (memoState == 5)
					{
						htmltext = "maestro_nikola_q0190_02.html";
					}
					break;
				}
				case RESEARCHER_LORAIN:
				{
					if (memoState == 3)
					{
						qs.setMemoState(4);
						qs.setCond(4, true);
						htmltext = "researcher_lorain_q0190_01.html";
					}
					else if (memoState == 4)
					{
						htmltext = "researcher_lorain_q0190_02.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted() && (npc.getId() == HEAD_BLACKSMITH_KUSTO))
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		
		return htmltext;
	}
}
