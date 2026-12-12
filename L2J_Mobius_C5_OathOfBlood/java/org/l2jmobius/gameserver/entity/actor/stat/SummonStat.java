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
package org.l2jmobius.gameserver.entity.actor.stat;

import org.l2jmobius.gameserver.entity.actor.Summon;

/**
 * Represents the statistics for a {@code Summon} entity.<br>
 * This class handles specific attributes and calculations unique to summoned creatures.
 */
public class SummonStat extends PlayableStat
{
	/**
	 * Creates a new {@code SummonStat} instance.<br>
	 * This constructor initializes the stats for a specific summon.
	 * @param activeChar The {@code Summon} object associated with these stats.
	 */
	public SummonStat(Summon activeChar)
	{
		super(activeChar);
	}
	
	/**
	 * Retrieves the {@code Summon} associated with these statistics.<br>
	 * This method returns the active character as a {@code Summon} object.
	 * @return The current {@code Summon} instance.
	 */
	@Override
	public Summon getActiveChar()
	{
		return super.getActiveChar().asSummon();
	}
}
