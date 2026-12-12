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
package instances.BalthusKnights.FaeronVillage;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10557_NewPowerWindsOfFate.Q10557_NewPowerWindsOfFate;

/**
 * This class defines the {@code FaeronVillage} instance zone.<br>
 * It handles the logic and scripts specific to this area within the game world.
 * @author Kazumi
 */
public final class FaeronVillage extends InstanceScript
{
	// NPCs
	private static final int SERENIA = 34394;
	
	// Misc
	private static final int TEMPLATE_ID = 280;
	
	/**
	 * Initializes the {@code FaeronVillage} instance.<br>
	 * Sets the base template ID to {@code 280}.<br>
	 * Registers {@code 34394} as a valid first talk NPC.
	 */
	public FaeronVillage()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(SERENIA);
	}
	
	/**
	 * Handles the dialogue when a player talks to an {@code Npc} for the first time.<br>
	 * This method checks the {@code Player} class and returns the correct HTML file path.<br>
	 * It returns {@code null} if no specific dialogue is found.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			switch (player.getPlayerClass())
			{
				case EVISCERATOR_BALTHUS:
				{
					return "serenia002.htm";
				}
				case SAYHA_SEER_BALTHUS:
				{
					return "serenia001.htm";
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It checks for the {@code enterInstance} event to move players into a new zone.<br>
	 * This logic requires the player to have started the correct quest.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return A string containing HTML text or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.equals("enterInstance"))
		{
			final QuestState qs = player.getQuestState(Q10557_NewPowerWindsOfFate.class.getSimpleName());
			if ((qs != null) && qs.isStarted())
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code FaeronVillage} class.<br>
	 * It initializes a new instance of the {@code FaeronVillage} object.
	 * @param args A list of command line arguments.
	 */
	public static void main(String[] args)
	{
		new FaeronVillage();
	}
}
