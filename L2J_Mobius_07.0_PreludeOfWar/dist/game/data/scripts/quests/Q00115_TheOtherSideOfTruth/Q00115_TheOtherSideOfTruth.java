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
package quests.Q00115_TheOtherSideOfTruth;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Other Side of Truth (115)
 * @author Adry_85, Mobius
 */
public class Q00115_TheOtherSideOfTruth extends Quest
{
	// NPCs
	private static final int MISA = 32018;
	private static final int RAFFORTY = 32020;
	private static final int ICE_SCULPTURE1 = 32021;
	private static final int KIER = 32022;
	private static final int ICE_SCULPTURE2 = 32077;
	private static final int ICE_SCULPTURE3 = 32078;
	private static final int ICE_SCULPTURE4 = 32079;
	
	// Items
	private static final int MISAS_LETTER = 8079;
	private static final int RAFFORTYS_LETTER = 8080;
	private static final int PIECE_OF_TABLET = 8081;
	private static final int REPORT_PIECE = 8082;
	
	// Misc
	private static final int MIN_LEVEL = 53;
	
	public Q00115_TheOtherSideOfTruth()
	{
		super(115);
		addStartNpc(RAFFORTY);
		addTalkId(RAFFORTY, MISA, KIER, ICE_SCULPTURE1, ICE_SCULPTURE2, ICE_SCULPTURE3, ICE_SCULPTURE4);
		registerQuestItems(MISAS_LETTER, RAFFORTYS_LETTER, PIECE_OF_TABLET, REPORT_PIECE);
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
			case "32020-02.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "32020-07.html":
			{
				if (qs.isCond(2))
				{
					takeItems(player, MISAS_LETTER, -1);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "32020-05.html":
			{
				if (qs.isCond(2))
				{
					takeItems(player, MISAS_LETTER, -1);
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "32020-10.html":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "32020-11.html":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "32020-12.html":
			{
				if (qs.isCond(3))
				{
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "32020-08.html":
			case "32020-09.html":
			case "32020-13.html":
			case "32020-14.html":
			{
				htmltext = event;
				break;
			}
			case "32020-15.html":
			{
				if (qs.isCond(4))
				{
					qs.setCond(5, true);
					playSound(player, QuestSound.AMBSOUND_WINGFLAP);
					htmltext = event;
				}
				break;
			}
			case "32020-23.html":
			{
				if (qs.isCond(9))
				{
					qs.setCond(10, true);
					htmltext = event;
				}
				break;
			}
			case "finish":
			{
				if (qs.isCond(10))
				{
					if (hasQuestItems(player, PIECE_OF_TABLET))
					{
						giveAdena(player, 193350, true);
						addExpAndSp(player, 956590, 229);
						qs.exitQuest(false, true);
						htmltext = "32020-25.html";
					}
					else
					{
						qs.setCond(11, true);
						htmltext = "32020-26.html";
						playSound(player, QuestSound.AMBSOUND_THUNDER);
					}
				}
				break;
			}
			case "finish2":
			{
				if (qs.isCond(10))
				{
					if (hasQuestItems(player, PIECE_OF_TABLET))
					{
						giveAdena(player, 193350, true);
						addExpAndSp(player, 956590, 229);
						qs.exitQuest(false, true);
						htmltext = "32020-27.html";
					}
					else
					{
						qs.setCond(11, true);
						htmltext = "32020-28.html";
						playSound(player, QuestSound.AMBSOUND_THUNDER);
					}
				}
				break;
			}
			case "32018-05.html":
			{
				if (qs.isCond(6) && hasQuestItems(player, RAFFORTYS_LETTER))
				{
					takeItems(player, RAFFORTYS_LETTER, -1);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "32022-02.html":
			{
				if (qs.isCond(8))
				{
					giveItems(player, REPORT_PIECE, 1);
					qs.setCond(9, true);
					htmltext = event;
				}
				break;
			}
			case "32021-02.html":
			{
				switch (npc.getId())
				{
					case ICE_SCULPTURE1:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 2) <= 1) && ((ex == 6) || (ex == 10) || (ex == 12)))
							{
								qs.set("ex", ex + 1);
								giveItems(player, PIECE_OF_TABLET, 1);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE2:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 4) <= 1) && ((ex == 5) || (ex == 9) || (ex == 12)))
							{
								qs.set("ex", ex + 2);
								giveItems(player, PIECE_OF_TABLET, 1);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE3:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 8) <= 3) && ((ex == 3) || (ex == 9) || (ex == 10)))
							{
								qs.set("ex", ex + 4);
								giveItems(player, PIECE_OF_TABLET, 1);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE4:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if ((ex <= 7) && ((ex == 3) || (ex == 5) || (ex == 6)))
							{
								qs.set("ex", ex + 8);
								giveItems(player, PIECE_OF_TABLET, 1);
								htmltext = event;
							}
						}
						break;
					}
				}
				break;
			}
			case "32021-03.html":
			{
				switch (npc.getId())
				{
					case ICE_SCULPTURE1:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 2) <= 1) && ((ex == 6) || (ex == 10) || (ex == 12)))
							{
								qs.set("ex", ex + 1);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE2:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 4) <= 1) && ((ex == 5) || (ex == 9) || (ex == 12)))
							{
								qs.set("ex", ex + 2);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE3:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if (((ex % 8) <= 3) && ((ex == 3) || (ex == 9) || (ex == 12)))
							{
								qs.set("ex", ex + 4);
								htmltext = event;
							}
						}
						break;
					}
					case ICE_SCULPTURE4:
					{
						if (qs.isCond(7))
						{
							final int ex = qs.getInt("ex");
							if ((ex <= 7) && ((ex == 3) || (ex == 5) || (ex == 6)))
							{
								qs.set("ex", ex + 8);
								htmltext = event;
							}
						}
						break;
					}
				}
				break;
			}
			case "32021-06.html":
			{
				switch (npc.getId())
				{
					case ICE_SCULPTURE1:
					{
						if (qs.isCond(7) && (qs.getInt("ex") == 14))
						{
							qs.setCond(8);
							htmltext = event;
						}
						break;
					}
					case ICE_SCULPTURE2:
					{
						if (qs.isCond(7) && (qs.getInt("ex") == 13))
						{
							qs.setCond(8);
							htmltext = event;
						}
						break;
					}
					case ICE_SCULPTURE3:
					{
						if (qs.isCond(7) && (qs.getInt("ex") == 11))
						{
							qs.setCond(8);
							htmltext = event;
						}
						break;
					}
					case ICE_SCULPTURE4:
					{
						if (qs.isCond(7) && (qs.getInt("ex") == 7))
						{
							qs.setCond(8);
							htmltext = event;
						}
						break;
					}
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
				if (npc.getId() == RAFFORTY)
				{
					htmltext = getAlreadyCompletedMsg(player);
				}
				break;
			}
			case State.CREATED:
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "32020-01.htm" : "32020-03.html";
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case RAFFORTY:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "32020-04.html";
								break;
							}
							case 2:
							{
								htmltext = !hasQuestItems(player, MISAS_LETTER) ? "32020-05.html" : "32020-06.html";
								break;
							}
							case 3:
							{
								htmltext = "32020-16.html";
								break;
							}
							case 4:
							{
								htmltext = "32020-17.html";
								break;
							}
							case 5:
							{
								giveItems(player, RAFFORTYS_LETTER, 1);
								qs.setCond(6, true);
								htmltext = "32020-18.html";
								break;
							}
							case 6:
							{
								if (hasQuestItems(player, RAFFORTYS_LETTER))
								{
									htmltext = "32020-19.html";
								}
								else
								{
									giveItems(player, RAFFORTYS_LETTER, 1);
									htmltext = "32020-20.html";
								}
								break;
							}
							case 7:
							case 8:
							{
								htmltext = "32020-21.html";
								break;
							}
							case 9:
							{
								if (hasQuestItems(player, REPORT_PIECE))
								{
									htmltext = "32020-22.html";
								}
								break;
							}
							case 10:
							{
								htmltext = "32020-24.html";
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, PIECE_OF_TABLET))
								{
									htmltext = "32020-29.html";
								}
								else
								{
									giveAdena(player, 193350, true);
									addExpAndSp(player, 956590, 229);
									qs.exitQuest(false, true);
									htmltext = "32020-30.html";
								}
								break;
							}
						}
						break;
					}
					case MISA:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								giveItems(player, MISAS_LETTER, 1);
								qs.setCond(2, true);
								htmltext = "32018-01.html";
								break;
							}
							case 2:
							{
								htmltext = "32018-02.html";
								break;
							}
							case 3:
							case 4:
							{
								htmltext = "32018-03.html";
								break;
							}
							case 5:
							{
								break;
							}
							case 6:
							{
								if (hasQuestItems(player, RAFFORTYS_LETTER))
								{
									htmltext = "32018-04.html";
								}
								break;
							}
							case 7:
							{
								htmltext = "32018-06.html";
								break;
							}
						}
						break;
					}
					case KIER:
					{
						switch (qs.getCond())
						{
							case 8:
							{
								htmltext = "32022-01.html";
								break;
							}
							case 9:
							{
								if (hasQuestItems(player, REPORT_PIECE))
								{
									htmltext = "32022-03.html";
								}
								else
								{
									giveItems(player, REPORT_PIECE, 1);
									htmltext = "32022-04.html";
								}
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, REPORT_PIECE))
								{
									htmltext = "32022-05.html";
								}
								break;
							}
						}
						break;
					}
					case ICE_SCULPTURE1:
					{
						switch (qs.getCond())
						{
							case 7:
							{
								final int ex = qs.getInt("ex");
								if ((ex % 2) <= 1)
								{
									if ((ex == 6) || (ex == 10) || (ex == 12))
									{
										htmltext = "32021-01.html";
									}
									else if (ex == 14)
									{
										htmltext = "32021-05.html";
									}
									else
									{
										qs.set("ex", ex + 1);
										htmltext = "32021-07.html";
									}
								}
								else
								{
									htmltext = "32021-04.html";
								}
								break;
							}
							case 8:
							{
								htmltext = "32021-08.html";
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, PIECE_OF_TABLET))
								{
									giveItems(player, PIECE_OF_TABLET, 1);
									htmltext = "32021-09.html";
								}
								else
								{
									htmltext = "32021-10.html";
								}
								break;
							}
						}
						break;
					}
					case ICE_SCULPTURE2:
					{
						switch (qs.getCond())
						{
							case 7:
							{
								final int ex = qs.getInt("ex");
								if ((ex % 4) <= 1)
								{
									if ((ex == 5) || (ex == 9) || (ex == 12))
									{
										htmltext = "32021-01.html";
									}
									else if (ex == 13)
									{
										htmltext = "32021-05.html";
									}
									else
									{
										qs.set("ex", ex + 2);
										htmltext = "32021-07.html";
									}
								}
								else
								{
									htmltext = "32021-04.html";
								}
								break;
							}
							case 8:
							{
								htmltext = "32021-08.html";
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, PIECE_OF_TABLET))
								{
									giveItems(player, PIECE_OF_TABLET, 1);
									htmltext = "32021-09.html";
								}
								else
								{
									htmltext = "32021-10.html";
								}
								break;
							}
						}
						break;
					}
					case ICE_SCULPTURE3:
					{
						switch (qs.getCond())
						{
							case 7:
							{
								final int ex = qs.getInt("ex");
								if ((ex % 8) <= 3)
								{
									if ((ex == 3) || (ex == 9) || (ex == 10))
									{
										htmltext = "32021-01.html";
									}
									else if (ex == 11)
									{
										htmltext = "32021-05.html";
									}
									else
									{
										qs.set("ex", ex + 4);
										htmltext = "32021-07.html";
									}
								}
								else
								{
									htmltext = "32021-04.html";
								}
								break;
							}
							case 8:
							{
								htmltext = "32021-08.html";
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, PIECE_OF_TABLET))
								{
									giveItems(player, PIECE_OF_TABLET, 1);
									htmltext = "32021-09.html";
								}
								else
								{
									htmltext = "32021-10.html";
								}
								break;
							}
						}
						break;
					}
					case ICE_SCULPTURE4:
					{
						switch (qs.getCond())
						{
							case 7:
							{
								final int ex = qs.getInt("ex");
								if (ex <= 7)
								{
									if ((ex == 3) || (ex == 5) || (ex == 6))
									{
										htmltext = "32021-01.html";
									}
									else if (ex == 7)
									{
										htmltext = "32021-05.html";
									}
									else
									{
										qs.set("ex", ex + 8);
										htmltext = "32021-07.html";
									}
								}
								else
								{
									htmltext = "32021-04.html";
								}
								break;
							}
							case 8:
							{
								htmltext = "32021-08.html";
								break;
							}
							case 11:
							{
								if (!hasQuestItems(player, PIECE_OF_TABLET))
								{
									giveItems(player, PIECE_OF_TABLET, 1);
									htmltext = "32021-09.html";
								}
								else
								{
									htmltext = "32021-10.html";
								}
								break;
							}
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
