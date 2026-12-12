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
package instances.EvasHiddenSpace;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10591_NobleMaterial.Q10591_NobleMaterial;

/**
 * Defines the logic and behavior for the {@code EvasHiddenSpace} instance zone.<br>
 * This class handles the script execution for Eva's Hidden Space area.
 * @author Gladicek, St3eT
 */
public class EvasHiddenSpace extends InstanceScript
{
	// NPCs
	private static final int EVAS_AVATAR = 33686;
	
	// Misc
	private static final int TEMPLATE_ID = 217;
	
	/**
	 * Initializes the {@code EvasHiddenSpace} instance script.<br>
	 * Sets up the required NPCs and talk IDs for the zone.
	 */
	public EvasHiddenSpace()
	{
		super(TEMPLATE_ID);
		addStartNpc(EVAS_AVATAR);
		addTalkId(EVAS_AVATAR);
		addFirstTalkId(EVAS_AVATAR);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It manages entering and exiting the zone based on quest progress.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} containing the HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.equals("enterInstance"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		else
		{
			if (isInInstance(npc.getInstanceWorld()))
			{
				switch (event)
				{
					case "33686-01.html":
					case "33686-04.html":
					{
						htmltext = event;
						break;
					}
					case "inter_quest_10591_NPC33686":
					{
						final QuestState qs = player.getQuestState(Q10591_NobleMaterial.class.getSimpleName());
						if ((qs != null) && qs.isCond(6))
						{
							qs.setCond(7, true);
							htmltext = "33686-02.html";
						}
						break;
					}
					case "exitInstance":
					{
						exitInstance(npc, player);
						break;
					}
					case "endCinematic":
					{
						startScriptTimer("exitInstance", 250, npc, player);
						break;
					}
				}
			}
			else if (event.equals("exitInstance"))
			{
				exitInstance(npc, player);
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the timers of the Eva's Hidden Space instance.<br>
	 * It leaves the instance once the cinematic timer runs out.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("exitInstance"))
		{
			exitInstance(npc, player);
		}
	}
	
	/**
	 * Determines the correct dialogue file for a player's first interaction with an {@code Npc}.<br>
	 * It checks the current progress of the {@code Q10591_NobleMaterial} quest.<br>
	 * The returned string corresponds to the specific HTML file needed based on quest conditions.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who is initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = player.getQuestState(Q10591_NobleMaterial.class.getSimpleName());
		if (qs != null)
		{
			if (qs.isCond(6))
			{
				htmltext = "33686.html";
			}
			else if (qs.isCond(7))
			{
				htmltext = "33686-03.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Leaves the instance while it is active, otherwise teleports the player out.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	private void exitInstance(Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			world.finishInstance(0);
		}
		else
		{
			teleportPlayerOut(player, world);
		}
	}
	
	/**
	 * This is the entry point for the {@code EvasHiddenSpace} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new EvasHiddenSpace();
	}
}
