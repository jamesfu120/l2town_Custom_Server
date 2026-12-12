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
package instances.JiniaGuildHideout3;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10286_ReunionWithSirra.Q10286_ReunionWithSirra;

/**
 * Defines the logic and behavior for the {@code JiniaGuildHideout3} instance zone.<br>
 * This class handles the script execution for this specific guild hideout area.
 * @author Adry_85
 */
public class JiniaGuildHideout3 extends InstanceScript
{
	// NPC
	private static final int RAFFORTY = 32020;
	
	// Location
	private static final Location START_LOC = new Location(-23530, -8963, -5413, 0);
	
	// Misc
	private static final int TEMPLATE_ID = 145;
	
	/**
	 * Initializes the {@code JiniaGuildHideout3} instance script.<br>
	 * Sets up the required NPC and talk IDs for this zone.
	 */
	public JiniaGuildHideout3()
	{
		super(TEMPLATE_ID);
		addStartNpc(RAFFORTY);
		addTalkId(RAFFORTY);
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to the starting location.<br>
	 * On first entry, it updates the quest state for {@code Q10286_ReunionWithSirra}.
	 * @param player The {@code Player} who entered the zone.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(START_LOC, instance);
		if (firstEnter)
		{
			final QuestState qs = player.getQuestState(Q10286_ReunionWithSirra.class.getSimpleName());
			if (qs != null)
			{
				qs.setCond(2, true);
			}
		}
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method triggers the instance entry logic.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The result of the {@code super.onTalk(npc, talker)} call.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = talker.getQuestState(Q10286_ReunionWithSirra.class.getSimpleName());
		if ((qs != null) && qs.isMemoState(1))
		{
			enterInstance(talker, npc, TEMPLATE_ID);
		}
		
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This is the main entry point for the {@code JiniaGuildHideout3} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new JiniaGuildHideout3();
	}
}
