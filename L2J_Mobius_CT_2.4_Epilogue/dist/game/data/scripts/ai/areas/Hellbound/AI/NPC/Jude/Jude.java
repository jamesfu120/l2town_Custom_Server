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
package ai.areas.Hellbound.AI.NPC.Jude;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * Defines the artificial intelligence behavior for the {@code Jude} NPC.<br>
 * This class handles the logic and actions performed by this specific character within the game world.
 * @author DS
 */
public class Jude extends Script
{
	// NPCs
	private static final int JUDE = 32356;
	private static final int NATIVE_TREASURE = 9684;
	private static final int RING_OF_WIND_MASTERY = 9677;
	
	/**
	 * Initializes a new instance of the {@code Jude} class.<br>
	 * This constructor registers the necessary IDs for the NPC script.
	 */
	public Jude()
	{
		addFirstTalkId(JUDE);
		addStartNpc(JUDE);
		addTalkId(JUDE);
	}
	
	/**
	 * Handles specific events for the {@code Jude} NPC.<br>
	 * It checks for quest requirements and rewards players.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The filename of the HTML response to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("TreasureSacks".equalsIgnoreCase(event))
		{
			if ((HellboundEngine.getInstance().getLevel() == 3) && (getQuestItemsCount(player, NATIVE_TREASURE) >= 40))
			{
				takeItems(player, NATIVE_TREASURE, 40);
				giveItems(player, RING_OF_WIND_MASTERY, 1);
				return "32356-02.htm";
			}
			
			return "32356-02a.htm";
		}
		
		return null;
	}
	
	/**
	 * Determines the correct dialogue file for a player's first interaction with an {@code Npc}.<br>
	 * The returned filename depends on the current level of the {@code HellboundEngine}.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		switch (HellboundEngine.getInstance().getLevel())
		{
			case 0:
			case 1:
			case 2:
			{
				return "32356-01.htm";
			}
			case 3:
			case 4:
			{
				return "32356-01c.htm";
			}
			case 5:
			{
				return "32356-01a.htm";
			}
			default:
			{
				return "32356-01b.htm";
			}
		}
	}
}
