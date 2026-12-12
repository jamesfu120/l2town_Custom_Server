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
package org.l2jmobius.gameserver.mechanics.skill.enums;

/**
 * Defines the different methods used to acquire skills.<br>
 * This enum categorizes how a character can learn new abilities within the game.
 * @author Zoey76
 */
public enum AcquireSkillType
{
	CLASS,
	FISHING,
	PLEDGE,
	SUBPLEDGE,
	TRANSFORM,
	TRANSFER,
	SUBCLASS,
	COLLECT;
	
	/**
	 * Retrieves an {@code AcquireSkillType} using its index.<br>
	 * This method returns the value located at the specified position in the enum array.
	 * @param id The index of the skill type to retrieve.
	 * @return The {@code AcquireSkillType} corresponding to the provided {@code id}.
	 */
	public static AcquireSkillType getAcquireSkillType(int id)
	{
		return values()[id];
	}
}
