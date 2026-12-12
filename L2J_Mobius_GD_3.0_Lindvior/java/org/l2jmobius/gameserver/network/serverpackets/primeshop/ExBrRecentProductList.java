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
package org.l2jmobius.gameserver.network.serverpackets.primeshop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collection;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.PrimeShopData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.primeshop.PrimeShopGroup;
import org.l2jmobius.gameserver.mechanics.primeshop.PrimeShopItem;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of recently viewed products to the client.<br>
 * It is used by the {@code PrimeShop} system to display history to the player.
 * @author Trevor The Third
 */
public class ExBrRecentProductList extends ServerPacket
{
	private final Player _player;
	private final Collection<PrimeShopGroup> _primeList = new ArrayList<>();
	
	/**
	 * Creates a packet containing the recent products purchased by a player.<br>
	 * This method fetches product IDs from the database based on the character ID.<br>
	 * It populates a list of {@code PrimeShopGroup} objects for the client to display.
	 * @param player The {@code Player} who is receiving the packet.
	 * @param type The category or type identifier for the products.
	 */
	public ExBrRecentProductList(Player player, int type)
	{
		_player = player;
		
		final int playerObj = _player.getObjectId();
		final String RESTORE_TRANSACTIONS = "SELECT productId FROM prime_shop_transactions WHERE charId=? ORDER BY transactionTime DESC";
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_TRANSACTIONS))
		{
			statement.setInt(1, playerObj);
			try (ResultSet rset = statement.executeQuery())
			{
				while (rset.next())
				{
					final PrimeShopGroup product = PrimeShopData.getInstance().getItem(rset.getInt("productId"));
					if ((product != null) && !_primeList.contains(product))
					{
						_primeList.add(product);
					}
				}
			}
		}
		catch (Exception e)
		{
			PacketLogger.warning("Could not restore PrimeShop transaction: " + e.getMessage());
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		if (_primeList.isEmpty())
		{
			return;
		}
		
		ServerPackets.EX_BR_RECENT_PRODUCT_LIST.writeId(this, buffer);
		buffer.writeInt(_primeList.size());
		for (PrimeShopGroup brItem : _primeList)
		{
			final int brId = brItem.getBrId();
			buffer.writeInt(brId);
			buffer.writeShort(brItem.getCat());
			buffer.writeInt(brItem.getPrice());
			buffer.writeInt(brItem.getPanelType());
			buffer.writeInt(brItem.getRecommended());
			buffer.writeInt(brItem.getStartSale());
			buffer.writeInt(brItem.getEndSale());
			buffer.writeByte(brItem.getDaysOfWeek());
			buffer.writeByte(brItem.getStartHour());
			buffer.writeByte(brItem.getStartMinute());
			buffer.writeByte(brItem.getStopHour());
			buffer.writeByte(brItem.getStopMinute());
			
			// Daily account limit.
			final int dailyLimit = brItem.getAccountDailyLimit();
			if ((dailyLimit > 0) && (_player.getAccountVariables().getInt(AccountVariables.PRIME_SHOP_PRODUCT_DAILY_COUNT + brId, 0) >= dailyLimit))
			{
				buffer.writeInt(dailyLimit);
				buffer.writeInt(dailyLimit);
			}
			// General account limit.
			else if ((brItem.getAccountBuyLimit() > 0) && (_player.getAccountVariables().getInt(AccountVariables.PRIME_SHOP_PRODUCT_COUNT + brId, 0) >= brItem.getAccountBuyLimit()))
			{
				final int buyLimit = brItem.getAccountBuyLimit();
				buffer.writeInt(buyLimit);
				buffer.writeInt(buyLimit);
			}
			else
			{
				buffer.writeInt(brItem.getStock());
				buffer.writeInt(brItem.getTotal());
			}
			
			buffer.writeInt(brItem.getSalePercent());
			buffer.writeInt(1);
			
			buffer.writeInt(brItem.getItems().size());
			for (PrimeShopItem item : brItem.getItems())
			{
				buffer.writeInt(item.getId());
				buffer.writeInt((int) item.getCount());
				buffer.writeInt(item.getWeight());
				buffer.writeInt(item.isTradable());
			}
		}
	}
}
