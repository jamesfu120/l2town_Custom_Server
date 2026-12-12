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
package ai.areas.DungeonOfAbyss.Tores;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the AI behavior for NPCs located in the {@code Tores} area.<br>
 * It defines specific scripts and actions for entities within this dungeon zone.
 * @author QuangNguyen
 */
public class Tores extends Script
{
	// NPC
	private static final int TORES = 31778;
	
	// Locations
	private static final Map<String, Location> LOCATIONS = new HashMap<>();
	static
	{
		// move from Tores
		LOCATIONS.put("1", new Location(-120325, -182444, -6752)); // Move to Magrit
		LOCATIONS.put("2", new Location(-109202, -180546, -6751)); // Move to Iris
	}
	
	/**
	 * Private constructor for the {@code Tores} class.<br>
	 * This constructor initializes the script with necessary NPC and talk IDs.
	 */
	private Tores()
	{
		addStartNpc(TORES);
		addTalkId(TORES);
		addFirstTalkId(TORES);
	}
	
	/**
	 * This method handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the filename of the dialogue window.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "31778.htm";
	}
	
	/**
	 * Handles specific events for the {@code Tores} script.<br>
	 * It checks the level of the {@code Player} before teleporting them to a location.<br>
	 * If the requirements are not met, it returns an error message.
	 * @param event The unique identifier for the action to perform.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the result of the event or a specific HTML file path.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "1":
			{
				final Location loc = LOCATIONS.get(event);
				final int level = player.getLevel();
				if ((level > 39) && (level < 45))
				{
					player.teleToLocation(loc, true);
				}
				else
				{
					return "31778-no_level.htm";
				}
				break;
			}
			case "2":
			{
				final Location loc = LOCATIONS.get(event);
				final int level = player.getLevel();
				if ((level > 44) && (level < 50))
				{
					player.teleToLocation(loc, true);
				}
				else
				{
					return "31778-no_level01.htm";
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * This is the entry point for the {@code Tores} class.<br>
	 * It initializes a new instance of the {@code Tores} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Tores();
	}
}
