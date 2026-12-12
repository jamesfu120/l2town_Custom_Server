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

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class manages the logic for Naia's cast on the {@code HellboundCore}.<br>
 * It handles the specific script behaviors required for this interaction.
 * @author GKR
 */
public class HellboundCore extends Script
{
	// NPCs
	private static final int NAIA = 18484;
	private static final int HELLBOUND_CORE = 32331;
	
	// Skills
	private static final SkillHolder BEAM = new SkillHolder(5493, 1);
	
	/**
	 * Initializes the {@code HellboundCore} script.<br>
	 * This constructor registers the required spawn IDs for the core mechanics.
	 */
	public HellboundCore()
	{
		addSpawnId(HELLBOUND_CORE, NAIA);
	}
	
	/**
	 * Handles specific events for the {@code HellboundCore}.<br>
	 * This method checks if a cast event occurs and triggers Naia's beam.<br>
	 * It also manages quest timers based on the current level.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance where the event occurred.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("cast") && (HellboundEngine.getInstance().getLevel() <= 6))
		{
			World.forEachVisibleObjectInRange(npc, Creature.class, 900, naia ->
			{
				if ((naia != null) && naia.isMonster() && (naia.getId() == NAIA) && !naia.isDead() && !naia.isChanneling())
				{
					naia.setTarget(npc);
					naia.doCast(BEAM.getSkill());
				}
			});
			startScriptTimer("cast", 10000, npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} enters the world.<br>
	 * It handles specific behaviors based on the NPC's ID.<br>
	 * If the NPC is Naia, it disables random walking.<br>
	 * Otherwise, it starts a quest timer for the cast action.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (npc.getId() == NAIA)
		{
			npc.setRandomWalking(false);
		}
		else
		{
			startScriptTimer("cast", 10000, npc);
		}
	}
}
