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
package instances.BalthusKnights.PowerOfCranigg;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10556_ForgottenPowerStartOfFate.Q10556_ForgottenPowerStartOfFate;

/**
 * This class defines the logic for the {@code PowerOfCranigg} instance zone.<br>
 * It handles the script execution and mechanics specific to this area.
 * @author Kazumi
 */
public final class PowerOfCranigg extends InstanceScript
{
	// NPCs
	private static final int BOW_MASTER = 34389;
	
	// Misc
	private static final int TEMPLATE_ID = 275;
	
	/**
	 * Initializes the {@code PowerOfCranigg} instance script.<br>
	 * Sets the template ID to {@code 275}.<br>
	 * Registers the first talk NPC with ID {@code 34389}.
	 */
	public PowerOfCranigg()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(BOW_MASTER);
	}
	
	/**
	 * Handles the dialogue when a player talks to an {@code Npc} for the first time.<br>
	 * This method checks the race of the {@code Player}.<br>
	 * It returns a specific HTML file based on the character's race.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the path to the dialogue HTML file, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			switch (player.getRace())
			{
				case HUMAN:
				{
					return "awakening_symbol4162.htm";
				}
				case ELF:
				{
					return "awakening_symbol4163.htm";
				}
				case DARK_ELF:
				{
					return "awakening_symbol4164.htm";
				}
				case KAMAEL:
				{
					return "awakening_symbol4165.htm";
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method checks for the {@code enterInstance} event.<br>
	 * It verifies if the player has started the required quest.<br>
	 * If valid, it teleports the player to the correct template.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A string containing HTML text or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.equals("enterInstance"))
		{
			final QuestState qs = player.getQuestState(Q10556_ForgottenPowerStartOfFate.class.getSimpleName());
			if ((qs != null) && qs.isStarted())
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code PowerOfCranigg} script.<br>
	 * It initializes a new instance of the class to start the execution.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PowerOfCranigg();
	}
}
