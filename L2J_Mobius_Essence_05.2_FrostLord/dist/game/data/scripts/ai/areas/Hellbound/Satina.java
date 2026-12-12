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
 * This class handles the specific AI behavior and logic for the {@code Satina} NPC.<br>
 * It defines how this entity interacts with players within its designated area.
 * @author Norvox
 */
public class Satina extends Script
{
	// NPC
	private static final int SATINA = 25934;
	
	// Locations
	private static final Location[] SPAWNS =
	{
		new Location(7647, 242440, -2429),
		new Location(8209, 236339, -2290),
	};
	
	// Zone
	private static final ScriptZone ZONE = ZoneManager.getInstance().getZoneByName("hellboud_island1", ScriptZone.class);
	
	// Misc
	private static final int ALIVE_MILLISECONDS = 3600000;
	private static final String SATINA_RESPAWN_PATTERN = "0 14 * * 6";
	private static SchedulingPattern _respawnPattern = null;
	
	/**
	 * This is a private constructor for the {@code Satina} class.<br>
	 * It initializes the required script IDs and scheduling patterns.<br>
	 * It also sets up the initial task to start the NPC logic.
	 */
	private Satina()
	{
		addKillId(SATINA);
		_respawnPattern = new SchedulingPattern(SATINA_RESPAWN_PATTERN);
		startScriptTimer("SATINA_START", (getNextRespawn() - System.currentTimeMillis()));
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SATINA_START":
			{
				final Calendar calendar = Calendar.getInstance();
				if (calendar.get(Calendar.DAY_OF_WEEK) == 7)
				{
					try
					{
						final Location loc = getRandomEntry(SPAWNS);
						startScriptTimer("SATINA_DELETE", ALIVE_MILLISECONDS, addSpawn(SATINA, loc.getX(), loc.getY(), loc.getZ(), 49151, false, 0, true));
						ZONE.broadcastPacket(new ExShowScreenMessage("Raidboss: Vampire Queen Satina - Spawned", 6000));
					}
					catch (Exception e)
					{
					}
				}
				else
				{
					cancelScriptTimer("SATINA_START");
					startScriptTimer("SATINA_START", (getNextRespawn() - System.currentTimeMillis()));
				}
				break;
			}
			case "SATINA_DELETE":
			{
				deleteMe(npc);
				break;
			}
		}
	}
	
	/**
	 * Provides an instance of the {@code Satina} script.<br>
	 * This method is used to initialize the script for the game engine.
	 * @return A new instance of the {@code Satina} class.
	 */
	public static Script provider()
	{
		return new Satina();
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for resetting spawn tasks and clearing existing timers.
	 * @param npc The {@code Npc} that was just defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was triggered by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc != null)
		{
			cancelScriptTimer("SATINA_START");
			
			final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
			startScriptTimer("SATINA_START", millsecondsToNextRespawn);
		}
		
		cancelScriptTimer("SATINA_DELETE", npc);
	}
	
	/**
	 * Removes the specified {@code Npc} from the game world.<br>
	 * This method also cancels any active tasks and schedules a new respawn task.
	 * @param npc The {@code Npc} instance to be deleted.
	 */
	public void deleteMe(Npc npc)
	{
		cancelScriptTimer("SATINA_START");
		
		final long millsecondsToNextRespawn = (getNextRespawn() - System.currentTimeMillis());
		startScriptTimer("SATINA_START", millsecondsToNextRespawn);
		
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
		// LOGGER.info(getClass().getSimpleName() + ": New " + "Satina" + " respawn time to " + Util.formatDate(new Date(respawnTime), "dd.MM.yyyy HH:mm"));
		return respawnTime;
	}
	
	/**
	 * This is the entry point for the {@code Satina} class.<br>
	 * It initializes a new instance of the {@code Satina} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Satina();
	}
}
