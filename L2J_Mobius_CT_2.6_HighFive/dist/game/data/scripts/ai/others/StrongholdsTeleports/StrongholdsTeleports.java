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
package ai.others.StrongholdsTeleports;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the teleportation logic for Stronghold NPCs.<br>
 * It is a Java port of the original Jython script by Kerberos.<br>
 * The {@code StrongholdsTeleports} class manages how these entities move between locations.
 * @author Plim
 */
public class StrongholdsTeleports extends Script
{
	// NPCs
	private static final int[] NPCs =
	{
		32163,
		32181,
		32184,
		32186
	};
	
	/**
	 * Private constructor for the {@code StrongholdsTeleports} class.<br>
	 * It initializes the script by registering the required NPC IDs.
	 */
	private StrongholdsTeleports()
	{
		addFirstTalkId(NPCs);
	}
	
	/**
	 * Determines the correct dialogue file for a player's first interaction.<br>
	 * It checks if the {@code Player} level is below 20.<br>
	 * If the level is low, it returns the standard dialogue.<br>
	 * Otherwise, it returns the restricted dialogue.
	 * @param npc The {@code Npc} being spoken to.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (player.getLevel() < 20)
		{
			return npc.getId() + ".htm";
		}
		
		return npc.getId() + "-no.htm";
	}
	
	/**
	 * This is the entry point for the {@code StrongholdsTeleports} application.<br>
	 * It initializes the script and starts the program execution.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new StrongholdsTeleports();
	}
}
