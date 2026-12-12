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
package ai.others.DimensionalMerchant;

import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.ItemContainer;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerFreight;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerBypass;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.PackageToList;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseWithdrawalList;

/**
 * This class handles the artificial intelligence for the {@code DimensionalMerchant}.<br>
 * It manages the behaviors and interactions of this specific NPC.
 * @author Mobius
 */
public class DimensionalMerchant extends Script
{
	// NPC
	private static final int MERCHANT = 32478; // Dimensional Merchant
	
	// Others
	private static final int ATTENDANCE_REWARD_MULTISELL = 3247801;
	private static final String COMMAND_BYPASS = "Script DimensionalMerchant ";
	
	/**
	 * Private constructor for the {@code DimensionalMerchant} class.<br>
	 * This constructor initializes the NPC IDs and talk IDs required for the script.
	 */
	private DimensionalMerchant()
	{
		addStartNpc(MERCHANT);
		addFirstTalkId(MERCHANT);
		addTalkId(MERCHANT);
	}
	
	/**
	 * Handles specific events triggered by the Dimensional Merchant.<br>
	 * It processes HTML requests, item rewards, and premium list checks.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The HTML text to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = null;
		switch (event)
		{
			case "package_deposit":
			{
				if (player.getAccountChars().isEmpty())
				{
					player.sendPacket(SystemMessageId.THAT_CHARACTER_DOES_NOT_EXIST);
				}
				else
				{
					player.sendPacket(new PackageToList(player.getAccountChars()));
				}
				break;
			}
			case "package_withdraw":
			{
				final PlayerFreight freight = player.getFreight();
				if (freight != null)
				{
					if (freight.getSize() > 0)
					{
						player.setActiveWarehouse(freight);
						final ItemContainer activeWarehouse = player.getActiveWarehouse();
						for (Item i : activeWarehouse.getItems())
						{
							if (i.isTimeLimitedItem() && (i.getRemainingTime() <= 0))
							{
								activeWarehouse.destroyItem(ItemProcessType.DESTROY, i, player, null);
							}
						}
						
						player.sendPacket(new WareHouseWithdrawalList(1, player, WareHouseWithdrawalList.FREIGHT));
						player.sendPacket(new WareHouseWithdrawalList(2, player, WareHouseWithdrawalList.FREIGHT));
					}
					else
					{
						player.sendPacket(SystemMessageId.YOU_HAVE_NOT_DEPOSITED_ANY_ITEMS_IN_YOUR_WAREHOUSE);
					}
				}
				break;
			}
			case "attendance_rewards":
			{
				MultisellData.getInstance().separateAndSend(ATTENDANCE_REWARD_MULTISELL, player, null, false);
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when a player uses a bypass command.<br>
	 * This method checks if the command starts with {@code COMMAND_BYPASS}.<br>
	 * If it does, it triggers the corresponding event for that player.
	 * @param event The {@code OnPlayerBypass} event containing the player and their command.
	 */
	@RegisterEvent(EventType.ON_PLAYER_BYPASS)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerBypass(OnPlayerBypass event)
	{
		final Player player = event.getPlayer();
		if (event.getCommand().startsWith(COMMAND_BYPASS))
		{
			notifyEvent(event.getCommand().replace(COMMAND_BYPASS, ""), null, player);
		}
	}
	
	/**
	 * Determines the HTML file to display when a player talks to the NPC for the first time.<br>
	 * It returns the ID of the {@code Npc} followed by the .html extension.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code DimensionalMerchant} class.<br>
	 * It initializes a new instance of the merchant script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new DimensionalMerchant();
	}
}
