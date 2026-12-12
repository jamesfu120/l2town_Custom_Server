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
package instances.KaraphonHabitat;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10745_TheSecretIngredients.Q10745_TheSecretIngredients;

/**
 * This class defines the logic for the {@code KaraphonHabitat} instance.<br>
 * It handles the scripts and behaviors specific to this zone.
 * @author Sdw
 */
public class KaraphonHabitat extends InstanceScript
{
	// NPCs
	private static final int DOLKIN = 33954;
	private static final int DOLKIN_INSTANCE = 34002;
	
	// Monsters
	private static final int KARAPHON = 23459;
	
	// Instance
	private static final int TEMPLATE_ID = 253;
	
	/**
	 * Initializes the {@code KaraphonHabitat} instance.<br>
	 * This constructor sets up the required NPCs and monsters for the zone.
	 */
	public KaraphonHabitat()
	{
		super(TEMPLATE_ID);
		addStartNpc(DOLKIN);
		addFirstTalkId(DOLKIN_INSTANCE);
		addTalkId(DOLKIN);
		addKillId(KARAPHON);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It checks if the {@code Player} has a specific quest state.<br>
	 * It processes actions like entering or exiting the instance based on the {@code event} string.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10745_TheSecretIngredients.class.getSimpleName());
		if (qs != null)
		{
			switch (event)
			{
				case "enter_instance":
				{
					enterInstance(player, npc, TEMPLATE_ID);
					break;
				}
				case "exit_instance":
				{
					finishInstance(player, 0);
					break;
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the filename for the dialogue to be displayed.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It resets the re-entry timer for the current instance world.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the entity.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = killer.getInstanceWorld();
		if (world != null)
		{
			world.setReenterTime();
		}
	}
	
	/**
	 * This is the entry point for the {@code KaraphonHabitat} instance.<br>
	 * It initializes a new instance of the class to start the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new KaraphonHabitat();
	}
}
