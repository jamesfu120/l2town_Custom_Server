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
package ai.areas.AntharasLair;

import java.util.List;
import java.util.Set;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the artificial intelligence for the {@code Dragon Guard} and {@code Dragon Mage} within the {@code Lair Of Antharas} area.<br>
 * This class manages specific behaviors and logic for NPCs within this zone.
 * @author Trevor The Third
 */
public class DragonGuards extends Script
{
	// NPC
	private static final int DRAGON_GUARD = 22852;
	private static final int DRAGON_MAGE = 22853;
	private static final Set<Integer> DRAGON_GUARDS = Set.of(DRAGON_GUARD, DRAGON_MAGE);
	
	/**
	 * Private constructor for the {@code DragonGuards} class.<br>
	 * This constructor initializes the script by registering various NPC IDs.<br>
	 * It sets up attack behavior for Dragon Guards.
	 */
	private DragonGuards()
	{
		addAttackId(DRAGON_GUARDS);
	}
	
	/**
	 * On attack, calls in nearby Dragon Guards (within 600 range) to join the fight against the attacker.<br>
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
			if ((DRAGON_GUARDS.contains(monster.getId())) && !monster.isDead() && !monster.isInCombat())
			{
				addAttackPlayerDesire(monster, attacker);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code DragonGuards} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new DragonGuards();
	}
}
