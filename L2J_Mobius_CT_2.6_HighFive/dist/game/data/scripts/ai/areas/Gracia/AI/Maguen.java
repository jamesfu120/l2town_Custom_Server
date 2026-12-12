/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package ai.areas.Gracia.AI;

import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.creature.EffectList;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.areas.Gracia.AI.NPC.Nemo.Nemo;

/**
 * This class defines the artificial intelligence behavior for the {@code Maguen} NPC.<br>
 * It handles how this entity interacts with players and other objects in the game world.
 * @author St3eT
 */
public class Maguen extends Script
{
	// NPC
	private static final int MAGUEN = 18839; // Wild Maguen
	private static final int[] ELITES =
	{
		22750, // Elite Bgurent (Bistakon)
		22751, // Elite Brakian (Bistakon)
		22752, // Elite Groikan (Bistakon)
		22753, // Elite Treykan (Bistakon)
		22757, // Elite Turtlelian (Reptilikon)
		22758, // Elite Krajian (Reptilikon)
		22759, // Elite Tardyon (Reptilikon)
		22763, // Elite Kanibi (Kokracon)
		22764, // Elite Kiriona (Kokracon)
		22765, // Elite Kaiona (Kokracon)
	};
	
	// Item
	private static final int MAGUEN_PET = 15488; // Maguen Pet Collar
	private static final int ELITE_MAGUEN_PET = 15489; // Elite Maguen Pet Collar
	
	// Skills
	private static final SkillHolder MACHINE = new SkillHolder(9060, 1); // Maguen Machine
	private static final SkillHolder B_BUFF_1 = new SkillHolder(6343, 1); // Maguen Plasma - Power
	private static final SkillHolder B_BUFF_2 = new SkillHolder(6343, 2); // Maguen Plasma - Power
	private static final SkillHolder C_BUFF_1 = new SkillHolder(6365, 1); // Maguen Plasma - Speed
	private static final SkillHolder C_BUFF_2 = new SkillHolder(6365, 2); // Maguen Plasma - Speed
	private static final SkillHolder R_BUFF_1 = new SkillHolder(6366, 1); // Maguen Plasma - Critical
	private static final SkillHolder R_BUFF_2 = new SkillHolder(6366, 2); // Maguen Plasma - Critical
	private static final SkillHolder B_PLASMA1 = new SkillHolder(6367, 1); // Maguen Plasma - Bistakon
	private static final SkillHolder B_PLASMA2 = new SkillHolder(6367, 2); // Maguen Plasma - Bistakon
	private static final SkillHolder B_PLASMA3 = new SkillHolder(6367, 3); // Maguen Plasma - Bistakon
	private static final SkillHolder C_PLASMA1 = new SkillHolder(6368, 1); // Maguen Plasma - Cokrakon
	private static final SkillHolder C_PLASMA2 = new SkillHolder(6368, 2); // Maguen Plasma - Cokrakon
	private static final SkillHolder C_PLASMA3 = new SkillHolder(6368, 3); // Maguen Plasma - Cokrakon
	private static final SkillHolder R_PLASMA1 = new SkillHolder(6369, 1); // Maguen Plasma - Reptilikon
	private static final SkillHolder R_PLASMA2 = new SkillHolder(6369, 2); // Maguen Plasma - Reptilikon
	private static final SkillHolder R_PLASMA3 = new SkillHolder(6369, 3); // Maguen Plasma - Reptilikon
	
	/**
	 * Initializes the {@code Maguen} script with required IDs.<br>
	 * It registers specific elite monster IDs for kill events.<br>
	 * It also registers skill IDs for both seeing and finishing actions.
	 */
	public Maguen()
	{
		addKillId(ELITES);
		addSkillSeeId(MAGUEN);
		addSpellFinishedId(MAGUEN);
	}
	
	/**
	 * Handles specific events for the Maguen AI logic.<br>
	 * This method processes actions like spawning, distance checks, and timed effects.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The result of the super class method call or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || (player == null))
		{
			return null;
		}
		
		switch (event)
		{
			case "SPAWN_MAGUEN":
			{
				final Npc maguen = addSpawn(MAGUEN, npc.getLocation(), true, 60000, true);
				maguen.getVariables().set("SUMMON_PLAYER", player);
				maguen.setTitle(player.getName());
				maguen.setRunning();
				maguen.getAI().setIntentionFollow(player);
				maguen.broadcastStatusUpdate();
				showOnScreenMsg(player, NpcStringId.MAGUEN_APPEARANCE, 2, 4000);
				startScriptTimer("DIST_CHECK_TIMER", 1000, maguen, player);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timed events for the Maguen AI logic.<br>
	 * This method processes distance checks and the timed effects of the Maguen.
	 * @param event The name of the timer.
	 * @param npc The {@code Npc} instance involved in the timer.
	 * @param player The {@code Player} instance interacting with the NPC.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || (player == null))
		{
			return;
		}
		
		switch (event)
		{
			case "DIST_CHECK_TIMER":
			{
				if ((npc.calculateDistance3D(player) < 100) && (npc.getVariables().getInt("IS_NEAR_PLAYER") == 0))
				{
					npc.getVariables().set("IS_NEAR_PLAYER", 1);
					startScriptTimer("FIRST_TIMER", 4000, npc, player);
				}
				else
				{
					startScriptTimer("DIST_CHECK_TIMER", 1000, npc, player);
				}
				break;
			}
			case "FIRST_TIMER":
			{
				npc.getAI().stopFollow();
				final int randomEffect = getRandom(1, 3);
				npc.setDisplayEffect(randomEffect);
				npc.getVariables().set("NPC_EFFECT", randomEffect);
				startScriptTimer("SECOND_TIMER", 5000 + getRandom(300), npc, player);
				npc.broadcastSocialAction(getRandom(1, 3));
				break;
			}
			case "SECOND_TIMER":
			{
				final int randomEffect = getRandom(1, 3);
				npc.setDisplayEffect(4);
				npc.setDisplayEffect(randomEffect);
				npc.getVariables().set("NPC_EFFECT", randomEffect);
				startScriptTimer("THIRD_TIMER", 4600 + getRandom(600), npc, player);
				npc.broadcastSocialAction(getRandom(1, 3));
				break;
			}
			case "THIRD_TIMER":
			{
				final int randomEffect = getRandom(1, 3);
				npc.setDisplayEffect(4);
				npc.setDisplayEffect(randomEffect);
				npc.getVariables().set("NPC_EFFECT", randomEffect);
				startScriptTimer("FORTH_TIMER", 4200 + getRandom(900), npc, player);
				npc.broadcastSocialAction(getRandom(1, 3));
				break;
			}
			case "FORTH_TIMER":
			{
				npc.getVariables().set("NPC_EFFECT", 0);
				npc.setDisplayEffect(4);
				startScriptTimer("END_TIMER", 500, npc, player);
				npc.broadcastSocialAction(getRandom(1, 3));
				break;
			}
			case "END_TIMER":
			{
				if (npc.getVariables().getInt("TEST_MAGUEN") == 1)
				{
					final EffectList effectList = player.getEffectList();
					effectList.stopEffects(B_PLASMA1.getSkill().getAbnormalType());
					effectList.stopEffects(C_PLASMA1.getSkill().getAbnormalType());
					effectList.stopEffects(R_PLASMA1.getSkill().getAbnormalType());
					nemoAi().notifyEvent("DECREASE_COUNT", npc, player);
				}
				
				npc.doDie(null);
				break;
			}
		}
	}
	
	/**
	 * Handles logic when a spell is finished by an NPC.<br>
	 * It checks the current plasma levels of the {@code Player}.<br>
	 * Depending on the gathered amounts, it triggers specific rewards or messages.<br>
	 * The method also manages quest timers and pet chance calculations.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who was affected by the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final BuffInfo infoB = player.getEffectList().getFirstBuffInfoByAbnormalType(B_PLASMA1.getSkill().getAbnormalType());
		final BuffInfo infoC = player.getEffectList().getFirstBuffInfoByAbnormalType(C_PLASMA1.getSkill().getAbnormalType());
		final BuffInfo infoR = player.getEffectList().getFirstBuffInfoByAbnormalType(R_PLASMA1.getSkill().getAbnormalType());
		final int b = infoB == null ? 0 : infoB.getSkill().getAbnormalLevel();
		final int c = infoC == null ? 0 : infoC.getSkill().getAbnormalLevel();
		final int r = infoR == null ? 0 : infoR.getSkill().getAbnormalLevel();
		if ((b == 3) && (c == 0) && (r == 0))
		{
			showOnScreenMsg(player, NpcStringId.ENOUGH_MAGUEN_PLASMA_BISTAKON_HAVE_GATHERED, 2, 4000);
			player.getEffectList().stopEffects(B_PLASMA1.getSkill().getAbnormalType());
			npc.setTarget(player);
			npc.doCast((getRandom(100) < 70) ? B_BUFF_1.getSkill() : B_BUFF_2.getSkill());
			maguenPetChance(player);
			startScriptTimer("END_TIMER", 3000, npc, player);
		}
		else if ((b == 0) && (c == 3) && (r == 0))
		{
			showOnScreenMsg(player, NpcStringId.ENOUGH_MAGUEN_PLASMA_COKRAKON_HAVE_GATHERED, 2, 4000);
			player.getEffectList().stopEffects(C_PLASMA1.getSkill().getAbnormalType());
			npc.setTarget(player);
			npc.doCast((getRandom(100) < 70) ? C_BUFF_1.getSkill() : C_BUFF_2.getSkill());
			maguenPetChance(player);
			startScriptTimer("END_TIMER", 3000, npc, player);
		}
		else if ((b == 0) && (c == 0) && (r == 3))
		{
			showOnScreenMsg(player, NpcStringId.ENOUGH_MAGUEN_PLASMA_LEPTILIKON_HAVE_GATHERED, 2, 4000);
			player.getEffectList().stopEffects(R_PLASMA1.getSkill().getAbnormalType());
			npc.setTarget(player);
			npc.doCast((getRandom(100) < 70) ? R_BUFF_1.getSkill() : R_BUFF_2.getSkill());
			maguenPetChance(player);
			startScriptTimer("END_TIMER", 3000, npc, player);
		}
		else if ((b + c + r) == 3)
		{
			if ((b == 1) && (c == 1) && (r == 1))
			{
				final EffectList effectList = player.getEffectList();
				effectList.stopEffects(B_PLASMA1.getSkill().getAbnormalType());
				effectList.stopEffects(C_PLASMA1.getSkill().getAbnormalType());
				effectList.stopEffects(R_PLASMA1.getSkill().getAbnormalType());
				showOnScreenMsg(player, NpcStringId.THE_PLASMAS_HAVE_FILLED_THE_AEROSCOPE_AND_ARE_HARMONIZED, 2, 4000);
				SkillHolder skillToCast = null;
				switch (getRandom(3))
				{
					case 0:
					{
						skillToCast = (getRandom(100) < 70) ? B_BUFF_1 : B_BUFF_2;
						break;
					}
					case 1:
					{
						skillToCast = (getRandom(100) < 70) ? C_BUFF_1 : C_BUFF_2;
						break;
					}
					case 2:
					{
						skillToCast = (getRandom(100) < 70) ? R_BUFF_1 : R_BUFF_2;
						break;
					}
				}
				
				if (skillToCast != null)
				{
					npc.setTarget(player);
					npc.doCast(skillToCast.getSkill());
				}
				
				maguenPetChance(player);
				startScriptTimer("END_TIMER", 3000, npc, player);
			}
			else
			{
				showOnScreenMsg(player, NpcStringId.THE_PLASMAS_HAVE_FILLED_THE_AEROSCOPE_BUT_THEY_ARE_RAMMING_INTO_EACH_OTHER_EXPLODING_AND_DYING, 2, 4000);
				final EffectList effectList = player.getEffectList();
				effectList.stopEffects(B_PLASMA1.getSkill().getAbnormalType());
				effectList.stopEffects(C_PLASMA1.getSkill().getAbnormalType());
				effectList.stopEffects(R_PLASMA1.getSkill().getAbnormalType());
			}
		}
		else
		{
			startScriptTimer("END_TIMER", 1000, npc, player);
		}
		
		npc.setDisplayEffect(4);
	}
	
	/**
	 * Handles logic when an {@code Npc} sees a skill being cast.<br>
	 * This method checks if the caster is the summoner and handles specific machine skills.<br>
	 * It manages buff removals, quest timers, and triggers counter-attacks based on NPC effects.
	 * @param npc The {@code Npc} that sees the skill.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used by the player.
	 * @param targets A list of {@code WorldObject} objects targeted by the skill.
	 * @param isSummon A boolean indicating if the action involves a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		final int npcEffect = npc.getVariables().getInt("NPC_EFFECT");
		if (((skill == MACHINE.getSkill()) && (caster == npc.getVariables().getObject("SUMMON_PLAYER", Player.class))) //
			&& ((npcEffect != 0) && (npc.getVariables().getInt("BLOCKED_SKILLSEE") == 0)))
		{
			final BuffInfo info1 = caster.getEffectList().getFirstBuffInfoByAbnormalType(B_PLASMA1.getSkill().getAbnormalType());
			final BuffInfo info2 = caster.getEffectList().getFirstBuffInfoByAbnormalType(C_PLASMA1.getSkill().getAbnormalType());
			final BuffInfo info3 = caster.getEffectList().getFirstBuffInfoByAbnormalType(R_PLASMA1.getSkill().getAbnormalType());
			final int i1 = info1 == null ? 0 : info1.getSkill().getAbnormalLevel();
			final int i2 = info2 == null ? 0 : info2.getSkill().getAbnormalLevel();
			final int i3 = info3 == null ? 0 : info3.getSkill().getAbnormalLevel();
			caster.getEffectList().stopEffects(B_PLASMA1.getSkill().getAbnormalType());
			caster.getEffectList().stopEffects(C_PLASMA1.getSkill().getAbnormalType());
			caster.getEffectList().stopEffects(R_PLASMA1.getSkill().getAbnormalType());
			cancelScriptTimer("FIRST_TIMER", npc, caster);
			cancelScriptTimer("SECOND_TIMER", npc, caster);
			cancelScriptTimer("THIRD_TIMER", npc, caster);
			cancelScriptTimer("FORTH_TIMER", npc, caster);
			npc.getVariables().set("BLOCKED_SKILLSEE", 1);
			SkillHolder skillToCast = null;
			switch (npcEffect)
			{
				case 1:
				{
					switch (i1)
					{
						case 0:
						{
							skillToCast = B_PLASMA1;
							break;
						}
						case 1:
						{
							skillToCast = B_PLASMA2;
							break;
						}
						case 2:
						{
							skillToCast = B_PLASMA3;
							break;
						}
					}
					break;
				}
				case 2:
				{
					switch (i2)
					{
						case 0:
						{
							skillToCast = C_PLASMA1;
							break;
						}
						case 1:
						{
							skillToCast = C_PLASMA2;
							break;
						}
						case 2:
						{
							skillToCast = C_PLASMA3;
							break;
						}
					}
					break;
				}
				case 3:
				{
					switch (i3)
					{
						case 0:
						{
							skillToCast = R_PLASMA1;
							break;
						}
						case 1:
						{
							skillToCast = R_PLASMA2;
							break;
						}
						case 2:
						{
							skillToCast = R_PLASMA3;
							break;
						}
					}
					break;
				}
			}
			
			if (skillToCast != null)
			{
				npc.setTarget(caster);
				npc.doCast(skillToCast.getSkill());
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It checks if the {@code killer} is in a party.<br>
	 * It may trigger a new spawn event for other party members.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer.isInParty())
		{
			final Player partyMember = getRandomPartyMember(killer);
			final int i0 = 10 + (10 * killer.getParty().getMemberCount());
			if ((getRandom(1000) < i0) && (npc.calculateDistance3D(killer) < 2000) && (npc.calculateDistance3D(partyMember) < 2000))
			{
				notifyEvent("SPAWN_MAGUEN", npc, partyMember);
			}
		}
	}
	
	/**
	 * Calculates and gives a Maguen pet collar to the player based on random chances.<br>
	 * It checks for specific random values to determine if a standard or elite item is awarded.
	 * @param player The {@code Player} who may receive the item.
	 */
	private void maguenPetChance(Player player)
	{
		final int chance1 = getRandom(10000);
		final int chance2 = getRandom(20);
		if ((chance1 == 0) && (chance2 != 0))
		{
			giveItems(player, MAGUEN_PET, 1);
		}
		else if (chance1 == 0)
		{
			giveItems(player, ELITE_MAGUEN_PET, 1);
		}
	}
	
	/**
	 * Retrieves the quest script for the Nemo AI.<br>
	 * This method fetches the {@code Quest} object using the simple name of the {@code Nemo} class.
	 * @return The {@code Quest} instance associated with Nemo.
	 */
	private Quest nemoAi()
	{
		return ScriptManager.getInstance().getScript(Nemo.class.getSimpleName());
	}
}
