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
package org.l2jmobius.gameserver.data;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class serves as a registry for all hero skills in the game.<br>
 * It provides a centralized way to access {@code Skill} data based on their unique identifiers.
 * @author BiTi
 */
public class HeroSkillTable
{
	private static final Skill[] _heroSkills = new Skill[5];
	private static final int[] _heroSkillsId =
	{
		395,
		396,
		1374,
		1375,
		1376
	};
	
	/**
	 * Initializes the list of hero skills.<br>
	 * This method loads specific {@code Skill} objects from {@code SkillData}.<br>
	 * It populates the internal array using predefined skill IDs.
	 */
	HeroSkillTable()
	{
		for (int i = 0; i < _heroSkillsId.length; i++)
		{
			_heroSkills[i] = SkillData.getInstance().getSkill(_heroSkillsId[i], 1);
		}
	}
	
	/**
	 * Provides access to the singleton instance of {@code HeroSkillTable}.<br>
	 * Use this method to get the global data table for hero skills.
	 * @return The single instance of {@code HeroSkillTable}.
	 */
	public static HeroSkillTable getInstance()
	{
		return SingletonHolder._instance;
	}
	
	/**
	 * Retrieves the list of skills associated with heroes.<br>
	 * This method returns a pre-defined array of {@code Skill} objects.
	 * @return an array of {@code Skill} objects.
	 */
	public static Skill[] getHeroSkills()
	{
		return _heroSkills;
	}
	
	/**
	 * Checks if a specific skill belongs to the hero skill set.<br>
	 * This method compares the provided ID against the predefined list of hero skills.
	 * @param skillId The unique identifier of the skill to check.
	 * @return {@code true} if the skill is a hero skill, otherwise {@code false}.
	 */
	public static boolean isHeroSkill(int skillId)
	{
		/*
		 * Do not perform checks directly on L2Skill array, it will cause errors due to SkillTable not initialized
		 */
		for (int id : _heroSkillsId)
		{
			if (id == skillId)
			{
				return true;
			}
		}
		
		return false;
	}
	
	private static class SingletonHolder
	{
		protected static final HeroSkillTable _instance = new HeroSkillTable();
	}
}
