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

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class represents an event triggered when an {@code Attackable} entity's hate level changes.<br>
 * It is used to handle logic related to aggression and target priority between actors.
 * @author UnAfraid
 */
public class OnAttackableHate implements IBaseEvent
{
	private final Attackable _npc;
	private final Player _player;
	private final boolean _isSummon;
	
	/**
	 * Creates a new {@code OnAttackableHate} event instance.<br>
	 * This constructor initializes the hate event with an NPC, a player, and a summon status.
	 * @param npc The {@code Attackable} entity that is being targeted.
	 * @param player The {@code Player} who is attacking or interacting with the NPC.
	 * @param isSummon A boolean indicating if the target is a summon; use {@code true} for summons and {@code false} otherwise.
	 */
	public OnAttackableHate(Attackable npc, Player player, boolean isSummon)
	{
		_npc = npc;
		_player = player;
		_isSummon = isSummon;
	}
	
	/**
	 * Retrieves the {@code Attackable} entity associated with this event.<br>
	 * This method returns the NPC that triggered the hate mechanic.
	 * @return the {@code Attackable} object representing the NPC.
	 */
	public Attackable getNpc()
	{
		return _npc;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this event.<br>
	 * This method returns the player who triggered the hate mechanic.
	 * @return the {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Checks if the attack event involves a summon.<br>
	 * This method returns {@code true} if the entity is a summon.<br>
	 * It returns {@code false} otherwise.
	 * @return The sumon status of the actor.
	 */
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	/**
	 * Returns the type of this event.<br>
	 * This method identifies the specific {@code EventType} associated with the hate mechanic.
	 * @return The {@code EventType} for this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_HATE;
	}
}
