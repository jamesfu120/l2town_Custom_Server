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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.player;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class represents an event triggered when a private store trade completes.<br>
 * The seller is the player who gave items and received adena.
 * @author Mobius
 */
public class OnPlayerPrivateStoreSale implements IBaseEvent
{
	private final Player _seller;
	private final Player _buyer;
	private final long _price;
	
	/**
	 * Creates a new {@code OnPlayerPrivateStoreSale} event.
	 * @param seller The {@code Player} who sold the items.
	 * @param buyer The {@code Player} who bought the items.
	 * @param price The total adena paid.
	 */
	public OnPlayerPrivateStoreSale(Player seller, Player buyer, long price)
	{
		_seller = seller;
		_buyer = buyer;
		_price = price;
	}
	
	public Player getSeller()
	{
		return _seller;
	}
	
	public Player getBuyer()
	{
		return _buyer;
	}
	
	public long getPrice()
	{
		return _price;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_PRIVATE_STORE_SALE;
	}
}
