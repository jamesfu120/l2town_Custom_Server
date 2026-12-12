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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.playable;

import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class holds event data for when a {@code Playable} entity's experience changes.<br>
 * It is used to trigger logic whenever an actor gains or loses experience points.
 * @author UnAfraid
 */
public class OnPlayableExpChanged implements IBaseEvent
{
	private final Playable _activeChar;
	private final long _oldExp;
	private final long _newExp;
	
	/**
	 * This constructor initializes a new {@code OnPlayableExpChanged} event.<br>
	 * It stores the character, their previous experience, and their current experience.
	 * @param activeChar The {@code Playable} actor whose experience changed.
	 * @param oldExp The experience value before the change.
	 * @param newExp The experience value after the change.
	 */
	public OnPlayableExpChanged(Playable activeChar, long oldExp, long newExp)
	{
		_activeChar = activeChar;
		_oldExp = oldExp;
		_newExp = newExp;
	}
	
	/**
	 * Retrieves the {@code Playable} character associated with this event.<br>
	 * This method returns the actor whose experience changed.
	 * @return The {@code Playable} character object.
	 */
	public Playable getActiveChar()
	{
		return _activeChar;
	}
	
	/**
	 * Retrieves the experience value before it was changed.<br>
	 * This value is stored when the {@code OnPlayableExpChanged} event is created.
	 * @return The previous experience amount as a {@code long}.
	 */
	public long getOldExp()
	{
		return _oldExp;
	}
	
	/**
	 * Returns the new experience value.<br>
	 * This value is used when a {@code Playable} actor's experience changes.
	 * @return The new experience as a {@code long}.
	 */
	public long getNewExp()
	{
		return _newExp;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * It returns a constant from the {@code EventType} enum.
	 * @return The {@code EventType} associated with this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYABLE_EXP_CHANGED;
	}
}
