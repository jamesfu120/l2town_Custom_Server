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
package handlers.bypass.npc;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IBypassHandler;
import org.l2jmobius.gameserver.network.serverpackets.ensoul.ExShowEnsoulExtractionWindow;
import org.l2jmobius.gameserver.network.serverpackets.ensoul.ExShowEnsoulWindow;

/**
 * Handles the logic for displaying the ensoul extraction window to players.<br>
 * This class processes bypass requests related to {@code ExShowEnsoulWindow}.
 * @author St3eT
 */
public class EnsoulWindow implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"show_ensoul_window",
		"show_extract_ensoul_window"
	};
	
	/**
	 * Processes a command sent by a {@code Player}.<br>
	 * It checks if the {@code target} is an NPC.<br>
	 * If valid, it sends a specific packet to the player.
	 * @param command The name of the command being executed.
	 * @param player The player who sent the command.
	 * @param target The creature entity targeted by the command.
	 * @return {@code true} if the command was successful, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player player, Creature target)
	{
		if (!target.isNpc())
		{
			return false;
		}
		
		final String lowerCommand = command.toLowerCase();
		if (lowerCommand.startsWith(COMMANDS[0])) // show_ensoul_window
		{
			player.sendPacket(ExShowEnsoulWindow.STATIC_PACKET);
			return true;
		}
		else if (lowerCommand.startsWith(COMMANDS[1])) // show_extract_ensoul_window
		{
			player.sendPacket(ExShowEnsoulExtractionWindow.STATIC_PACKET);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Retrieves the list of valid commands for this handler.<br>
	 * These commands are used to identify supported actions.
	 * @return a {@code String[]} containing all available command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return COMMANDS;
	}
}
