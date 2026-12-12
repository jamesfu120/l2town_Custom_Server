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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;

/**
 * Definition of a character sub-class, storing its key state and progression data.
 * @author Tempy
 */
public class SubClassHolder
{
	private static final byte MAX_LEVEL = PlayerConfig.MAX_SUBCLASS_LEVEL < ExperienceData.getInstance().getMaxLevel() ? PlayerConfig.MAX_SUBCLASS_LEVEL : (byte) (ExperienceData.getInstance().getMaxLevel() - 1);
	
	private PlayerClass _playerClass;
	private long _exp = ExperienceData.getInstance().getExpForLevel(PlayerConfig.BASE_SUBCLASS_LEVEL);
	private long _sp = 0;
	private byte _level = PlayerConfig.BASE_SUBCLASS_LEVEL;
	private int _classIndex = 1;
	
	/**
	 * Creates a holder initialized with the given sub-class data.
	 * @param classId The player class id.
	 * @param exp The experience.
	 * @param sp The skill points.
	 * @param level The sub-class level.
	 * @param classIndex The class index.
	 */
	public SubClassHolder(int classId, long exp, int sp, byte level, int classIndex)
	{
		_playerClass = PlayerClass.getPlayerClass(classId);
		_exp = exp;
		_sp = sp;
		_level = level;
		_classIndex = classIndex;
	}
	
	/**
	 * Creates a holder for the given class id and class index.
	 * @param classId The player class id.
	 * @param classIndex The class index.
	 */
	public SubClassHolder(int classId, int classIndex)
	{
		// Used for defining a sub class using default values for XP, SP and player level.
		_playerClass = PlayerClass.getPlayerClass(classId);
		_classIndex = classIndex;
	}
	
	/**
	 * Creates a holder with all sub-class attributes set to their default values.
	 */
	public SubClassHolder()
	{
		// Used for specifying ALL attributes of a sub class directly,
		// using the preset default values.
	}
	
	/**
	 * Retrieves the current player class.
	 * @return The {@code PlayerClass} of this holder.
	 */
	public PlayerClass getPlayerClass()
	{
		return _playerClass;
	}
	
	/**
	 * Retrieves the player class id.
	 * @return The class id as an {@code int}.
	 */
	public int getId()
	{
		return _playerClass.getId();
	}
	
	/**
	 * Retrieves the current experience of the sub-class.
	 * @return The experience as a {@code long}.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the current skill points of the sub-class.
	 * @return The skill points as a {@code long}.
	 */
	public long getSp()
	{
		return _sp;
	}
	
	/**
	 * Retrieves the current sub-class level.
	 * @return The level as an {@code int}.
	 */
	public byte getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the class index of the sub-class.
	 * @return The class index as an {@code int}.
	 */
	public int getClassIndex()
	{
		return _classIndex;
	}
	
	/**
	 * Sets the player class resolved from the given id.
	 * @param id The player class id.
	 */
	public void setPlayerClass(int id)
	{
		_playerClass = PlayerClass.getPlayerClass(id);
	}
	
	/**
	 * Sets the experience, capping it at the maximum level requirement for a non-dual class.
	 * @param expValue The new experience value.
	 */
	public void setExp(long expValue)
	{
		if (expValue > (ExperienceData.getInstance().getExpForLevel(MAX_LEVEL + 1) - 1))
		{
			_exp = ExperienceData.getInstance().getExpForLevel(MAX_LEVEL + 1) - 1;
			return;
		}
		
		_exp = expValue;
	}
	
	/**
	 * Sets the skill points of the sub-class.
	 * @param spValue The new skill point value.
	 */
	public void setSp(long spValue)
	{
		_sp = spValue;
	}
	
	/**
	 * Sets the class index of the sub-class.
	 * @param classIndex The new class index.
	 */
	public void setClassIndex(int classIndex)
	{
		_classIndex = classIndex;
	}
	
	/**
	 * Sets the sub-class level, capping at the maximum and flooring at the base sub-class level.
	 * @param levelValue The new level.
	 */
	public void setLevel(byte levelValue)
	{
		if (levelValue > MAX_LEVEL)
		{
			_level = MAX_LEVEL;
			return;
		}
		else if (levelValue < PlayerConfig.BASE_SUBCLASS_LEVEL)
		{
			_level = PlayerConfig.BASE_SUBCLASS_LEVEL;
			return;
		}
		
		_level = levelValue;
	}
	
	/**
	 * Increases the sub-class level by one and updates the experience, unless already at the maximum.
	 */
	public void incLevel()
	{
		if (_level == MAX_LEVEL)
		{
			return;
		}
		
		_level++;
		setExp(ExperienceData.getInstance().getExpForLevel(getLevel()));
	}
	
	/**
	 * Decreases the sub-class level by one and updates the experience, unless already at the base sub-class level.
	 */
	public void decLevel()
	{
		if (_level == PlayerConfig.BASE_SUBCLASS_LEVEL)
		{
			return;
		}
		
		_level--;
		setExp(ExperienceData.getInstance().getExpForLevel(getLevel()));
	}
}
