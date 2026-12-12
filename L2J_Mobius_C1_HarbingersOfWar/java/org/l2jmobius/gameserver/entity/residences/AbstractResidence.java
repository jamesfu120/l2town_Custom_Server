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
package org.l2jmobius.gameserver.entity.residences;

import org.l2jmobius.gameserver.entity.zone.type.ResidenceZone;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;

/**
 * Serves as the base class for all residence types in the game.<br>
 * It provides core functionality and common logic shared by different residential areas.
 * @author xban1x
 */
public abstract class AbstractResidence extends ListenersContainer
{
	private final int _residenceId;
	private String _name;
	
	private ResidenceZone _zone = null;
	
	/**
	 * Creates a new instance of an {@code AbstractResidence}.<br>
	 * This constructor sets the unique identifier for the residence.<br>
	 * It also triggers the initialization of residential skills.
	 * @param residenceId The unique ID assigned to this residence.
	 */
	public AbstractResidence(int residenceId)
	{
		_residenceId = residenceId;
	}
	
	protected abstract void load();
	
	protected abstract void initResidenceZone();
	
	/**
	 * Retrieves the unique identifier for this residence.<br>
	 * This value is assigned when the {@code AbstractResidence} is created.
	 * @return The {@code int} ID of the residence.
	 */
	public int getResidenceId()
	{
		return _residenceId;
	}
	
	/**
	 * Retrieves the name of the residence.<br>
	 * This method returns the current {@code String} value stored in the private field.
	 * @return The name of the residence.
	 */
	public String getName()
	{
		return _name;
	}
	
	// TODO: Remove it later when both castles and forts are loaded from same table.
	/**
	 * Sets the display name for this residence.<br>
	 * The provided {@code String} is stored in the internal field.
	 * @param name The new name to assign to the residence.
	 */
	public void setName(String name)
	{
		_name = name;
	}
	
	/**
	 * Retrieves the current {@code ResidenceZone} associated with this residence.<br>
	 * This method returns the zone object or {@code null} if no zone is assigned.
	 * @return The {@code ResidenceZone} of this residence.
	 */
	public ResidenceZone getResidenceZone()
	{
		return _zone;
	}
	
	/**
	 * Sets the {@code ResidenceZone} for this residence.<br>
	 * This method updates the internal {@code _zone} field.
	 * @param zone The new {@code ResidenceZone} to assign.
	 */
	protected void setResidenceZone(ResidenceZone zone)
	{
		_zone = zone;
	}
	
	/**
	 * Compares this residence to the specified object.<br>
	 * Two residences are considered equal if they have the same {@code residenceId}.
	 * @param obj The object to compare with this one.
	 * @return {@code true} if the objects are equal, {@code false} otherwise.
	 */
	@Override
	public boolean equals(Object obj)
	{
		return (obj instanceof AbstractResidence) && (((AbstractResidence) obj).getResidenceId() == getResidenceId());
	}
	
	/**
	 * Returns a string representation of the residence.<br>
	 * This includes the name and the unique identifier.
	 * @return A {@code String} containing the name and ID.
	 */
	@Override
	public String toString()
	{
		return _name + "(" + _residenceId + ")";
	}
}
