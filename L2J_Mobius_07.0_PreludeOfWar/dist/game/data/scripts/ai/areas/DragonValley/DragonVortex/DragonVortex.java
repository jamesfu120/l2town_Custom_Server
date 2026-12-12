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
package ai.areas.DragonValley.DragonVortex;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code DragonVortex} area.<br>
 * It defines the behaviors and logic for NPCs within this specific zone.
 * @author Adry_85, Mobius
 */
public class DragonVortex extends Script
{
	// NPC
	private static final int VORTEX = 32871;
	
	// Raids
	private static final int[] RAIDS =
	{
		25718, // Emerald Horn
		25719, // Dust Rider
		25720, // Bleeding Fly
		25721, // Blackdagger Wing
		25722, // Shadow Summoner
		25723, // Spike Slasher
		25724, // Muscle Bomber
	};
	
	// Item
	private static final int LARGE_DRAGON_BONE = 17248;
	
	// Misc
	// Every vortex sends its raid to one fixed spot.
	private static final Location[] RAID_SPOTS =
	{
		new Location(84126, 119909, -2944),
		new Location(91770, 113917, -3072),
		new Location(104432, 122144, -3772),
		new Location(121848, 115584, -3640)
	};
	
	/**
	 * Private constructor for the {@code DragonVortex} class.<br>
	 * This constructor initializes the script with required NPC IDs.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private DragonVortex()
	{
		addStartNpc(VORTEX);
		addFirstTalkId(VORTEX);
		addTalkId(VORTEX);
	}
	
	/**
	 * Handles specific events for the Dragon Vortex script.<br>
	 * It manages item checks and spawns raids based on the event type.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the HTML file to display or the result of the super method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("Spawn".equals(event))
		{
			if (!hasQuestItems(player, LARGE_DRAGON_BONE))
			{
				return "32871-noItem.html";
			}
			else if (npc.isScriptValue(1))
			{
				return "32871-noTime.html";
			}
			
			takeItems(player, LARGE_DRAGON_BONE, 1);
			final int random = getRandom(100);
			int raid = 0;
			if (random < 3)
			{
				raid = RAIDS[6]; // Muscle Bomber
			}
			else if (random < 8)
			{
				raid = RAIDS[5]; // Shadow Summoner
			}
			else if (random < 15)
			{
				raid = RAIDS[4]; // Spike Slasher
			}
			else if (random < 25)
			{
				raid = RAIDS[3]; // Blackdagger Wing
			}
			else if (random < 45)
			{
				raid = RAIDS[2]; // Bleeding Fly
			}
			else if (random < 67)
			{
				raid = RAIDS[1]; // Dust Rider
			}
			else
			{
				raid = RAIDS[0]; // Emerald Horn
			}
			
			Location raidSpot = RAID_SPOTS[0];
			double closestDistance = npc.calculateDistance3D(raidSpot);
			for (Location spot : RAID_SPOTS)
			{
				final double distance = npc.calculateDistance3D(spot);
				if (distance < closestDistance)
				{
					closestDistance = distance;
					raidSpot = spot;
				}
			}
			
			addSpawn(raid, raidSpot, false, 0, true);
			startScriptTimer("RESET", 60000, npc);
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Dragon Vortex script.<br>
	 * It resets the vortex once the raid cooldown has passed.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ("RESET".equals(event))
		{
			npc.setScriptValue(0);
		}
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method determines which dialogue file to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the main entry point for the {@code DragonVortex} script.<br>
	 * It initializes a new instance of the {@code DragonVortex} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DragonVortex();
	}
}
