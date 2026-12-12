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
package quests.Q00171_ActsOfEvil;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Acts Of Evil (171)
 * @author ivantotov, Mobius
 */
public class Q00171_ActsOfEvil extends Quest
{
	// NPCs
	private static final int TRADER_ARODIN = 30207;
	private static final int GUARD_ALVAH = 30381;
	private static final int TYRA = 30420;
	private static final int NETI = 30425;
	private static final int TRADER_ROLENTO = 30437;
	private static final int TUREK_CHIEF_BURAI = 30617;
	
	// Items
	private static final int BLADE_MOLD = 4239;
	private static final int TYRAS_BILL = 4240;
	private static final int RANGERS_REPORT1 = 4241;
	private static final int RANGERS_REPORT2 = 4242;
	private static final int RANGERS_REPORT3 = 4243;
	private static final int RANGERS_REPORT4 = 4244;
	private static final int WEAPONS_TRADE_CONTRACT = 4245;
	private static final int ATTACK_DIRECTIVES = 4246;
	private static final int CERTIFICATE_OF_THE_SILVER_GUILD = 4247;
	private static final int ROLENTOS_CARGOBOX = 4248;
	private static final int OL_MAHUM_CAPTAINS_HEAD = 4249;
	
	// Monster
	private static final int TUMRAN_BUGBEAR = 20062;
	private static final int TUMRAN_BUGBEAR_WARRIOR = 20064;
	private static final int OL_MAHUM_CAPTAIN = 20066;
	private static final int OL_MAHUM_GENERAL = 20438;
	private static final int TUREK_ORC_ARCHER = 20496;
	private static final int TUREK_ORC_SKIRMISHER = 20497;
	private static final int TUREK_ORC_SUPPLIER = 20498;
	private static final int TUREK_ORC_FOOTMAN = 20499;
	
	// Quest Monster
	private static final int OL_MAHUM_SUPPORT_TROOP = 27190;
	
	// Misc
	private static final int MIN_LEVEL = 27;
	
	public Q00171_ActsOfEvil()
	{
		super(171);
		addStartNpc(GUARD_ALVAH);
		addTalkId(GUARD_ALVAH, TRADER_ARODIN, TYRA, NETI, TRADER_ROLENTO, TUREK_CHIEF_BURAI);
		addKillId(TUMRAN_BUGBEAR, TUMRAN_BUGBEAR_WARRIOR, OL_MAHUM_CAPTAIN, OL_MAHUM_GENERAL, TUREK_ORC_ARCHER, TUREK_ORC_SKIRMISHER, TUREK_ORC_SUPPLIER, TUREK_ORC_FOOTMAN, OL_MAHUM_SUPPORT_TROOP);
		addSpawnId(OL_MAHUM_SUPPORT_TROOP);
		registerQuestItems(BLADE_MOLD, TYRAS_BILL, RANGERS_REPORT1, RANGERS_REPORT2, RANGERS_REPORT3, RANGERS_REPORT4, WEAPONS_TRADE_CONTRACT, ATTACK_DIRECTIVES, CERTIFICATE_OF_THE_SILVER_GUILD, ROLENTOS_CARGOBOX, OL_MAHUM_CAPTAINS_HEAD);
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
			case "guard_alvah_q0171_03.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "guard_alvah_q0171_07.html":
			{
				if (!qs.isMemoState(4))
				{
					break;
				}
				
				qs.setMemoState(5);
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "guard_alvah_q0171_12.html":
			{
				if (!qs.isMemoState(6) || !hasQuestItems(player, WEAPONS_TRADE_CONTRACT, ATTACK_DIRECTIVES))
				{
					break;
				}
				
				qs.setMemoState(7);
				qs.setCond(7, true);
				htmltext = event;
				break;
			}
			case "trader_rolento_q0171_04.html":
			{
				if (!qs.isMemoState(8) || !hasQuestItems(player, WEAPONS_TRADE_CONTRACT))
				{
					break;
				}
				
				takeItems(player, WEAPONS_TRADE_CONTRACT, -1);
				giveItems(player, CERTIFICATE_OF_THE_SILVER_GUILD, 1);
				giveItems(player, ROLENTOS_CARGOBOX, 1);
				qs.setMemoState(9);
				qs.setCond(9, true);
				htmltext = event;
				break;
			}
			case "trader_arodin_q0171_01a.html":
			case "trader_rolento_q0171_02.html":
			case "trader_rolento_q0171_03.html":
			case "turek_chief_burai_q0171_03.html":
			case "turek_chief_burai_q0171_04.html":
			{
				htmltext = event;
				break;
			}
			case "turek_chief_burai_q0171_05.html":
			{
				if (!qs.isMemoState(9) || !hasQuestItems(player, ATTACK_DIRECTIVES, CERTIFICATE_OF_THE_SILVER_GUILD, ROLENTOS_CARGOBOX))
				{
					break;
				}
				
				takeItems(player, ATTACK_DIRECTIVES, -1);
				takeItems(player, CERTIFICATE_OF_THE_SILVER_GUILD, -1);
				takeItems(player, ROLENTOS_CARGOBOX, -1);
				qs.setMemoState(10);
				qs.setCond(10, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ("DESPAWN".equals(event))
		{
			if (npc != null)
			{
				npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.YOU_SHOULD_CONSIDER_GOING_BACK));
				npc.deleteMe();
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int memoState = qs.getMemoState();
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == GUARD_ALVAH)
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "guard_alvah_q0171_01.htm";
				}
				else
				{
					htmltext = "guard_alvah_q0171_02.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case GUARD_ALVAH:
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "guard_alvah_q0171_04.html";
							break;
						}
						case 2:
						case 3:
						{
							htmltext = "guard_alvah_q0171_05.html";
							break;
						}
						case 4:
						{
							htmltext = "guard_alvah_q0171_06.html";
							break;
						}
						case 5:
						{
							if (hasQuestItems(player, RANGERS_REPORT1, RANGERS_REPORT2, RANGERS_REPORT3, RANGERS_REPORT4))
							{
								takeItems(player, RANGERS_REPORT1, -1);
								takeItems(player, RANGERS_REPORT2, -1);
								takeItems(player, RANGERS_REPORT3, -1);
								takeItems(player, RANGERS_REPORT4, -1);
								qs.setMemoState(6);
								qs.setCond(6, true);
								htmltext = "guard_alvah_q0171_09.html";
							}
							else
							{
								htmltext = "guard_alvah_q0171_08.html";
							}
							break;
						}
						case 6:
						{
							if (hasQuestItems(player, WEAPONS_TRADE_CONTRACT, ATTACK_DIRECTIVES))
							{
								htmltext = "guard_alvah_q0171_11.html";
							}
							else
							{
								htmltext = "guard_alvah_q0171_10.html";
							}
							break;
						}
						case 7:
						{
							htmltext = "guard_alvah_q0171_13.html";
							break;
						}
						case 8:
						{
							htmltext = "guard_alvah_q0171_14.html";
							break;
						}
						case 9:
						{
							htmltext = "guard_alvah_q0171_15.html";
							break;
						}
						case 10:
						{
							htmltext = "guard_alvah_q0171_16.html";
							break;
						}
						case 11:
						{
							giveAdena(player, 95000, true);
							addExpAndSp(player, 159820, 9182);
							htmltext = "guard_alvah_q0171_17.html";
							qs.exitQuest(false, true);
							break;
						}
					}
					break;
				}
				case TRADER_ARODIN:
				{
					if (memoState == 1)
					{
						qs.setMemoState(2);
						qs.setCond(2, true);
						htmltext = "trader_arodin_q0171_01.html";
					}
					else if (memoState == 2)
					{
						if (getQuestItemsCount(player, BLADE_MOLD) < 20)
						{
							htmltext = "trader_arodin_q0171_02.html";
						}
						else
						{
							htmltext = "trader_arodin_q0171_03.html";
						}
					}
					else if (memoState == 3)
					{
						takeItems(player, TYRAS_BILL, -1);
						qs.setMemoState(4);
						qs.setCond(4, true);
						htmltext = "trader_arodin_q0171_04.html";
					}
					else if (memoState >= 4)
					{
						htmltext = "trader_arodin_q0171_05.html";
					}
					break;
				}
				case TYRA:
				{
					if (memoState == 2)
					{
						if (getQuestItemsCount(player, BLADE_MOLD) < 20)
						{
							htmltext = "tweety_q0171_01.html";
						}
						else
						{
							takeItems(player, BLADE_MOLD, -1);
							giveItems(player, TYRAS_BILL, 1);
							qs.setMemoState(3);
							qs.setCond(3, true);
							htmltext = "tweety_q0171_02.html";
						}
					}
					else if (memoState == 3)
					{
						htmltext = "tweety_q0171_03.html";
					}
					else if (memoState >= 4)
					{
						htmltext = "tweety_q0171_04.html";
					}
					break;
				}
				case NETI:
				{
					if (memoState == 7)
					{
						qs.setMemoState(8);
						qs.setCond(8, true);
						htmltext = "neti_q0171_01.html";
					}
					else if (memoState == 8)
					{
						htmltext = "neti_q0171_02.html";
					}
					else if (memoState >= 9)
					{
						htmltext = "neti_q0171_03.html";
					}
					break;
				}
				case TRADER_ROLENTO:
				{
					if (memoState == 8)
					{
						htmltext = "trader_rolento_q0171_02.html";
					}
					else if (memoState == 9)
					{
						htmltext = "trader_rolento_q0171_05.html";
					}
					else if (memoState >= 10)
					{
						htmltext = "trader_rolento_q0171_06.html";
					}
					break;
				}
				case TUREK_CHIEF_BURAI:
				{
					if (memoState < 9)
					{
						htmltext = "turek_chief_burai_q0171_01.html";
					}
					else if (memoState == 9)
					{
						htmltext = "turek_chief_burai_q0171_02.html";
					}
					else if (memoState == 10)
					{
						if (getQuestItemsCount(player, OL_MAHUM_CAPTAINS_HEAD) < 30)
						{
							htmltext = "turek_chief_burai_q0171_06.html";
						}
						else
						{
							giveAdena(player, 8000, true);
							takeItems(player, OL_MAHUM_CAPTAINS_HEAD, -1);
							qs.setMemoState(11);
							qs.setCond(11, true);
							htmltext = "turek_chief_burai_q0171_07.html";
						}
					}
					else if (memoState == 11)
					{
						htmltext = "turek_chief_burai_q0171_08.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == GUARD_ALVAH)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("DESPAWN", 200000, npc);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		switch (npc.getId())
		{
			case TUMRAN_BUGBEAR:
			case TUMRAN_BUGBEAR_WARRIOR:
			{
				if (qs.isMemoState(5))
				{
					if (!hasQuestItems(killer, RANGERS_REPORT1))
					{
						giveItems(killer, RANGERS_REPORT1, 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					else if (hasQuestItems(killer, RANGERS_REPORT1) && !hasQuestItems(killer, RANGERS_REPORT2))
					{
						if (getRandom(100) <= 19)
						{
							giveItems(killer, RANGERS_REPORT2, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					else if (hasQuestItems(killer, RANGERS_REPORT1, RANGERS_REPORT2) && !hasQuestItems(killer, RANGERS_REPORT3))
					{
						if (getRandom(100) <= 19)
						{
							giveItems(killer, RANGERS_REPORT3, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					else if (hasQuestItems(killer, RANGERS_REPORT1, RANGERS_REPORT2, RANGERS_REPORT3) && !hasQuestItems(killer, RANGERS_REPORT4))
					{
						if (getRandom(100) <= 19)
						{
							giveItems(killer, RANGERS_REPORT4, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
				}
				break;
			}
			case OL_MAHUM_CAPTAIN:
			{
				if (qs.isMemoState(10) && (getQuestItemsCount(killer, OL_MAHUM_CAPTAINS_HEAD) < 30) && (getRandom(100) <= 49))
				{
					giveItems(killer, OL_MAHUM_CAPTAINS_HEAD, 1);
					if (getQuestItemsCount(killer, OL_MAHUM_CAPTAINS_HEAD) >= 30)
					{
						playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					}
					else
					{
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case OL_MAHUM_GENERAL:
			{
				if (qs.isMemoState(6) && (getRandom(100) <= 9))
				{
					if (!hasQuestItems(killer, WEAPONS_TRADE_CONTRACT))
					{
						giveItems(killer, WEAPONS_TRADE_CONTRACT, 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					
					if (!hasQuestItems(killer, ATTACK_DIRECTIVES))
					{
						giveItems(killer, ATTACK_DIRECTIVES, 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case TUREK_ORC_ARCHER:
			{
				if (qs.isMemoState(2) && (getQuestItemsCount(killer, BLADE_MOLD) < 20))
				{
					if (getRandom(100) < 53)
					{
						giveItems(killer, BLADE_MOLD, 1);
						if (getQuestItemsCount(killer, BLADE_MOLD) >= 20)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					
					final long molds = getQuestItemsCount(killer, BLADE_MOLD);
					if (molds == 5)
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
					
					if ((molds >= 10) && (getRandom(100) <= 24))
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
				}
				break;
			}
			case TUREK_ORC_SKIRMISHER:
			{
				if (qs.isMemoState(2) && (getQuestItemsCount(killer, BLADE_MOLD) < 20))
				{
					if (getRandom(100) < 55)
					{
						giveItems(killer, BLADE_MOLD, 1);
						if (getQuestItemsCount(killer, BLADE_MOLD) >= 20)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					
					final long molds = getQuestItemsCount(killer, BLADE_MOLD);
					if (molds == 5)
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
					
					if ((molds >= 10) && (getRandom(100) <= 24))
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
				}
				break;
			}
			case TUREK_ORC_SUPPLIER:
			{
				if (qs.isMemoState(2) && (getQuestItemsCount(killer, BLADE_MOLD) < 20))
				{
					if (getRandom(100) < 51)
					{
						giveItems(killer, BLADE_MOLD, 1);
						if (getQuestItemsCount(killer, BLADE_MOLD) >= 20)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					
					final long molds = getQuestItemsCount(killer, BLADE_MOLD);
					if (molds == 5)
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
					
					if ((molds >= 10) && (getRandom(100) <= 24))
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
				}
				break;
			}
			case TUREK_ORC_FOOTMAN:
			{
				if (qs.isMemoState(2) && (getQuestItemsCount(killer, BLADE_MOLD) < 20))
				{
					if (getRandom(2) < 1)
					{
						giveItems(killer, BLADE_MOLD, 1);
						if (getQuestItemsCount(killer, BLADE_MOLD) >= 20)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					
					final long molds = getQuestItemsCount(killer, BLADE_MOLD);
					if (molds == 5)
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
					
					if ((molds >= 10) && (getRandom(100) <= 24))
					{
						addAttackDesire(addSpawn(OL_MAHUM_SUPPORT_TROOP, npc, true, 0, false), killer);
					}
				}
				break;
			}
		}
	}
}
