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
package quests.Q11030_WindOfDestinyChoice;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExClassChangeSetAlarm;

/**
 * Wind of Destiny - Choice (11030)
 * @author Altur
 */
public class Q11030_WindOfDestinyChoice extends Quest
{
	// NPCs
	private static final int TARTI = 34505;
	private static final int RECLUSE = 30648;
	private static final int RAYMOND = 30289;
	private static final int GERETH = 33932;
	private static final int KAIN_VAN_HALTER = 33979;
	private static final int APPLE_DE_KHAN = 34000; // This branch's own npc stats list id 34000 as "Ferin" (AUTO GENERATED, TODO: FIX IT); id verified against the retail symbol table (apple_de_khan -> mobius 34000), kept unchanged.
	private static final int WIZARD_OF_MYSTERY = 33980;
	private static final int HOLY_GRAIL = 33996;
	
	// Monsters - Turek Orc camp
	private static final int TUREK_ORC_HOUND = 24403;
	private static final int TUREK_ORC_FOOTMAN = 24404;
	private static final int TUREK_ARCHER = 24405;
	private static final int TUREK_STORMER = 24406;
	private static final int TUREK_WARLORD = 24407;
	private static final int TUREK_SHAMAN = 24408;
	
	// Monsters - Ketra Orc camp
	private static final int KETRA_ORC_STORMER = 24409;
	private static final int KETRA_ORC_WARRIOR = 24410;
	private static final int KETRA_ORC_SCOUT = 24411;
	private static final int KETRA_ORC_SHAMAN = 24412;
	private static final int KETRA_ORC_OFFICER = 24413;
	private static final int KETRA_ORC_CAPTAIN = 24414;
	
	// Items
	private static final int ORC_POWERUP_POTION = 80954;
	private static final int KETRA_SECRET_ORDER = 80955;
	private static final int RECLUSE_TELEPORT = 80682;
	private static final int TARTI_TELEPORT = 80677;
	private static final int PROPHECY_DEVICE_2 = 39540;
	private static final int PROPHECY_DEVICE_3 = 39541;
	private static final int ASTATINE = 39542;
	private static final int ASTATINE_FAKE = 39543;
	private static final int POMANDER_OF_CHAOS = 37374;
	private static final int VITALITY_MAINTAINING_RUNE = 81206; // Confirmed by this branch's own client journal (final reward row), not part of the sibling 07.0_PreludeOfWar port.
	
	// All eight locations are re-derived against this branch's own, already-shipped Q11027_PathOfDestinyOvercome quest (see the design-deviation note below).
	// Its TELEPORT2, TELEPORT3 and TELEPORT8 are byte-identical to the sibling 07.0_PreludeOfWar port's own numbers, confirming the world geography did not move between branches.
	// The other five differ by a small margin, still inside the same camp territory, so this branch's own live values are used here.
	private static final Location TELEPORT_TUREK_HOUNDS = new Location(-89443, 111717, -3336);
	private static final Location TELEPORT_TUREK_ARCHERS = new Location(-92290, 116512, -3472);
	private static final Location TELEPORT_TUREK_ELITES = new Location(-92680, 112394, -3696);
	private static final Location TELEPORT_KETRA_CAMP = new Location(-93023, 108834, -3856);
	private static final Location TELEPORT_KETRA_SCOUTS = new Location(-95920, 102192, -3544);
	private static final Location TELEPORT_KETRA_ELITES = new Location(-88533, 104054, -3416);
	private static final Location TELEPORT_GERETH = new Location(-78669, 251000, -2971);
	private static final Location TELEPORT_TARTI_FINAL = new Location(-14180, 123840, -3120);
	
	// Own design, no retail precedent for the exact spot.
	// This branch has a real instances.ChamberOfProphecies.ChamberOfProphecies (template 255, data/instances/ChamberOfProphecies.xml), with the same finale cast (Grail 33996, Mysterious Wizard 33980), an outer Kain Van Halter (31639) and in-instance escort clones (Van Halter 33999, "Ferin" 34001) fighting through a 3-room gauntlet.
	// It is hardwired by class reference to this branch's own Q11027_PathOfDestinyOvercome, whose enterInstance/exit handlers call player.getQuestState(Q11027_PathOfDestinyOvercome.class.getSimpleName()) directly.
	// That is the same "a different quest already owns the instance" gap the sibling 07.0_PreludeOfWar port hit, just pointing at a different sibling quest here.
	// Q11027_PathOfDestinyOvercome shares this branch's own Tarti/Reclous/Raymond/Gereth NPCs, the same 12 camp monster ids, the same six intermediate reward amounts confirmed below, and the same 420000 adena plus Chaos Pomander finale.
	// It is, in every respect checked, the same underlying retail content as this "Wind of Destiny - Choice" client string data, just shipped earlier under an older id/name pairing this branch has not reconciled yet.
	// Editing the shared instance script to also recognize this quest's own class name would touch that already-live, unrelated quest's code, out of scope for finishing this one.
	// So, same as the sibling port, this uses a plain teleport to a small static area with the four finale NPCs standing together, not the real instanced gauntlet.
	// Placed near Gereth's own confirmed spawn in Fearon Village (data/spawns/Fearon/FearonVillage.xml: 33932 at -78641,251076,-2952, alongside 33938/33939), a short walk from TELEPORT_GERETH above.
	private static final Location PROPHECY_CHAMBER = new Location(-78669, 251060, -2971);
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int HIGH_LEVEL = 85;
	private static final int KILLS_REQUIRED = 30;
	private static final int POTIONS_REQUIRED = 15;
	
	// One-time reward dedup vars (mirror retail's anti quest-reset-abuse OneTimeQuestFlags)
	private static final String SITUATION_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_SITUATION_REWARDED";
	private static final String MOVEMENT_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_MOVEMENT_REWARDED";
	private static final String TRACE_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_TRACE_REWARDED";
	private static final String WHY_KETRA_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_WHY_KETRA_REWARDED";
	private static final String PLOT_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_PLOT_REWARDED";
	private static final String SAFETY_REWARDED_VAR = "WIND_OF_DESTINY_CHOICE_SAFETY_REWARDED";
	
	// Shared kill counter vars (two monster ids feed the same counter, as in the retail script)
	private static final String HOUND_FOOTMAN_KILLS_VAR = "hound_footman_kills";
	private static final String ARCHER_STORMER_KILLS_VAR = "archer_stormer_kills";
	private static final String KETRA_STORMER_WARRIOR_KILLS_VAR = "ketra_stormer_warrior_kills";
	private static final String KETRA_OFFICER_CAPTAIN_KILLS_VAR = "ketra_officer_captain_kills";
	
	// Grail-choice epilogue (MemoState 22), retail's GetMemoStateEx(talker, @path_the_wind_choice, 2) slot.
	// 0 = just arrived, 1 = has met Kain once, 2 = the real-or-fake choice is already resolved.
	private static final String GRAIL_STEP_VAR = "WIND_OF_DESTINY_CHOICE_GRAIL_STEP";
	
	// One-time dedup for the Astatine hand-off, retail's reply==1 on astatine_holy_grail has no guard at all.
	private static final String ASTATINE_GIVEN_VAR = "WIND_OF_DESTINY_CHOICE_ASTATINE_GIVEN";
	
	// Prerequisite quest, off_11030_block.txt lines 12 and 53 both require this flag.
	// The symbol table (symbols_11030.txt) resolves @path_the_wind_appointment to quest 11029, and this branch's own MissingQuests.txt lists it as "11029 Wind of Destiny - Promise".
	// L2wiki's own title for it is "Winds of Fate: A Promise", cited as this quest's own hard "Restrictions: Complete..." line, same id, just a different English rendering of the title.
	private static final String PREVIOUS_QUEST = "Q11029_WindOfDestinyPromise";
	
	public Q11030_WindOfDestinyChoice()
	{
		super(11030);
		addStartNpc(TARTI);
		addTalkId(TARTI, RECLUSE, RAYMOND, GERETH, KAIN_VAN_HALTER, APPLE_DE_KHAN, WIZARD_OF_MYSTERY, HOLY_GRAIL);
		addKillId(TUREK_ORC_HOUND, TUREK_ORC_FOOTMAN, TUREK_ARCHER, TUREK_STORMER, TUREK_WARLORD, TUREK_SHAMAN, //
			KETRA_ORC_STORMER, KETRA_ORC_WARRIOR, KETRA_ORC_SCOUT, KETRA_ORC_SHAMAN, KETRA_ORC_OFFICER, KETRA_ORC_CAPTAIN);
		registerQuestItems(ORC_POWERUP_POTION, KETRA_SECRET_ORDER, RECLUSE_TELEPORT, TARTI_TELEPORT, PROPHECY_DEVICE_2, PROPHECY_DEVICE_3, ASTATINE, ASTATINE_FAKE);
		setQuestNameNpcStringId(NpcStringId.LV_76_WIND_OF_DESTINY_CHOICE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			// ---- Tarti (34505): pre-accept dialogue ----
			// Both buttons repeat the same retail condition as the initial display and quest_accept below.
			// See off_11030_block.txt line 12 for the @path_the_wind_appointment (Q11029) gate.
			case "tarti_q11030_03.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ERTHEIA) && CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, player.getPlayerClass().getId()) && (player.getLevel() >= MIN_LEVEL) && isPreviousQuestCompleted(player))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11030_04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ERTHEIA) && CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, player.getPlayerClass().getId()) && (player.getLevel() >= MIN_LEVEL) && isPreviousQuestCompleted(player))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				// Re-validate race/class/level at accept time, not only when the invite page was shown.
				// Retail quest_accepted_event repeats the same gate (off_11030_block.txt line 53),
				// including @path_the_wind_appointment==1, i.e. Q11029 completed.
				// This mirrors sibling Q11027's accept re-check.
				if (qs.isCreated() && (player.getRace() == Race.ERTHEIA) && CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, player.getPlayerClass().getId()) && (player.getLevel() >= MIN_LEVEL) && isPreviousQuestCompleted(player))
				{
					qs.startQuest();
					giveStoryBuffReward(npc, player);
					htmltext = "tarti_q11030_05.htm";
				}
				break;
			}
			case "tarti_q11030_move_hounds":
			{
				if (qs.isCond(1))
				{
					player.teleToLocation(TELEPORT_TUREK_HOUNDS);
				}
				break;
			}
			
			// ---- Recluse (30648): Turek Orc Hound / Footman scouting ----
			case "hermit_santiago_q11030_03.htm":
			{
				if (qs.isCond(2) && (player.getLevel() >= MIN_LEVEL))
				{
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(SITUATION_REWARDED_VAR, false))
					{
						addExpAndSp(player, 38568, 35);
						vars.set(SITUATION_REWARDED_VAR, true);
					}
					
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_05.htm":
			case "hermit_santiago_q11030_06.htm":
			{
				if (qs.isCond(3))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_07.htm":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					giveStoryBuffReward(npc, player);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_move_archers":
			{
				if (qs.isCond(4))
				{
					player.teleToLocation(TELEPORT_TUREK_ARCHERS);
				}
				break;
			}
			case "hermit_santiago_q11030_10.htm":
			{
				if (qs.isCond(5) && (player.getLevel() >= MIN_LEVEL))
				{
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(MOVEMENT_REWARDED_VAR, false))
					{
						addExpAndSp(player, 47616, 43);
						vars.set(MOVEMENT_REWARDED_VAR, true);
					}
					
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			
			// ---- Recluse: Turek Archer / Stormer scouting ----
			case "hermit_santiago_q11030_12.htm":
			{
				if (qs.isCond(6))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_13.htm":
			{
				if (qs.isCond(6))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_14.htm":
			{
				if (qs.isCond(6))
				{
					qs.setCond(7, true);
					giveStoryBuffReward(npc, player);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_move_elites":
			{
				if (qs.isCond(7))
				{
					player.teleToLocation(TELEPORT_TUREK_ELITES);
				}
				break;
			}
			case "hermit_santiago_q11030_17.htm":
			{
				if (qs.isCond(8) && (player.getLevel() >= MIN_LEVEL))
				{
					takeItems(player, ORC_POWERUP_POTION, -1);
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(TRACE_REWARDED_VAR, false))
					{
						addExpAndSp(player, 58784, 53);
						vars.set(TRACE_REWARDED_VAR, true);
					}
					
					qs.setCond(9, true);
					htmltext = event;
				}
				break;
			}
			
			// ---- Recluse: Turek Warlord / Shaman done, Ketra Orc suspected ----
			case "hermit_santiago_q11030_19.htm":
			{
				if (qs.isCond(9))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_20.htm":
			{
				if (qs.isCond(9))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_21.htm":
			{
				if (qs.isCond(9))
				{
					qs.setCond(10, true);
					giveStoryBuffReward(npc, player);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_move_ketra_camp":
			{
				if (qs.isCond(10))
				{
					player.teleToLocation(TELEPORT_KETRA_CAMP);
				}
				break;
			}
			case "hermit_santiago_q11030_24.htm":
			{
				if (qs.isCond(11) && (player.getLevel() >= MIN_LEVEL))
				{
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(WHY_KETRA_REWARDED_VAR, false))
					{
						addExpAndSp(player, 34377, 31);
						vars.set(WHY_KETRA_REWARDED_VAR, true);
					}
					
					qs.setCond(12, true);
					htmltext = event;
				}
				break;
			}
			
			// ---- Recluse: Ketra Orc Stormer / Warrior ----
			case "hermit_santiago_q11030_26.htm":
			{
				if (qs.isCond(12))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_27.htm":
			{
				if (qs.isCond(12))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_28.htm":
			{
				if (qs.isCond(12))
				{
					qs.setCond(13, true);
					giveStoryBuffReward(npc, player);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_move_ketra_scouts":
			{
				if (qs.isCond(13))
				{
					player.teleToLocation(TELEPORT_KETRA_SCOUTS);
				}
				break;
			}
			case "hermit_santiago_q11030_31.htm":
			{
				if (qs.isCond(14) && (player.getLevel() >= MIN_LEVEL))
				{
					takeItems(player, KETRA_SECRET_ORDER, -1);
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(PLOT_REWARDED_VAR, false))
					{
						addExpAndSp(player, 38197, 34);
						vars.set(PLOT_REWARDED_VAR, true);
					}
					
					qs.setCond(15, true);
					htmltext = event;
				}
				break;
			}
			
			// ---- Recluse: Ketra Orc Scout / Shaman done ----
			case "hermit_santiago_q11030_33.htm":
			{
				if (qs.isCond(15))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_34.htm":
			{
				if (qs.isCond(15))
				{
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_35.htm":
			{
				if (qs.isCond(15))
				{
					qs.setCond(16, true);
					giveStoryBuffReward(npc, player);
					htmltext = event;
				}
				break;
			}
			case "hermit_santiago_q11030_move_ketra_elites":
			{
				if (qs.isCond(16))
				{
					player.teleToLocation(TELEPORT_KETRA_ELITES);
				}
				break;
			}
			
			// ---- Tarti: return from the camps, Prophecy Device handoff ----
			case "tarti_q11030_09.htm":
			{
				if (qs.isCond(17))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						takeItems(player, TARTI_TELEPORT, -1);
						final PlayerVariables vars = player.getVariables();
						if (!vars.getBoolean(SAFETY_REWARDED_VAR, false))
						{
							addExpAndSp(player, 42441, 38);
							giveAdena(player, 420000, true);
							vars.set(SAFETY_REWARDED_VAR, true);
						}
						
						qs.setCond(18, true);
						htmltext = event;
					}
				}
				break;
			}
			case "tarti_q11030_13.htm":
			{
				if (qs.isCond(18))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11030_14.htm":
			{
				if (qs.isCond(18))
				{
					htmltext = event;
				}
				break;
			}
			case "tarti_q11030_15.htm":
			case "tarti_q11030_16.htm":
			{
				if (qs.isCond(18))
				{
					giveItems(player, PROPHECY_DEVICE_2, 1);
					if (player.getLevel() >= HIGH_LEVEL)
					{
						qs.setCond(20, true);
						htmltext = "tarti_q11030_16.htm";
					}
					else
					{
						qs.setCond(19, true);
						htmltext = "tarti_q11030_15.htm";
					}
				}
				break;
			}
			
			// ---- Bishop Raymond (30289): Prophecy Device inspection ----
			case "bishop_raimund_q11030_03.htm":
			{
				if (qs.isCond(20))
				{
					takeItems(player, PROPHECY_DEVICE_2, -1);
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q11030_04.htm":
			{
				if (qs.isCond(20))
				{
					giveItems(player, PROPHECY_DEVICE_3, 1);
					qs.setCond(21, true);
					htmltext = event;
				}
				break;
			}
			case "bishop_raimund_q11030_move_gereth":
			{
				if (qs.isCond(21))
				{
					player.teleToLocation(TELEPORT_GERETH);
				}
				break;
			}
			
			// ---- Gereth / Gerenios (33932): the prophecy is read ----
			case "gerenios_q11030_02.htm":
			case "gerenios_q11030_03.htm":
			case "gerenios_q11030_04.htm":
			case "gerenios_q11030_05.htm":
			case "gerenios_q11030_06.htm":
			{
				if (qs.isCond(21))
				{
					htmltext = event;
				}
				break;
			}
			
			// The retail block calls InstantZone_Enter(talker, 255, @eIZ_ET_ONLY_ME) at line 978 to send the player into a private instance.
			// This branch's own instances.ChamberOfProphecies.ChamberOfProphecies is that exact template (255), but its onEnter()/onEvent() are hardwired by class reference to this branch's own Q11027_PathOfDestinyOvercome (see the PROPHECY_CHAMBER field comment above for the full cross-check).
			// Reusing it here would need editing that other, already-shipped quest's shared script, out of scope for finishing this one.
			// Own design instead, no reusable precedent: a plain teleport to a small static area (PROPHECY_CHAMBER) with the four finale npcs, not a truly private instanced zone like retail.
			case "gerenios_q11030_enter_prophecy_chamber":
			{
				if (qs.isCond(21))
				{
					takeItems(player, PROPHECY_DEVICE_3, -1);
					qs.setCond(22, true);
					player.teleToLocation(PROPHECY_CHAMBER);
				}
				else if (qs.isCond(22))
				{
					// Retail re-entry path, off_11030_block.txt line 986: same call, no state/item change.
					player.teleToLocation(PROPHECY_CHAMBER);
				}
				break;
			}
			case "gerenios_q11030_09.htm":
			case "gerenios_q11030_10.htm":
			{
				if (qs.isCond(23))
				{
					qs.setCond(24, true);
					htmltext = hasQuestItems(player, ASTATINE) ? "gerenios_q11030_09.htm" : "gerenios_q11030_10.htm";
				}
				break;
			}
			case "gerenios_q11030_move_tarti":
			{
				if (qs.isCond(24))
				{
					player.teleToLocation(TELEPORT_TARTI_FINAL);
				}
				break;
			}
			
			// ---- Kain Van Halter (33979): resolves the Holy Chalice search ----
			case "q_kain_van_holter_q11030_depart":
			{
				// Retail reply==1 (block line 1064) only fires SendScriptEvent(SCE_FRIEND_CHILD_SPAWN), an escort/movement trigger with no Mobius equivalent needed here.
				// Kain and Apple are already standing together in PROPHECY_CHAMBER in this simplified, non-instanced design, so there is nothing else to do.
				break;
			}
			case "q_kain_van_holter_q11030_farewell":
			{
				if (qs.isCond(22) && (qs.getInt(GRAIL_STEP_VAR) == 2))
				{
					qs.setCond(23, true);
					startScriptTimer("q11030_exit_prophecy_chamber", 3000, npc, player);
				}
				break;
			}
			
			// ---- Mysterious Wizard (33980): the Astatine's true nature ----
			case "q_wizard_of_mystery_q11030_02.htm":
			case "q_wizard_of_mystery_q11030_03.htm":
			case "q_wizard_of_mystery_q11030_06.htm":
			{
				if (qs.isCond(22))
				{
					htmltext = event;
				}
				break;
			}
			case "q_wizard_of_mystery_q11030_04.htm":
			case "q_wizard_of_mystery_q11030_05.htm":
			{
				if (qs.isCond(22))
				{
					showOnScreenMsg(player, NpcStringId.THIS_CHOICE_CANNOT_BE_REVERSED, ExShowScreenMessage.TOP_CENTER, 6000);
					htmltext = event;
				}
				break;
			}
			case "q_wizard_of_mystery_q11030_07.htm":
			{
				if (qs.isCond(22))
				{
					qs.set(GRAIL_STEP_VAR, 2);
					htmltext = event;
				}
				break;
			}
			case "q_wizard_of_mystery_q11030_08.htm":
			{
				if (qs.isCond(22))
				{
					qs.set(GRAIL_STEP_VAR, 2);
					giveItems(player, ASTATINE_FAKE, 1);
					takeItems(player, ASTATINE, -1);
					htmltext = event;
				}
				break;
			}
			
			// ---- Holy Grail (33996): shared with Q10753, reused verbatim per off_11030_block.txt ----
			case "astatine_holy_grail_q10753_02.htm":
			{
				if (qs.isCond(22))
				{
					final PlayerVariables vars = player.getVariables();
					if (!vars.getBoolean(ASTATINE_GIVEN_VAR, false))
					{
						giveItems(player, ASTATINE, 1);
						vars.set(ASTATINE_GIVEN_VAR, true);
					}
					
					showOnScreenMsg(player, NpcStringId.TALK_TO_THE_MYSTERIOUS_WIZARD_2, ExShowScreenMessage.TOP_CENTER, 6000);
					htmltext = event;
				}
				break;
			}
			
			// ---- Tarti: reporting back, final resolution ----
			case "tarti_q11030_move_gereth_again":
			{
				// The block gives no matching reply==3 branch at this MemoState (see tarti_q11030_20.htm and 21.htm).
				// The button's own retail label, "Move to High Priest Gerenios", is followed here instead.
				if (qs.isCond(22) || qs.isCond(23))
				{
					player.teleToLocation(TELEPORT_GERETH);
				}
				break;
			}
			case "tarti_q11030_23.htm":
			{
				if (qs.isCond(24))
				{
					// Off_11030_block.txt line 270 gates this exact reply (reply 20) behind talker.level >= 85, showing q_lowlevel.htm otherwise.
					// Sibling Q11029_WindOfDestinyPromise ships the same generic q_lowlevel.htm for its own final reward guard.
					if (player.getLevel() < HIGH_LEVEL)
					{
						htmltext = "q_lowlevel.htm";
					}
					else
					{
						takeItems(player, hasQuestItems(player, ASTATINE_FAKE) ? ASTATINE_FAKE : ASTATINE, -1);
						giveItems(player, POMANDER_OF_CHAOS, 2);
						giveItems(player, VITALITY_MAINTAINING_RUNE, 1);
						qs.exitQuest(false, true);
						final int playerClassId = player.getPlayerClass().getId();
						if (CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, playerClassId) || (CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, playerClassId) && (player.getRace() == Race.ERTHEIA)))
						{
							player.sendPacket(ExClassChangeSetAlarm.STATIC_PACKET);
							showOnScreenMsg(player, NpcStringId.CLASS_TRANSFER_IS_AVAILABLE_CLICK_THE_CLASS_TRANSFER_ICON_IN_THE_NOTIFICATION_WINDOW_TO_TRANSFER_YOUR_CLASS, ExShowScreenMessage.TOP_CENTER, 5000);
						}
						
						htmltext = event;
					}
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
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		switch (event)
		{
			case "q11030_exit_prophecy_chamber":
			{
				if (qs.getCond() >= 23)
				{
					player.teleToLocation(TELEPORT_GERETH);
				}
				break;
			}
		}
	}
	
	// Same check as Quest.addCondCompletedQuest() and sibling Q11029's own isAlreadyRewarded() helper:
	// player.hasQuestState(name) && player.getQuestState(name).isCompleted().
	// Wired in manually because this class already gates its own accept flow by hand, not via addCond*().
	private boolean isPreviousQuestCompleted(Player player)
	{
		return player.hasQuestState(PREVIOUS_QUEST) && player.getQuestState(PREVIOUS_QUEST).isCompleted();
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
					final int playerClassId = player.getPlayerClass().getId();
					final boolean isErtheia = player.getRace() == Race.ERTHEIA;
					final boolean isFourthClass = CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, playerClassId);
					final boolean isThirdClass = CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, playerClassId);
					final boolean previousQuestDone = isPreviousQuestCompleted(player);
					if (isErtheia && isFourthClass && (player.getLevel() >= MIN_LEVEL) && previousQuestDone)
					{
						htmltext = "tarti_q11030_01.htm";
					}
					else if (isErtheia && isThirdClass && previousQuestDone)
					{
						htmltext = "tarti_q11030_02.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				// Off_11030_block.txt has no scripted path from MemoState 19 back to 20.
				// Tarti_q11030_17.htm and bishop_raimund_q11030_01.htm are dead-end pages with no button (block lines 109-116 and 807-815).
				// No later reply in the whole block re-checks the level either.
				// Retail's own journal step here is goal 503010, "Reach Lv. 85" (client_10.3_MasterClass_11030.txt step 19), a native level-tracked objective the client engine completes on its own, not something questdata.txt scripts drive.
				// Mirrored here the way this branch's own ThirdClassTransferQuest.java reacts to a level threshold, so a player who reached cond 19 below level 85 is not left stuck once they hit it.
				if (qs.isCond(19) && (player.getLevel() >= HIGH_LEVEL))
				{
					qs.setCond(20, true);
				}
				
				switch (npc.getId())
				{
					case TARTI:
					{
						if (qs.isCond(1))
						{
							htmltext = "tarti_q11030_06.htm";
						}
						else if (qs.isCond(16))
						{
							htmltext = "tarti_q11030_07.htm";
						}
						else if (qs.isCond(17))
						{
							htmltext = "tarti_q11030_08.htm";
						}
						else if (qs.isCond(18))
						{
							htmltext = "tarti_q11030_10.htm";
						}
						else if (qs.isCond(19))
						{
							htmltext = "tarti_q11030_17.htm";
						}
						else if (qs.isCond(20))
						{
							htmltext = "tarti_q11030_18.htm";
						}
						else if (qs.isCond(21))
						{
							htmltext = "tarti_q11030_19.htm";
						}
						else if (qs.isCond(22))
						{
							htmltext = "tarti_q11030_20.htm";
						}
						else if (qs.isCond(23))
						{
							htmltext = "tarti_q11030_21.htm";
						}
						else if (qs.isCond(24))
						{
							htmltext = "tarti_q11030_22.htm";
						}
						break;
					}
					case RECLUSE:
					{
						if (qs.isCond(1))
						{
							htmltext = "hermit_santiago_q11030_01.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "hermit_santiago_q11030_02.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "hermit_santiago_q11030_04.htm";
						}
						else if (qs.isCond(4))
						{
							htmltext = "hermit_santiago_q11030_08.htm";
						}
						else if (qs.isCond(5))
						{
							htmltext = "hermit_santiago_q11030_09.htm";
						}
						else if (qs.isCond(6))
						{
							htmltext = "hermit_santiago_q11030_11.htm";
						}
						else if (qs.isCond(7))
						{
							htmltext = "hermit_santiago_q11030_15.htm";
						}
						else if (qs.isCond(8))
						{
							htmltext = "hermit_santiago_q11030_16.htm";
						}
						else if (qs.isCond(9))
						{
							htmltext = "hermit_santiago_q11030_18.htm";
						}
						else if (qs.isCond(10))
						{
							htmltext = "hermit_santiago_q11030_22.htm";
						}
						else if (qs.isCond(11))
						{
							htmltext = "hermit_santiago_q11030_23.htm";
						}
						else if (qs.isCond(12))
						{
							htmltext = "hermit_santiago_q11030_25.htm";
						}
						else if (qs.isCond(13))
						{
							htmltext = "hermit_santiago_q11030_29.htm";
						}
						else if (qs.isCond(14))
						{
							htmltext = "hermit_santiago_q11030_30.htm";
						}
						else if (qs.isCond(15))
						{
							htmltext = "hermit_santiago_q11030_32.htm";
						}
						else if (qs.isCond(16))
						{
							htmltext = "hermit_santiago_q11030_36.htm";
						}
						else if (qs.isCond(17))
						{
							htmltext = "hermit_santiago_q11030_37.htm";
						}
						break;
					}
					case RAYMOND:
					{
						if (qs.isCond(19))
						{
							htmltext = "bishop_raimund_q11030_01.htm";
						}
						else if (qs.isCond(20))
						{
							htmltext = "bishop_raimund_q11030_02.htm";
						}
						else if (qs.isCond(21))
						{
							htmltext = "bishop_raimund_q11030_05.htm";
						}
						else if (qs.getCond() >= 22)
						{
							htmltext = "bishop_raimund_q11030_06.htm";
						}
						break;
					}
					case GERETH:
					{
						if (qs.isCond(21))
						{
							htmltext = "gerenios_q11030_01.htm";
						}
						else if (qs.isCond(22))
						{
							htmltext = "gerenios_q11030_07.htm";
						}
						else if (qs.isCond(23))
						{
							htmltext = "gerenios_q11030_08.htm";
						}
						break;
					}
					case KAIN_VAN_HALTER:
					{
						if (qs.isCond(22))
						{
							htmltext = onKainVanHalterTalk(qs);
						}
						break;
					}
					case APPLE_DE_KHAN:
					{
						if (qs.isCond(22))
						{
							htmltext = onAppleDeKhanTalk(qs);
						}
						break;
					}
					case WIZARD_OF_MYSTERY:
					{
						if (qs.isCond(22))
						{
							htmltext = "q_wizard_of_mystery_q11030_01.htm";
						}
						break;
					}
					case HOLY_GRAIL:
					{
						if (qs.isCond(22))
						{
							htmltext = "astatine_holy_grail_q10753_01.htm";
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
	
	// off_11030_block.txt lines 1026-1056: Kain's talk text depends on GetMemoStateEx(talker, @path_the_wind_choice, 2).
	// The first talk (grailStep 0) also flips the slot to 1, matching SetMemoStateEx(...,2,1) in that same handler.
	private String onKainVanHalterTalk(QuestState qs)
	{
		final int grailStep = qs.getInt(GRAIL_STEP_VAR);
		if (grailStep == 0)
		{
			qs.set(GRAIL_STEP_VAR, 1);
			return "q_kain_van_holter_q11030_01.htm";
		}
		else if (grailStep == 1)
		{
			return "q_kain_van_holter_q11030_02.htm";
		}
		
		return "q_kain_van_holter_q11030_03.htm";
	}
	
	// off_11030_block.txt lines 1105-1135: same GetMemoStateEx(2) slot as Kain, read only, never written here.
	private String onAppleDeKhanTalk(QuestState qs)
	{
		final int grailStep = qs.getInt(GRAIL_STEP_VAR);
		if (grailStep == 0)
		{
			return "apple_de_khan_q11030_01.htm";
		}
		else if (grailStep == 1)
		{
			return "apple_de_khan_q11030_02.htm";
		}
		
		return "apple_de_khan_q11030_03.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		if ((npcId == TUREK_WARLORD) || (npcId == TUREK_SHAMAN) || (npcId == KETRA_ORC_SCOUT) || (npcId == KETRA_ORC_SHAMAN))
		{
			// Retail condition_target = party_one: only the actual killer is credited.
			onSingleKill(npc, killer);
		}
		else
		{
			// Retail condition_target = party_all: every party member sharing the kill is credited.
			final Party party = killer.getParty();
			if (party != null)
			{
				for (Player member : party.getMembers())
				{
					onSingleKill(npc, member);
				}
			}
			else
			{
				onSingleKill(npc, killer);
			}
		}
	}
	
	private void onSingleKill(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		if (((npcId == TUREK_ORC_HOUND) || (npcId == TUREK_ORC_FOOTMAN)) && qs.isCond(1))
		{
			increaseKillCount(qs, player, HOUND_FOOTMAN_KILLS_VAR, 2, RECLUSE_TELEPORT, NpcStringId.USE_TELEPORTATION_CUBE_IN_YOUR_INVENTORY_TALK_TO_RECLOUS_TO_COMPLETE_THE_QUEST);
		}
		else if (((npcId == TUREK_ARCHER) || (npcId == TUREK_STORMER)) && qs.isCond(4))
		{
			increaseKillCount(qs, player, ARCHER_STORMER_KILLS_VAR, 5, RECLUSE_TELEPORT, NpcStringId.USE_TELEPORTATION_CUBE_IN_YOUR_INVENTORY_TALK_TO_RECLOUS_TO_COMPLETE_THE_QUEST);
		}
		else if (((npcId == TUREK_WARLORD) || (npcId == TUREK_SHAMAN)) && qs.isCond(7))
		{
			if (giveItemRandomly(player, npc, ORC_POWERUP_POTION, 1, POTIONS_REQUIRED, 0.75, true) && (getQuestItemsCount(player, ORC_POWERUP_POTION) >= POTIONS_REQUIRED))
			{
				giveItems(player, RECLUSE_TELEPORT, 1);
				qs.setCond(8, true);
			}
		}
		else if (((npcId == KETRA_ORC_STORMER) || (npcId == KETRA_ORC_WARRIOR)) && qs.isCond(10))
		{
			increaseKillCount(qs, player, KETRA_STORMER_WARRIOR_KILLS_VAR, 11, RECLUSE_TELEPORT, NpcStringId.USE_TELEPORTATION_CUBE_IN_YOUR_INVENTORY_TALK_TO_RECLOUS_TO_COMPLETE_THE_QUEST);
		}
		else if (((npcId == KETRA_ORC_SCOUT) || (npcId == KETRA_ORC_SHAMAN)) && qs.isCond(13))
		{
			if (giveItemRandomly(player, npc, KETRA_SECRET_ORDER, 1, POTIONS_REQUIRED, 0.75, true) && (getQuestItemsCount(player, KETRA_SECRET_ORDER) >= POTIONS_REQUIRED))
			{
				giveItems(player, RECLUSE_TELEPORT, 1);
				qs.setCond(14, true);
			}
		}
		else if (((npcId == KETRA_ORC_OFFICER) || (npcId == KETRA_ORC_CAPTAIN)) && qs.isCond(16))
		{
			increaseKillCount(qs, player, KETRA_OFFICER_CAPTAIN_KILLS_VAR, 17, TARTI_TELEPORT, NpcStringId.USE_TELEPORTATION_CUBE_IN_YOUR_INVENTORY_TALK_TO_TARTI_TO_COMPLETE_THE_QUEST);
		}
	}
	
	private void increaseKillCount(QuestState qs, Player player, String var, int nextCond, int teleportItem, NpcStringId completionMsg)
	{
		final int kills = qs.getInt(var) + 1;
		if (kills >= KILLS_REQUIRED)
		{
			qs.unset(var);
			giveItems(player, teleportItem, 1);
			qs.setCond(nextCond, true);
			showOnScreenMsg(player, completionMsg, ExShowScreenMessage.TOP_CENTER, 10000);
		}
		else
		{
			qs.set(var, kills);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			sendNpcLogList(player);
		}
	}
	
	// Matches this branch's own Q11027_PathOfDestinyOvercome, which tracks the same four plain "kill 30" legs.
	// The other two legs, potion and order collection, use getQuestItemsCount instead and have no log entry there either.
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs != null)
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			if (qs.isCond(1))
			{
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_TUREK_WAR_HOUNDS_AND_FOOTMEN_2.getId(), true, qs.getInt(HOUND_FOOTMAN_KILLS_VAR)));
				return holder;
			}
			else if (qs.isCond(4))
			{
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_TUREK_ARCHERS_AND_SKIRMISHERS_2.getId(), true, qs.getInt(ARCHER_STORMER_KILLS_VAR)));
				return holder;
			}
			else if (qs.isCond(10))
			{
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_KETRA_RAIDERS_AND_WARRIORS_2.getId(), true, qs.getInt(KETRA_STORMER_WARRIOR_KILLS_VAR)));
				return holder;
			}
			else if (qs.isCond(16))
			{
				holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_KETRA_OFFICERS_AND_CAPTAIN_2.getId(), true, qs.getInt(KETRA_OFFICER_CAPTAIN_KILLS_VAR)));
				return holder;
			}
		}
		
		return super.getNpcLogList(player);
	}
}
