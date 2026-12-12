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
package events.TotalRecall;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the logic for the {@code TotalRecall} event.<br>
 * It manages the progression and mechanics of this specific long-time game event.
 * @URL https://eu.4gameforum.com/threads/578395/
 * @author QuangNguyen
 */
public class TotalRecall extends LongTimeEvent
{
	// NPC
	private static final int FROG = 9013;
	
	// Skill
	private static final SkillHolder FROG_KISS = new SkillHolder(55314, 1);
	
	/**
	 * Private constructor for the {@code TotalRecall} class.<br>
	 * This constructor initializes the event configuration.<br>
	 * It sets up the required NPC and talk IDs.
	 */
	private TotalRecall()
	{
		addStartNpc(FROG);
		addFirstTalkId(FROG);
		addTalkId(FROG);
	}
	
	/**
	 * Handles the logic for specific event triggers.<br>
	 * It processes different types of events and returns the corresponding HTML content.
	 * @param event The unique identifier for the event to trigger.
	 * @param npc The {@code Npc} entity involved in the event.
	 * @param player The {@code Player} entity interacting with the event.
	 * @return The name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "9013-1.htm":
			case "9013-2.htm":
			case "9013-3.htm":
			{
				htmltext = event;
				break;
			}
			case "frog_buff":
			{
				SkillCaster.triggerCast(npc, player, FROG_KISS.getSkill());
				htmltext = "9013-4.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which dialogue file to display.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} entity who is initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "9013-1.htm";
	}
	
	/**
	 * This is the entry point for the {@code TotalRecall} class.<br>
	 * It initializes a new instance of the event.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TotalRecall();
	}
}
