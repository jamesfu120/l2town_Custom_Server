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
package org.l2jmobius.gameserver.entity.residences;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.type.ResidenceZone;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;

/**
 * Serves as the base class for all residence types in the game.<br>
 * It provides core functionality and common logic shared by different residential areas.
 * @author xban1x
 */
public abstract class AbstractResidence extends ListenersContainer
{
	private final int _residenceId;
	private String _name;
	
	private ResidenceZone _zone = null;
	private final List<SkillHolder> _residentialSkills = new ArrayList<>();
	
	/**
	 * Creates a new instance of an {@code AbstractResidence}.<br>
	 * This constructor sets the unique identifier for the residence.<br>
	 * It also triggers the initialization of residential skills.
	 * @param residenceId The unique ID assigned to this residence.
	 */
	public AbstractResidence(int residenceId)
	{
		_residenceId = residenceId;
		initResidentialSkills();
	}
	
	protected abstract void load();
	
	protected abstract void initResidenceZone();
	
	/**
	 * Initializes the list of residential skills for this residence.<br>
	 * It fetches available skills from {@code SkillTreeData} based on the current residence ID.
	 */
	protected void initResidentialSkills()
	{
		for (SkillLearn s : SkillTreeData.getInstance().getAvailableResidentialSkills(getResidenceId()))
		{
			_residentialSkills.add(new SkillHolder(s.getSkillId(), s.getSkillLevel()));
		}
	}
	
	/**
	 * Retrieves the unique identifier for this residence.<br>
	 * This value is assigned when the {@code AbstractResidence} is created.
	 * @return The {@code int} ID of the residence.
	 */
	public int getResidenceId()
	{
		return _residenceId;
	}
	
	/**
	 * Retrieves the name of the residence.<br>
	 * This method returns the current {@code String} value stored in the private field.
	 * @return The name of the residence.
	 */
	public String getName()
	{
		return _name;
	}
	
	// TODO: Remove it later when both castles and forts are loaded from same table.
	/**
	 * Sets the display name for this residence.<br>
	 * The provided {@code String} is stored in the internal field.
	 * @param name The new name to assign to the residence.
	 */
	public void setName(String name)
	{
		_name = name;
	}
	
	/**
	 * Retrieves the current {@code ResidenceZone} associated with this residence.<br>
	 * This method returns the zone object or {@code null} if no zone is assigned.
	 * @return The {@code ResidenceZone} of this residence.
	 */
	public ResidenceZone getResidenceZone()
	{
		return _zone;
	}
	
	/**
	 * Sets the {@code ResidenceZone} for this residence.<br>
	 * This method updates the internal {@code _zone} field.
	 * @param zone The new {@code ResidenceZone} to assign.
	 */
	protected void setResidenceZone(ResidenceZone zone)
	{
		_zone = zone;
	}
	
	/**
	 * Retrieves the list of skills associated with this residence.<br>
	 * This method returns all {@code SkillHolder} objects for the current residence.
	 * @return a {@code List} of {@code SkillHolder} objects.
	 */
	public List<SkillHolder> getResidentialSkills()
	{
		return _residentialSkills;
	}
	
	/**
	 * Grants residential skills to a specific player.<br>
	 * This method checks the player's social class against the required requirements.<br>
	 * If the player meets the criteria, the skill is added to their character.
	 * @param player The {@code Player} who will receive the skills.
	 */
	public void giveResidentialSkills(Player player)
	{
		if (!_residentialSkills.isEmpty())
		{
			for (SkillHolder sh : _residentialSkills)
			{
				player.addSkill(sh.getSkill(), false);
			}
		}
	}
	
	/**
	 * Removes all residential skills from the specified player.<br>
	 * This method iterates through the {@code _residentialSkills} list.<br>
	 * It calls {@code player.removeSkill} for each skill found.
	 * @param player The {@code Player} object to modify.
	 */
	public void removeResidentialSkills(Player player)
	{
		if (!_residentialSkills.isEmpty())
		{
			for (SkillHolder sh : _residentialSkills)
			{
				player.removeSkill(sh.getSkill(), false);
			}
		}
	}
	
	/**
	 * Compares this residence to the specified object.<br>
	 * Two residences are considered equal if they have the same {@code residenceId}.
	 * @param obj The object to compare with this one.
	 * @return {@code true} if the objects are equal, {@code false} otherwise.
	 */
	@Override
	public boolean equals(Object obj)
	{
		return (obj instanceof AbstractResidence) && (((AbstractResidence) obj).getResidenceId() == getResidenceId());
	}
	
	/**
	 * Returns a string representation of the residence.<br>
	 * This includes the name and the unique identifier.
	 * @return A {@code String} containing the name and ID.
	 */
	@Override
	public String toString()
	{
		return _name + "(" + _residenceId + ")";
	}
}
