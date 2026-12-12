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
package ai.areas.Hellbound.AI;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.DatabaseSpawnManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the artificial intelligence for the {@code Typhoon} mob.<br>
 * It defines the behaviors and logic for this specific entity within the Hellbound area.
 * @author GKR, Mobius
 */
public class Typhoon extends Script
{
	// NPCs
	private static final int TYPHOON = 25539;
	private static final int SANDSTORM = 32350;
	
	// Skills
	private static final SkillHolder STORM = new SkillHolder(5434, 1); // Gust
	private static final int STORM_RANGE = 300;
	
	/**
	 * Initializes the {@code Typhoon} AI script.<br>
	 * Registers necessary event IDs for the NPC.<br>
	 * Sets up initial behavior if a valid boss is found.
	 */
	public Typhoon()
	{
		addAggroRangeEnterId(TYPHOON);
		addSpawnId(TYPHOON);
		addSpellFinishedId(TYPHOON);
		
		final Npc boss = DatabaseSpawnManager.getInstance().getNpcs().get(TYPHOON);
		if (boss != null)
		{
			onSpawn(boss);
		}
	}
	
	/**
	 * Handles specific events for the {@code Typhoon} AI.<br>
	 * This method checks if the {@code event} is "CAST".<br>
	 * If true, it triggers a skill and starts a timer.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("CAST") && (npc != null) && !npc.isDead())
		{
			npc.doCast(STORM.getSkill());
			startScriptTimer("CAST", 5000, npc);
		}
	}
	
	/**
	 * This method triggers when an entity enters the aggro range of a {@code Npc}.<br>
	 * It handles specific behaviors for both players and summons.<br>
	 * The NPC will cast its storm skill upon detection.
	 * @param npc The {@code Npc} that is detecting the target.
	 * @param player The {@code Player} who entered the range.
	 * @param isSummon A boolean indicating if the target is a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		npc.doCast(STORM.getSkill());
	}
	
	/**
	 * This method is called when an {@code Npc} is first spawned.<br>
	 * It initializes the quest timer for the entity.
	 * @param npc The {@code Npc} instance that was just created.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("CAST", 5000, npc);
	}
	
	/**
	 * Called when Typhoon finishes a skill: its Gust blows away the sandstorms it reaches (retail sandstorm AI despawns on 5434).
	 * @param npc Typhoon.
	 * @param player The target player, if any.
	 * @param skill The finished skill.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill.getId() != STORM.getSkillId())
		{
			return;
		}
		
		for (Npc sandstorm : World.getVisibleObjectsInRange(npc, Npc.class, STORM_RANGE))
		{
			if (sandstorm.getId() == SANDSTORM)
			{
				sandstorm.deleteMe();
			}
		}
	}
}
