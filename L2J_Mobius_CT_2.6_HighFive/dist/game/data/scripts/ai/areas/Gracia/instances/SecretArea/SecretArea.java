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
package ai.areas.Gracia.instances.SecretArea;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;

/**
 * Defines the logic for the secret area within the Keucereus Fortress instance zone.<br>
 * This {@code SecretArea} class handles specific script behaviors for this location.
 * @author Gladicek
 */
public class SecretArea extends InstanceScript
{
	// NPCs
	private static final int GINBY = 32566;
	private static final int LELRIKIA = 32567;
	
	// Locations
	private static final Location[] TELEPORTS =
	{
		new Location(-23758, -8959, -5384),
		new Location(-185057, 242821, 1576)
	};
	
	// Misc
	private static final int TEMPLATE_ID = 117;
	private static final int ENTER = 0;
	private static final int EXIT = 1;
	
	/**
	 * Initializes the {@code SecretArea} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs for the area.
	 */
	public SecretArea()
	{
		super(TEMPLATE_ID);
		addStartNpc(GINBY);
		addTalkId(GINBY);
		addTalkId(LELRIKIA);
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It handles initial permissions and teleports the player to the starting location.
	 * @param player The {@code Player} who entered the instance.
	 * @param world The {@code Instance} where the action occurs.
	 * @param firstEntrance A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance world, boolean firstEntrance)
	{
		if (firstEntrance)
		{
			world.addAllowed(player);
		}
		
		teleportPlayer(player, TELEPORTS[ENTER], world.getId());
	}
	
	/**
	 * Handles specific interactions between players and NPCs.<br>
	 * This method processes events like entering or exiting the instance.<br>
	 * It returns a message or an HTML file based on the action.
	 * @param event The name of the event triggered by the player.
	 * @param npc The {@code Npc} object involved in the interaction.
	 * @param player The {@code Player} object performing the action.
	 * @return A string containing the message or HTML file to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if ((npcId == GINBY) && event.equalsIgnoreCase("enter"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
			return "32566-01.html";
		}
		
		if ((npcId == LELRIKIA) && event.equalsIgnoreCase("exit"))
		{
			teleportPlayer(player, TELEPORTS[EXIT], 0);
			return "32567-01.html";
		}
		
		return getNoQuestMsg(player);
	}
}
