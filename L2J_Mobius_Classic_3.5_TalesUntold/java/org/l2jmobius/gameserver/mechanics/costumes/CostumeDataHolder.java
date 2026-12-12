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
package org.l2jmobius.gameserver.mechanics.costumes;

import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class acts as a data container for costume-related information.<br>
 * It stores the properties and attributes associated with a specific {@code Costume}.<br>
 * Use this class to access configuration data during costume processing.
 * @author GolbergSoft
 */
public class CostumeDataHolder
{
	private final int _id;
	private final StatSet _attributes;
	
	/**
	 * Creates a new instance of {@code CostumeDataHolder}.<br>
	 * This constructor initializes the holder using data from a {@code StatSet}.
	 * @param statSet The {@code StatSet} containing the costume attributes.
	 */
	public CostumeDataHolder(StatSet statSet)
	{
		_id = statSet.getInt("id");
		_attributes = statSet;
	}
	
	/**
	 * Retrieves the unique identifier for this costume.<br>
	 * This value is used to identify the specific costume in the system.
	 * @return the {@code int} ID of the costume.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves a specific attribute value as a {@code String}.<br>
	 * This method looks up the name provided in the internal {@code StatSet}.
	 * @param attributeName The name of the attribute to retrieve.
	 * @return The string value of the attribute, or {@code null} if it does not exist.
	 */
	public String getAttribute(String attributeName)
	{
		return _attributes.getString(attributeName);
	}
}
