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
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneType;

/**
 * Represents a town area within the game world.<br>
 * This {@code TownZone} type defines specific behaviors and properties for player settlements.
 * @author durgus
 */
public class TownZone extends ZoneType
{
	private int _townId;
	private int _taxById;
	
	/**
	 * Creates a new instance of {@code TownZone}.<br>
	 * This constructor initializes the zone with a specific identifier.<br>
	 * It sets the default tax ID to {@code 0}.
	 * @param id The unique identifier for the town zone.
	 */
	public TownZone(int id)
	{
		super(id);
		
		_taxById = 0;
	}
	
	/**
	 * Sets a specific configuration parameter for this {@code TownZone}.<br>
	 * It updates the internal ID values based on the provided name.<br>
	 * If the name is not recognized, it passes the value to the parent class.
	 * @param name The name of the parameter to set.
	 * @param value The string value associated with the parameter.
	 */
	@Override
	public void setParameter(String name, String value)
	{
		if (name.equals("townId"))
		{
			_townId = Integer.parseInt(value);
		}
		else if (name.equals("taxById"))
		{
			_taxById = Integer.parseInt(value);
		}
		else
		{
			super.setParameter(name, value);
		}
	}
	
	/**
	 * This method is called when a {@code Creature} enters the town zone.<br>
	 * It updates the creature's status to indicate it is inside a {@code ZoneId}.
	 * @param creature The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
		creature.setInsideZone(ZoneId.TOWN, true);
	}
	
	/**
	 * This method is called when a {@code Creature} leaves the town zone.<br>
	 * It updates the creature's status to indicate it is no longer inside a town.
	 * @param creature The {@code Creature} that is exiting the zone.
	 */
	@Override
	protected void onExit(Creature creature)
	{
		creature.setInsideZone(ZoneId.TOWN, false);
	}
	
	/**
	 * Retrieves the unique identifier for this town.<br>
	 * This value is used to identify the specific town in the game world.
	 * @return The {@code int} ID of the town.
	 */
	public int getTownId()
	{
		return _townId;
	}
	
	/**
	 * Retrieves the tax identifier for this town zone.<br>
	 * This value is used to determine specific tax rules.
	 * @return The {@code int} value of the tax ID.
	 */
	public int getTaxById()
	{
		return _taxById;
	}
}
