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
package ai.areas.Hellbound.AI.NPC.Bernarde;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for the {@code Bernarde} NPC.<br>
 * It handles the specific logic and actions performed by this character within the game world.
 * @author DS
 */
public class Bernarde extends Script
{
	// NPCs
	private static final int BERNARDE = 32300;
	
	// Misc
	private static final int NATIVE_TRANSFORM = 101;
	
	// Items
	private static final int HOLY_WATER = 9673;
	private static final int DARION_BADGE = 9674;
	private static final int TREASURE = 9684;
	
	/**
	 * Initializes the {@code Bernarde} script.<br>
	 * This constructor registers the necessary IDs for NPC interactions.<br>
	 * It sets up the initial talk and start events for the character.
	 */
	public Bernarde()
	{
		addFirstTalkId(BERNARDE);
		addStartNpc(BERNARDE);
		addTalkId(BERNARDE);
	}
	
	/**
	 * Handles specific events for the Bernarde NPC.<br>
	 * It processes interactions like trading items or checking quest progress.<br>
	 * The method returns the name of the HTML file to display.
	 * @param event The type of event being triggered.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A {@code String} representing the HTML file to show or the original event name.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "HolyWater":
			{
				if ((HellboundEngine.getInstance().getLevel() == 2) //
					&& (player.getInventory().getInventoryItemCount(DARION_BADGE, -1, false) >= 5) //
					&& player.exchangeItemsById(ItemProcessType.QUEST, npc, DARION_BADGE, 5, HOLY_WATER, 1, true))
				{
					return "32300-02b.htm";
				}
				
				return "32300-02c.htm";
			}
			case "Treasure":
			{
				if ((HellboundEngine.getInstance().getLevel() == 3) && hasQuestItems(player, TREASURE))
				{
					HellboundEngine.getInstance().updateTrust((int) (getQuestItemsCount(player, TREASURE) * 1000), true);
					takeItems(player, TREASURE, -1);
					return "32300-02d.htm";
				}
				
				return "32300-02e.htm";
			}
			case "rumors":
			{
				return "32300-" + HellboundEngine.getInstance().getLevel() + "r.htm";
			}
		}
		
		return event;
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to this NPC for the first time.<br>
	 * The selection depends on the current world level and whether the {@code Player} is transformed.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		switch (HellboundEngine.getInstance().getLevel())
		{
			case 0:
			case 1:
			{
				return isTransformed(player) ? "32300-01a.htm" : "32300-01.htm";
			}
			case 2:
			{
				return isTransformed(player) ? "32300-02.htm" : "32300-03.htm";
			}
			case 3:
			{
				return isTransformed(player) ? "32300-01c.htm" : "32300-03.htm";
			}
			case 4:
			{
				return isTransformed(player) ? "32300-01d.htm" : "32300-03.htm";
			}
			default:
			{
				return isTransformed(player) ? "32300-01f.htm" : "32300-03.htm";
			}
		}
	}
	
	/**
	 * Checks if a {@code Player} is currently in a specific transformation.<br>
	 * It verifies the player is transformed and matches the {@code NATIVE_TRANSFORM} ID.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player meets both conditions, otherwise {@code false}.
	 */
	private static boolean isTransformed(Player player)
	{
		return player.isTransformed() && (player.getTransformation().getId() == NATIVE_TRANSFORM);
	}
}
