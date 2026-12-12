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
package org.l2jmobius.gameserver.entity.zone.type;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.BalthusKnightManager;

/**
 * Defines the specific properties and behaviors for the {@code BalthusKnight} zone.<br>
 * This class handles unique logic associated with this area within the game world.
 * @author Kazumi
 */
public class BalthusKnightZone extends ZoneType
{
	/**
	 * Creates a new instance of {@code BalthusKnightZone}.<br>
	 * This constructor initializes the zone with a specific identifier.
	 * @param id The unique identification number for this zone.
	 */
	public BalthusKnightZone(int id)
	{
		super(id);
	}
	
	/**
	 * This method is called when a {@code Creature} enters the zone.<br>
	 * It updates the creature's status to indicate it is inside the {@code ZoneId.BALTHUS_KNIGHT} zone.
	 * @param creature The {@code Creature} that entered the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
		creature.setInsideZone(ZoneId.BALTHUS_KNIGHT, true);
	}
	
	/**
	 * This method is called when a {@code Creature} leaves the zone.<br>
	 * It updates the character's status to indicate they are no longer inside the zone.
	 * @param character The {@code Creature} that is leaving the zone.
	 */
	@Override
	protected void onExit(Creature character)
	{
		character.setInsideZone(ZoneId.BALTHUS_KNIGHT, false);
	}
	
	/**
	 * Handles logic when a {@code Player} logs into this zone.<br>
	 * It checks if the player belongs to allowed classes.<br>
	 * If they do, it triggers a spawn location check via {@code BalthusKnightManager}.
	 * @param player The {@code Player} who just logged in.
	 */
	@Override
	public void onPlayerLoginInside(Player player)
	{
		if (player.isInCategory(CategoryType.ALLOWED_BALTHUS_CLASSES))
		{
			BalthusKnightManager.checkSpawnLocation(player);
		}
	}
}
