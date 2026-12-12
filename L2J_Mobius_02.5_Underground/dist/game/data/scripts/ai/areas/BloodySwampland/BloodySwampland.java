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
package ai.areas.BloodySwampland;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code BloodySwampland} area.<br>
 * It defines the behaviors and logic for NPCs within this specific zone.
 * @author St3eT
 */
public class BloodySwampland extends Script
{
	// NPCs
	private static final int COLLECTOR = 23171; // Corpse Collector
	
	/**
	 * Initializes the {@code BloodySwampland} script.<br>
	 * Registers the {@code COLLECTOR} attack ID.
	 */
	public BloodySwampland()
	{
		addAttackId(COLLECTOR);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * It checks if the {@code Npc} should perform specific actions based on its health.<br>
	 * This method updates script values and skill desires during combat.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack comes from a summoned unit.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.isScriptValue(0) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.3)))
		{
			addSkillCastDesire(npc, attacker, npc.getParameters().getSkillHolder("Skill01_ID"), 23);
			npc.setScriptValue(1);
		}
	}
	
	/**
	 * This is the entry point for the {@code BloodySwampland} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new BloodySwampland();
	}
}
