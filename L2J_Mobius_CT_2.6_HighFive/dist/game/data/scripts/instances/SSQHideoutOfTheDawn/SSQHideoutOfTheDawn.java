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

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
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
	
	// Location
	private static final Location WOOD_LOC = new Location(-23758, -8959, -5384);
	private static final Location JAINA_LOC = new Location(147072, 23743, -1984);
	
	// Misc
	private static final int TEMPLATE_ID = 113;
	
	/**
	 * Private constructor for the {@code SSQHideoutOfTheDawn} class.<br>
	 * This constructor initializes the instance script settings.<br>
	 * It sets up the starting NPCs and their dialogue IDs.
	 */
	private SSQHideoutOfTheDawn()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(JAINA);
		addStartNpc(WOOD);
		addTalkId(WOOD, JAINA);
	}
	
	/**
	 * Shows the default dialog of the {@code Npc} when a {@code Player} talks to it.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It processes interactions between a {@code Player} and an {@code Npc}.<br>
	 * The method may teleport players or trigger new instances based on the event type.
	 * @param event The unique identifier for the event being triggered.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} who initiated the action.
	 * @return The name of the HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "32617-01.html":
			case "32617-02a.html":
			{
				htmltext = event;
				break;
			}
			case "32617-02.html":
			{
				player.teleToLocation(JAINA_LOC, true, null);
				htmltext = event;
				break;
			}
			case "32593-01.html":
			{
				enterInstance(player, npc, TEMPLATE_ID);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to a specific location.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(WOOD_LOC, instance);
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
