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
package quests.Q10886_SaviorsPathSearchTheRefinery;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10885_SaviorsPathDiscovery.Q10885_SaviorsPathDiscovery;

/**
 * Savior's Path - Search the Refinery (10886)
 * @author Altur
 */
public class Q10886_SaviorsPathSearchTheRefinery extends Quest
{
	// NPCs
	private static final int LEONA = 34425;
	private static final int DEVIANNE = 34427;
	
	// Monsters
	private static final int ATELIA_YUYURINA = 24159;
	private static final int ATELIA_POPOBENA = 24160;
	
	// Item
	private static final int TOKEN_OF_ETINA = 48546;
	
	// Misc
	private static final int MIN_LEVEL = 103;
	private static final int TOKEN_COUNT = 20;
	private static final double TOKEN_CHANCE = 0.8;
	
	public Q10886_SaviorsPathSearchTheRefinery()
	{
		super(10886);
		addStartNpc(LEONA);
		addTalkId(LEONA, DEVIANNE);
		addKillId(ATELIA_YUYURINA, ATELIA_POPOBENA);
		registerQuestItems(TOKEN_OF_ETINA);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10886_02.htm");
		addCondCompletedQuest(Q10885_SaviorsPathDiscovery.class.getSimpleName(), "at_liona_onehand_q10886_02.htm");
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
			case "at_liona_onehand_q10886_03.htm":
			case "at_liona_onehand_q10886_04.htm":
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
				htmltext = "at_liona_onehand_q10886_05.htm";
				break;
			}
			case "at_devianne_q10886_02.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "at_liona_onehand_q10886_09.htm":
			{
				if (!qs.isCond(3) || (getQuestItemsCount(player, TOKEN_OF_ETINA) < TOKEN_COUNT) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 27191624760L, 27191610);
				giveAdena(player, 3077301, true);
				qs.exitQuest(false, true);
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
				if (npc.getId() == LEONA)
				{
					htmltext = "at_liona_onehand_q10886_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case LEONA:
					{
						if (qs.isCond(1))
						{
							htmltext = "at_liona_onehand_q10886_06.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "at_liona_onehand_q10886_07.htm";
						}
						else if (qs.isCond(3) && (getQuestItemsCount(player, TOKEN_OF_ETINA) >= TOKEN_COUNT))
						{
							htmltext = "at_liona_onehand_q10886_08.htm";
						}
						break;
					}
					case DEVIANNE:
					{
						if (qs.isCond(1))
						{
							htmltext = "at_devianne_q10886_01.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "at_devianne_q10886_03.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "at_devianne_q10886_04.htm";
						}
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
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(2) && giveItemRandomly(killer, npc, TOKEN_OF_ETINA, 1, TOKEN_COUNT, TOKEN_CHANCE, true))
		{
			qs.setCond(3, true);
		}
	}
}
