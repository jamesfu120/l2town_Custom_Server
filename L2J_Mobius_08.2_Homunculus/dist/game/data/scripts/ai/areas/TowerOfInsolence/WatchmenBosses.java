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
package ai.areas.TowerOfInsolence;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the AI scripts for boss enemies located in the Tower of Insolence.<br>
 * It defines specific behaviors and logic for these unique NPCs.
 * @author Mobius
 */
public class WatchmenBosses extends Script
{
	// NPCs
	private static final int WATCHMAN_OF_THE_FORGOTTEN = 24555;
	private static final int WATCHMAN_OF_THE_RESURRECTED = 24561;
	private static final int WATCHMAN_OF_THE_CURSED = 24567;
	
	// Locations
	private static final Location[] WATCHMAN_OF_THE_FORGOTTEN_LOCATIONS =
	{
		new Location(-86568, 19304, -15429),
		new Location(-82024, 20440, -15426),
		new Location(-79624, 18488, -15429),
		new Location(-77560, 16184, -15426),
		new Location(-77656, 12776, -15429),
		new Location(-82024, 11848, -15426),
		new Location(-80152, 14328, -15429),
		new Location(-83864, 18136, -15429),
		new Location(-83976, 14296, -15429),
	};
	private static final Location[] WATCHMAN_OF_THE_RESURRECTED_LOCATIONS =
	{
		new Location(-83944, 17960, -12933),
		new Location(-80120, 14184, -12933),
		new Location(-80168, 17992, -12933),
		new Location(-83816, 14296, -12933),
		new Location(-86504, 16168, -12929),
		new Location(-85912, 12088, -12933),
		new Location(-82024, 11720, -12929),
		new Location(-80088, 10936, -12933),
		new Location(-77560, 16152, -12929),
	};
	private static final Location[] WATCHMAN_OF_THE_CURSED_LOCATIONS =
	{
		new Location(-77673, 16163, -10306),
		new Location(-79384, 18344, -10309),
		new Location(-82024, 20584, -10306),
		new Location(-84344, 18552, -10309),
		new Location(-86360, 16168, -10306),
		new Location(-86104, 12888, -10309),
		new Location(-83736, 10792, -10309),
		new Location(-83448, 14792, -10306),
		new Location(-80088, 17336, -10309),
		new Location(-84216, 17208, -10309),
		new Location(-80904, 13976, -10309),
	};
	
	/**
	 * Initializes the boss script logic.<br>
	 * Registers kill IDs for specific bosses.<br>
	 * Starts quest timers for spawning all three watchmen.
	 */
	private WatchmenBosses()
	{
		addKillId(WATCHMAN_OF_THE_FORGOTTEN, WATCHMAN_OF_THE_RESURRECTED, WATCHMAN_OF_THE_CURSED);
		
		startScriptTimer("SPAWN_WATCHMAN_OF_THE_FORGOTTEN", 1000);
		startScriptTimer("SPAWN_WATCHMAN_OF_THE_RESURRECTED", 1000);
		startScriptTimer("SPAWN_WATCHMAN_OF_THE_CURSED", 1000);
	}
	
	/**
	 * Handles specific timer events for the Watchmen bosses.<br>
	 * This method triggers NPC spawning based on the provided event string.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} instance associated with the event.
	 * @param player The {@code Player} instance associated with the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SPAWN_WATCHMAN_OF_THE_FORGOTTEN":
			{
				addSpawn(WATCHMAN_OF_THE_FORGOTTEN, getRandomEntry(WATCHMAN_OF_THE_FORGOTTEN_LOCATIONS));
				break;
			}
			case "SPAWN_WATCHMAN_OF_THE_RESURRECTED":
			{
				addSpawn(WATCHMAN_OF_THE_RESURRECTED, getRandomEntry(WATCHMAN_OF_THE_RESURRECTED_LOCATIONS));
				break;
			}
			case "SPAWN_WATCHMAN_OF_THE_CURSED":
			{
				addSpawn(WATCHMAN_OF_THE_CURSED, getRandomEntry(WATCHMAN_OF_THE_CURSED_LOCATIONS));
				break;
			}
		}
	}
	
	/**
	 * Handles logic that occurs when an {@code Npc} is killed.<br>
	 * This method triggers specific script timers based on the NPC's ID.
	 * @param npc The {@code Npc} entity that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was a result of a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case WATCHMAN_OF_THE_FORGOTTEN:
			{
				startScriptTimer("SPAWN_WATCHMAN_OF_THE_FORGOTTEN", 28800000);
				break;
			}
			case WATCHMAN_OF_THE_RESURRECTED:
			{
				startScriptTimer("SPAWN_WATCHMAN_OF_THE_RESURRECTED", 28800000);
				break;
			}
			case WATCHMAN_OF_THE_CURSED:
			{
				startScriptTimer("SPAWN_WATCHMAN_OF_THE_CURSED", 28800000);
				break;
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code WatchmenBosses} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new WatchmenBosses();
	}
}
