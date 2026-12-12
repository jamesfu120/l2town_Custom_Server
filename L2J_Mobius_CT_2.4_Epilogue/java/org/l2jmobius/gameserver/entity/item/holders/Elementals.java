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
package org.l2jmobius.gameserver.entity.item.holders;

import org.l2jmobius.gameserver.data.holders.ElementalItemHolder;
import org.l2jmobius.gameserver.data.xml.ElementalAttributeData;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This class handles the logic for elemental attributes on items.<br>
 * It manages how different elements affect stats and interactions within the game.<br>
 * It serves as a utility for processing {@code ElementalAttributeData}.
 */
public class Elementals
{
	public static final byte NONE = -1;
	public static final byte FIRE = 0;
	public static final byte WATER = 1;
	public static final byte WIND = 2;
	public static final byte EARTH = 3;
	public static final byte HOLY = 4;
	public static final byte DARK = 5;
	
	public static final int FIRST_WEAPON_BONUS = 20;
	public static final int NEXT_WEAPON_BONUS = 5;
	public static final int ARMOR_BONUS = 6;
	
	public static final int[] WEAPON_VALUES =
	{
		0, // Level 1
		25, // Level 2
		75, // Level 3
		150, // Level 4
		175, // Level 5
		225, // Level 6
		300, // Level 7
		325, // Level 8
		375, // Level 9
		450, // Level 10
		475, // Level 11
		525, // Level 12
		600, // Level 13
		Integer.MAX_VALUE
		// TODO: Higher stones
	};
	
	public static final int[] ARMOR_VALUES =
	{
		0, // Level 1
		12, // Level 2
		30, // Level 3
		60, // Level 4
		72, // Level 5
		90, // Level 6
		120, // Level 7
		132, // Level 8
		150, // Level 9
		180, // Level 10
		192, // Level 11
		210, // Level 12
		240, // Level 13
		Integer.MAX_VALUE
		// TODO: Higher stones
	};
	
	/**
	 * Retrieves the elemental type for a specific item.<br>
	 * This method looks up the data based on the provided {@code itemId}.<br>
	 * It returns {@code Elementals.NONE} if no element is found.
	 * @param itemId The unique identifier of the item to check.
	 * @return The byte representation of the item's element.
	 */
	public static byte getItemElement(int itemId)
	{
		final ElementalItemHolder item = ElementalAttributeData.getInstance().getElementalItem(itemId);
		return item != null ? item.getElementId() : NONE;
	}
	
	/**
	 * Retrieves the elemental data for a specific item.<br>
	 * This method looks up the information using the provided {@code itemId}.
	 * @param itemId The unique identifier of the item to check.
	 * @return The {@code ElementalItemHolder} associated with the given item ID.
	 */
	public static ElementalItemHolder getItemElemental(int itemId)
	{
		return ElementalAttributeData.getInstance().getElementalItem(itemId);
	}
	
	/**
	 * Retrieves the maximum level for an elemental attribute of a specific item.<br>
	 * It looks up the item data using {@code itemId}.<br>
	 * If the item does not have an elemental type, it returns -1.
	 * @param itemId The unique identifier of the item to check.
	 * @return The maximum level as an {@code int}, or -1 if no element is found.
	 */
	public static int getMaxElementLevel(int itemId)
	{
		final ElementalItemHolder item = ElementalAttributeData.getInstance().getElementalItem(itemId);
		return item != null ? item.getType().getMaxLevel() : -1;
	}
	
	/**
	 * Converts an element byte into its corresponding name string.<br>
	 * This method returns the human-readable name for each elemental type.<br>
	 * If the input does not match a known element, it returns {@code "None"}.
	 * @param element The {@code byte} value representing the element.
	 * @return A {@code String} containing the name of the element.
	 */
	public static String getElementName(byte element)
	{
		switch (element)
		{
			case FIRE:
			{
				return "Fire";
			}
			case WATER:
			{
				return "Water";
			}
			case WIND:
			{
				return "Wind";
			}
			case EARTH:
			{
				return "Earth";
			}
			case DARK:
			{
				return "Dark";
			}
			case HOLY:
			{
				return "Holy";
			}
			default:
			{
				return "None";
			}
		}
	}
	
	/**
	 * Retrieves the {@code byte} ID corresponding to a specific element name.<br>
	 * The input string is converted to lowercase before comparison.<br>
	 * Returns {@code Elementals.NONE} if the name does not match any known element.
	 * @param name The name of the element to look up.
	 * @return The {@code byte} ID of the requested element.
	 */
	public static byte getElementId(String name)
	{
		final String tmp = name.toLowerCase();
		if (tmp.equals("fire"))
		{
			return FIRE;
		}
		
		if (tmp.equals("water"))
		{
			return WATER;
		}
		
		if (tmp.equals("wind"))
		{
			return WIND;
		}
		
		if (tmp.equals("earth"))
		{
			return EARTH;
		}
		
		if (tmp.equals("dark"))
		{
			return DARK;
		}
		
		if (tmp.equals("holy"))
		{
			return HOLY;
		}
		
		return NONE;
	}
	
	/**
	 * Returns the element that is opposite to the provided one.<br>
	 * This method swaps between adjacent even and odd values.
	 * @param element The current element type to check.
	 * @return The opposite element type as a {@code byte}.
	 */
	public static byte getOppositeElement(byte element)
	{
		return (byte) (((element % 2) == 0) ? (element + 1) : (element - 1));
	}
	
	public static class ElementalStatBonus
	{
		private boolean _active;
		
		public ElementalStatBonus(byte type, int value)
		{
			_active = false;
		}
		
		public void applyBonus(Player player, boolean isArmor)
		{
			// make sure the bonuses are not applied twice..
			if (_active)
			{
				return;
			}
			
			player.getStat().recalculateStats(true);
			
			_active = true;
		}
		
		public void removeBonus(Player player)
		{
			// Make sure the bonuses are not removed twice.
			if (!_active)
			{
				return;
			}
			
			player.getStat().recalculateStats(true);
			
			_active = false;
		}
	}
	
	// non static:
	private ElementalStatBonus _bonus = null;
	private byte _element = NONE;
	private int _value = 0;
	
	/**
	 * Retrieves the current element type.<br>
	 * This method returns the value stored in the {@code _element} field.
	 * @return The current element as a {@code byte}.
	 */
	public byte getElement()
	{
		return _element;
	}
	
	/**
	 * Sets the element type for this object.
	 * @param type The new element type to assign.
	 */
	public void setElement(byte type)
	{
		_element = type;
	}
	
	/**
	 * Retrieves the current numerical value of this elemental object.
	 * @return The current {@code int} value.
	 */
	public int getValue()
	{
		return _value;
	}
	
	/**
	 * Sets the numerical value for this element.
	 * @param value The new integer value to assign.
	 */
	public void setValue(int value)
	{
		_value = value;
	}
	
	/**
	 * Returns a string representation of the element and its value.<br>
	 * This method combines the name of the element with the current numeric value.
	 * @return A formatted string showing the element name and value.
	 */
	@Override
	public String toString()
	{
		return getElementName(_element) + " +" + _value;
	}
	
	/**
	 * Creates a new instance of {@code Elementals}.<br>
	 * This constructor initializes the element type and its corresponding value.<br>
	 * It also sets up the internal bonus calculation.
	 * @param type The elemental type as a {@code byte}.
	 * @param value The numerical value associated with this element.
	 */
	public Elementals(byte type, int value)
	{
		_element = type;
		_value = value;
		_bonus = new ElementalStatBonus(_element, _value);
	}
	
	/**
	 * Applies the elemental bonus to a specific {@code Player}.<br>
	 * This method updates the player stats based on whether the item is armor.
	 * @param player The {@code Player} who will receive the bonus.
	 * @param isArmor A boolean indicating if the bonus should be applied to armor stats.
	 */
	public void applyBonus(Player player, boolean isArmor)
	{
		_bonus.applyBonus(player, isArmor);
	}
	
	/**
	 * Removes the elemental bonus from a specific player.<br>
	 * This method clears any active bonuses applied to the {@code Player}.
	 * @param player The {@code Player} instance to remove the bonus from.
	 */
	public void removeBonus(Player player)
	{
		_bonus.removeBonus(player);
	}
	
	/**
	 * Updates the elemental bonus for a specific {@code Player}.<br>
	 * This method removes the old bonus before applying a new one.
	 * @param player The {@code Player} to receive the update.
	 * @param isArmor A boolean indicating if the bonus applies to armor.
	 */
	public void updateBonus(Player player, boolean isArmor)
	{
		_bonus.removeBonus(player);
		_bonus.applyBonus(player, isArmor);
	}
}
