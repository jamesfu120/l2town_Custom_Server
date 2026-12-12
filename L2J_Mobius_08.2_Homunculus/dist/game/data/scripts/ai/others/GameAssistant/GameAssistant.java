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
package ai.others.GameAssistant;

import java.util.Collection;
import java.util.HashMap;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerFreight;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.handler.ItemHandler;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExGetPremiumItemList;
import org.l2jmobius.gameserver.network.serverpackets.PackageToList;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseWithdrawalList;

/**
 * This class handles the artificial intelligence for the Dimensional Merchant.<br>
 * It manages interactions related to various game services and items.
 * @author St3eT, Mobius, CostyKiller
 */
public class GameAssistant extends Script
{
	// NPC
	private static final int MERCHANT = 32478; // Game Assistant
	
	// Items
	private static final int MINION_COUPON = 13273; // Minion Coupon (5-hour)
	private static final int MINION_COUPON_EV = 13383; // Minion Coupon (5-hour) (Event)
	private static final int SUP_MINION_COUPON = 14065; // Superior Minion Coupon - 5-hour
	private static final int SUP_MINION_COUPON_EV = 14074; // Superior Minion Coupon (Event) - 5-hour
	private static final int ENH_MINION_COUPON = 20914; // Enhanced Rose Spirit Coupon (5-hour)
	private static final int ENH_MINION_COUPON_EV = 22240; // Enhanced Rose Spirit Coupon (5-hour) - Event
	private static final int NOBLE_UPG_STONE = 48212; // Noble Upgrade Stone
	private static final int RADIANT_UPG_STONE = 48213; // Radiant Upgrade Stone
	
	// Others
	private static final HashMap<String, Integer> MINION_EXCHANGE = new HashMap<>();
	static
	{
		// Normal
		MINION_EXCHANGE.put("whiteWeasel", 13017); // White Weasel Minion Necklace
		MINION_EXCHANGE.put("fairyPrincess", 13018); // Fairy Princess Minion Necklace
		MINION_EXCHANGE.put("wildBeast", 13019); // Wild Beast Fighter Minion Necklace
		MINION_EXCHANGE.put("foxShaman", 13020); // Fox Shaman Minion Necklace
		// Superior
		MINION_EXCHANGE.put("toyKnight", 14061); // Toy Knight Summon Whistle
		MINION_EXCHANGE.put("spiritShaman", 14062); // Spirit Shaman Summon Whistle
		MINION_EXCHANGE.put("turtleAscetic", 14064); // Turtle Ascetic Summon Necklace
		// Enhanced
		MINION_EXCHANGE.put("desheloph", 20915); // Enhanced Rose Necklace: Desheloph
		MINION_EXCHANGE.put("hyum", 20916); // Enhanced Rose Necklace: Hyum
		MINION_EXCHANGE.put("lekang", 20917); // Enhanced Rose Necklace: Lekang
		MINION_EXCHANGE.put("lilias", 20918); // Enhanced Rose Necklace: Lilias
		MINION_EXCHANGE.put("lapham", 20919); // Enhanced Rose Necklace: Lapham
		MINION_EXCHANGE.put("mafum", 20920); // Enhanced Rose Necklace: Mafum
	}
	private static final HashMap<String, Integer> CIRCLET_EXCHANGE = new HashMap<>();
	static
	{
		// Normal
		CIRCLET_EXCHANGE.put("warrior", 48202); // Warrior's Circlet
		CIRCLET_EXCHANGE.put("wizard", 48205); // Wizard's Circlet
		CIRCLET_EXCHANGE.put("knight", 48208); // Knight's Circlet
		// Noble
		CIRCLET_EXCHANGE.put("nobleWarrior", 48203); // Noble Warrior's Circlet
		CIRCLET_EXCHANGE.put("nobleWizard", 48206); // Noble Wizard's Circlet
		CIRCLET_EXCHANGE.put("nobleKnight", 48209); // Noble Knight's Circlet
	}
	
	/**
	 * Private constructor for the {@code GameAssistant} class.<br>
	 * This constructor initializes the NPC IDs and talk IDs required for the script.
	 */
	private GameAssistant()
	{
		addStartNpc(MERCHANT);
		addFirstTalkId(MERCHANT);
		addTalkId(MERCHANT);
	}
	
	/**
	 * Handles various events triggered by the Game Assistant NPC.<br>
	 * It processes requests for items, minions, and warehouse actions.
	 * @param event The unique identifier for the event to be processed.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The HTML text to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "32478.html":
			case "32478-01.html":
			case "32478-02.html":
			case "32478-03.html":
			case "32478-04.html":
			case "32478-05.html":
			case "32478-06.html":
			case "32478-07.html":
			case "32478-08.html":
			case "32478-09.html":
			case "32478-10.html":
			case "32478-11.html":
			case "32478-12.html":
			case "32478-13.html":
			case "32478-14.html":
			case "32478-15.html":
			case "32478-16.html":
			case "32478-17.html":
			case "32478-18.html":
			case "32478-19.html":
			case "32478-20.html":
			case "32478-21.html":
			case "32478-22.html":
			{
				htmltext = event;
				break;
			}
			case "getDimensonalItem":
			{
				if (player.getPremiumItemList().getItems().isEmpty())
				{
					player.sendPacket(SystemMessageId.THERE_ARE_NO_MORE_DIMENSIONAL_ITEMS_TO_BE_FOUND);
				}
				else
				{
					player.sendPacket(new ExGetPremiumItemList(player));
				}
				break;
			}
			case "whiteWeasel":
			case "fairyPrincess":
			case "wildBeast":
			case "foxShaman":
			{
				htmltext = giveMinion(player, event, MINION_COUPON, MINION_COUPON_EV);
				break;
			}
			case "toyKnight":
			case "spiritShaman":
			case "turtleAscetic":
			{
				htmltext = giveMinion(player, event, SUP_MINION_COUPON, SUP_MINION_COUPON_EV);
				break;
			}
			case "desheloph":
			case "hyum":
			case "lekang":
			case "lilias":
			case "lapham":
			case "mafum":
			{
				htmltext = giveMinion(player, event, ENH_MINION_COUPON, ENH_MINION_COUPON_EV);
				break;
			}
			case "warrior":
			case "wizard":
			case "knight":
			case "nobleWarrior":
			case "nobleWizard":
			case "nobleKnight":
			{
				htmltext = giveCircletStone(player, event);
				break;
			}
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
				if ((freight != null) && (freight.getSize() > 0))
				{
					player.setActiveWarehouse(freight);
					for (Item i : player.getActiveWarehouse().getItems())
					{
						if (i.isTimeLimitedItem() && (i.getRemainingTime() <= 0))
						{
							player.getActiveWarehouse().destroyItem(ItemProcessType.DESTROY, i, player, null);
						}
					}
					
					player.sendPacket(new WareHouseWithdrawalList(1, player, WareHouseWithdrawalList.FREIGHT));
					player.sendPacket(new WareHouseWithdrawalList(2, player, WareHouseWithdrawalList.FREIGHT));
				}
				else
				{
					player.sendPacket(SystemMessageId.YOU_HAVE_NOT_DEPOSITED_ANY_ITEMS_IN_YOUR_WAREHOUSE);
				}
				break;
			}
			case "items_conversion":
			{
				// TODO: Add to html.
				// player.setTarget(player);
				// player.sendPacket(new ExShowUpgradeSystemNormal(1, 1));
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the process of giving a minion to a player.<br>
	 * It checks if the player has the required coupon items.<br>
	 * If valid, it removes the coupon and grants the corresponding minion.
	 * @param player The {@code Player} receiving the minion.
	 * @param event The name of the specific event being processed.
	 * @param couponId The standard item ID for the coupon.
	 * @param eventCouponId The special item ID for the event coupon.
	 * @return The HTML text file to display to the player.
	 */
	private String giveMinion(Player player, String event, int couponId, int eventCouponId)
	{
		String htmltext = null;
		if (!hasAtLeastOneQuestItem(player, couponId, eventCouponId))
		{
			htmltext = "32478-07.html";
		}
		else if (hasAtLeastOneQuestItem(player, couponId, eventCouponId))
		{
			takeItems(player, (hasQuestItems(player, eventCouponId) ? eventCouponId : couponId), 1);
			final int minionId = MINION_EXCHANGE.get(event);
			giveItems(player, minionId, 1);
			final Item summonItem = player.getInventory().getItemByItemId(minionId);
			final IItemHandler handler = ItemHandler.getInstance().getHandler(summonItem.getEtcItem());
			if ((handler != null) && !player.hasPet())
			{
				handler.onItemUse(player, summonItem, true);
			}
			
			htmltext = "32478-08.html";
		}
		
		return htmltext;
	}
	
	/**
	 * Checks if a {@code Player} can exchange a circlet for an upgrade stone.<br>
	 * It validates the inventory based on the provided {@code event}.<br>
	 * Returns the appropriate HTML text file to display to the user.
	 * @param player The {@code Player} attempting the exchange.
	 * @param event The type of event determining which circlet is used.
	 * @return The name of the HTML file to be displayed.
	 */
	private String giveCircletStone(Player player, String event)
	{
		String htmltext = null;
		final int circletId = CIRCLET_EXCHANGE.get(event);
		final Collection<Item> circletNum = player.getInventory().getAllItemsByItemId(circletId);
		final Collection<Item> enchCircletNum = player.getInventory().getAllItemsByItemId(circletId, 5);
		final int enchSize = enchCircletNum.size();
		if (circletNum.size() == enchSize)
		{
			switch (enchSize)
			{
				case 0:
				default:
				{
					htmltext = "32478-21b.html";
					break;
				}
				case 1:
				{
					switch (circletId)
					{
						case 48202: // Warrior's Circlet
						case 48205: // Wizard's Circlet
						case 48208: // Knight's Circlet
						{
							takeItems(player, circletId, 1);
							giveItems(player, NOBLE_UPG_STONE, 1);
							break;
						}
						case 48203: // Noble Warrior's Circlet
						case 48206: // Noble Wizard's Circlet
						case 48209: // Noble Knight's Circlet
						{
							takeItems(player, circletId, 1);
							giveItems(player, RADIANT_UPG_STONE, 1);
							break;
						}
					}
					
					htmltext = "32478-21a.html";
					break;
				}
			}
		}
		else
		{
			htmltext = "32478-21b.html";
		}
		
		return htmltext;
	}
	
	/**
	 * Determines the HTML file to display when a player talks to an {@code Npc} for the first time.<br>
	 * It returns the filename based on the unique ID of the {@code Npc}.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code GameAssistant} class.<br>
	 * It initializes a new instance of the {@code GameAssistant} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new GameAssistant();
	}
}
