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
package ai.others.ValakasTeleporters;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

import ai.bosses.Valakas.Valakas;

/**
 * Handles the teleportation logic for Grand Bosses.<br>
 * This class implements the original Python script provided by Emperorc.
 * @author Plim
 */
public class ValakasTeleporters extends Script
{
	// NPCs
	private static final int[] NPCs =
	{
		31384, // Gatekeeper of Fire Dragon : Opening some doors
		31385, // Heart of Volcano : Teleport into Lair of Valakas
		31540, // Watcher of Valakas Klein : Teleport into Hall of Flames
		31686, // Gatekeeper of Fire Dragon : Opens doors to Heart of Volcano
		31687, // Gatekeeper of Fire Dragon : Opens doors to Heart of Volcano
		31759, // Teleportation Cubic : Teleport out of Lair of Valakas
	};
	
	// Items
	private static final int VACUALITE_FLOATING_STONE = 7267;
	private static final Location ENTER_HALL_OF_FLAMES = new Location(183813, -115157, -3303);
	private static final Location TELEPORT_INTO_VALAKAS_LAIR = new Location(204328, -111874, 70);
	private static final Location TELEPORT_OUT_OF_VALAKAS_LAIR = new Location(150037, -57720, -2976);
	
	private static int playerCount = 0;
	
	/**
	 * Initializes the {@code ValakasTeleporters} script.<br>
	 * Registers all required NPCs for teleportation events.<br>
	 * Sets up the talk IDs for these specific NPCs.
	 */
	private ValakasTeleporters()
	{
		addStartNpc(NPCs);
		addTalkId(NPCs);
	}
	
	/**
	 * Handles specific events for the Valakas teleporter script.<br>
	 * It checks if a {@code Player} has the required items to proceed.<br>
	 * If requirements are met, it teleports the player and updates their quest state.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} that triggered the event.
	 * @param player The {@code Player} involved in the interaction.
	 * @return A string containing the HTML text to display or an empty string.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = "";
		final QuestState qs = getQuestState(player, false);
		if (hasQuestItems(player, VACUALITE_FLOATING_STONE))
		{
			player.teleToLocation(ENTER_HALL_OF_FLAMES);
			qs.set("allowEnter", "1");
		}
		else
		{
			htmltext = "31540-06.htm";
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the interaction logic when a {@code Player} talks to an {@code Npc}.<br>
	 * This method manages teleportation, door opening, and dialogue based on the NPC ID.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A {@code String} containing the HTML text to display or an empty string.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = "";
		final QuestState qs = getQuestState(player, true);
		
		switch (npc.getId())
		{
			case 31385:
			{
				if (valakasAI() != null)
				{
					final int status = GrandBossManager.getInstance().getStatus(29028);
					if ((status == 0) || (status == 1))
					{
						if (playerCount >= 200)
						{
							htmltext = "31385-03.htm";
						}
						else if (qs.getInt("allowEnter") == 1)
						{
							qs.unset("allowEnter");
							player.teleToLocation(TELEPORT_INTO_VALAKAS_LAIR.getX() + getRandom(600), TELEPORT_INTO_VALAKAS_LAIR.getY() + getRandom(600), TELEPORT_INTO_VALAKAS_LAIR.getZ());
							playerCount++;
							
							if (status == 0)
							{
								final GrandBoss valakas = GrandBossManager.getInstance().getBoss(29028);
								valakasAI().startScriptTimer("VALAKAS_START_ENCOUNTER", GrandBossConfig.VALAKAS_WAIT_TIME * 60000, valakas);
								GrandBossManager.getInstance().setStatus(29028, 1);
							}
						}
						else
						{
							htmltext = "31385-04.htm";
						}
					}
					else if (status == 2)
					{
						htmltext = "31385-02.htm";
					}
					else
					{
						htmltext = "31385-01.htm";
					}
				}
				else
				{
					htmltext = "31385-01.htm";
				}
				break;
			}
			case 31384:
			{
				DoorData.getInstance().getDoor(25140004).openMe();
				break;
			}
			case 31686:
			{
				DoorData.getInstance().getDoor(25140005).openMe();
				break;
			}
			case 31687:
			{
				DoorData.getInstance().getDoor(25140006).openMe();
				break;
			}
			case 31540:
			{
				if (playerCount < 50)
				{
					htmltext = "31540-01.htm";
				}
				else if (playerCount < 100)
				{
					htmltext = "31540-02.htm";
				}
				else if (playerCount < 150)
				{
					htmltext = "31540-03.htm";
				}
				else if (playerCount < 200)
				{
					htmltext = "31540-04.htm";
				}
				else
				{
					htmltext = "31540-05.htm";
				}
				break;
			}
			case 31759:
			{
				player.teleToLocation(TELEPORT_OUT_OF_VALAKAS_LAIR.getX() + getRandom(500), TELEPORT_OUT_OF_VALAKAS_LAIR.getY() + getRandom(500), TELEPORT_OUT_OF_VALAKAS_LAIR.getZ());
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Retrieves the quest script for the {@code Valakas} boss.<br>
	 * This method fetches the script from the {@code ScriptManager}.
	 * @return a {@code Quest} object associated with the {@code Valakas} class.
	 */
	private Quest valakasAI()
	{
		return ScriptManager.getInstance().getScript(Valakas.class.getSimpleName());
	}
	
	/**
	 * This is the entry point for the {@code ValakasTeleporters} class.<br>
	 * It initializes a new instance of the script to start the teleportation logic.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ValakasTeleporters();
	}
}
