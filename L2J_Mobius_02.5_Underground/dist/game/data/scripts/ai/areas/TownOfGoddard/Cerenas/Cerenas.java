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
package ai.areas.TownOfGoddard.Cerenas;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import quests.Q10369_NoblesseSoulTesting.Q10369_NoblesseSoulTesting;

/**
 * This class handles the artificial intelligence for the {@code Cerenas} NPC.<br>
 * It defines the behaviors and logic specific to this entity within its area.
 * @author Gladicek
 */
public class Cerenas extends Script
{
	// NPC
	private static final int CERENAS = 31281;
	
	// Item
	private static final int NOBLESSE_TIARA = 7694;
	
	/**
	 * Private constructor for the {@code Cerenas} class.<br>
	 * This constructor initializes the NPC and talk ID settings.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private Cerenas()
	{
		addStartNpc(CERENAS);
		addTalkId(CERENAS);
	}
	
	/**
	 * Handles specific interactions for the {@code Cerenas} NPC.<br>
	 * It checks quest progress and gives items based on the event type.
	 * @param event The name of the action triggered by the player.
	 * @param npc The {@code Npc} instance performing the action.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The filename of the HTML text to display to the player.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10369_NoblesseSoulTesting.class.getSimpleName());
		String htmltext = null;
		if (event.equals("tiara"))
		{
			if ((qs != null) && qs.isCompleted())
			{
				if (!hasQuestItems(player, NOBLESSE_TIARA))
				{
					giveItems(player, NOBLESSE_TIARA, 1);
				}
				else
				{
					htmltext = "31281-02.html";
				}
			}
			else
			{
				htmltext = "31281-01.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code Cerenas} class.<br>
	 * It initializes a new instance of the {@code Cerenas} object.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Cerenas();
	}
}
