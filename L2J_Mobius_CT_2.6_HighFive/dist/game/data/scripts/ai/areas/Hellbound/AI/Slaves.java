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
package ai.areas.Hellbound.AI;

import java.util.Collection;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.taskmanagers.DecayTaskManager;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for {@code Slaves} in the Hellbound area.<br>
 * It handles how these entities interact with players and other monsters within their environment.
 * @author DS
 */
public class Slaves extends Script
{
	// NPCs
	private static final int[] MASTERS =
	{
		22320, // Junior Watchman
		22321, // Junior Summoner
	};
	
	// Locations
	private static final Location MOVE_TO = new Location(-25451, 252291, -3252, 3500);
	
	// Misc
	private static final int TRUST_REWARD = 10;
	
	/**
	 * Initializes the {@code Slaves} script.<br>
	 * Registers the required spawn and kill IDs for the masters.
	 */
	public Slaves()
	{
		addSpawnId(MASTERS);
		addKillId(MASTERS);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It configures the monster's minion settings based on the current level.<br>
	 * It also sets a specific kill delay for the monster.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.asMonster().enableMinions(HellboundEngine.getInstance().getLevel() < 5);
		npc.asMonster().setOnKillDelay(1000);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the behavior of slaves after their master dies.<br>
	 * Slaves will stop attacking and move to a specific location.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who killed the {@code Npc}.
	 * @param isSummon A boolean indicating if the kill was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.asMonster().getMinionList() != null)
		{
			final Collection<Monster> slaves = npc.asMonster().getMinionList().getSpawnedMinions();
			if ((slaves != null) && !slaves.isEmpty())
			{
				for (Monster slave : slaves)
				{
					if ((slave == null) || slave.isDead())
					{
						continue;
					}
					
					slave.clearAggroList();
					slave.abortAttack();
					slave.abortCast();
					slave.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THANK_YOU_FOR_SAVING_ME_FROM_THE_CLUTCHES_OF_EVIL);
					final int level = HellboundEngine.getInstance().getLevel();
					if ((level >= 1) && (level <= 2))
					{
						HellboundEngine.getInstance().updateTrust(TRUST_REWARD, false);
					}
					
					slave.getAI().setIntentionMoveTo(MOVE_TO);
					DecayTaskManager.getInstance().add(slave);
				}
			}
		}
	}
}
