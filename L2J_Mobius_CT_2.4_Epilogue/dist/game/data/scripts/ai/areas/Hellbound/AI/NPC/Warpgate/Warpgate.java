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
package ai.areas.Hellbound.AI.NPC.Warpgate;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.areas.Hellbound.HellboundEngine;
import quests.Q00130_PathToHellbound.Q00130_PathToHellbound;
import quests.Q00133_ThatsBloodyHot.Q00133_ThatsBloodyHot;

/**
 * This class handles the teleportation logic for {@code Warpgate} entities.<br>
 * It manages how NPCs interact with warpgates to move between different areas.
 * @author DS
 */
public class Warpgate extends Script
{
	// NPCs
	private static final int[] WARPGATES =
	{
		32314,
		32315,
		32316,
		32317,
		32318,
		32319,
	};
	
	// Locations
	private static final Location ENTER_LOC = new Location(-11272, 236464, -3248);
	private static final Location REMOVE_LOC = new Location(-16555, 209375, -3670);
	
	// Item
	private static final int MAP = 9994;
	
	// Misc
	private static final int ZONE = 40101;
	
	/**
	 * Initializes the {@code Warpgate} script.<br>
	 * This constructor registers the required NPCs and zone IDs.<br>
	 * It sets up the starting points for player interactions.
	 */
	public Warpgate()
	{
		addStartNpc(WARPGATES);
		addFirstTalkId(WARPGATES);
		addTalkId(WARPGATES);
		addEnterZoneId(ZONE);
	}
	
	/**
	 * Handles specific events for the warpgate script.<br>
	 * It processes teleportation logic based on the event type.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the gate.
	 * @return A string representing the response or HTML file to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enter"))
		{
			if (canEnter(player))
			{
				player.teleToLocation(ENTER_LOC, true);
			}
			else
			{
				return "Warpgate-03.html";
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timers for the warpgate script.<br>
	 * It processes teleportation logic based on the timer name.
	 * @param event The name of the timer to trigger.
	 * @param npc The {@code Npc} instance involved in the timer.
	 * @param player The {@code Player} instance bound to the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("TELEPORT"))
		{
			player.teleToLocation(REMOVE_LOC, true);
		}
	}
	
	/**
	 * Determines which dialogue file to show when a player talks to the {@code Npc} for the first time.<br>
	 * It checks if the {@code HellboundEngine} is currently locked.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A string containing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return HellboundEngine.getInstance().isLocked() ? "Warpgate-01.html" : "Warpgate-02.html";
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * It checks if the creature is a {@code Player} and validates their entry permissions.<br>
	 * If the player cannot enter, it starts a teleport timer.<br>
	 * It also enables the minimap for players who possess the required map item.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			if (!canEnter(player) && !player.isGM() && !player.isOnEvent())
			{
				startScriptTimer("TELEPORT", 1000, player);
			}
			else if (!player.isMinimapAllowed() && hasAtLeastOneQuestItem(player, MAP))
			{
				player.setMinimapAllowed(true);
			}
		}
	}
	
	/**
	 * Checks if a {@code Player} is allowed to enter the area.<br>
	 * Returns {@code false} if the player is flying.<br>
	 * Returns {@code true} if the quest requirement is disabled or completed.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player can enter, {@code false} otherwise.
	 */
	private static boolean canEnter(Player player)
	{
		if (player.isFlying())
		{
			return false;
		}
		
		if (GeneralConfig.HELLBOUND_WITHOUT_QUEST)
		{
			return true;
		}
		
		final QuestState qs1 = player.getQuestState(Q00130_PathToHellbound.class.getSimpleName());
		final QuestState qs2 = player.getQuestState(Q00133_ThatsBloodyHot.class.getSimpleName());
		return (((qs1 != null) && qs1.isCompleted()) || ((qs2 != null) && qs2.isCompleted()));
	}
}
