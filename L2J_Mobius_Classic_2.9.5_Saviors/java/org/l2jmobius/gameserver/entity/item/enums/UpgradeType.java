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
package org.l2jmobius.gameserver.entity.item.enums;

/**
 * This enumeration defines the different types of upgrades available in the game.<br>
 * It is used to categorize various enhancement methods for items.
 * @author kamikadzz
 */
public enum UpgradeType
{
	RARE,
	NORMAL,
	SPECIAL;
	
	/**
	 * Converts an integer ID into a corresponding {@code UpgradeType}.<br>
	 * This method maps specific numbers to the enum constants.<br>
	 * It returns {@code null} if the provided ID is not recognized.
	 * @param type The integer ID of the upgrade type.
	 * @return The matching {@code UpgradeType} or {@code null}.
	 */
	public static UpgradeType ofId(int type)
	{
		switch (type)
		{
			case 0:
			{
				return RARE;
			}
			case 1:
			{
				return NORMAL;
			}
			case 2:
			{
				return SPECIAL;
			}
			default:
			{
				return null;
			}
		}
	}
}
