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
package ai.areas.TalkingIsland.Toyron;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.statistics.ExShowStatPage;

import quests.Q10327_IntruderWhoWantsTheBookOfGiants.Q10327_IntruderWhoWantsTheBookOfGiants;

/**
 * This class defines the artificial intelligence behavior for the {@code Toyron} NPC.<br>
 * It handles the logic and interactions for this specific entity within its area.
 * @author Gladicek
 */
public class Toyron extends Script
{
	// NPC
	private static final int TOYRON = 33004;
	
	// Misc
	private static final int TEMPLATE_ID = 182;
	
	// Location
	private static final Location MUSEUM_OUT = new Location(-114359, 260120, -1192);
	
	/**
	 * Private constructor for the {@code Toyron} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private Toyron()
	{
		addStartNpc(TOYRON);
		addFirstTalkId(TOYRON);
		addTalkId(TOYRON);
		addSpawnId(TOYRON);
	}
	
	/**
	 * Handles specific events triggered by the {@code Toyron} script.<br>
	 * This method opens the museum statistics window for the {@code history_of_heroes} event.<br>
	 * It checks for the {@code museum_teleport} event to move players.<br>
	 * It verifies if the player is inside the correct instance before teleporting.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} entity that triggered the event.
	 * @param player The {@code Player} who interacted with the NPC.
	 * @return The result of the super class event handler.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("history_of_heroes"))
		{
			player.sendPacket(ExShowStatPage.STATIC_PACKET);
			return null;
		}
		
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, true);
		if (event.equals("museum_teleport"))
		{
			if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
			{
				world.finishInstance(0);
			}
			
			player.teleToLocation(MUSEUM_OUT);
		}
		
		return null;
	}
	
	/**
	 * This method is called when the {@code Npc} is spawned.<br>
	 * It sets the NPC to be invulnerable.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setInvul(true);
	}
	
	/**
	 * Determines the correct dialogue file for a player's first interaction with an {@code Npc}.<br>
	 * This method checks the current quest progress of the {@code Player}.<br>
	 * It returns the filename based on specific quest conditions.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = "33004.html";
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
		{
			final QuestState qs = player.getQuestState(Q10327_IntruderWhoWantsTheBookOfGiants.class.getSimpleName());
			if (qs != null)
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "33004-01.html";
						break;
					}
					case 2:
					{
						htmltext = "33004-02.html";
						break;
					}
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code Toyron} class.<br>
	 * It initializes a new instance of the {@code Toyron} object.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Toyron();
	}
}
