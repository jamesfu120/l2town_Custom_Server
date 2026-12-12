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
package ai.areas.Hellbound.AI.NPC.Solomon;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for the {@code Solomon} NPC.<br>
 * It handles the logic and actions performed by this character within the game world.
 * @author DS
 */
public class Solomon extends Script
{
	// NPCs
	private static final int SOLOMON = 32355;
	
	/**
	 * Initializes a new instance of the {@code Solomon} class.<br>
	 * This constructor registers the unique ID for the first talk script.
	 */
	public Solomon()
	{
		addFirstTalkId(SOLOMON);
	}
	
	/**
	 * Handles the initial dialogue when a {@code Player} speaks to an {@code Npc}.<br>
	 * It returns different HTML files based on the current level of {@code HellboundEngine}.<br>
	 * If no specific conditions are met, it falls back to the default behavior.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (HellboundEngine.getInstance().getLevel() == 5)
		{
			return "32355-01.htm";
		}
		else if (HellboundEngine.getInstance().getLevel() > 5)
		{
			return "32355-01a.htm";
		}
		
		return super.onFirstTalk(npc, player);
	}
}
