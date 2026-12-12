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

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class handles the artificial intelligence for the {@code BleedingFly} mob.<br>
 * It defines the behaviors and actions performed by this specific entity in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class BleedingFly extends Script
{
	// NPCs
	private static final int BLEEDING_FLY = 25720;
	private static final int PARASITIC_LEECH = 25734;
	
	// Skills
	private static final SkillHolder SUMMON_PARASITE_LEECH = new SkillHolder(6832, 1);
	private static final SkillHolder NPC_ACUMEN_LEVEL_3 = new SkillHolder(6915, 3);
	
	// Variables
	private static final String MID_HP_FLAG = "MID_HP_FLAG";
	private static final String LOW_HP_FLAG = "LOW_HP_FLAG";
	private static final String MID_HP_MINION_COUNT = "MID_HP_MINION_COUNT";
	private static final String LOW_HP_MINION_COUNT = "LOW_HP_MINION_COUNT";
	
	// Timers
	private static final String TIMER_MID_HP = "TIMER_MID_HP";
	private static final String TIMER_LOW_HP = "TIMER_LOW_HP";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	private static final double MID_HP_PERCENTAGE = 0.50;
	private static final double MIN_HP_PERCENTAGE = 0.25;
	
	/**
	 * Initializes a new instance of the {@code BleedingFly} class.<br>
	 * This constructor registers the required attack and spawn IDs for the NPC.
	 */
	public BleedingFly()
	{
		addAttackId(BLEEDING_FLY);
		addSpawnId(BLEEDING_FLY);
	}
	
	/**
	 * Handles specific events for the {@code BleedingFly} AI.<br>
	 * This method manages spawning parasites and casting skills based on health timers.<br>
	 * It checks if the {@code Npc} is alive before processing any logic.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance currently executing the script.
	 * @param player The {@code Player} involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (npc.isDead())
		{
			return;
		}
		
		if (TIMER_MID_HP.equals(event))
		{
			final int midHpMinionCount = npc.getVariables().getInt(MID_HP_MINION_COUNT);
			if (midHpMinionCount > 0)
			{
				npc.getVariables().set(MID_HP_MINION_COUNT, midHpMinionCount - 1);
				addSkillCastDesire(npc, npc, SUMMON_PARASITE_LEECH, 99999);
				final int npcX = npc.getX();
				final int npcY = npc.getY();
				final int npcZ = npc.getZ();
				final int npcHeading = npc.getHeading();
				addSpawn(PARASITIC_LEECH, npcX + getRandom(150), npcY + getRandom(150), npcZ, npcHeading, false, 0);
				addSpawn(PARASITIC_LEECH, npcX + getRandom(150), npcY + getRandom(150), npcZ, npcHeading, false, 0);
				if (npc.getVariables().getBoolean(MID_HP_FLAG, false))
				{
					startScriptTimer(TIMER_MID_HP, 140000, npc);
				}
			}
		}
		else if (TIMER_LOW_HP.equals(event) && (npc.getVariables().getInt(LOW_HP_MINION_COUNT) > 0))
		{
			npc.getVariables().set(LOW_HP_MINION_COUNT, npc.getVariables().getInt(LOW_HP_MINION_COUNT) - 1);
			addSkillCastDesire(npc, npc, SUMMON_PARASITE_LEECH, 99999);
			addSkillCastDesire(npc, npc, NPC_ACUMEN_LEVEL_3, 99999);
			final int npcX = npc.getX();
			final int npcY = npc.getY();
			final int npcZ = npc.getZ();
			final int npcHeading = npc.getHeading();
			addSpawn(PARASITIC_LEECH, npcX + getRandom(150), npcY + getRandom(150), npcZ, npcHeading, false, 0);
			addSpawn(PARASITIC_LEECH, npcX + getRandom(150), npcY + getRandom(150), npcZ, npcHeading, false, 0);
			if (npc.getVariables().getBoolean(LOW_HP_FLAG, false))
			{
				startScriptTimer(TIMER_LOW_HP, 80000, npc);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the minion counts for different health states.<br>
	 * The {@code MID_HP_MINION_COUNT} is set to 5.<br>
	 * The {@code LOW_HP_MINION_COUNT} is set to 10.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.getVariables().set(MID_HP_MINION_COUNT, 5);
		npc.getVariables().set(LOW_HP_MINION_COUNT, 10);
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked.<br>
	 * This method checks the health of the {@code Npc} and manages state flags.<br>
	 * It also handles teleportation if the entity moves too far from its spawn point.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (LocationUtil.calculateDistance(npc, npc.getSpawn(), false, false) > MAX_CHASE_DIST)
		{
			npc.teleToLocation(npc.getSpawn().getX(), npc.getSpawn().getY(), npc.getSpawn().getZ());
		}
		
		if ((npc.getCurrentHp() < (npc.getMaxHp() * MID_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(MID_HP_FLAG, false))
		{
			npc.getVariables().set(MID_HP_FLAG, true);
			startScriptTimer(TIMER_MID_HP, 1000, npc);
		}
		
		if ((npc.getCurrentHp() < (npc.getMaxHp() * MIN_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(LOW_HP_FLAG, false))
		{
			npc.getVariables().set(MID_HP_FLAG, false);
			npc.getVariables().set(LOW_HP_FLAG, true);
			startScriptTimer(TIMER_LOW_HP, 1000, npc);
		}
	}
	
	/**
	 * This is the entry point for the {@code BleedingFly} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new BleedingFly();
	}
}
