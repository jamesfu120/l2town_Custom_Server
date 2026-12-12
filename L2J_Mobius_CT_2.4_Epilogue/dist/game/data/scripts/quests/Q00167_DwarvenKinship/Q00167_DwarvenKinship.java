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
package quests.Q00167_DwarvenKinship;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Dwarven Kinship (167)
 * @author xban1x, Mobius
 */
public class Q00167_DwarvenKinship extends Quest
{
	// NPCs
	private static final int NORMAN = 30210;
	private static final int HAPROCK = 30255;
	private static final int CARLON = 30350;
	
	// Items
	private static final int CARLONS_LETTER = 1076;
	private static final int NORMANS_LETTER = 1106;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00167_DwarvenKinship()
	{
		super(167, "Dwarven Kinship");
		addStartNpc(CARLON);
		addTalkId(CARLON, NORMAN, HAPROCK);
		registerQuestItems(CARLONS_LETTER, NORMANS_LETTER);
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
			case "warehouse_keeper_norman_q0323_02.html":
			{
				if (qs.isCond(2) && hasQuestItems(player, NORMANS_LETTER))
				{
					giveAdena(player, 20000, true);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "harprock_q0323_02.html":
			{
				htmltext = event;
				break;
			}
			case "harprock_q0323_03.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, CARLONS_LETTER))
				{
					takeItems(player, CARLONS_LETTER, -1);
					giveItems(player, NORMANS_LETTER, 1);
					giveAdena(player, 2000, true);
					qs.setCond(2);
					htmltext = event;
				}
				break;
			}
			case "harprock_q0323_04.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, CARLONS_LETTER))
				{
					giveAdena(player, 15000, true);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "calculain_q0323_04.htm":
			{
				qs.startQuest();
				giveItems(player, CARLONS_LETTER, 1);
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
		switch (npc.getId())
		{
			case CARLON:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "calculain_q0323_03.htm" : "calculain_q0323_02.htm";
						break;
					}
					case State.STARTED:
					{
						if (qs.isCond(1) && hasQuestItems(player, CARLONS_LETTER))
						{
							htmltext = "calculain_q0323_05.html";
						}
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
			case HAPROCK:
			{
				if (qs.isCond(1) && hasQuestItems(player, CARLONS_LETTER))
				{
					htmltext = "harprock_q0323_01.html";
				}
				else if (qs.isCond(2) && hasQuestItems(player, NORMANS_LETTER))
				{
					htmltext = "harprock_q0323_05.html";
				}
				break;
			}
			case NORMAN:
			{
				if (qs.isCond(2) && hasQuestItems(player, NORMANS_LETTER))
				{
					htmltext = "warehouse_keeper_norman_q0323_01.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
