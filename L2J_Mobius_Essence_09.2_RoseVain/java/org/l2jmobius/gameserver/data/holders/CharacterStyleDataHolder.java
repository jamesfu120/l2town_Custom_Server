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

import java.util.List;

import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class acts as a data container for information regarding a character's visual style.<br>
 * It stores specific attributes related to the appearance of a {@code Player}.
 * @author Brado
 */
public final class CharacterStyleDataHolder
{
	public final int _styleId;
	public final String _name;
	public final WeaponType _weaponType;
	public final int _shiftWeaponId;
	private final SkillHolder _skillHolder;
	public final List<ItemHolder> _cost;
	
	/**
	 * Creates a new instance of {@code CharacterStyleDataHolder}.<br>
	 * This constructor initializes the style with default values for weapons and skills.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the character style.
	 * @param cost A list of {@code ItemHolder} objects required to obtain this style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, List<ItemHolder> cost)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = 0;
		_skillHolder = null;
		_weaponType = WeaponType.NONE;
		_cost = List.copyOf(cost);
	}
	
	/**
	 * Creates a new instance of {@code CharacterStyleDataHolder}.<br>
	 * This constructor initializes the style with specific weapon and cost data.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the character style.
	 * @param shiftWeaponId The ID of the secondary or shifted weapon.
	 * @param weaponType The category of the primary weapon used by this style.
	 * @param cost A list of {@code ItemHolder} objects required to obtain this style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, int shiftWeaponId, WeaponType weaponType, List<ItemHolder> cost)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = shiftWeaponId;
		_skillHolder = null;
		_weaponType = weaponType;
		_cost = List.copyOf(cost);
	}
	
	/**
	 * Creates a new {@code CharacterStyleDataHolder} instance.<br>
	 * This constructor initializes the style with a specific skill set.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the character style.
	 * @param skillHolder The {@code SkillHolder} associated with this style.
	 * @param cost A list of {@code ItemHolder} objects required as a cost.
	 */
	public CharacterStyleDataHolder(int styleId, String name, SkillHolder skillHolder, List<ItemHolder> cost)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = 0;
		_weaponType = WeaponType.NONE;
		_skillHolder = skillHolder;
		_cost = List.copyOf(cost);
	}
	
	/**
	 * Retrieves the weapon type associated with this character style.<br>
	 * This method returns the {@code WeaponType} defined in the data holder.
	 * @return the {@code WeaponType} of the character style.
	 */
	public WeaponType getWeaponType()
	{
		return _weaponType;
	}
	
	/**
	 * Retrieves the {@code SkillHolder} associated with this character style.<br>
	 * This object contains specific skill data for the style.
	 * @return the {@code SkillHolder} instance.
	 */
	public SkillHolder getSkillHolder()
	{
		return _skillHolder;
	}
	
	/**
	 * Retrieves the unique identifier for the shift weapon.<br>
	 * This value is used to identify which weapon is associated with this style.
	 * @return The {@code int} ID of the shift weapon.
	 */
	public int getShiftWeaponId()
	{
		return _shiftWeaponId;
	}
	
	/**
	 * Retrieves the unique identifier for this character style.<br>
	 * This value is used to identify the specific style in the system.
	 * @return The {@code int} ID of the character style.
	 */
	public int getStyleId()
	{
		return _styleId;
	}
	
	/**
	 * Retrieves the list of items required for this style.<br>
	 * This method returns the internal {@code _cost} list.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getCosts()
	{
		return _cost;
	}
	
	/**
	 * Returns a string representation of the {@code CharacterStyleDataHolder}.<br>
	 * This includes the style ID, name, shift weapon ID, and costs.
	 * @return A string describing the current object state.
	 */
	@Override
	public String toString()
	{
		return "Style{id=" + _styleId + ", name='" + _name + '\'' + ", shiftWeaponId=" + _shiftWeaponId + ", cost=" + _cost + '}';
	}
}
