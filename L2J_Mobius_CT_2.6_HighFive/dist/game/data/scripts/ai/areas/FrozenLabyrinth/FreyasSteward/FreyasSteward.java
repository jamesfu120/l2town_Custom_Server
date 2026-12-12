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
package ai.areas.FrozenLabyrinth.FreyasSteward;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code FreyasSteward} NPC.<br>
 * It handles the specific logic and actions for this entity within the Frozen Labyrinth area.
 * @author Adry_85, Skache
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
	 * This constructor initializes the NPC IDs and script events.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private FreyasSteward()
	{
		addStartNpc(FREYAS_STEWARD);
		addFirstTalkId(FREYAS_STEWARD);
		addTalkId(FREYAS_STEWARD);
	}
	
	/**
	 * Handles specific events triggered by an {@code Npc}.<br>
	 * It checks if a {@code Player} meets requirements to trigger actions.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the response or a file path, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("ENTER"))
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				player.teleToLocation(TELEPORT_LOC);
				return null;
			}
			
			return "32029-1.html"; // This is beyond you. Wait for the right time.
		}
		
		return null;
	}
	
	/**
	 * Handles the initial interaction when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method determines which dialogue file should be displayed.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file to load.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "32029.html";
	}
	
	/**
	 * This is the main entry point for the {@code FreyasSteward} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new FreyasSteward();
	}
}
