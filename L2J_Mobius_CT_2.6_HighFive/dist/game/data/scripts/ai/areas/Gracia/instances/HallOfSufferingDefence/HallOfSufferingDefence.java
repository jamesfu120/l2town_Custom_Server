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
package ai.areas.Gracia.instances.HallOfSufferingDefence;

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

import quests.Q00695_DefendTheHallOfSuffering.Q00695_DefendTheHallOfSuffering;

/**
 * Manages the logic for the Hall of Suffering defense instance.<br>
 * This script handles the mechanics and progression for the {@code Q00695_DefendTheHallOfSuffering} quest.
 */
public class HallOfSufferingDefence extends Script
{
	private static final int INSTANCEID = 116; // this is the client number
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
	private static final int[] ENTER_TELEPORT = {-174701,218109,-9592};
	private static final int[] TUMOR_MOBIDS = {22509,22510,22511,22512,22513,22514,22515};
	private static final int[] TWIN_MOBIDS = {22509,22510,22511,22512,22513};
	
	// Doors/Walls/Zones
	private static final int[][] ROOM_1_MOBS =
	{
		{22509,-173712,217838,-9559}, {22509,-173489,218281,-9557}, {22509,-173824,218389,-9558},
		{22510,-174018,217970,-9559}, {22510,-173382,218198,-9547}
	};
	private static final int[][] ROOM_2_MOBS =
	{
		{22511,-173456,217976,-9556}, {22511,-173673,217951,-9547}, {22509,-173622,218233,-9547},
		{22510,-173775,218218,-9545}, {22510,-173660,217980,-9542}, {22510,-173712,217838,-9559}
	};
	private static final int[][] ROOM_3_MOBS =
	{
		{22512,-173489,218281,-9557}, {22512,-173824,218389,-9558}, {22512,-174018,217970,-9559},
		{22509,-173382,218198,-9547}, {22511,-173456,217976,-9556}, {22511,-173673,217951,-9547},
		{22510,-173622,218233,-9547}, {22510,-173775,218218,-9545}
	};
	private static final int[][] ROOM_4_MOBS =
	{
		{22514,-173660,217980,-9542}, {22514,-173712,217838,-9559}, {22514,-173489,218281,-9557},
		{22513,-173824,218389,-9558}, {22513,-174018,217970,-9559}, {22511,-173382,218198,-9547},
		{22511,-173456,217976,-9556}, {22512,-173673,217951,-9547}, {22512,-173622,218233,-9547}
	};
	private static final int[][] ROOM_5_MOBS =
	{
		{22512,-173775,218218,-9545}, {22512,-173660,217980,-9542}, {22512,-173712,217838,-9559},
		{22513,-173489,218281,-9557}, {22513,-173824,218389,-9558}, {22514,-174018,217970,-9559},
		{22514,-173382,218198,-9547}, {22514,-173456,217976,-9556}, {22515,-173673,217951,-9547},
		{22515,-173622,218233,-9547}
	};
	private static final int[][] TUMOR_SPAWNS =
	{
		{-173727,218109,-9536},{-173727,218109,-9536},{-173727,218109,-9536},
		{-173727,218109,-9536},{-173727,218109,-9536}
	};
	private static final int[][] TWIN_SPAWNS = {{25665,-173727,218169,-9536},{25666,-173727,218049,-9536}};
	private static final int[] TEPIOS_SPAWN = {-173727,218109,-9536};
	// @formatter:on
	
	private static final int BOSS_INVUL_TIME = 30000;
	private static final int BOSS_MINION_SPAWN_TIME = 60000;
	private static final int BOSS_RESSURECT_TIME = 20000;
	
	private static final int INSTANCEPENALTY = 24;
	
	/**
	 * Initializes the {@code HallOfSufferingDefence} script.<br>
	 * Registers starting NPCs and talk IDs.<br>
	 * Configures kill, attack, and skill detection for specific mobs.
	 */
	public HallOfSufferingDefence()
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
	 * Handles specific script events for the Hall of Suffering Defence instance.<br>
	 * This method manages boss spawning, twin separation logic, and resurrection mechanics.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} involved in the action.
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
	 * Verifies if the player meets all requirements to enter the instance.<br>
	 * Checks for party status, leader permissions, level range, proximity, and quest progress.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met; {@code false} otherwise.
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
			final int memberLevel = partyMember.getLevel();
			if ((memberLevel < 75) || (memberLevel > 82))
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
			
			final QuestState qs = partyMember.getQuestState(Q00695_DefendTheHallOfSuffering.class.getSimpleName());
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
	 * Moves a {@code Player} to a specific location.<br>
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
	 * Handles the logic for a player entering the instance.<br>
	 * It checks if the player is already in an instance.<br>
	 * If not, it verifies requirements and creates a new {@code Instance}.<br>
	 * Finally, it teleports the player and their party to the correct coordinates.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @param coords The destination coordinates for the teleportation.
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
			LOGGER.info("Hall Of Suffering Defence started " + INSTANCEID + " Instance: " + world.getId() + " created by player: " + player.getName());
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
	 * Checks if all required NPCs have been defeated.<br>
	 * It updates the status of the provided {@code mob}.<br>
	 * Returns {@code true} only if every NPC in the list is dead.
	 * @param mob The {@code Npc} that was just interacted with.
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
	 * Retrieves the spawn data for a specific room.<br>
	 * This method returns the correct mob array based on the provided room index.
	 * @param room The unique identifier of the room to fetch spawns for.
	 * @return A 2D integer array containing the spawn coordinates and data.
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
	 * Spawns the required mobs for the current room status.<br>
	 * It also spawns a specific tumor mob with reduced health and disabled AI.<br>
	 * Finally, it increments the world status.
	 * @param world The {@code Instance} where the mobs will be spawned.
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
	 * Handles the spawning logic for the Twins bosses.<br>
	 * This method updates the instance status and adds {@code klodekus} and {@code klanikus} to the world.<br>
	 * It also sets both bosses to an immortal state.
	 * @param world The {@code Instance} where the bosses will be spawned.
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
	 * @param boss The {@code Npc} instance of the boss that is dying.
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
	 * Handles the logic when an {@code Npc} sees a skill cast by a {@code Player}.<br>
	 * This method specifically manages hate generation for healing skills.
	 * @param npc The {@code Npc} that perceives the skill.
	 * @param caster The {@code Player} who performed the skill action.
	 * @param skill The {@code Skill} object being used.
	 * @param targets A list of {@code WorldObject} entities targeted by the skill.
	 * @param isSummon Indicates if the skill was cast on a summoned unit.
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
	 * Handles the logic when a {@code Player} attacks an {@code Npc}.<br>
	 * This method triggers instance penalties and boss mechanics based on damage.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the target.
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
	 * It handles specific logic for spawning new entities and updating the instance status.<br>
	 * The method checks if the killed entity was a tumor or a boss to trigger progression.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was performed by a summoned unit.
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
	 * If the NPC is {@code MOUTHOFEKIMUS}, it teleports the player.<br>
	 * Otherwise, it returns an empty string.
	 * @param npc The {@code Npc} being spoken to.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A {@code String} message or {@code null} if teleported.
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
