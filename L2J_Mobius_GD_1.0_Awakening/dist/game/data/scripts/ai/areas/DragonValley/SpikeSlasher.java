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

/**
 * This class handles the artificial intelligence for the {@code Spike Slasher} within the {@code DragonValley} area.<br>
 * It covers the low-health minion summoning behavior of this NPC.
 * @author Trevor The Third
 */
public class SpikeSlasher extends Script
{
	// NPC
	private static final int SPIKE_SLASHER = 25723;
	private static final int GEM_DRAGON = 25733;
	
	// Skills
	private static final int SUMMON_SUBORDINATE = 6841;
	
	// Misc
	private static final int SPAWN_COUNT = 3;
	private static final int MIN_ADD_SPAWN = 1;
	private static final int MAX_ADD_SPAWN = 3;
	
	/**
	 * Private constructor for the {@code SpikeSlasher} class.<br>
	 * This constructor initializes the script by registering the {@code Spike Slasher} NPC trigger.<br>
	 */
	private SpikeSlasher()
	{
		addAttackId(SPIKE_SLASHER);
	}
	
	/**
	 * Handles script timer and custom events for spawning minions.<br>
	 * Spawns a {@code Demons' Banquet}s and commands them to attack the target player
	 * @param event the event name
	 * @param npc the NPC handling the event
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("SPAWN_MINIONS") && (npc != null) && !npc.isDead())
		{
			final Playable playable = npc.getVariables().getObject("playable", Playable.class);
			final int spawnCount = SPAWN_COUNT + getRandom(MIN_ADD_SPAWN, MAX_ADD_SPAWN);
			for (int i = 0; i < spawnCount; i++)
			{
				final Npc spawn = addSpawn(GEM_DRAGON, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), true, 0, true);
				addAttackPlayerDesire(spawn, playable);
			}
		}
	}
	
	/**
	 * Handles the logic when a Spike Slasher trigger {@code Npc} is attacked by a {@code Player}.<br>
	 * Once below half health, it will summon a {@code Gem Dragon} minions to attack the attacker.<br>
	 * Once below fourth health, it will summon {@code Gem Dragon} minions again to attack the attacker.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final int valSpikeSlasher = npc.getScriptValue();
		if (valSpikeSlasher >= 2)
		{
			return;
		}
		
		if (npc.getCurrentHp() > (npc.getMaxHp() / 2))
		{
			return;
		}
		
		if ((valSpikeSlasher == 1) && (npc.getCurrentHp() > (npc.getMaxHp() / 4)))
		{
			return;
		}
		npc.setScriptValue(valSpikeSlasher + 1);
		
		npc.getVariables().set("playable", attacker);
		npc.setScriptValue(valSpikeSlasher + 1);
		npc.setTarget(npc);
		npc.doCast(SkillData.getInstance().getSkill(SUMMON_SUBORDINATE, 1));
		startScriptTimer("SPAWN_MINIONS", 5000, npc);
	}
	
	/**
	 * This is the main entry point for the {@code SpikeSlasher} class.<br>
	 * It initializes a new instance of the {@code SpikeSlasher} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SpikeSlasher();
	}
}
