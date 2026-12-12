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

import quests.Q10369_NoblesseSoulTesting.Q10369_NoblesseSoulTesting;

/**
 * Defines the logic and behavior for the {@code EvasHiddenSpace} instance zone.<br>
 * This class handles the script execution for Eva's Hidden Space area.
 * @author Gladicek, St3eT
 */
public class EvasHiddenSpace extends InstanceScript
{
	// NPCs
	private static final int CERENAS = 31281;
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
		addStartNpc(CERENAS);
		addTalkId(CERENAS, EVAS_AVATAR);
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
		final QuestState qs = player.getQuestState(Q10369_NoblesseSoulTesting.class.getSimpleName());
		if (event.equals("enterInstance"))
		{
			if ((qs != null) && qs.isStarted())
			{
				enterInstance(player, npc, TEMPLATE_ID);
				if (qs.isCond(14))
				{
					qs.setCond(15);
				}
				else if (qs.isCond(17))
				{
					qs.setCond(18);
				}
			}
			else if ((qs != null) && qs.isCompleted())
			{
				htmltext = "31281-01.html";
			}
			else
			{
				htmltext = "31281.html";
			}
		}
		else if (event.equals("exitInstance"))
		{
			final Instance world = getPlayerInstance(player);
			if (world != null)
			{
				teleportPlayerOut(player, world);
			}
		}
		
		return htmltext;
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
