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
package quests.Q00664_QuarrelsTime;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Quarrels Time (664)
 * @author Altur
 */
public class Q00664_QuarrelsTime extends Quest
{
	// NPC
	private static final int GAROM = 34021;
	
	// Helper branch indexes (also used to identify which quest item a monster group withholds)
	private static final int BRANCH_SOMBRI = 1;
	private static final int BRANCH_LITHOUS = 2;
	private static final int BRANCH_GALU = 3;
	private static final int BRANCH_KUKONI = 4;
	
	// Items
	private static final int MAGIC_PHILTRE = 90758; // Pirate Potion, retail symbol @q_magic_philtre, Sombrie's item
	private static final int FLESH_OF_PIRATES = 90759; // Pirate Steak, retail symbol @q_flesh_of_pitates, Rissuos' item
	private static final int CHILL_ENERGY = 90760; // Energy of Frost, retail symbol @q_chill_energy_of_pirates, Gallu's item
	private static final int PIRATES_SKULL = 90761; // Pirate Skull, retail symbol @q_pirates_skull, Kukoni's item
	private static final int REWARD_BOX = 49670; // Weapon Ingredient Box (B-grade), retail symbol @b_weapon_material_box_event
	private static final int ZAKENS_RELIC = 90746; // "Zaken's Relic", retail symbol @q_regacy_of_zaken_normal
	private static final int ZAKENS_RELIC_ORIGINAL = 90747; // "Zaken's Relic - original", retail symbol @q_regacy_of_zaken_real
	
	// Q10868 (The Dark Side of Power) shares this quest's four helper npcs and is now also ported in this branch (data/scripts/quests/Q10868_TheDarkSideOfPower/).
	// off_664_block.txt (byte-identical to Classic_2.9_SecretOfEmpire's own copy, both citing "soe/questdata.txt" as their source) has every helper's turn-in handler give ZAKENS_RELIC (90746) whenever the player also has @dark_side_of_domination at MemoState 6 and holds fewer than 10 of @q_regacy_of_zaken_real.
	// This grant does not depend on Q10868 existing as a script; it is a plain memo-state/item-count check against whatever quest state is on the player, sourced from this quest's own retail block, independent of Q10868's own port status.
	private static final String DARK_SIDE_QUEST = "Q10868_TheDarkSideOfPower";
	private static final int DARK_SIDE_MEMO_STATE = 6;
	private static final int DARK_SIDE_RELIC_CAP = 10; // off_664_block.txt: OwnItemCount(talker, @q_regacy_of_zaken_real) < 10
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 70;
	private static final int MAX_ACTIVE_QUESTS = 40;
	private static final int REQUIRED_COUNT = 150;
	private static final int DROP_CHANCE = 800; // retail RandOrPreset(1000) < 800, an 80% chance per eligible kill
	private static final long EXP_REWARD = 450000;
	private static final int SP_REWARD = 13500;
	
	// SetFlagJournal's value doubles as our cond here. 1 = still choosing a helper. 2-5 = collecting for Sombrie, Rissuos, Gallu or Kukoni. 6-9 = collected enough, go turn it in to that same helper.
	private static final int COND_CHOOSE = 1;
	private static final int COND_HELP_SOMBRI = 2;
	private static final int COND_HELP_LITHOUS = 3;
	private static final int COND_HELP_GALU = 4;
	private static final int COND_HELP_KUKONI = 5;
	private static final int COND_RETURN_SOMBRI = 6;
	private static final int COND_RETURN_LITHOUS = 7;
	private static final int COND_RETURN_GALU = 8;
	private static final int COND_RETURN_KUKONI = 9;
	
	// Monster groups, each tagged with the single branch its kills never reward. The retail block excludes exactly one of the four branches per group, via a GetMemoStateEx(...) != N guard on every monster in it.
	// These two groups are condition_target = party_one in the retail block: a single random nearby party member is rewarded.
	private static final int[] MOBS_EXCLUDE_LITHOUS =
	{
		24050, // di_starve_shaman_day, Starving Spirit
		24051, // di_starve_shaman_night, Starving Spirit (Shadow Curse)
		24052, // di_starve_soldier_day, Starving Soldier
		24053, // di_starve_soldier_night, Starving Soldier (Shadow Curse)
		24054, // di_starve_officer_day, Starving Warrior
		24055, // di_starve_officer_night, Starving Warrior (Shadow Curse)
	};
	private static final int[] MOBS_EXCLUDE_SOMBRI =
	{
		24046, // di_ghost_pervi_day, Floating Eye Seer
		24047, // di_ghost_pervi_night, Floating Eye Seer (Shadow Curse)
		24048, // di_nuca_insonio_day, Immortal Spirit
		24049, // di_nuca_insonio_night, Immortal Spirit (Shadow Curse)
	};
	
	// condition_target = party_all in the retail block: every eligible party member near the kill is rewarded.
	private static final int[] MOBS_EXCLUDE_GALU =
	{
		24028, // day_fiend_warrior, Demon Warrior
		24031, // day_death_flyer, Death Flyer
		24033, // night_guardian, Guardian Spirit
		24035, // night_daimon, Daymen
		24036, // night_dolores, Dolores
		24037, // night_blader, Maiden Doll
		24038, // night_scorpion, Tor Scorpion
	};
	private static final int[] MOBS_EXCLUDE_KUKONI =
	{
		24025, // day_crimson, Bloody Purple
		24026, // day_clipper, Clipher
		24027, // day_saitnn, Sairon
		24029, // day_vale_master, Veil Master
		24030, // day_doll_vanul, Stone Vanul
		24032, // night_seer, StormBringer (retail text)/Seer (npc stats)
		24034, // night_saitnn, Midnight Sairon
	};
	
	// One entry per helper the player can choose from Garom, day and night version of the same character.
	private static final HelperBranch[] BRANCHES =
	{
		new HelperBranch(BRANCH_SOMBRI, 34028, 34029, MAGIC_PHILTRE, COND_HELP_SOMBRI, COND_RETURN_SOMBRI, "di_sombri_day_q0664_", "di_sombri_night_q0664_"),
		new HelperBranch(BRANCH_LITHOUS, 34030, 34031, FLESH_OF_PIRATES, COND_HELP_LITHOUS, COND_RETURN_LITHOUS, "di_lithous_day_q0664_", "di_lithous_night_q0664_"),
		new HelperBranch(BRANCH_GALU, 34032, 34033, CHILL_ENERGY, COND_HELP_GALU, COND_RETURN_GALU, "di_galu_day_q0664_", "di_galu_night_q0664_"),
		new HelperBranch(BRANCH_KUKONI, 34034, 34035, PIRATES_SKULL, COND_HELP_KUKONI, COND_RETURN_KUKONI, "di_kukoni_day_q0664_", "di_kukoni_night_q0664_"),
	};
	
	public Q00664_QuarrelsTime()
	{
		super(664);
		addStartNpc(GAROM);
		addTalkId(GAROM);
		for (HelperBranch branch : BRANCHES)
		{
			addTalkId(branch.dayNpc, branch.nightNpc);
		}
		
		addKillId(MOBS_EXCLUDE_LITHOUS);
		addKillId(MOBS_EXCLUDE_SOMBRI);
		addKillId(MOBS_EXCLUDE_GALU);
		addKillId(MOBS_EXCLUDE_KUKONI);
		
		registerQuestItems(MAGIC_PHILTRE, FLESH_OF_PIRATES, CHILL_ENERGY, PIRATES_SKULL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final int npcId = npc.getId();
		if (npcId == GAROM)
		{
			return onGaromEvent(event, qs, player);
		}
		
		final HelperBranch branch = getBranch(npcId);
		if (branch == null)
		{
			return null;
		}
		
		return onHelperEvent(event, branch, qs, player);
	}
	
	private String onGaromEvent(String event, QuestState qs, Player player)
	{
		final boolean isCreated = qs.isCreated();
		if (event.equals("investgator_garom_q0664_03.htm"))
		{
			return isCreated ? event : null;
		}
		
		if (event.equals("investgator_garom_q0664_04.htm"))
		{
			if (!isCreated || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest(); // sets cond to COND_CHOOSE and plays ITEMSOUND_QUEST_ACCEPT, matching the retail block
			return event;
		}
		
		return null;
	}
	
	private String onHelperEvent(String event, HelperBranch branch, QuestState qs, Player player)
	{
		switch (event)
		{
			case "di_sombri_day_q0664_02.htm":
			case "di_sombri_day_q0664_03.htm":
			case "di_lithous_day_q0664_02.htm":
			case "di_lithous_day_q0664_03.htm":
			case "di_galu_day_q0664_02.htm":
			case "di_galu_day_q0664_03.htm":
			case "di_kukoni_day_q0664_02.htm":
			case "di_kukoni_day_q0664_03.htm":
			{
				return qs.isCond(COND_CHOOSE) ? event : null;
			}
			case "di_sombri_day_q0664_04.htm":
			case "di_lithous_day_q0664_04.htm":
			case "di_galu_day_q0664_04.htm":
			case "di_kukoni_day_q0664_04.htm":
			{
				if (!qs.isCond(COND_CHOOSE))
				{
					return null;
				}
				
				qs.setCond(branch.helpCond, true); // also plays ITEMSOUND_QUEST_MIDDLE, matching the retail block
				return event;
			}
			case "di_sombri_day_q0664_07.htm":
			case "di_lithous_day_q0664_07.htm":
			case "di_galu_day_q0664_07.htm":
			case "di_kukoni_day_q0664_07.htm":
			case "di_sombri_night_q0664_04.htm":
			case "di_lithous_night_q0664_04.htm":
			case "di_galu_night_q0664_04.htm":
			case "di_kukoni_night_q0664_04.htm":
			{
				return completeBranch(branch, qs, player) ? event : null;
			}
			default:
			{
				return null;
			}
		}
	}
	
	// Reward is identical across all four helpers and every step, the retail block never varies it.
	private boolean completeBranch(HelperBranch branch, QuestState qs, Player player)
	{
		if (!qs.isCond(branch.helpCond) && !qs.isCond(branch.returnCond))
		{
			return false;
		}
		
		if (getQuestItemsCount(player, branch.item) < REQUIRED_COUNT)
		{
			return false;
		}
		
		if (player.getLevel() < MIN_LEVEL)
		{
			return false;
		}
		
		grantDarkSideBonusIfEligible(player);
		addExpAndSp(player, EXP_REWARD, SP_REWARD);
		giveItems(player, REWARD_BOX, 1);
		qs.exitQuest(QUEST_TYPE, true); // removes the four registered quest items, plays ITEMSOUND_QUEST_FINISH and schedules the daily reset
		return true;
	}
	
	// Retail runs this same check inside every helper's turn-in handler, before the main reward (off_664_block.txt, e.g. lines 174-182).
	// Q10868's own step 7 depends on this grant happening here first (see Q10868_TheDarkSideOfPower.java's ZAKENS_RELIC field comment).
	private void grantDarkSideBonusIfEligible(Player player)
	{
		final QuestState darkSide = player.getQuestState(DARK_SIDE_QUEST);
		if ((darkSide == null) || !darkSide.isMemoState(DARK_SIDE_MEMO_STATE))
		{
			return;
		}
		
		if (getQuestItemsCount(player, ZAKENS_RELIC_ORIGINAL) < DARK_SIDE_RELIC_CAP)
		{
			giveItems(player, ZAKENS_RELIC, 1);
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (npcId == GAROM)
		{
			return onGaromTalk(qs, player);
		}
		
		final HelperBranch branch = getBranch(npcId);
		if (branch == null)
		{
			return getNoQuestMsg(player);
		}
		
		return onHelperTalk(branch, npcId == branch.dayNpc, qs, player);
	}
	
	private String onGaromTalk(QuestState qs, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = getGaromGreeting(player);
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(COND_CHOOSE) ? "investgator_garom_q0664_05.htm" : getNoQuestMsg(player);
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QUEST_TYPE);
					break;
				}
				
				qs.setState(State.CREATED);
				htmltext = getGaromGreeting(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	// The retail block only runs this quest-journal-full gate on the level-eligible branch (choice_string 0066401); the level-too-low branch (0066404) shows its page unconditionally. MAX_ACTIVE_QUESTS matches the retail @MAX_QUEST_NUM cap used by every other daily quest ported into this batch (e.g. Q00986-Q00989).
	private String getGaromGreeting(Player player)
	{
		if (player.getLevel() < MIN_LEVEL)
		{
			return "investgator_garom_q0664_02.htm";
		}
		
		if (player.getAllActiveQuests().size() >= MAX_ACTIVE_QUESTS)
		{
			return "data/html/fullquest.html";
		}
		
		return "investgator_garom_q0664_01.htm";
	}
	
	private String onHelperTalk(HelperBranch branch, boolean isDay, QuestState qs, Player player)
	{
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final String prefix = isDay ? branch.prefixDay : branch.prefixNight;
		if (qs.isCond(COND_CHOOSE))
		{
			return prefix + "01.htm";
		}
		
		final long count = getQuestItemsCount(player, branch.item);
		if (!isDay)
		{
			// The retail block never checks which helper the player actually chose here, only this NPC's own item count, which stays at zero for a player working a different branch anyway.
			return (count < REQUIRED_COUNT) ? (prefix + "02.htm") : (prefix + "03.htm");
		}
		
		if (getPlayerBranch(qs.getCond()) != branch.index)
		{
			return prefix + "05a.htm";
		}
		
		return (count < REQUIRED_COUNT) ? (prefix + "05.htm") : (prefix + "06.htm");
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		final int excludedBranch = getExcludedBranch(npcId);
		if (excludedBranch == 0)
		{
			return;
		}
		
		if (isPartyOneMonster(npcId))
		{
			final Player target = getRandomPartyMember(killer, npc);
			if (target != null)
			{
				rewardKill(target, excludedBranch);
			}
		}
		else
		{
			executeForEachPlayer(killer, npc, isSummon, true, false);
		}
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		rewardKill(player, getExcludedBranch(npc.getId()));
	}
	
	private void rewardKill(Player player, int excludedBranch)
	{
		if (excludedBranch == 0)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final int playerBranchIndex = getPlayerBranch(qs.getCond());
		if ((playerBranchIndex == 0) || (playerBranchIndex == excludedBranch))
		{
			return;
		}
		
		if (getRandom(1000) >= DROP_CHANCE)
		{
			return;
		}
		
		final HelperBranch branch = BRANCHES[playerBranchIndex - 1];
		
		// The retail block also requires the other three quest items to be under 150 here. A player can only ever be collecting for one branch at a time, so those three always sit at zero and the check is redundant.
		final long currentCount = getQuestItemsCount(player, branch.item);
		if (currentCount >= REQUIRED_COUNT)
		{
			return;
		}
		
		giveItems(player, branch.item, 1);
		if ((currentCount + 1) >= REQUIRED_COUNT)
		{
			qs.setCond(branch.returnCond, true); // also plays ITEMSOUND_QUEST_MIDDLE, matching the retail block
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static HelperBranch getBranch(int npcId)
	{
		for (HelperBranch branch : BRANCHES)
		{
			if ((branch.dayNpc == npcId) || (branch.nightNpc == npcId))
			{
				return branch;
			}
		}
		
		return null;
	}
	
	private static int getPlayerBranch(int cond)
	{
		switch (cond)
		{
			case COND_HELP_SOMBRI:
			case COND_RETURN_SOMBRI:
			{
				return BRANCH_SOMBRI;
			}
			case COND_HELP_LITHOUS:
			case COND_RETURN_LITHOUS:
			{
				return BRANCH_LITHOUS;
			}
			case COND_HELP_GALU:
			case COND_RETURN_GALU:
			{
				return BRANCH_GALU;
			}
			case COND_HELP_KUKONI:
			case COND_RETURN_KUKONI:
			{
				return BRANCH_KUKONI;
			}
			default:
			{
				return 0;
			}
		}
	}
	
	private static int getExcludedBranch(int npcId)
	{
		for (int id : MOBS_EXCLUDE_LITHOUS)
		{
			if (id == npcId)
			{
				return BRANCH_LITHOUS;
			}
		}
		
		for (int id : MOBS_EXCLUDE_SOMBRI)
		{
			if (id == npcId)
			{
				return BRANCH_SOMBRI;
			}
		}
		
		for (int id : MOBS_EXCLUDE_GALU)
		{
			if (id == npcId)
			{
				return BRANCH_GALU;
			}
		}
		
		for (int id : MOBS_EXCLUDE_KUKONI)
		{
			if (id == npcId)
			{
				return BRANCH_KUKONI;
			}
		}
		
		return 0;
	}
	
	private static boolean isPartyOneMonster(int npcId)
	{
		for (int id : MOBS_EXCLUDE_LITHOUS)
		{
			if (id == npcId)
			{
				return true;
			}
		}
		
		for (int id : MOBS_EXCLUDE_SOMBRI)
		{
			if (id == npcId)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * One of the four NPCs Garom points the player to, day and night version of the same character.
	 */
	private static final class HelperBranch
	{
		final int index;
		final int dayNpc;
		final int nightNpc;
		final int item;
		final int helpCond;
		final int returnCond;
		final String prefixDay;
		final String prefixNight;
		
		HelperBranch(int index, int dayNpc, int nightNpc, int item, int helpCond, int returnCond, String prefixDay, String prefixNight)
		{
			this.index = index;
			this.dayNpc = dayNpc;
			this.nightNpc = nightNpc;
			this.item = item;
			this.helpCond = helpCond;
			this.returnCond = returnCond;
			this.prefixDay = prefixDay;
			this.prefixNight = prefixNight;
		}
	}
}
