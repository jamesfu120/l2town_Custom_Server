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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.npc;

import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class represents an event triggered when an {@code Npc} perceives a skill being cast.<br>
 * It holds the necessary data for processing interactions between NPCs and skills.
 * @author UnAfraid
 */
public class OnNpcSkillSee implements IBaseEvent
{
	private final Npc _npc;
	private final Player _caster;
	private final Skill _skill;
	private final List<WorldObject> _targets;
	private final boolean _isSummon;
	
	/**
	 * Creates a new event for when an {@code Npc} sees a skill.<br>
	 * This constructor initializes the data needed for the skill interaction.
	 * @param npc The {@code Npc} that is performing the action.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param targets A list of {@code WorldObject} entities affected by the skill.
	 * @param isSummon A boolean indicating if the action is a summon.
	 */
	public OnNpcSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		_npc = npc;
		_caster = caster;
		_skill = skill;
		_targets = targets;
		_isSummon = isSummon;
	}
	
	/**
	 * Retrieves the {@code Npc} associated with this event.<br>
	 * This method returns the primary NPC involved in the skill action.
	 * @return The {@code Npc} object.
	 */
	public Npc getTarget()
	{
		return _npc;
	}
	
	/**
	 * Retrieves the player who cast the skill.<br>
	 * This method returns the {@code Player} object associated with this event.
	 * @return the {@code Player} who performed the action.
	 */
	public Player getCaster()
	{
		return _caster;
	}
	
	/**
	 * Retrieves the {@code Skill} associated with this event.
	 * @return the {@code Skill} object.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Retrieves the list of targets for this event.<br>
	 * This method returns all {@code WorldObject} instances affected by the skill.
	 * @return a {@code List} of {@code WorldObject} targets.
	 */
	public List<WorldObject> getTargets()
	{
		return _targets;
	}
	
	/**
	 * Checks if the skill used by the {@code Npc} is a summon.
	 * @return {@code true} if it is a summon, {@code false} otherwise.
	 */
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * It returns a constant value from {@code EventType}.
	 * @return the {@code EventType} associated with this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_SKILL_SEE;
	}
}
