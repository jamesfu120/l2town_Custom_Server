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

import org.l2jmobius.gameserver.data.enums.AbsorbCrystalType;

/**
 * This class holds the configuration data for leveling soul crystals.<br>
 * It defines how different types of {@code AbsorbCrystalType} behave during the leveling process.
 */
public final class LevelingSoulCrystalInfo
{
	private final AbsorbCrystalType _absorbCrystalType;
	private final boolean _isSkillNeeded;
	private final int _chance;
	
	/**
	 * Creates a new {@code LevelingSoulCrystalInfo} object.<br>
	 * This constructor initializes the crystal type, skill requirement, and success chance.
	 * @param absorbCrystalType The type of crystal to be absorbed.
	 * @param isSkillNeeded Whether a specific skill is required for this action.
	 * @param chance The numerical probability of success.
	 */
	public LevelingSoulCrystalInfo(AbsorbCrystalType absorbCrystalType, boolean isSkillNeeded, int chance)
	{
		_absorbCrystalType = absorbCrystalType;
		_isSkillNeeded = isSkillNeeded;
		_chance = chance;
	}
	
	/**
	 * Retrieves the type of crystal used for absorption.<br>
	 * This method returns the {@code AbsorbCrystalType} associated with this object.
	 * @return the {@code AbsorbCrystalType} of the soul crystal.
	 */
	public AbsorbCrystalType getAbsorbCrystalType()
	{
		return _absorbCrystalType;
	}
	
	/**
	 * Retrieves the success rate for this crystal.<br>
	 * The value represents a percentage chance.
	 * @return the {@code int} chance value.
	 */
	public int getChance()
	{
		return _chance;
	}
	
	/**
	 * Checks if a specific skill is required for this crystal.<br>
	 * Returns {@code true} if the skill is mandatory.<br>
	 * Returns {@code false} otherwise.
	 * @return The status of whether a skill is needed.
	 */
	public boolean isSkillNeeded()
	{
		return _isSkillNeeded;
	}
}
