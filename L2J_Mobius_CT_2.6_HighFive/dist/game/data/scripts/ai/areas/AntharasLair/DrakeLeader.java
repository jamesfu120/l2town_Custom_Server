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

import java.util.ArrayList;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;

/**
 * This class handles the artificial intelligence for the {@code Drake Leader} encounter within the {@code Antharas' Lair} area.<br>
 * Every leader is born with four privates: a patrol leader takes two {@code Drake Warrior} and rolls the other two, a leader without a route rolls all four among {@code Drake Warrior}, {@code Drake Scout} and {@code Drake Mage}.<br>
 * The privates follow their leader and, once he dies, leave as soon as they are out of combat.
 * @author Trevor The Third, Altur
 */
public class DrakeLeader extends Script
{
	// NPCs
	private static final int DRAKE_LEADER = 22848;
	private static final int DRAKE_WARRIOR = 22849;
	private static final int DRAKE_SCOUT = 22850;
	private static final int DRAKE_MAGE = 22851;
	private static final int[] PRIVATES =
	{
		DRAKE_WARRIOR,
		DRAKE_SCOUT,
		DRAKE_MAGE
	};
	
	// Skills
	private static final int POWERFUL_RAGE = 6818;
	private static final int ENHANCE_PHYSICAL_DEFENCE = 6820;
	
	// Misc
	private static final double TRIGGER_HP_THRESHOLD = 0.60;
	private static final int SKILL_USE_CHANCE_PERCENT = 1;
	private static final int USE_SKILL_PERCENT = 30;
	private static final int PRIVATE_COUNT = 4;
	private static final int PATROL_WARRIORS = 2;
	private static final int PRIVATE_CHECK_DELAY = 10000;
	
	/**
	 * Private constructor for the {@code Drake Leader} class.<br>
	 * This constructor initializes the script by registering the {@code Drake Leader} NPC triggers.<br>
	 */
	private DrakeLeader()
	{
		addSpawnId(DRAKE_LEADER);
		addAttackId(DRAKE_LEADER);
		addKillId(DRAKE_LEADER);
	}
	
	/**
	 * Handles the script timers: the privates of a fresh leader and the departure of the privates of a dead one.
	 * @param event the timer name
	 * @param npc the NPC handling the event
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		if (event.equals("SPAWN_PRIVATES"))
		{
			if (npc.getScriptValue() > 0)
			{
				return;
			}
			
			npc.setScriptValue(1);
			final Monster leader = npc.asMonster();
			int spawned = 0;
			// Only the leaders walking a route, isTargeted answers by npc id and every Drake Leader shares it.
			if (WalkingTaskManager.getInstance().isOnWalk(npc))
			{
				// A patrol leader always takes two warriors, the rest is rolled like everywhere else.
				for (int i = 0; i < PATROL_WARRIORS; i++)
				{
					MinionList.spawnMinion(leader, DRAKE_WARRIOR);
				}
				
				spawned = PATROL_WARRIORS;
			}
			
			for (int i = spawned; i < PRIVATE_COUNT; i++)
			{
				MinionList.spawnMinion(leader, PRIVATES[getRandom(PRIVATES.length)]);
			}
		}
		else if (event.equals("PRIVATE_CHECK"))
		{
			// A private whose leader died looks around every ten seconds and leaves when nobody fights it.
			if (npc.isInCombat())
			{
				startScriptTimer("PRIVATE_CHECK", PRIVATE_CHECK_DELAY, npc);
			}
			else
			{
				npc.deleteMe();
			}
		}
	}
	
	/**
	 * Handles the logic when a Drake Leader trigger {@code Npc} is attacked by a {@code Player}.<br>
	 * Once below health threshold, it will use skill.<br>
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.getCurrentHp() > (npc.getMaxHp() * TRIGGER_HP_THRESHOLD))
		{
			return;
		}
		
		useSkill(npc, POWERFUL_RAGE, ENHANCE_PHYSICAL_DEFENCE, SKILL_USE_CHANCE_PERCENT, USE_SKILL_PERCENT);
	}
	
	/**
	 * Detaches the privates of a dead leader so that his decay does not remove them, and lets each one decide when to leave.
	 * @param npc the dead leader
	 * @param killer the killer
	 * @param isSummon whether the killer is a summon
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Monster leader = npc.asMonster();
		if (!leader.hasMinions())
		{
			return;
		}
		
		// A copy, dropping a minion changes the list.
		for (Monster minion : new ArrayList<>(leader.getMinionList().getSpawnedMinions()))
		{
			// Dropped from the leader without a respawn: the leader forgets it and it forgets the leader.
			leader.getMinionList().onMinionDie(minion, 0);
			startScriptTimer("PRIVATE_CHECK", PRIVATE_CHECK_DELAY, minion);
		}
	}
	
	/**
	 * Starts a half-second timer for the privates when the leader spawns, so a patrol leader is already on its route.
	 * @param npc the newly spawned {@code Npc}.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("SPAWN_PRIVATES", 500, npc);
	}
	
	/**
	 * Attempts to cast a skill on self with double-chance validation.
	 * @param npc the NPC casting the skill; skipped if null, dead, or already casting
	 * @param skillFirst the first skill ID to cast
	 * @param skillSecond the second skill ID to cast
	 * @param skillUseChance overall chance (0 to 100) the skill attempt proceeds
	 * @param useSkill secondary chance (0 to 100) the skill is actually cast
	 */
	private synchronized void useSkill(Npc npc, int skillFirst, int skillSecond, int skillUseChance, int useSkill)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		if (npc.isCastingNow())
		{
			return;
		}
		
		if (getRandom(100) > skillUseChance)
		{
			return;
		}
		
		if (getRandom(100) <= useSkill)
		{
			npc.setTarget(npc);
			if (getRandomBoolean())
			{
				npc.doCast(SkillData.getInstance().getSkill(skillFirst, 1));
			}
			else
			{
				npc.doCast(SkillData.getInstance().getSkill(skillSecond, 1));
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code DrakeLeader} class.<br>
	 * It initializes a new instance of the {@code DrakeLeader} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DrakeLeader();
	}
}
