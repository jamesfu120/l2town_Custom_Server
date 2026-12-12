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
package ai.areas.Gracia.instances.HallOfSufferingAttack;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q00694_BreakThroughTheHallOfSuffering.Q00694_BreakThroughTheHallOfSuffering;

/**
 * Handles the logic for the attack sequence within the Hall of Suffering instance.<br>
 * This script manages NPC behaviors and environmental interactions during the encounter.
 */
public class HallOfSufferingAttack extends Script
{
	private static final int INSTANCEID = 115;
	private static final boolean debug = false;
	
	// NPCs
	private static final int MOUTHOFEKIMUS = 32537;
	private static final int TEPIOS = 32530;
	
	// mobs
	private static final int KLODEKUS = 25665;
	private static final int KLANIKUS = 25666;
	private static final int TUMOR_ALIVE = 18704;
	private static final int TUMOR_DEAD = 32531;
	
	// @formatter:off
	private static final int[] ENTER_TELEPORT = {-187567,205570,-9538};
	private static final int[] TUMOR_MOBIDS = {22509,22510,22511,22512,22513,22514,22515};
	private static final int[] TWIN_MOBIDS = {22509,22510,22511,22512,22513};
	
	// Doors/Walls/Zones
	private static final int[][] ROOM_1_MOBS =
	{
		{22509, -186296, 208200, -9544}, {22509, -186161, 208345, -9544}, {22509, -186296, 208403, -9544},
		{22510, -186107, 208113, -9528}, {22510, -186350, 208200, -9544}
	};
	private static final int[][] ROOM_2_MOBS =
	{
		{22511, -184433, 210953, -9536}, {22511, -184406, 211301, -9536}, {22509, -184541, 211272, -9544},
		{22510, -184244, 211098, -9536}, {22510, -184352, 211243, -9536}, {22510, -184298, 211330, -9528}
	};
	private static final int[][] ROOM_3_MOBS =
	{
		{22512, -182611, 213984, -9520}, {22512, -182908, 214071, -9520}, {22512, -182962, 213868, -9512},
		{22509, -182881, 213955, -9512}, {22511, -182827, 213781, -9504}, {22511, -182530, 213984, -9528},
		{22510, -182935, 213723, -9512}, {22510, -182557, 213868, -9520}
	};
	private static final int[][] ROOM_4_MOBS =
	{
		{22514, -180958, 216860, -9544}, {22514, -181012, 216628, -9536}, {22514, -181120, 216715, -9536},
		{22513, -180661, 216599, -9536}, {22513, -181039, 216599, -9536}, {22511, -180715, 216599, -9536},
		{22511, -181012, 216889, -9536}, {22512, -180931, 216918, -9536}, {22512, -180742, 216628, -9536}
	};
	private static final int[][] ROOM_5_MOBS =
	{
		{22512, -177372, 217854, -9536}, {22512, -177237, 218140, -9536}, {22512, -177021, 217647, -9528},
		{22513, -177372, 217792, -9544}, {22513, -177372, 218053, -9536}, {22514, -177291, 217734, -9544},
		{22514, -177264, 217792, -9544}, {22514, -177264, 218053, -9536}, {22515, -177156, 217792, -9536},
		{22515, -177075, 217647, -9528}
	};
	private static final int[][] TUMOR_SPAWNS =
	{
		{-186327,208286,-9544},{-184429,211155,-9544},{-182811,213871,-9496},
		{-181039,216633,-9528},{-177264,217760,-9544}
	};
	private static final int[][] TWIN_SPAWNS = {{25665,-173727,218169,-9536},{25666,-173727,218049,-9536}};
	private static final int[] TEPIOS_SPAWN = {-173727,218109,-9536};
	// @formatter:on
	
	private static final int BOSS_INVUL_TIME = 30000;
	private static final int BOSS_MINION_SPAWN_TIME = 60000;
	private static final int BOSS_RESSURECT_TIME = 20000;
	
	private static final int INSTANCEPENALTY = 24;
	
	/**
	 * Initializes the {@code HallOfSufferingAttack} script.<br>
	 * This constructor registers all necessary NPCs and IDs for the instance.<br>
	 * It sets up starting points, talkable entities, and kill conditions.
	 */
	public HallOfSufferingAttack()
	{
		addStartNpc(MOUTHOFEKIMUS);
		addStartNpc(TEPIOS);
		addTalkId(MOUTHOFEKIMUS);
		addTalkId(TEPIOS);
		
		addKillId(TUMOR_ALIVE);
		addKillId(KLODEKUS);
		addKillId(KLANIKUS);
		
		addAttackId(KLODEKUS);
		addAttackId(KLANIKUS);
		
		addSkillSeeId(TUMOR_MOBIDS);
		addKillId(TUMOR_MOBIDS);
	}
	
	/**
	 * Handles specific script events for the Hall of Suffering instance.<br>
	 * This method manages boss spawning, twin separation logic, and resurrection mechanics.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} associated with the current action.
	 * @param player The {@code Player} involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (event.equalsIgnoreCase("spawnBossGuards"))
			{
				final StatSet params = world.getParameters();
				if (!params.getObject("klanikus", Npc.class).isInCombat() && !params.getObject("klodekus", Npc.class).isInCombat())
				{
					world.setParameter("isBossesAttacked", false);
					return;
				}
				
				final int npcInstanceId = npc.getInstanceId();
				Npc mob = addSpawn(getRandomEntry(TWIN_MOBIDS), TWIN_SPAWNS[0][1], TWIN_SPAWNS[0][2], TWIN_SPAWNS[0][3], 0, false, 0, false, npcInstanceId);
				mob.asAttackable().addDamageHate(npc.asAttackable().getMostHated(), 0, 1);
				if (getRandom(100) < 33)
				{
					mob = addSpawn(getRandomEntry(TWIN_MOBIDS), TWIN_SPAWNS[1][1], TWIN_SPAWNS[1][2], TWIN_SPAWNS[1][3], 0, false, 0, false, npcInstanceId);
					mob.asAttackable().addDamageHate(npc.asAttackable().getMostHated(), 0, 1);
				}
				
				startScriptTimer("spawnBossGuards", BOSS_MINION_SPAWN_TIME, npc);
			}
			else if (event.equalsIgnoreCase("isTwinSeparated"))
			{
				final StatSet params = world.getParameters();
				final Npc klanikus = params.getObject("klanikus", Npc.class);
				final Npc klodekus = params.getObject("klodekus", Npc.class);
				if (LocationUtil.checkIfInRange(500, klanikus, klodekus, false))
				{
					klanikus.setInvul(false);
					klodekus.setInvul(false);
				}
				else
				{
					klanikus.setInvul(true);
					klodekus.setInvul(true);
				}
				
				startScriptTimer("isTwinSeparated", 10000, npc);
			}
			else if (event.equalsIgnoreCase("ressurectTwin"))
			{
				final Skill skill = SkillData.getInstance().getSkill(5824, 1);
				final StatSet params = world.getParameters();
				final Npc klanikus = params.getObject("klanikus", Npc.class);
				final Npc aliveTwin = (klanikus == npc ? params.getObject("klodekus", Npc.class) : klanikus);
				npc.doRevive();
				npc.doCast(skill);
				npc.setCurrentHp(aliveTwin.getCurrentHp());
				
				// get most hated of other boss
				final Creature hated = aliveTwin.asMonster().getMostHated();
				if (hated != null)
				{
					npc.getAI().notifyActionAggression(hated, 1000);
				}
				
				aliveTwin.setInvul(true); // make other boss invul
				startScriptTimer("uninvul", BOSS_INVUL_TIME, aliveTwin);
			}
			else if (event.equals("uninvul"))
			{
				npc.setInvul(false);
			}
		}
	}
	
	/**
	 * Verifies if the {@code Player} meets all requirements to enter the instance.<br>
	 * Checks for party membership, leader status, level range, proximity, and quest progress.<br>
	 * Returns {@code true} if all conditions are met or if the player is a GM.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if entry is allowed, {@code false} otherwise.
	 */
	private boolean checkConditions(Player player)
	{
		if (debug || player.isGM())
		{
			return true;
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
			return false;
		}
		
		if (party.getLeader() != player)
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return false;
		}
		
		for (Player partyMember : party.getMembers())
		{
			final int level = partyMember.getLevel();
			if ((level < 75) || (level > 82))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				party.broadcastPacket(sm);
				return false;
			}
			
			if (!LocationUtil.checkIfInRange(1000, player, partyMember, true))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(partyMember);
				party.broadcastPacket(sm);
				return false;
			}
			
			if (System.currentTimeMillis() < InstanceManager.getInstance().getInstanceTime(partyMember, INSTANCEID))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_MAY_NOT_RE_ENTER_YET);
				sm.addPcName(partyMember);
				party.broadcastPacket(sm);
				return false;
			}
			
			final QuestState qs = partyMember.getQuestState(Q00694_BreakThroughTheHallOfSuffering.class.getSimpleName());
			if ((qs == null) || !qs.isCond(1))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_QUEST_REQUIREMENT_IS_NOT_SUFFICIENT_AND_CANNOT_BE_ENTERED);
				sm.addPcName(partyMember);
				party.broadcastPacket(sm);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Moves a {@code Player} to a specific location within an instance.<br>
	 * This method updates the player's instance and coordinates.
	 * @param player The {@code Player} object to move.
	 * @param coords An array containing the new X, Y, and Z coordinates.
	 * @param world The target {@code Instance}.
	 */
	private void teleportPlayer(Player player, int[] coords, Instance world)
	{
		player.teleToLocation(coords[0], coords[1], coords[2], world);
	}
	
	/**
	 * Handles the logic for a player entering the Hall of Suffering Attack instance.<br>
	 * It checks if the player is already in an instance and validates entry conditions.<br>
	 * If valid, it creates a new {@code Instance} and teleports the player and their party.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @param coords The destination coordinates for teleportation.
	 */
	protected void enterInstance(Player player, int[] coords)
	{
		// Check for existing instances for this player.
		Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		
		// Existing instance.
		if (world != null)
		{
			if (world.getTemplateId() != INSTANCEID)
			{
				player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
				return;
			}
			
			teleportPlayer(player, coords, world);
			return;
		}
		
		if (checkConditions(player))
		{
			world = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(INSTANCEID), player);
			world.setParameter("npcList", new HashMap<>());
			world.setParameter("storeTime0", System.currentTimeMillis());
			LOGGER.info("Hall Of Suffering Attack started " + INSTANCEID + " Instance: " + world.getId() + " created by player: " + player.getName());
			runTumors(world);
			
			final Party party = player.getParty();
			if (party == null)
			{
				teleportPlayer(player, coords, world);
				world.addAllowed(player);
			}
			else
			{
				for (Player partyMember : party.getMembers())
				{
					teleportPlayer(partyMember, coords, world);
					world.addAllowed(partyMember);
				}
			}
		}
	}
	
	/**
	 * Checks if all required NPCs have been defeated in the instance.<br>
	 * It updates the status of the current {@code mob} in the {@code world}.<br>
	 * Returns {@code true} only if every NPC in the list is dead.
	 * @param mob The {@code Npc} that was just interacted with or killed.
	 * @param world The {@code Instance} containing the progress data.
	 * @return {@code true} if all mobs are defeated, {@code false} otherwise.
	 */
	protected boolean checkKillProgress(Npc mob, Instance world)
	{
		final Map<Npc, Boolean> npcList = world.getParameters().getMap("npcList", Npc.class, Boolean.class);
		if (npcList.containsKey(mob))
		{
			npcList.put(mob, true);
		}
		
		for (boolean isDead : npcList.values())
		{
			if (!isDead)
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Retrieves the mob spawn data for a specific room.<br>
	 * This method returns the coordinates based on the provided room index.
	 * @param room The unique identifier of the room to fetch spawns for.
	 * @return A 2D array containing the spawn coordinates, or an empty array if not found.
	 */
	protected int[][] getRoomSpawns(int room)
	{
		switch (room)
		{
			case 0:
			{
				return ROOM_1_MOBS;
			}
			case 1:
			{
				return ROOM_2_MOBS;
			}
			case 2:
			{
				return ROOM_3_MOBS;
			}
			case 3:
			{
				return ROOM_4_MOBS;
			}
			case 4:
			{
				return ROOM_5_MOBS;
			}
			default:
			{
				return new int[][] {};
			}
		}
	}
	
	/**
	 * Spawns the tumor mobs for the current room.<br>
	 * This method handles both regular spawns and the specific tumor boss.<br>
	 * It updates the {@code Instance} status after spawning.
	 * @param world The {@code Instance} where mobs will be added.
	 */
	protected void runTumors(Instance world)
	{
		final Map<Npc, Boolean> npcList = world.getParameters().getMap("npcList", Npc.class, Boolean.class);
		final int status = world.getStatus();
		final int instanceId = world.getId();
		for (int[] mob : getRoomSpawns(status))
		{
			npcList.put(addSpawn(mob[0], mob[1], mob[2], mob[3], 0, false, 0, false, instanceId), false);
		}
		
		final Npc mob = addSpawn(TUMOR_ALIVE, TUMOR_SPAWNS[status][0], TUMOR_SPAWNS[status][1], TUMOR_SPAWNS[status][2], 0, false, 0, false, instanceId);
		mob.disableCoreAI(true);
		mob.setImmobilized(true);
		mob.setCurrentHp(mob.getMaxHp() * 0.5);
		npcList.put(mob, false);
		world.incStatus();
	}
	
	/**
	 * Handles the spawning logic for the Twins in the instance.<br>
	 * This method updates the status and adds {@code klodekus} and {@code klanikus} to the world.<br>
	 * It also sets both NPCs to be immortal.
	 * @param world The {@code Instance} where the twins will be spawned.
	 */
	protected void runTwins(Instance world)
	{
		world.incStatus();
		final int instanceId = world.getId();
		final Npc klodekus = addSpawn(TWIN_SPAWNS[0][0], TWIN_SPAWNS[0][1], TWIN_SPAWNS[0][2], TWIN_SPAWNS[0][3], 0, false, 0, false, instanceId);
		final Npc klanikus = addSpawn(TWIN_SPAWNS[1][0], TWIN_SPAWNS[1][1], TWIN_SPAWNS[1][2], TWIN_SPAWNS[1][3], 0, false, 0, false, instanceId);
		klanikus.setUndying(true);
		klodekus.setUndying(true);
		world.setParameter("klodekus", klodekus);
		world.setParameter("klanikus", klanikus);
	}
	
	/**
	 * Handles the death logic for a boss {@code Npc}.<br>
	 * This method sets the health to zero and stops all active actions.<br>
	 * It also notifies the AI and updates the status for all players.
	 * @param boss The {@code Npc} instance that is dying.
	 */
	protected void bossSimpleDie(Npc boss)
	{
		// killing is only possible one time
		synchronized (this)
		{
			if (boss.isDead())
			{
				return;
			}
			
			// now reset currentHp to zero
			boss.setCurrentHp(0);
			boss.setDead(true);
		}
		
		// Set target to null and cancel Attack or Cast
		boss.setTarget(null);
		
		// Stop movement
		boss.stopMove(null);
		
		// Stop HP/MP/CP Regeneration task
		boss.getStatus().stopHpMpRegeneration();
		
		boss.stopAllEffectsExceptThoseThatLastThroughDeath();
		
		// Send the Server->Client packet StatusUpdate with current HP and MP to all other Player to inform
		boss.broadcastStatusUpdate();
		
		// Notify Creature AI
		boss.getAI().notifyActionDeath();
		
		// if (boss.getWorldRegion() != null)
		// {
		// boss.getWorldRegion().onDeath(boss);
		// }
	}
	
	/**
	 * This method handles logic when an {@code Npc} sees a skill cast by a {@code Player}.<br>
	 * It checks if the {@code Skill} provides healing or health rebalance effects.<br>
	 * If it does, it calculates hate based on the effect point and applies it to the {@code Npc}.
	 * @param npc The {@code Npc} that sees the skill.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param targets A list of {@code WorldObject} targets affected by the skill.
	 * @param isSummon A boolean indicating if the action is a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		if (skill.hasEffectType(EffectType.REBALANCE_HP, EffectType.HEAL))
		{
			int hate = 2 * skill.getEffectPoint();
			if (hate < 2)
			{
				hate = 1000;
			}
			
			npc.asAttackable().addDamageHate(caster, 0, hate);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method triggers instance restrictions and boss resurrection mechanics.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (!world.getParameters().getBoolean("isBossesAttacked", false))
			{
				world.setParameter("isBossesAttacked", true);
				final Calendar reenter = Calendar.getInstance();
				reenter.add(Calendar.HOUR, INSTANCEPENALTY);
				
				final SystemMessage sm = new SystemMessage(SystemMessageId.INSTANT_ZONE_S1_S_ENTRY_HAS_BEEN_RESTRICTED_YOU_CAN_CHECK_THE_NEXT_POSSIBLE_ENTRY_TIME_BY_USING_THE_COMMAND_INSTANCEZONE);
				sm.addInstanceName(INSTANCEID);
				
				// Set instance reenter time for all allowed players.
				for (Player player : world.getAllowed())
				{
					if (player != null)
					{
						InstanceManager.getInstance().setReenterPenalty(player.getObjectId(), INSTANCEID, reenter.getTimeInMillis());
						if (player.isOnline())
						{
							player.sendPacket(sm);
						}
					}
				}
				
				startScriptTimer("spawnBossGuards", BOSS_MINION_SPAWN_TIME, npc);
				startScriptTimer("isTwinSeparated", 10000, npc);
			}
			else if (damage >= npc.getCurrentHp())
			{
				final StatSet params = world.getParameters();
				final Npc klanikus = params.getObject("klanikus", Npc.class);
				final Npc klodekus = params.getObject("klodekus", Npc.class);
				if (klanikus.isDead())
				{
					klanikus.setDead(false);
					klanikus.doDie(attacker);
					klodekus.doDie(attacker);
				}
				else if (klodekus.isDead())
				{
					klodekus.setDead(false);
					klodekus.doDie(attacker);
					klanikus.doDie(attacker);
				}
				else
				{
					bossSimpleDie(npc);
					startScriptTimer("ressurectTwin", BOSS_RESSURECT_TIME, npc);
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles special logic for spawning new entities and updating the instance status.<br>
	 * The method checks if the kill progress meets specific requirements to trigger events.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates whether the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			final int npcId = npc.getId();
			if (npcId == TUMOR_ALIVE)
			{
				npc.deleteMe();
				addSpawn(TUMOR_DEAD, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), false, 0, false, npc.getInstanceId());
			}
			
			final StatSet params = world.getParameters();
			final int worldStatus = world.getStatus();
			if (worldStatus < 5)
			{
				if (checkKillProgress(npc, world))
				{
					runTumors(world);
				}
			}
			else if (worldStatus == 5)
			{
				if (checkKillProgress(npc, world))
				{
					runTwins(world);
				}
			}
			else if (((worldStatus == 6) && ((npcId == KLODEKUS) || (npcId == KLANIKUS))) //
				&& (params.getObject("klanikus", Npc.class).isDead() && params.getObject("klodekus", Npc.class).isDead()))
			{
				world.incStatus();
				world.setParameter("storeTime1", System.currentTimeMillis());
				
				final long finishDiff = params.getLong("storeTime1") - params.getLong("storeTime0");
				if (finishDiff < 1260000)
				{
					world.setParameter("tag", 13777);
				}
				else if (finishDiff < 1380000)
				{
					world.setParameter("tag", 13778);
				}
				else if (finishDiff < 1500000)
				{
					world.setParameter("tag", 13779);
				}
				else if (finishDiff < 1620000)
				{
					world.setParameter("tag", 13780);
				}
				else if (finishDiff < 1740000)
				{
					world.setParameter("tag", 13781);
				}
				else if (finishDiff < 1860000)
				{
					world.setParameter("tag", 13782);
				}
				else if (finishDiff < 1980000)
				{
					world.setParameter("tag", 13783);
				}
				else if (finishDiff < 2100000)
				{
					world.setParameter("tag", 13784);
				}
				else if (finishDiff < 2220000)
				{
					world.setParameter("tag", 13785);
				}
				else
				{
					world.setParameter("tag", 13786);
				}
				
				world.setParameter("klanikus", null);
				world.setParameter("klodekus", null);
				cancelScriptTimers("ressurectTwin");
				cancelScriptTimers("spawnBossGuards");
				cancelScriptTimers("isTwinSeparated");
				addSpawn(TEPIOS, TEPIOS_SPAWN[0], TEPIOS_SPAWN[1], TEPIOS_SPAWN[2], 0, false, 0, false, world.getId());
				
				for (Player killer : world.getAllowed())
				{
					if (killer != null)
					{
						killer.sendPacket(new ExSendUIEvent(killer, true, true, 0, 0, ""));
					}
				}
				
				world.setDuration(5);
			}
		}
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method checks if the {@code Npc} is the specific entrance character.<br>
	 * If it is, the player is teleported into the instance.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A {@code String} containing a message to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == MOUTHOFEKIMUS)
		{
			enterInstance(player, ENTER_TELEPORT);
			return null;
		}
		
		return "";
	}
}
