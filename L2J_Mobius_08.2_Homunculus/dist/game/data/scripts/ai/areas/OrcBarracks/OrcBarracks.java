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
package ai.areas.OrcBarracks;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class defines the artificial intelligence behavior for the {@code OrcBarracks} area.<br>
 * It handles specific logic and interactions for NPCs within this zone.
 * @author malyelfik
 */
public class OrcBarracks extends Script
{
	// NPC
	private static final int TUREK_ORC_FOOTMAN = 20499;
	private static final int TUREK_WAR_HOUND = 20494;
	private static final int CHERTUBA_MIRAGE = 23421;
	private static final int CHERTUBA_ILLUSION = 23422;
	private static final int[] MOBS =
	{
		20495, // Turek Orc Prefect
		20496, // Turek Orc Archer
		20497, // Turek Orc Skirmisher
		20498, // Turek Orc Supplier
		20500, // Turek Orc Sentinel
		20501, // Turek Orc Priest
		20546, // Turek Orc Elder
		23418, // Marionette Spirit
	};
	
	// Misc
	private static final int MINION_COUNT = 2;
	private static final int SPAWN_RATE = 80;
	
	/**
	 * Initializes the {@code OrcBarracks} script.<br>
	 * This constructor registers the required spawn and kill IDs.<br>
	 * It sets up the behavior for various orc mobs.
	 */
	public OrcBarracks()
	{
		addSpawnId(TUREK_ORC_FOOTMAN);
		addKillId(TUREK_ORC_FOOTMAN);
		addKillId(MOBS);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the NPC has minions enabled in its parameters.<br>
	 * If true, it spawns a specific number of hounds as minions.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final boolean hasMinions = npc.getParameters().getBoolean("hasMinions", false);
		if (hasMinions)
		{
			for (int i = 0; i < MINION_COUNT; i++)
			{
				addMinion(npc.asMonster(), TUREK_WAR_HOUND);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It checks if the killer is a specific race and handles special spawn logic.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the {@code Npc}.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((killer.getRace() == Race.ERTHEIA) && (SPAWN_RATE > getRandom(100)))
		{
			final int npcId = (killer.isMageClass()) ? CHERTUBA_ILLUSION : CHERTUBA_MIRAGE;
			showOnScreenMsg(killer, NpcStringId.A_POWERFUL_MONSTER_HAS_COME_TO_FACE_YOU, ExShowScreenMessage.TOP_CENTER, 5000);
			addSpawn(npcId, npc, false, 180000);
		}
	}
	
	/**
	 * This is the main entry point for the {@code OrcBarracks} script.<br>
	 * It initializes a new instance of the {@code OrcBarracks} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new OrcBarracks();
	}
}
