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

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;

/**
 * Manages the behavior and logic for {@code Olympiad} NPC instances.<br>
 * This class handles specific interactions related to olympiad events within the game world.
 * @author godson
 */
public class OlympiadManager extends Npc
{
	/**
	 * Creates a new instance of {@code OlympiadManager}.<br>
	 * This constructor initializes the NPC using the provided template.<br>
	 * It also sets the specific instance type to {@code InstanceType.OlympiadManager}.
	 * @param template The {@code NpcTemplate} used to create this manager.
	 */
	public OlympiadManager(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.OlympiadManager);
	}
	
	/**
	 * Displays a specific chat window to a player.<br>
	 * This method determines the correct HTML file based on the provided value and suffix.
	 * @param player The {@code Player} who will see the window.
	 * @param value An integer used to identify the specific description or content.
	 * @param suffix A string appended to the filename, which can be {@code null}.
	 */
	public void showChatWindow(Player player, int value, String suffix)
	{
		String filename = Olympiad.OLYMPIAD_HTML_PATH;
		filename += "noble_desc" + value;
		filename += (suffix != null) ? suffix + ".htm" : ".htm";
		if (filename.equals(Olympiad.OLYMPIAD_HTML_PATH + "noble_desc0.htm"))
		{
			filename = Olympiad.OLYMPIAD_HTML_PATH + "noble_main.htm";
		}
		
		showChatWindow(player, filename);
	}
}
