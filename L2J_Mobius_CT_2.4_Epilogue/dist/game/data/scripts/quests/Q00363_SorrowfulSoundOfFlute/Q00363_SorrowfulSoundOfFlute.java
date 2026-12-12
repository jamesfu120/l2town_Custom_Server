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
package quests.Q00363_SorrowfulSoundOfFlute;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Sorrowful Sound of Flute (363)
 * @author Adry_85, Mobius
 */
public class Q00363_SorrowfulSoundOfFlute extends Quest
{
	// NPCs
	private static final int ALDO = 30057;
	private static final int HOLVAS = 30058;
	private static final int POITAN = 30458;
	private static final int RANSPO = 30594;
	private static final int OPIX = 30595;
	private static final int NANARIN = 30956;
	private static final int BARBADO = 30959;
	
	// Items
	private static final int EVENT_CLOTHES = 4318;
	private static final int NANARINS_FLUTE = 4319;
	private static final int SABRINS_BLACK_BEER = 4320;
	private static final int THEME_OF_SOLITUDE = 4420;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00363_SorrowfulSoundOfFlute()
	{
		super(363, "Sorrowful Sound of Flute");
		addStartNpc(NANARIN);
		addTalkId(NANARIN, POITAN, RANSPO, ALDO, HOLVAS, OPIX, BARBADO);
		registerQuestItems(EVENT_CLOTHES, NANARINS_FLUTE, SABRINS_BLACK_BEER);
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
			case "START":
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					qs.startQuest();
					qs.setMemoState(2);
					htmltext = "nanarin_q0363_02.htm";
				}
				else
				{
					htmltext = "nanarin_q0363_03.htm";
				}
				break;
			}
			case "nanarin_q0363_05.html":
			{
				giveItems(player, EVENT_CLOTHES, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "nanarin_q0363_06.html":
			{
				giveItems(player, NANARINS_FLUTE, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "nanarin_q0363_07.html":
			{
				giveItems(player, SABRINS_BLACK_BEER, 1);
				qs.setMemoState(4);
				qs.setCond(3, true);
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
				if (npc.getId() == NANARIN)
				{
					htmltext = "nanarin_q0363_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case NANARIN:
					{
						switch (qs.getMemoState())
						{
							case 2:
							{
								htmltext = "nanarin_q0363_04.html";
								break;
							}
							case 4:
							{
								htmltext = "nanarin_q0363_08.html";
								break;
							}
							case 5:
							{
								rewardItems(player, THEME_OF_SOLITUDE, 1);
								qs.exitQuest(true, true);
								htmltext = "nanarin_q0363_09.html";
								break;
							}
							case 6:
							{
								qs.exitQuest(true, false);
								playSound(player, QuestSound.ITEMSOUND_QUEST_GIVEUP);
								htmltext = "nanarin_q0363_10.html";
								break;
							}
						}
						break;
					}
					case POITAN:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 100) < 10))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 11);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "poitan_q0363_01.html";
									break;
								}
								case 1:
								{
									htmltext = "poitan_q0363_02.html";
									break;
								}
								case 2:
								{
									htmltext = "poitan_q0363_03.html";
									break;
								}
							}
							
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 100) >= 10))
						{
							htmltext = "poitan_q0363_04.html";
						}
						break;
					}
					case RANSPO:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 10000) < 1000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 1001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "ranspo_q0363_01.html";
									break;
								}
								case 1:
								{
									htmltext = "ranspo_q0363_02.html";
									break;
								}
								case 2:
								{
									htmltext = "ranspo_q0363_03.html";
									break;
								}
							}
							
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 10000) >= 1000))
						{
							htmltext = "ranspo_q0363_04.html";
						}
						break;
					}
					case ALDO:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 100000) < 10000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 10001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "aldo_q0363_01.html";
									break;
								}
								case 1:
								{
									htmltext = "aldo_q0363_02.html";
									break;
								}
								case 2:
								{
									htmltext = "aldo_q0363_03.html";
									break;
								}
							}
							
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 100000) >= 10000))
						{
							htmltext = "aldo_q0363_04.html";
						}
						break;
					}
					case HOLVAS:
					{
						if (qs.isMemoState(2) && ((qs.getInt("ex") % 1000) < 100))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 101);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "holvas_q0363_01.html";
									break;
								}
								case 1:
								{
									htmltext = "holvas_q0363_02.html";
									break;
								}
								case 2:
								{
									htmltext = "holvas_q0363_03.html";
									break;
								}
							}
							
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && ((qs.getInt("ex") % 1000) >= 100))
						{
							htmltext = "holvas_q0363_04.html";
						}
						break;
					}
					case OPIX:
					{
						if (qs.isMemoState(2) && (qs.getInt("ex") < 100000))
						{
							final int ex = qs.getInt("ex");
							qs.set("ex", ex + 100001);
							switch (getRandom(3))
							{
								case 0:
								{
									htmltext = "head_blacksmith_opix_q0363_01.html";
									break;
								}
								case 1:
								{
									htmltext = "head_blacksmith_opix_q0363_02.html";
									break;
								}
								case 2:
								{
									htmltext = "head_blacksmith_opix_q0363_03.html";
									break;
								}
							}
							
							qs.setCond(2, true);
						}
						else if ((qs.getMemoState() >= 2) && (qs.getInt("ex") >= 100000))
						{
							htmltext = "head_blacksmith_opix_q0363_04.html";
						}
						break;
					}
					case BARBADO:
					{
						if (qs.isMemoState(4))
						{
							final int ex = (qs.getInt("ex") % 10) * 20;
							if (getRandom(100) < ex)
							{
								if (hasQuestItems(player, EVENT_CLOTHES))
								{
									takeItems(player, EVENT_CLOTHES, -1);
								}
								else if (hasQuestItems(player, NANARINS_FLUTE))
								{
									takeItems(player, NANARINS_FLUTE, -1);
								}
								else if (hasQuestItems(player, SABRINS_BLACK_BEER))
								{
									takeItems(player, SABRINS_BLACK_BEER, -1);
								}
								
								qs.setMemoState(5);
								qs.setCond(4, true);
								htmltext = "barbado_q0363_01.html";
							}
							else
							{
								qs.setMemoState(6);
								qs.setCond(4, true);
								htmltext = "barbado_q0363_02.html";
							}
						}
						else if (qs.getMemoState() >= 5)
						{
							htmltext = "barbado_q0363_03.html";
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
