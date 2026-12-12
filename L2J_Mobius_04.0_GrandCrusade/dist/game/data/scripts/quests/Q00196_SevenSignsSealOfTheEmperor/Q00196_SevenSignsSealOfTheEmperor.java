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
package quests.Q00196_SevenSignsSealOfTheEmperor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q00195_SevenSignsSecretRitualOfThePriests.Q00195_SevenSignsSecretRitualOfThePriests;

/**
 * Seven Signs, Seal of the Emperor (196)
 * @author Adry_85, Mobius
 */
public class Q00196_SevenSignsSealOfTheEmperor extends Quest
{
	// NPCs
	private static final int IASON_HEINE = 30969;
	private static final int MERCHANT_OF_MAMMON = 32584;
	private static final int SHUNAIMAN = 32586;
	private static final int WOOD = 32593;
	private static final int COURT_MAGICIAN = 32598;
	
	// Items
	private static final int ELMOREDEN_HOLY_WATER = 13808;
	private static final int COURT_MAGICIANS_MAGIC_STAFF = 13809;
	private static final int SEAL_OF_BINDING = 13846;
	private static final int SACRED_SWORD_OF_EINHASAD = 15310;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	private boolean isBusy = false;
	
	public Q00196_SevenSignsSealOfTheEmperor()
	{
		super(196);
		addFirstTalkId(MERCHANT_OF_MAMMON);
		addStartNpc(IASON_HEINE);
		addTalkId(IASON_HEINE, MERCHANT_OF_MAMMON, SHUNAIMAN, WOOD, COURT_MAGICIAN);
		registerQuestItems(ELMOREDEN_HOLY_WATER, COURT_MAGICIANS_MAGIC_STAFF, SEAL_OF_BINDING, SACRED_SWORD_OF_EINHASAD);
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
			case "iason_haine_q0196_04.htm":
			case "iason_haine_q0196_05.htm":
			case "iason_haine_q0196_06.htm":
			{
				htmltext = event;
				break;
			}
			case "iason_haine_q0196_08.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "ssq_mammon":
			{
				if (qs.isCond(1))
				{
					if (!isBusy)
					{
						isBusy = true;
						npc.setScriptValue(1);
						final Npc merchant = addSpawn(MERCHANT_OF_MAMMON, 109743, 219975, -3512, 0, false, 0, false);
						merchant.broadcastPacket(new NpcSay(merchant.getObjectId(), ChatType.NPC_GENERAL, merchant.getId(), NpcStringId.WHO_DARES_SUMMON_THE_MERCHANT_OF_MAMMON));
						htmltext = "iason_haine_q0196_09.html";
						startScriptTimer("DESPAWN", 120000, merchant);
					}
					else
					{
						htmltext = "iason_haine_q0196_11.html";
					}
				}
				break;
			}
			case "iason_haine_q0196_15.html":
			{
				if (qs.isCond(5))
				{
					htmltext = event;
				}
				break;
			}
			case "iason_haine_q0196_16.html":
			{
				if (qs.isCond(5))
				{
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "ssq_mammon_q0196_02.html":
			case "ssq_mammon_q0196_03.html":
			case "ssq_mammon_q0196_04.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "ssq_mammon_q0196_05.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
					cancelScriptTimers("DESPAWN");
					npc.deleteMe();
					isBusy = false;
				}
				break;
			}
			case "emperor_shumeimman_q0196_02.html":
			case "emperor_shumeimman_q0196_03.html":
			case "emperor_shumeimman_q0196_04.html":
			case "emperor_shumeimman_q0196_05a.html":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "emperor_shumeimman_q0196_06.html":
			{
				if (qs.isCond(3))
				{
					giveItems(player, ELMOREDEN_HOLY_WATER, 1);
					giveItems(player, SACRED_SWORD_OF_EINHASAD, 1);
					qs.setCond(4, true);
					player.sendPacket(SystemMessageId.BY_USING_THE_SKILL_OF_EINHASAD_S_HOLY_SWORD_DEFEAT_THE_EVIL_LILIMS);
					player.sendPacket(SystemMessageId.BY_USING_THE_HOLY_WATER_OF_EINHASAD_OPEN_THE_DOOR_POSSESSED_BY_THE_CURSE_OF_FLAMES);
					htmltext = event;
				}
				break;
			}
			case "emperor_shumeimman_q0196_10.html":
			case "emperor_shumeimman_q0196_11.html":
			case "emperor_shumeimman_q0196_12.html":
			{
				if (qs.isCond(4) && (getQuestItemsCount(player, SEAL_OF_BINDING) >= 4))
				{
					htmltext = event;
				}
				break;
			}
			case "emperor_shumeimman_q0196_13.html":
			{
				if (qs.isCond(4) && (getQuestItemsCount(player, SEAL_OF_BINDING) >= 4))
				{
					takeItems(player, -1, ELMOREDEN_HOLY_WATER, COURT_MAGICIANS_MAGIC_STAFF, SEAL_OF_BINDING, SACRED_SWORD_OF_EINHASAD);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "finish":
			{
				if (qs.isCond(6))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, 52518015, 5817677);
						qs.exitQuest(false, true);
						htmltext = "priest_wood_q0196_02.html";
					}
					else
					{
						htmltext = "level_check.html";
					}
				}
				break;
			}
			case "ssq_wizard_q0196_02.html":
			{
				if (qs.isCond(3) || qs.isCond(4))
				{
					giveItems(player, COURT_MAGICIANS_MAGIC_STAFF, 1);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc.getId() == MERCHANT_OF_MAMMON) && "DESPAWN".equals(event))
		{
			isBusy = false;
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.THE_ANCIENT_PROMISE_TO_THE_EMPEROR_HAS_BEEN_FULFILLED));
			npc.deleteMe();
		}
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "32584.htm";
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
				if (npc.getId() == IASON_HEINE)
				{
					qs = player.getQuestState(Q00195_SevenSignsSecretRitualOfThePriests.class.getSimpleName());
					htmltext = ((player.getLevel() >= MIN_LEVEL) && (qs != null) && qs.isCompleted()) ? "iason_haine_q0196_01.htm" : "iason_haine_q0196_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case IASON_HEINE:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "iason_haine_q0196_07.html";
								break;
							}
							case 2:
							{
								qs.setCond(3, true);
								npc.setScriptValue(0);
								htmltext = "iason_haine_q0196_12.html";
								break;
							}
							case 3:
							case 4:
							{
								htmltext = "iason_haine_q0196_13.html";
								break;
							}
							case 5:
							{
								htmltext = "iason_haine_q0196_14.html";
								break;
							}
							case 6:
							{
								htmltext = "iason_haine_q0196_16a.html";
								break;
							}
						}
						break;
					}
					case MERCHANT_OF_MAMMON:
					{
						if (qs.isCond(1))
						{
							if (npc.isScriptValue(0))
							{
								npc.setScriptValue(player.getObjectId());
							}
							
							htmltext = npc.isScriptValue(player.getObjectId()) ? "ssq_mammon_q0196_01.html" : "ssq_mammon_q0196_01a.html";
						}
						break;
					}
					case SHUNAIMAN:
					{
						switch (qs.getCond())
						{
							case 3:
							{
								htmltext = "emperor_shumeimman_q0196_01.html";
								break;
							}
							case 4:
							{
								if (getQuestItemsCount(player, SEAL_OF_BINDING) < 4)
								{
									if (hasQuestItems(player, ELMOREDEN_HOLY_WATER, SACRED_SWORD_OF_EINHASAD))
									{
										htmltext = "emperor_shumeimman_q0196_07.html";
									}
									else if (!hasQuestItems(player, ELMOREDEN_HOLY_WATER) && hasQuestItems(player, SACRED_SWORD_OF_EINHASAD))
									{
										htmltext = "emperor_shumeimman_q0196_08.html";
										giveItems(player, ELMOREDEN_HOLY_WATER, 1);
									}
									else if (hasQuestItems(player, ELMOREDEN_HOLY_WATER) && !hasQuestItems(player, SACRED_SWORD_OF_EINHASAD))
									{
										htmltext = "emperor_shumeimman_q0196_08.html";
										giveItems(player, SACRED_SWORD_OF_EINHASAD, 1);
									}
									
									player.sendPacket(SystemMessageId.BY_USING_THE_SKILL_OF_EINHASAD_S_HOLY_SWORD_DEFEAT_THE_EVIL_LILIMS);
									player.sendPacket(SystemMessageId.BY_USING_THE_HOLY_WATER_OF_EINHASAD_OPEN_THE_DOOR_POSSESSED_BY_THE_CURSE_OF_FLAMES);
								}
								else
								{
									htmltext = "emperor_shumeimman_q0196_09.html";
								}
								break;
							}
							case 5:
							{
								htmltext = "emperor_shumeimman_q0196_13a.html";
								break;
							}
						}
						break;
					}
					case WOOD:
					{
						if (qs.isCond(6))
						{
							htmltext = "priest_wood_q0196_01.html";
						}
						break;
					}
					case COURT_MAGICIAN:
					{
						if (qs.isCond(3) || qs.isCond(4))
						{
							htmltext = !hasQuestItems(player, COURT_MAGICIANS_MAGIC_STAFF) ? "ssq_wizard_q0196_01.html" : "ssq_wizard_q0196_03.html";
							player.sendPacket(SystemMessageId.BY_USING_THE_COURT_WIZARD_S_MAGIC_STAFF_OPEN_THE_DOOR_ON_WHICH_THE_MAGICIAN_S_BARRIER_IS_PLACED);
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
