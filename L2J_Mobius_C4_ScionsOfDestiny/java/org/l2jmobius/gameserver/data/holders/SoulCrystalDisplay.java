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
 * This class holds the display data for a {@code SoulCrystal}.<br>
 * It manages how the crystal's information is presented to the player.<br>
 * It stores properties related to the {@code AbsorbCrystalType} and other visual attributes.
 */
public class SoulCrystalDisplay
{
	private Integer _fromLevel = 0;
	private Integer _chance = 0;
	private Integer _npcLvl = 0;
	private final AbsorbCrystalType _absorb;
	private final String _name;
	
	/**
	 * Creates a new instance of {@code SoulCrystalDisplay}.<br>
	 * This constructor initializes the display properties for a soul crystal.
	 * @param fromLevel The level required to obtain the crystal.
	 * @param chance The probability percentage for the crystal drop.
	 * @param absorb The type of absorption associated with the crystal.
	 * @param npcLvl The level of the NPC that drops the crystal.
	 * @param name The display name of the soul crystal.
	 */
	public SoulCrystalDisplay(int fromLevel, int chance, AbsorbCrystalType absorb, int npcLvl, String name)
	{
		_fromLevel = fromLevel;
		_chance = chance;
		_absorb = absorb;
		_npcLvl = npcLvl;
		_name = name;
	}
	
	/**
	 * Retrieves the level required for this crystal.<br>
	 * This value is stored in the {@code _fromLevel} field.
	 * @return The integer value of the required level.
	 */
	public Integer getFromLevel()
	{
		return _fromLevel;
	}
	
	/**
	 * Retrieves the success chance for this display.<br>
	 * This value is stored as an {@code Integer}.
	 * @return The current chance value.
	 */
	public Integer getChance()
	{
		return _chance;
	}
	
	/**
	 * Retrieves the type of crystal used for absorption.<br>
	 * This value is stored within the {@code SoulCrystalDisplay} object.
	 * @return the {@code AbsorbCrystalType} associated with this display.
	 */
	public AbsorbCrystalType getAbsorb()
	{
		return _absorb;
	}
	
	/**
	 * Retrieves the level of the NPC associated with this display.<br>
	 * This value is stored in the {@code _npcLvl} field.
	 * @return The level of the NPC as an {@code Integer}.
	 */
	public Integer getLevel()
	{
		return _npcLvl;
	}
	
	/**
	 * Retrieves the display name of the {@code SoulCrystalDisplay}.<br>
	 * This value is used to identify the crystal in the user interface.
	 * @return The name of the crystal as a {@code String}.
	 */
	public String getName()
	{
		return _name;
	}
}
