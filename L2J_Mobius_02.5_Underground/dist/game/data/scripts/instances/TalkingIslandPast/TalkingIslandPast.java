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
package instances.TalkingIslandPast;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10385_RedThreadOfFate.Q10385_RedThreadOfFate;

/**
 * Defines the configuration and logic for the Talking Island (Past) instance zone.<br>
 * This class handles the specific behaviors and scripts associated with this area.
 * @author Gladicek, Trevor The Third
 */
public class TalkingIslandPast extends InstanceScript
{
	// NPCs
	private static final int DARIN = 33748;
	private static final int ROXXY = 33749;
	private static final int MYSTERIOUS_DARK_KNIGHT = 33751;
	private static final int INVISIBLE_TI_NPC = 18919;
	
	// Misc
	private static final int TEMPLATE_ID = 241;
	
	// Location
	private static final Location TOWN_TELEPORT = new Location(210799, 13426, -3720);
	private static final Location TI_LOC_1 = new Location(210779, 15547, -3732);
	private static final Location TI_LOC_2 = new Location(209267, 14943, -3729);
	private static final Location TI_LOC_3 = new Location(210332, 13156, -3729);
	
	// Zones
	private static final int TALKING_ISLAND_ZONE = 12035;
	
	/**
	 * Initializes the {@code TalkingIslandPast} instance script.<br>
	 * This constructor registers the required NPCs and zone IDs.<br>
	 * It sets up the initial state for the talking island area.
	 */
	public TalkingIslandPast()
	{
		super(TEMPLATE_ID);
		addTalkId(DARIN, ROXXY, MYSTERIOUS_DARK_KNIGHT);
		addFirstTalkId(DARIN, ROXXY, MYSTERIOUS_DARK_KNIGHT);
		addExitZoneId(TALKING_ISLAND_ZONE);
		addCreatureSeeId(INVISIBLE_TI_NPC);
	}
	
	/**
	 * Handles specific events that occur within the instance.<br>
	 * This method manages entering and exiting the instance zone.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enterInstance"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		else if (event.equals("exitInstance"))
		{
			final Instance world = getPlayerInstance(player);
			if (world != null)
			{
				teleportPlayerOut(player, world);
			}
		}
		
		return null;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "MSG":
			{
				showOnScreenMsg(player, NpcStringId.TALK_TO_THE_MYSTERIOUS_DARK_KNIGHT, ExShowScreenMessage.TOP_CENTER, 5000);
				break;
			}
		}
	}
	
	/**
	 * Handles the first interaction between a player and an {@code Npc}.<br>
	 * It returns the path to the dialogue file for that specific NPC.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the HTML filename of the dialogue.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It checks for specific quest conditions to spawn a special NPC.<br>
	 * If requirements are met, it starts the NPC following the player and shows messages.
	 * @param player The {@code Player} who entered the zone.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean indicating if this is the first time the player has entered.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		final QuestState qs = player.getQuestState(Q10385_RedThreadOfFate.class.getSimpleName());
		if ((qs != null) && qs.isCond(21) && (qs.isMemoState(2)))
		{
			final Npc knight = addSpawn(MYSTERIOUS_DARK_KNIGHT, TI_LOC_3, false, 0, false, instance.getId());
			knight.getAI().startFollow(player);
			knight.setRunning();
			showOnScreenMsg(player, NpcStringId.A_MYSTERIOUS_DARK_KNIGHT_IS_HERE, ExShowScreenMessage.TOP_CENTER, 5000);
			startScriptTimer("MSG", 5000, player);
		}
		
		super.onEnter(player, instance, firstEnter);
	}
	
	/**
	 * Handles logic when a {@code Creature} leaves the instance zone.<br>
	 * If the {@code Creature} is a player, they are teleported to the town location.
	 * @param creature The {@code Creature} that exited the zone.
	 * @param zone The {@code ZoneType} of the zone being exited.
	 */
	@Override
	public void onExitZone(Creature creature, ZoneType zone)
	{
		final Instance instance = creature.getInstanceWorld();
		if ((instance != null) && creature.isPlayer())
		{
			creature.teleToLocation(TOWN_TELEPORT);
		}
	}
	
	/**
	 * This method is triggered when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the creature is a {@code Player} who meets specific quest conditions.<br>
	 * If requirements are met, it spawns a mysterious dark knight to follow the player.
	 * @param npc The {@code Npc} that performs the action.
	 * @param creature The {@code Creature} being seen by the NPC.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer())
		{
			final Instance instance = creature.getInstanceWorld();
			final Player player = creature.asPlayer();
			final QuestState qs = player.getQuestState(Q10385_RedThreadOfFate.class.getSimpleName());
			if ((instance != null) && (npc.getId() == INVISIBLE_TI_NPC) && (qs != null) && qs.isCond(21) && qs.isMemoState(1))
			{
				final Location loc = npc.isInsideRadius2D(TI_LOC_1, 1000) ? TI_LOC_1 : TI_LOC_2;
				qs.setMemoState(2);
				final Npc knight = addSpawn(MYSTERIOUS_DARK_KNIGHT, loc, false, 0, false, instance.getId());
				knight.getAI().startFollow(player);
				knight.setRunning();
				showOnScreenMsg(player, NpcStringId.A_MYSTERIOUS_DARK_KNIGHT_IS_HERE, ExShowScreenMessage.TOP_CENTER, 5000);
				startScriptTimer("MSG", 5000, npc, player);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code TalkingIslandPast} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new TalkingIslandPast();
	}
}
