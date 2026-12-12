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
package ai.others.MysteriousWizard;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import quests.Q10751_WindsOfFateEncounters.Q10751_WindsOfFateEncounters;

/**
 * This class defines the artificial intelligence behavior for the {@code MysteriousWizard} NPC.<br>
 * It handles the specific actions and logic executed by this entity within the game world.
 * @author Gladicek
 */
public class MysteriousWizard extends Script
{
	// Npc
	private static final int MYSTERIOUS_WIZARD = 33980;
	
	// Misc
	private static final int FORTRESS_OF_THE_DEAD = 254;
	
	/**
	 * Private constructor for the {@code MysteriousWizard} class.<br>
	 * It initializes the script with the required first talk ID.<br>
	 * This constructor should not be called from outside the class.
	 */
	private MysteriousWizard()
	{
		addFirstTalkId(MYSTERIOUS_WIZARD);
	}
	
	/**
	 * Handles specific events triggered by the {@code MysteriousWizard}.<br>
	 * It checks if the {@code event} matches a specific HTML file.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The event name if it matches, otherwise {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		return event.equals("33980-01.html") ? event : null;
	}
	
	/**
	 * Determines the correct dialogue file to display when a player talks to the NPC for the first time.<br>
	 * It checks if the player is in the Fortress of the Dead instance.<br>
	 * It also checks the current progress of the {@code Q10751_WindsOfFateEncounters} quest.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return The name of the HTML file to be displayed as a {@code String}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = player.getQuestState(Q10751_WindsOfFateEncounters.class.getSimpleName());
		final Instance world = npc.getInstanceWorld();
		if (isFotDInstance(world))
		{
			htmltext = "33980.html";
		}
		else if (qs != null)
		{
			if (qs.isCond(6))
			{
				htmltext = "33980-05.html";
			}
			else if (qs.isCond(7))
			{
				htmltext = "33980-04.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Checks if the given {@code Instance} belongs to the Fortress of the Dead.<br>
	 * It verifies that the instance is not {@code null}.<br>
	 * It compares the template ID against the constant for Fortress of the Dead.
	 * @param instance The {@code Instance} to check.
	 * @return {@code true} if it is a Fortress of the Dead instance, {@code false} otherwise.
	 */
	private boolean isFotDInstance(Instance instance)
	{
		return (instance != null) && (instance.getTemplateId() == FORTRESS_OF_THE_DEAD);
	}
	
	/**
	 * This is the entry point for the {@code MysteriousWizard} class.<br>
	 * It initializes a new instance of the script to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new MysteriousWizard();
	}
}
