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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class defines the artificial intelligence behavior for the {@code ShadowSummoner} NPC.<br>
 * It handles how the entity interacts with players and other creatures in the game world.
 * @author Zoey76
 * @since 2.6.0.0
 */
public class ShadowSummoner extends Script
{
	// NPCs
	private static final int SHADOW_SUMMONER = 25722;
	private static final int DEMONS_BANQUET_1 = 25730;
	private static final int DEMONS_BANQUET_2 = 25731;
	
	// Skills
	private static final SkillHolder SUMMON_SKELETON = new SkillHolder(6835, 1);
	
	// Variables
	private static final String LOW_HP_FLAG = "LOW_HP_FLAG";
	private static final String LIMIT_FLAG = "LIMIT_FLAG";
	
	// Timers
	private static final String SUMMON_TIMER = "SUMMON_TIMER";
	private static final String FEED_TIMER = "FEED_TIMER";
	private static final String LIMIT_TIMER = "LIMIT_TIMER";
	private static final String DELAY_TIMER = "DELAY_TIMER";
	
	// Misc
	private static final int MAX_CHASE_DIST = 2500;
	private static final double MIN_HP_PERCENTAGE = 0.25;
	
	/**
	 * Initializes a new instance of the {@code ShadowSummoner} class.<br>
	 * This constructor registers the required attack and vision IDs for the NPC.
	 */
	public ShadowSummoner()
	{
		addAttackId(SHADOW_SUMMONER);
		addCreatureSeeId(SHADOW_SUMMONER);
	}
	
	/**
	 * Handles specific script events for the {@code ShadowSummoner}.<br>
	 * It manages timers for summoning, feeding, and limiting actions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (npc.isDead())
		{
			return;
		}
		
		if (SUMMON_TIMER.equals(event))
		{
			if (!npc.getVariables().getBoolean(LIMIT_FLAG, false))
			{
				startScriptTimer(DELAY_TIMER, 5000, npc, player);
				startScriptTimer(SUMMON_TIMER, 30000, npc, player);
			}
		}
		else if (FEED_TIMER.equals(event))
		{
			if (!npc.getVariables().getBoolean(LIMIT_FLAG, false))
			{
				npc.getAI().setIntentionAttack(player);
				startScriptTimer(FEED_TIMER, 30000, npc, player);
			}
		}
		else if (LIMIT_TIMER.equals(event))
		{
			npc.getVariables().set(LIMIT_FLAG, true);
		}
		else if (DELAY_TIMER.equals(event))
		{
			addSkillCastDesire(npc, npc, SUMMON_SKELETON, 99999);
			final Npc demonsBanquet = addSpawn(getRandom(2) < 1 ? DEMONS_BANQUET_1 : DEMONS_BANQUET_2, npc.getX() + 150, npc.getY() + 150, npc.getZ(), npc.getHeading(), false, 0);
			addAttackDesire(demonsBanquet, player, 10000);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * It checks if the {@code Npc} needs to teleport back to its spawn point.<br>
	 * It also triggers specific timers if the {@code Npc} health falls below a threshold.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Spawn spawn = npc.getSpawn();
		if (LocationUtil.calculateDistance(npc, spawn, false, false) > MAX_CHASE_DIST)
		{
			npc.teleToLocation(spawn.getX(), spawn.getY(), spawn.getZ());
		}
		
		if ((npc.getCurrentHp() < (npc.getMaxHp() * MIN_HP_PERCENTAGE)) && !npc.getVariables().getBoolean(LOW_HP_FLAG, false))
		{
			npc.getVariables().set(LOW_HP_FLAG, true);
			startScriptTimer(SUMMON_TIMER, 1000, npc, attacker);
			startScriptTimer(FEED_TIMER, 30000, npc, attacker);
			startScriptTimer(LIMIT_TIMER, 600000, npc, attacker);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the target is a specific non-player entity.<br>
	 * If it matches, the NPC clears its aggro list and targets the creature with high priority.
	 * @param npc The {@code Npc} that spotted the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (!creature.isPlayer() && (creature.getId() == DEMONS_BANQUET_2))
		{
			npc.asAttackable().clearAggroList();
			addAttackDesire(npc, creature, 99999);
		}
	}
	
	/**
	 * This is the entry point for the {@code ShadowSummoner} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ShadowSummoner();
	}
}
