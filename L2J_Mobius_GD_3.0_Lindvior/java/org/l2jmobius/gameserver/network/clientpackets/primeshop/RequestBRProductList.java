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
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collection;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.PrimeShopData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.primeshop.PrimeShopGroup;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.primeshop.ExBRProductList;
import org.l2jmobius.gameserver.network.serverpackets.primeshop.ExBrRecentProductList;

/**
 * This packet is sent by the client to request a list of products from the BR shop.<br>
 * It allows the server to identify which specific product category or list the player wants to view.
 * @author Trevor The Third
 */
public class RequestBRProductList extends ClientPacket
{
	private int _type;
	
	@Override
	protected void readImpl()
	{
		_type = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final int playerObj = player.getObjectId();
		final Collection<PrimeShopGroup> primeFavouriteList = new ArrayList<>();
		final String RESTORE_FAVOURITE = "SELECT productId FROM prime_shop_favourites WHERE charId=? ORDER BY addedFavouriteTime DESC";
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_FAVOURITE))
		{
			statement.setInt(1, playerObj);
			try (ResultSet rset = statement.executeQuery())
			{
				while (rset.next())
				{
					final PrimeShopGroup product = PrimeShopData.getInstance().getItem(rset.getInt("productId"));
					if ((product != null) && !primeFavouriteList.contains(product))
					{
						primeFavouriteList.add(product);
					}
				}
			}
		}
		catch (Exception e)
		{
			PacketLogger.warning("Could not restore PrimeShop favourite list: " + e.getMessage());
		}
		
		switch (_type)
		{
			case 0:
			{
				player.sendPacket(new ExBRProductList(player, _type, PrimeShopData.getInstance().getPrimeItems().values()));
				break;
			}
			case 1: // History
			{
				player.sendPacket(new ExBrRecentProductList(player, _type));
				break;
			}
			case 2: // Favorites
			{
				player.sendPacket(new ExBRProductList(player, _type, primeFavouriteList));
				break;
			}
			default:
			{
				PacketLogger.warning(player + " send unhandled product list type: " + _type);
				break;
			}
		}
	}
}
