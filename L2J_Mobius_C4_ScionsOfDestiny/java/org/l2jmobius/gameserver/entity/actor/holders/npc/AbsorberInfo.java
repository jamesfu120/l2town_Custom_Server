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
package org.l2jmobius.gameserver.entity.actor.holders.npc;

/**
 * This class holds data related to the {@code Absorber} entity.<br>
 * It stores configuration and state information for NPCs that absorb specific attributes.
 * @author xban1x
 */
public class AbsorberInfo
{
	private int _objectId;
	private double _absorbedHp;
	
	/**
	 * Creates a new {@code AbsorberInfo} instance.<br>
	 * This constructor initializes the object with specific ID and health values.
	 * @param objectId The unique identifier for the object.
	 * @param pAbsorbedHp The amount of health absorbed by the object.
	 */
	public AbsorberInfo(int objectId, double pAbsorbedHp)
	{
		_objectId = objectId;
		_absorbedHp = pAbsorbedHp;
	}
	
	/**
	 * Returns the amount of health currently absorbed.<br>
	 * This value is retrieved from the {@code _absorbedHp} field.
	 * @return The current absorbed health as a {@code double}.
	 */
	public double getAbsorbedHp()
	{
		return _absorbedHp;
	}
	
	/**
	 * Updates the amount of health currently being absorbed.<br>
	 * This method sets the {@code _absorbedHp} field to a new value.
	 * @param absorbedHp The new amount of health to be absorbed.
	 */
	public void setAbsorbedHp(double absorbedHp)
	{
		_absorbedHp = absorbedHp;
	}
	
	/**
	 * Retrieves the unique identifier for this object.<br>
	 * This value is stored in the {@code _objectId} field.
	 * @return The integer ID of the object.
	 */
	public int getObjectId()
	{
		return _objectId;
	}
	
	/**
	 * Sets the unique identifier for this object.<br>
	 * This value is stored in the {@code _objectId} field.
	 * @param objectId The new ID to assign to the object.
	 */
	public void setObjectId(int objectId)
	{
		_objectId = objectId;
	}
	
	/**
	 * Compares this object with another object for equality.<br>
	 * Two objects are considered equal if they are the same instance.<br>
	 * They are also equal if both are of type {@code AbsorberInfo} and have the same {@code _objectId}.
	 * @param obj The object to compare this instance against.
	 * @return {@code true} if the objects are equal, {@code false} otherwise.
	 */
	@Override
	public boolean equals(Object obj)
	{
		return (this == obj) || ((obj instanceof AbsorberInfo) && (((AbsorberInfo) obj).getObjectId() == _objectId));
	}
	
	/**
	 * Returns a hash code value for this {@code AbsorberInfo} instance.<br>
	 * This value is primarily based on the {@code _objectId} field.<br>
	 * It is used to compare objects in collections like {@code HashSet}.
	 * @return The integer hash code of this object.
	 */
	@Override
	public int hashCode()
	{
		return _objectId;
	}
}
