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
package quests.Q00451_LuciensAltar;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Lucien's Altar (451)
 * @author malyelfik, Mobius
 */
public class Q00451_LuciensAltar extends Quest
{
	// NPCs
	private static final int DAICHIR = 30537;
	private static final int[] ALTARS =
	{
		32706,
		32707,
		32708,
		32709,
		32710
	};
	
	// Items
	private static final int REPLENISHED_BEAD = 14877;
	private static final int DISCHARGED_BEAD = 14878;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	public Q00451_LuciensAltar()
	{
		super(451);
		addStartNpc(DAICHIR);
		addTalkId(ALTARS);
		addTalkId(DAICHIR);
		registerQuestItems(REPLENISHED_BEAD, DISCHARGED_BEAD);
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
		if (event.equals("daichir_priest_of_earth_q0451_04.htm"))
		{
			htmltext = event;
		}
		else if (event.equals("daichir_priest_of_earth_q0451_07.htm") && qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
			giveItems(player, REPLENISHED_BEAD, 5);
			htmltext = event;
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		final int npcId = npc.getId();
		if (npcId == DAICHIR)
		{
			switch (qs.getState())
			{
				case State.COMPLETED:
				{
					if (!qs.isNowAvailable())
					{
						htmltext = "daichir_priest_of_earth_q0451_03.html";
						break;
					}
					
					qs.setState(State.CREATED);
					// fallthrou
				}
				case State.CREATED:
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "daichir_priest_of_earth_q0451_01.htm" : "daichir_priest_of_earth_q0451_02.htm";
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						if (qs.isSet("32706") || qs.isSet("32707") || qs.isSet("32708") || qs.isSet("32709") || qs.isSet("32710"))
						{
							htmltext = "daichir_priest_of_earth_q0451_11.html";
						}
						else
						{
							htmltext = "daichir_priest_of_earth_q0451_10.html";
						}
					}
					else
					{
						addExpAndSp(player, 13773960, 3305);
						giveAdena(player, 742800, true);
						qs.exitQuest(QuestFinishType.DAILY, true);
						htmltext = "daichir_priest_of_earth_q0451_12.html";
					}
					break;
				}
			}
		}
		else if (qs.isCond(1) && hasQuestItems(player, REPLENISHED_BEAD))
		{
			if (qs.getInt(String.valueOf(npcId)) == 0)
			{
				qs.set(String.valueOf(npcId), "1");
				takeItems(player, REPLENISHED_BEAD, 1);
				giveItems(player, DISCHARGED_BEAD, 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				if (getQuestItemsCount(player, DISCHARGED_BEAD) >= 5)
				{
					qs.setCond(2, true);
				}
				
				htmltext = "altar_of_lucien_q0451_01.html";
			}
			else
			{
				htmltext = "altar_of_lucien_q0451_02.html";
			}
		}
		
		return htmltext;
	}
}
