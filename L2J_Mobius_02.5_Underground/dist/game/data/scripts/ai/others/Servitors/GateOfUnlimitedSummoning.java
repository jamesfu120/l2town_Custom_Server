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
package ai.others.Servitors;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the artificial intelligence for the {@code GateOfUnlimitedSummoning} entity.<br>
 * It defines the behaviors and actions for this specific Death Gate NPC.
 * @author Sdw
 */
public class GateOfUnlimitedSummoning extends Script
{
	// NPCs
	private static final Map<Integer, Integer> DEATH_GATE = new HashMap<>();
	static
	{
		DEATH_GATE.put(14927, 1); // Death Gate
		DEATH_GATE.put(15200, 2); // Death Gate
		DEATH_GATE.put(15201, 3); // Death Gate
		DEATH_GATE.put(15202, 4); // Death Gate
	}
	
	// Skills
	private static final int GATE_ROOT = 11289;
	private static final int GATE_VORTEX = 11291;
	
	/**
	 * Private constructor for the {@code GateOfUnlimitedSummoning} class.<br>
	 * It initializes the script by registering spawn IDs.<br>
	 * This method is not intended to be called from outside this class.
	 */
	private GateOfUnlimitedSummoning()
	{
		addSpawnId(DEATH_GATE.keySet());
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the {@code Npc} has a player as its summoner.<br>
	 * If a player is found, it initializes several timers for the {@code Npc}.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Creature summoner = npc.getSummoner();
		if ((summoner != null) && summoner.isPlayer())
		{
			startScriptTimer("SKILL_CAST_SLOW", 1000, npc);
			startScriptTimer("SKILL_CAST_DAMAGE", 2000, npc);
			startScriptTimer("END_OF_LIFE", 30000, npc);
		}
	}
	
	/**
	 * Handles specific timed events for the Death Gate NPC.<br>
	 * This method executes actions based on different event types.<br>
	 * It manages skill casting and NPC lifecycle logic.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SKILL_CAST_SLOW":
			{
				final int skillLevel = DEATH_GATE.get(npc.getId());
				if (skillLevel > 0)
				{
					final Skill skill = SkillData.getInstance().getSkill(GATE_ROOT, skillLevel);
					if (skill != null)
					{
						npc.doCast(skill);
					}
				}
				
				startScriptTimer("SKILL_CAST_SLOW", 3000, npc);
				break;
			}
			case "SKILL_CAST_DAMAGE":
			{
				final Skill skill = SkillData.getInstance().getSkill(GATE_VORTEX, 1);
				if (skill != null)
				{
					npc.doCast(skill);
				}
				
				startScriptTimer("SKILL_CAST_DAMAGE", 2000, npc);
				break;
			}
			case "END_OF_LIFE":
			{
				cancelScriptTimer("SKILL_CAST_SLOW", npc);
				cancelScriptTimer("SKILL_CAST_DAMAGE", npc);
				npc.deleteMe();
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the application.<br>
	 * It initializes a new instance of {@code GateOfUnlimitedSummoning}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new GateOfUnlimitedSummoning();
	}
}
