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
package quests.Q00746_TheReasonOneCannotWait;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Reason One Cannot Wait (746)
 * @author Altur
 */
public class Q00746_TheReasonOneCannotWait extends Quest
{
	// NPCs
	private static final int MOUEN = 30196;
	private static final int ANDY = 33845;
	private static final int PATERSON = 33864;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20555, // Giant Fungus
		20558, // Rotting tree
		23305, // Corroded Skeleton
		23306, // Rotten Corpse
		23307, // Corpse Spider
		23308, // Explosive Spider
		23309, // Corpse Looter Stakato
		23310, // Lesser Laikel
	};
	
	// Item
	private static final int SPORE_POCKET = 47050;
	
	// Misc
	private static final int MIN_LEVEL = 52;
	private static final int MAX_LEVEL = 57;
	private static final int SPORE_POCKET_COUNT = 200;
	
	public Q00746_TheReasonOneCannotWait()
	{
		super(746);
		addStartNpc(MOUEN);
		addTalkId(MOUEN, ANDY, PATERSON);
		addKillId(MONSTERS);
		registerQuestItems(SPORE_POCKET);
		addCondIsSubClassActive("mouen_q0746_03.htm");
		addCondMinLevel(MIN_LEVEL, "mouen_q0746_02.htm");
		addCondMaxLevel(MAX_LEVEL, "mouen_q0746_02.htm");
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
			case "mouen_q0746_04.htm":
			case "mouen_q0746_05.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "mouen_q0746_06.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "spore_ranger_andy_q0746_02.htm":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "spore_ranger_andy_q0746_03.htm":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "petterzan_q0746_03.htm":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				takeItems(player, SPORE_POCKET, SPORE_POCKET_COUNT);
				addExpAndSp(player, 32123859, 2132);
				qs.exitQuest(false, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(2) || !player.isSubClassActive())
		{
			return;
		}
		
		giveItemRandomly(player, npc, SPORE_POCKET, 1, SPORE_POCKET_COUNT, 1.0, true);
		if (getQuestItemsCount(player, SPORE_POCKET) >= SPORE_POCKET_COUNT)
		{
			qs.setCond(3, true);
		}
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
				if (npc.getId() == MOUEN)
				{
					htmltext = "mouen_q0746_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case MOUEN:
					{
						if (qs.isCond(1))
						{
							htmltext = "mouen_q0746_07.htm";
						}
						break;
					}
					case ANDY:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "spore_ranger_andy_q0746_01.htm";
								break;
							}
							case 2:
							{
								htmltext = "spore_ranger_andy_q0746_04.htm";
								break;
							}
							case 3:
							{
								htmltext = "spore_ranger_andy_q0746_05.htm";
								break;
							}
						}
						break;
					}
					case PATERSON:
					{
						htmltext = qs.isCond(3) ? "petterzan_q0746_02.htm" : "petterzan_q0746_01.htm";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
}
