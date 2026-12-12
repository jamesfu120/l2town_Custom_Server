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
package instances.BalthusKnights.PowerOfSoltkreig;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10556_ForgottenPowerStartOfFate.Q10556_ForgottenPowerStartOfFate;

/**
 * This class defines the logic for the {@code PowerOfSoltkreig} instance zone.<br>
 * It handles the script execution and mechanics specific to this area.
 * @author Kazumi
 */
public final class PowerOfSoltkreig extends InstanceScript
{
	// NPCs
	private static final int MASTER_WIZARD = 34390;
	
	// Misc
	private static final int TEMPLATE_ID = 278;
	
	/**
	 * Initializes the {@code PowerOfSoltkreig} instance script.<br>
	 * Sets the template ID to {@code 278}.<br>
	 * Registers the first talk NPC with ID {@code 34390}.
	 */
	public PowerOfSoltkreig()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(MASTER_WIZARD);
	}
	
	/**
	 * Handles the dialogue when a player talks to an {@code Npc} for the first time.<br>
	 * This method determines which HTML file to display based on the {@code Player} race.<br>
	 * It checks if the {@code Npc} is currently inside an {@code Instance}.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the name of the HTML file to display, or {@code null}.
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
					return "human_select_dummy.htm";
				}
				case ELF:
				{
					return "awakening_symbol5168.htm";
				}
				case DARK_ELF:
				{
					return "awakening_symbol5169.htm";
				}
				case KAMAEL:
				{
					return "awakening_symbol5170.htm";
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It processes interactions like entering the instance or showing HTML text.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The HTML content to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		
		switch (event)
		{
			case "awakening_symbol5166.htm":
			case "awakening_symbol5167.htm":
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
	 * This is the entry point for the {@code PowerOfSoltkreig} instance.<br>
	 * It initializes a new instance of the class to start the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PowerOfSoltkreig();
	}
}
