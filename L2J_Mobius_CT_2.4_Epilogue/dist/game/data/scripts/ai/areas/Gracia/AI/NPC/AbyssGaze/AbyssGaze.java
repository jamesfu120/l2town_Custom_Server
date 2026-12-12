/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package ai.areas.Gracia.AI.NPC.AbyssGaze;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the AI behavior for the {@code AbyssGaze} NPC.<br>
 * It handles specific interactions and logic for this entity within the Gracia area.
 */
public class AbyssGaze extends Script
{
	// NPC
	private static final int ABYSS_GATEKEEPER = 32539;
	
	/**
	 * Initializes the {@code AbyssGaze} script.<br>
	 * Registers the NPC IDs for starting and talking events.<br>
	 * This sets up the required interactions for the gatekeeper.
	 */
	public AbyssGaze()
	{
		addStartNpc(ABYSS_GATEKEEPER);
		addFirstTalkId(ABYSS_GATEKEEPER);
		addTalkId(ABYSS_GATEKEEPER);
	}
	
	/**
	 * Handles specific events for the {@code AbyssGaze} script.<br>
	 * It determines which HTML text to display based on the current quest state and game stage.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The HTML text to be displayed or {@code null} if no response is needed.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		QuestState qs = player.getQuestState(getName());
		if (qs == null)
		{
			qs = newQuestState(player);
		}
		
		if (event.equals("request_permission"))
		{
			final int currentStage = SeedOfInfinityManager.getCurrentStage();
			if ((currentStage == 2) || (currentStage == 5))
			{
				htmltext = "32539-2.htm";
			}
			else if ((currentStage == 3) && SeedOfInfinityManager.isSeedOpen())
			{
				htmltext = "32539-3.htm";
			}
			else
			{
				htmltext = "32539-1.htm";
			}
		}
		else if (event.equals("enter_seed") && (SeedOfInfinityManager.getCurrentStage() == 3))
		{
			return null;
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when a player talks to an {@code Npc} for the first time.<br>
	 * It checks if the player has a quest state and creates one if it is {@code null}.<br>
	 * This method returns the filename of the dialogue to display.
	 * @param npc The {@code Npc} entity that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to show.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		QuestState qs = player.getQuestState(getName());
		if (qs == null)
		{
			qs = newQuestState(player);
		}
		
		return "32539.htm";
	}
}
