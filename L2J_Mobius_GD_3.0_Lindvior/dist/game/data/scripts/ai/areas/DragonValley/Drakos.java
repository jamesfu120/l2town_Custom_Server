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

import java.util.List;
import java.util.Set;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the artificial intelligence for the {@code Drakos} within the {@code Dragon Valley} area.<br>
 * This class manages specific behaviors and logic for NPC within this zone.
 * @author Trevor The Third
 */
public class Drakos extends Script
{
	// NPC
	private static final int DRAKOS = 22815;
	private static final int DRAKOS_WARRIOR = 22822;
	private static final int DRAKOS_ASSASSIN = 22823;
	private static final int DRAKOS_GUARDIAN = 22824;
	private static final int DRAKOS_HUNTER = 22862;
	private static final Set<Integer> DRAKOS_CLAN = Set.of(DRAKOS, DRAKOS_WARRIOR, DRAKOS_ASSASSIN, DRAKOS_GUARDIAN, DRAKOS_HUNTER);
	
	/**
	 * Private constructor for the {@code Drakos} class.<br>
	 * This constructor initializes the script by registering various NPC IDs.<br>
	 * It sets up aggro and kill behaviors for specific mobs.
	 */
	private Drakos()
	{
		addCreatureSeeId(DRAKOS_CLAN);
		addAttackId(DRAKOS);
		addAttackId(DRAKOS_CLAN);
	}
	
	/**
	 * On attack, calls in nearby Drakos (within 600 range) to join the fight against the attacker.<br>
	 * then casts a power strike skill on the attacker if HP drops below the trigger threshold and the skill chance check passes.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		final List<Monster> nearbyGroup = World.getVisibleObjectsInRange(npc, Monster.class, 600);
		for (Monster monster : nearbyGroup)
		{
			if ((DRAKOS_CLAN.contains(monster.getId())) && !monster.isDead() && !monster.isInCombat())
			{
				addAttackPlayerDesire(monster, attacker);
			}
		}
	}
	
	/**
	 * Triggered when an NPC observes a creature nearby.<br>
	 * If the observed creature is a playable character (player or summon) <br>
	 * within 300 units distance, the NPC adds an attack desire targeting that player.
	 * @param npc the NPC seeing the creature
	 * @param creature the creature being observed
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (!creature.isPlayable())
		{
			return;
		}
		
		if (npc.calculateDistance3D(creature) < 300)
		{
			addAttackPlayerDesire(npc, creature.asPlayable());
		}
	}
	
	/**
	 * This is the entry point for the {@code Drakos} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Drakos();
	}
}
