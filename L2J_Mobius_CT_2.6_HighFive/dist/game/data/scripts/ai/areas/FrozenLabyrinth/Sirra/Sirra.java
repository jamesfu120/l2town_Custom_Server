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
package ai.areas.FrozenLabyrinth.Sirra;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Defines the artificial intelligence behavior for the {@code Sirra} NPC.<br>
 * This class handles the specific logic and actions for this entity within the Frozen Labyrinth area.
 * @author St3eT
 */
public class Sirra extends Script
{
	// NPC
	private static final int SIRRA = 32762;
	
	// Misc
	private static final int FREYA_INSTID = 139;
	private static final int FREYA_HARD_INSTID = 144;
	
	/**
	 * Private constructor for the {@code Sirra} class.<br>
	 * It initializes the script by registering the first talk ID.<br>
	 * This method is not intended to be called from outside this class.
	 */
	private Sirra()
	{
		addFirstTalkId(SIRRA);
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to this NPC for the first time.<br>
	 * It checks the current instance type and status to choose between easy, hard, or combat dialogues.
	 * @param npc The {@code Npc} object representing the character being spoken to.
	 * @param player The {@code Player} object representing the person initiating the conversation.
	 * @return A {@code String} containing the name of the HTML dialogue file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == FREYA_INSTID))
		{
			return (world.isStatus(0)) ? "32762-easy.html" : "32762-easyfight.html";
		}
		else if ((world != null) && (world.getTemplateId() == FREYA_HARD_INSTID))
		{
			return (world.isStatus(0)) ? "32762-hard.html" : "32762-hardfight.html";
		}
		
		return "32762.html";
	}
	
	/**
	 * This is the entry point for the {@code Sirra} class.<br>
	 * It initializes a new instance of the {@code Sirra} object.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Sirra();
	}
}
