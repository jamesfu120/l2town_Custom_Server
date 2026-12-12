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
package ai.others;

import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the artificial intelligence for {@code Remnants} entities.<br>
 * It defines their behaviors and interactions within the game world.
 * @author DS
 */
public class Remnants extends Script
{
	private static final int[] NPCS =
	{
		18463,
		18464,
		18465
	};
	private static final int SKILL_HOLY_WATER = 2358;
	
	// TODO: Find retail strings.
	// private static final String MSG = "The holy water affects Remnants Ghost. You have freed his soul.";
	// private static final String MSG_DEREK = "The holy water affects Derek. You have freed his soul.";
	/**
	 * Private constructor for the {@code Remnants} class.<br>
	 * This constructor initializes the script by registering specific NPC IDs.<br>
	 * It sets up the required spawn and skill detection logic.
	 */
	private Remnants()
	{
		addSpawnId(NPCS);
		addSkillSeeId(NPCS);
		// Do not override onKill for Derek here. Let's make global Hellbound manipulations in Engine where it is possible.
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It sets the mortality of the {@code npc} to {@code false}.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setUndying(true);
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a skill used by a {@code Player}.<br>
	 * This method checks if the skill is holy water and applies specific effects.<br>
	 * It triggers death for the {@code Npc} under certain health conditions.
	 * @param npc The {@code Npc} that sees the skill.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param targets A list of {@code WorldObject} targets hit by the skill.
	 * @param isSummon A boolean indicating if the skill is a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		if ((skill.getId() == SKILL_HOLY_WATER) && !npc.isDead() && !targets.isEmpty() && (targets.get(0) == npc) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.02)))
		{
			npc.doDie(caster);
			// @formatter:off
			/*if (npc.getNpcId() == DEREK)
			{
				caster.sendMessage(MSG_DEREK);
			}
			else
			{
				caster.sendMessage(MSG);
			}*/
			// @formatter:on
		}
	}
	
	/**
	 * This is the main entry point for the {@code Remnants} class.<br>
	 * It initializes a new instance of the script to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Remnants();
	}
}
