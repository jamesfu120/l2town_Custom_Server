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
 * This packet is sent by the client to request adding specific product information to a basket.<br>
 * It allows the server to process the inclusion of items into the {@code PrimeShopGroup} shopping cart.
 * @author Trevor The Third
 */
public class RequestBRAddBasketProductInfo extends ClientPacket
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
		final PrimeShopGroup item = PrimeShopData.getInstance().getItem(_brId);
		
		if ((player == null) || (item == null))
		{
			return;
		}
		
		final String ADD_FAVOURITE = "INSERT INTO prime_shop_favourites (charId, productId) values (?,?)";
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(ADD_FAVOURITE))
		{
			statement.setLong(1, player.getObjectId());
			statement.setInt(2, item.getBrId());
			statement.executeUpdate();
		}
		catch (Exception e)
		{
			PacketLogger.warning("Could not save PrimeShop favourites: " + e.getMessage());
		}
	}
}
