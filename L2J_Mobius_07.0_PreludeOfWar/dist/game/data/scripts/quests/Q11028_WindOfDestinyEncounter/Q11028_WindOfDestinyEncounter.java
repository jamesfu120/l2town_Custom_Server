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
package quests.Q11028_WindOfDestinyEncounter;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.ExTutorialShowId;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExRequestClassChangeUi;

/**
 * Wind of Destiny - Encounter (11028)
 * @author Altur
 */
public class Q11028_WindOfDestinyEncounter extends Quest
{
	// NPCs
	private static final int TARTI = 34505;
	private static final int SILVAN = 33178;
	private static final int KALESIN = 33177;
	private static final int ZENATH = 33509;
	private static final int RAYMOND = 30289;
	private static final int MYSTERIOUS_MAGE = 33980;
	private static final int TELESHA_CORPSE = 33981;
	private static final int NASTY_EYE = 24380;
	private static final int NASTY_IMP = 24381;
	private static final int NASTY_ZOMBIE = 24382;
	private static final int NASTY_ZOMBIE_LORD = 24383;
	private static final int CARCASS_BAT = 24384;
	private static final int VAMPIRE_BAT = 24385;
	private static final int SORROW_SKELETON_SCOUT = 24386;
	private static final int SORROW_SKELETON_ARCHER = 24387;
	private static final int SORROW_SKELETON_WARRIOR = 24388;
	private static final int SPARTOI_SOLDIER = 24389;
	private static final int SPARTOI_BERSERKER = 24390;
	private static final int SKELETON_WARRIOR = 27528;
	private static final int SKELETON_ARCHER = 27529;
	
	// Items
	private static final int WIND_SPIRIT_THING = 39535;
	private static final int NOVICE_SOULSHOTS = 5789;
	private static final int NOVICE_SPIRITSHOTS = 5790;
	private static final int SECRET_MATERIAL = 80950;
	private static final int DEATH_BREATH = 80951;
	private static final int SOE_SILVAN = 80678;
	private static final int SOE_TARTI = 80677;
	private static final int SOE_KALESIN = 80679;
	private static final int SOE_ZENATH = 80680;
	
	// Locations
	private static final Location LOC_DESPAIR_RUINS_HUNT = new Location(-17447, 145170, -3816);
	private static final Location LOC_DESPAIR_RUINS_ZOMBIES = new Location(-19204, 138941, -3896);
	private static final Location LOC_SORROW_RUINS_HUNT = new Location(-44121, 115926, -3624);
	private static final Location LOC_SORROW_RUINS_SKELETONS = new Location(-46169, 110937, -3808);
	private static final Location LOC_ZENA_AREA_SPARTOI = new Location(-51130, 110053, -3664);
	private static final Location LOC_RAYMOND_AREA_SKELETONS = new Location(-4983, 116607, -3344);
	private static final Location LOC_RAYMOND_TEMPLE = new Location(-12877, 121710, -2960);
	
	// Misc
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final String TELESHA_FOUND_VAR = "TeleshaFound";
	private static final int MIN_LEVEL_ANTIDOTE = 20;
	private static final int MIN_LEVEL_LIBERATION = 40;
	
	// Sibling one-time quests that cover the same beginner content for non-Ertheia characters (Tarti/Silvan/Kalesin/Zenath/Raymond chain, 11031-11035).
	// Their completion flags are reused here (retail comments say they prevent re-acceptance under the old mission ID) to avoid a double reward.
	private static final String Q_TRAINING_BEGINS_NOW = "Q11031_TrainingBeginsNow";
	private static final String Q_CURSE_OF_UNDYING = "Q11032_CurseOfUndying";
	private static final String Q_ANTIDOTE_INGREDIENTS = "Q11033_AntidoteIngredients";
	private static final String Q_RESURRECTED_ONE = "Q11034_ResurrectedOne";
	private static final String Q_DEATHLY_MISCHIEF = "Q11035_DeathlyMischief";
	
	public Q11028_WindOfDestinyEncounter()
	{
		super(11028);
		addStartNpc(TARTI);
		addTalkId(TARTI, SILVAN, KALESIN, ZENATH, RAYMOND, MYSTERIOUS_MAGE);
		addKillId(NASTY_EYE, NASTY_IMP, NASTY_ZOMBIE, NASTY_ZOMBIE_LORD, CARCASS_BAT, VAMPIRE_BAT, SORROW_SKELETON_SCOUT, SORROW_SKELETON_ARCHER, SORROW_SKELETON_WARRIOR, SPARTOI_SOLDIER, SPARTOI_BERSERKER, SKELETON_WARRIOR, SKELETON_ARCHER);
		registerQuestItems(WIND_SPIRIT_THING, SECRET_MATERIAL, DEATH_BREATH, SOE_SILVAN, SOE_TARTI, SOE_KALESIN, SOE_ZENATH);
		setQuestNameNpcStringId(NpcStringId.LV_1_WIND_OF_DESTINY_ENCOUNTER);
	}
	
	private static boolean isQuestCompleted(Player player, String questName)
	{
		return player.hasQuestState(questName) && player.getQuestState(questName).isCompleted();
	}
	
	private static boolean isEligibleClass(Player player)
	{
		final PlayerClass playerClass = player.getPlayerClass();
		return (playerClass == PlayerClass.ERTHEIA_FIGHTER) || (playerClass == PlayerClass.ERTHEIA_WIZARD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		// The offer is the one event that runs before the quest state exists.
		if (event.equals("quest_accept"))
		{
			final QuestState newQs = getQuestState(player, true);
			if (!newQs.isCreated() || !isEligibleClass(player) || (player.getLevel() < 1))
			{
				return null;
			}
			
			newQs.startQuest();
			player.sendPacket(new ExTutorialShowId(9)); // Quest Progress
			return "tarti_q11028_03.htm";
		}
		
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "tarti_q11028_05.htm":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "tarti_teleport_despair_hunt":
			{
				if (qs.isCond(3))
				{
					player.teleToLocation(LOC_DESPAIR_RUINS_HUNT);
				}
				break;
			}
			case "tarti_q11028_09.htm":
			{
				if (!qs.isCond(7) || (player.getLevel() < 1))
				{
					break;
				}
				
				if (!isQuestCompleted(player, Q_CURSE_OF_UNDYING))
				{
					addExpAndSp(player, 787633, 708);
				}
				
				qs.setCond(8, true);
				htmltext = event;
				break;
			}
			case "tarti_q11028_11.htm":
			case "tarti_q11028_12.htm":
			{
				if (qs.isCond(8))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11028_13.htm":
			{
				if (!qs.isCond(8))
				{
					break;
				}
				
				showOnScreenMsg(player, NpcStringId.PRESS_ALT_K_TO_ACQUIRE_THE_SKILL_IN_THE_SKILL_WINDOW, ExShowScreenMessage.TOP_CENTER, 5000);
				player.sendPacket(new ExTutorialShowId(15)); // Skill Guide
				htmltext = event;
				break;
			}
			case "tarti_q11028_14.htm":
			{
				if (!qs.isCond(8))
				{
					break;
				}
				
				qs.setCond(9, true);
				htmltext = event;
				break;
			}
			case "tarti_teleport_sorrow_hunt":
			{
				if (qs.isCond(9))
				{
					player.teleToLocation(LOC_SORROW_RUINS_HUNT);
				}
				break;
			}
			case "tarti_q11028_18.htm":
			{
				if (!qs.isCond(16) || (player.getLevel() < 1))
				{
					break;
				}
				
				if (!isQuestCompleted(player, Q_DEATHLY_MISCHIEF))
				{
					addExpAndSp(player, 4952686, 4457);
					giveAdena(player, 165000, true);
				}
				
				takeItems(player, DEATH_BREATH, -1);
				qs.setCond(17, true);
				htmltext = event;
				break;
			}
			case "tarti_q11028_21.htm":
			{
				if (!qs.isCond(17))
				{
					break;
				}
				
				if (player.getLevel() >= MIN_LEVEL_LIBERATION)
				{
					qs.setCond(19, true);
					htmltext = "tarti_q11028_21.htm";
				}
				else
				{
					qs.setCond(18, true);
					htmltext = "tarti_q11028_20.htm";
				}
				break;
			}
			case "tarti_q11028_27.htm":
			case "tarti_q11028_28.htm":
			case "tarti_q11028_29.htm":
			case "tarti_q11028_30.htm":
			case "tarti_q11028_31.htm":
			{
				if (qs.isCond(23))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11028_32.htm":
			{
				if (!qs.isCond(23) || (player.getLevel() < MIN_LEVEL_LIBERATION))
				{
					break;
				}
				
				takeItems(player, WIND_SPIRIT_THING, -1);
				qs.exitQuest(QuestFinishType.ONE_TIME, true);
				player.sendPacket(new ExTutorialShowId(102)); // Class transfer
				showOnScreenMsg(player, NpcStringId.CLASS_TRANSFER_IS_AVAILABLE_NCLICK_THE_CLASS_TRANSFER_ICON_IN_THE_NOTIFICATION_WINDOW_TO_TRANSFER_YOUR_CLASS, ExShowScreenMessage.TOP_CENTER, 5000);
				player.sendPacket(ExRequestClassChangeUi.STATIC_PACKET);
				htmltext = event;
				break;
			}
			case "gludio_despairruins_q11028_03.htm":
			{
				if (!qs.isCond(4) || (player.getLevel() < 1))
				{
					break;
				}
				
				if (!isQuestCompleted(player, Q_TRAINING_BEGINS_NOW))
				{
					addExpAndSp(player, 48229, 43);
				}
				
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "gludio_despairruins_q11028_05.htm":
			case "gludio_despairruins_q11028_06.htm":
			{
				if (qs.isCond(5))
				{
					htmltext = event;
				}
				break;
			}
			case "gludio_despairruins_q11028_07.htm":
			{
				if (!qs.isCond(5))
				{
					break;
				}
				
				qs.setCond(6, true);
				htmltext = event;
				break;
			}
			case "silvan_teleport_zombie_hunt":
			{
				if (qs.isCond(6))
				{
					player.teleToLocation(LOC_DESPAIR_RUINS_ZOMBIES);
				}
				break;
			}
			case "gludio_sorrowruins_q11028_03.htm":
			{
				if (!qs.isCond(10) || (player.getLevel() < MIN_LEVEL_ANTIDOTE))
				{
					break;
				}
				
				if (!isQuestCompleted(player, Q_ANTIDOTE_INGREDIENTS))
				{
					addExpAndSp(player, 913551, 822);
				}
				
				takeItems(player, SECRET_MATERIAL, -1);
				qs.setCond(11, true);
				htmltext = event;
				break;
			}
			case "gludio_sorrowruins_q11028_05.htm":
			case "gludio_sorrowruins_q11028_06.htm":
			{
				if (qs.isCond(11))
				{
					htmltext = event;
				}
				break;
			}
			case "gludio_sorrowruins_q11028_07.htm":
			{
				if (!qs.isCond(11))
				{
					break;
				}
				
				qs.setCond(12, true);
				htmltext = event;
				break;
			}
			case "kalesin_teleport_skeleton_hunt":
			{
				if (qs.isCond(12))
				{
					player.teleToLocation(LOC_SORROW_RUINS_SKELETONS);
				}
				break;
			}
			case "gludio_zena_q11028_03.htm":
			{
				if (!qs.isCond(13) || (player.getLevel() < 1))
				{
					break;
				}
				
				if (!isQuestCompleted(player, Q_RESURRECTED_ONE))
				{
					addExpAndSp(player, 1640083, 1476);
				}
				
				qs.setCond(14, true);
				htmltext = event;
				break;
			}
			case "gludio_zena_q11028_05.htm":
			case "gludio_zena_q11028_06.htm":
			{
				if (qs.isCond(14))
				{
					htmltext = event;
				}
				break;
			}
			case "gludio_zena_q11028_07.htm":
			{
				if (!qs.isCond(14))
				{
					break;
				}
				
				qs.setCond(15, true);
				htmltext = event;
				break;
			}
			case "zenath_teleport_spartoi_hunt":
			{
				if (qs.isCond(15))
				{
					player.teleToLocation(LOC_ZENA_AREA_SPARTOI);
				}
				break;
			}
			case "bishop_raimund_q11028_02.htm":
			{
				if (qs.isCond(19))
				{
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q11028_03.htm":
			{
				if (!qs.isCond(19))
				{
					break;
				}
				
				giveItems(player, WIND_SPIRIT_THING, 1);
				qs.setCond(20, true);
				htmltext = event;
				break;
			}
			case "raymond_teleport_skeleton_area":
			{
				if (qs.isCond(20))
				{
					player.teleToLocation(LOC_RAYMOND_AREA_SKELETONS);
				}
				break;
			}
			case "bishop_raimund_q11028_06.htm":
			{
				if (qs.isCond(21))
				{
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q11028_07.htm":
			{
				if (!qs.isCond(21))
				{
					break;
				}
				
				qs.setCond(23, true);
				htmltext = event;
				break;
			}
			case "q_wizard_of_mystery_q11028_02.htm":
			{
				if (!qs.isCond(20))
				{
					break;
				}
				
				if (npc != null)
				{
					npc.deleteMe();
				}
				
				giveItems(player, WIND_SPIRIT_THING, 1);
				qs.setCond(21, true);
				htmltext = event;
				break;
			}
			case "wizard_teleport_raymond":
			{
				if (qs.getCond() >= 21)
				{
					player.teleToLocation(LOC_RAYMOND_TEMPLE);
				}
				break;
			}
			default:
			{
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == TARTI)
				{
					if (isEligibleClass(player) && (player.getLevel() >= 1))
					{
						htmltext = "tarti_q11028_01.htm";
					}
					else if ((player.getRace() == Race.ERTHEIA) && (player.getLevel() < 1))
					{
						htmltext = "tarti_q11028_02.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case TARTI:
					{
						htmltext = onTalkTarti(qs, player);
						break;
					}
					case SILVAN:
					{
						htmltext = onTalkSilvan(qs);
						break;
					}
					case KALESIN:
					{
						htmltext = onTalkKalesin(qs);
						break;
					}
					case ZENATH:
					{
						htmltext = onTalkZenath(qs);
						break;
					}
					case RAYMOND:
					{
						htmltext = onTalkRaymond(qs);
						break;
					}
					case MYSTERIOUS_MAGE:
					{
						if (qs.isCond(20))
						{
							htmltext = "q_wizard_of_mystery_q11028_01.htm";
						}
						break;
					}
					default:
					{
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
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	private String onTalkTarti(QuestState qs, Player player)
	{
		if (qs.isCond(1))
		{
			final boolean fighterGroup = (player.getPlayerClass() == PlayerClass.ERTHEIA_FIGHTER);
			if (fighterGroup)
			{
				giveItems(player, NOVICE_SOULSHOTS, 1500);
				if (player.getRace() == Race.KAMAEL)
				{
					giveItems(player, NOVICE_SPIRITSHOTS, 1000);
				}
			}
			else
			{
				giveItems(player, NOVICE_SPIRITSHOTS, 1000);
				if (player.getRace() == Race.ORC)
				{
					giveItems(player, NOVICE_SOULSHOTS, 1000);
				}
			}
			
			player.sendPacket(new ExTutorialShowId(14)); // Soulshots and Spiritshots
			qs.setCond(2, true);
			return fighterGroup ? "tarti_q11028_04.htm" : "tarti_q11028_04a.htm";
		}
		else if (qs.isCond(2))
		{
			return "tarti_q11028_06.htm";
		}
		else if (qs.isCond(3))
		{
			return "tarti_q11028_07.htm";
		}
		else if (qs.isCond(4))
		{
			return "tarti_q11028_08.htm";
		}
		else if (qs.isCond(6))
		{
			return "tarti_q11028_07a.htm";
		}
		else if (qs.isCond(7))
		{
			return "tarti_q11028_08a.htm";
		}
		else if (qs.isCond(8))
		{
			return "tarti_q11028_10.htm";
		}
		else if (qs.isCond(9))
		{
			return "tarti_q11028_15.htm";
		}
		else if (qs.isCond(15))
		{
			return "tarti_q11028_16.htm";
		}
		else if (qs.isCond(16))
		{
			return "tarti_q11028_17.htm";
		}
		else if (qs.isCond(17))
		{
			return "tarti_q11028_19.htm";
		}
		else if (qs.isCond(18))
		{
			return "tarti_q11028_22.htm";
		}
		else if (qs.isCond(19))
		{
			return "tarti_q11028_23.htm";
		}
		else if (qs.isCond(21))
		{
			return "tarti_q11028_24.htm";
		}
		else if (qs.isCond(22))
		{
			return "tarti_q11028_25.htm";
		}
		else if (qs.isCond(23))
		{
			return "tarti_q11028_26.htm";
		}
		
		return getNoQuestMsg(player);
	}
	
	private String onTalkSilvan(QuestState qs)
	{
		if (qs.getCond() <= 3)
		{
			return "gludio_despairruins_q11028_01.htm";
		}
		else if (qs.isCond(4))
		{
			return "gludio_despairruins_q11028_02.htm";
		}
		else if (qs.isCond(5))
		{
			return "gludio_despairruins_q11028_04.htm";
		}
		else if (qs.isCond(6))
		{
			return "gludio_despairruins_q11028_08.htm";
		}
		else if (qs.isCond(7))
		{
			return "gludio_despairruins_q11028_09.htm";
		}
		
		return null;
	}
	
	private String onTalkKalesin(QuestState qs)
	{
		if (qs.isCond(9))
		{
			return "gludio_sorrowruins_q11028_01.htm";
		}
		else if (qs.isCond(10))
		{
			return "gludio_sorrowruins_q11028_02.htm";
		}
		else if (qs.isCond(11))
		{
			return "gludio_sorrowruins_q11028_04.htm";
		}
		else if (qs.isCond(12))
		{
			return "gludio_sorrowruins_q11028_08.htm";
		}
		
		return null;
	}
	
	private String onTalkZenath(QuestState qs)
	{
		if (qs.isCond(12))
		{
			return "gludio_zena_q11028_01.htm";
		}
		else if (qs.isCond(13))
		{
			return "gludio_zena_q11028_02.htm";
		}
		else if (qs.isCond(14))
		{
			return "gludio_zena_q11028_04.htm";
		}
		else if (qs.isCond(15))
		{
			return "gludio_zena_q11028_08.htm";
		}
		
		return null;
	}
	
	private String onTalkRaymond(QuestState qs)
	{
		if (qs.isCond(18))
		{
			return "bishop_raimund_q11028_01a.htm";
		}
		else if (qs.isCond(19))
		{
			return "bishop_raimund_q11028_01.htm";
		}
		else if (qs.isCond(20))
		{
			return "bishop_raimund_q11028_04.htm";
		}
		else if (qs.isCond(21))
		{
			return "bishop_raimund_q11028_05.htm";
		}
		else if (qs.isCond(22))
		{
			return "bishop_raimund_q11028_08.htm";
		}
		
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case NASTY_EYE:
			case NASTY_IMP:
			{
				if (qs.isCond(3))
				{
					onCounterKill(qs, killer, 15, 4, SOE_SILVAN, NpcStringId.USE_SCROLL_OF_ESCAPE_SILVAN_IN_YOUR_INVENTORY_NTALK_TO_SILVAN_TO_COMPLETE_THE_QUEST);
				}
				break;
			}
			case NASTY_ZOMBIE:
			case NASTY_ZOMBIE_LORD:
			{
				if (qs.isCond(6))
				{
					onCounterKill(qs, killer, 30, 7, SOE_TARTI, NpcStringId.USE_SCROLL_OF_ESCAPE_TARTI_IN_YOUR_INVENTORY_NTALK_TO_TARTI_TO_COMPLETE_THE_QUEST);
				}
				break;
			}
			case CARCASS_BAT:
			case VAMPIRE_BAT:
			{
				if (qs.isCond(9) && giveItemRandomly(killer, npc, SECRET_MATERIAL, 1, 15, 0.75, true))
				{
					qs.setCond(10, true);
					giveItems(killer, SOE_KALESIN, 1);
					showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_PIO_IN_YOUR_INVENTORY_NTALK_TO_PIO_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 5000);
				}
				break;
			}
			case SORROW_SKELETON_SCOUT:
			case SORROW_SKELETON_ARCHER:
			case SORROW_SKELETON_WARRIOR:
			{
				if (qs.isCond(12))
				{
					onCounterKill(qs, killer, 30, 13, SOE_ZENATH, NpcStringId.USE_SCROLL_OF_ESCAPE_ZENATH_IN_YOUR_INVENTORY_NTALK_TO_ZENATH_TO_COMPLETE_THE_QUEST);
				}
				break;
			}
			case SPARTOI_SOLDIER:
			case SPARTOI_BERSERKER:
			{
				if (qs.isCond(15) && giveItemRandomly(killer, npc, DEATH_BREATH, 1, 15, 0.75, true))
				{
					qs.setCond(16, true);
					giveItems(killer, SOE_TARTI, 1);
					showOnScreenMsg(killer, NpcStringId.USE_SCROLL_OF_ESCAPE_TARTI_IN_YOUR_INVENTORY_NTALK_TO_TARTI_TO_COMPLETE_THE_QUEST, ExShowScreenMessage.TOP_CENTER, 5000);
				}
				break;
			}
			case SKELETON_WARRIOR:
			case SKELETON_ARCHER:
			{
				// Cosmetic only: the retail block spawns Telesha's corpse here but does not advance MemoState.
				// The actual progress happens once the player talks to the mysterious wizard, see onEvent.
				if (qs.isCond(20) && (qs.getInt(TELESHA_FOUND_VAR) == 0))
				{
					qs.set(TELESHA_FOUND_VAR, 1);
					addSpawn(TELESHA_CORPSE, npc, true, 300000);
					showOnScreenMsg(killer, NpcStringId.CHECK_ON_TELESHA, ExShowScreenMessage.TOP_CENTER, 5000);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	private void onCounterKill(QuestState qs, Player killer, int required, int nextCond, int rewardScrollId, NpcStringId escapeMsg)
	{
		final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
		if (killCount < required)
		{
			qs.set(KILL_COUNT_VAR, killCount);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			sendNpcLogList(killer);
		}
		else
		{
			qs.setCond(nextCond, true);
			qs.unset(KILL_COUNT_VAR);
			giveItems(killer, rewardScrollId, 1);
			showOnScreenMsg(killer, escapeMsg, ExShowScreenMessage.TOP_CENTER, 5000);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs != null)
		{
			if (qs.isCond(3))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.COMBAT_TRAINING_AT_THE_RUINS_OF_DESPAIR.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
			else if (qs.isCond(6))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_THE_SWARM_OF_ZOMBIES.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
			else if (qs.isCond(12))
			{
				final Set<NpcLogListHolder> holder = new HashSet<>();
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_SKELETONS_3.getId(), true, qs.getInt(KILL_COUNT_VAR)));
				return holder;
			}
		}
		
		return super.getNpcLogList(player);
	}
}
