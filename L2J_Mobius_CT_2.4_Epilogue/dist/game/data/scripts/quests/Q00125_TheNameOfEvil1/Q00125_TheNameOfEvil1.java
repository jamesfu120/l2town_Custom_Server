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
package quests.Q00125_TheNameOfEvil1;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

import quests.Q00124_MeetingTheElroki.Q00124_MeetingTheElroki;

/**
 * The Name of Evil - 1 (125)
 * @author Adry_85, Mobius, Altur
 */
public class Q00125_TheNameOfEvil1 extends Quest
{
	// NPCs
	private static final int MUSHIKA = 32114;
	private static final int KARAKAWEI = 32117;
	private static final int ULU_KAIMU = 32119;
	private static final int BALU_KAIMU = 32120;
	private static final int CHUTA_KAIMU = 32121;
	
	// Items
	private static final int ORNITHOMIMUS_CLAW = 8779;
	private static final int DEINONYCHUS_BONE = 8780;
	private static final int EPITAPH_OF_WISDOM = 8781;
	private static final int GAZKH_FRAGMENT = 8782;
	
	// Skills
	private static final int REPRESENTATION_ENTER_THE_SAILREN_NEST_QUEST_ID = 5089;
	
	private static final Map<Integer, Integer> ORNITHOMIMUS = new HashMap<>();
	private static final Map<Integer, Integer> DEINONYCHUS = new HashMap<>();
	static
	{
		ORNITHOMIMUS.put(22200, 661);
		ORNITHOMIMUS.put(22201, 330);
		ORNITHOMIMUS.put(22202, 661);
		ORNITHOMIMUS.put(22219, 327);
		ORNITHOMIMUS.put(22224, 327);
		DEINONYCHUS.put(22203, 651);
		DEINONYCHUS.put(22204, 326);
		DEINONYCHUS.put(22205, 651);
		DEINONYCHUS.put(22220, 319);
		DEINONYCHUS.put(22225, 319);
	}
	
	public Q00125_TheNameOfEvil1()
	{
		super(125, "The Name of Evil - 1");
		addStartNpc(MUSHIKA);
		addTalkId(MUSHIKA, KARAKAWEI, ULU_KAIMU, BALU_KAIMU, CHUTA_KAIMU);
		addKillId(ORNITHOMIMUS.keySet());
		addKillId(DEINONYCHUS.keySet());
		registerQuestItems(ORNITHOMIMUS_CLAW, DEINONYCHUS_BONE, EPITAPH_OF_WISDOM, GAZKH_FRAGMENT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = event;
		switch (event)
		{
			case "32114-02.htm":
			case "32114-03.htm":
			case "32114-04.htm":
			{
				if (!qs.isCreated())
				{
					htmltext = null;
				}
				
				break;
			}
			case "32114-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < 76))
				{
					htmltext = null;
				}
				
				qs.startQuest();
				break;
			}
			case "32114-06.html":
			case "32114-07.html":
			{
				if (!qs.isCond(1))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32114-08.html":
			{
				if (!qs.isCond(1))
				{
					htmltext = null;
					break;
				}
				
				giveItems(player, GAZKH_FRAGMENT, 1);
				qs.setCond(2, true);
				break;
			}
			case "32117-03.html":
			case "32117-04.html":
			case "32117-05.html":
			case "32117-06.html":
			case "32117-07.html":
			case "32117-08.html":
			{
				if (!qs.isCond(2))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32117-09.html":
			{
				if (!qs.isCond(2))
				{
					htmltext = null;
					break;
				}
				
				qs.setCond(3, true);
				break;
			}
			case "32117-12.html":
			case "32117-13.html":
			case "32117-14.html":
			{
				if (!qs.isCond(4))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32117-15.html":
			{
				if (!qs.isCond(4))
				{
					htmltext = null;
					break;
				}
				
				qs.setCond(5, true);
				break;
			}
			case "32119-03.html":
			case "32119-04.html":
			case "32119-05.html":
			case "32119-06.html":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				break;
			}
			case "T_One":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				qs.set("T", "1");
				htmltext = "32119-04.html";
				break;
			}
			case "E_One":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				qs.set("E", "1");
				htmltext = "32119-05.html";
				break;
			}
			case "P_One":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				qs.set("P", "1");
				htmltext = "32119-06.html";
				break;
			}
			case "U_One":
			{
				qs.set("U", "1");
				if (qs.isCond(5) && (qs.getInt("T") > 0) && (qs.getInt("E") > 0) && (qs.getInt("P") > 0) && (qs.getInt("U") > 0))
				{
					htmltext = "32119-08.html";
					qs.set("Memo", "1");
				}
				else
				{
					htmltext = "32119-07.html";
				}
				
				qs.unset("T");
				qs.unset("E");
				qs.unset("P");
				qs.unset("U");
				break;
			}
			case "32119-07.html":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				qs.unset("T");
				qs.unset("E");
				qs.unset("P");
				qs.unset("U");
				break;
			}
			case "32119-09.html":
			case "32119-10.html":
			case "32119-11.html":
			case "32119-12.html":
			case "32119-13.html":
			case "32119-14.html":
			case "32119-15.html":
			case "32119-16.html":
			case "32119-17.html":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32119-18.html":
			{
				if (!qs.isCond(5))
				{
					htmltext = null;
					break;
				}
				
				qs.setCond(6, true);
				qs.unset("Memo");
				break;
			}
			case "32120-03.html":
			case "32120-04.html":
			case "32120-05.html":
			case "32120-06.html":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				break;
			}
			case "T_Two":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				qs.set("T", "1");
				htmltext = "32120-04.html";
				break;
			}
			case "O_Two":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				qs.set("O", "1");
				htmltext = "32120-05.html";
				break;
			}
			case "O2_Two":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				qs.set("O2", "1");
				htmltext = "32120-06.html";
				break;
			}
			case "N_Two":
			{
				qs.set("N", "1");
				if (qs.isCond(6) && (qs.getInt("T") > 0) && (qs.getInt("O") > 0) && (qs.getInt("O2") > 0) && (qs.getInt("N") > 0))
				{
					htmltext = "32120-08.html";
					qs.set("Memo", "1");
				}
				else
				{
					htmltext = "32120-07.html";
				}
				
				qs.unset("T");
				qs.unset("O");
				qs.unset("O2");
				qs.unset("N");
				break;
			}
			case "32120-07.html":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				qs.unset("T");
				qs.unset("O");
				qs.unset("O2");
				qs.unset("N");
				break;
			}
			case "32120-09.html":
			case "32120-10.html":
			case "32120-11.html":
			case "32120-12.html":
			case "32120-13.html":
			case "32120-14.html":
			case "32120-15.html":
			case "32120-16.html":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32120-17.html":
			{
				if (!qs.isCond(6))
				{
					htmltext = null;
					break;
				}
				
				qs.setCond(7, true);
				qs.unset("Memo");
				break;
			}
			case "32121-03.html":
			case "32121-04.html":
			case "32121-05.html":
			case "32121-06.html":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				break;
			}
			case "W_Three":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.set("W", "1");
				htmltext = "32121-04.html";
				break;
			}
			case "A_Three":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.set("A", "1");
				htmltext = "32121-05.html";
				break;
			}
			case "G_Three":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.set("G", "1");
				htmltext = "32121-06.html";
				break;
			}
			case "U_Three":
			{
				qs.set("U", "1");
				if (qs.isCond(7) && (qs.getInt("W") > 0) && (qs.getInt("A") > 0) && (qs.getInt("G") > 0) && (qs.getInt("U") > 0))
				{
					htmltext = "32121-08.html";
					qs.set("Memo", "1");
				}
				else
				{
					htmltext = "32121-07.html";
				}
				
				qs.unset("W");
				qs.unset("A");
				qs.unset("G");
				qs.unset("U");
				break;
			}
			case "32121-07.html":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.unset("W");
				qs.unset("A");
				qs.unset("G");
				qs.unset("U");
				break;
			}
			case "32121-09.html":
			case "32121-10.html":
			case "32121-12.html":
			case "32121-13.html":
			case "32121-14.html":
			case "32121-15.html":
			case "32121-17.html":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				break;
			}
			case "32121-11.html":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.set("Memo", "2");
				break;
			}
			case "32121-16.html":
			{
				if (!qs.isCond(7))
				{
					htmltext = null;
				}
				
				qs.set("Memo", "3");
				break;
			}
			case "32121-18.html":
			{
				if (!qs.isCond(7) || !hasQuestItems(player, GAZKH_FRAGMENT))
				{
					htmltext = null;
					break;
				}
				
				giveItems(player, EPITAPH_OF_WISDOM, 1);
				takeItems(player, GAZKH_FRAGMENT, -1);
				qs.setCond(8, true);
				qs.unset("Memo");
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
		String htmltext = getNoQuestMsg(player);
		QuestState qs = getQuestState(player, true);
		
		switch (npc.getId())
		{
			case MUSHIKA:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						if (player.getLevel() < 76)
						{
							htmltext = "32114-01a.htm";
						}
						else
						{
							qs = player.getQuestState(Q00124_MeetingTheElroki.class.getSimpleName());
							htmltext = ((qs != null) && qs.isCompleted()) ? "32114-01.htm" : "32114-01b.htm";
						}
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "32114-09.html";
								break;
							}
							case 2:
							{
								htmltext = "32114-10.html";
								break;
							}
							case 3:
							case 4:
							case 5:
							case 6:
							case 7:
							{
								htmltext = "32114-11.html";
								break;
							}
							case 8:
							{
								if (hasQuestItems(player, EPITAPH_OF_WISDOM))
								{
									htmltext = "32114-12.html";
									addExpAndSp(player, 859195, 86603);
									qs.exitQuest(false, true);
								}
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
			case KARAKAWEI:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "32117-01.html";
							break;
						}
						case 2:
						{
							htmltext = "32117-02.html";
							break;
						}
						case 3:
						{
							htmltext = "32117-10.html";
							break;
						}
						case 4:
						{
							if ((getQuestItemsCount(player, ORNITHOMIMUS_CLAW) >= 2) && (getQuestItemsCount(player, DEINONYCHUS_BONE) >= 2))
							{
								takeItems(player, ORNITHOMIMUS_CLAW, -1);
								takeItems(player, DEINONYCHUS_BONE, -1);
								htmltext = "32117-11.html";
							}
							break;
						}
						case 5:
						{
							htmltext = "32117-16.html";
							break;
						}
						case 6:
						case 7:
						{
							htmltext = "32117-17.html";
							break;
						}
						case 8:
						{
							htmltext = "32117-18.html";
							break;
						}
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
						case 2:
						case 3:
						case 4:
						{
							htmltext = "32119-01.html";
							break;
						}
						case 5:
						{
							if (qs.get("Memo") == null)
							{
								npc.broadcastPacket(new MagicSkillUse(npc, player, REPRESENTATION_ENTER_THE_SAILREN_NEST_QUEST_ID, 1, 1000, 0));
								qs.unset("T");
								qs.unset("E");
								qs.unset("P");
								qs.unset("U");
								htmltext = "32119-02.html";
							}
							else
							{
								htmltext = "32119-09.html";
							}
							break;
						}
						case 6:
						{
							htmltext = "32119-18.html";
							break;
						}
						default:
						{
							htmltext = "32119-19.html";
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
						case 5:
						{
							htmltext = "32120-01.html";
							break;
						}
						case 6:
						{
							if (qs.get("Memo") == null)
							{
								npc.broadcastPacket(new MagicSkillUse(npc, player, REPRESENTATION_ENTER_THE_SAILREN_NEST_QUEST_ID, 1, 1000, 0));
								qs.unset("T");
								qs.unset("O");
								qs.unset("O2");
								qs.unset("N");
								htmltext = "32120-02.html";
							}
							else
							{
								htmltext = "32120-09.html";
							}
							break;
						}
						case 7:
						{
							htmltext = "32120-17.html";
							break;
						}
						default:
						{
							htmltext = "32119-18.html";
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
						{
							htmltext = "32121-01.html";
							break;
						}
						case 7:
						{
							if (qs.get("Memo") == null)
							{
								npc.broadcastPacket(new MagicSkillUse(npc, player, REPRESENTATION_ENTER_THE_SAILREN_NEST_QUEST_ID, 1, 1000, 0));
								qs.unset("W");
								qs.unset("A");
								qs.unset("G");
								qs.unset("U");
								htmltext = "32121-02.html";
							}
							else
							{
								switch (qs.getInt("Memo"))
								{
									case 1:
									{
										htmltext = "32121-09.html";
										break;
									}
									case 2:
									{
										htmltext = "32121-19.html";
										break;
									}
									case 3:
									{
										htmltext = "32121-20.html";
										break;
									}
								}
							}
							break;
						}
						case 8:
						{
							htmltext = "32121-21.html";
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(player, 3);
		if (partyMember == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		final Integer ornithomimusChance = ORNITHOMIMUS.get(npcId);
		if (ornithomimusChance != null)
		{
			if ((getQuestItemsCount(player, ORNITHOMIMUS_CLAW) < 2) && (getRandom(1000) < ornithomimusChance))
			{
				giveItems(player, ORNITHOMIMUS_CLAW, 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		else if (DEINONYCHUS.containsKey(npcId) && (getQuestItemsCount(player, DEINONYCHUS_BONE) < 2) && (getRandom(1000) < DEINONYCHUS.get(npcId)))
		{
			giveItems(player, DEINONYCHUS_BONE, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		if ((getQuestItemsCount(player, ORNITHOMIMUS_CLAW) >= 2) && (getQuestItemsCount(player, DEINONYCHUS_BONE) >= 2))
		{
			getQuestState(partyMember, false).setCond(4, true);
		}
	}
}
