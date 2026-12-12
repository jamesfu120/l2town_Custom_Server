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
package ai.bosses.Lindvior;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.FriendlyNpc;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.NoSummonFriendZone;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.SpecialCamera;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the AI logic and behaviors for the {@code Lindvior} boss.<br>
 * It manages combat mechanics, special effects, and scripted events during encounters.
 * @author Gigi, Mobius
 * @date 2017-07-11 - [17:42:53]
 *       <p>
 * @VIDEO - https://www.youtube.com/watch?v=VknjOjRO9Cw
 */
public class Lindvior extends Script
{
	// Monsters
	private static final int LINDVIOR_FAKE = 19423;
	private static final int LINDVIOR_GROUND = 25899;
	private static final int LINDVIOR_RAID = 29240;
	private static final int LINDVIOR_FLY = 19424;
	private static final int NPC_GENERATOR = 19477;
	private static final int GENERATOR_GUARD = 19479;
	private static final int NPC_ATTACKER_GENERATORS = 25897;
	private static final int NPC_ATTACKER_GENERATORS_1 = 25895;
	private static final int LYN_DRACO_ATTACKER_GENERATORS = 29241;
	private static final int NPC_ATTACKER_SMALL_VORTEX = 25898;
	private static final int NPC_ATTACKER_BIG_VORTEX = 19427;
	private static final int INVISIBLE = 8572;
	private static final int LIONEL_HUNTER = 33886;
	private static final int LINDVIOR_CAMERA = 19428;
	
	// Zone
	private static final int ZONE_ID = 12107;
	private static final Location CENTER_LOCATION = new Location(46424, -26200, -1400);
	
	// Skills
	private static final SkillHolder SKILL_RECHARGE_POSIBLE = new SkillHolder(15605, 1);
	private static final SkillHolder RECHARGE = new SkillHolder(15606, 1);
	private static final SkillHolder SKILL_REFLECT = new SkillHolder(15592, 1);
	
	// Item
	private static final int LINDVIORS_SCALE = 37495;
	
	// Trigers
	private static final int FIRST_STAGE_EVENT_TRIGGER = 21170112;
	private static final int SECOND_STAGE_EVENT_TRIGGER = 21170100;
	private static final int ALL_GENERATORS_CONNECTED_EFFECT = 21170110;
	private static final int RED_ZONE_EFFECT = 21170120;
	
	// Status
	private static final int ALIVE = 0;
	private static final int FIGHTING = 2;
	private static final int DEAD = 3;
	
	// Others
	private static final Location[] CONTROL_GENERATOR_SPAWNS =
	{
		new Location(45288, -30360, -1432, 0),
		new Location(48486, -27175, -1432, 0),
		new Location(45272, -23976, -1432, 0),
		new Location(42088, -27160, -1432, 0)
	};
	private static final Location[] SCHEME_GENERATOR_SPAWNS =
	{
		new Location(48440, -26824, -1438, 0),
		new Location(48392, -27448, -1438, 0),
		new Location(42136, -27480, -1438, 0),
		new Location(42136, -26840, -1438, 0),
		new Location(44936, -24024, -1438, 0),
		new Location(45592, -24008, -1438, 0),
		new Location(45608, -30312, -1438, 0),
		new Location(44984, -30360, -1438, 0)
	};
	private static final Location[] ATTACKER_GENERATOR_SPAWNS =
	{
		new Location(44863, -24272, -1413, 33713),
		new Location(45675, -24272, -1413, 33713),
		new Location(45675, -30057, -1413, 64987),
		new Location(44863, -30057, -1413, 64987),
		new Location(42350, -27563, -1413, 46871),
		new Location(42350, -26809, -1413, 46871),
		new Location(48220, -26809, -1413, 16383),
		new Location(48220, -27563, -1413, 16383)
	};
	private static final Location[] LYN_DRACO_SPAWNS =
	{
		new Location(45300, -28402, -1400, 48845),
		new Location(46379, -27178, -1400, 1154),
		new Location(45292, -26043, -1400, 13027),
		new Location(44215, -27172, -1400, 33966)
	};
	private static final Location[] ATTACKER_SMALL_VORTEX_SPAWNS =
	{
		new Location(46256, -30159, -1430, 57430),
		new Location(45155, -29987, -1430, 14860),
		new Location(46219, -27704, -1430, 1744),
		new Location(46135, -28995, -1430, 43626),
		new Location(47854, -24735, -1430, 14438)
	};
	private static final int[][] GENERATOR_TRIGERS =
	{
		// @formatter:off
		{21170102, 21170103},
		{21170104, 21170105},
		{21170106, 21170107},
		{21170108, 21170109}
		// @formatter:on
	};
	private static final int[] LINDVIOR_SERVITOR =
	{
		25895,
		25896,
		25897,
		29242,
		29241,
		29243
	};
	private static final NpcStringId[] GUARD_MSG =
	{
		NpcStringId.ACTIVATE_THE_GENERATOR_HURRY,
		NpcStringId.WE_WILL_HOLD_OFF_LINDVIOR_S_MINIONS,
	};
	private static final NpcStringId[] GUARD_MSG_1 =
	{
		NpcStringId.HOLD_ONTO_THE_GENERATOR_TO_ACTIVATE_THE_CHARGE_SKILL,
		NpcStringId.THE_GENERATOR_IS_CONNECTED_TO_THE_CANNON,
	};
	
	// Tasks
	protected NoSummonFriendZone _zoneLair;
	protected GrandBoss _lindvior = null;
	private GrandBoss _lindviorForSpawn = null;
	protected Npc _lindviorfake = null;
	protected Npc _dummyLindvior;
	protected Npc _vortex = null;
	protected Npc _lionel = null;
	protected List<Npc> _guardSpawn = new ArrayList<>();
	protected List<FriendlyNpc> _generatorSpawn = new ArrayList<>();
	protected List<Npc> _monsterSpawn = new ArrayList<>();
	protected List<Npc> _LinDracoSpawn = new ArrayList<>();
	protected int _activeMask = 0;
	protected int _chargedMask = 0;
	protected int _status = 0;
	protected int _stage = 0;
	protected final int[] _chargedValues =
	{
		0,
		0,
		0,
		0
	};
	
	// Object id of the player charging each generator (retail: only the first charger's hits count).
	protected final int[] _chargers =
	{
		0,
		0,
		0,
		0
	};
	
	/**
	 * Initializes the {@code Lindvior} boss instance.<br>
	 * Registers all necessary event IDs and zone data.<br>
	 * Checks the current status of the raid to handle spawning or quest timers.
	 */
	public Lindvior()
	{
		super();
		
		addAttackId(LINDVIOR_GROUND, LINDVIOR_FLY, LINDVIOR_RAID);
		addEnterZoneId(ZONE_ID);
		addExitZoneId(ZONE_ID);
		addKillId(LINDVIOR_GROUND, LINDVIOR_FLY, LINDVIOR_RAID, NPC_GENERATOR);
		addSkillSeeId(NPC_GENERATOR);
		addFirstTalkId(NPC_GENERATOR);
		addSpawnId(NPC_ATTACKER_GENERATORS, NPC_ATTACKER_GENERATORS_1, LYN_DRACO_ATTACKER_GENERATORS, GENERATOR_GUARD, NPC_GENERATOR);
		addCreatureSeeId(INVISIBLE);
		_zoneLair = ZoneManager.getInstance().getZoneById(ZONE_ID, NoSummonFriendZone.class);
		
		// Unlock
		final StatSet info = GrandBossManager.getInstance().getStatSet(LINDVIOR_RAID);
		final int status = GrandBossManager.getInstance().getStatus(LINDVIOR_RAID);
		if (status == DEAD)
		{
			final long time = info.getLong("respawn_time") - System.currentTimeMillis();
			if (time > 0)
			{
				startScriptTimer("unlock_lindvior", time);
			}
			else
			{
				_lindviorForSpawn = (GrandBoss) addSpawn(LINDVIOR_RAID, -126920, -234182, -15563, 0, false, 0);
				GrandBossManager.getInstance().addBoss(_lindviorForSpawn);
				GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, ALIVE);
			}
		}
		else
		{
			_lindviorForSpawn = (GrandBoss) addSpawn(LINDVIOR_RAID, -126920, -234182, -15563, 0, false, 0);
			GrandBossManager.getInstance().addBoss(_lindviorForSpawn);
			GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, ALIVE);
		}
	}
	
	/**
	 * Handles various game events for the Lindvior boss encounter.<br>
	 * This method processes logic such as stage transitions, spawning mobs, and playing animations.<br>
	 * It reacts to specific event strings to update the world state or trigger effects.
	 * @param event The unique identifier of the event to process.
	 * @param npc The {@code Npc} entity associated with the current action.
	 * @param player The {@code Player} who triggered the event.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "stage_1_activate_generator":
			{
				int index = npc.getScriptValue();
				if (!hasFlag(_activeMask, 1 << index))
				{
					_activeMask |= 1 << index;
					npc.setDisplayEffect(2);
					sendEventTrigger(true, GENERATOR_TRIGERS[index]);
					_zoneLair.getPlayersInside().forEach(p -> p.broadcastPacket(new Earthquake(p.getX(), p.getY(), p.getZ(), 20, 10)));
					if (hasFlag(_activeMask, 0xf))
					{
						nextStage(2);
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific actions triggered by periodic timers.<br>
	 * This method checks the {@code event} name to execute logic like NPC shouts.<br>
	 * It can also schedule new timers for future execution.
	 * @param event The unique identifier for the timer event.
	 * @param params The {@code StatSet} holding the values passed when the timer started.
	 * @param npc The {@code Npc} instance associated with the timer.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.equals("NPC_SHOUT") && !npc.isDead())
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(GUARD_MSG));
			startScriptTimer("NPC_SHOUT", (10 + getRandom(5)) * 1000, npc);
		}
		
		if (event.startsWith("DECAY_"))
		{
			npc.decayMe();
		}
		
		switch (event)
		{
			case "unlock_lindvior":
			{
				_lindviorForSpawn = (GrandBoss) addSpawn(LINDVIOR_RAID, -126920, -234182, -15563, 0, false, 0);
				GrandBossManager.getInstance().addBoss(_lindviorForSpawn);
				GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, ALIVE);
				break;
			}
			case "show_shield_animation": // zone broadcast shield event triger
			{
				_zoneLair.getPlayersInside().forEach(p -> p.sendPacket(new OnEventTrigger(SECOND_STAGE_EVENT_TRIGGER, true)));
				_guardSpawn.forEach(guard -> guard.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_GENERATOR_IS_CONNECTED_TO_THE_CANNON));
				break;
			}
			case "show_movie": // zone broadcast Lindvior scene movie
			{
				_zoneLair.getPlayersInside().forEach(p -> playMovie(p, Movie.SC_LIND_OPENING));
				startScriptTimer("spawnDummyLindvior", 23200);
				break;
			}
			case "spawnDummyLindvior":
			{
				_lindviorfake = addSpawn(LINDVIOR_FAKE, CENTER_LOCATION, false, 0, false);
				_lindviorfake.setTargetable(false);
				final StatSet announceParams = new StatSet();
				announceParams.set("message", NpcStringId.CHARGE_THE_CANNON_USING_THE_GENERATOR);
				startScriptTimer("ANNOUNCE", announceParams, 40000, 20000, null, null);
				break;
			}
			case "ANNOUNCE":
			{
				final NpcStringId message = params.getObject("message", NpcStringId.class);
				_zoneLair.getPlayersInside().forEach(p -> p.sendPacket(new ExShowScreenMessage(message, ExShowScreenMessage.TOP_CENTER, 7000, true)));
				break;
			}
			case "ANNOUNCE_PROTECT":
			{
				params.getList("playersInside", Player.class).forEach(p -> player.sendPacket(new ExShowScreenMessage(NpcStringId.PROTECT_THE_GENERATOR, ExShowScreenMessage.TOP_CENTER, 7000, true)));
				break;
			}
			case "MOBS_SPAWN_2":
			case "MOBS_SPAWN_3":
			case "MOBS_SPAWN_4":
			case "MOBS_SPAWN_5":
			case "MOBS_SPAWN_GROUND":
			{
				spawnServitor(2, 1000, _lindvior.getLocation(), LINDVIOR_SERVITOR);
				break;
			}
			case "BIG_VORTEX":
			{
				spawnServitor(1, 300, _lindvior.getLocation(), NPC_ATTACKER_BIG_VORTEX);
				break;
			}
			case "SKILL_REFLECT":
			{
				_lindvior.doCast(SKILL_REFLECT.getSkill());
				break;
			}
			case "COLLAPSE_CLEAN":
			{
				clean();
				break;
			}
			case "COLLAPSE_FAIL":
			{
				Fail(false);
				break;
			}
			case "COLLAPSE_TIMEOUT":
			{
				Fail(true);
				break;
			}
			case "SOCIAL":
			{
				nextStage(1);
				break;
			}
			case "GENERATOR_RECHARGE":
			{
				_generatorSpawn.forEach(generators ->
				{
					int index = generators.getScriptValue();
					if (!generators.isCastingNow() && (generators.getEffectList().getBuffInfoBySkillId(SKILL_RECHARGE_POSIBLE.getSkillId()) == null) && !hasFlag(_chargedMask, 1 << index))
					{
						// TODO Need core implemented combo skill packet.
						// On this moment player automatic charge generator if distance generator and player <= 900
						generators.doCast(SKILL_RECHARGE_POSIBLE.getSkill());
						World.forEachVisibleObjectInRange(generators, Player.class, 900, p ->
						{
							p.getAI().setIntentionIdle();
							p.setTarget(generators);
							p.doCast(RECHARGE.getSkill());
						});
						_guardSpawn.forEach(guard ->
						{
							guard.setTarget(generators);
							guard.doCast(RECHARGE.getSkill());
							guard.setInvul(false);
							if (!guard.isDead())
							{
								guard.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(GUARD_MSG_1));
							}
						});
					}
				});
				break;
			}
			case "LYN_DRACO":
			{
				for (Location loc : LYN_DRACO_SPAWNS)
				{
					_LinDracoSpawn.add(addSpawn(LYN_DRACO_ATTACKER_GENERATORS, loc, true));
				}
				break;
			}
			case "SMALL_VORTEX":
			{
				for (Location loc : ATTACKER_SMALL_VORTEX_SPAWNS)
				{
					addSpawn(NPC_ATTACKER_SMALL_VORTEX, loc, true, 60000);
					addSpawn(LINDVIOR_SERVITOR[3], loc, true);
				}
				break;
			}
			case "GENERATOR_MONSTERS":
			{
				for (Location loc : ATTACKER_GENERATOR_SPAWNS)
				{
					if (getRandom(10) <= 5)
					{
						_monsterSpawn.add(addSpawn(NPC_ATTACKER_GENERATORS, loc, true));
					}
					else
					{
						_monsterSpawn.add(addSpawn(NPC_ATTACKER_GENERATORS_1, loc, true));
					}
				}
				break;
			}
			case "lindvior2":
			{
				startScriptTimer("MOBS_SPAWN_2", 60000, 180000);
				for (Location loc : ATTACKER_SMALL_VORTEX_SPAWNS)
				{
					addSpawn(NPC_ATTACKER_SMALL_VORTEX, loc, true);
					addSpawn(LINDVIOR_SERVITOR[0], loc, true);
				}
				
				_status = 1;
				break;
			}
			case "lindvior3":
			{
				startScriptTimer("MOBS_SPAWN_3", 60000, 180000);
				spawnServitor(5, 2000, _lindvior.getLocation(), LINDVIOR_SERVITOR);
				for (Location loc : ATTACKER_SMALL_VORTEX_SPAWNS)
				{
					addSpawn(LINDVIOR_SERVITOR[2], loc, true);
				}
				
				startScriptTimer("SKILL_REFLECT", 5000, 80000);
				_status = 3;
				break;
			}
			case "lindvior4":
			{
				startScriptTimer("MOBS_SPAWN_4", 60000, 180000);
				if ((SpawnTable.getInstance().getSpawns(NPC_ATTACKER_BIG_VORTEX) != null) && (_vortex != null) && (_vortex.getId() == NPC_ATTACKER_SMALL_VORTEX))
				{
					_vortex.getSpawn().stopRespawn();
					_vortex.deleteMe();
				}
				
				_status = 4;
				break;
			}
			case "lindvior5":
			{
				startScriptTimer("MOBS_SPAWN_5", 60000, 180000);
				startScriptTimer("BIG_VORTEX", 1000);
				for (Location loc : ATTACKER_SMALL_VORTEX_SPAWNS)
				{
					addSpawn(NPC_ATTACKER_SMALL_VORTEX, loc, true);
					addSpawn(LINDVIOR_SERVITOR[4], loc, true);
					addSpawn(LINDVIOR_SERVITOR[3], loc, true);
				}
				
				startScriptTimer("COLLAPSE_CLEAN", 600000);
				_status = 6;
				break;
			}
			case "start_charge":
			{
				startScriptTimer("GENERATOR_RECHARGE", 10000, 20000);
				startScriptTimer("LYN_DRACO", 20000, 60000);
				break;
			}
			case "stop_red_zone":
			{
				_zoneLair.broadcastPacket(new OnEventTrigger(RED_ZONE_EFFECT, false));
				break;
			}
			case "attack_generator":
			{
				if ((npc != null) && !npc.isDead())
				{
					World.forEachVisibleObjectInRange(npc, FriendlyNpc.class, 3000, generator ->
					{
						if (generator.getId() == NPC_GENERATOR)
						{
							npc.setTarget(generator);
							npc.getAI().setIntentionMoveTo(generator.getLocation());
							if (npc.calculateDistance3D(generator) < 500)
							{
								npc.reduceCurrentHp(1, generator, null);
								generator.reduceCurrentHp(1, npc, null);
							}
						}
					});
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method validates if both entities are inside the boss zone.<br>
	 * It manages phase transitions based on health percentages and triggers special effects or summons.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		// Anti BUGGERS
		final String name = getName();
		if (!_zoneLair.isInsideZone(attacker))
		{
			attacker.doDie(null);
			LOGGER.warning(name + ": Character: " + attacker.getName() + " attacked: " + npc.getName() + " out of the boss zone!");
		}
		
		if (!_zoneLair.isInsideZone(npc))
		{
			npc.teleToLocation(CENTER_LOCATION, true);
			LOGGER.warning(name + ": Character: " + attacker.getName() + " attacked: " + npc.getName() + " wich is out of the boss zone!");
		}
		
		final int npcId = npc.getId();
		if ((npcId == LINDVIOR_GROUND) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.80)) && (npc.getCurrentHp() > (npc.getMaxHp() * 0.70)))
		{
			_stage = 1;
			npc.deleteMe();
			_lindvior = (GrandBoss) addSpawn(LINDVIOR_FLY, npc.getLocation(), false, 0, false);
			_lindvior.setCurrentHp(_lindvior.getMaxHp() * 0.80);
			startScriptTimer("lindvior2", 1000);
		}
		else if ((npcId == LINDVIOR_FLY) && (_stage == 1) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.70)) && (npc.getCurrentHp() > (npc.getMaxHp() * 0.50)))
		{
			_stage = 2;
			npc.deleteMe();
			_lindvior = (GrandBoss) addSpawn(LINDVIOR_GROUND, npc.getLocation(), false, 0, false);
			_lindvior.setCurrentHp(_lindvior.getMaxHp() * 0.70);
			startScriptTimer("lindvior3", 1000);
		}
		else if ((npcId == LINDVIOR_GROUND) && (_stage == 2) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.50)))
		{
			_stage = 3;
			npc.deleteMe();
			_lindvior = (GrandBoss) addSpawn(LINDVIOR_FLY, npc.getLocation(), false, 0, false);
			_lindvior.setCurrentHp(_lindvior.getMaxHp() * 0.50);
			startScriptTimer("lindvior4", 1000);
		}
		else if ((npcId == LINDVIOR_FLY) && (_stage == 3) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.25)))
		{
			_stage = 4;
			npc.deleteMe();
			_zoneLair.broadcastPacket(new ExShowScreenMessage(NpcStringId.LINDVIOR_HAS_LANDED, 2, 5000, true));
			_lindvior = (GrandBoss) addSpawn(LINDVIOR_RAID, npc.getLocation(), false, 0, false);
			_lindvior.setCurrentHp(_lindvior.getMaxHp() * 0.25);
			startScriptTimer("lindvior5", 1000);
		}
		
		double percent = ((npc.getCurrentHp() - damage) / npc.getMaxHp()) * 100;
		if (percent <= 80)
		{
			if (_status == 0)
			{
				_zoneLair.broadcastPacket(new OnEventTrigger(RED_ZONE_EFFECT, true));
				_zoneLair.getPlayersInside().forEach(p ->
				{
					startScriptTimer("stop_red_zone", 10000, _lindvior, p);
					p.broadcastPacket(new ExShowScreenMessage(NpcStringId.A_FEARSOME_POWER_EMANATES_FROM_LINDVIOR, ExShowScreenMessage.TOP_CENTER, 2000, true));
				});
			}
			
			if (_lindvior != null)
			{
				_lindvior.broadcastPacket(new SocialAction(_lindvior.getObjectId(), 1));
			}
		}
		else if ((percent <= 75) && (_status == 1))
		{
			startScriptTimer("BIG_VORTEX", 1000);
			for (Location loc : ATTACKER_SMALL_VORTEX_SPAWNS)
			{
				addSpawn(LINDVIOR_SERVITOR[1], loc, true);
			}
			
			_zoneLair.getPlayersInside().forEach(p -> p.broadcastPacket(new ExShowScreenMessage(NpcStringId.A_GIGANTIC_WHIRLWIND_HAS_APPEARED, ExShowScreenMessage.TOP_CENTER, 2000, true)));
			_status = 2;
		}
		else if ((percent <= 60) && (_lindvior != null))
		{
			_lindvior.broadcastPacket(new SocialAction(_lindvior.getObjectId(), 1));
		}
		else if ((percent <= 40) && (_lindvior != null))
		{
			_lindvior.broadcastPacket(new SocialAction(_lindvior.getObjectId(), 1));
		}
		else if ((percent <= 35) && (_status == 4))
		{
			startScriptTimer("SMALL_VORTEX", 20000, 60000);
			_status = 5;
		}
		else if (percent <= 20)
		{
			if ((_status == 5) && hasScriptTimer("SMALL_VORTEX"))
			{
				cancelScriptTimers("SMALL_VORTEX");
			}
			
			if (_lindvior != null)
			{
				_lindvior.broadcastPacket(new SocialAction(_lindvior.getObjectId(), 1));
			}
		}
	}
	
	/**
	 * Resets the internal state of the boss.<br>
	 * Cancels all active scheduled tasks.<br>
	 * Removes specific entities and NPCs from the world.
	 */
	protected void clean()
	{
		_status = 0;
		cancelScriptTimers("SOCIAL");
		
		cancelScriptTimers("ANNOUNCE");
		
		cancelScriptTimers("ANNOUNCE_PROTECT");
		
		cancelScriptTimers("SKILL_REFLECT");
		cancelScriptTimers("GENERATOR_RECHARGE");
		
		cancelScriptTimers("LYN_DRACO");
		
		cancelScriptTimers("MOBS_SPAWN_2");
		cancelScriptTimers("MOBS_SPAWN_3");
		cancelScriptTimers("MOBS_SPAWN_4");
		cancelScriptTimers("MOBS_SPAWN_5");
		cancelScriptTimers("MOBS_SPAWN_GROUND");
		cancelScriptTimers("GENERATOR_MONSTERS");
		
		cancelScriptTimers("COLLAPSE_CLEAN");
		cancelScriptTimers("COLLAPSE_FAIL");
		cancelScriptTimers("COLLAPSE_TIMEOUT");
		
		cancelScriptTimers("BIG_VORTEX");
		
		cancelScriptTimers("SMALL_VORTEX");
		
		if (_lionel != null)
		{
			_lionel.deleteMe();
		}
		
		_zoneLair.getCharactersInside().forEach(mob ->
		{
			if (mob.isNpc())
			{
				mob.deleteMe();
				mob.setDead(true);
			}
		});
	}
	
	/**
	 * Handles the failure logic for the boss.<br>
	 * It clears players from the lair and resets the raid status.<br>
	 * If {@code clean} is {@code true}, it also calls the {@code clean()} method.
	 * @param clean Determines whether to execute the {@code clean()} method before finishing.
	 */
	private void Fail(boolean clean)
	{
		if (clean)
		{
			clean();
		}
		
		_zoneLair.oustAllPlayers();
		_zoneLair.broadcastPacket(new OnEventTrigger(FIRST_STAGE_EVENT_TRIGGER, false));
		cancelScriptTimers("attack_generator");
		if (GrandBossManager.getInstance().getStatus(LINDVIOR_RAID) != 3)
		{
			GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, ALIVE);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} sees a skill cast by a {@code Player}.<br>
	 * This method specifically manages the charging mechanics for the generator.<br>
	 * It updates charge values and triggers stage transitions based on specific conditions.
	 * @param npc The {@code Npc} that sees the skill.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param targets A collection of {@code WorldObject} targets affected by the skill.
	 * @param isSummon A boolean indicating if the skill was cast by a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		if ((skill.getId() == 15606) && (npc.getId() == NPC_GENERATOR))
		{
			synchronized (_chargedValues)
			{
				int index = npc.getScriptValue();
				if (!hasFlag(_chargedMask, 1 << index))
				{
					// The first player to charge a generator owns it; only that player's hits count, 6 hits complete it.
					final int casterId = caster.getObjectId();
					if (_chargers[index] == 0)
					{
						_chargers[index] = casterId;
					}
					
					if (_chargers[index] != casterId)
					{
						return;
					}
					
					_chargedValues[index] += caster.isGM() ? 6 : 1;
					_chargedValues[index] = Math.min(_chargedValues[index], 6);
					
					World.forEachVisibleObjectInRange(npc, Player.class, 3000, player -> player.sendPacket(new ExSendUIEvent(player, ExSendUIEvent.TYPE_NORNIL, _chargedValues[index], 6, NpcStringId.CHARGING)));
					
					if (_chargedValues[index] >= 6)
					{
						World.forEachVisibleObjectInRange(npc, Player.class, 3000, player -> player.sendPacket(new ExShowScreenMessage(NpcStringId.S1_HAS_CHARGED_THE_CANNON, ExShowScreenMessage.TOP_CENTER, 10000, true, caster.getName())));
						_chargedMask |= 1 << index;
						_chargedValues[index] = 0;
						_chargers[index] = 0;
					}
					
					if (hasFlag(_chargedMask, 0xf))
					{
						nextStage(3);
					}
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * It handles logic for attackers, guards, and generators.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case NPC_ATTACKER_GENERATORS:
			case NPC_ATTACKER_GENERATORS_1:
			{
				World.forEachVisibleObjectInRange(npc, FriendlyNpc.class, 800, cha ->
				{
					final int chaId = cha.getId();
					if (chaId == GENERATOR_GUARD)
					{
						npc.reduceCurrentHp(1, cha, null);
						cha.reduceCurrentHp(1, npc, null);
					}
					
					if (chaId == NPC_GENERATOR)
					{
						npc.asAttackable().addDamageHate(cha, 500, 98);
					}
				});
				break;
			}
			case LYN_DRACO_ATTACKER_GENERATORS:
			{
				npc.asAttackable().setCanReturnToSpawnPoint(false);
				startScriptTimer("attack_generator", 10000, npc, true);
				break;
			}
			case GENERATOR_GUARD:
			{
				startScriptTimer("NPC_SHOUT", (10 + getRandom(5)) * 1000, npc);
				npc.setInvul(true);
				break;
			}
			case NPC_GENERATOR:
			{
				npc.disableCoreAI(true);
				npc.setDisplayEffect(1);
				npc.setRandomWalking(false);
				npc.setInvul(true); // Can't get damage now
				_activeMask = 0;
				_chargedMask = 0;
				break;
			}
		}
	}
	
	/**
	 * This method is called when the {@code Npc} sees a {@code Creature}.<br>
	 * It triggers the spawn task and removes the current NPC.
	 * @param npc The {@code Npc} that spotted the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		setLindviorSpawnTask();
		npc.getSpawn().stopRespawn();
		npc.deleteMe();
	}
	
	/**
	 * Advances the boss encounter to a specific stage based on the provided task ID.<br>
	 * It handles spawning generators, managing NPC behaviors, and triggering cinematic events.
	 * @param taskId The unique identifier for the stage to transition into.
	 */
	private void nextStage(int taskId)
	{
		switch (taskId)
		{
			case 1: // Spawn Generators
			{
				_zoneLair.broadcastPacket(new OnEventTrigger(FIRST_STAGE_EVENT_TRIGGER, true));
				Arrays.fill(_chargedValues, 0);
				Arrays.fill(_chargers, 0);
				int i = 0;
				FriendlyNpc guard;
				for (Location loc : CONTROL_GENERATOR_SPAWNS)
				{
					guard = (FriendlyNpc) addSpawn(NPC_GENERATOR, loc, true);
					guard.setDisplayEffect(1);
					guard.setScriptValue(i++);
					_generatorSpawn.add(guard);
				}
				
				Npc npc;
				for (Location loc : SCHEME_GENERATOR_SPAWNS)
				{
					npc = addSpawn(GENERATOR_GUARD, loc, true);
					npc.setRandomWalking(false);
					_guardSpawn.add(npc);
				}
				
				startScriptTimer("GENERATOR_MONSTERS", 30000, 80000);
				
				_dummyLindvior = addSpawn(LINDVIOR_CAMERA, 45259, -27115, -638, 41325, false, 0, false);
				final StatSet announceParams = new StatSet();
				announceParams.set("message", NpcStringId.YOU_MUST_ACTIVATE_THE_4_GENERATORS);
				startScriptTimer("ANNOUNCE", announceParams, 10000, 20000, null, null);
				_dummyLindvior.deleteMe();
				break;
			}
			case 2: // After activation of 4 generators, we wait to be charged
			{
				cancelScriptTimers("ANNOUNCE");
				
				_generatorSpawn.forEach(npc ->
				{
					npc.setDisplayEffect(1);
					npc.setInvul(false);
					npc.broadcastInfo();
				});
				
				final List<Player> playersInside = _zoneLair.getPlayersInside();
				final StatSet protectParams = new StatSet();
				protectParams.set("playersInside", playersInside);
				playersInside.forEach(player ->
				{
					player.sendPacket(new OnEventTrigger(FIRST_STAGE_EVENT_TRIGGER, false));
					cancelScriptTimers("NPC_SHOUT");
					_guardSpawn.forEach(guard -> guard.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.ALL_4_GENERATORS_MUST_BE_ACTIVATED));
					startScriptTimer("ANNOUNCE_PROTECT", protectParams, 10000, 18000, null, player);
					_zoneLair.broadcastPacket(new SpecialCamera(_dummyLindvior, 3300, 200, 20, 11000, 10500, 0, 8, 1, 0, 0));
					_dummyLindvior.setInvisible(true);
					_dummyLindvior.deleteMe();
					_generatorSpawn.forEach(npc -> npc.sendInfo(player));
					startScriptTimer("show_movie", 13000);
					startScriptTimer("start_charge", 35000);
					startScriptTimer("show_shield_animation", 2000);
				});
				break;
			}
			case 3: // After charging all the generators
			{
				_zoneLair.broadcastPacket(new OnEventTrigger(ALL_GENERATORS_CONNECTED_EFFECT, true));
				cancelScriptTimers("ANNOUNCE");
				
				cancelScriptTimers("ANNOUNCE_PROTECT");
				
				cancelScriptTimers("SKILL_REFLECT");
				cancelScriptTimers("GENERATOR_RECHARGE");
				
				cancelScriptTimers("LYN_DRACO");
				
				cancelScriptTimers("MOBS_SPAWN_2");
				cancelScriptTimers("MOBS_SPAWN_3");
				cancelScriptTimers("MOBS_SPAWN_4");
				cancelScriptTimers("MOBS_SPAWN_5");
				cancelScriptTimers("MOBS_SPAWN_GROUND");
				cancelScriptTimers("GENERATOR_MONSTERS");
				
				_monsterSpawn.forEach(npc ->
				{
					if (npc != null)
					{
						npc.deleteMe();
					}
				});
				_LinDracoSpawn.forEach(npc ->
				{
					if (npc != null)
					{
						npc.deleteMe();
					}
				});
				_generatorSpawn.forEach(npc ->
				{
					if (npc != null)
					{
						npc.deleteMe();
					}
				});
				_guardSpawn.forEach(npc ->
				{
					if (npc != null)
					{
						npc.deleteMe();
					}
				});
				cancelScriptTimers("attack_generator");
				_lindviorfake.setDead(true);
				_lindviorfake.deleteMe();
				GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, FIGHTING);
				_lionel = addSpawn(LIONEL_HUNTER, 42630, -48231, -792, 855, false, 0, false);
				
				_lindvior = (GrandBoss) addSpawn(LINDVIOR_GROUND, CENTER_LOCATION, false, 0, true);
				_zoneLair.broadcastPacket(new SocialAction(_lindvior.getObjectId(), 1));
				_zoneLair.getPlayersInside().forEach(_lindvior::sendInfo);
				_zoneLair.broadcastPacket(new ExShowScreenMessage(NpcStringId.LINDVIOR_HAS_FALLEN_FROM_THE_SKY, ExShowScreenMessage.TOP_CENTER, 7000));
				startScriptTimer("MOBS_SPAWN_GROUND", 60000, 180000);
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for clearing the boss and resetting the zone.<br>
	 * It also manages the respawn timer and broadcasts messages to players.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (npcId == LINDVIOR_RAID)
		{
			World.broadcastToAllOnlinePlayers(new ExShowScreenMessage(NpcStringId.HONORABLE_WARRIORS_HAVE_DRIVEN_OFF_LINDVIOR_THE_EVIL_WIND_DRAGON, ExShowScreenMessage.TOP_CENTER, 10000, true));
			cancelScriptTimers("MOBS_SPAWN_2");
			cancelScriptTimers("MOBS_SPAWN_3");
			cancelScriptTimers("MOBS_SPAWN_4");
			cancelScriptTimers("MOBS_SPAWN_5");
			cancelScriptTimers("MOBS_SPAWN_GROUND");
			cancelScriptTimers("GENERATOR_MONSTERS");
			
			_zoneLair.getCharactersInside().stream().filter(Creature::isNpc).forEach(Creature::deleteMe);
			startScriptTimer("DECAY_" + npc.getObjectId(), 10000, npc);
			_zoneLair.broadcastPacket(new OnEventTrigger(SECOND_STAGE_EVENT_TRIGGER, false));
			_zoneLair.broadcastPacket(new OnEventTrigger(FIRST_STAGE_EVENT_TRIGGER, true));
			_lionel.deleteMe();
			
			GrandBossManager.getInstance().setStatus(LINDVIOR_RAID, DEAD);
			
			final long baseIntervalMillis = GrandBossConfig.LINDVIOR_SPAWN_INTERVAL * 3600000;
			final long randomRangeMillis = GrandBossConfig.LINDVIOR_SPAWN_RANDOM * 3600000;
			final long respawnTime = baseIntervalMillis + getRandom(-randomRangeMillis, randomRangeMillis);
			final StatSet info = GrandBossManager.getInstance().getStatSet(LINDVIOR_RAID);
			info.set("respawn_time", System.currentTimeMillis() + respawnTime);
			GrandBossManager.getInstance().setStatSet(LINDVIOR_RAID, info);
			startScriptTimer("unlock_lindvior", respawnTime);
		}
		else if (npcId == NPC_GENERATOR)
		{
			_zoneLair.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_GENERATOR_HAS_BEEN_DESTROYED, ExShowScreenMessage.TOP_CENTER, 5000, true));
			clean();
			startScriptTimer("COLLAPSE_FAIL", 20000);
		}
	}
	
	/**
	 * Handles the dialogue when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method checks if the {@code Npc} is a generator and returns specific HTML files accordingly.<br>
	 * If it is not a generator, it calls the superclass implementation.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.getId() == NPC_GENERATOR)
		{
			return npc.getDisplayEffect() == 1 ? "19477.html" : "19477-01.html";
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * Handles the logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method is triggered by zone transition events.
	 * @param character The {@code Creature} that entered the zone.
	 * @param zone The type of {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature character, ZoneType zone)
	{
		cancelScriptTimers("COLLAPSE_CLEAN");
		cancelScriptTimers("COLLAPSE_FAIL");
		cancelScriptTimers("COLLAPSE_TIMEOUT");
	}
	
	/**
	 * This method is called when a {@code Creature} leaves a specific {@code ZoneType}.<br>
	 * It checks if there are any players remaining inside the zone.<br>
	 * If the zone is empty, it schedules a task to fail the current boss state after 900 seconds.
	 * @param character The {@code Creature} that exited the zone.
	 * @param zone The {@code ZoneType} that was exited.
	 */
	@Override
	public void onExitZone(Creature character, ZoneType zone)
	{
		if (zone.getPlayersInside().isEmpty())
		{
			startScriptTimer("COLLAPSE_TIMEOUT", 900000);
		}
	}
	
	/**
	 * Sends event trigger packets to all players in the zone.<br>
	 * This method creates multiple {@code OnEventTrigger} packets based on the provided IDs.<br>
	 * It then broadcasts each packet to the current lair zone.
	 * @param status The status of the event trigger, such as {@code true} or {@code false}.
	 * @param triggers A variable number of integer IDs representing the specific events to trigger.
	 */
	private void sendEventTrigger(boolean status, int... triggers)
	{
		final ServerPacket[] packets = new ServerPacket[triggers.length];
		for (int i = 0; i < triggers.length; i++)
		{
			packets[i] = new OnEventTrigger(triggers[i], status);
		}
		
		for (ServerPacket packet : packets)
		{
			_zoneLair.broadcastPacket(packet);
		}
	}
	
	/**
	 * Spawns a specific number of servitors at a location.<br>
	 * The method calculates a random position within the given radius.<br>
	 * It adds the new entities to the monster spawn list.
	 * @param count The total number of servitors to spawn.
	 * @param radius The distance from the center to randomize the spawn position.
	 * @param loc The base {@code Location} where the servitors will appear.
	 * @param npcIds The array of {@code int} IDs used to select the servitor types.
	 */
	private void spawnServitor(int count, int radius, Location loc, int... npcIds)
	{
		int x = loc.getX();
		int y = loc.getY();
		if (radius > 0)
		{
			x += getRandom(-radius, radius);
			y += getRandom(-radius, radius);
		}
		
		for (int i = 0; i < count; i++)
		{
			_monsterSpawn.add(addSpawn(getRandomEntry(npcIds), x, y, loc.getZ(), loc.getHeading(), true, 0, true));
		}
	}
	
	/**
	 * Checks if a specific bitwise flag is present within a value.<br>
	 * It performs a bitwise AND operation to verify the state.
	 * @param value The integer value containing the flags.
	 * @param flag The specific flag to check for.
	 * @return {@code true} if all bits in {@code flag} are set in {@code value}, otherwise {@code false}.
	 */
	private static boolean hasFlag(int value, int flag)
	{
		return (value & flag) == flag;
	}
	
	/**
	 * Schedules the initial task for the Lindvior boss.<br>
	 * This method starts a delayed execution of {@code nextStage(1)} after 3000 milliseconds.<br>
	 * It ensures that only one social task is scheduled at a time.
	 */
	public void setLindviorSpawnTask()
	{
		synchronized (this)
		{
			if (!hasScriptTimer("SOCIAL"))
			{
				startScriptTimer("SOCIAL", 3000);
			}
		}
	}
	
	/**
	 * Handles logic when a creature receives damage.<br>
	 * This method rewards players inside the lair with random items based on the current boss status.
	 * @param event The {@code OnCreatureDamageReceived} event containing damage details.
	 */
	@RegisterEvent(EventType.ON_CREATURE_DAMAGE_RECEIVED)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(LINDVIOR_FLY)
	@Id(LINDVIOR_RAID)
	@Id(LINDVIOR_GROUND)
	public void onCreatureDamageReceived(OnCreatureDamageReceived event)
	{
		_zoneLair.getPlayersInside().forEach(p ->
		{
			switch (_status)
			{
				case 0:
				case 1:
				{
					giveItemRandomly(p, null, LINDVIORS_SCALE, 1, -1, 0.015, true);
					break;
				}
				case 2:
				{
					giveItemRandomly(p, null, LINDVIORS_SCALE, 2, -1, 0.015, true);
					break;
				}
				case 3:
				case 4:
				{
					giveItemRandomly(p, null, LINDVIORS_SCALE, 3, -1, 0.015, true);
					break;
				}
				case 5:
				{
					giveItemRandomly(p, null, LINDVIORS_SCALE, 4, -1, 0.015, true);
					break;
				}
			}
		});
	}
	
	/**
	 * This is the main entry point for the {@code Lindvior} class.<br>
	 * It initializes a new instance of the boss.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Lindvior();
	}
}
