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
package ai.areas.Hellbound.AI.NPC.Hude;

import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * Defines the artificial intelligence behavior for the {@code Hude} NPC.<br>
 * This class handles the logic and actions performed by this specific entity within the game world.
 * @author DS
 */
public class Hude extends Script
{
	// NPCs
	private static final int HUDE = 32298;
	
	// Items
	private static final int BASIC_CERT = 9850;
	private static final int STANDART_CERT = 9851;
	private static final int PREMIUM_CERT = 9852;
	private static final int MARK_OF_BETRAYAL = 9676;
	private static final int LIFE_FORCE = 9681;
	private static final int CONTAINED_LIFE_FORCE = 9682;
	private static final int MAP = 9994;
	private static final int STINGER = 10012;
	
	/**
	 * Initializes the {@code Hude} script.<br>
	 * This constructor registers the necessary IDs for NPC interactions.<br>
	 * It sets up the initial talk and start IDs for the {@code HUDE} entity.
	 */
	public Hude()
	{
		addFirstTalkId(HUDE);
		addStartNpc(HUDE);
		addTalkId(HUDE);
	}
	
	/**
	 * Handles specific events for the {@code Hude} NPC.<br>
	 * This method processes item exchanges and multisell logic based on the provided event name.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The name of the HTML file to display or the result from the super class.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "scertif":
			{
				if ((HellboundEngine.getInstance().getLevel() > 3) && hasQuestItems(player, BASIC_CERT) && (getQuestItemsCount(player, MARK_OF_BETRAYAL) >= 30) && (getQuestItemsCount(player, STINGER) >= 60))
				{
					takeItems(player, MARK_OF_BETRAYAL, 30);
					takeItems(player, STINGER, 60);
					takeItems(player, BASIC_CERT, 1);
					giveItems(player, STANDART_CERT, 1);
					return "32298-04a.htm";
				}
				
				return "32298-04b.htm";
			}
			case "pcertif":
			{
				if ((HellboundEngine.getInstance().getLevel() > 6) && hasQuestItems(player, STANDART_CERT) && (getQuestItemsCount(player, LIFE_FORCE) >= 56) && (getQuestItemsCount(player, CONTAINED_LIFE_FORCE) >= 14))
				{
					takeItems(player, LIFE_FORCE, 56);
					takeItems(player, CONTAINED_LIFE_FORCE, 14);
					takeItems(player, STANDART_CERT, 1);
					giveItems(player, PREMIUM_CERT, 1);
					giveItems(player, MAP, 1);
					return "32298-06a.htm";
				}
				
				return "32298-06b.htm";
			}
			case "multisell1":
			{
				if (hasQuestItems(player, STANDART_CERT) || hasQuestItems(player, PREMIUM_CERT))
				{
					MultisellData.getInstance().separateAndSend(322980001, player, npc, false);
				}
				break;
			}
			case "multisell2":
			{
				if (hasQuestItems(player, PREMIUM_CERT))
				{
					MultisellData.getInstance().separateAndSend(322980002, player, npc, false);
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Determines the correct dialogue to show when a player talks to this NPC for the first time.<br>
	 * It checks which quest items the {@code Player} currently possesses.<br>
	 * The method returns the filename of the corresponding HTML text.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (!hasAtLeastOneQuestItem(player, BASIC_CERT, STANDART_CERT, PREMIUM_CERT))
		{
			htmltext = "32298-01.htm";
		}
		else if (hasQuestItems(player, BASIC_CERT) && !hasAtLeastOneQuestItem(player, STANDART_CERT, PREMIUM_CERT))
		{
			htmltext = "32298-03.htm";
		}
		else if (hasQuestItems(player, STANDART_CERT) && !hasQuestItems(player, PREMIUM_CERT))
		{
			htmltext = "32298-05.htm";
		}
		else if (hasQuestItems(player, PREMIUM_CERT))
		{
			htmltext = "32298-07.htm";
		}
		
		return htmltext;
	}
}
