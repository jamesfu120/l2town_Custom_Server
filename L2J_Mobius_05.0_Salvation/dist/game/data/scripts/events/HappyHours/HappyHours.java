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
package events.HappyHours;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the logic for the {@code HappyHours} in-game event.<br>
 * This class handles periodic rewards and notifications for players during active events.
 * @author Mobius
 */
public class HappyHours extends LongTimeEvent
{
	// NPC
	private static final int SIBI = 34262;
	
	// Items
	private static final int SUPPLY_BOX = 47399;
	private static final int SIBIS_COIN = 49783;
	
	// Skill
	private static final int TRANSFORMATION_SKILL = 39171;
	
	// Other
	private static final int MIN_LEVEL = 20;
	private static final int REWARD_INTERVAL = 60 * 60 * 1000; // 1 hour
	private static long _lastRewardTime = System.currentTimeMillis();
	
	/**
	 * Private constructor for the {@code HappyHours} class.<br>
	 * This constructor initializes the event by registering required NPCs and talk IDs.
	 */
	private HappyHours()
	{
		addStartNpc(SIBI);
		addFirstTalkId(SIBI);
		addTalkId(SIBI);
	}
	
	/**
	 * Handles specific logic for the Happy Hours event.<br>
	 * It processes different event types like giving items or distributing rewards.
	 * @param event The unique identifier for the event action to perform.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} entity interacting with the event.
	 * @return A string representing the HTML text to display or a specific event key.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "34262-1.htm":
			{
				htmltext = event;
				break;
			}
			case "giveSupplyBox":
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					return "34262-2.htm";
				}
				
				if (ownsAtLeastOneItem(player, SUPPLY_BOX))
				{
					return "34262-3.htm";
				}
				
				giveItems(player, SUPPLY_BOX, 1);
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the timer events of the {@code HappyHours} event.<br>
	 * It gives the Sibi's coins to the players transformed during the event period.
	 * @param event The name of the timer that fired.
	 * @param npc The {@code Npc} entity bound to the timer.
	 * @param player The {@code Player} entity bound to the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "REWARD_SIBI_COINS":
			{
				if (isEventPeriod())
				{
					final long currentTime = System.currentTimeMillis();
					if ((currentTime - (_lastRewardTime + REWARD_INTERVAL)) > 0) // Exploit check - Just in case.
					{
						_lastRewardTime = currentTime;
						final ExShowScreenMessage screenMsg = new ExShowScreenMessage("You obtained 20 Sibi's coins.", ExShowScreenMessage.TOP_CENTER, 7000, 0, true, true);
						final SystemMessage systemMsg = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S1_SIBI_S_COINS);
						systemMsg.addInt(20);
						for (Player plr : World.getPlayers())
						{
							if ((plr != null) && (plr.isOnlineInt() == 1) && plr.isAffectedBySkill(TRANSFORMATION_SKILL))
							{
								plr.addItem(ItemProcessType.REWARD, SIBIS_COIN, 20, player, false);
								plr.sendPacket(screenMsg);
								plr.sendPacket(systemMsg);
								// TODO: Random reward.
							}
						}
					}
				}
				else
				{
					cancelScriptTimers("REWARD_SIBI_COINS");
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method is triggered when a player speaks to the NPC for the first time.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity that the player interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34262.htm";
	}
	
	/**
	 * Initializes the happy hours event.<br>
	 * This method calls the superclass {@code startEvent()} logic.<br>
	 * It cancels existing script timers and starts a new timer for rewards.
	 */
	@Override
	protected void startEvent()
	{
		super.startEvent();
		cancelScriptTimers("REWARD_SIBI_COINS");
		startScriptTimer("REWARD_SIBI_COINS", REWARD_INTERVAL + 1000, true);
	}
	
	/**
	 * This is the entry point for the {@code HappyHours} class.<br>
	 * It initializes a new instance of the event.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new HappyHours();
	}
}
