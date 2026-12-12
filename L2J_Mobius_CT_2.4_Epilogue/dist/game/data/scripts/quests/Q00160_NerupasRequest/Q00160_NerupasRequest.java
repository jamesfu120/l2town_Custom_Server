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
package quests.Q00160_NerupasRequest;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Nerupa's Request (160)
 * @author ivantotov, Mobius
 */
public class Q00160_NerupasRequest extends Quest
{
	// NPCs
	private static final int NERUPA = 30370;
	private static final int UNOREN = 30147;
	private static final int CREAMEES = 30149;
	private static final int JULIA = 30152;
	
	// Items
	private static final int SILVERY_SPIDERSILK = 1026;
	private static final int UNOS_RECEIPT = 1027;
	private static final int CELS_TICKET = 1028;
	private static final int NIGHTSHADE_LEAF = 1029;
	
	// Reward
	private static final int LESSER_HEALING_POTION = 1060;
	
	// Misc
	private static final int MIN_LEVEL = 3;
	
	public Q00160_NerupasRequest()
	{
		super(160, "Nerupa's Request");
		addStartNpc(NERUPA);
		addTalkId(NERUPA, UNOREN, CREAMEES, JULIA);
		registerQuestItems(SILVERY_SPIDERSILK, UNOS_RECEIPT, CELS_TICKET, NIGHTSHADE_LEAF);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && event.equals("nerupa_q0311_04.htm"))
		{
			qs.startQuest();
			if (!hasQuestItems(player, SILVERY_SPIDERSILK))
			{
				giveItems(player, SILVERY_SPIDERSILK, 1);
			}
			
			return event;
		}
		
		return null;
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
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			case State.CREATED:
			{
				if (npc.getId() != NERUPA)
				{
					break;
				}
				
				if (player.getRace() != Race.ELF)
				{
					htmltext = "nerupa_q0311_00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "nerupa_q0311_02.htm";
				}
				else
				{
					htmltext = "nerupa_q0311_03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case NERUPA:
					{
						if (hasAtLeastOneQuestItem(player, SILVERY_SPIDERSILK, UNOS_RECEIPT, CELS_TICKET))
						{
							htmltext = "nerupa_q0311_05.html";
						}
						else if (hasQuestItems(player, NIGHTSHADE_LEAF))
						{
							giveItems(player, LESSER_HEALING_POTION, 5);
							addExpAndSp(player, 1000, 0);
							qs.exitQuest(false, true);
							htmltext = "nerupa_q0311_06.html";
						}
						break;
					}
					case UNOREN:
					{
						if (hasQuestItems(player, SILVERY_SPIDERSILK))
						{
							takeItems(player, SILVERY_SPIDERSILK, -1);
							if (!hasQuestItems(player, UNOS_RECEIPT))
							{
								giveItems(player, UNOS_RECEIPT, 1);
							}
							
							qs.setCond(2, true);
							htmltext = "uno_q0311_01.html";
						}
						else if (hasQuestItems(player, UNOS_RECEIPT))
						{
							htmltext = "uno_q0311_02.html";
						}
						else if (hasQuestItems(player, NIGHTSHADE_LEAF))
						{
							htmltext = "uno_q0311_03.html";
						}
						break;
					}
					case CREAMEES:
					{
						if (hasQuestItems(player, UNOS_RECEIPT))
						{
							takeItems(player, UNOS_RECEIPT, -1);
							if (!hasQuestItems(player, CELS_TICKET))
							{
								giveItems(player, CELS_TICKET, 1);
							}
							
							qs.setCond(3, true);
							htmltext = "cel_q0311_01.html";
						}
						else if (hasQuestItems(player, CELS_TICKET))
						{
							htmltext = "cel_q0311_02.html";
						}
						else if (hasQuestItems(player, NIGHTSHADE_LEAF))
						{
							htmltext = "cel_q0311_03.html";
						}
						break;
					}
					case JULIA:
					{
						if (hasQuestItems(player, CELS_TICKET))
						{
							takeItems(player, CELS_TICKET, -1);
							if (!hasQuestItems(player, NIGHTSHADE_LEAF))
							{
								giveItems(player, NIGHTSHADE_LEAF, 1);
							}
							
							qs.setCond(4, true);
							htmltext = "jud_q0311_01.html";
						}
						else if (hasQuestItems(player, NIGHTSHADE_LEAF))
						{
							htmltext = "jud_q0311_02.html";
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
