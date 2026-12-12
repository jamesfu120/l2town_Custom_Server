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
package instances.NornilsGardenQuest;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00236_SeedsOfChaos.Q00236_SeedsOfChaos;

/**
 * This class handles the logic for the {@code NornilsGardenQuest} instance zone.<br>
 * It manages the quest progression and environment for players entering this specific area.
 * @author Zoey76
 */
public class NornilsGardenQuest extends InstanceScript
{
	// NPCs
	private static final int RODENPICULA = 32237;
	private static final int MOTHER_NORNIL = 32239;
	
	// Location
	private static final Location ENTER_LOC = new Location(-119538, 87177, -12592);
	
	// Misc
	private static final int TEMPLATE_ID = 12;
	
	/**
	 * Initializes the {@code NornilsGardenQuest} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs for the quest.<br>
	 * It registers both {@code RODENPICULA} and {@code MOTHER_NORNIL} as valid interaction points.
	 */
	public NornilsGardenQuest()
	{
		super(TEMPLATE_ID);
		addStartNpc(RODENPICULA, MOTHER_NORNIL);
		addTalkId(RODENPICULA, MOTHER_NORNIL);
		addFirstTalkId(RODENPICULA, MOTHER_NORNIL);
	}
	
	/**
	 * Verifies if the {@code Player} meets specific quest requirements.<br>
	 * It checks the progress of the Seeds of Chaos quest.<br>
	 * The method ensures the memo state is between 40 and 45 inclusive.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	protected boolean checkConditions(Player player)
	{
		final QuestState qs = player.getQuestState(Q00236_SeedsOfChaos.class.getSimpleName());
		if (qs != null)
		{
			return (qs.getMemoState() >= 40) && (qs.getMemoState() <= 45);
		}
		
		return false;
	}
	
	/**
	 * Handles specific events for the Nornil's Garden quest instance.<br>
	 * This method processes logic for entering and exiting the zone.<br>
	 * It updates quest states and returns the corresponding HTML text.
	 * @param event The name of the event to trigger, such as "enter" or "exit".
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object interacting with the instance.
	 * @return A {@code String} containing the HTML text to display to the player.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState q236 = player.getQuestState(Q00236_SeedsOfChaos.class.getSimpleName());
		switch (event)
		{
			case "enter":
			{
				if (checkConditions(player))
				{
					final Location originLoc = player.getLocation();
					enterInstance(player, npc, TEMPLATE_ID);
					InstanceManager.getInstance().getPlayerInstance(player, false).setParameter("ORIGIN_LOC", originLoc);
					q236.setCond(16, true);
					htmltext = "32190-02.html";
				}
				else
				{
					htmltext = "32190-03.html";
				}
				break;
			}
			case "exit":
			{
				if ((q236 != null) && q236.isCompleted())
				{
					final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
					player.teleToLocation(world.getParameters().getLocation("ORIGIN_LOC"), null);
					world.finishInstance(0);
					htmltext = "32239-03.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It handles initial permissions and teleports the player to the starting location.
	 * @param player The {@code Player} entering the instance.
	 * @param world The {@code Instance} where the player is entering.
	 * @param firstEntrance A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance world, boolean firstEntrance)
	{
		if (firstEntrance)
		{
			world.addAllowed(player);
		}
		
		teleportPlayer(player, ENTER_LOC, world.getId(), false);
	}
	
	/**
	 * Handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which dialogue file to show based on the quest status.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who is initiating the conversation.
	 * @return The name of the HTML file containing the dialogue text.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState q236 = player.getQuestState(Q00236_SeedsOfChaos.class.getSimpleName());
		switch (npc.getId())
		{
			case RODENPICULA:
			{
				htmltext = (q236 != null) && (q236.isCompleted()) ? "32237-02.html" : "32237-01.html";
				break;
			}
			case MOTHER_NORNIL:
			{
				htmltext = (q236 != null) && (q236.isCompleted()) ? "32239-02.html" : "32239-01.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code NornilsGardenQuest} class.<br>
	 * It initializes a new instance of the quest script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new NornilsGardenQuest();
	}
}
