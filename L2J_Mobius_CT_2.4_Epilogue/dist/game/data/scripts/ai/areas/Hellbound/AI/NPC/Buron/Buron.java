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
package ai.areas.Hellbound.AI.NPC.Buron;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for the {@code Buron} NPC.<br>
 * It handles the specific logic and actions performed by this entity within the game world.
 * @author DS
 */
public class Buron extends Script
{
	private static final int BURON = 32345;
	private static final int HELMET = 9669;
	private static final int TUNIC = 9670;
	private static final int PANTS = 9671;
	private static final int DARION_BADGE = 9674;
	
	/**
	 * Initializes a new instance of the {@code Buron} class.<br>
	 * This constructor registers the necessary IDs for NPC interactions.<br>
	 * It sets up the initial talk and start IDs for the {@code Buron} entity.
	 */
	public Buron()
	{
		addFirstTalkId(BURON);
		addStartNpc(BURON);
		addTalkId(BURON);
	}
	
	/**
	 * Handles specific events for the {@code Buron} NPC.<br>
	 * It manages item rewards and dialogue based on player actions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The filename of the HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext;
		if ("Rumor".equalsIgnoreCase(event))
		{
			htmltext = "32345-" + HellboundEngine.getInstance().getLevel() + "r.htm";
		}
		else
		{
			if (HellboundEngine.getInstance().getLevel() < 2)
			{
				htmltext = "32345-lowlvl.htm";
			}
			else
			{
				if (getQuestItemsCount(player, DARION_BADGE) >= 10)
				{
					takeItems(player, DARION_BADGE, 10);
					if (event.equalsIgnoreCase("Tunic"))
					{
						player.addItem(ItemProcessType.QUEST, TUNIC, 1, npc, true);
					}
					else if (event.equalsIgnoreCase("Helmet"))
					{
						player.addItem(ItemProcessType.QUEST, HELMET, 1, npc, true);
					}
					else if (event.equalsIgnoreCase("Pants"))
					{
						player.addItem(ItemProcessType.QUEST, PANTS, 1, npc, true);
					}
					
					htmltext = null;
				}
				else
				{
					htmltext = "32345-noitems.htm";
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to this NPC for the first time.<br>
	 * The selected file depends on the current level of the {@code HellboundEngine}.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		getQuestState(player, true);
		switch (HellboundEngine.getInstance().getLevel())
		{
			case 1:
			{
				return "32345-01.htm";
			}
			case 2:
			case 3:
			case 4:
			{
				return "32345-02.htm";
			}
			default:
			{
				return "32345-01a.htm";
			}
		}
	}
}
