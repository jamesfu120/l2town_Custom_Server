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
package quests.Q00126_TheNameOfEvil2;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

import quests.Q00125_TheNameOfEvil1.Q00125_TheNameOfEvil1;

/**
 * The Name of Evil - 2 (126)
 * @author Adry_85, Mobius, Altur
 */
public class Q00126_TheNameOfEvil2 extends Quest
{
	// NPCs
	private static final int SHILENS_STONE_STATUE = 32109;
	private static final int MUSHIKA = 32114;
	private static final int ASAMAH = 32115;
	private static final int ULU_KAIMU = 32119;
	private static final int BALU_KAIMU = 32120;
	private static final int CHUTA_KAIMU = 32121;
	private static final int WARRIORS_GRAVE = 32122;
	
	// Items
	private static final int GAZKH_FRAGMENT = 8782;
	private static final int BONE_POWDER = 8783;
	
	// Reward
	private static final int ENCHANT_WEAPON_A = 729;
	
	public Q00126_TheNameOfEvil2()
	{
		super(126, "The Name of Evil - 2");
		addStartNpc(ASAMAH);
		addTalkId(ASAMAH, ULU_KAIMU, BALU_KAIMU, CHUTA_KAIMU, WARRIORS_GRAVE, SHILENS_STONE_STATUE, MUSHIKA);
		registerQuestItems(GAZKH_FRAGMENT, BONE_POWDER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "32115-0c.htm":
			case "32115-0d.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				break;
			}
			case "32115-1.html":
			{
				if (!qs.isCreated() || (player.getLevel() < 77))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "32115-1a.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				break;
			}
			case "32115-1b.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2, true);
				break;
			}
			case "32119-3.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3, true);
				break;
			}
			case "32119-3a.html":
			case "32119-3b.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				break;
			}
			case "32119-4.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				qs.setCond(4, true);
				break;
			}
			case "32119-4a.html":
			case "32119-5b.html":
			{
				if (qs.getCond() < 4)
				{
					return null;
				}
				
				playSound(player, QuestSound.ETCSOUND_ELROKI_SONG_1ST);
				break;
			}
			case "32119-4b.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				break;
			}
			case "32119-5.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				qs.setCond(5, true);
				break;
			}
			case "32120-3.html":
			{
				if (!qs.isCond(5))
				{
					return null;
				}
				
				qs.setCond(6, true);
				break;
			}
			case "32120-3a.html":
			case "32120-3b.html":
			{
				if (!qs.isCond(6))
				{
					return null;
				}
				
				break;
			}
			case "32120-4.html":
			{
				if (!qs.isCond(6))
				{
					return null;
				}
				
				qs.setCond(7, true);
				break;
			}
			case "32120-4a.html":
			case "32120-5b.html":
			{
				if (qs.getCond() < 7)
				{
					return null;
				}
				
				playSound(player, QuestSound.ETCSOUND_ELROKI_SONG_2ND);
				break;
			}
			case "32120-4b.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				break;
			}
			case "32120-5.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				qs.setCond(8, true);
				break;
			}
			case "32121-3.html":
			{
				if (!qs.isCond(8))
				{
					return null;
				}
				
				qs.setCond(9, true);
				break;
			}
			case "32121-3a.html":
			case "32121-3b.html":
			case "32121-3c.html":
			case "32121-3d.html":
			{
				if (!qs.isCond(9))
				{
					return null;
				}
				
				break;
			}
			case "32121-4.html":
			{
				if (!qs.isCond(9))
				{
					return null;
				}
				
				qs.setCond(10, true);
				break;
			}
			case "32121-4a.html":
			case "32121-5b.html":
			{
				if (qs.getCond() < 10)
				{
					return null;
				}
				
				playSound(player, QuestSound.ETCSOUND_ELROKI_SONG_3RD);
				break;
			}
			case "32121-4b.html":
			case "32121-4c.html":
			case "32121-4d.html":
			{
				if (!qs.isCond(10))
				{
					return null;
				}
				
				break;
			}
			case "32121-5.html":
			{
				if (!qs.isCond(10))
				{
					return null;
				}
				
				giveItems(player, GAZKH_FRAGMENT, 1);
				qs.setCond(11, true);
				break;
			}
			case "32122-2a.html":
			{
				if (!qs.isCond(12))
				{
					return null;
				}
				
				npc.broadcastPacket(new MagicSkillUse(npc, player, 5089, 1, 1000, 0));
				break;
			}
			case "32122-2b.html":
			case "32122-2c.html":
			{
				if (!qs.isCond(12))
				{
					return null;
				}
				
				break;
			}
			case "32122-2d.html":
			{
				if (!qs.isCond(12))
				{
					return null;
				}
				
				takeItems(player, GAZKH_FRAGMENT, -1);
				break;
			}
			case "32122-2e.html":
			case "32122-2f.html":
			case "32122-2g.html":
			case "32122-2h.html":
			case "32122-2i.html":
			case "32122-2j.html":
			case "32122-2k.html":
			{
				if (!qs.isCond(12))
				{
					return null;
				}
				
				break;
			}
			case "32122-3.html":
			{
				if (!qs.isCond(12))
				{
					return null;
				}
				
				qs.setCond(13, true);
				break;
			}
			case "32122-3a.html":
			{
				if (!qs.isCond(13))
				{
					return null;
				}
				
				break;
			}
			case "32122-4.html":
			{
				if (!qs.isCond(13))
				{
					return null;
				}
				
				qs.setCond(14, true);
				break;
			}
			case "32122-4a.html":
			case "32122-4b.html":
			case "32122-4c.html":
			case "32122-4e.html":
			case "32122-4g.html":
			case "32122-4i.html":
			case "32122-4d.html":
			case "32122-4f.html":
			case "32122-4h.html":
			case "32122-4j.html":
			case "32122-4k.html":
			case "32122-4l.html":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				break;
			}
			case "32122-5.html":
			case "32122-5a.html":
			case "32122-5c.html":
			case "32122-5e.html":
			case "32122-5g.html":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				break;
			}
			case "32122-6.html":
			case "32122-6a.html":
			case "32122-6c.html":
			case "32122-6e.html":
			case "32122-6g.html":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				break;
			}
			case "DO_One":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				qs.set("DO", "1");
				return "32122-4d.html";
			}
			case "MI_One":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				qs.set("MI", "1");
				return "32122-4f.html";
			}
			case "FA_One":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				qs.set("FA", "1");
				return "32122-4h.html";
			}
			case "SOL_One":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				qs.set("SOL", "1");
				return "32122-4j.html";
			}
			case "FA2_One":
			{
				qs.set("FA2", "1");
				if (qs.isCond(14) && (qs.getInt("DO") > 0) && (qs.getInt("MI") > 0) && (qs.getInt("FA") > 0) && (qs.getInt("SOL") > 0) && (qs.getInt("FA2") > 0))
				{
					qs.setCond(15, true);
					qs.unset("DO");
					qs.unset("MI");
					qs.unset("FA");
					qs.unset("SOL");
					qs.unset("FA2");
					return "32122-4n.html";
				}
				
				qs.unset("DO");
				qs.unset("MI");
				qs.unset("FA");
				qs.unset("SOL");
				qs.unset("FA2");
				return "32122-4m.html";
			}
			case "32122-4m.html":
			{
				if (!qs.isCond(14))
				{
					return null;
				}
				
				qs.unset("DO");
				qs.unset("MI");
				qs.unset("FA");
				qs.unset("SOL");
				qs.unset("FA2");
				break;
			}
			case "32122-5b.html":
			case "32122-5d.html":
			case "32122-5f.html":
			case "32122-5h.html":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				break;
			}
			case "FA_Two":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				qs.set("FA", "1");
				return "32122-5a.html";
			}
			case "SOL_Two":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				qs.set("SOL", "1");
				return "32122-5c.html";
			}
			case "TI_Two":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				qs.set("TI", "1");
				return "32122-5e.html";
			}
			case "SOL2_Two":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				qs.set("SOL2", "1");
				return "32122-5g.html";
			}
			case "FA2_Two":
			{
				qs.set("FA2", "1");
				if (qs.isCond(15) && (qs.getInt("FA") > 0) && (qs.getInt("SOL") > 0) && (qs.getInt("TI") > 0) && (qs.getInt("SOL2") > 0) && (qs.getInt("FA2") > 0))
				{
					qs.setCond(16, true);
					qs.unset("FA");
					qs.unset("SOL");
					qs.unset("TI");
					qs.unset("SOL2");
					qs.unset("FA2");
					return "32122-5j.html";
				}
				
				qs.unset("FA");
				qs.unset("SOL");
				qs.unset("TI");
				qs.unset("SOL2");
				qs.unset("FA2");
				return "32122-5i.html";
			}
			case "32122-5i.html":
			{
				if (!qs.isCond(15))
				{
					return null;
				}
				
				qs.unset("FA");
				qs.unset("SOL");
				qs.unset("TI");
				qs.unset("SOL2");
				qs.unset("FA2");
				break;
			}
			case "32122-6b.html":
			case "32122-6d.html":
			case "32122-6f.html":
			case "32122-6h.html":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				break;
			}
			case "SOL_Three":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				qs.set("SOL", "1");
				return "32122-6a.html";
			}
			case "FA_Three":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				qs.set("FA", "1");
				return "32122-6c.html";
			}
			case "MI_Three":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				qs.set("MI", "1");
				return "32122-6e.html";
			}
			case "FA2_Three":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				qs.set("FA2", "1");
				return "32122-6g.html";
			}
			case "MI2_Three":
			{
				qs.set("MI2", "1");
				if (qs.isCond(16) && (qs.getInt("SOL") > 0) && (qs.getInt("FA") > 0) && (qs.getInt("MI") > 0) && (qs.getInt("FA2") > 0) && (qs.getInt("MI2") > 0))
				{
					qs.setCond(17, true);
					qs.unset("SOL");
					qs.unset("FA");
					qs.unset("MI");
					qs.unset("FA2");
					qs.unset("MI2");
					return "32122-6j.html";
				}
				
				qs.unset("SOL");
				qs.unset("FA");
				qs.unset("MI");
				qs.unset("FA2");
				qs.unset("MI2");
				return "32122-6i.html";
			}
			case "32122-6i.html":
			{
				if (!qs.isCond(16))
				{
					return null;
				}
				
				qs.unset("SOL");
				qs.unset("FA");
				qs.unset("MI");
				qs.unset("FA2");
				qs.unset("MI2");
				break;
			}
			case "32122-7.html":
			{
				if (!qs.isCond(17))
				{
					return null;
				}
				
				giveItems(player, BONE_POWDER, 1);
				playSound(player, QuestSound.ETCSOUND_ELROKI_SONG_FULL);
				npc.broadcastPacket(new MagicSkillUse(npc, player, 5089, 1, 1000, 0));
				break;
			}
			case "32122-7a.html":
			{
				if (!qs.isCond(17))
				{
					return null;
				}
				
				break;
			}
			case "32122-8.html":
			{
				if (!qs.isCond(17))
				{
					return null;
				}
				
				qs.setCond(18, true);
				break;
			}
			case "32109-2.html":
			{
				if (!qs.isCond(18))
				{
					return null;
				}
				
				qs.setCond(19, true);
				break;
			}
			case "32109-2a.html":
			case "32109-2b.html":
			case "32109-2c.html":
			case "32109-2d.html":
			case "32109-2e.html":
			case "32109-2f.html":
			case "32109-2g.html":
			case "32109-2h.html":
			case "32109-2i.html":
			case "32109-2j.html":
			case "32109-2k.html":
			{
				if (!qs.isCond(19))
				{
					return null;
				}
				
				break;
			}
			case "32109-3.html":
			{
				if (!qs.isCond(19))
				{
					return null;
				}
				
				takeItems(player, BONE_POWDER, -1);
				qs.setCond(20, true);
				break;
			}
			case "32115-3a.html":
			{
				if (!qs.isCond(20))
				{
					return null;
				}
				
				break;
			}
			case "32115-4.html":
			{
				if (!qs.isCond(20))
				{
					return null;
				}
				
				qs.setCond(21, true);
				break;
			}
			case "32115-4a.html":
			case "32115-4b.html":
			case "32115-4c.html":
			case "32115-4d.html":
			case "32115-4e.html":
			case "32115-4f.html":
			case "32115-4g.html":
			case "32115-4h.html":
			case "32115-4i.html":
			{
				if (!qs.isCond(21))
				{
					return null;
				}
				
				break;
			}
			case "32115-5.html":
			{
				if (!qs.isCond(21))
				{
					return null;
				}
				
				qs.setCond(22, true);
				break;
			}
			case "32114-2.html":
			{
				if (!qs.isCond(22))
				{
					return null;
				}
				
				qs.setCond(23, true);
				break;
			}
			case "32114-2a.html":
			case "32114-2b.html":
			case "32114-2c.html":
			case "32114-2d.html":
			case "32114-2e.html":
			{
				if (!qs.isCond(23))
				{
					return null;
				}
				
				break;
			}
			case "32114-3.html":
			{
				if (!qs.isCond(23))
				{
					return null;
				}
				
				giveItems(player, ENCHANT_WEAPON_A, 1);
				giveAdena(player, 460483, true);
				addExpAndSp(player, 1015973, 102802);
				qs.exitQuest(false, true);
				break;
			}
			default:
			{
				return null;
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		QuestState qs = getQuestState(player, true);
		
		switch (npc.getId())
		{
			case ASAMAH:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						if (player.getLevel() < 77)
						{
							htmltext = "32115-0.htm";
						}
						else
						{
							qs = player.getQuestState(Q00125_TheNameOfEvil1.class.getSimpleName());
							htmltext = ((qs != null) && qs.isCompleted()) ? "32115-0a.htm" : "32115-0b.htm";
						}
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "32115-1d.html";
								break;
							}
							case 2:
							{
								htmltext = "32115-1c.html";
								break;
							}
							case 3:
							case 4:
							case 5:
							case 6:
							case 7:
							case 8:
							case 9:
							case 10:
							case 11:
							case 12:
							case 13:
							case 14:
							case 15:
							case 16:
							case 17:
							case 18:
							case 19:
							{
								htmltext = "32115-2.html";
								break;
							}
							case 20:
							{
								htmltext = "32115-3.html";
								break;
							}
							case 21:
							{
								htmltext = "32115-4j.html";
								break;
							}
							case 22:
							{
								htmltext = "32115-5a.html";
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
				break;
			}
			case ULU_KAIMU:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "32119-1.html";
							break;
						}
						case 2:
						{
							htmltext = "32119-2.html";
							npc.broadcastPacket(new MagicSkillUse(npc, player, 5089, 1, 1000, 0));
							break;
						}
						case 3:
						{
							htmltext = "32119-3c.html";
							break;
						}
						case 4:
						{
							htmltext = "32119-4c.html";
							break;
						}
						case 5:
						{
							htmltext = "32119-5a.html";
							break;
						}
					}
				}
				break;
			}
			case BALU_KAIMU:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						{
							htmltext = "32120-1.html";
							break;
						}
						case 5:
						{
							htmltext = "32120-2.html";
							npc.broadcastPacket(new MagicSkillUse(npc, player, 5089, 1, 1000, 0));
							break;
						}
						case 6:
						{
							htmltext = "32120-3c.html";
							break;
						}
						case 7:
						{
							htmltext = "32120-4c.html";
							break;
						}
						default:
						{
							htmltext = "32120-5a.html";
							break;
						}
					}
				}
				break;
			}
			case CHUTA_KAIMU:
			{
				if (qs.isStarted())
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
						{
							htmltext = "32121-1.html";
							break;
						}
						case 8:
						{
							htmltext = "32121-2.html";
							npc.broadcastPacket(new MagicSkillUse(npc, player, 5089, 1, 1000, 0));
							break;
						}
						case 9:
						{
							htmltext = "32121-3e.html";
							break;
						}
						case 10:
						{
							htmltext = "32121-4e.html";
							break;
						}
						default:
						{
							htmltext = "32121-5a.html";
							break;
						}
					}
				}
				break;
			}
			case WARRIORS_GRAVE:
			{
				if (qs.isStarted())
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
						case 10:
						{
							htmltext = "32122-1.html";
							break;
						}
						case 11:
						{
							htmltext = "32122-2.html";
							qs.setCond(12, true);
							break;
						}
						case 12:
						{
							htmltext = "32122-2l.html";
							break;
						}
						case 13:
						{
							htmltext = "32122-3b.html";
							break;
						}
						case 14:
						{
							htmltext = "32122-4.html";
							qs.unset("DO");
							qs.unset("MI");
							qs.unset("FA");
							qs.unset("SOL");
							qs.unset("FA2");
							break;
						}
						case 15:
						{
							htmltext = "32122-5.html";
							qs.unset("FA");
							qs.unset("SOL");
							qs.unset("TI");
							qs.unset("SOL2");
							qs.unset("FA2");
							break;
						}
						case 16:
						{
							htmltext = "32122-6.html";
							qs.unset("SOL");
							qs.unset("FA");
							qs.unset("MI");
							qs.unset("FA2");
							qs.unset("MI2");
							break;
						}
						case 17:
						{
							htmltext = hasQuestItems(player, BONE_POWDER) ? "32122-7.html" : "32122-7b.html";
							break;
						}
						case 18:
						{
							htmltext = "32122-8.html";
							break;
						}
						default:
						{
							htmltext = "32122-9.html";
							break;
						}
					}
				}
				break;
			}
			case SHILENS_STONE_STATUE:
			{
				if (qs.isStarted())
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
						case 10:
						case 11:
						case 12:
						case 13:
						case 14:
						case 15:
						case 16:
						case 17:
						{
							htmltext = "32109-1a.html";
							break;
						}
						case 18:
						{
							if (hasQuestItems(player, BONE_POWDER))
							{
								htmltext = "32109-1.html";
							}
							break;
						}
						case 19:
						{
							htmltext = "32109-2l.html";
							break;
						}
						case 20:
						{
							htmltext = "32109-5.html";
							break;
						}
						default:
						{
							htmltext = "32109-4.html";
							break;
						}
					}
				}
				break;
			}
			case MUSHIKA:
			{
				if (qs.isStarted())
				{
					if (qs.getCond() < 22)
					{
						htmltext = "32114-4.html";
					}
					else if (qs.isCond(22))
					{
						htmltext = "32114-1.html";
					}
					else
					{
						htmltext = "32114-2.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
