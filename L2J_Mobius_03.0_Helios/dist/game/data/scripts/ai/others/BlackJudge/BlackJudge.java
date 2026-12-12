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
package ai.others.BlackJudge;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.DeathPenalty;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code BlackJudge} NPC.<br>
 * It handles the logic and actions performed by this specific entity within the game world.
 * @author St3eT
 */
public class BlackJudge extends Script
{
	// NPC
	private static final int BLACK_JUDGE = 30981;
	
	/**
	 * Private constructor for the {@code BlackJudge} class.<br>
	 * This prevents other classes from creating new instances of this script.<br>
	 * It initializes the NPC IDs required for the script to function.
	 */
	private BlackJudge()
	{
		addStartNpc(BLACK_JUDGE);
		addTalkId(BLACK_JUDGE);
		addFirstTalkId(BLACK_JUDGE);
	}
	
	/**
	 * Handles specific events triggered by the {@code BlackJudge} script.<br>
	 * It checks for the {@code weakenBreath} event to manage player debuffs.<br>
	 * Returns the name of the HTML file to display based on the result.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The filename of the HTML text to be displayed.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.equals("weakenBreath"))
		{
			final DeathPenalty deathPenalty = player.getDeathPenalty();
			if (deathPenalty.getLevel() >= 3)
			{
				deathPenalty.setLevel(2);
				htmltext = "30981-01.html";
			}
			else
			{
				htmltext = "30981-02.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which dialogue file to display based on the NPC's ID.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code BlackJudge} application.<br>
	 * It initializes a new instance of the {@code BlackJudge} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new BlackJudge();
	}
}
