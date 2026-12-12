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
package instances.BalthusKnights.PowerOfRaister;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10556_ForgottenPowerStartOfFate.Q10556_ForgottenPowerStartOfFate;

/**
 * This class defines the script logic for the {@code PowerOfRaister} instance zone.<br>
 * It handles the progression and mechanics specific to this quest area.
 * @author Kazumi
 */
public final class PowerOfRaister extends InstanceScript
{
	// NPCs
	private static final int BUFF_MASTER = 34391;
	
	// Misc
	private static final int TEMPLATE_ID = 277;
	
	/**
	 * Initializes the {@code PowerOfRaister} instance script.<br>
	 * Sets the template ID to {@code 277}.<br>
	 * Registers the first talk NPC with ID {@code 34391}.
	 */
	public PowerOfRaister()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(BUFF_MASTER);
	}
	
	/**
	 * Handles the dialogue when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the race of the {@code Player} to determine which HTML file to show.<br>
	 * Returns the filename of the dialog or {@code null} if no instance is found.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the HTML file path or {@code null}.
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
					return "awakening_symbol6171.htm";
				}
				case ELF:
				{
					return "awakening_symbol6172.htm";
				}
				case DARK_ELF:
				{
					return "awakening_symbol6173.htm";
				}
				case ORC:
				{
					return "orc_select_dummy.htm";
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It processes HTML responses and manages instance entry logic.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the interaction.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The HTML text to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		
		switch (event)
		{
			case "awakening_symbol6174.htm":
			case "awakening_symbol6175.htm":
			{
				htmltext = event;
				break;
			}
			case "enterInstance":
			{
				final QuestState qs = player.getQuestState(Q10556_ForgottenPowerStartOfFate.class.getSimpleName());
				if ((qs != null) && qs.isStarted())
				{
					enterInstance(player, npc, TEMPLATE_ID);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code PowerOfRaister} script.<br>
	 * It initializes a new instance of the class to start the execution.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PowerOfRaister();
	}
}
