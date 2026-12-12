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
package org.l2jmobius.gameserver.network.clientpackets.primeshop;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.PrimeShopData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.primeshop.PrimeShopGroup;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;

/**
 * Handles the client request to remove a specific product from the Prime Shop basket.<br>
 * This packet ensures that the {@code PrimeShopGroup} is updated correctly when an item is deleted.
 * @author Trevor The Third
 */
public class RequestBRDeleteBasketProductInfo extends ClientPacket
{
	private int _brId;
	
	@Override
	protected void readImpl()
	{
		_brId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PrimeShopGroup item = PrimeShopData.getInstance().getItem(_brId);
		final String REMOVE_FAVOURITE = (item != null) ? "DELETE FROM prime_shop_favourites WHERE charId=? AND productId=?" : "DELETE FROM prime_shop_favourites WHERE charId=?";
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(REMOVE_FAVOURITE))
		{
			statement.setLong(1, player.getObjectId());
			if (item != null)
			{
				statement.setInt(2, item.getBrId());
			}
			statement.execute();
		}
		catch (Exception e)
		{
			PacketLogger.warning("Could not delete PrimeShop favourites: " + e.getMessage());
		}
	}
}
