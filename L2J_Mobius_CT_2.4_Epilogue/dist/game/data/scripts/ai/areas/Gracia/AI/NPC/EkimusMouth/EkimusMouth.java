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
package ai.areas.Gracia.AI.NPC.EkimusMouth;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the AI behavior and logic for the {@code EkimusMouth} NPC.<br>
 * This script manages interactions within the specific area of Gracia.<br>
 * It ensures the NPC behaves correctly according to game mechanics.
 */
public class EkimusMouth extends Script
{
	// NPC
	private static final int EKIMUS_MOUTH = 32537;
	
	/**
	 * Initializes the {@code EkimusMouth} script.<br>
	 * Registers the NPC ID for start and talk events.
	 */
	public EkimusMouth()
	{
		addStartNpc(EKIMUS_MOUTH);
		addFirstTalkId(EKIMUS_MOUTH);
		addTalkId(EKIMUS_MOUTH);
	}
	
	/**
	 * Handles specific events for the {@code EkimusMouth} script.<br>
	 * It determines which HTML file to display based on the event type and current quest stage.
	 * @param event The name of the event triggered by the player.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The filename of the HTML text to be displayed.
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
		
		if (event.equalsIgnoreCase("hos_enter"))
		{
			final int currentStage = SeedOfInfinityManager.getCurrentStage();
			if (currentStage == 1)
			{
				htmltext = "32537-1.htm";
			}
			else if (currentStage == 4)
			{
				htmltext = "32537-2.htm";
			}
		}
		else if (event.equalsIgnoreCase("hoe_enter"))
		{
			final int currentStage = SeedOfInfinityManager.getCurrentStage();
			if (currentStage == 1)
			{
				htmltext = "32537-3.htm";
			}
			else if (currentStage == 4)
			{
				htmltext = "32537-4.htm";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method initializes the quest state if it does not already exist.<br>
	 * It returns the filename of the dialogue to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		QuestState qs = player.getQuestState(getName());
		if (qs == null)
		{
			qs = newQuestState(player);
		}
		
		return "32537.htm";
	}
}
