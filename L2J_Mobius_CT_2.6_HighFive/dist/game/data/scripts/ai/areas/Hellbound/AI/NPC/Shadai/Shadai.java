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
package ai.areas.Hellbound.AI.NPC.Shadai;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.taskmanagers.GameTimeTaskManager;

/**
 * This class defines the artificial intelligence behavior for the {@code Shadai} NPC.<br>
 * It handles the logic and actions performed by this entity within the game world.
 * @author GKR
 */
public class Shadai extends Script
{
	// NPCs
	private static final int SHADAI = 32347;
	
	// Locations
	private static final Location DAY_COORDS = new Location(16882, 238952, 9776);
	private static final Location NIGHT_COORDS = new Location(9064, 253037, -1928);
	
	/**
	 * Initializes a new instance of the {@code Shadai} class.<br>
	 * This constructor registers the NPC spawn ID for this script.
	 */
	public Shadai()
	{
		addSpawnId(SHADAI);
	}
	
	/**
	 * Handles specific events for the {@code Shadai} NPC.<br>
	 * This method checks if the NPC needs to move based on the current time of day.<br>
	 * It validates the position and teleports the NPC if it is out of bounds.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("VALIDATE_POS") && (npc != null))
		{
			Location coords = DAY_COORDS;
			boolean mustRevalidate = false;
			final int npcX = npc.getX();
			if ((npcX != NIGHT_COORDS.getX()) && GameTimeTaskManager.getInstance().isNight())
			{
				coords = NIGHT_COORDS;
				mustRevalidate = true;
			}
			else if ((npcX != DAY_COORDS.getX()) && !GameTimeTaskManager.getInstance().isNight())
			{
				mustRevalidate = true;
			}
			
			if (mustRevalidate)
			{
				npc.getSpawn().setLocation(coords);
				npc.teleToLocation(coords);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is first created.<br>
	 * It initializes the quest timer for the NPC.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("VALIDATE_POS", 60000, npc, true);
	}
}
