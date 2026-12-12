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
package ai.areas.Hellbound;

import java.util.Calendar;

import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Defines the AI behavior and logic for the {@code Ryuminir} NPC.<br>
 * This script handles specific interactions within the {@code Hellbound} area.
 * @author Norvox
 */
public class Ryuminir extends Script
{
	// NPC
	private static final int RYUMINIR = 25936;
	
	// Locations
	private static final Location[] SPAWNS =
	{
		new Location(20970, 256781, -1350),
		new Location(21537, 251284, -1458),
	};
	
	// Misc
	private static final int ALIVE_MILLISECONDS = 3600000;
	private static final String RYUMINIR_RESPAWN_PATTERN = "0 12 * * 6";
	private static SchedulingPattern _respawnPattern = null;
	
	/**
	 * Private constructor for the {@code Ryuminir} class.<br>
	 * It initializes the kill ID and respawn patterns.<br>
	 * It also schedules the initial start task.
	 */
	private Ryuminir()
	{
		addKillId(RYUMINIR);
		_respawnPattern = new SchedulingPattern(RYUMINIR_RESPAWN_PATTERN);
		startScriptTimer("RYUMINIR_START", (getNextRespawn() - System.currentTimeMillis()));
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "RYUMINIR_START":
			{
				if (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == 7)
				{
					try
					{
						final Location loc = getRandomEntry(SPAWNS);
						startScriptTimer("RYUMINIR_DELETE", ALIVE_MILLISECONDS, addSpawn(RYUMINIR, loc.getX(), loc.getY(), loc.getZ(), 49151, false, 0, true));
					}
					catch (Exception e)
					{
					}
				}
				else
				{
					cancelScriptTimer("RYUMINIR_START");
					startScriptTimer("RYUMINIR_START", (getNextRespawn() - System.currentTimeMillis()));
				}
				break;
			}
			case "RYUMINIR_DELETE":
			{
				deleteMe(npc);
				break;
			}
		}
	}
	
	/**
	 * Provides a new instance of the {@code Ryuminir} script.<br>
	 * This method is used to initialize the NPC behavior.
	 * @return A new {@code Script} object.
	 */
	public static Script provider()
	{
		return new Ryuminir();
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for rescheduling tasks after a death event.<br>
	 * It cancels existing tasks and schedules new ones based on the next respawn time.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the entity.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc != null)
		{
			cancelScriptTimer("RYUMINIR_START");
			
			final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
			startScriptTimer("RYUMINIR_START", millsecondsToNextRespawn);
		}
		
		cancelScriptTimer("RYUMINIR_DELETE", npc);
	}
	
	/**
	 * Removes the specified {@code Npc} from the game world.<br>
	 * This method also schedules a new task to handle future respawns.<br>
	 * It cancels any existing start tasks before creating a new one.
	 * @param npc The {@code Npc} instance to be removed.
	 */
	public void deleteMe(Npc npc)
	{
		cancelScriptTimer("RYUMINIR_START");
		
		final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
		startScriptTimer("RYUMINIR_START", millsecondsToNextRespawn);
		
		if (npc != null)
		{
			npc.deleteMe();
		}
	}
	
	/**
	 * Calculates the next scheduled respawn time.<br>
	 * It uses the internal {@code _respawnPattern} to determine when the NPC will reappear.
	 * @return The timestamp in milliseconds for the next respawn.
	 */
	public long getNextRespawn()
	{
		final long respawnTime = _respawnPattern.next(System.currentTimeMillis());
		// LOGGER.info(getClass().getSimpleName() + ": New " + "Ryuminir" + " respawn time to " + Util.formatDate(new Date(respawnTime), "dd.MM.yyyy HH:mm"));
		return respawnTime;
	}
	
	/**
	 * This is the entry point for the {@code Ryuminir} script.<br>
	 * It initializes a new instance of the {@code Ryuminir} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Ryuminir();
	}
}
