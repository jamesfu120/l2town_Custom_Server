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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;

/**
 * Represents a visual point in the game world where an effect is triggered.<br>
 * This {@code Npc} acts as a container for spawning effects or handling specific interactions at a fixed location.
 */
public class EffectPoint extends Npc
{
	private final Player _owner;
	
	/**
	 * Creates a new {@code EffectPoint} instance.<br>
	 * This object handles periodic skills based on an {@code NpcTemplate}.<br>
	 * It automatically links to the world of the provided {@code Creature}.
	 * @param template The {@code NpcTemplate} containing the skill and timing data.
	 * @param owner The {@code Creature} that owns this effect point.
	 */
	public EffectPoint(NpcTemplate template, Creature owner)
	{
		super(template);
		setInstanceType(InstanceType.EffectPoint);
		setInvul(false);
		_owner = owner == null ? null : owner.asPlayer();
		if (owner != null)
		{
			setInstance(owner.getInstanceWorld());
		}
	}
	
	/**
	 * Retrieves the {@code Player} who owns this effect point.<br>
	 * This method returns the internal owner of the object.
	 * @return The {@code Player} associated with this instance.
	 */
	@Override
	public Player asPlayer()
	{
		return _owner;
	}
	
	/**
	 * Handles an action performed by a {@code Player}.<br>
	 * This method sends a failure packet to the player.
	 * @param player The {@code Player} who triggered the action.
	 * @param interact A boolean indicating if the interaction was successful.
	 */
	@Override
	public void onAction(Player player, boolean interact)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/**
	 * Handles the action shift logic for a specific player.<br>
	 * This method checks if the {@code player} is null.<br>
	 * If the player exists, it sends an {@code ActionFailed.STATIC_PACKET} to them.
	 * @param player The {@code Player} who triggered the action shift.
	 */
	@Override
	public void onActionShift(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
}
