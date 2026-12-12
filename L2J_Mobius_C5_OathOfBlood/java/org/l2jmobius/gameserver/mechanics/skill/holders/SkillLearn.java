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
package org.l2jmobius.gameserver.mechanics.skill.holders;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.enums.player.SocialClass;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class manages the logic for learning new skills.<br>
 * It handles the requirements and conditions necessary for a character to acquire a {@code Skill}.
 * @author Zoey76
 */
public class SkillLearn
{
	private final String _skillName;
	private final int _skillId;
	private final int _skillLevel;
	private final int _getLevel;
	private final boolean _autoGet;
	private final int _levelUpSp;
	private final Set<ItemHolder> _requiredItems = new HashSet<>(1);
	private final Set<Race> _races = EnumSet.noneOf(Race.class);
	private final Set<SkillHolder> _preReqSkills = new HashSet<>(1);
	private SocialClass _socialClass;
	private final boolean _residenceSkill;
	private final Set<Integer> _residenceIds = new HashSet<>(1);
	private final List<SubClassData> _subClassLvlNumber = new ArrayList<>(1);
	private final boolean _learnedByNpc;
	private final boolean _learnedByFS;
	
	public class SubClassData
	{
		private final int slot;
		private final int level;
		
		public SubClassData(int pSlot, int pLvl)
		{
			slot = pSlot;
			level = pLvl;
		}
		
		/**
		 * @return the sub-class slot.
		 */
		public int getSlot()
		{
			return slot;
		}
		
		/**
		 * @return the required sub-class level.
		 */
		public int getLvl()
		{
			return level;
		}
	}
	
	/**
	 * Creates a new {@code SkillLearn} instance using the provided data.<br>
	 * This constructor populates all internal fields from a {@code StatSet}.
	 * @param set The {@code StatSet} containing the skill configuration data.
	 */
	public SkillLearn(StatSet set)
	{
		_skillName = set.getString("skillName");
		_skillId = set.getInt("skillId");
		_skillLevel = set.getInt("skillLevel");
		_getLevel = set.getInt("getLevel");
		_autoGet = set.getBoolean("autoGet", false);
		_levelUpSp = set.getInt("levelUpSp", 0);
		_residenceSkill = set.getBoolean("residenceSkill", false);
		_learnedByNpc = set.getBoolean("learnedByNpc", false);
		_learnedByFS = set.getBoolean("learnedByFS", false);
	}
	
	/**
	 * Retrieves the name of the skill.
	 * @return the {@code String} name of the skill.
	 */
	public String getName()
	{
		return _skillName;
	}
	
	/**
	 * Retrieves the unique identifier for the skill.<br>
	 * This value corresponds to the ID defined in the game data.
	 * @return the {@code int} ID of the skill.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves the current level of the skill.
	 * @return the integer value representing the skill level.
	 */
	public int getSkillLevel()
	{
		return _skillLevel;
	}
	
	/**
	 * Retrieves the level required to obtain this skill.
	 * @return the integer value of the required level.
	 */
	public int getGetLevel()
	{
		return _getLevel;
	}
	
	/**
	 * Retrieves the Skill Point cost required to level up this skill.
	 * @return the amount of {@code int} points needed for a level increase.
	 */
	public int getLevelUpSp()
	{
		return _levelUpSp;
	}
	
	/**
	 * Checks if the skill is automatically acquired.
	 * @return {@code true} if the skill is auto-acquired, {@code false} otherwise.
	 */
	public boolean isAutoGet()
	{
		return _autoGet;
	}
	
	/**
	 * Retrieves the set of items needed to learn this skill.
	 * @return a {@code Set} containing all required {@code ItemHolder} objects.
	 */
	public Set<ItemHolder> getRequiredItems()
	{
		return _requiredItems;
	}
	
	/**
	 * Adds a new item to the list of required items.<br>
	 * This method updates the internal set of {@code ItemHolder} objects.
	 * @param item the {@code ItemHolder} to add
	 */
	public void addRequiredItem(ItemHolder item)
	{
		_requiredItems.add(item);
	}
	
	/**
	 * Retrieves the set of races associated with this skill.
	 * @return a {@code Set} containing all {@code Race} types.
	 */
	public Set<Race> getRaces()
	{
		return _races;
	}
	
	/**
	 * Adds a specific race to the set of allowed races.<br>
	 * This updates the internal collection used by {@code SkillLearn}.
	 * @param race the {@code Race} to add
	 */
	public void addRace(Race race)
	{
		_races.add(race);
	}
	
	/**
	 * Retrieves the set of skills required to learn this skill.
	 * @return a {@code Set} containing all necessary {@code SkillHolder} objects.
	 */
	public Set<SkillHolder> getPreReqSkills()
	{
		return _preReqSkills;
	}
	
	/**
	 * Adds a new prerequisite skill to the requirements list.<br>
	 * This method updates the internal set of skills needed to learn this one.
	 * @param skill The {@code SkillHolder} object representing the required skill.
	 */
	public void addPreReqSkill(SkillHolder skill)
	{
		_preReqSkills.add(skill);
	}
	
	/**
	 * Retrieves the {@code SocialClass} associated with this skill.
	 * @return the {@code SocialClass} of the skill.
	 */
	public SocialClass getSocialClass()
	{
		return _socialClass;
	}
	
	/**
	 * Sets the {@code SocialClass} for this skill.<br>
	 * This value is only assigned if the current value is {@code null}.
	 * @param socialClass The {@code SocialClass} to assign.
	 */
	public void setSocialClass(SocialClass socialClass)
	{
		if (_socialClass == null)
		{
			_socialClass = socialClass;
		}
	}
	
	/**
	 * Checks if the skill is a residential skill.<br>
	 * Returns {@code true} if it is a residence skill, otherwise returns {@code false}.
	 * @return the residential status of the skill.
	 */
	public boolean isResidencialSkill()
	{
		return _residenceSkill;
	}
	
	/**
	 * Retrieves the set of residence identifiers associated with this skill.
	 * @return a {@code Set<Integer>} containing the residence IDs.
	 */
	public Set<Integer> getResidenceIds()
	{
		return _residenceIds;
	}
	
	/**
	 * Adds a new residence identifier to the set of allowed residences.<br>
	 * This method updates the internal collection used by {@code isResidencialSkill}.
	 * @param id The unique identifier for the residence.
	 */
	public void addResidenceId(Integer id)
	{
		_residenceIds.add(id);
	}
	
	/**
	 * Retrieves the list of sub-class requirements for this skill.<br>
	 * Each {@code SubClassData} object contains a specific slot and level requirement.
	 * @return a {@code List} of {@code SubClassData} objects.
	 */
	public List<SubClassData> getSubClassConditions()
	{
		return _subClassLvlNumber;
	}
	
	/**
	 * Adds a new sub-class requirement to the skill.<br>
	 * This method stores a specific slot and level for sub-class progression.
	 * @param slot The sub-class slot index.
	 * @param level The required level for this sub-class slot.
	 */
	public void addSubclassConditions(int slot, int level)
	{
		_subClassLvlNumber.add(new SubClassData(slot, level));
	}
	
	/**
	 * Checks if the skill is learned by an NPC.
	 * @return {@code true} if the skill is learned by an NPC, {@code false} otherwise.
	 */
	public boolean isLearnedByNpc()
	{
		return _learnedByNpc;
	}
	
	/**
	 * Checks if the skill is learned by a Free Soul.
	 * @return {@code true} if the skill is learned by a Free Soul, {@code false} otherwise.
	 */
	public boolean isLearnedByFS()
	{
		return _learnedByFS;
	}
	
	/**
	 * Calculates the skill level up SP cost based on class types.<br>
	 * It checks if the player is learning a skill from a different class.<br>
	 * The cost may be multiplied if alternative skill learning is enabled.
	 * @param playerClass The class of the player currently learning the skill.
	 * @param learningClass The class that originally owns the skill.
	 * @return The final calculated SP cost for leveling up the skill.
	 */
	public int getCalculatedLevelUpSp(PlayerClass playerClass, PlayerClass learningClass)
	{
		if ((playerClass == null) || (learningClass == null))
		{
			return _levelUpSp;
		}
		
		int levelUpSp = _levelUpSp;
		
		// If the alternative skill learn system is enabled and the player is learning a skill from a different class apply a fee.
		if (PlayerConfig.ALT_GAME_SKILL_LEARN && (playerClass != learningClass))
		{
			// If the player is learning a skill from other class type (mage learning warrior skills or vice versa) the fee is higher.
			if (playerClass.isMage() != learningClass.isMage())
			{
				levelUpSp *= 3;
			}
			else
			{
				levelUpSp *= 2;
			}
		}
		
		return levelUpSp;
	}
}
