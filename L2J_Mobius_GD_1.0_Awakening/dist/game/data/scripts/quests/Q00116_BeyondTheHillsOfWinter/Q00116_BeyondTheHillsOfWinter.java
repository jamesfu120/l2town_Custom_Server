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
package quests.Q00116_BeyondTheHillsOfWinter;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Beyond the Hills of Winter (116)
 * @author Adry_85, Mobius
 */
public class Q00116_BeyondTheHillsOfWinter extends Quest
{
	// NPCs
	private static final int FILAUR = 30535;
	private static final int OBI = 32052;
	
	// Items
	private static final ItemHolder THIEF_KEY = new ItemHolder(1661, 10);
	private static final ItemHolder BANDAGE = new ItemHolder(1833, 20);
	private static final ItemHolder ENERGY_STONE = new ItemHolder(5589, 5);
	private static final int SUPPLYING_GOODS = 8098;
	
	// Reward
	private static final int SOULSHOT_D = 1463;
	
	// Misc
	private static final int MIN_LEVEL = 30;
	
	public Q00116_BeyondTheHillsOfWinter()
	{
		super(116);
		addStartNpc(FILAUR);
		addTalkId(FILAUR, OBI);
		registerQuestItems(SUPPLYING_GOODS);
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
			case "elder_filaur_q0116_0104.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "elder_filaur_q0116_0201.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					giveItems(player, SUPPLYING_GOODS, 1);
					htmltext = event;
				}
				break;
			}
			case "railman_obi_q0116_0301.html":
			{
				if (qs.isMemoState(2))
				{
					htmltext = event;
				}
				break;
			}
			case "MATERIAL":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, SUPPLYING_GOODS))
				{
					break;
				}
				
				if (qs.isMemoState(2))
				{
					rewardItems(player, SOULSHOT_D, 1740);
					addExpAndSp(player, 82792, 4981);
					qs.exitQuest(false, true);
					htmltext = "railman_obi_q0116_0302.html";
				}
				break;
			}
			case "ADENA":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, SUPPLYING_GOODS))
				{
					break;
				}
				
				if (qs.isMemoState(2))
				{
					giveAdena(player, 17387, true);
					addExpAndSp(player, 82792, 4981);
					qs.exitQuest(false, true);
					htmltext = "railman_obi_q0116_0302.html";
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
				if (npc.getId() == FILAUR)
				{
					htmltext = getAlreadyCompletedMsg(player);
				}
				break;
			}
			case State.CREATED:
			{
				if (npc.getId() == FILAUR)
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "elder_filaur_q0116_0101.htm" : "elder_filaur_q0116_0103.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case FILAUR:
					{
						if (qs.isMemoState(1))
						{
							htmltext = (hasAllItems(player, true, THIEF_KEY, BANDAGE, ENERGY_STONE)) ? "elder_filaur_q0116_0105.html" : "elder_filaur_q0116_0106.html";
						}
						else if (qs.isMemoState(2))
						{
							htmltext = "elder_filaur_q0116_0203.html";
						}
						break;
					}
					case OBI:
					{
						if (qs.isMemoState(2) && hasQuestItems(player, SUPPLYING_GOODS))
						{
							htmltext = "railman_obi_q0116_0201.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
