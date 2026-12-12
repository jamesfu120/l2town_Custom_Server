/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package ai.areas.Conquest.ConquestTeleportDevice;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code ConquestTeleportDevice}.<br>
 * It manages how players interact with teleportation devices within conquest areas.
 * @author CostyKiller
 */
public class ConquestTeleportDevice extends Script
{
	// Teleport Device 1.
	private static final int DEVICE2 = 34597; // Teleport Device 2
	
	// Locations
	private static final Location[] HUNT_LOCS =
	{
		new Location(-10724, -200409, -3468), // Zone 1 - Asa
		new Location(-28380, -214417, -3200), // Zone 2 - Anima
		new Location(-2570, -213261, -3603), // Zone 3 - Nox
		new Location(-11731, -215556, -2800), // Zone 4 - Callide Hall
		new Location(-24036, -220963, -3511) // Eigis Seat
	};
	
	/**
	 * Private constructor for the {@code ConquestTeleportDevice} class.<br>
	 * This constructor initializes the required talk IDs.<br>
	 * It registers {@code DEVICE2} as a valid talk ID.
	 */
	private ConquestTeleportDevice()
	{
		addTalkId(DEVICE2);
		addFirstTalkId(DEVICE2);
	}
	
	/**
	 * Handles specific events for the teleport device.<br>
	 * It teleports a {@code Player} to different locations based on the provided event string.
	 * @param event The name of the event to trigger, such as "goHunting1".
	 * @param npc The {@code Npc} entity that triggered the event.
	 * @param player The {@code Player} who will be teleported.
	 * @return A {@code null} value or an HTML string.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "goHunting1":
			{
				player.teleToLocation(HUNT_LOCS[0], 0, player.getInstanceWorld());
				break;
			}
			case "goHunting2":
			{
				player.teleToLocation(HUNT_LOCS[1], 0, player.getInstanceWorld());
				break;
			}
			case "goHunting3":
			{
				player.teleToLocation(HUNT_LOCS[2], 0, player.getInstanceWorld());
				break;
			}
			case "goHunting4":
			{
				player.teleToLocation(HUNT_LOCS[3], 0, player.getInstanceWorld());
				break;
			}
			case "goHunting5":
			{
				player.teleToLocation(HUNT_LOCS[4], 0, player.getInstanceWorld());
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It checks if the {@code Npc} is a specific teleport device.<br>
	 * If it matches, it returns the corresponding HTML file path.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A {@code String} containing the HTML filename or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.getId() == DEVICE2)
		{
			return "34597.htm";
		}
		
		return null;
	}
	
	/**
	 * This is the entry point for the {@code ConquestTeleportDevice} class.<br>
	 * It initializes a new instance of the script to start the application.
	 * @param args Command line arguments passed during startup.
	 */
	public static void main(String[] args)
	{
		new ConquestTeleportDevice();
	}
}
