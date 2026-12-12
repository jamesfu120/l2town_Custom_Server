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
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class represents an event triggered when a {@code Player} consumes soulshots or spiritshots.
 * @author Mobius
 */
public class OnPlayerShotUse implements IBaseEvent
{
	private final Player _player;
	private final Item _item;
	private final ShotType _shotType;
	private final long _count;
	
	/**
	 * Creates a new {@code OnPlayerShotUse} event.
	 * @param player The {@code Player} who used the shots.
	 * @param item The shot {@code Item}.
	 * @param shotType The {@code ShotType} that was charged.
	 * @param count The number of shots consumed.
	 */
	public OnPlayerShotUse(Player player, Item item, ShotType shotType, long count)
	{
		_player = player;
		_item = item;
		_shotType = shotType;
		_count = count;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public ShotType getShotType()
	{
		return _shotType;
	}
	
	public long getCount()
	{
		return _count;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_SHOT_USE;
	}
}
