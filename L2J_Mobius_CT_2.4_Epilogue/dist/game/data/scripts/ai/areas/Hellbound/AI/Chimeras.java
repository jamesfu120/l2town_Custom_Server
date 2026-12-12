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
package ai.areas.Hellbound.AI;

import java.util.List;

import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class handles the artificial intelligence for {@code Chimera} mobs.<br>
 * It defines their behaviors and actions within the Hellbound area.
 * @author DS
 */
public class Chimeras extends Script
{
	// NPCs
	private static final int[] NPCS =
	{
		22349, // Chimera of Earth
		22350, // Chimera of Darkness
		22351, // Chimera of Wind
		22352, // Chimera of Fire
	};
	private static final int CELTUS = 22353;
	
	// Locations
	private static final Location[] LOCATIONS =
	{
		new Location(3678, 233418, -3319),
		new Location(2038, 237125, -3363),
		new Location(7222, 240617, -2033),
		new Location(9969, 235570, -1993)
	};
	
	// Skills
	private static final int BOTTLE = 2359; // Magic Bottle
	
	// Items
	private static final int DIM_LIFE_FORCE = 9680;
	private static final int LIFE_FORCE = 9681;
	private static final int CONTAINED_LIFE_FORCE = 9682;
	
	// Misc
	private static final int CONTAINED_LIFE_FORCE_AMOUNT = RatesConfig.RATE_DEATH_DROP_AMOUNT_MULTIPLIER > 1 ? (int) RatesConfig.RATE_DEATH_DROP_AMOUNT_MULTIPLIER : 1; // Retail value is 1
	
	/**
	 * Initializes the {@code Chimeras} script.<br>
	 * Registers specific NPC IDs for skill detection and spawning.
	 */
	public Chimeras()
	{
		addSkillSeeId(NPCS);
		addSpawnId(CELTUS);
		addSkillSeeId(CELTUS);
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
			case "TELEPORT":
			{
				npc.teleToLocation(params.getObject("loc", Location.class), false);
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the current level is {@code 7}.<br>
	 * If so, it moves the {@code Npc} to a random location from the predefined list.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (HellboundEngine.getInstance().getLevel() == 7) // Have random spawn points only in 7 level
		{
			final Location loc = getRandomEntry(LOCATIONS);
			if (!npc.isInsideRadius2D(loc, 200))
			{
				npc.getSpawn().setLocation(loc);
				final StatSet params = new StatSet();
				params.set("loc", loc);
				startScriptTimer("TELEPORT", params, 100, npc);
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a specific skill being used.<br>
	 * This method checks if the {@code Skill} is a magic bottle and triggers special rewards.<br>
	 * It handles item drops and trust updates based on the NPC type.
	 * @param npc The {@code Npc} that is observing the action.
	 * @param caster The {@code Player} who performed the skill.
	 * @param skill The {@code Skill} object being used.
	 * @param targets A list of {@code WorldObject} objects targeted by the skill.
	 * @param isSummon A boolean indicating if the skill is a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		if (((skill.getId() == BOTTLE) && !npc.isDead()) //
			&& ((!targets.isEmpty()) && (targets.get(0) == npc)) //
			&& (npc.getCurrentHp() < (npc.getMaxHp() * 0.1)))
		{
			if (HellboundEngine.getInstance().getLevel() == 7)
			{
				HellboundEngine.getInstance().updateTrust(3, true);
			}
			
			npc.setDead(true);
			if (npc.getId() == CELTUS)
			{
				npc.dropItem(caster, CONTAINED_LIFE_FORCE, CONTAINED_LIFE_FORCE_AMOUNT);
			}
			else
			{
				if (getRandom(100) < 80)
				{
					npc.dropItem(caster, DIM_LIFE_FORCE, 1);
				}
				else if (getRandom(100) < 80)
				{
					npc.dropItem(caster, LIFE_FORCE, 1);
				}
			}
			
			npc.onDecay();
		}
	}
}
