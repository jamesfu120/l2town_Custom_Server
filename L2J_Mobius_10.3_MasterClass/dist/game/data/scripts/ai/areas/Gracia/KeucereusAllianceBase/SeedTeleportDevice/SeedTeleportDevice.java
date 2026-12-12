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
package ai.areas.Gracia.KeucereusAllianceBase.SeedTeleportDevice;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code SeedTeleportDevice}.<br>
 * It manages the logic required for the device to function within its designated area.
 * @author St3eT
 */
public class SeedTeleportDevice extends Script
{
	// NPCs
	private static final int SEED_TELEPORT_DEVICE = 15929;
	
	// Locations
	private static final Location SOA = new Location(-175572, 154572, 2712);
	private static final Location SOD = new Location(-247024, 251794, 4336);
	private static final Location SOI = new Location(-213699, 210686, 4408);
	private static final Location SOH = new Location(-147354, 152581, -14048);
	
	// Misc
	private static final int SOH_MIN_LV = 95;
	
	/**
	 * Private constructor for the {@code SeedTeleportDevice} class.<br>
	 * This constructor initializes the NPC IDs and talk events.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private SeedTeleportDevice()
	{
		addStartNpc(SEED_TELEPORT_DEVICE);
		addFirstTalkId(SEED_TELEPORT_DEVICE);
		addTalkId(SEED_TELEPORT_DEVICE);
	}
	
	/**
	 * Handles specific events for the Seed Teleport Device.<br>
	 * It teleports the {@code Player} to different locations based on the event name.<br>
	 * Some events may require a minimum level check before teleporting.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} who triggered the event.
	 * @return A string representing the result or a specific HTML message.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "seedOfAnnihilation":
			{
				player.teleToLocation(SOA);
				break;
			}
			case "seedOfDestruction":
			{
				player.teleToLocation(SOD);
				break;
			}
			case "seedOfInfinity":
			{
				player.teleToLocation(SOI);
				break;
			}
			case "seedOfHellfire":
			{
				if (player.getLevel() < SOH_MIN_LV)
				{
					return "SeedOfHellfire-noLv.html";
				}
				
				player.teleToLocation(SOH);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the filename for the dialogue to display.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code SeedTeleportDevice} class.<br>
	 * It initializes a new instance of the script to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SeedTeleportDevice();
	}
}
