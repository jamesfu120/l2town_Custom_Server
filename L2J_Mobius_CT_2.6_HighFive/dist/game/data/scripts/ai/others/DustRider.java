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
 * This class defines the artificial intelligence behavior for the {@code DustRider} mob.<br>
 * It handles the logic for how this entity interacts with players and other NPCs in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class DustRider extends Script
{
	private static final int DUST_RIDER = 25719;
	
	// Skills
	private static final SkillHolder NPC_HASTE_LEVEL_3 = new SkillHolder(6914, 3);
	
	// Variables
	private static final String CAST_FLAG = "CAST_FLAG";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	private static final double MIN_HP_PERCENTAGE = 0.30;
	
	/**
	 * Initializes a new instance of the {@code DustRider} class.<br>
	 * This constructor registers the default attack ID for this entity.
	 */
	public DustRider()
	{
		addAttackId(DUST_RIDER);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked.<br>
	 * It checks if the {@code Npc} needs to return to its spawn point.<br>
	 * It also triggers a skill cast if the {@code Npc} health is low.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack came from a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Spawn spawn = npc.getSpawn();
		if (LocationUtil.calculateDistance(npc, spawn, false, false) > MAX_CHASE_DIST)
		{
			npc.teleToLocation(spawn.getX(), spawn.getY(), spawn.getZ());
		}
		
		if (!npc.getVariables().getBoolean(CAST_FLAG, false) && (npc.getCurrentHp() < (npc.getMaxHp() * MIN_HP_PERCENTAGE)))
		{
			npc.getVariables().set(CAST_FLAG, true);
			addSkillCastDesire(npc, npc, NPC_HASTE_LEVEL_3, 99999);
		}
	}
	
	/**
	 * This is the main entry point for the {@code DustRider} script.<br>
	 * It initializes a new instance of the {@code DustRider} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new DustRider();
	}
}
