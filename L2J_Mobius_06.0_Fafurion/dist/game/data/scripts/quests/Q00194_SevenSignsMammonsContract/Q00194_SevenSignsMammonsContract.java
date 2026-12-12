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
package quests.Q00194_SevenSignsMammonsContract;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.enums.Movie;

import quests.Q00193_SevenSignsDyingMessage.Q00193_SevenSignsDyingMessage;

/**
 * Seven Signs, Mammon's Contract (194)
 * @author Adry_85, Mobius
 */
public class Q00194_SevenSignsMammonsContract extends Quest
{
	// NPCs
	private static final int SIR_GUSTAV_ATHEBALDT = 30760;
	private static final int CLAUDIA_ATHEBALDT = 31001;
	private static final int COLIN = 32571;
	private static final int FROG = 32572;
	private static final int TESS = 32573;
	private static final int KUTA = 32574;
	
	// Items
	private static final int ATHEBALDTS_INTRODUCTION = 13818;
	private static final int NATIVES_GLOVE = 13819;
	private static final int FROG_KINGS_BEAD = 13820;
	private static final int GRANDA_TESS_CANDY_POUCH = 13821;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	
	// Skills
	private static final SkillHolder TRANSFORMATION_FROG = new SkillHolder(6201, 1);
	private static final SkillHolder TRANSFORMATION_KID = new SkillHolder(6202, 1);
	private static final SkillHolder TRANSFORMATION_NATIVE = new SkillHolder(6203, 1);
	
	public Q00194_SevenSignsMammonsContract()
	{
		super(194);
		addStartNpc(SIR_GUSTAV_ATHEBALDT);
		addTalkId(SIR_GUSTAV_ATHEBALDT, COLIN, FROG, TESS, KUTA, CLAUDIA_ATHEBALDT);
		registerQuestItems(ATHEBALDTS_INTRODUCTION, NATIVES_GLOVE, FROG_KINGS_BEAD, GRANDA_TESS_CANDY_POUCH);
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
			case "sir_gustaf_athebaldt_q0194_05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "sir_gustaf_athebaldt_q0194_06.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "sir_gustaf_athebaldt_q0194_07.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				}
				break;
			}
			case "showmovie":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					playMovie(player, Movie.SSQ_CONTRACT_OF_MAMMON);
					return "";
				}
				break;
			}
			case "sir_gustaf_athebaldt_q0194_12.html":
			{
				if (qs.isCond(2))
				{
					giveItems(player, ATHEBALDTS_INTRODUCTION, 1);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_03.html":
			case "secret_agent_colin_q0194_04.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, ATHEBALDTS_INTRODUCTION))
				{
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_04a.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, ATHEBALDTS_INTRODUCTION))
				{
					takeItems(player, ATHEBALDTS_INTRODUCTION, -1);
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_FROG.getSkill());
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_05a.html":
			{
				if (qs.isCond(4) && (player.getTransformationId() != 111) && !hasQuestItems(player, FROG_KINGS_BEAD))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_FROG.getSkill());
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_05c.html":
			{
				if (qs.isCond(4) && (player.getTransformationId() == 111) && !hasQuestItems(player, FROG_KINGS_BEAD))
				{
					player.stopAllEffects();
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_05e.html":
			{
				if (qs.isCond(5) && hasQuestItems(player, FROG_KINGS_BEAD))
				{
					takeItems(player, FROG_KINGS_BEAD, -1);
					qs.setCond(6, true);
					htmltext = event;
					if (player.getTransformationId() == 111)
					{
						player.stopAllEffects();
					}
				}
				break;
			}
			case "secret_agent_colin_q0194_07.html":
			{
				if (qs.isCond(6))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_KID.getSkill());
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_08a.html":
			{
				if (qs.isCond(7) && (player.getTransformationId() != 112) && !hasQuestItems(player, GRANDA_TESS_CANDY_POUCH))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_KID.getSkill());
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_08c.html":
			{
				if (qs.isCond(7) && (player.getTransformationId() == 112) && !hasQuestItems(player, GRANDA_TESS_CANDY_POUCH))
				{
					player.stopAllEffects();
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_08e.html":
			{
				if (qs.isCond(8) && hasQuestItems(player, GRANDA_TESS_CANDY_POUCH))
				{
					takeItems(player, GRANDA_TESS_CANDY_POUCH, -1);
					qs.setCond(9, true);
					htmltext = event;
					if (player.getTransformationId() == 112)
					{
						player.stopAllEffects();
					}
				}
				break;
			}
			case "secret_agent_colin_q0194_10.html":
			{
				if (qs.isCond(9))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_NATIVE.getSkill());
					qs.setCond(10, true);
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_11a.html":
			{
				if (qs.isCond(10) && (player.getTransformationId() != 124) && !hasQuestItems(player, NATIVES_GLOVE))
				{
					npc.setTarget(player);
					npc.doCast(TRANSFORMATION_NATIVE.getSkill());
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_11c.html":
			{
				if (qs.isCond(10) && (player.getTransformationId() == 124) && !hasQuestItems(player, NATIVES_GLOVE))
				{
					player.stopAllEffects();
					htmltext = event;
				}
				break;
			}
			case "secret_agent_colin_q0194_11e.html":
			{
				if (qs.isCond(11) && hasQuestItems(player, NATIVES_GLOVE))
				{
					takeItems(player, NATIVES_GLOVE, -1);
					qs.setCond(12, true);
					htmltext = event;
					if (player.getTransformationId() == 124)
					{
						player.stopAllEffects();
					}
				}
				break;
			}
			case "king_frog_q0194_02.html":
			case "king_frog_q0194_03.html":
			{
				if (qs.isCond(4))
				{
					htmltext = event;
				}
				break;
			}
			case "king_frog_q0194_04.html":
			{
				if (qs.isCond(4))
				{
					giveItems(player, FROG_KINGS_BEAD, 1);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "grandmother_tess_q0194_02.html":
			{
				if (qs.isCond(7))
				{
					htmltext = event;
				}
				break;
			}
			case "grandmother_tess_q0194_03.html":
			{
				if (qs.isCond(7))
				{
					giveItems(player, GRANDA_TESS_CANDY_POUCH, 1);
					qs.setCond(8, true);
					htmltext = event;
				}
				break;
			}
			case "native_kuda_q0194_02.html":
			case "native_kuda_q0194_03.html":
			{
				if (qs.isCond(10))
				{
					htmltext = event;
				}
				break;
			}
			case "native_kuda_q0194_04.html":
			{
				if (qs.isCond(10))
				{
					giveItems(player, NATIVES_GLOVE, 1);
					qs.setCond(11, true);
					htmltext = event;
				}
				break;
			}
			case "claudia_a_q0194_10.html":
			{
				if (qs.isCond(12))
				{
					htmltext = event;
				}
				break;
			}
			case "claudia_a_q0194_11.html":
			{
				if (qs.isCond(12))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, 52518015, 5817677);
						qs.exitQuest(false, true);
						htmltext = event;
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
				if (npc.getId() == SIR_GUSTAV_ATHEBALDT)
				{
					qs = player.getQuestState(Q00193_SevenSignsDyingMessage.class.getSimpleName());
					htmltext = ((player.getLevel() >= MIN_LEVEL) && (qs != null) && qs.isCompleted()) ? "sir_gustaf_athebaldt_q0194_01.htm" : "sir_gustaf_athebaldt_q0194_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case SIR_GUSTAV_ATHEBALDT:
					{
						if (qs.isCond(1))
						{
							htmltext = "sir_gustaf_athebaldt_q0194_05.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "sir_gustaf_athebaldt_q0194_11.html";
						}
						else if (qs.isCond(3) && hasQuestItems(player, ATHEBALDTS_INTRODUCTION))
						{
							htmltext = "sir_gustaf_athebaldt_q0194_13.html";
						}
						break;
					}
					case COLIN:
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							{
								htmltext = "secret_agent_colin_q0194_01.html";
								break;
							}
							case 3:
							{
								if (hasQuestItems(player, ATHEBALDTS_INTRODUCTION))
								{
									htmltext = "secret_agent_colin_q0194_02.html";
								}
								break;
							}
							case 4:
							{
								if (!hasQuestItems(player, FROG_KINGS_BEAD))
								{
									htmltext = (player.getTransformationId() != 111) ? "secret_agent_colin_q0194_05.html" : "secret_agent_colin_q0194_05b.html";
								}
								break;
							}
							case 5:
							{
								if (hasQuestItems(player, FROG_KINGS_BEAD))
								{
									htmltext = "secret_agent_colin_q0194_05d.html";
								}
								break;
							}
							case 6:
							{
								htmltext = "secret_agent_colin_q0194_06.html";
								break;
							}
							case 7:
							{
								if (!hasQuestItems(player, GRANDA_TESS_CANDY_POUCH))
								{
									htmltext = (player.getTransformationId() != 112) ? "secret_agent_colin_q0194_08.html" : "secret_agent_colin_q0194_08b.html";
								}
								break;
							}
							case 8:
							{
								if (hasQuestItems(player, GRANDA_TESS_CANDY_POUCH))
								{
									htmltext = "secret_agent_colin_q0194_08d.html";
								}
								break;
							}
							case 9:
							{
								htmltext = "secret_agent_colin_q0194_09.html";
								break;
							}
							case 10:
							{
								if (!hasQuestItems(player, NATIVES_GLOVE))
								{
									htmltext = (player.getTransformationId() != 124) ? "secret_agent_colin_q0194_11.html" : "secret_agent_colin_q0194_11b.html";
								}
								break;
							}
							case 11:
							{
								if (hasQuestItems(player, NATIVES_GLOVE))
								{
									htmltext = "secret_agent_colin_q0194_11d.html";
								}
								break;
							}
							case 12:
							{
								htmltext = "secret_agent_colin_q0194_12.html";
								break;
							}
						}
						break;
					}
					case FROG:
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							case 3:
							{
								htmltext = "king_frog_q0194_07.html";
								break;
							}
							case 4:
							{
								htmltext = (player.getTransformationId() == 111) ? "king_frog_q0194_01.html" : "king_frog_q0194_05.html";
								break;
							}
							case 5:
							{
								if (hasQuestItems(player, FROG_KINGS_BEAD) && (player.getTransformationId() == 111))
								{
									htmltext = "king_frog_q0194_06.html";
								}
								break;
							}
						}
						break;
					}
					case TESS:
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							case 3:
							case 4:
							case 5:
							case 6:
							{
								htmltext = "grandmother_tess_q0194_06.html";
								break;
							}
							case 7:
							{
								htmltext = (player.getTransformationId() == 112) ? "grandmother_tess_q0194_01.html" : "grandmother_tess_q0194_04.html";
								break;
							}
							case 8:
							{
								if (hasQuestItems(player, GRANDA_TESS_CANDY_POUCH) && (player.getTransformationId() == 112))
								{
									htmltext = "grandmother_tess_q0194_05.html";
								}
								break;
							}
						}
						break;
					}
					case KUTA:
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							case 3:
							case 4:
							case 5:
							case 6:
							case 7:
							case 8:
							case 9:
							{
								htmltext = "native_kuda_q0194_07.html";
								break;
							}
							case 10:
							{
								htmltext = (player.getTransformationId() == 124) ? "native_kuda_q0194_01.html" : "native_kuda_q0194_05.html";
								break;
							}
							case 11:
							{
								if (hasQuestItems(player, NATIVES_GLOVE) && (player.getTransformationId() == 124))
								{
									htmltext = "native_kuda_q0194_06.html";
								}
								break;
							}
						}
						break;
					}
					case CLAUDIA_ATHEBALDT:
					{
						if (qs.isCond(12))
						{
							htmltext = "claudia_a_q0194_13.html";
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
