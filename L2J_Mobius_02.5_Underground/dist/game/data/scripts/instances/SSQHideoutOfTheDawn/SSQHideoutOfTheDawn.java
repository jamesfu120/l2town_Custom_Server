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
package instances.SSQHideoutOfTheDawn;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;

/**
 * This class defines the logic for the {@code SSQHideoutOfTheDawn} instance zone.<br>
 * It handles the script execution and mechanics specific to this area.
 * @author Adry_85
 */
public class SSQHideoutOfTheDawn extends InstanceScript
{
	// NPCs
	private static final int WOOD = 32593;
	private static final int JAINA = 32617;
	
	// Misc
	private static final int TEMPLATE_ID = 113;
	
	/**
	 * Initializes the {@code SSQHideoutOfTheDawn} instance script.<br>
	 * Sets up the required NPCs and talk IDs for this zone.
	 */
	public SSQHideoutOfTheDawn()
	{
		super(TEMPLATE_ID);
		addStartNpc(WOOD);
		addTalkId(WOOD, JAINA);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks the ID of the {@code Npc} to determine the next action.<br>
	 * If it is the wood NPC, it starts the instance.<br>
	 * Otherwise, it finishes the instance and returns a specific message.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (npc.getId() == WOOD)
		{
			enterInstance(talker, npc, TEMPLATE_ID);
			return "32593-01.htm";
		}
		
		finishInstance(talker, 0);
		return "32617-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code SSQHideoutOfTheDawn} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SSQHideoutOfTheDawn();
	}
}
