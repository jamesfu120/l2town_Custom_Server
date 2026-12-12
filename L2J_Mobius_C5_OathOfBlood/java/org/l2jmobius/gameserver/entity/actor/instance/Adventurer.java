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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;

/**
 * Represents a player-controlled character within the game world.<br>
 * This class handles the core logic and state for an {@code Adventurer}.<br>
 * It extends the {@code Folk} class to provide specific behaviors for players.
 * @author Luca Baldi
 */
public class Adventurer extends Folk
{
	/**
	 * Creates a new {@code Adventurer} instance.<br>
	 * This constructor initializes the actor using a provided template.<br>
	 * It also sets the {@code InstanceType} to {@code Adventurer}.
	 * @param template The {@code NpcTemplate} used to create this adventurer.
	 */
	public Adventurer(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Adventurer);
	}
	
	/**
	 * Retrieves the file path for an adventurer guild member HTML. <br>
	 * It constructs a path based on the provided ID and value.
	 * @param npcId The unique identifier of the NPC.
	 * @param value An additional value used to differentiate the HTML file.
	 * @return A {@code String} containing the full path to the .htm file.
	 */
	@Override
	public String getHtmlPath(int npcId, int value)
	{
		String pom = "";
		if (value == 0)
		{
			pom = Integer.toString(npcId);
		}
		else
		{
			pom = npcId + "-" + value;
		}
		
		return "data/html/adventurer_guildsman/" + pom + ".htm";
	}
}
