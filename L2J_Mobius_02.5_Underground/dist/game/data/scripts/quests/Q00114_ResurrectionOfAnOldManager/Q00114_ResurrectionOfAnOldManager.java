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
package quests.Q00114_ResurrectionOfAnOldManager;

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q00121_PavelTheGiant.Q00121_PavelTheGiant;

/**
 * Resurrection of an Old Manager (114)
 * @author malyelfik, Mobius
 */
public class Q00114_ResurrectionOfAnOldManager extends Quest
{
	// NPCs
	private static final int NEWYEAR = 31961;
	private static final int YUMI = 32041;
	private static final int STONES = 32046;
	private static final int WENDY = 32047;
	private static final int BOX = 32050;
	
	// Items
	private static final int STARSTONE = 8287;
	private static final int LETTER = 8288;
	private static final int STARSTONE2 = 8289;
	private static final int DETCTOR = 8090;
	private static final int DETCTOR2 = 8091;
	
	// Monster
	private static final int GUARDIAN = 27318;
	
	private static Attackable golem = null;
	
	public Q00114_ResurrectionOfAnOldManager()
	{
		super(114);
		addStartNpc(YUMI);
		addTalkId(YUMI, WENDY, BOX, STONES, NEWYEAR);
		addKillId(GUARDIAN);
		addCreatureSeeId(STONES);
		registerQuestItems(STARSTONE, STARSTONE2, DETCTOR, DETCTOR2, LETTER);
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
			case "collecter_yumi_q0114_04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < 70))
				{
					break;
				}
				
				qs.startQuest();
				break;
			}
			case "collecter_yumi_q0114_08.html":
			{
				qs.set("talk", "1");
				break;
			}
			case "collecter_yumi_q0114_09.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				qs.unset("talk");
				break;
			}
			case "collecter_yumi_q0114_12.html":
			{
				switch (qs.getCond())
				{
					case 3:
					{
						htmltext = "collecter_yumi_q0114_12.html";
						break;
					}
					case 4:
					{
						htmltext = "collecter_yumi_q0114_13.html";
						break;
					}
					case 5:
					{
						htmltext = "collecter_yumi_q0114_14.html";
						break;
					}
				}
				break;
			}
			case "collecter_yumi_q0114_15.html":
			{
				qs.set("talk", "1");
				break;
			}
			case "collecter_yumi_q0114_23.html":
			{
				qs.set("talk", "2");
				break;
			}
			case "collecter_yumi_q0114_26.html":
			{
				if ((qs.getCond() < 3) || (qs.getCond() > 5))
				{
					break;
				}
				
				qs.setCond(6, true);
				qs.unset("talk");
				break;
			}
			case "collecter_yumi_q0114_31.html":
			{
				if (!qs.isCond(16))
				{
					break;
				}
				
				giveItems(player, DETCTOR, 1);
				qs.setCond(17, true);
				break;
			}
			case "collecter_yumi_q0114_34.html":
			{
				if (!qs.isStarted() || !hasQuestItems(player, DETCTOR2))
				{
					break;
				}
				
				qs.set("talk", "1");
				takeItems(player, DETCTOR2, -1);
				break;
			}
			case "collecter_yumi_q0114_38.html":
			{
				if (!qs.isCond(19))
				{
					break;
				}
				
				if (qs.getInt("choice") == 2)
				{
					htmltext = "collecter_yumi_q0114_37.html";
				}
				break;
			}
			case "collecter_yumi_q0114_39.html":
			{
				qs.unset("talk");
				qs.setCond(20, true);
				break;
			}
			case "collecter_yumi_q0114_40.html":
			{
				if (!qs.isCond(20))
				{
					break;
				}
				
				qs.setCond(21, true);
				qs.unset("talk");
				giveItems(player, LETTER, 1);
				break;
			}
			case "pavel_atlanta_q0114_03.html":
			{
				if (!qs.isCond(18))
				{
					break;
				}
				
				qs.setCond(19, true);
				break;
			}
			case "pavel_atlanta_q0114_07.html":
			{
				if (!qs.isCond(27))
				{
					return null;
				}
				
				addExpAndSp(player, 2939190, 705);
				qs.exitQuest(false, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_02.html":
			{
				if (qs.getInt("talk") == 0)
				{
					qs.set("talk", "1");
				}
				break;
			}
			case "chaos_secretary_wendy_q0114_03.html":
			{
				if (qs.getInt("talk1") == 0)
				{
					qs.set("talk1", "1");
				}
				break;
			}
			case "chaos_secretary_wendy_q0114_05.html":
			{
				if ((qs.getInt("talk") == 0) || (qs.getInt("talk1") == 0))
				{
					htmltext = "chaos_secretary_wendy_q0114_04.html";
				}
				break;
			}
			case "chaos_secretary_wendy_q0114_06.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.set("choice", "1");
				qs.setCond(3, true);
				qs.unset("talk1");
				qs.unset("talk");
				break;
			}
			case "chaos_secretary_wendy_q0114_07.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.set("choice", "2");
				qs.setCond(4, true);
				qs.unset("talk1");
				qs.unset("talk");
				break;
			}
			case "chaos_secretary_wendy_q0114_09.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.set("choice", "3");
				qs.setCond(5, true);
				qs.unset("talk1");
				qs.unset("talk");
				break;
			}
			case "chaos_secretary_wendy_q0114_14ab.html":
			{
				if (!qs.isCond(6))
				{
					break;
				}
				
				qs.set("choice", "3");
				qs.setCond(7, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_14b.html":
			{
				if (!qs.isCond(6))
				{
					break;
				}
				
				qs.setCond(10, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_15b.html":
			{
				if ((golem == null) || golem.isDead())
				{
					golem = addSpawn(GUARDIAN, 96977, -110625, -3280, 0, false, 0).asAttackable();
					golem.broadcastPacket(new NpcSay(golem.getObjectId(), ChatType.NPC_GENERAL, golem.getId(), NpcStringId.YOU_S1_YOU_ATTACKED_WENDY_PREPARE_TO_DIE).addStringParameter(player.getName()));
					golem.setRunning();
					golem.addDamageHate(player, 0, 999);
					golem.getAI().setIntentionAttack(player);
					qs.set("spawned", "1");
					startScriptTimer("golem_despawn", 300000, player);
				}
				else if (qs.getInt("spawned") == 1)
				{
					htmltext = "chaos_secretary_wendy_q0114_17b.html";
				}
				else
				{
					htmltext = "chaos_secretary_wendy_q0114_16b.html";
				}
				break;
			}
			case "chaos_secretary_wendy_q0114_20a.html":
			{
				if (!qs.isCond(7))
				{
					break;
				}
				
				qs.setCond(8, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_20b.html":
			{
				if (!qs.isCond(11))
				{
					break;
				}
				
				qs.setCond(12, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_20c.html":
			{
				if (!qs.isCond(12))
				{
					break;
				}
				
				qs.setCond(13, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_21a.html":
			{
				if (!qs.isCond(8))
				{
					break;
				}
				
				qs.setCond(9, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_23a.html":
			{
				if (!qs.isCond(22))
				{
					break;
				}
				
				qs.setCond(23, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_23c.html":
			{
				if (!qs.isCond(14) || !hasQuestItems(player, STARSTONE))
				{
					break;
				}
				
				takeItems(player, STARSTONE, -1);
				qs.setCond(15, true);
				break;
			}
			case "chaos_secretary_wendy_q0114_29c.html":
			{
				if (!qs.isCond(25))
				{
					break;
				}
				
				if (player.getAdena() >= 3000)
				{
					giveItems(player, STARSTONE2, 1);
					takeItems(player, Inventory.ADENA_ID, 3000);
					qs.unset("talk");
					qs.setCond(26, true);
				}
				else
				{
					htmltext = "chaos_secretary_wendy_q0114_29ca.html";
				}
				break;
			}
			case "chaos_secretary_wendy_q0114_30c.html":
			{
				qs.set("talk", "1");
				break;
			}
			case "chaos_box2_q0114_01r.html":
			{
				qs.set("talk", "1");
				break;
			}
			case "chaos_box2_q0114_03.html":
			{
				if (!qs.isCond(13))
				{
					break;
				}
				
				giveItems(player, STARSTONE, 1);
				qs.setCond(14, true);
				qs.unset("talk");
				break;
			}
			case "chaos_box2_q0114_05.html":
			{
				if (!qs.isCond(23))
				{
					break;
				}
				
				qs.setCond(24, true);
				giveItems(player, STARSTONE2, 1);
				break;
			}
			case "head_blacksmith_newyear_q0114_02.html":
			{
				if (!qs.isCond(21) || !hasQuestItems(player, LETTER))
				{
					break;
				}
				
				takeItems(player, LETTER, -1);
				giveItems(player, STARSTONE2, 1);
				qs.setCond(22, true);
				break;
			}
			case "collecter_yumi_q0114_05.html":
			case "collecter_yumi_q0114_06.html":
			case "collecter_yumi_q0114_07.html":
			case "collecter_yumi_q0114_17.html":
			case "collecter_yumi_q0114_18.html":
			case "collecter_yumi_q0114_19.html":
			case "collecter_yumi_q0114_20.html":
			case "collecter_yumi_q0114_21.html":
			case "collecter_yumi_q0114_22.html":
			case "collecter_yumi_q0114_25.html":
			case "collecter_yumi_q0114_29.html":
			case "collecter_yumi_q0114_30.html":
			case "collecter_yumi_q0114_35.html":
			case "collecter_yumi_q0114_36.html":
			case "pavel_atlanta_q0114_05.html":
			case "pavel_atlanta_q0114_06.html":
			case "chaos_secretary_wendy_q0114_06a.html":
			case "chaos_secretary_wendy_q0114_12a.html":
			case "chaos_secretary_wendy_q0114_12b.html":
			case "chaos_secretary_wendy_q0114_12c.html":
			case "chaos_secretary_wendy_q0114_13a.html":
			case "chaos_secretary_wendy_q0114_14a.html":
			case "chaos_secretary_wendy_q0114_13b.html":
			case "chaos_secretary_wendy_q0114_13c.html":
			case "chaos_secretary_wendy_q0114_14c.html":
			case "chaos_secretary_wendy_q0114_15c.html":
			case "chaos_secretary_wendy_q0114_17c.html":
			case "chaos_secretary_wendy_q0114_13ab.html":
			case "chaos_secretary_wendy_q0114_15a.html":
			case "chaos_secretary_wendy_q0114_16a.html":
			case "chaos_secretary_wendy_q0114_16c.html":
			case "chaos_secretary_wendy_q0114_18a.html":
			case "chaos_secretary_wendy_q0114_19a.html":
			case "chaos_secretary_wendy_q0114_18ab.html":
			case "chaos_secretary_wendy_q0114_19ab.html":
			case "chaos_secretary_wendy_q0114_18c.html":
			case "chaos_secretary_wendy_q0114_17a.html":
			case "chaos_secretary_wendy_q0114_19c.html":
			case "chaos_secretary_wendy_q0114_21b.html":
			case "chaos_secretary_wendy_q0114_27c.html":
			case "chaos_secretary_wendy_q0114_28c.html":
			{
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
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		if (event.equals("golem_despawn"))
		{
			qs.unset("spawned");
			golem.broadcastPacket(new NpcSay(golem.getObjectId(), ChatType.NPC_GENERAL, golem.getId(), NpcStringId.S1_YOUR_ENEMY_WAS_DRIVEN_OUT_I_WILL_NOW_WITHDRAW_AND_AWAIT_YOUR_NEXT_COMMAND).addStringParameter(player.getName()));
			golem.deleteMe();
			golem = null;
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		final int talk = qs.getInt("talk");
		
		switch (npc.getId())
		{
			case YUMI:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						final QuestState prev = player.getQuestState(Q00121_PavelTheGiant.class.getSimpleName());
						if ((prev != null) && prev.isCompleted())
						{
							htmltext = (player.getLevel() >= 70) ? "collecter_yumi_q0114_02.htm" : "collecter_yumi_q0114_03.htm";
						}
						else
						{
							htmltext = "collecter_yumi_q0114_01.htm";
						}
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = (talk == 1) ? "collecter_yumi_q0114_08.html" : "collecter_yumi_q0114_04.htm";
								break;
							}
							case 2:
							{
								htmltext = "collecter_yumi_q0114_10.html";
								break;
							}
							case 3:
							case 4:
							case 5:
							{
								switch (talk)
								{
									case 0:
									{
										htmltext = "collecter_yumi_q0114_11.html";
										break;
									}
									case 1:
									{
										htmltext = "collecter_yumi_q0114_16.html";
										break;
									}
									case 2:
									{
										htmltext = "collecter_yumi_q0114_24.html";
										break;
									}
								}
								break;
							}
							case 6:
							case 7:
							case 8:
							case 10:
							case 11:
							case 13:
							case 14:
							case 15:
							{
								htmltext = "collecter_yumi_q0114_27.html";
								break;
							}
							case 9:
							case 12:
							case 16:
							{
								htmltext = "collecter_yumi_q0114_28.html";
								break;
							}
							case 17:
							case 18:
							{
								htmltext = "collecter_yumi_q0114_32.html";
								break;
							}
							case 19:
							{
								htmltext = (talk == 1) ? "collecter_yumi_q0114_34z.html" : "collecter_yumi_q0114_33.html";
								break;
							}
							case 20:
							{
								htmltext = "collecter_yumi_q0114_39z.html";
								break;
							}
							case 21:
							{
								htmltext = "collecter_yumi_q0114_40z.html";
								break;
							}
							case 22:
							case 25:
							case 26:
							{
								qs.setCond(27, true);
								htmltext = "collecter_yumi_q0114_41.html";
								break;
							}
							case 27:
							{
								htmltext = "collecter_yumi_q0114_42.html";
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
			case WENDY:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 2:
						{
							htmltext = ((talk == 1) && (qs.getInt("talk1") == 1)) ? "chaos_secretary_wendy_q0114_05.html" : "chaos_secretary_wendy_q0114_01.html";
							break;
						}
						case 3:
						{
							htmltext = "chaos_secretary_wendy_q0114_06b.html";
							break;
						}
						case 4:
						{
							htmltext = "chaos_secretary_wendy_q0114_08.html";
							break;
						}
						case 5:
						{
							htmltext = "chaos_secretary_wendy_q0114_10.html";
							break;
						}
						case 6:
						{
							switch (qs.getInt("choice"))
							{
								case 1:
								{
									htmltext = "chaos_secretary_wendy_q0114_11a.html";
									break;
								}
								case 2:
								{
									htmltext = "chaos_secretary_wendy_q0114_11b.html";
									break;
								}
								case 3:
								{
									htmltext = "chaos_secretary_wendy_q0114_11c.html";
									break;
								}
							}
							break;
						}
						case 7:
						{
							htmltext = "chaos_secretary_wendy_q0114_11c.html";
							break;
						}
						case 8:
						{
							htmltext = "chaos_secretary_wendy_q0114_17a.html";
							break;
						}
						case 9:
						case 12:
						case 16:
						{
							htmltext = "chaos_secretary_wendy_q0114_25c.html";
							break;
						}
						case 10:
						{
							htmltext = "chaos_secretary_wendy_q0114_18b.html";
							break;
						}
						case 11:
						{
							htmltext = "chaos_secretary_wendy_q0114_19b.html";
							break;
						}
						case 13:
						{
							htmltext = "chaos_secretary_wendy_q0114_21c.html";
							break;
						}
						case 14:
						{
							htmltext = "chaos_secretary_wendy_q0114_22c.html";
							break;
						}
						case 15:
						{
							qs.setCond(16, true);
							htmltext = "chaos_secretary_wendy_q0114_24c.html";
							break;
						}
						case 20:
						{
							if (qs.getInt("choice") == 1)
							{
								htmltext = "chaos_secretary_wendy_q0114_22a.html";
							}
							else
							{
								htmltext = (talk == 1) ? "chaos_secretary_wendy_q0114_31c.html" : "chaos_secretary_wendy_q0114_26c.html";
							}
							break;
						}
						case 23:
						{
							htmltext = "chaos_secretary_wendy_q0114_23z.html";
							break;
						}
						case 24:
						{
							qs.setCond(25, true);
							htmltext = "chaos_secretary_wendy_q0114_24a.html";
							break;
						}
						case 25:
						{
							htmltext = "chaos_secretary_wendy_q0114_24a.html";
							break;
						}
						case 26:
						{
							htmltext = "chaos_secretary_wendy_q0114_32c.html";
							break;
						}
					}
				}
				break;
			}
			case NEWYEAR:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 21:
						{
							htmltext = "head_blacksmith_newyear_q0114_01.html";
							break;
						}
						case 22:
						{
							htmltext = "head_blacksmith_newyear_q0114_03.html";
							break;
						}
					}
				}
				break;
			}
			case BOX:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 13:
						{
							htmltext = (talk == 1) ? "chaos_box2_q0114_02.html" : "chaos_box2_q0114_01.html";
							break;
						}
						case 14:
						{
							htmltext = "chaos_box2_q0114_04.html";
							break;
						}
						case 23:
						{
							htmltext = "chaos_box2_q0114_04b.html";
							break;
						}
						case 24:
						{
							htmltext = "chaos_box2_q0114_05z.html";
							break;
						}
					}
				}
				break;
			}
			case STONES:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 18:
						{
							htmltext = "pavel_atlanta_q0114_02.html";
							break;
						}
						case 19:
						{
							htmltext = "pavel_atlanta_q0114_03.html";
							break;
						}
						case 27:
						{
							htmltext = "pavel_atlanta_q0114_04.html";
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
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			final QuestState qs = getQuestState(player, false);
			if ((qs != null) && qs.isCond(17))
			{
				takeItems(player, DETCTOR, -1);
				giveItems(player, DETCTOR2, 1);
				qs.setCond(18, true);
				showOnScreenMsg(player, NpcStringId.THE_RADIO_SIGNAL_DETECTOR_IS_RESPONDING_A_SUSPICIOUS_PILE_OF_STONES_CATCHES_YOUR_EYE, 2, 4500);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(10) && (qs.getInt("spawned") == 1))
		{
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.THIS_ENEMY_IS_FAR_TOO_POWERFUL_FOR_ME_TO_FIGHT_I_MUST_WITHDRAW));
			qs.setCond(11, true);
			qs.unset("spawned");
			cancelScriptTimers("golem_despawn");
		}
	}
}
