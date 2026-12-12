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

import java.util.ArrayList;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;

/**
 * Handles the artificial intelligence for the {@code Batwing Drake} within the {@code Dragon Valley} area.<br>
 * The sixth {@code Vampiric Claw} it lands and every fifth one after it bring a {@code Parasitic Leech} to its side, ten in its whole life.<br>
 * Every fifth leech call makes the leeches around blast themselves and the drake detonate on its target.
 * @author Trevor The Third, Altur
 */
public class BatwingDrake extends Script
{
	// NPCs
	private static final int BATWING_DRAKE = 22827;
	private static final int PARASITIC_LEECH = 22828;
	
	// Skills
	private static final int VAMPIRIC_CLAW = 6866;
	private static final SkillHolder DETONATE = new SkillHolder(6869, 1);
	private static final SkillHolder SELF_DESTRUCTION = new SkillHolder(6872, 1);
	
	// Misc
	private static final int CLAWS_BETWEEN_LEECHES = 5;
	private static final int MAX_LEECHES = 10;
	private static final int LEECH_CALLS_PER_BLAST = 5;
	private static final int BLAST_RANGE = 1000;
	private static final int LEECH_DEATH_DELAY = 1000; // After the self destruction cast.
	
	/**
	 * Private constructor for the {@code BatwingDrake} class.<br>
	 * This constructor initializes the script by registering the {@code Batwing Drake} NPC trigger.<br>
	 */
	private BatwingDrake()
	{
		addSpellFinishedId(BATWING_DRAKE);
		addSpawnId(PARASITIC_LEECH);
	}
	
	/**
	 * A leech that blasted itself falls once the cast is over.
	 * @param event the timer name
	 * @param npc the leech
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("LEECH_DEATH") && (npc != null) && !npc.isDead())
		{
			npc.doDie(npc);
		}
	}
	
	/**
	 * Counts the vampiric claws of the drake: every fifth one calls a leech and every fifth call ends in a blast.
	 * @param npc the drake that finished the cast
	 * @param player the player it cast on
	 * @param skill the skill cast
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill.getId() != VAMPIRIC_CLAW)
		{
			return;
		}
		
		final NpcVariables variables = npc.getVariables();
		final int claws = variables.getInt("CLAWS") + 1;
		if (claws <= CLAWS_BETWEEN_LEECHES)
		{
			variables.set("CLAWS", claws);
			return;
		}
		
		// The claw that calls the leech counts for the next one.
		variables.set("CLAWS", 1);
		final Monster drake = npc.asMonster();
		final int leeches = variables.getInt("LEECHES");
		if (leeches < MAX_LEECHES)
		{
			MinionList.spawnMinion(drake, PARASITIC_LEECH);
			variables.set("LEECHES", leeches + 1);
		}
		
		final int calls = variables.getInt("LEECH_CALLS") + 1;
		if (calls < LEECH_CALLS_PER_BLAST)
		{
			variables.set("LEECH_CALLS", calls);
			return;
		}
		
		variables.set("LEECH_CALLS", 0);
		if (drake.hasMinions())
		{
			final Skill selfDestruction = SELF_DESTRUCTION.getSkill();
			for (Monster leech : new ArrayList<>(drake.getMinionList().getSpawnedMinions()))
			{
				if (leech.isDead() || !leech.isInsideRadius3D(drake, BLAST_RANGE))
				{
					continue;
				}
				
				// A moving attackable refuses a cast, the leech stops where it stands like its retail desire does.
				leech.stopMove(null);
				leech.doCast(selfDestruction);
				startScriptTimer("LEECH_DEATH", selfDestruction.getHitTime() + LEECH_DEATH_DELAY, leech);
			}
		}
		
		npc.stopMove(null);
		npc.setTarget(player);
		npc.doCast(DETONATE.getSkill());
	}
	
	/**
	 * Shows the summon animation for a newly spawned leech.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setShowSummonAnimation(true);
	}
	
	/**
	 * Main entry point for the BatwingDrake script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new BatwingDrake();
	}
}
