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
package ai.areas.Rune.SwampOfScreams;

import java.util.Calendar;
import java.util.concurrent.atomic.AtomicReference;

import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.SpawnGroup;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Manages the siege event logic for the {@code SwampOfScreams} area.<br>
 * This class handles the spawning and behavior of NPCs during the siege.
 * @author Tanatos
 */
public class SwampOfScreamsSiege extends Script
{
	// NPCs
	private static final int[] SWAMP_MONSTERS =
	{
		24570,
		24571,
		24572,
		24573
	};
	private static final int SWAMP_PETRA = 24574;
	private static final AtomicReference<SpawnTemplate> SPAWN_SWAMP_MONSTERS = new AtomicReference<>();
	
	// Schedule: 10-11 & 22-23
	private static final int[] DAY_TIME =
	{
		10,
		00
	};
	private static final int[] NIGHT_TIME =
	{
		22,
		00
	};
	private static final long DESPAWN_DELAY = 3600000;
	private static boolean _daytime = false;
	
	/**
	 * Initializes the {@code SwampOfScreamsSiege} script.<br>
	 * Registers monster IDs for killing.<br>
	 * Schedules the day and night time events.
	 */
	private SwampOfScreamsSiege()
	{
		addKillId(SWAMP_MONSTERS);
		scheduleDayTime();
		scheduleNightTime();
		LOGGER.info("Swamp of Screams siege starts from 10:00 to 11:00 and from 22:00 to 23:00.");
	}
	
	/**
	 * Handles specific script events for the Swamp of Screams siege.<br>
	 * It manages monster spawning and despawning based on time cycles.<br>
	 * This method processes messages and updates world states for players.
	 * @param event The name of the timer to be processed.
	 * @param npc The {@code Npc} instance associated with the timer.
	 * @param player The {@code Player} instance associated with the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "day_time_spawn":
			{
				World.getPlayers().forEach(p -> showOnScreenMsg(p, NpcStringId.HERALD_S_ANNOUNCEMENT_10_00_11_00_MONSTERS_ARE_SPAWNING_IN_THE_SWAMP_OF_SCREAMS_KILL_THEM_ALL, 2, 10000, true));
				SPAWN_SWAMP_MONSTERS.set(SpawnData.getInstance().getSpawnByName("SwampOfScreamsMonsters"));
				SPAWN_SWAMP_MONSTERS.get().getGroups().forEach(SpawnGroup::spawnAll);
				_daytime = true;
				startScriptTimer("despawn", DESPAWN_DELAY);
				break;
			}
			case "night_time_spawn":
			{
				World.getPlayers().forEach(p -> showOnScreenMsg(p, NpcStringId.HERALD_S_ANNOUNCEMENT_10_00_P_M_11_00_P_M_MONSTERS_ARE_INVADING_THE_SWAMP_OF_SCREAMS_AT_NIGHT_TIME, 2, 10000, true));
				SPAWN_SWAMP_MONSTERS.set(SpawnData.getInstance().getSpawnByName("SwampOfScreamsMonsters"));
				SPAWN_SWAMP_MONSTERS.get().getGroups().forEach(SpawnGroup::spawnAll);
				_daytime = false;
				startScriptTimer("despawn", DESPAWN_DELAY);
				break;
			}
			case "despawn":
			{
				if (_daytime)
				{
					World.getPlayers().forEach(p -> showOnScreenMsg(p, NpcStringId.HERALD_S_ANNOUNCEMENT_10_P_M_11_00_P_M_MONSTERS_OF_THE_SWAMP_OF_SCREAMS_HAVE_FLED_AWAY, 2, 10000, true));
					scheduleDayTime();
				}
				else
				{
					World.getPlayers().forEach(p -> showOnScreenMsg(p, NpcStringId.HERALD_S_ANNOUNCEMENT_10_00_11_00_MONSTERS_OF_THE_SWAMP_OF_SCREAMS_ARE_DEFEATED, 2, 10000, true));
					scheduleNightTime();
				}
				
				SPAWN_SWAMP_MONSTERS.set(SpawnData.getInstance().getSpawnByName("SwampOfScreamsMonsters"));
				SPAWN_SWAMP_MONSTERS.get().getGroups().forEach(SpawnGroup::despawnAll);
				break;
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed.<br>
	 * This method checks if the killed entity is a specific monster type.<br>
	 * It may trigger the spawning of a new entity based on a random chance.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((ArrayUtil.contains(SWAMP_MONSTERS, npc.getId())) && (getRandom(100) < 3))
		{
			addSpawn(SWAMP_PETRA, npc.getLocation(), false, 600000, false);
		}
	}
	
	/**
	 * Schedules the next daytime event.<br>
	 * It calculates the time until the next day based on {@code DAY_TIME}.<br>
	 * The method starts a quest timer for the {@code day_time_spawn} event.
	 */
	private void scheduleDayTime()
	{
		final Calendar nextDayTime = TimeUtil.getNextTime(DAY_TIME[0], DAY_TIME[1]);
		startScriptTimer("day_time_spawn", nextDayTime.getTimeInMillis() - System.currentTimeMillis());
	}
	
	/**
	 * Schedules the start of the night time event.<br>
	 * It calculates the duration until the next {@code NIGHT_TIME}.<br>
	 * Then it starts a quest timer for the {@code night_time_spawn} event.
	 */
	private void scheduleNightTime()
	{
		final Calendar nextNightTime = TimeUtil.getNextTime(NIGHT_TIME[0], NIGHT_TIME[1]);
		startScriptTimer("night_time_spawn", nextNightTime.getTimeInMillis() - System.currentTimeMillis());
	}
	
	/**
	 * This is the entry point for the {@code SwampOfScreamsSiege} script.<br>
	 * It initializes a new instance of the class to start the siege logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SwampOfScreamsSiege();
	}
}
