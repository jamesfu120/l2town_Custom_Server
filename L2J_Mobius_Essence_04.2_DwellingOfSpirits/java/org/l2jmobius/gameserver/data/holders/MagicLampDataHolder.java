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
package org.l2jmobius.gameserver.data.holders;

import org.l2jmobius.gameserver.data.enums.LampMode;
import org.l2jmobius.gameserver.data.enums.LampType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class acts as a data container for {@code MagicLamp} information.<br>
 * It stores various attributes and properties related to different types of magic lamps.
 * @author L2CCCP
 */
public class MagicLampDataHolder
{
	private final LampMode _mode;
	private final LampType _type;
	private final long _exp;
	private final long _sp;
	private final double _chance;
	
	/**
	 * Creates a new {@code MagicLampDataHolder} instance.<br>
	 * This constructor initializes the lamp data using values from a {@code StatSet}.
	 * @param params The {@code StatSet} containing the configuration values.
	 */
	public MagicLampDataHolder(StatSet params)
	{
		_mode = params.getEnum("mode", LampMode.class);
		_type = params.getEnum("type", LampType.class);
		_exp = params.getLong("exp");
		_sp = params.getLong("sp");
		_chance = params.getDouble("chance");
	}
	
	/**
	 * Retrieves the current mode of the magic lamp.<br>
	 * This method returns the {@code LampMode} associated with this holder.
	 * @return the current {@code LampMode}
	 */
	public LampMode getMode()
	{
		return _mode;
	}
	
	/**
	 * Retrieves the type of the magic lamp.<br>
	 * This method returns the {@code LampType} associated with this holder.
	 * @return the {@code LampType} of the lamp.
	 */
	public LampType getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the experience points for the magic lamp.<br>
	 * This value is stored as a {@code long}.
	 * @return The current experience amount.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the current SP value.<br>
	 * This value represents the soul points associated with the lamp.
	 * @return The amount of SP as a {@code long}.
	 */
	public long getSp()
	{
		return _sp;
	}
	
	/**
	 * Retrieves the success chance for this lamp.<br>
	 * The value is returned as a {@code double}.
	 * @return the current chance value.
	 */
	public double getChance()
	{
		return _chance;
	}
}
