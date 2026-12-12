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
package quests.Q00417_PathOfTheScavenger;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Path Of The Scavenger (417)
 * @author ivantotov, Mobius
 */
public class Q00417_PathOfTheScavenger extends Quest
{
	// NPCs
	private static final int WAREHOUSE_KEEPER_RAUT = 30316;
	private static final int TRADER_SHARI = 30517;
	private static final int TRADER_MION = 30519;
	private static final int COLLECTOR_PIPI = 30524;
	private static final int HEAD_BLACKSMITH_BRONK = 30525;
	private static final int PRIEST_OF_THE_EARTH_ZIMENF = 30538;
	private static final int MASTER_TOMA = 30556;
	private static final int TORAI = 30557;
	private static final int WAREHOUSE_CHIEF_YASENI = 31958;
	
	// Items
	private static final int PIPPIS_LETTER_OF_RECOMMENDATION = 1643;
	private static final int ROUTS_TELEPORT_SCROLL = 1644;
	private static final int SUCCUBUS_UNDIES = 1645;
	private static final int MIONS_LETTER = 1646;
	private static final int BRONKS_INGOT = 1647;
	private static final int SHARIS_AXE = 1648;
	private static final int ZIMENFS_POTION = 1649;
	private static final int BRONKS_PAY = 1650;
	private static final int SHARIS_PAY = 1651;
	private static final int ZIMENFS_PAY = 1652;
	private static final int BEAR_PICTURE = 1653;
	private static final int TARANTULA_PICTURE = 1654;
	private static final int HONEY_JAR = 1655;
	private static final int BEAD = 1656;
	private static final int BEAD_PARCEL = 1657;
	private static final int BEAD_PARCEL2 = 8543;
	
	// Reward
	private static final int RING_OF_RAVEN = 1642;
	
	// Monster
	private static final int HUNTER_TARANTULA = 20403;
	private static final int PLUNDER_TARANTULA = 20508;
	private static final int HUNTER_BEAR = 20777;
	
	// Quest Monster
	private static final int HONEY_BEAR = 27058;
	
	// Skill
	private static final int SPOIL = 254;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	private static final String FIRST_ATTACKER = "FIRST_ATTACKER";
	private static final String FLAG = "FLAG";
	
	public Q00417_PathOfTheScavenger()
	{
		super(417, "Path to become a Scavenger");
		addStartNpc(COLLECTOR_PIPI);
		addTalkId(COLLECTOR_PIPI, WAREHOUSE_KEEPER_RAUT, TRADER_MION, TRADER_SHARI, HEAD_BLACKSMITH_BRONK, PRIEST_OF_THE_EARTH_ZIMENF, MASTER_TOMA, TORAI, WAREHOUSE_CHIEF_YASENI);
		addAttackId(HUNTER_TARANTULA, PLUNDER_TARANTULA, HUNTER_BEAR, HONEY_BEAR);
		addKillId(HUNTER_TARANTULA, PLUNDER_TARANTULA, HUNTER_BEAR, HONEY_BEAR);
		registerQuestItems(PIPPIS_LETTER_OF_RECOMMENDATION, ROUTS_TELEPORT_SCROLL, SUCCUBUS_UNDIES, MIONS_LETTER, BRONKS_INGOT, SHARIS_AXE, ZIMENFS_POTION, BRONKS_PAY, SHARIS_PAY, ZIMENFS_PAY, BEAR_PICTURE, TARANTULA_PICTURE, HONEY_JAR, BEAD, BEAD_PARCEL, BEAD_PARCEL2);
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
			case "ACCEPT":
			{
				if (player.getPlayerClass() == PlayerClass.DWARVEN_FIGHTER)
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						if (hasQuestItems(player, RING_OF_RAVEN))
						{
							htmltext = "collector_pipi_q0417_04.htm";
						}
						else
						{
							qs.startQuest();
							qs.setMemoStateEx(1, 0);
							giveItems(player, PIPPIS_LETTER_OF_RECOMMENDATION, 1);
							htmltext = "collector_pipi_q0417_05.htm";
						}
					}
					else
					{
						htmltext = "collector_pipi_q0417_02.htm";
					}
				}
				else if (player.getPlayerClass() == PlayerClass.SCAVENGER)
				{
					htmltext = "collector_pipi_q0417_02a.htm";
				}
				else
				{
					htmltext = "collector_pipi_q0417_08.htm";
				}
				break;
			}
			case "collector_pipi_q0417_03.html":
			case "torai_q0417_02.html":
			case "trader_mion_q0417_06.html":
			{
				htmltext = event;
				break;
			}
			case "reply_1":
			{
				if (hasQuestItems(player, PIPPIS_LETTER_OF_RECOMMENDATION))
				{
					takeItems(player, PIPPIS_LETTER_OF_RECOMMENDATION, -1);
					switch (getRandom(3))
					{
						case 0:
						{
							giveItems(player, ZIMENFS_POTION, 1);
							htmltext = "trader_mion_q0417_02.html";
							break;
						}
						case 1:
						{
							giveItems(player, SHARIS_AXE, 1);
							htmltext = "trader_mion_q0417_03.html";
							break;
						}
						case 2:
						{
							giveItems(player, BRONKS_INGOT, 1);
							htmltext = "trader_mion_q0417_04.html";
							break;
						}
					}
				}
				break;
			}
			case "trader_mion_q0417_07.html":
			{
				qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 1);
				htmltext = event;
				break;
			}
			case "reply_2":
			{
				switch (getRandom(2))
				{
					case 0:
					{
						htmltext = "trader_mion_q0417_06.html";
						break;
					}
					case 1:
					{
						htmltext = "trader_mion_q0417_11.html";
						break;
					}
				}
				break;
			}
			case "reply_3":
			{
				if ((qs.getMemoStateEx(1) % 10) < 2)
				{
					qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 1);
					htmltext = "trader_mion_q0417_07.html";
				}
				else if (((qs.getMemoStateEx(1) % 10) == 2) && qs.isMemoState(0))
				{
					htmltext = "trader_mion_q0417_07.html";
				}
				else if (((qs.getMemoStateEx(1) % 10) == 2) && qs.isMemoState(1))
				{
					qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 1);
					htmltext = "trader_mion_q0417_09.html";
				}
				else if (((qs.getMemoStateEx(1) % 10) >= 3) && qs.isMemoState(1))
				{
					giveItems(player, MIONS_LETTER, 1);
					takeItems(player, SHARIS_AXE, -1);
					takeItems(player, ZIMENFS_POTION, -1);
					takeItems(player, BRONKS_INGOT, -1);
					qs.setCond(4, true);
					htmltext = "trader_mion_q0417_10.html";
				}
				break;
			}
			case "reply_4":
			{
				takeItems(player, ZIMENFS_PAY, -1);
				takeItems(player, SHARIS_PAY, -1);
				takeItems(player, BRONKS_PAY, -1);
				switch (getRandom(3))
				{
					case 0:
					{
						giveItems(player, ZIMENFS_POTION, 1);
						htmltext = "trader_mion_q0417_02.html";
						break;
					}
					case 1:
					{
						giveItems(player, SHARIS_AXE, 1);
						htmltext = "trader_mion_q0417_03.html";
						break;
					}
					case 2:
					{
						giveItems(player, BRONKS_INGOT, 1);
						htmltext = "trader_mion_q0417_04.html";
						break;
					}
				}
				break;
			}
			case "master_toma_q0417_05b.html":
			{
				if (hasQuestItems(player, TARANTULA_PICTURE) && (getQuestItemsCount(player, BEAD) >= 20))
				{
					takeItems(player, TARANTULA_PICTURE, -1);
					takeItems(player, BEAD, -1);
					giveItems(player, BEAD_PARCEL, 1);
					qs.setCond(9, true);
					htmltext = event;
				}
				break;
			}
			case "master_toma_q0417_06b.html":
			{
				if (hasQuestItems(player, TARANTULA_PICTURE) && (getQuestItemsCount(player, BEAD) >= 20))
				{
					takeItems(player, TARANTULA_PICTURE, -1);
					takeItems(player, BEAD, -1);
					giveItems(player, BEAD_PARCEL2, 1);
					qs.setMemoState(2);
					qs.setCond(12, true);
					htmltext = event;
				}
				break;
			}
			case "raut_q0417_02.html":
			{
				if (hasQuestItems(player, BEAD_PARCEL))
				{
					takeItems(player, BEAD_PARCEL, -1);
					giveItems(player, ROUTS_TELEPORT_SCROLL, 1);
					qs.setCond(10, true);
					htmltext = event;
				}
				break;
			}
			case "raut_q0417_03.html":
			{
				if (hasQuestItems(player, BEAD_PARCEL))
				{
					giveItems(player, ROUTS_TELEPORT_SCROLL, 1);
					takeItems(player, BEAD_PARCEL, -1);
					qs.setCond(10, true);
					htmltext = event;
				}
				break;
			}
			case "torai_q0417_03.html":
			{
				if (hasQuestItems(player, ROUTS_TELEPORT_SCROLL))
				{
					takeItems(player, ROUTS_TELEPORT_SCROLL, -1);
					giveItems(player, SUCCUBUS_UNDIES, 1);
					qs.setCond(11, true);
					npc.deleteMe();
					htmltext = event;
				}
				break;
			}
			case "warehouse_chief_yaseni_q0417_02.html":
			{
				if (qs.isMemoState(2) && hasQuestItems(player, BEAD_PARCEL2))
				{
					giveAdena(player, 163800, true);
					giveItems(player, RING_OF_RAVEN, 1);
					final int level = player.getLevel();
					if (level >= 20)
					{
						addExpAndSp(player, 320534, 35412);
					}
					else if (level == 19)
					{
						addExpAndSp(player, 456128, 42110);
					}
					else
					{
						addExpAndSp(player, 591724, 48808);
					}
					
					qs.exitQuest(false, true);
					player.sendPacket(new SocialAction(player.getObjectId(), 3));
					htmltext = event;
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
		if (qs.isCreated() || qs.isCompleted())
		{
			if (npc.getId() == COLLECTOR_PIPI)
			{
				htmltext = "collector_pipi_q0417_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case COLLECTOR_PIPI:
				{
					if (hasQuestItems(player, PIPPIS_LETTER_OF_RECOMMENDATION))
					{
						htmltext = "collector_pipi_q0417_06.html";
					}
					else
					{
						htmltext = "collector_pipi_q0417_07.html";
					}
					break;
				}
				case TRADER_MION:
				{
					if (hasQuestItems(player, PIPPIS_LETTER_OF_RECOMMENDATION))
					{
						qs.setCond(2, true);
						htmltext = "trader_mion_q0417_01.html";
					}
					else if ((getQuestItemsCount(player, SHARIS_AXE) + getQuestItemsCount(player, BRONKS_INGOT) + getQuestItemsCount(player, ZIMENFS_POTION)) >= 1)
					{
						if ((qs.getMemoStateEx(1) % 10) == 0)
						{
							htmltext = "trader_mion_q0417_05.html";
						}
						else if ((qs.getMemoStateEx(1) % 10) > 0)
						{
							htmltext = "trader_mion_q0417_08.html";
						}
					}
					else if ((getQuestItemsCount(player, SHARIS_PAY) + getQuestItemsCount(player, BRONKS_PAY) + getQuestItemsCount(player, ZIMENFS_PAY)) >= 1)
					{
						if (qs.getMemoStateEx(1) < 50)
						{
							htmltext = "trader_mion_q0417_12.html";
						}
						else
						{
							giveItems(player, MIONS_LETTER, 1);
							takeItems(player, SHARIS_PAY, -1);
							takeItems(player, ZIMENFS_PAY, -1);
							takeItems(player, BRONKS_PAY, -1);
							qs.setCond(4, true);
							htmltext = "trader_mion_q0417_15.html";
						}
					}
					else if (hasQuestItems(player, MIONS_LETTER))
					{
						htmltext = "trader_mion_q0417_13.html";
					}
					else if (hasAtLeastOneQuestItem(player, BEAR_PICTURE, TARANTULA_PICTURE, BEAD_PARCEL, ROUTS_TELEPORT_SCROLL, SUCCUBUS_UNDIES))
					{
						htmltext = "trader_mion_q0417_14.html";
					}
					break;
				}
				case TRADER_SHARI:
				{
					if (hasQuestItems(player, SHARIS_AXE))
					{
						if (qs.getMemoStateEx(1) < 20)
						{
							takeItems(player, SHARIS_AXE, -1);
							giveItems(player, SHARIS_PAY, 1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							htmltext = "trader_chali_q0417_01.html";
						}
						else
						{
							takeItems(player, SHARIS_AXE, -1);
							giveItems(player, SHARIS_PAY, 1);
							qs.setMemoState(1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							qs.setCond(3, true);
							htmltext = "trader_chali_q0417_02.html";
						}
					}
					else if (hasQuestItems(player, SHARIS_PAY))
					{
						htmltext = "trader_chali_q0417_03.html";
					}
					break;
				}
				case HEAD_BLACKSMITH_BRONK:
				{
					if (hasQuestItems(player, BRONKS_INGOT))
					{
						if (qs.getMemoStateEx(1) < 20)
						{
							takeItems(player, BRONKS_INGOT, -1);
							giveItems(player, BRONKS_PAY, 1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							htmltext = "head_blacksmith_bronk_q0417_01.html";
						}
						else
						{
							takeItems(player, BRONKS_INGOT, -1);
							giveItems(player, BRONKS_PAY, 1);
							qs.setMemoState(1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							qs.setCond(3, true);
							htmltext = "head_blacksmith_bronk_q0417_02.html";
						}
					}
					else if (hasQuestItems(player, BRONKS_PAY))
					{
						htmltext = "head_blacksmith_bronk_q0417_03.html";
					}
					break;
				}
				case PRIEST_OF_THE_EARTH_ZIMENF:
				{
					if (hasQuestItems(player, ZIMENFS_POTION))
					{
						if (qs.getMemoStateEx(1) < 20)
						{
							takeItems(player, ZIMENFS_POTION, -1);
							giveItems(player, ZIMENFS_PAY, 1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							htmltext = "zimenf_priest_of_earth_q0417_01.html";
						}
						else
						{
							takeItems(player, ZIMENFS_POTION, -1);
							giveItems(player, ZIMENFS_PAY, 1);
							qs.setMemoState(1);
							qs.setMemoStateEx(1, qs.getMemoStateEx(1) + 10);
							qs.setCond(3, true);
							htmltext = "zimenf_priest_of_earth_q0417_02.html";
						}
					}
					else if (hasQuestItems(player, ZIMENFS_PAY))
					{
						htmltext = "zimenf_priest_of_earth_q0417_03.html";
					}
					break;
				}
				case MASTER_TOMA:
				{
					if (hasQuestItems(player, MIONS_LETTER))
					{
						takeItems(player, MIONS_LETTER, -1);
						giveItems(player, BEAR_PICTURE, 1);
						qs.setCond(5, true);
						qs.set(FLAG, 0);
						htmltext = "master_toma_q0417_01.html";
					}
					else if (hasQuestItems(player, BEAR_PICTURE))
					{
						if (getQuestItemsCount(player, HONEY_JAR) < 5)
						{
							htmltext = "master_toma_q0417_02.html";
						}
						else
						{
							takeItems(player, BEAR_PICTURE, -1);
							giveItems(player, TARANTULA_PICTURE, 1);
							takeItems(player, HONEY_JAR, -1);
							qs.setCond(7, true);
							htmltext = "master_toma_q0417_03.html";
						}
					}
					else if (hasQuestItems(player, TARANTULA_PICTURE))
					{
						if (getQuestItemsCount(player, BEAD) < 20)
						{
							htmltext = "master_toma_q0417_04.html";
						}
						else
						{
							htmltext = "master_toma_q0417_05a.html";
						}
					}
					else if (hasQuestItems(player, BEAD_PARCEL) && !hasQuestItems(player, BEAD_PARCEL2))
					{
						htmltext = "master_toma_q0417_06a.html";
					}
					else if (hasQuestItems(player, BEAD_PARCEL2) && !hasQuestItems(player, BEAD_PARCEL) && qs.isMemoState(2))
					{
						htmltext = "master_toma_q0417_06c.html";
					}
					else if (hasAtLeastOneQuestItem(player, ROUTS_TELEPORT_SCROLL, SUCCUBUS_UNDIES))
					{
						htmltext = "master_toma_q0417_07.html";
					}
					break;
				}
				case WAREHOUSE_KEEPER_RAUT:
				{
					if (hasQuestItems(player, BEAD_PARCEL))
					{
						htmltext = "raut_q0417_01.html";
					}
					else if (hasQuestItems(player, ROUTS_TELEPORT_SCROLL))
					{
						htmltext = "raut_q0417_04.html";
					}
					else if (hasQuestItems(player, SUCCUBUS_UNDIES))
					{
						giveAdena(player, 81900, true);
						giveItems(player, RING_OF_RAVEN, 1);
						final int level = player.getLevel();
						if (level >= 20)
						{
							addExpAndSp(player, 160267, 17706);
						}
						else if (level == 19)
						{
							addExpAndSp(player, 228064, 21055);
						}
						else
						{
							addExpAndSp(player, 295862, 24404);
						}
						
						qs.exitQuest(false, true);
						player.sendPacket(new SocialAction(player.getObjectId(), 3));
						htmltext = "raut_q0417_05.html";
					}
					break;
				}
				case TORAI:
				{
					if (hasQuestItems(player, ROUTS_TELEPORT_SCROLL))
					{
						htmltext = "torai_q0417_01.html";
					}
					break;
				}
				case WAREHOUSE_CHIEF_YASENI:
				{
					if (hasQuestItems(player, BEAD_PARCEL2) && !hasQuestItems(player, BEAD_PARCEL) && qs.isMemoState(2))
					{
						htmltext = "warehouse_chief_yaseni_q0417_01.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final QuestState qs = getQuestState(attacker, false);
		if ((qs != null) && qs.isStarted())
		{
			switch (npc.getId())
			{
				case HUNTER_BEAR:
				{
					switch (npc.getScriptValue())
					{
						case 0:
						{
							npc.setScriptValue(1);
							npc.getVariables().set(FIRST_ATTACKER, attacker.getObjectId());
							break;
						}
						case 1:
						{
							if (npc.getVariables().getInt(FIRST_ATTACKER) != attacker.getObjectId())
							{
								npc.setScriptValue(2);
							}
							break;
						}
					}
					break;
				}
				case HUNTER_TARANTULA:
				case PLUNDER_TARANTULA:
				case HONEY_BEAR:
				{
					if (npc.isScriptValue(0))
					{
						npc.setScriptValue(1);
						npc.getVariables().set(FIRST_ATTACKER, attacker.getObjectId());
					}
					
					if ((skill != null) && (skill.getId() == SPOIL))
					{
						npc.setScriptValue(2);
					}
					break;
				}
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true) && npc.isAttackable())
		{
			final boolean firstAttacker = (killer.getObjectId() == npc.getVariables().getInt(FIRST_ATTACKER));
			switch (npc.getId())
			{
				case HUNTER_BEAR:
				{
					if (npc.isScriptValue(1) && firstAttacker && hasQuestItems(killer, BEAR_PICTURE) && (getQuestItemsCount(killer, HONEY_JAR) < 5))
					{
						// Retail rolls this inclusively and from the very first kill, so a fresh tally is already worth one percent.
						final int flag = qs.getInt(FLAG);
						if (getRandom(100) <= (20 * flag))
						{
							addSpawn(HONEY_BEAR, npc, true, 0, true);
							qs.set(FLAG, 0);
						}
						else
						{
							qs.set(FLAG, flag + 1);
						}
					}
					break;
				}
				case HONEY_BEAR:
				{
					if (npc.isScriptValue(2) && firstAttacker && npc.asAttackable().isSpoiled() && hasQuestItems(killer, BEAR_PICTURE) && giveItemRandomly(killer, npc, HONEY_JAR, 1, 5, 1, true))
					{
						qs.setCond(6);
					}
					break;
				}
				case HUNTER_TARANTULA:
				case PLUNDER_TARANTULA:
				{
					if (npc.isScriptValue(2) && firstAttacker && npc.asAttackable().isSpoiled() && hasQuestItems(killer, TARANTULA_PICTURE) && giveItemRandomly(killer, npc, BEAD, 1, 20, 1, true))
					{
						qs.setCond(8);
					}
					break;
				}
			}
		}
	}
}
