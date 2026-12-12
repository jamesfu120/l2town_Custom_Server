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
package ai.others.AdventureGuildsman;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.ExShowQuestInfo;

/**
 * This class defines the artificial intelligence for the {@code AdventureGuildsman} NPC.<br>
 * It handles the behavior and logic for this specific entity within the game world.
 * @author St3eT
 */
public class AdventureGuildsman extends Script
{
	// NPCs
	// @formatter:off
	private static final int[] ADVENTURERS_GUILDSMAN =
	{
		31787, 31788, 31789,
		31790, 31791, 31792,
		31793, 31794, 31795,
		31796, 31797, 31798,
		31799, 31800, 31804,
		31805, 31806, 31808,
		31809, 31814, 31815,
		31816, 31818, 31822,
		31823, 31824, 31825,
		31826, 31827, 31828,
		31829, 31830, 31831,
		31832, 31833, 31834,
		31835, 31837, 31838,
		31840, 31841, 31991,
		31992, 31993, 31995,
		33946, 34187, 31812,
		31813, 31811, 31801,
		31802, 31803
	};
	// @formatter:on
	// Skills
	
	/**
	 * Private constructor for the {@code AdventureGuildsman} class.<br>
	 * This constructor initializes the NPC IDs and talk IDs.<br>
	 * It registers the required data into the script system.
	 */
	private AdventureGuildsman()
	{
		addStartNpc(ADVENTURERS_GUILDSMAN);
		addTalkId(ADVENTURERS_GUILDSMAN);
		addFirstTalkId(ADVENTURERS_GUILDSMAN);
	}
	
	/**
	 * Handles specific events for the {@code AdventureGuildsman} script.<br>
	 * It returns HTML content based on the event name or sends a quest info packet.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "AdventureGuildsman-Aden.html":
			case "AdventureGuildsman-Dion.html":
			case "AdventureGuildsman-Giran.html":
			case "AdventureGuildsman-Gludin.html":
			case "AdventureGuildsman-Gludio.html":
			case "AdventureGuildsman-Godard.html":
			case "AdventureGuildsman-Heine.html":
			case "AdventureGuildsman-Hunter.html":
			case "AdventureGuildsman-Oren.html":
			case "AdventureGuildsman-Rune.html":
			case "AdventureGuildsman-Schuttgart.html":
			case "AdventureGuildsman-Help.html":
			case "AdventureGuildsman-ManagerHelp.html":
			case "AdventureGuildsman-RaidbossInfo.html":
			{
				htmltext = event;
				break;
			}
			case "questList":
			{
				player.sendPacket(ExShowQuestInfo.STATIC_PACKET);
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the first interaction between a player and an NPC.<br>
	 * It determines which dialogue file to display based on the NPC ID.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code AdventureGuildsman} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new AdventureGuildsman();
	}
}
