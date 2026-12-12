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
package ai.others.Survivor;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the teleportation logic for the Gracia Survivor NPC.<br>
 * It is a Java implementation of an original Jython script by Kerberos.
 * @author Plim
 */
public class Survivor extends Script
{
	// NPC
	private static final int SURVIVOR = 32632;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	// Location
	private static final Location TELEPORT = new Location(-149406, 255247, -80);
	
	/**
	 * Private constructor for the {@code Survivor} class.<br>
	 * It initializes the NPC and talk IDs.
	 */
	private Survivor()
	{
		addStartNpc(SURVIVOR);
		addTalkId(SURVIVOR);
	}
	
	/**
	 * Handles specific events triggered by the {@code Survivor} script.<br>
	 * It checks player requirements and processes teleportation logic.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the next HTML file to display or {@code null} if finished.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("32632-2.htm".equals(event))
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				return "32632-3.htm";
			}
			else if (player.getAdena() < 150000)
			{
				return event;
			}
			else
			{
				takeItems(player, Inventory.ADENA_ID, 150000);
				player.teleToLocation(TELEPORT);
				return null;
			}
		}
		
		return event;
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The filename of the dialogue to show.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		return "32632-1.htm";
	}
	
	/**
	 * This is the entry point for the {@code Survivor} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Survivor();
	}
}
