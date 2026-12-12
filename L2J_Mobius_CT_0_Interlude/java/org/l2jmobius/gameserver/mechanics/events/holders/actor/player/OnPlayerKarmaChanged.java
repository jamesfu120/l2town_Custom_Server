/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.mechanics.events.holders.actor.player;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class represents an event triggered when a {@code Player}'s karma value changes.<br>
 * It holds the necessary data for systems to react to shifts in player morality.
 * @author UnAfraid
 */
public class OnPlayerKarmaChanged implements IBaseEvent
{
	private final Player _player;
	private final int _oldKarma;
	private final int _newKarma;
	
	/**
	 * This constructor initializes a new {@code OnPlayerKarmaChanged} event.<br>
	 * It stores the player who changed and their previous and current karma values.
	 * @param player The {@code Player} object that experienced the karma change.
	 * @param oldKarma The karma value before the change occurred.
	 * @param newKarma The karma value after the change occurred.
	 */
	public OnPlayerKarmaChanged(Player player, int oldKarma, int newKarma)
	{
		_player = player;
		_oldKarma = oldKarma;
		_newKarma = newKarma;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this event.
	 * @return the {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the karma value before it was changed.<br>
	 * This is useful for comparing changes in player stats.
	 * @return The previous karma value as an {@code int}.
	 */
	public int getOldKarma()
	{
		return _oldKarma;
	}
	
	/**
	 * Retrieves the new karma value of the player.<br>
	 * This value is set during a karma change event.
	 * @return the {@code int} value representing the new karma.
	 */
	public int getNewKarma()
	{
		return _newKarma;
	}
	
	/**
	 * Returns the type of this event.<br>
	 * This method identifies the specific {@code EventType} associated with karma changes.
	 * @return The {@code EventType} for this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_KARMA_CHANGED;
	}
}
