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
package ai.others.BlackMarketeerOfMammon;

import java.util.Calendar;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * This class defines the artificial intelligence behavior for the {@code BlackMarketeerOfMammon} NPC.<br>
 * It handles the logic for how this specific entity interacts with players and the game world.
 * @author Adry_85
 */
public class BlackMarketeerOfMammon extends Script
{
	// NPC
	private static final int BLACK_MARKETEER = 31092;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	
	/**
	 * Private constructor for the {@code BlackMarketeerOfMammon} class.<br>
	 * This constructor initializes the NPC IDs for the script.<br>
	 * It registers the start, talk, and first talk IDs.
	 */
	private BlackMarketeerOfMammon()
	{
		addStartNpc(BLACK_MARKETEER);
		addTalkId(BLACK_MARKETEER);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It determines which dialogue file to display based on availability.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		return exchangeAvailable() ? "31092-01.html" : "31092-02.html";
	}
	
	/**
	 * Handles specific events for the Black Marketeer of Mammon script.<br>
	 * It processes item exchanges and returns the appropriate HTML response.
	 * @param event The name of the current event or HTML file to process.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The name of the HTML file to display next.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		if ("exchange".equals(event))
		{
			if (exchangeAvailable())
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					final QuestState qs = getQuestState(player, true);
					if ((qs.get("restartTime") != null) && !qs.isNowAvailable())
					{
						htmltext = "31092-03.html";
					}
					else
					{
						if (player.getAdena() >= 2000000)
						{
							qs.setState(State.STARTED);
							takeItems(player, Inventory.ADENA_ID, 2000000);
							giveItems(player, Inventory.ANCIENT_ADENA_ID, 500000);
							htmltext = "31092-04.html";
							qs.exitQuest(QuestFinishType.DAILY, false);
						}
						else
						{
							htmltext = "31092-05.html";
						}
					}
				}
				else
				{
					htmltext = "31092-06.html";
				}
			}
			else
			{
				htmltext = "31092-02.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Checks if the exchange is currently active.<br>
	 * The exchange only works between {@code 20:00} and {@code 23:59}.
	 * @return {@code true} if the current time is within the allowed range, {@code false} otherwise.
	 */
	private boolean exchangeAvailable()
	{
		final Calendar currentTime = Calendar.getInstance();
		final Calendar minTime = Calendar.getInstance();
		minTime.set(Calendar.HOUR_OF_DAY, 20);
		minTime.set(Calendar.MINUTE, 0);
		minTime.set(Calendar.SECOND, 0);
		final Calendar maxtTime = Calendar.getInstance();
		maxtTime.set(Calendar.HOUR_OF_DAY, 23);
		maxtTime.set(Calendar.MINUTE, 59);
		maxtTime.set(Calendar.SECOND, 59);
		return (currentTime.compareTo(minTime) >= 0) && (currentTime.compareTo(maxtTime) <= 0);
	}
	
	/**
	 * This is the entry point for the {@code BlackMarketeerOfMammon} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new BlackMarketeerOfMammon();
	}
}
