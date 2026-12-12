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
package ai.areas.Hellbound.AI.NPC.Deltuva;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import quests.Q00132_MatrasCuriosity.Q00132_MatrasCuriosity;

/**
 * This class defines the artificial intelligence behavior for the {@code Deltuva} NPC.<br>
 * It handles the logic and interactions for this specific entity within the game world.
 * @author GKR
 */
public class Deltuva extends Script
{
	// NPCs
	private static final int DELTUVA = 32313;
	
	// Location
	private static final Location TELEPORT = new Location(17934, 283189, -9701);
	
	/**
	 * Initializes the {@code Deltuva} script.<br>
	 * This constructor registers the required NPC and talk IDs.
	 */
	public Deltuva()
	{
		addStartNpc(DELTUVA);
		addTalkId(DELTUVA);
	}
	
	/**
	 * Handles specific events triggered by the {@code Deltuva} NPC.<br>
	 * It checks for a teleport request and validates quest progress.<br>
	 * If requirements are met, it moves the {@code Player} to a new location.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance that triggered the event.
	 * @param player The {@code Player} instance involved in the interaction.
	 * @return A string representing the HTML file to display or the result from the super class.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("teleport"))
		{
			final QuestState hostQuest = player.getQuestState(Q00132_MatrasCuriosity.class.getSimpleName());
			if ((hostQuest == null) || !hostQuest.isCompleted())
			{
				return "32313-02.htm";
			}
			
			player.teleToLocation(TELEPORT);
		}
		
		return null;
	}
}
