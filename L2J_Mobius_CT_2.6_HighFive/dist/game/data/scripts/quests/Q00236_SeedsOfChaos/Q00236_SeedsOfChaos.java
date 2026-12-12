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
package quests.Q00236_SeedsOfChaos;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00025_HidingBehindTheTruth.Q00025_HidingBehindTheTruth;

/**
 * Seeds Of Chaos (236)
 * @author ivantotov, Mobius
 */
public class Q00236_SeedsOfChaos extends Quest
{
	// NPCs
	private static final int KURSTIN = 31387;
	private static final int MYSTERIOU_WIZARD = 31522;
	private static final int HIERARCH_KEKROPUS = 32138;
	private static final int VICE_HIERARCH_MAO = 32190;
	private static final int KATENAR = 32235;
	private static final int HARKILGAMED = 32236;
	private static final int RODENPICULA = 32237;
	private static final int ROCK = 32238;
	private static final int MOTHER_NORNIL = 32239;
	private static final int KATENAR_A = 32332;
	private static final int KATENAR_B = 32333;
	private static final int HARKILGAMED_A = 32334;
	
	// Items
	private static final int STAR_OF_DESTINY = 5011;
	private static final int SHINING_MEDALLION = 9743;
	private static final int BLOOD_JEWEL = 9744;
	private static final int BLACK_ECHO_CRYSTAL = 9745;
	
	// Reward
	private static final int SCROLL_ENCHANT_WEAPON_A_GRADE = 729;
	
	// Monster
	private static final int NEEDLE_STAKATO_DRONE = 21516;
	private static final int SHOUT_OF_SPLENDOR = 21532;
	private static final int ALLIANCE_OF_SPLENDOR = 21533;
	private static final int ALLIANCE_OF_SPLENDOR_1 = 21534;
	private static final int SIGNET_OF_SPLENDOR = 21535;
	private static final int CROWN_OF_SPLENDOR = 21536;
	private static final int FANG_OF_SPLENDOR = 21537;
	private static final int FANG_OF_SPLENDOR_1 = 21538;
	private static final int WAILINGOF_SPLENDOR = 21539;
	private static final int WAILINGOF_SPLENDOR_1 = 21540;
	private static final int VAMPIRE_WIZARD = 21588;
	private static final int VAMPIRE_WIZARD_A = 21589;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q00236_SeedsOfChaos()
	{
		super(236);
		addStartNpc(HIERARCH_KEKROPUS);
		addTalkId(HIERARCH_KEKROPUS, KURSTIN, MYSTERIOU_WIZARD, VICE_HIERARCH_MAO, KATENAR, HARKILGAMED, RODENPICULA, ROCK, MOTHER_NORNIL, KATENAR_A, KATENAR_B, HARKILGAMED_A);
		addKillId(NEEDLE_STAKATO_DRONE, SHOUT_OF_SPLENDOR, ALLIANCE_OF_SPLENDOR, ALLIANCE_OF_SPLENDOR_1, SIGNET_OF_SPLENDOR, CROWN_OF_SPLENDOR, FANG_OF_SPLENDOR, FANG_OF_SPLENDOR_1, WAILINGOF_SPLENDOR, WAILINGOF_SPLENDOR_1, VAMPIRE_WIZARD, VAMPIRE_WIZARD_A);
		addSpawnId(KATENAR, HARKILGAMED, KATENAR_A, KATENAR_B, HARKILGAMED_A);
		registerQuestItems(SHINING_MEDALLION, BLOOD_JEWEL, BLACK_ECHO_CRYSTAL);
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
			case "kekrops_q0236_04.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (player.getRace() == Race.KAMAEL) && hasQuestItems(player, STAR_OF_DESTINY))
				{
					qs.setMemoState(1);
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "kekrops_q0236_03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (player.getRace() == Race.KAMAEL) && hasQuestItems(player, STAR_OF_DESTINY))
				{
					htmltext = event;
				}
				break;
			}
			case "kekrops_q0236_12.html":
			{
				if (qs.isMemoState(30))
				{
					qs.setMemoState(40);
					qs.setCond(15, true);
					htmltext = event;
				}
				break;
			}
			case "day_kurstin_q0236_03.html":
			{
				if (qs.isMemoState(11))
				{
					takeItems(player, BLOOD_JEWEL, -1);
					qs.setMemoState(12);
					htmltext = event;
				}
				break;
			}
			case "day_kurstin_q0236_05a.html":
			{
				if (qs.isMemoState(12))
				{
					final QuestState q25 = player.getQuestState(Q00025_HidingBehindTheTruth.class.getSimpleName());
					if ((q25 != null) && q25.isCompleted())
					{
						htmltext = event;
					}
					else
					{
						htmltext = "day_kurstin_q0236_05b.html";
					}
				}
				break;
			}
			case "day_kurstin_q0236_10.html":
			{
				if (qs.isMemoState(12))
				{
					qs.setMemoState(20);
					qs.setMemoStateEx(1, 1);
					qs.setCond(11, true);
					htmltext = event;
				}
				else if (qs.isMemoState(20) && (qs.getMemoStateEx(1) == 1))
				{
					htmltext = event;
				}
				break;
			}
			case "shadow_hardin_q0236_04a.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "shadow_hardin_q0236_05a.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "shadow_hardin_q0236_05b.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(3);
					qs.setMemoStateEx(1, 0);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "shadow_hardin_q0236_09a.html":
			{
				if (qs.isMemoState(2) && hasQuestItems(player, BLACK_ECHO_CRYSTAL))
				{
					takeItems(player, BLACK_ECHO_CRYSTAL, -1);
					qs.setMemoState(6);
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "shadow_hardin_q0236_12a.html":
			{
				if (qs.isMemoState(6))
				{
					if (!npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc.getVariables().set("SPAWNED", true);
						npc.getVariables().set("PLAYER_ID", player.getObjectId());
						final Npc katenar = addSpawn(KATENAR, player.getX() + 10, player.getY() + 10, player.getZ(), +10, false, 0);
						katenar.getVariables().set("npc0", npc);
						katenar.getVariables().set("player0", player);
						htmltext = event;
					}
					else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
					{
						htmltext = "shadow_hardin_q0236_13a.html";
					}
					else
					{
						htmltext = "shadow_hardin_q0236_14a.html";
					}
				}
				break;
			}
			case "shadow_hardin_q0236_09b.html":
			{
				if (qs.isMemoState(3) && (qs.getMemoStateEx(1) == 2))
				{
					if (!npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc.getVariables().set("SPAWNED", true);
						npc.getVariables().set("PLAYER_ID", player.getObjectId());
						final Npc katenar = addSpawn(KATENAR_A, player.getX() + 10, player.getY() + 10, player.getZ(), +10, false, 0);
						katenar.getVariables().set("npc0", npc);
						katenar.getVariables().set("player0", player);
						htmltext = event;
					}
					else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
					{
						htmltext = "shadow_hardin_q0236_10b.html";
					}
					else
					{
						htmltext = "shadow_hardin_q0236_11b.html";
					}
				}
				break;
			}
			case "shadow_hardin_q0236_14b.html":
			{
				if (qs.isMemoState(7) && hasQuestItems(player, BLOOD_JEWEL))
				{
					if (!npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc.getVariables().set("SPAWNED", true);
						npc.getVariables().set("PLAYER_ID", player.getObjectId());
						final Npc katenar = addSpawn(KATENAR_B, player.getX() + 10, player.getY() + 10, player.getZ(), +10, false, 0);
						katenar.getVariables().set("npc0", npc);
						katenar.getVariables().set("player0", player);
						htmltext = event;
					}
					else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
					{
						htmltext = "shadow_hardin_q0236_15b.html";
					}
					else
					{
						htmltext = "shadow_hardin_q0236_15bz.html";
					}
				}
				break;
			}
			case "keitnat_q0236_q0236_09a.html":
			{
				if (qs.isMemoState(6))
				{
					qs.setMemoState(20);
					qs.setMemoStateEx(1, 0);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "harlkil_q0236_q0236_07.html":
			{
				if (qs.isMemoState(20))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					if (c0 != null)
					{
						qs.setMemoState(21);
						qs.setMemoStateEx(1, 0);
						qs.setCond(12, true);
					}
					
					htmltext = event;
				}
				break;
			}
			case "roden_q0236_q0236_10.html":
			{
				if (qs.isMemoState(40))
				{
					htmltext = event;
				}
				break;
			}
			case "roden_q0236_q0236_11.html":
			{
				if (qs.isMemoState(40))
				{
					qs.setMemoState(42);
					qs.setCond(17, true);
					htmltext = event;
				}
				break;
			}
			case "roden_q0236_q0236_13.html":
			{
				if (qs.isMemoState(43))
				{
					qs.setMemoState(44);
					qs.setCond(19, true);
					htmltext = event;
				}
				break;
			}
			case "roden_q0236_q0236_17.html":
			{
				if (qs.isMemoState(45))
				{
					giveItems(player, SCROLL_ENCHANT_WEAPON_A_GRADE, 1);
					takeItems(player, STAR_OF_DESTINY, -1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "stone_q0236_q0236_02.html":
			{
				if (qs.isMemoState(20))
				{
					if (!npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc.getVariables().set("SPAWNED", true);
						npc.getVariables().set("PLAYER_ID", player.getObjectId());
						final Npc kamael = addSpawn(HARKILGAMED, 71722, -78853, -4464, 0, false, 0);
						kamael.getVariables().set("npc0", npc);
						kamael.getVariables().set("player0", player);
						htmltext = event;
					}
					else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
					{
						htmltext = "stone_q0236_q0236_03.html";
					}
					else
					{
						htmltext = "stone_q0236_q0236_04z.html";
					}
				}
				break;
			}
			case "stone_q0236_q0236_06.html":
			{
				if (qs.isMemoState(22))
				{
					if (!npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc.getVariables().set("SPAWNED", true);
						npc.getVariables().set("PLAYER_ID", player.getObjectId());
						final Npc kamael = addSpawn(HARKILGAMED_A, 71722, -78853, -4464, 0, false, 0);
						kamael.getVariables().set("npc0", npc);
						kamael.getVariables().set("player0", player);
						htmltext = event;
					}
					else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
					{
						htmltext = "stone_q0236_q0236_07.html";
					}
					else
					{
						htmltext = "stone_q0236_q0236_08.html";
					}
				}
				break;
			}
			case "mother_nornil_q0236_q0236_04.html":
			{
				if (qs.isMemoState(42))
				{
					qs.setMemoState(43);
					qs.setCond(18, true);
					htmltext = event;
				}
				break;
			}
			case "mother_nornil_q0236_q0236_08.html":
			{
				if (qs.isMemoState(44))
				{
					qs.setMemoState(45);
					qs.setCond(20, true);
					htmltext = event;
				}
				break;
			}
			case "keitnat_q0236a_q0236_05b.html":
			{
				if (qs.isMemoState(3) && (qs.getMemoStateEx(1) == 2))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					if (c0 != null)
					{
						qs.setMemoState(7);
						qs.setMemoStateEx(1, 0);
						qs.setCond(8, true);
					}
					
					htmltext = event;
				}
				break;
			}
			case "harlkil_q0236a_q0236_17.html":
			{
				if (qs.isMemoState(22))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					if (c0 != null)
					{
						takeItems(player, SHINING_MEDALLION, -1);
						qs.setMemoState(30);
						qs.setCond(14, true);
					}
					
					htmltext = event;
				}
				break;
			}
			case "KEITNAR_DESPAWN":
			{
				if (qs.isMemoState(20) && (qs.getMemoStateEx(1) == 0))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
					if (player == c0)
					{
						if (npc0 != null)
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.BEST_OF_LUCK_WITH_YOUR_FUTURE_ENDEAVOURS));
						npc.deleteMe();
					}
				}
				break;
			}
			case "HARKILGAMED_DESPAWN":
			{
				if (qs.isMemoState(21))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
					if (player == c0)
					{
						if (npc0 != null)
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.IN_THAT_CASE_I_WISH_YOU_GOOD_LUCK));
						npc.deleteMe();
					}
				}
				break;
			}
			case "KEITNAR_A_DESPAWN":
			{
				final Player c0 = npc.getVariables().getObject("player0", Player.class);
				final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
				if (player == c0)
				{
					if (npc0 != null)
					{
						npc0.getVariables().set("SPAWNED", false);
					}
					
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.BEST_OF_LUCK_WITH_YOUR_FUTURE_ENDEAVOURS));
					npc.deleteMe();
				}
				break;
			}
			case "KEITNAR_B_DESPAWN":
			{
				if (qs.isMemoState(11) && hasQuestItems(player, BLOOD_JEWEL))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
					if (player == c0)
					{
						if (npc0 != null)
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.BEST_OF_LUCK_WITH_YOUR_FUTURE_ENDEAVOURS));
						npc.deleteMe();
					}
				}
				break;
			}
			case "HARKILGAMED_A_DESPAWN":
			{
				if (qs.isMemoState(30))
				{
					final Player c0 = npc.getVariables().getObject("player0", Player.class);
					final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
					if (player == c0)
					{
						if (npc0 != null)
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.SAFE_TRAVELS));
						npc.deleteMe();
					}
				}
				break;
			}
			case "day_kurstin_q0236_02.html":
			case "day_kurstin_q0236_04.html":
			case "day_kurstin_q0236_06.html":
			case "day_kurstin_q0236_07.html":
			case "day_kurstin_q0236_08.html":
			case "shadow_hardin_q0236_02.html":
			case "shadow_hardin_q0236_03.html":
			case "shadow_hardin_q0236_04b.html":
			case "shadow_hardin_q0236_08a.html":
			case "shadow_hardin_q0236_11a.html":
			case "kekrops_q0236_02.html":
			case "kekrops_q0236_07.html":
			case "kekrops_q0236_08.html":
			case "kekrops_q0236_09.html":
			case "kekrops_q0236_10.html":
			case "kekrops_q0236_11.html":
			case "keitnat_q0236_q0236_02a.html":
			case "keitnat_q0236_q0236_03a.html":
			case "keitnat_q0236_q0236_04a.html":
			case "keitnat_q0236_q0236_05a.html":
			case "keitnat_q0236_q0236_06a.html":
			case "keitnat_q0236_q0236_08a.html":
			case "harlkil_q0236_q0236_03.html":
			case "harlkil_q0236_q0236_04.html":
			case "harlkil_q0236_q0236_05.html":
			case "harlkil_q0236_q0236_06.html":
			case "roden_q0236_q0236_02.html":
			case "roden_q0236_q0236_03.html":
			case "roden_q0236_q0236_04.html":
			case "roden_q0236_q0236_05.html":
			case "roden_q0236_q0236_06.html":
			case "roden_q0236_q0236_07.html":
			case "roden_q0236_q0236_08.html":
			case "roden_q0236_q0236_16.html":
			case "roden_q0236_q0236_18.html":
			case "mother_nornil_q0236_q0236_03.html":
			case "mother_nornil_q0236_q0236_07.html":
			case "keitnat_q0236a_q0236_02b.html":
			case "keitnat_q0236a_q0236_03b.html":
			case "keitnat_q0236a_q0236_04b.html":
			case "harlkil_q0236a_q0236_10.html":
			case "harlkil_q0236a_q0236_11.html":
			case "harlkil_q0236a_q0236_12.html":
			case "harlkil_q0236a_q0236_13.html":
			case "harlkil_q0236a_q0236_14.html":
			case "harlkil_q0236a_q0236_15.html":
			case "harlkil_q0236a_q0236_16.html":
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ("KATENAR_120".equals(event))
		{
			final Player c0 = npc.getVariables().getObject("player0", Player.class);
			final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
			if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
			{
				npc0.getVariables().set("SPAWNED", false);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.HMM_WHERE_DID_MY_FRIEND_GO));
				}
			}
			
			npc.deleteMe();
			return;
		}
		else if ("HARKILGAMED_120".equals(event))
		{
			final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
			if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
			{
				npc0.getVariables().set("SPAWNED", false);
				npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.GRAAAH_WE_RE_BEING_ATTACKED));
			}
			
			npc.deleteMe();
			return;
		}
		else if ("KATENAR_A_120".equals(event))
		{
			final Player c0 = npc.getVariables().getObject("player0", Player.class);
			final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
			if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
			{
				npc0.getVariables().set("SPAWNED", false);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.HMM_WHERE_DID_MY_FRIEND_GO));
				}
			}
			
			npc.deleteMe();
			return;
		}
		else if ("KATENAR_B_120".equals(event))
		{
			final Player c0 = npc.getVariables().getObject("player0", Player.class);
			final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
			if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
			{
				npc0.getVariables().set("SPAWNED", false);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.HMM_WHERE_DID_MY_FRIEND_GO));
				}
			}
			
			npc.deleteMe();
			return;
		}
		else if ("HARKILGAMED_A_120".equals(event))
		{
			final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
			if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
			{
				npc0.getVariables().set("SPAWNED", false);
				npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.GRAAAH_WE_RE_BEING_ATTACKED));
			}
			
			npc.deleteMe();
			return;
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == HIERARCH_KEKROPUS)
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					if (player.getRace() == Race.KAMAEL)
					{
						if (hasQuestItems(player, STAR_OF_DESTINY))
						{
							htmltext = "kekrops_q0236_01.htm";
						}
						else
						{
							htmltext = "kekrops_q0236_01x.html";
						}
					}
					else
					{
						htmltext = "kekrops_q0236_01y.html";
					}
				}
				else
				{
					htmltext = "kekrops_q0236_01z.html";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case HIERARCH_KEKROPUS:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "kekrops_q0236_05.html";
							break;
						}
						case 30:
						{
							htmltext = "kekrops_q0236_06.html";
							break;
						}
						case 40:
						{
							htmltext = "kekrops_q0236_13.html";
							break;
						}
					}
					break;
				}
				case KURSTIN:
				{
					switch (qs.getMemoState())
					{
						case 11:
						{
							htmltext = "day_kurstin_q0236_01.html";
							break;
						}
						case 12:
						{
							htmltext = "day_kurstin_q0236_04.html";
							break;
						}
						case 20:
						{
							if (qs.getMemoStateEx(1) == 1)
							{
								htmltext = "day_kurstin_q0236_11.html";
							}
							break;
						}
					}
					break;
				}
				case MYSTERIOU_WIZARD:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "shadow_hardin_q0236_01.html";
							break;
						}
						case 2:
						{
							if (!hasQuestItems(player, BLACK_ECHO_CRYSTAL))
							{
								htmltext = "shadow_hardin_q0236_06a.html";
							}
							else
							{
								htmltext = "shadow_hardin_q0236_07a.html";
							}
							break;
						}
						case 6:
						{
							htmltext = "shadow_hardin_q0236_10a.html";
							break;
						}
						case 20:
						{
							if (qs.getMemoStateEx(1) == 0)
							{
								htmltext = "shadow_hardin_q0236_15a.html";
							}
							break;
						}
						case 3:
						{
							if (qs.getMemoStateEx(1) == 0)
							{
								qs.setMemoStateEx(1, 1);
								htmltext = "shadow_hardin_q0236_06b.html";
							}
							else if (qs.getMemoStateEx(1) == 1)
							{
								qs.setMemoStateEx(1, 2);
								qs.setCond(7, true);
								htmltext = "shadow_hardin_q0236_07b.html";
							}
							else if (qs.getMemoStateEx(1) == 2)
							{
								htmltext = "shadow_hardin_q0236_08b.html";
							}
							break;
						}
						case 7:
						{
							if (!hasQuestItems(player, BLOOD_JEWEL))
							{
								htmltext = "shadow_hardin_q0236_12b.html";
							}
							else
							{
								htmltext = "shadow_hardin_q0236_13b.html";
							}
							break;
						}
						case 11:
						{
							htmltext = "shadow_hardin_q0236_16b.html";
							break;
						}
					}
					break;
				}
				case VICE_HIERARCH_MAO:
				{
					if ((qs.getMemoState() >= 40) && (qs.getMemoState() <= 45))
					{
						htmltext = "subelder_maotric_q0236_01.html";
					}
					break;
				}
				case KATENAR:
				{
					switch (qs.getMemoState())
					{
						case 6:
						{
							final NpcVariables vars = npc.getVariables();
							final Player c0 = vars.getObject("player0", Player.class);
							final Npc npc0 = vars.getObject("npc0", Npc.class);
							if (npc0 != null)
							{
								npc0.getVariables().set("SPAWNED", false);
							}
							
							if (player == c0)
							{
								htmltext = "keitnat_q0236_q0236_01a.html";
							}
							else
							{
								htmltext = "keitnat_q0236_q0236_01z.html";
							}
							break;
						}
						case 20:
						{
							if (qs.getMemoStateEx(1) == 0)
							{
								htmltext = "keitnat_q0236_q0236_09z.html";
							}
							break;
						}
					}
					break;
				}
				case HARKILGAMED:
				{
					switch (qs.getMemoState())
					{
						case 20:
						{
							final NpcVariables vars = npc.getVariables();
							final Player c0 = vars.getObject("player0", Player.class);
							final Npc npc0 = vars.getObject("npc0", Npc.class);
							if (npc0 != null)
							{
								npc0.getVariables().set("SPAWNED", false);
							}
							
							if (player == c0)
							{
								htmltext = "harlkil_q0236_q0236_01.html";
							}
							else
							{
								htmltext = "harlkil_q0236_q0236_02.html";
							}
							break;
						}
						case 21:
						{
							htmltext = "harlkil_q0236_q0236_07z.html";
							break;
						}
						case 22:
						{
							htmltext = "harlkil_q0236_q0236_08z.html";
							break;
						}
					}
					break;
				}
				case RODENPICULA:
				{
					switch (qs.getMemoState())
					{
						case 40:
						{
							htmltext = "roden_q0236_q0236_01.html";
							break;
						}
						case 42:
						{
							htmltext = "roden_q0236_q0236_11a.html";
							break;
						}
						case 43:
						{
							htmltext = "roden_q0236_q0236_12.html";
							break;
						}
						case 44:
						{
							htmltext = "roden_q0236_q0236_14.html";
							break;
						}
						case 45:
						{
							htmltext = "roden_q0236_q0236_15.html";
							break;
						}
					}
					break;
				}
				case ROCK:
				{
					switch (qs.getMemoState())
					{
						case 20:
						{
							htmltext = "stone_q0236_q0236_01.html";
							break;
						}
						case 21:
						{
							htmltext = "stone_q0236_q0236_04.html";
							break;
						}
						case 22:
						{
							htmltext = "stone_q0236_q0236_05.html";
							break;
						}
						case 30:
						{
							htmltext = "stone_q0236_q0236_09.html";
							break;
						}
					}
					break;
				}
				case MOTHER_NORNIL:
				{
					switch (qs.getMemoState())
					{
						case 40:
						{
							htmltext = "mother_nornil_q0236_q0236_01.html";
							break;
						}
						case 42:
						{
							htmltext = "mother_nornil_q0236_q0236_02.html";
							break;
						}
						case 43:
						{
							htmltext = "mother_nornil_q0236_q0236_05.html";
							break;
						}
						case 44:
						{
							htmltext = "mother_nornil_q0236_q0236_06.html";
							break;
						}
						case 45:
						{
							htmltext = "mother_nornil_q0236_q0236_09.html";
							break;
						}
					}
					break;
				}
				case KATENAR_A:
				{
					switch (qs.getMemoState())
					{
						case 3:
						{
							if (qs.getMemoStateEx(1) == 2)
							{
								final NpcVariables vars = npc.getVariables();
								final Player c0 = vars.getObject("player0", Player.class);
								final Npc npc0 = vars.getObject("npc0", Npc.class);
								if (npc0 != null)
								{
									npc0.getVariables().set("SPAWNED", false);
								}
								
								if (player == c0)
								{
									htmltext = "keitnat_q0236a_q0236_01b.html";
								}
								else
								{
									htmltext = "keitnat_q0236a_q0236_01z.html";
								}
							}
							break;
						}
						case 7:
						{
							if (!hasQuestItems(player, BLOOD_JEWEL))
							{
								htmltext = "keitnat_q0236a_q0236_05z.html";
							}
							break;
						}
					}
					break;
				}
				case KATENAR_B:
				{
					switch (qs.getMemoState())
					{
						case 7:
						{
							if (hasQuestItems(player, BLOOD_JEWEL))
							{
								final NpcVariables vars = npc.getVariables();
								final Player c0 = vars.getObject("player0", Player.class);
								final Npc npc0 = vars.getObject("npc0", Npc.class);
								if (npc0 != null)
								{
									npc0.getVariables().set("SPAWNED", false);
								}
								
								if (player == c0)
								{
									qs.setMemoState(11);
									qs.setCond(10, true);
									htmltext = "keitnat_q0236b_q0236_06bz.html";
								}
								else
								{
									qs.setMemoState(11);
									qs.setCond(10, true);
									htmltext = "keitnat_q0236b_q0236_06b.html";
								}
							}
							break;
						}
						case 11:
						{
							htmltext = "keitnat_q0236b_q0236_06b.html";
							break;
						}
					}
					break;
				}
				case HARKILGAMED_A:
				{
					switch (qs.getMemoState())
					{
						case 22:
						{
							final NpcVariables vars = npc.getVariables();
							final Player c0 = vars.getObject("player0", Player.class);
							final Npc npc0 = vars.getObject("npc0", Npc.class);
							if (npc0 != null)
							{
								npc0.getVariables().set("SPAWNED", false);
							}
							
							if (player == c0)
							{
								htmltext = "harlkil_q0236a_q0236_08.html";
							}
							else
							{
								htmltext = "harlkil_q0236a_q0236_09.html";
							}
							break;
						}
						case 30:
						{
							htmltext = "harlkil_q0236a_q0236_18.html";
							break;
						}
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == HIERARCH_KEKROPUS)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public boolean checkPartyMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		if ((qs == null) || !qs.isStarted())
		{
			return false;
		}
		
		switch (npc.getId())
		{
			case NEEDLE_STAKATO_DRONE:
			{
				return qs.isMemoState(2) && !hasQuestItems(member, BLACK_ECHO_CRYSTAL);
			}
			case VAMPIRE_WIZARD:
			case VAMPIRE_WIZARD_A:
			{
				return qs.isMemoState(7) && !hasQuestItems(member, BLOOD_JEWEL);
			}
		}
		
		return qs.isMemoState(21) && (getQuestItemsCount(member, SHINING_MEDALLION) < 62);
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case KATENAR:
			{
				final Player c0 = npc.getVariables().getObject("player0", Player.class);
				startScriptTimer("KATENAR_120", 120000, npc);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.S1_FINALLY_WE_MEET).addStringParameter(c0.getAppearance().getVisibleName()));
				}
				break;
			}
			case HARKILGAMED:
			{
				startScriptTimer("HARKILGAMED_120", 120000, npc);
				npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.HMM_IS_SOMEONE_APPROACHING));
				break;
			}
			case KATENAR_A:
			{
				final Player c0 = npc.getVariables().getObject("player0", Player.class);
				startScriptTimer("KATENAR_A_120", 120000, npc);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.S1_DID_YOU_WAIT_FOR_LONG).addStringParameter(c0.getAppearance().getVisibleName()));
				}
				break;
			}
			case KATENAR_B:
			{
				final Player c0 = npc.getVariables().getObject("player0", Player.class);
				startScriptTimer("KATENAR_B_120", 120000, npc);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.DID_YOU_BRING_WHAT_I_ASKED_S1).addStringParameter(c0.getAppearance().getVisibleName()));
				}
				break;
			}
			case HARKILGAMED_A:
			{
				final Player c0 = npc.getVariables().getObject("player0", Player.class);
				startScriptTimer("HARKILGAMED_A_120", 120000, npc);
				if (c0 != null)
				{
					npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.S1_HAS_EVERYTHING_BEEN_FOUND).addStringParameter(c0.getAppearance().getVisibleName()));
				}
				break;
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player member = getRandomPartyMember(killer, npc);
		if ((member == null) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, true))
		{
			return;
		}
		
		final QuestState qs = getQuestState(member, false);
		switch (npc.getId())
		{
			case NEEDLE_STAKATO_DRONE:
			{
				if (getRandom(100) < 20)
				{
					giveItems(member, BLACK_ECHO_CRYSTAL, 1);
					qs.setCond(3, true);
				}
				break;
			}
			case VAMPIRE_WIZARD:
			case VAMPIRE_WIZARD_A:
			{
				if (getRandom(100) < 8)
				{
					giveItems(member, BLOOD_JEWEL, 1);
					qs.setCond(9, true);
				}
				break;
			}
			default:
			{
				if (getRandom(100) < 70)
				{
					giveItems(member, SHINING_MEDALLION, 1);
					if (getQuestItemsCount(member, SHINING_MEDALLION) >= 62)
					{
						qs.setMemoState(22);
						qs.setCond(13, true);
					}
					else
					{
						playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
		}
	}
}
