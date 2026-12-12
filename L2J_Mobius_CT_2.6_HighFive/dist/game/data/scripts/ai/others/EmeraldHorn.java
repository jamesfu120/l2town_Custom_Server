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
package ai.others;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Defines the artificial intelligence behavior for the {@code EmeraldHorn} mob.<br>
 * This class handles how the creature interacts with players and other entities in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class EmeraldHorn extends Script
{
	private static final int EMERALD_HORN = 25718;
	
	// Skills
	private static final SkillHolder REFLECT_ATTACK = new SkillHolder(6823, 1);
	private static final SkillHolder PIERCING_STORM = new SkillHolder(6824, 1);
	private static final SkillHolder BLEED_LEVEL_1 = new SkillHolder(6825, 1);
	private static final SkillHolder BLEED_LEVEL_2 = new SkillHolder(6825, 2);
	
	// Variables
	private static final String HIGH_DAMAGE_FLAG = "HIGH_DAMAGE_FLAG";
	private static final String TOTAL_DAMAGE_COUNT = "TOTAL_DAMAGE_COUNT";
	private static final String CAST_FLAG = "CAST_FLAG";
	
	// Timers
	private static final String DAMAGE_TIMER_15S = "DAMAGE_TIMER_15S";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	
	/**
	 * Initializes a new instance of the {@code EmeraldHorn} class.<br>
	 * This constructor registers the required attack and spell IDs.
	 */
	public EmeraldHorn()
	{
		addAttackId(EMERALD_HORN);
		addSpellFinishedId(EMERALD_HORN);
	}
	
	/**
	 * Handles specific events for the {@code EmeraldHorn} AI.<br>
	 * This method processes logic such as skill casting desires based on timers.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (DAMAGE_TIMER_15S.equals(event))
		{
			if (!npc.getVariables().getBoolean(HIGH_DAMAGE_FLAG, false))
			{
				final Creature mostHated = npc.asAttackable().getMostHated();
				if (mostHated != null)
				{
					if (mostHated.isDead())
					{
						npc.asAttackable().stopHating(mostHated);
					}
					else
					{
						addSkillCastDesire(npc, mostHated, PIERCING_STORM, 99999);
					}
				}
			}
			
			npc.getVariables().set(CAST_FLAG, false);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks for distance limits and tracks accumulated damage.<br>
	 * It triggers specific skill desires based on damage thresholds.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt in this instance.
	 * @param isSummon Whether the attack originated from a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Spawn spawn = npc.getSpawn();
		if (LocationUtil.calculateDistance(npc, spawn, false, false) > MAX_CHASE_DIST)
		{
			npc.teleToLocation(spawn.getX(), spawn.getY(), spawn.getZ());
		}
		
		if (npc.isAffectedBySkill(REFLECT_ATTACK.getSkillId()) && npc.getVariables().getBoolean(CAST_FLAG, false))
		{
			npc.getVariables().set(TOTAL_DAMAGE_COUNT, npc.getVariables().getInt(TOTAL_DAMAGE_COUNT) + damage);
		}
		
		if (npc.getVariables().getInt(TOTAL_DAMAGE_COUNT) > 5000)
		{
			addSkillCastDesire(npc, attacker, BLEED_LEVEL_2, 99999);
			npc.getVariables().set(TOTAL_DAMAGE_COUNT, 0);
			npc.getVariables().set(CAST_FLAG, false);
			npc.getVariables().set(HIGH_DAMAGE_FLAG, true);
		}
		
		if (npc.getVariables().getInt(TOTAL_DAMAGE_COUNT) > 10000)
		{
			addSkillCastDesire(npc, attacker, BLEED_LEVEL_1, 99999);
			npc.getVariables().set(TOTAL_DAMAGE_COUNT, 0);
			npc.getVariables().set(CAST_FLAG, false);
			npc.getVariables().set(HIGH_DAMAGE_FLAG, true);
		}
	}
	
	/**
	 * This method is called when a spell finishes casting.<br>
	 * It handles specific logic for the {@code EmeraldHorn} AI behavior.<br>
	 * It may reset damage counters and trigger new skills based on random chance.
	 * @param npc The {@code Npc} that cast the skill.
	 * @param player The {@code Player} who was targeted by the skill.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (getRandom(5) < 1)
		{
			npc.getVariables().set(TOTAL_DAMAGE_COUNT, 0);
			npc.getVariables().set(CAST_FLAG, true);
			addSkillCastDesire(npc, npc, REFLECT_ATTACK, 99999);
			startScriptTimer(DAMAGE_TIMER_15S, 15 * 1000, npc, player);
		}
	}
	
	/**
	 * This is the entry point for the {@code EmeraldHorn} class.<br>
	 * It initializes a new instance of the {@code EmeraldHorn} script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new EmeraldHorn();
	}
}
