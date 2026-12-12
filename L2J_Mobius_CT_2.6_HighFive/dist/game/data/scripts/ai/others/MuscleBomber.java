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
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class defines the artificial intelligence behavior for the {@code MuscleBomber} NPC.<br>
 * It handles how this specific mob interacts with players and other entities in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class MuscleBomber extends Script
{
	// NPC
	private static final int MUSCLE_BOMBER = 25724;
	private static final int DRAKOS_ASSASSIN = 22823;
	
	// Skills
	private static final SkillHolder ENHANCE_LEVEL_1 = new SkillHolder(6842, 1);
	private static final SkillHolder ENHANCE_LEVEL_2 = new SkillHolder(6842, 2);
	
	// Variables
	private static final String HIGH_HP_FLAG = "HIGH_HP_FLAG";
	private static final String MED_HP_FLAG = "MED_HP_FLAG";
	private static final String LIMIT_FLAG = "LIMIT_FLAG";
	
	// Timers
	private static final String TIMER_SUMMON = "TIMER_SUMMON";
	private static final String TIMER_LIMIT = "TIMER_LIMIT";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	private static final double HIGH_HP_PERCENTAGE = 0.80;
	private static final double MED_HP_PERCENTAGE = 0.50;
	
	/**
	 * Initializes a new instance of the {@code MuscleBomber} class.<br>
	 * This constructor registers the required attack ID for the NPC.
	 */
	public MuscleBomber()
	{
		addAttackId(MUSCLE_BOMBER);
	}
	
	/**
	 * Handles specific events for the {@code MuscleBomber} script.<br>
	 * It manages timers and spawning logic based on the provided event type.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case TIMER_LIMIT:
			{
				npc.getVariables().set(LIMIT_FLAG, true);
				break;
			}
			case TIMER_SUMMON:
			{
				if (!npc.isDead() && !npc.getVariables().getBoolean(LIMIT_FLAG, false))
				{
					if (player != null)
					{
						final int npcX = npc.getX();
						final int npcY = npc.getY();
						final int npcZ = npc.getZ();
						final int npcHeading = npc.getHeading();
						addAttackDesire(addSpawn(DRAKOS_ASSASSIN, npcX + getRandom(100), npcY + getRandom(10), npcZ, npcHeading, false, 0), player);
						addAttackDesire(addSpawn(DRAKOS_ASSASSIN, npcX + getRandom(100), npcY + getRandom(10), npcZ, npcHeading, false, 0), player);
					}
					
					startScriptTimer(TIMER_SUMMON, 60000, npc, player);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks health thresholds to trigger specific skills and timers.<br>
	 * It also ensures the {@code Npc} teleports back if it moves too far from its spawn.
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
		
		final double currentHp = npc.getCurrentHp();
		final int maxHp = npc.getMaxHp();
		if ((currentHp < (maxHp * HIGH_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(HIGH_HP_FLAG, false))
		{
			npc.getVariables().set(HIGH_HP_FLAG, true);
			addSkillCastDesire(npc, npc, ENHANCE_LEVEL_1, 99999);
		}
		
		if ((currentHp < (maxHp * MED_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(MED_HP_FLAG, false))
		{
			npc.getVariables().set(MED_HP_FLAG, true);
			addSkillCastDesire(npc, npc, ENHANCE_LEVEL_2, 99999);
			startScriptTimer(TIMER_SUMMON, 60000, npc, attacker);
			startScriptTimer(TIMER_LIMIT, 300000, npc, attacker);
		}
	}
	
	/**
	 * This is the entry point for the {@code MuscleBomber} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new MuscleBomber();
	}
}
