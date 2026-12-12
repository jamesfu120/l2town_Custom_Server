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

import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for the {@code OutpostCaptain} NPC.<br>
 * It handles the logic for how this specific entity interacts with players and its environment.
 * @author DS
 */
public class OutpostCaptain extends Script
{
	// NPCs
	private static final int CAPTAIN = 18466;
	private static final int[] DEFENDERS =
	{
		22357, // Enceinte Defender
		22358, // Enceinte Defender
	};
	
	/**
	 * Initializes the {@code OutpostCaptain} script.<br>
	 * Registers the required NPC IDs for spawning and killing.
	 */
	public OutpostCaptain()
	{
		addKillId(CAPTAIN);
		addSpawnId(CAPTAIN);
		addSpawnId(DEFENDERS);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It opens a specific door and updates the world level if necessary.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates whether the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Door door = DoorData.getInstance().getDoor(20250001);
		if (door != null)
		{
			door.openMe();
		}
		
		if (HellboundEngine.getInstance().getLevel() == 8)
		{
			HellboundEngine.getInstance().setLevel(9);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It handles the initial setup for specific NPCs.<br>
	 * It checks the current level of the {@code HellboundEngine}.<br>
	 * It may delete the NPC or close a door based on the game state.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setRandomWalking(false);
		
		if (npc.getId() == CAPTAIN)
		{
			final int hellboundLevel = HellboundEngine.getInstance().getLevel();
			if ((hellboundLevel < 7) || (hellboundLevel > 8))
			{
				npc.deleteMe();
				npc.getSpawn().stopRespawn();
			}
			else
			{
				final Door door = DoorData.getInstance().getDoor(20250001);
				if (door != null)
				{
					door.closeMe();
				}
			}
		}
	}
}
