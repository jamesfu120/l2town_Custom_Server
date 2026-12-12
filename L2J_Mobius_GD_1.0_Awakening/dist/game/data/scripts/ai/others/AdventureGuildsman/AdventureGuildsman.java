/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package ai.others.AdventureGuildsman;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.ExShowQuestInfo;

/**
 * This class defines the artificial intelligence for the {@code AdventureGuildsman} NPC.<br>
 * It handles the behavior and logic for this specific entity within the game world.
 * @author St3eT, Mobius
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
		31812, 31813,
		31811, 31801, 31802,
		31803, 31807, 31817,
		31819, 31820, 31821,
		31836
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
