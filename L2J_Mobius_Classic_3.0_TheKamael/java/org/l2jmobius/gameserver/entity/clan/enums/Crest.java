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
package org.l2jmobius.gameserver.entity.clan.enums;

/**
 * Represents the different types of clan crests available in the game.<br>
 * This enum is used to identify and manage visual identifiers for clans.
 * @author NosBit
 */
public class Crest
{
	private final int _id;
	private final byte[] _data;
	private final CrestType _type;
	
	/**
	 * Creates a new instance of {@code Crest}.<br>
	 * This constructor initializes the crest with its unique identifier, raw data, and specific type.
	 * @param id The unique identification number for the crest.
	 * @param data The byte array containing the crest information.
	 * @param type The {@code CrestType} assigned to this crest.
	 */
	public Crest(int id, byte[] data, CrestType type)
	{
		_id = id;
		_data = data;
		_type = type;
	}
	
	/**
	 * Returns the unique identifier for this {@code Crest}.<br>
	 * This value is assigned when the object is created.
	 * @return The {@code int} ID of the crest.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the raw data associated with this {@code Crest}.<br>
	 * This method returns the internal byte array.
	 * @return a {@code byte[]} containing the crest data.
	 */
	public byte[] getData()
	{
		return _data;
	}
	
	/**
	 * Retrieves the type of the {@code Crest}.<br>
	 * This method returns the internal category assigned to this object.
	 * @return the {@code CrestType} of the current instance.
	 */
	public CrestType getType()
	{
		return _type;
	}
}
