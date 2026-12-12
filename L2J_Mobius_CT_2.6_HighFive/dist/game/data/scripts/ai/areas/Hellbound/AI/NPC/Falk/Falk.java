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
package ai.areas.Hellbound.AI.NPC.Falk;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code Falk} NPC.<br>
 * It handles the logic and actions performed by this entity within the game world.
 * @author DS
 */
public class Falk extends Script
{
	// NPCs
	private static final int FALK = 32297;
	
	// Items
	private static final int DARION_BADGE = 9674;
	private static final int BASIC_CERT = 9850; // Basic Caravan Certificate
	private static final int STANDART_CERT = 9851; // Standard Caravan Certificate
	private static final int PREMIUM_CERT = 9852; // Premium Caravan Certificate
	
	/**
	 * Initializes the {@code Falk} script.<br>
	 * This constructor registers the necessary IDs for NPC interactions.
	 */
	public Falk()
	{
		addFirstTalkId(FALK);
		addStartNpc(FALK);
		addTalkId(FALK);
	}
	
	/**
	 * Handles the dialogue when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * It checks if the player has any required quest items.<br>
	 * The method returns different dialogue files based on those items.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (hasAtLeastOneQuestItem(player, BASIC_CERT, STANDART_CERT, PREMIUM_CERT))
		{
			return "32297-01a.htm";
		}
		
		return "32297-01.htm";
	}
	
	/**
	 * Handles the dialogue logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks if the player has any required caravan certificates.<br>
	 * The method returns different dialogue files based on the items held by the player.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file to display.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (hasAtLeastOneQuestItem(player, BASIC_CERT, STANDART_CERT, PREMIUM_CERT))
		{
			return "32297-01a.htm";
		}
		
		return "32297-02.htm";
	}
	
	/**
	 * Handles specific events for the {@code Falk} NPC.<br>
	 * This method checks if a {@code Player} can exchange badges for certificates.<br>
	 * It manages item requirements and returns the appropriate dialogue file.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return A {@code String} containing the path to the dialogue file or the result of the super method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("badges") && !hasAtLeastOneQuestItem(player, BASIC_CERT, STANDART_CERT, PREMIUM_CERT))
		{
			if (getQuestItemsCount(player, DARION_BADGE) >= 20)
			{
				takeItems(player, DARION_BADGE, 20);
				giveItems(player, BASIC_CERT, 1);
				return "32297-02a.htm";
			}
			
			return "32297-02b.htm";
		}
		
		return null;
	}
}
