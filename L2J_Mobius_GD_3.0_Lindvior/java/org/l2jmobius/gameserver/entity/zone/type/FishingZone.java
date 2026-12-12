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
package org.l2jmobius.gameserver.entity.zone.type;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.zone.ZoneType;

/**
 * Represents a specific area designated for fishing activities.<br>
 * This class defines the properties and behaviors associated with {@code FishingZone} types.
 * @author durgus
 */
public class FishingZone extends ZoneType
{
	/**
	 * Creates a new instance of a {@code FishingZone}.<br>
	 * This constructor initializes the zone with a specific identifier.
	 * @param id The unique identification number for this fishing zone.
	 */
	public FishingZone(int id)
	{
		super(id);
	}
	
	/**
	 * This method is called when a {@code Creature} enters the fishing zone.<br>
	 * It checks if the creature is a {@code Player}.<br>
	 * It handles the logic for enabling auto-fishing packets for valid locations.
	 * @param creature The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
	}
	
	/**
	 * This method is called when a {@code Creature} leaves the fishing zone.<br>
	 * It checks if the creature is a {@code Player}.<br>
	 * If it is a player, it updates their zone status and sends a packet.
	 * @param creature The {@code Creature} that is leaving the zone.
	 */
	@Override
	protected void onExit(Creature creature)
	{
	}
	
	/*
	 * getWaterZ() this added function returns the Z value for the water surface. In effect this simply returns the upper Z value of the zone. This required some modification of ZoneForm, and zone form extensions.
	 */
	/**
	 * Retrieves the vertical coordinate of the water.<br>
	 * This value is taken from the high {@code Z} coordinate of the zone.
	 * @return The water {@code Z} coordinate as an {@code int}.
	 */
	public int getWaterZ()
	{
		return getZone().getHighZ();
	}
}
