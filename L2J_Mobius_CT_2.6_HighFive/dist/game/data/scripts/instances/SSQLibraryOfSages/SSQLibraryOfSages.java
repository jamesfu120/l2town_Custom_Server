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
package instances.SSQLibraryOfSages;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * Defines the logic and behavior for the {@code SSQLibraryOfSages} instance zone.<br>
 * This class handles the specific scripts and mechanics associated with this area.
 * @author Adry_85
 */
public class SSQLibraryOfSages extends InstanceScript
{
	// NPCs
	private static final int SOPHIA1 = 32596;
	private static final int PILE_OF_BOOKS1 = 32809;
	private static final int PILE_OF_BOOKS2 = 32810;
	private static final int PILE_OF_BOOKS3 = 32811;
	private static final int PILE_OF_BOOKS4 = 32812;
	private static final int PILE_OF_BOOKS5 = 32813;
	private static final int SOPHIA2 = 32861;
	private static final int SOPHIA3 = 32863;
	private static final int ELCADIA_INSTANCE = 32785;
	
	// Location
	private static final Location START_LOC = new Location(37063, -49813, -1128);
	private static final Location LIBRARY_LOC = new Location(37355, -50065, -1127);
	
	// Messages
	private static final NpcStringId[] ELCADIA_DIALOGS =
	{
		NpcStringId.I_MUST_ASK_LIBRARIAN_SOPHIA_ABOUT_THE_BOOK,
		NpcStringId.THIS_LIBRARY_IT_S_HUGE_BUT_THERE_AREN_T_MANY_USEFUL_BOOKS_RIGHT,
		NpcStringId.AN_UNDERGROUND_LIBRARY_I_HATE_DAMP_AND_SMELLY_PLACES,
		NpcStringId.THE_BOOK_THAT_WE_SEEK_IS_CERTAINLY_HERE_SEARCH_INCH_BY_INCH
	};
	
	// Misc
	private static final int TEMPLATE_ID = 156;
	
	/**
	 * Initializes the {@code SSQLibraryOfSages} instance script.<br>
	 * Sets up the required NPCs and talk IDs for the zone.
	 */
	public SSQLibraryOfSages()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(SOPHIA2, ELCADIA_INSTANCE, PILE_OF_BOOKS1, PILE_OF_BOOKS2, PILE_OF_BOOKS3, PILE_OF_BOOKS4, PILE_OF_BOOKS5);
		addStartNpc(SOPHIA1, SOPHIA2, SOPHIA3);
		addTalkId(SOPHIA1, SOPHIA2, SOPHIA3);
	}
	
	/**
	 * Handles specific script events for the Library of Sages instance.<br>
	 * This method processes actions like teleporting and quest updates.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the script.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			final Npc elcadia = world.getParameters().getObject("elcadia", Npc.class);
			switch (event)
			{
				case "TELEPORT2":
				{
					player.teleToLocation(LIBRARY_LOC);
					elcadia.teleToLocation(LIBRARY_LOC);
					break;
				}
				case "exit":
				{
					cancelScriptTimer("FOLLOW", npc, player);
					world.setParameter("elcadia", null);
					elcadia.deleteMe();
					teleportPlayerOut(player, world);
					break;
				}
				case "ENTER":
				{
					cancelScriptTimer("FOLLOW", npc, player);
					player.teleToLocation(START_LOC, world);
					elcadia.teleToLocation(START_LOC, world);
					break;
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Library of Sages instance.<br>
	 * This method makes the Elcadia follow the player.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the script.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((player.getInstanceWorld() != null) && event.equals("FOLLOW"))
		{
			npc.setRunning();
			npc.getAI().startFollow(player);
			npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(ELCADIA_DIALOGS));
			startScriptTimer("FOLLOW", 10000, npc, player);
		}
	}
	
	/**
	 * Shows the default dialog of the {@code Npc} when a {@code Player} talks to it.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method triggers the instance entry for the player.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The result of the super class {@code onTalk} method.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		enterInstance(talker, npc, TEMPLATE_ID);
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It spawns the required NPC and starts a quest timer.<br>
	 * It also saves the spawned NPC to the instance parameters.
	 * @param player The {@code Player} who entered the zone.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean indicating if this is the first time the player enters.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(START_LOC, instance);
		
		final Npc npc = addSpawn(ELCADIA_INSTANCE, player, false, 0, false, instance.getId());
		startScriptTimer("FOLLOW", 3000, npc, player);
		instance.setParameter("elcadia", npc);
	}
	
	/**
	 * This is the entry point for the {@code SSQLibraryOfSages} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SSQLibraryOfSages();
	}
}
