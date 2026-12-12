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
package ai.bosses.Freya.FreyasSteward;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code FreyasSteward} NPC.<br>
 * It defines the behaviors and logic for this specific boss companion.
 * @author Adry_85
 */
public class FreyasSteward extends Script
{
	// NPC
	private static final int FREYAS_STEWARD = 32029;
	
	// Location
	private static final Location TELEPORT_LOC = new Location(103045, -124361, -2768);
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	/**
	 * Private constructor for the {@code FreyasSteward} class.<br>
	 * This constructor initializes the NPC IDs and talk scripts.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private FreyasSteward()
	{
		addStartNpc(FREYAS_STEWARD);
		addFirstTalkId(FREYAS_STEWARD);
		addTalkId(FREYAS_STEWARD);
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the filename for the dialogue.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "32029.html";
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks if the player meets the level requirement.<br>
	 * If they are high enough, it teleports them to a specific location.<br>
	 * Otherwise, it returns a dialogue file.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A {@code String} containing the dialogue path or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (player.getLevel() >= MIN_LEVEL)
		{
			player.teleToLocation(TELEPORT_LOC);
			return null;
		}
		
		return "32029-1.html";
	}
	
	/**
	 * This is the entry point for the {@code FreyasSteward} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new FreyasSteward();
	}
}
