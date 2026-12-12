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
package quests.Q00189_ContractCompletion;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00186_ContractExecution.Q00186_ContractExecution;

/**
 * Contract Completion (189)
 * @author ivantotov, Mobius
 */
public class Q00189_ContractCompletion extends Quest
{
	// NPCs
	private static final int SHEGFIELD = 30068;
	private static final int HEAD_BLACKSMITH_KUSTO = 30512;
	private static final int RESEARCHER_LORAIN = 30673;
	private static final int BLUEPRINT_SELLER_LUKA = 31437;
	
	// Items
	private static final int SCROLL_OF_DECODING = 10370;
	
	// Misc
	private static final int MIN_LEVEL = 42;
	private static final int MAX_LEVEL_FOR_EXP_SP = 48;
	
	public Q00189_ContractCompletion()
	{
		super(189, "Contract Completion");
		addStartNpc(BLUEPRINT_SELLER_LUKA);
		addTalkId(BLUEPRINT_SELLER_LUKA, HEAD_BLACKSMITH_KUSTO, RESEARCHER_LORAIN, SHEGFIELD);
		registerQuestItems(SCROLL_OF_DECODING);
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
			case "blueprint_seller_luka_q0189_03.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					giveItems(player, SCROLL_OF_DECODING, 1);
					htmltext = event;
				}
				break;
			}
			case "head_blacksmith_kusto_q0189_02.html":
			{
				if (qs.isMemoState(4))
				{
					giveAdena(player, 121527, true);
					if (player.getLevel() < MAX_LEVEL_FOR_EXP_SP)
					{
						addExpAndSp(player, 309467, 20614);
					}
					
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0189_02.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					takeItems(player, SCROLL_OF_DECODING, -1);
					htmltext = event;
				}
				break;
			}
			case "shegfield_q0189_02.html":
			{
				if (qs.isMemoState(2))
				{
					htmltext = event;
				}
				break;
			}
			case "shegfield_q0189_03.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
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
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == BLUEPRINT_SELLER_LUKA)
			{
				final QuestState q186 = player.getQuestState(Q00186_ContractExecution.class.getSimpleName());
				if ((q186 != null) && q186.isCompleted())
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "blueprint_seller_luka_q0189_01.htm" : "blueprint_seller_luka_q0189_02.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case BLUEPRINT_SELLER_LUKA:
				{
					if (qs.getMemoState() >= 1)
					{
						htmltext = "blueprint_seller_luka_q0189_04.html";
					}
					break;
				}
				case HEAD_BLACKSMITH_KUSTO:
				{
					if (qs.isMemoState(4))
					{
						htmltext = "head_blacksmith_kusto_q0189_01.html";
					}
					break;
				}
				case RESEARCHER_LORAIN:
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "researcher_lorain_q0189_01.html";
							break;
						}
						case 2:
						{
							htmltext = "researcher_lorain_q0189_03.html";
							break;
						}
						case 3:
						{
							qs.setMemoState(4);
							qs.setCond(4, true);
							htmltext = "researcher_lorain_q0189_04.html";
							break;
						}
						case 4:
						{
							htmltext = "researcher_lorain_q0189_05.html";
							break;
						}
					}
					break;
				}
				case SHEGFIELD:
				{
					switch (qs.getCond())
					{
						case 2:
						{
							htmltext = "shegfield_q0189_01.html";
							break;
						}
						case 3:
						{
							htmltext = "shegfield_q0189_04.html";
							break;
						}
					}
					break;
				}
			}
		}
		else if (qs.isCompleted() && (npc.getId() == BLUEPRINT_SELLER_LUKA))
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		
		return htmltext;
	}
}
