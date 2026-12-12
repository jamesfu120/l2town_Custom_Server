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
package ai.others;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class manages the spawning of minions and Teleportation Cubes.<br>
 * It also handles the logic for minion despawning when they are idle.
 * @author GKR
 */
public class Epidos extends Script
{
	private static final int[] EPIDOSES =
	{
		25609,
		25610,
		25611,
		25612
	};
	
	private static final int[] MINIONS =
	{
		25605,
		25606,
		25607,
		25608
	};
	
	private static final int[] MINIONS_COUNT =
	{
		3,
		6,
		11
	};
	
	private final Map<Integer, Double> _lastHp = new ConcurrentHashMap<>();
	
	/**
	 * Initializes the {@code Epidos} script.<br>
	 * Registers the required IDs for spawning and killing events.
	 */
	private Epidos()
	{
		addKillId(EPIDOSES);
		addSpawnId(EPIDOSES);
	}
	
	/**
	 * Handles specific script events for the {@code Epidos} entity.<br>
	 * It manages minion spawning based on health changes and handles idle despawning.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance where the event occurs.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("check_minions"))
		{
			final int objectId = npc.getObjectId();
			if ((getRandom(1000) > 250) && _lastHp.containsKey(objectId))
			{
				final int hpDecreasePercent = (int) (((_lastHp.get(objectId) - npc.getCurrentHp()) * 100) / npc.getMaxHp());
				int minionsCount = 0;
				final int spawnedMinions = npc.asMonster().getMinionList().getSpawnedMinionCount();
				
				if ((hpDecreasePercent > 5) && (hpDecreasePercent <= 15) && (spawnedMinions <= 9))
				{
					minionsCount = MINIONS_COUNT[0];
				}
				else if ((((hpDecreasePercent > 1) && (hpDecreasePercent <= 5)) || ((hpDecreasePercent > 15) && (hpDecreasePercent <= 30))) && (spawnedMinions <= 6))
				{
					minionsCount = MINIONS_COUNT[1];
				}
				else if (spawnedMinions == 0)
				{
					minionsCount = MINIONS_COUNT[2];
				}
				
				for (int i = 0; i < minionsCount; i++)
				{
					MinionList.spawnMinion(npc.asMonster(), MINIONS[Arrays.binarySearch(EPIDOSES, npc.getId())]);
				}
				
				_lastHp.put(objectId, npc.getCurrentHp());
			}
			
			startScriptTimer("check_minions", 10000, npc);
		}
		else if (event.equalsIgnoreCase("check_idle"))
		{
			if (npc.getAI().getIntention() == Intention.ACTIVE)
			{
				npc.deleteMe();
			}
			else
			{
				startScriptTimer("check_idle", 600000, npc);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles logic for spawning new entities based on the location.<br>
	 * It also removes the health data for the dead {@code Npc}.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.isInsideRadius3D(-45474, 247450, -13994, 2000))
		{
			addSpawn(32376, -45482, 246277, -14184, 0, false, 0, false);
		}
		
		_lastHp.remove(npc.getObjectId());
	}
	
	/**
	 * This method is called when an {@code Npc} first enters the world.<br>
	 * It initializes timers and records the initial health of the entity.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("check_minions", 10000, npc);
		startScriptTimer("check_idle", 600000, npc);
		_lastHp.put(npc.getObjectId(), (double) npc.getMaxHp());
	}
	
	/**
	 * This is the main entry point for the {@code Epidos} class.<br>
	 * It initializes a new instance of the {@code Epidos} script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Epidos();
	}
}
