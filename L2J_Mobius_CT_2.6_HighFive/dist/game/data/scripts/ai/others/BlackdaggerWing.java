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
 * This class defines the artificial intelligence behavior for the {@code BlackdaggerWing} mob.<br>
 * It handles how this specific entity interacts with players and other creatures in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class BlackdaggerWing extends Script
{
	// NPCs
	private static final int BLACKDAGGER_WING = 25721;
	
	// Skills
	private static final SkillHolder POWER_STRIKE = new SkillHolder(6833, 1);
	private static final SkillHolder RANGE_MAGIC_ATTACK = new SkillHolder(6834, 1);
	
	// Variables
	private static final String MID_HP_FLAG = "MID_HP_FLAG";
	private static final String POWER_STRIKE_CAST_COUNT = "POWER_STRIKE_CAST_COUNT";
	
	// Timers
	private static final String DAMAGE_TIMER = "DAMAGE_TIMER";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	private static final double MID_HP_PERCENTAGE = 0.50;
	
	/**
	 * Initializes a new instance of the {@code BlackdaggerWing} class.<br>
	 * This constructor registers the necessary event IDs for the script.<br>
	 * It prepares the AI to handle attacks, spells, and vision events.
	 */
	public BlackdaggerWing()
	{
		addAttackId(BLACKDAGGER_WING);
		addSpellFinishedId(BLACKDAGGER_WING);
		addCreatureSeeId(BLACKDAGGER_WING);
	}
	
	/**
	 * Handles specific events for the {@code BlackdaggerWing} script.<br>
	 * It checks if the {@code event} matches a timer and updates the NPC behavior.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (DAMAGE_TIMER.equals(event))
		{
			npc.getAI().setIntentionAttack(player);
			startScriptTimer(DAMAGE_TIMER, 30000, npc, player);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the {@code Npc} needs to teleport back to its spawn point.<br>
	 * It also manages special behavior when the {@code Npc} health drops below a certain threshold.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Spawn spawn = npc.getSpawn();
		if (LocationUtil.calculateDistance(npc, spawn, false, false) > MAX_CHASE_DIST)
		{
			npc.teleToLocation(spawn.getX(), spawn.getY(), spawn.getZ());
		}
		
		if ((npc.getCurrentHp() < (npc.getMaxHp() * MID_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(MID_HP_FLAG, false))
		{
			npc.getVariables().set(MID_HP_FLAG, true);
			startScriptTimer(DAMAGE_TIMER, 10000, npc, attacker);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It handles specific logic for attacking targets based on health flags.<br>
	 * The NPC may prioritize casting skills on different targets.
	 * @param npc The {@code Npc} that spotted the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (npc.getVariables().getBoolean(MID_HP_FLAG, false))
		{
			final Creature mostHated = npc.asAttackable().getMostHated();
			if ((mostHated != null) && mostHated.isPlayer() && (mostHated != creature) && (getRandom(5) < 1))
			{
				addSkillCastDesire(npc, creature, RANGE_MAGIC_ATTACK, 99999);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} finishes casting a {@code Skill}.<br>
	 * It tracks the number of times the NPC uses specific skills.<br>
	 * It updates the AI behavior based on the cast count.
	 * @param npc The {@code Npc} that performed the action.
	 * @param player The {@code Player} who was targeted by the skill.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill.getId() == POWER_STRIKE.getSkillId())
		{
			final int castCount = npc.getVariables().getInt(POWER_STRIKE_CAST_COUNT);
			npc.getVariables().set(POWER_STRIKE_CAST_COUNT, castCount + 1);
			if (castCount > 3)
			{
				addSkillCastDesire(npc, player, RANGE_MAGIC_ATTACK, 99999);
				npc.getVariables().set(POWER_STRIKE_CAST_COUNT, 0);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code BlackdaggerWing} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new BlackdaggerWing();
	}
}
