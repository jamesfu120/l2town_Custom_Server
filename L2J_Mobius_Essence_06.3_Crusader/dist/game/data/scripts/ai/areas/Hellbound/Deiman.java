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
import org.l2jmobius.gameserver.entity.zone.type.ScriptZone;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class handles the specific logic for the {@code Deiman} area.<br>
 * It manages environmental scripts and behaviors unique to this location.
 * @author Norvox
 */
public class Deiman extends Script
{
	// NPC
	private static final int DEIMAN = 25933;
	
	// Locations
	private static final Location[] SPAWNS =
	{
		new Location(2149, 237500, -3326),
		new Location(1752, 233508, -3313),
	};
	
	// Zone
	private static final ScriptZone ZONE = ZoneManager.getInstance().getZoneByName("hellboud_island1", ScriptZone.class);
	
	// Misc
	private static final int ALIVE_MILLISECONDS = 3600000;
	private static final String DEIMAN_RESPAWN_PATTERN = "0 11 * * 6";
	private static SchedulingPattern _respawnPattern = null;
	
	/**
	 * Private constructor for the {@code Deiman} class.<br>
	 * It initializes the kill ID and the respawn pattern.<br>
	 * It also schedules the initial start task using a script timer.
	 */
	private Deiman()
	{
		addKillId(DEIMAN);
		_respawnPattern = new SchedulingPattern(DEIMAN_RESPAWN_PATTERN);
		startScriptTimer("DEIMAN_START", (getNextRespawn() - System.currentTimeMillis()));
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "DEIMAN_START":
			{
				final Calendar calendar = Calendar.getInstance();
				if (calendar.get(Calendar.DAY_OF_WEEK) == 7)
				{
					try
					{
						final Location loc = getRandomEntry(SPAWNS);
						startScriptTimer("DEIMAN_DELETE", ALIVE_MILLISECONDS, addSpawn(DEIMAN, loc.getX(), loc.getY(), loc.getZ(), 49151, false, 0, true));
						ZONE.broadcastPacket(new ExShowScreenMessage("Raidboss: Mutant Deiman - Spawned", 6000));
					}
					catch (Exception e)
					{
					}
				}
				else
				{
					cancelScriptTimer("DEIMAN_START");
					startScriptTimer("DEIMAN_START", (getNextRespawn() - System.currentTimeMillis()));
				}
				break;
			}
			case "DEIMAN_DELETE":
			{
				deleteMe(npc);
				break;
			}
		}
	}
	
	/**
	 * Provides a new instance of the {@code Deiman} script.<br>
	 * This method is used to initialize the script for the game engine.
	 * @return A new {@code Script} object of type {@code Deiman}.
	 */
	public static Script provider()
	{
		return new Deiman();
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for resetting spawn timers and tasks.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Whether the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc != null)
		{
			cancelScriptTimer("DEIMAN_START");
			
			final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
			startScriptTimer("DEIMAN_START", millsecondsToNextRespawn);
		}
		
		cancelScriptTimer("DEIMAN_DELETE", npc);
	}
	
	/**
	 * Removes the specified {@code Npc} from the game world.<br>
	 * This method also schedules a new task to handle future respawns.<br>
	 * It cancels any existing start tasks before creating a new one.
	 * @param npc The {@code Npc} instance to be removed.
	 */
	public void deleteMe(Npc npc)
	{
		cancelScriptTimer("DEIMAN_START");
		
		final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
		startScriptTimer("DEIMAN_START", millsecondsToNextRespawn);
		
		if (npc != null)
		{
			npc.deleteMe();
		}
	}
	
	/**
	 * Calculates the timestamp for the next scheduled respawn.<br>
	 * It uses the internal {@code _respawnPattern} to determine the time.
	 * @return The epoch milliseconds of the next respawn.
	 */
	public long getNextRespawn()
	{
		final long respawnTime = _respawnPattern.next(System.currentTimeMillis());
		// LOGGER.info(getClass().getSimpleName() + ": New " + "Deiman" + " respawn time to " + Util.formatDate(new Date(respawnTime), "dd.MM.yyyy HH:mm"));
		return respawnTime;
	}
	
	/**
	 * This is the entry point for the {@code Deiman} script.<br>
	 * It initializes a new instance of the {@code Deiman} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Deiman();
	}
}
