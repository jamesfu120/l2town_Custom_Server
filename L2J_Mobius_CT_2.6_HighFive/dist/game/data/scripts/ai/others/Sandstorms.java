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
package ai.others;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Sandstorm AI, as the retail npc_sandwind class: runs and wanders around its territory and casts Gust on every creature it sees.<br>
 * It never fights otherwise, so the core AI stays disabled. Typhoon's Gust 5434 blows it away (see Typhoon).
 * @author Ectis, Mobius
 */
public class Sandstorms extends Script
{
	// NPCs
	private static final int SANDSTORM = 32350;
	
	// Skills
	private static final SkillHolder GUST = new SkillHolder(5435, 1); // Gust
	
	// Misc
	private static final int WANDER_DELAY = 5000;
	
	/**
	 * Initializes a new instance of the {@code Sandstorms} class.<br>
	 * Registers the spawn and creature-see events of the sandstorm.
	 */
	public Sandstorms()
	{
		addSpawnId(SANDSTORM);
		addCreatureSeeId(SANDSTORM);
	}
	
	/**
	 * Handles the wander timer of a sandstorm.<br>
	 * An idle sandstorm moves to a random point of its territory; the timer stops once the sandstorm is gone.
	 * @param event The name of the event.
	 * @param npc The sandstorm.
	 * @param player Unused.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("WANDER") || (npc == null))
		{
			return;
		}
		
		if (!npc.isSpawned())
		{
			cancelScriptTimer("WANDER", npc);
			return;
		}
		
		if (!npc.isMoving() && !npc.isCastingNow())
		{
			wander(npc);
		}
	}
	
	/**
	 * Called when a sandstorm spawns: the core AI is disabled, the sandstorm runs and starts wandering.
	 * @param npc The sandstorm.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.disableCoreAI(true);
		npc.setRunning();
		startScriptTimer("WANDER", WANDER_DELAY, npc, true);
	}
	
	/**
	 * Called when a sandstorm sees a creature: it casts Gust on it when it can.
	 * @param npc The sandstorm.
	 * @param creature The creature that came into view.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (!creature.isDead() && creature.isAutoAttackable(npc))
		{
			npc.setTarget(creature);
			npc.doCast(GUST.getSkill());
		}
	}
	
	/**
	 * Moves the sandstorm to a random point near it, inside its spawn territory.
	 * @param npc The sandstorm.
	 */
	private void wander(Npc npc)
	{
		final Spawn spawn = npc.getSpawn();
		if (spawn == null)
		{
			return;
		}
		
		final int npcX = npc.getX();
		final int npcY = npc.getY();
		final int npcZ = npc.getZ();
		final int x = npcX + Rnd.get(-NpcConfig.MAX_DRIFT_RANGE, NpcConfig.MAX_DRIFT_RANGE);
		final int y = npcY + Rnd.get(-NpcConfig.MAX_DRIFT_RANGE, NpcConfig.MAX_DRIFT_RANGE);
		if (spawn.hasSpawnTerritory() && !spawn.isInsideSpawnTerritory(x, y))
		{
			return;
		}
		
		npc.getAI().setIntentionMoveTo(GeoEngine.getInstance().getValidLocation(npcX, npcY, npcZ, x, y, npcZ, npc.getInstanceWorld()));
	}
	
	/**
	 * This is the entry point for the {@code Sandstorms} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Sandstorms();
	}
}
