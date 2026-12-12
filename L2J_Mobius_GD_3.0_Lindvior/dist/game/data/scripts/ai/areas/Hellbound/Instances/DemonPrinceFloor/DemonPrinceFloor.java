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
package ai.areas.Hellbound.Instances.DemonPrinceFloor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;

/**
 * Defines the logic and behavior for the {@code DemonPrinceFloor} instance zone.<br>
 * This class handles the specific scripts and mechanics associated with this floor.
 * @author GKR
 */
public class DemonPrinceFloor extends InstanceScript
{
	// NPCs
	private static final int GK_4 = 32748;
	private static final int CUBE = 32375;
	private static final int DEMON_PRINCE = 25540;
	
	// Misc
	private static final int TEMPLATE_ID = 142;
	
	/**
	 * Initializes the {@code DemonPrinceFloor} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs.<br>
	 * It also registers the kill conditions for the floor.
	 */
	public DemonPrinceFloor()
	{
		super(TEMPLATE_ID);
		addStartNpc(GK_4, CUBE);
		addTalkId(GK_4, CUBE);
		addKillId(DEMON_PRINCE);
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks for specific NPC IDs to trigger instance entry or teleportation.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A string representing the HTML text to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == GK_4)
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		else
		{
			final Instance instance = npc.getInstanceWorld();
			if (instance != null)
			{
				teleportPlayerOut(player, instance);
			}
		}
		
		return null;
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for completing the instance and spawning new entities.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			addSpawn(CUBE, -22144, 278744, -8239, 0, false, 0, false, instance.getId());
			instance.finishInstance();
		}
	}
}
