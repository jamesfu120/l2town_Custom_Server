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
package ai.others;

import java.util.logging.Level;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.interfaces.ILocational;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the logic for the {@code AltarsOfSacrifice} interactive script.<br>
 * This class manages how players interact with sacrifice altars in the game world.
 * @author HorridoJoho, Janiko, FinalDestination, lion
 */
public class AltarsOfSacrifice extends Script
{
	private class Altar
	{
		private final ILocational _middlePoint;
		private final int[] _bossNpcIds;
		private Npc _spawnedBoss;
		
		protected Altar(ILocational middlePoint, int... bossNpcIds)
		{
			_middlePoint = middlePoint;
			_bossNpcIds = bossNpcIds;
			_spawnedBoss = null;
		}
		
		protected void spawnBoss() throws Exception
		{
			if (!hasBosses() || (_spawnedBoss != null))
			{
				throw new IllegalStateException();
			}
			
			final Spawn spawn = new Spawn(getRandomEntry(_bossNpcIds));
			spawn.setAmount(1);
			spawn.setHeading(getRandom(65536));
			
			final int radius = getRandom(BOSS_MIN_SPAWN_RADIUS, BOSS_MAX_SPAWN_RADIUS);
			final double angleRadians = Rnd.nextDouble() * 2 * Math.PI;
			final int spawnX = (int) (radius * Math.cos(angleRadians)) + _middlePoint.getX();
			final int spawnY = (int) (radius * Math.sin(angleRadians)) + _middlePoint.getY();
			spawn.setXYZ(spawnX, spawnY, GeoEngine.getInstance().getHeight(spawnX, spawnY, _middlePoint.getZ()));
			spawn.stopRespawn();
			_spawnedBoss = spawn.doSpawn(false);
		}
		
		protected void despawnBoss()
		{
			if (_spawnedBoss != null)
			{
				_spawnedBoss.deleteMe();
				_spawnedBoss = null;
			}
		}
		
		protected void unload()
		{
			despawnBoss();
		}
		
		protected boolean hasBosses()
		{
			return _bossNpcIds.length > 0;
		}
		
		protected boolean isBossFighting()
		{
			return (_spawnedBoss != null) && _spawnedBoss.isInCombat();
		}
	}
	
	private static final String EVT_SPAWN_BOSS_PRE = "spawnboss";
	private static final String EVT_DESPAWN_BOSS_PRE = "despawnboss";
	private static final int BOSS_MIN_SPAWN_RADIUS = 250;
	private static final int BOSS_MAX_SPAWN_RADIUS = 500;
	
	// every 240 minutes/4 hours, altars change
	private static final long ALTAR_STATE_CHANGE_DELAY = 240 * 60 * 1000;
	
	// disabling formatter here to make this easily readable
	// @formatter:off
	private final Altar[] _altars = new Altar[]
	{
		// TalkingIsland
		new Altar
		(
			new Location(-92481, 244812, -3505)
		),
		
		// Elven
		new Altar
		(
			new Location(40241, 53974, -3262)
		),
		
		// DarkElven
		new Altar
		(
			new Location(1851, 21697, -3305),
			25750
		),
		
		// Dwarven
		new Altar
		(
			new Location(130133, -180968, -3271),
			25800, 25782
		),
		
		// Orc
		new Altar
		(
			new Location(-45329, -118327, -166),
			25779
		),
		
		// Kamael
		new Altar
		(
			new Location(-104031, 45059, -1417)
		),
		
		// Oren
		new Altar
		(
			new Location(80188, 47037, -3109),
			25767, 25770
		),
		
		// Gludin
		new Altar
		(
			new Location(-86620, 151536, -3018),
			25735, 25738, 25741
		),
		
		// Gludio
		new Altar
		(
			new Location(-14152, 120674, -2935),
			25744, 25747
		),
		
		// Dion
		new Altar
		(
			new Location(16715, 148320, -3210),
			25753, 25754, 25757
		),
		
		// Heine
		new Altar
		(
			new Location(120123, 219164, -3319),
			25773, 25776
		),
		
		// Giran
		new Altar
		(
			new Location(80712, 142538, -3487),
			25760, 25763, 25766
		),
		
		// Aden
		new Altar
		(
			new Location(152720, 24714, -2083),
			25793, 25794, 25797
		),
		
		// Rune
		new Altar
		(
			new Location(28010, -49175, -1278)
		),
		
		// Goddard
		new Altar
		(
			new Location(152274, -57706, -3383),
			25787, 25790
		),
		
		// Schutgart
		new Altar
		(
			new Location(82066, -139418, -2220),
			25784
		),
		
		// Primeval
		new Altar
		(
			new Location(10998, -24068, -3603)
		),
		
		// Dragon Valley
		new Altar
		(
			new Location(69592, 118694, -3417)
		)
	};
	// @formatter:on
	
	/**
	 * This is the main entry point for the {@code AltarsOfSacrifice} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new AltarsOfSacrifice();
	}
	
	/**
	 * Initializes the {@code AltarsOfSacrifice} script.<br>
	 * This constructor sets up the initial state of the altar system.
	 */
	private AltarsOfSacrifice()
	{
		for (int i = 0; i < _altars.length; ++i)
		{
			if (_altars[i].hasBosses())
			{
				startScriptTimer(makeSpawnBossEvt(i), ALTAR_STATE_CHANGE_DELAY);
			}
		}
	}
	
	/**
	 * Handles specific events for the sacrifice altars.<br>
	 * This method manages spawning and despawning boss NPCs based on the provided event string.<br>
	 * It also handles retry logic if a spawn fails or if a boss is still fighting.
	 * @param event The name of the timer to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (isSpawnBossEvt(event))
		{
			final int altarIndex = getSpawnBossIndex(event);
			final Altar altar = _altars[altarIndex];
			try
			{
				altar.spawnBoss();
				startScriptTimer(makeDespawnBossEvt(altarIndex), ALTAR_STATE_CHANGE_DELAY);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to spawn altar boss.", e);
				
				// let's try again to spawn it in 5 seconds
				startScriptTimer(event, 5000);
			}
		}
		else if (isDespawnBossEvt(event))
		{
			final int altarIndex = getDespawnBossIndex(event);
			final Altar altar = _altars[altarIndex];
			if (altar.isBossFighting())
			{
				// periodically check if the altar boss is fighting, only despawn when not fighting anymore
				startScriptTimer(event, 5000);
			}
			else
			{
				altar.despawnBoss();
				startScriptTimer(makeSpawnBossEvt(altarIndex), ALTAR_STATE_CHANGE_DELAY);
			}
		}
	}
	
	/**
	 * Creates a unique event string for spawning a boss.<br>
	 * It combines the base spawn prefix with the specific altar index.
	 * @param altarIndex The index of the altar to use for the event.
	 * @return A formatted string identifying the spawn event.
	 */
	private String makeSpawnBossEvt(int altarIndex)
	{
		return EVT_SPAWN_BOSS_PRE + altarIndex;
	}
	
	/**
	 * Creates a unique event string for despawning a boss.<br>
	 * This method combines the prefix with the provided index.
	 * @param altarIndex The index of the altar to target.
	 * @return A {@code String} representing the despawn event.
	 */
	private String makeDespawnBossEvt(int altarIndex)
	{
		return EVT_DESPAWN_BOSS_PRE + altarIndex;
	}
	
	/**
	 * Checks if the given event is a boss spawn event.<br>
	 * It returns {@code true} if the string starts with the prefix defined in {@code EVT_SPAWN_BOSS_PRE}.
	 * @param event The event name to check.
	 * @return {@code true} if it is a spawn event, {@code false} otherwise.
	 */
	private boolean isSpawnBossEvt(String event)
	{
		return event.startsWith(EVT_SPAWN_BOSS_PRE);
	}
	
	/**
	 * Checks if the provided event string is a despawn boss event.<br>
	 * It returns {@code true} if the event starts with the prefix {@code EVT_DESPAWN_BOSS_PRE}.<br>
	 * Otherwise, it returns {@code false}.
	 * @param event The event string to check.
	 * @return {@code true} if the event is a despawn boss event, {@code false} otherwise.
	 */
	private boolean isDespawnBossEvt(String event)
	{
		return event.startsWith(EVT_DESPAWN_BOSS_PRE);
	}
	
	/**
	 * Extracts the altar index from a spawn boss event string.<br>
	 * This method parses the numeric value following the {@code EVT_SPAWN_BOSS_PRE} prefix.
	 * @param event The raw event string containing the prefix and the index.
	 * @return The parsed integer representing the altar index.
	 */
	private int getSpawnBossIndex(String event)
	{
		return Integer.parseInt(event.substring(EVT_SPAWN_BOSS_PRE.length()));
	}
	
	/**
	 * Retrieves the altar index from a despawn event string.<br>
	 * This method parses the numeric value following the {@code EVT_DESPAWN_BOSS_PRE} prefix.
	 * @param event The raw event string containing the prefix and the index.
	 * @return The parsed integer representing the altar index.
	 */
	private int getDespawnBossIndex(String event)
	{
		return Integer.parseInt(event.substring(EVT_DESPAWN_BOSS_PRE.length()));
	}
	
	/**
	 * Unloads all active altars when the script is stopped.<br>
	 * This method ensures that any spawned bosses are cleaned up properly.
	 * @param removeFromList Determines whether to remove this instance from the internal list.
	 */
	@Override
	public void unload(boolean removeFromList)
	{
		LOGGER.info(getClass().getSimpleName() + ": Unloading altars due to script unloading.");
		for (Altar altar : _altars)
		{
			altar.unload();
		}
		
		super.unload(removeFromList);
	}
}
