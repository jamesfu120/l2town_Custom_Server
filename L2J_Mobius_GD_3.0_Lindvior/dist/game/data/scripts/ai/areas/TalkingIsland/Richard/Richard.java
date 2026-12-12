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
package ai.areas.TalkingIsland.Richard;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the artificial intelligence behavior for the {@code Richard} NPC.<br>
 * It handles the logic and interactions for this character on Talking Island.
 * @author Trevor The Third
 */
public class Richard extends Script
{
	// NPCs
	private static final int RICHARD = 33123;
	
	// Locations
	private static final Map<String, Location> LOCATIONS = new HashMap<>();
	static
	{
		LOCATIONS.put("Shore", new Location(-108071, 248684, -3256));
		LOCATIONS.put("Observatory", new Location(-119585, 246420, -1258));
		LOCATIONS.put("ReliquaryOfTheGiants", new Location(-114877, 226632, -2894));
		LOCATIONS.put("RuinsOfYeSagira", new Location(-109300, 237498, -2944));
	}
	
	// Misc
	private static final String MOVIE_VAR = "TI_YESEGIRA_MOVIE";
	
	/**
	 * Private constructor for the {@code Richard} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private Richard()
	{
		addSpawnId(RICHARD);
		addStartNpc(RICHARD);
		addFirstTalkId(RICHARD);
		addTalkId(RICHARD);
	}
	
	/**
	 * Handles specific events triggered by the {@code Richard} script.<br>
	 * This method processes interactions between a {@code Player} and an {@code Npc}.<br>
	 * It can trigger teleports, broadcast messages, or return HTML content.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string containing the HTML text if applicable, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		
		if (event.equals("33123.html"))
		{
			htmltext = event;
		}
		else if (npc != null)
		{
			if (LOCATIONS.containsKey(event) && (npc.getId() == RICHARD))
			{
				if ((event.equals("RuinsOfYeSagira")) && player.getVariables().getBoolean(MOVIE_VAR, false))
				{
					htmltext = "33123-1.html";
				}
				else
				{
					player.teleToLocation(LOCATIONS.get(event), true);
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Broadcasts the spam line of the {@code Richard} NPC.
	 * @param event The name of the timer to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance bound to the timer, if any.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("TEXT_SPAM") && (npc != null))
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.IT_S_QUITE_A_WALK_TO_RUINS_OF_YE_SAGIRA, 1000);
		}
	}
	
	/**
	 * This method handles the initial interaction between a player and an {@code Npc}.<br>
	 * It determines which dialogue file to display based on the NPC's unique ID.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It initializes the necessary timers for the NPC.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("TEXT_SPAM", 10000, npc, true);
	}
	
	/**
	 * This is the entry point for the {@code Richard} class.<br>
	 * It initializes a new instance of the {@code Richard} object.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Richard();
	}
}
