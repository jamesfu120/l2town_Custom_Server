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
package quests.Q00113_StatusOfTheBeaconTower;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Status of the Beacon Tower (113)
 * @author malyelfik, Mobius
 */
public class Q00113_StatusOfTheBeaconTower extends Quest
{
	// NPCs
	private static final int MOIRA = 31979;
	private static final int TORRANT = 32016;
	
	// Items
	private static final int FLAME_BOX = 14860;
	private static final int FIRE_BOX = 8086;
	
	public Q00113_StatusOfTheBeaconTower()
	{
		super(113, "Status of the Beacon Tower");
		addStartNpc(MOIRA);
		addTalkId(MOIRA, TORRANT);
		registerQuestItems(FIRE_BOX, FLAME_BOX);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "seer_moirase_q0113_0104.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, FLAME_BOX, 1);
				break;
			}
			case "torant_q0113_0201.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				if (hasQuestItems(player, FIRE_BOX))
				{
					giveAdena(player, 21578, true);
					addExpAndSp(player, 76665, 5333);
				}
				else
				{
					giveAdena(player, 154800, true);
					addExpAndSp(player, 619300, 44200);
				}
				
				qs.exitQuest(false, true);
				break;
			}
			default:
			{
				htmltext = null;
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
		switch (npc.getId())
		{
			case MOIRA:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= 80) ? "seer_moirase_q0113_0101.htm" : "seer_moirase_q0113_0103.htm";
						break;
					}
					case State.STARTED:
					{
						htmltext = "seer_moirase_q0113_0105.html";
						break;
					}
					case State.COMPLETED:
					{
						htmltext = getAlreadyCompletedMsg(player);
						break;
					}
				}
				break;
			}
			case TORRANT:
			{
				if (qs.isStarted())
				{
					htmltext = "torant_q0113_0101.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
