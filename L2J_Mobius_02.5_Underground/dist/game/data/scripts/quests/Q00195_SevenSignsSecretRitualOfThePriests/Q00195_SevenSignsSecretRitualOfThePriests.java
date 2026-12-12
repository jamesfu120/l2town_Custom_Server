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
package quests.Q00195_SevenSignsSecretRitualOfThePriests;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

import quests.Q00194_SevenSignsMammonsContract.Q00194_SevenSignsMammonsContract;

/**
 * Seven Signs, Secret Ritual of the Priests (195)
 * @author Adry_85, Mobius
 */
public class Q00195_SevenSignsSecretRitualOfThePriests extends Quest
{
	// NPCs
	private static final int RAYMOND = 30289;
	private static final int IASON_HEINE = 30969;
	private static final int CLAUDIA_ATHEBALDT = 31001;
	private static final int LIGHT_OF_DAWN = 32575;
	private static final int JOHN = 32576;
	private static final int PASSWORD_ENTRY_DEVICE = 32577;
	private static final int IDENTITY_CONFIRM_DEVICE = 32578;
	private static final int DARKNESS_OF_DAWN = 32579;
	private static final int SHELF = 32580;
	
	// Items
	private static final int IDENTITY_CARD = 13822;
	private static final int SHUNAIMANS_CONTRACT = 13823;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	
	// Skills
	// private static final SkillHolder TRANSFORM_DISPEL = new SkillHolder(6200, 1);
	private static final SkillHolder TRANSFORMATION = new SkillHolder(6204, 1);
	
	public Q00195_SevenSignsSecretRitualOfThePriests()
	{
		super(195);
		addFirstTalkId(IDENTITY_CONFIRM_DEVICE, PASSWORD_ENTRY_DEVICE, DARKNESS_OF_DAWN, SHELF);
		addStartNpc(CLAUDIA_ATHEBALDT);
		addTalkId(CLAUDIA_ATHEBALDT, JOHN, RAYMOND, IASON_HEINE, LIGHT_OF_DAWN, DARKNESS_OF_DAWN, IDENTITY_CONFIRM_DEVICE, PASSWORD_ENTRY_DEVICE, SHELF);
		registerQuestItems(IDENTITY_CARD, SHUNAIMANS_CONTRACT);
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
			case "claudia_a_q0195_04.html":
			case "claudia_a_q0195_05.html":
			case "claudia_a_q0195_06.html":
			case "bookshelf2_dawn_q0195_02a.html":
			{
				htmltext = event;
				break;
			}
			case "claudia_a_q0195_07.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "master_guard_john_q0195_02.html":
			{
				if (qs.isCond(1))
				{
					giveItems(player, IDENTITY_CARD, 1);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q0195_02.html":
			case "bishop_raimund_q0195_03.html":
			case "bishop_raimund_q0195_05.html":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q0195_04.html":
			{
				if (qs.isCond(2))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION.getSkill());
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q0195_10.html":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q0195_11.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, IDENTITY_CARD) && hasQuestItems(player, SHUNAIMANS_CONTRACT))
				{
					takeItems(player, IDENTITY_CARD, -1);
					qs.setCond(4, true);
					htmltext = event;
					if (player.getTransformationId() == 113)
					{
						// player.doCast(TRANSFORM_DISPEL.getSkill());
						player.stopAllEffects();
					}
				}
				break;
			}
			case "bishop_raimund_q0195_07.html":
			{
				if (qs.isCond(3))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION.getSkill());
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q0195_08.html":
			{
				if (qs.isCond(3))
				{
					// player.doCast(TRANSFORM_DISPEL.getSkill());
					player.stopAllEffects();
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0195_02.html":
			{
				if (qs.isCond(4) && hasQuestItems(player, SHUNAIMANS_CONTRACT))
				{
					htmltext = event;
				}
				break;
			}
			case "reward":
			{
				if (qs.isCond(4) && hasQuestItems(player, SHUNAIMANS_CONTRACT))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, 52518015, 5817677);
						qs.exitQuest(false, true);
						htmltext = "iason_haine_q0195_03.html";
					}
					else
					{
						htmltext = "level_check.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		switch (npc.getId())
		{
			case IDENTITY_CONFIRM_DEVICE:
			{
				htmltext = "identification_device_q0195_01.html";
				break;
			}
			case PASSWORD_ENTRY_DEVICE:
			{
				htmltext = "code_input_device_q0195_01.html";
				break;
			}
			case DARKNESS_OF_DAWN:
			{
				htmltext = "darkness_of_dawn_q0195_01.html";
				break;
			}
			case SHELF:
			{
				htmltext = "bookshelf4_dawn_q0195_01.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		QuestState qs = getQuestState(player, true);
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
				if (npc.getId() == CLAUDIA_ATHEBALDT)
				{
					qs = player.getQuestState(Q00194_SevenSignsMammonsContract.class.getSimpleName());
					htmltext = ((player.getLevel() >= MIN_LEVEL) && (qs != null) && qs.isCompleted()) ? "claudia_a_q0195_01.htm" : "claudia_a_q0195_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case CLAUDIA_ATHEBALDT:
					{
						if (qs.isCond(1))
						{
							htmltext = "claudia_a_q0195_08.html";
						}
						break;
					}
					case JOHN:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "master_guard_john_q0195_01.html";
								break;
							}
							case 2:
							{
								htmltext = "master_guard_john_q0195_03.html";
								break;
							}
						}
						break;
					}
					case RAYMOND:
					{
						switch (qs.getCond())
						{
							case 2:
							{
								if (hasQuestItems(player, IDENTITY_CARD) && (player.getTransformationId() != 113))
								{
									htmltext = "bishop_raimund_q0195_01.html";
								}
								break;
							}
							case 3:
							{
								if (hasQuestItems(player, IDENTITY_CARD))
								{
									htmltext = hasQuestItems(player, SHUNAIMANS_CONTRACT) ? "bishop_raimund_q0195_09.html" : "bishop_raimund_q0195_06.html";
								}
								break;
							}
							case 4:
							{
								htmltext = "bishop_raimund_q0195_12.html";
								break;
							}
						}
						break;
					}
					case LIGHT_OF_DAWN:
					{
						if (qs.isCond(3) && hasQuestItems(player, IDENTITY_CARD))
						{
							htmltext = "claudia_a_q0195_08.html";
						}
						break;
					}
					case PASSWORD_ENTRY_DEVICE:
					{
						if (qs.isCond(3) && hasQuestItems(player, IDENTITY_CARD))
						{
							htmltext = "code_input_device_q0195_03.html";
							player.teleToLocation(-78240, 205858, -7856);
						}
						break;
					}
					case SHELF:
					{
						if (qs.isCond(3) && !hasQuestItems(player, SHUNAIMANS_CONTRACT))
						{
							giveItems(player, SHUNAIMANS_CONTRACT, 1);
							htmltext = "bookshelf2_dawn_q0195_02.html";
						}
						break;
					}
					case DARKNESS_OF_DAWN:
					{
						if (qs.isCond(3) && !hasQuestItems(player, SHUNAIMANS_CONTRACT))
						{
							htmltext = "darkness_of_dawn_q0195_03.html";
						}
						break;
					}
					case IASON_HEINE:
					{
						if (qs.isCond(4) && hasQuestItems(player, SHUNAIMANS_CONTRACT))
						{
							htmltext = "iason_haine_q0195_01.html";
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
