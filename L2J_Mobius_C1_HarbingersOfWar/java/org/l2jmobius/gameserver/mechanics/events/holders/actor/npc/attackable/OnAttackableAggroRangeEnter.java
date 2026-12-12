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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.attackable;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This event is triggered when an actor enters the aggro range of an {@code Npc}.<br>
 * It handles the initial logic for identifying and reacting to nearby hostile entities.
 * @author UnAfraid
 */
public class OnAttackableAggroRangeEnter implements IBaseEvent
{
	private final Npc _npc;
	private final Player _player;
	private final boolean _isSummon;
	
	/**
	 * This constructor initializes the event when a player enters an NPC's aggro range.<br>
	 * It stores the target {@code Npc}, the {@code Player} who triggered it, and the summon status.
	 * @param npc The {@code Npc} that is being approached.
	 * @param attacker The {@code Player} entering the aggro range.
	 * @param isSummon A boolean indicating if the action involves a summon.
	 */
	public OnAttackableAggroRangeEnter(Npc npc, Player attacker, boolean isSummon)
	{
		_npc = npc;
		_player = attacker;
		_isSummon = isSummon;
	}
	
	/**
	 * Retrieves the {@code Npc} associated with this event.<br>
	 * This method returns the target entity that was entered.
	 * @return the {@code Npc} object.
	 */
	public Npc getNpc()
	{
		return _npc;
	}
	
	/**
	 * Retrieves the {@code Player} who triggered this event.<br>
	 * This method returns the attacker associated with the aggro range entry.
	 * @return The {@code Player} instance.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Checks if the event was triggered by a summon.<br>
	 * This helps distinguish between normal players and summoned entities.
	 * @return {@code true} if the entity is a summon, {@code false} otherwise.
	 */
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * This method returns a constant value from {@code EventType}.
	 * @return the {@code EventType} associated with this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_ATTACKABLE_AGGRO_RANGE_ENTER;
	}
}
