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

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Handles the artificial intelligence for the {@code AltarOfEvil} entity.<br>
 * This class defines the behaviors and logic for this specific NPC script.
 * @author St3eT
 */
public class AltarOfEvil extends Script
{
	// NPCs
	private static final int RIFTER = 23179; // Dimensional Rifter
	
	// Skill
	private static final SkillHolder SKILL = new SkillHolder(14643, 1); // Summon
	
	/**
	 * Initializes the {@code AltarOfEvil} script.<br>
	 * This constructor registers necessary IDs for attack, hate, and spell completion.<br>
	 * It sets up the behavior for the Dimensional Rifter NPC.
	 */
	public AltarOfEvil()
	{
		addAttackId(RIFTER);
		addNpcHateId(RIFTER);
		addSpellFinishedId(RIFTER);
	}
	
	/**
	 * Handles the logic when an {@code Npc} targets a {@code Player}.<br>
	 * This method teleports the {@code Player} to the {@code mob} location.<br>
	 * It then calls the base implementation of {@code onNpcHate}.
	 * @param mob The {@code Attackable} entity that is initiating the hate.
	 * @param player The {@code Player} who is being targeted.
	 * @param isSummon A boolean indicating if the action is a summon.
	 * @return The result of the base {@code onNpcHate} method.
	 */
	@Override
	public boolean onNpcHate(Attackable mob, Player player, boolean isSummon)
	{
		teleportPlayer(mob, player);
		return super.onNpcHate(mob, player, isSummon);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked.<br>
	 * This method triggers a teleport for the {@code Player} who deals damage.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		teleportPlayer(npc, attacker);
	}
	
	/**
	 * This method is called when an {@code Npc} finishes casting a skill.<br>
	 * It checks if the casted skill matches the specific summon skill.<br>
	 * If it matches, it shows a message to the {@code Player} and teleports them to the {@code Npc}.
	 * @param npc The {@code Npc} that finished the spell.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill.getId() == SKILL.getSkillId())
		{
			showOnScreenMsg(player, NpcStringId.DIMENSIONAL_RIFTER_SUMMONED_YOU, ExShowScreenMessage.TOP_CENTER, 5000);
			player.teleToLocation(npc);
		}
	}
	
	/**
	 * Moves a {@code Player} to the location of an {@code Npc}.<br>
	 * This method is used for teleportation logic.
	 * @param npc The {@code Npc} target for the teleportation.
	 * @param player The {@code Player} who will be moved.
	 */
	private void teleportPlayer(Npc npc, Player player)
	{
		if (npc.isScriptValue(0) && (npc.calculateDistance3D(player) > 200))
		{
			addSkillCastDesire(npc, player, SKILL, 23);
			npc.setScriptValue(1);
		}
	}
	
	/**
	 * This is the entry point for the {@code AltarOfEvil} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new AltarOfEvil();
	}
}
