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
package ai.areas.DragonValley;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the artificial intelligence for the {@code Necromancer of the Valley} encounter within the {@code DragonValley} area.<br>
 * It covers the necromancer itself along with the {@code Exploding Orc Ghost} and {@code Wrathful Orc Ghost} it summons.
 * @author Trevor The Third, Altur
 */
public class NecromancerOfTheValley extends Script
{
	// NPC
	private static final int NECROMANCER_OF_THE_VALLEY = 22858;
	private static final int EXPLODING_ORC_GHOST = 22818;
	private static final int WRATHFUL_ORC_GHOST = 22819;
	
	// Skills
	private static final int SUMMON_SKILL = 6848;
	private static final int SELF_DESTRUCTION = 6850;
	
	// Misc
	private static final int ON_ATTACK_SPAWN_CHANCE_PERCENT = 10;
	private static final double TRIGGER_HP_THRESHOLD = 0.60;
	
	/**
	 * Private constructor for the {@code NecromancerOfTheValley} class.<br>
	 * This constructor initializes the script by registering the necromancer and its ghost minions.<br>
	 * It sets up attack, kill, spawn, and spell-finished triggers for these entities.
	 */
	private NecromancerOfTheValley()
	{
		addAttackId(NECROMANCER_OF_THE_VALLEY);
		addSpawnId(EXPLODING_ORC_GHOST);
		addSpellFinishedId(EXPLODING_ORC_GHOST);
	}
	
	/**
	 * Handles script timer and custom events for spawning ghosts and triggering self-destruction.
	 * <ul>
	 * <li><b>SPAWN_GHOST:</b> Randomly spawns an Exploding or Wrathful Orc Ghost and commands it to attack the target player.</li>
	 * <li><b>SELF_DESTRUCTION:</b> Casts the Self-Destruction skill if the target player is within 250 range; otherwise, restarts the 3-second timer.</li>
	 * </ul>
	 * @param event the event name
	 * @param npc the NPC handling the event
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("SPAWN_GHOST") && (npc != null) && !npc.isDead())
		{
			final Playable playable = npc.getVariables().getObject("playable", Playable.class);
			if (getRandomBoolean())
			{
				final Npc explodingGhost = addSpawn(EXPLODING_ORC_GHOST, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), false, 0, true);
				explodingGhost.getVariables().set("playable", playable);
				addAttackPlayerDesire(explodingGhost, playable);
			}
			else
			{
				final Npc wrathfulGhost = addSpawn(WRATHFUL_ORC_GHOST, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), false, 0, false);
				addAttackPlayerDesire(wrathfulGhost, playable);
			}
		}
		else if (event.equals("SELF_DESTRUCTION") && (npc != null) && !npc.isDead())
		{
			final Playable playable = npc.getVariables().getObject("playable", Playable.class);
			if ((playable != null) && (npc.calculateDistance3D(playable) < 250))
			{
				npc.disableCoreAI(true);
				npc.doCast(SkillData.getInstance().getSkill(SELF_DESTRUCTION, 1));
			}
			else if (playable != null)
			{
				startScriptTimer("SELF_DESTRUCTION", 3000, npc);
			}
		}
	}
	
	/**
	 * Starts a 3-second timer for self-destruction when the NPC spawns.
	 * @param npc the newly spawned {@code Npc}.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("SELF_DESTRUCTION", 3000, npc);
	}
	
	/**
	 * Triggers NPC death when the Self-Destruction skill finishes casting.
	 * @param npc the NPC casting the skill.
	 * @param player the player associated with the skill interaction.
	 * @param skill the skill that finished casting.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill == SkillData.getInstance().getSkill(SELF_DESTRUCTION, 1))
		{
			npc.doDie(player);
		}
	}
	
	/**
	 * Handles the logic when the necromancer is attacked by a {@code Player}.<br>
	 * It triggers a low-chance ghost spawn on every attack.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		// Every hit under the threshold rolls, the necromancer may call more than once.
		if (npc.getCurrentHp() > (npc.getMaxHp() * TRIGGER_HP_THRESHOLD))
		{
			return;
		}
		
		if (getRandom(100) >= ON_ATTACK_SPAWN_CHANCE_PERCENT)
		{
			return;
		}
		
		npc.getVariables().set("playable", attacker);
		npc.setTarget(npc);
		npc.doCast(SkillData.getInstance().getSkill(SUMMON_SKILL, 1));
		startScriptTimer("SPAWN_GHOST", 5000, npc);
	}
	
	/**
	 * This is the main entry point for the {@code NecromancerOfTheValley} class.<br>
	 * It initializes a new instance of the {@code NecromancerOfTheValley} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new NecromancerOfTheValley();
	}
}
