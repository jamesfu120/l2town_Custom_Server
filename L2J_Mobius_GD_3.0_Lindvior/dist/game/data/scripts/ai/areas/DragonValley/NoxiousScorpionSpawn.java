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
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code Giant Noxious Scorpion} and {@code Hard Noxious Scorpion} encounter within the {@code DragonValley} area.<br>
 * It covers the power strike the scorpions answer with.
 * @author Trevor The Third, Altur
 */
public class NoxiousScorpionSpawn extends Script
{
	// NPC
	private static final int GIANT_NOXIOUS_SCORPION = 22825;
	private static final int NOXIOUS_SCORPION = 22826;
	private static final int HARD_NOXIOUS_SCORPION = 22861;
	private static final Set<Integer> SCORPIONS = Set.of(GIANT_NOXIOUS_SCORPION, HARD_NOXIOUS_SCORPION, NOXIOUS_SCORPION);
	
	/**
	 * Private constructor for the {@code NoxiousScorpionSpawn} class.<br>
	 * This constructor initializes the script by registering the scorpions.<br>
	 * It sets up attack for these entities.
	 */
	private NoxiousScorpionSpawn()
	{
		addAttackId(SCORPIONS);
	}
	
	/**
	 * Called when this NPC is attacked. If the attacker is valid and this NPC is still alive.<br>
	 * Finds all nearby {@code Scorpion}s within range and joins them to the fight.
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
		
		final List<Monster> nearbyGroup = World.getVisibleObjectsInRange(npc, Monster.class, 800);
		for (Monster monster : nearbyGroup)
		{
			if ((SCORPIONS.contains(monster.getId())) && !monster.isDead() && !monster.isInCombat())
			{
				addAttackPlayerDesire(monster, attacker);
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code NoxiousScorpionSpawn} class.<br>
	 * It initializes a new instance of the {@code NoxiousScorpionSpawn} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new NoxiousScorpionSpawn();
	}
}
