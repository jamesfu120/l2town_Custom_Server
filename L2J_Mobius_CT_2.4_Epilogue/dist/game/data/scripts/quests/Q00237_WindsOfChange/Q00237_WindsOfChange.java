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
package quests.Q00237_WindsOfChange;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00238_SuccessFailureOfBusiness.Q00238_SuccessFailureOfBusiness;
import quests.Q00239_WontYouJoinUs.Q00239_WontYouJoinUs;

/**
 * Winds of Change (237)
 * @author Joxit, Mobius
 */
public class Q00237_WindsOfChange extends Quest
{
	// NPCs
	private static final int FLAUEN = 30899;
	private static final int IASON = 30969;
	private static final int ROMAN = 30897;
	private static final int MORELYN = 30925;
	private static final int HELVETICA = 32641;
	private static final int ATHENIA = 32643;
	
	// Items
	private static final int FLAUENS_LETTER = 14862;
	private static final int DOSKOZER_LETTER = 14863;
	private static final int ATHENIA_LETTER = 14864;
	private static final int VICINITY_OF_FOS = 14865;
	private static final int SUPPORT_CERTIFICATE = 14866;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00237_WindsOfChange()
	{
		super(237, "Winds of Change");
		addStartNpc(FLAUEN);
		addTalkId(FLAUEN, IASON, ROMAN, MORELYN, HELVETICA, ATHENIA);
		registerQuestItems(FLAUENS_LETTER, DOSKOZER_LETTER, ATHENIA_LETTER);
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
			case "gatekeeper_flauen_q0237_04.htm":// FLAUEN
			case "gatekeeper_flauen_q0237_05.htm":
			case "gatekeeper_flauen_q0237_06.htm":
			case "gatekeeper_flauen_q0237_07.htm":
			case "iason_haine_q0237_03.html":// IASON
			case "iason_haine_q0237_05.html":
			case "iason_haine_q0237_06.html":
			case "iason_haine_q0237_07.html":
			case "iason_haine_q0237_11.html":
			case "iason_haine_q0237_12.html":
			case "iason_haine_q0237_13.html":
			case "iason_haine_q0237_14.html":
			case "head_blacksmith_roman_q0237_02.html":// ROMAN
			case "highpriestess_morelyn_q0237_02.html":// MORELYN
			{
				htmltext = event;
				break;
			}
			case "gatekeeper_flauen_q0237_08.html":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					giveItems(player, FLAUENS_LETTER, 1);
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0237_02.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, FLAUENS_LETTER))
				{
					takeItems(player, FLAUENS_LETTER, -1);
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0237_08.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "head_blacksmith_roman_q0237_03.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "highpriestess_morelyn_q0237_03.html":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0237_15.html":
			{
				if (qs.isCond(4))
				{
					giveItems(player, DOSKOZER_LETTER, 1);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0237_16.html":
			{
				if (qs.isCond(4))
				{
					giveItems(player, ATHENIA_LETTER, 1);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "gakka_q0237_02.html":
			{
				if (qs.isCond(5) && hasQuestItems(player, DOSKOZER_LETTER))
				{
					giveAdena(player, 213876, true);
					giveItems(player, VICINITY_OF_FOS, 1);
					addExpAndSp(player, 892773, 60012);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "minehr_q0237_02.html":
			{
				if (qs.isCond(6) && hasQuestItems(player, ATHENIA_LETTER))
				{
					giveAdena(player, 213876, true);
					giveItems(player, SUPPORT_CERTIFICATE, 1);
					addExpAndSp(player, 892773, 60012);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		String htmltext = getNoQuestMsg(talker);
		
		switch (npc.getId())
		{
			case FLAUEN:
			{
				switch (qs.getState())
				{
					case State.COMPLETED:
					{
						htmltext = "gatekeeper_flauen_q0237_02.html";
						break;
					}
					case State.CREATED:
					{
						htmltext = (talker.getLevel() >= MIN_LEVEL) ? "gatekeeper_flauen_q0237_01.htm" : "gatekeeper_flauen_q0237_03.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							case 4:
							{
								htmltext = "gatekeeper_flauen_q0237_09.html";
								break;
							}
							case 2:
							{
								htmltext = "gatekeeper_flauen_q0237_10.html";
								break;
							}
							case 3:
							{
								htmltext = "gatekeeper_flauen_q0237_11.html";
								break;
							}
							case 5:
							case 6:
							{
								htmltext = "gatekeeper_flauen_q0237_12.html";
								break;
							}
						}
						break;
					}
				}
				break;
			}
			case IASON:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "iason_haine_q0237_01.html";
						break;
					}
					case 2:
					{
						htmltext = "iason_haine_q0237_09.html";
						break;
					}
					case 4:
					{
						htmltext = "iason_haine_q0237_10.html";
						break;
					}
					case 5:
					case 6:
					{
						htmltext = "iason_haine_q0237_17.html";
						break;
					}
				}
				break;
			}
			case ROMAN:
			{
				final int romanCond = qs.getCond();
				if (romanCond == 2)
				{
					htmltext = "head_blacksmith_roman_q0237_01.html";
				}
				else if (romanCond > 2)
				{
					htmltext = "head_blacksmith_roman_q0237_04.html";
				}
				break;
			}
			case MORELYN:
			{
				final int morelynCond = qs.getCond();
				if (morelynCond == 3)
				{
					htmltext = "highpriestess_morelyn_q0237_01.html";
				}
				else if (morelynCond > 3)
				{
					htmltext = "highpriestess_morelyn_q0237_04.html";
				}
				break;
			}
			case HELVETICA:
			{
				if (qs.isCompleted())
				{
					final QuestState q238 = talker.getQuestState(Q00238_SuccessFailureOfBusiness.class.getSimpleName());
					htmltext = (hasQuestItems(talker, VICINITY_OF_FOS) || ((q238 != null) && q238.isCompleted())) ? "gakka_q0237_05.html" : "gakka_q0237_06.html";
				}
				else if (qs.isCond(5))
				{
					htmltext = "gakka_q0237_01.html";
				}
				else if (qs.isCond(6))
				{
					htmltext = "gakka_q0237_04.html";
				}
				break;
			}
			case ATHENIA:
			{
				if (qs.isCompleted())
				{
					final QuestState q239 = talker.getQuestState(Q00239_WontYouJoinUs.class.getSimpleName());
					htmltext = (hasQuestItems(talker, SUPPORT_CERTIFICATE) || ((q239 != null) && q239.isCompleted())) ? "minehr_q0237_05.html" : "minehr_q0237_06.html";
				}
				else if (qs.isCond(5))
				{
					htmltext = "minehr_q0237_04.html";
				}
				else if (qs.isCond(6))
				{
					htmltext = "minehr_q0237_01.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
