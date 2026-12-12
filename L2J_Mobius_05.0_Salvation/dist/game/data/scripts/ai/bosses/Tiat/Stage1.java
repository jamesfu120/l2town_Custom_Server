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
package ai.bosses.Tiat;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.TrapAction;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.Trap;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.GraciaSeedsManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.PolygonTerritory;

/**
 * This class handles the logic for the first stage of the Seed of Destruction instance zone.<br>
 * It manages the progression and mechanics specific to this initial area.
 * @author Gigiikun
 */
public class Stage1 extends InstanceScript implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(Stage1.class.getName());
	
	private static class SODSpawn
	{
		public SODSpawn()
		{
		}
		
		boolean isZone = false;
		boolean isNeededNextFlag = false;
		int npcId;
		int x = 0;
		int y = 0;
		int z = 0;
		int h = 0;
		int zone = 0;
		int count = 0;
	}
	
	// Spawn data
	private final Map<Integer, PolygonTerritory> _spawnZoneList = new HashMap<>();
	private final Map<Integer, List<SODSpawn>> _spawnList = new HashMap<>();
	
	// Locations
	private static final Location ENTER_TELEPORT_2 = new Location(-245800, 220488, -12112);
	private static final Location CENTER_TELEPORT = new Location(-245802, 220528, -12104);
	
	// Traps/Skills
	private static final int[] TRAP_18771_NPCS =
	{
		22541,
		22544,
		22541,
		22544
	};
	private static final int[] TRAP_OTHER_NPCS =
	{
		22546,
		22546,
		22538,
		22537
	};
	
	// NPCs
	private static final int ALENOS = 32526;
	private static final int TELEPORT = 32601;
	
	// Monsters
	private static final int OBELISK = 18776;
	private static final int POWERFUL_DEVICE = 18777;
	private static final int THRONE_POWERFUL_DEVICE = 18778;
	private static final int SPAWN_DEVICE = 18696;
	private static final int TIAT = 29163;
	private static final int TIAT_GUARD = 29162;
	private static final int TIAT_GUARD_NUMBER = 5;
	private static final int TIAT_VIDEO_NPC = 29169;
	private static final Location MOVE_TO_TIAT = new Location(-250403, 207273, -11952, 16384);
	private static final Location MOVE_TO_DOOR = new Location(-251432, 214905, -12088, 16384);
	
	// TODO: handle this better
	private static final int[] SPAWN_MOB_IDS =
	{
		22536,
		22537,
		22538,
		22539,
		22540,
		22541,
		22542,
		22543,
		22544,
		22547,
		22550,
		22551,
		22552,
		22596
	};
	
	// Doors/Walls/Zones
	private static final int[] ATTACKABLE_DOORS =
	{
		12240005,
		12240006,
		12240007,
		12240008,
		12240009,
		12240010,
		12240013,
		12240014,
		12240015,
		12240016,
		12240017,
		12240018,
		12240021,
		12240022,
		12240023,
		12240024,
		12240025,
		12240026,
		12240028,
		12240029,
		12240030
	};
	private static final int[] ENTRANCE_ROOM_DOORS =
	{
		12240001,
		12240002
	};
	private static final int[] SQUARE_DOORS =
	{
		12240003,
		12240004,
		12240011,
		12240012,
		12240019,
		12240020
	};
	private static final int SCOUTPASS_DOOR = 12240027;
	private static final int FORTRESS_DOOR = 12240030;
	private static final int THRONE_DOOR = 12240031;
	
	// Zone
	private static final int VIDEO_ZONE = 60010;
	
	// Misc
	private static final int TEMPLATE_ID = 110; // this is the client number
	private static final int MAX_DEVICESPAWNEDMOBCOUNT = 100; // prevent too much mob spawn
	
	/**
	 * Initializes the {@code Stage1} instance.<br>
	 * This constructor sets up initial NPCs, traps, and zone behaviors.<br>
	 * It calls {@code load} to load configuration data.
	 */
	public Stage1()
	{
		super(TEMPLATE_ID);
		load();
		addStartNpc(ALENOS, TELEPORT);
		addTalkId(ALENOS, TELEPORT);
		addAttackId(OBELISK, TIAT);
		addSpawnId(OBELISK, POWERFUL_DEVICE, THRONE_POWERFUL_DEVICE);
		addKillId(OBELISK, TIAT, TIAT_GUARD);
		for (int i = 18771; i <= 18774; i++)
		{
			addTrapActionId(i);
		}
		
		addEnterZoneId(VIDEO_ZONE);
		addInstanceCreatedId(TEMPLATE_ID);
		addDespawnId(SPAWN_DEVICE);
	}
	
	/**
	 * Handles specific timer events triggered within the instance.<br>
	 * This method processes logic for spawning mobs, checking door status, and managing NPC health.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} object associated with the event.
	 * @param player The {@code Player} object involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			switch (event)
			{
				case "Spawn":
				{
					final List<Player> players = new ArrayList<>(world.getPlayers());
					final int deviceCount = world.getParameters().getInt("deviceCount", 0);
					if ((deviceCount < MAX_DEVICESPAWNEDMOBCOUNT) && !players.isEmpty() && !getRandomEntry(players).isDead())
					{
						world.setParameter("deviceCount", deviceCount + 1);
						
						final Attackable mob = addSpawn(getRandomEntry(SPAWN_MOB_IDS), npc.getSpawn().getLocation(), false, 0, false, world.getId()).asAttackable();
						mob.setSeeThroughSilentMove(true);
						mob.setRunning();
						mob.getAI().setIntentionMoveTo(world.getStatus() >= 7 ? MOVE_TO_TIAT : MOVE_TO_DOOR);
					}
					break;
				}
				case "DoorCheck":
				{
					final Door tmp = world.getDoor(FORTRESS_DOOR);
					if (tmp.getCurrentHp() < tmp.getMaxHp())
					{
						world.setParameter("deviceCount", 0);
						spawnFlaggedNPCs(world, 6);
						world.broadcastPacket(new ExShowScreenMessage(NpcStringId.ENEMIES_ARE_TRYING_TO_DESTROY_THE_FORTRESS_EVERYONE_DEFEND_THE_FORTRESS, ExShowScreenMessage.MIDDLE_CENTER, 1000));
					}
					else
					{
						startScriptTimer("DoorCheck", 10000, npc);
					}
					break;
				}
				case "TiatFullHp":
				{
					if (!npc.hasBlockActions() && !npc.isHpBlocked())
					{
						npc.setCurrentHp(npc.getMaxHp());
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Loads the configuration data for the Seed of Destruction.<br>
	 * This method parses the XML datapack file and logs the number of loaded spawn zones.
	 */
	@Override
	public void load()
	{
		parseDatapackFile("data/scripts/ai/bosses/Tiat/SeedOfDestruction.xml");
		LOGGER.info("Seed of Destruction: Loaded " + _spawnZoneList.size() + " spawn zones data.");
	}
	
	/**
	 * Parses the XML document to load spawn data and zone territories.<br>
	 * This method populates the internal spawn lists and kill requirements.<br>
	 * It processes both individual NPC spawns and specific zone areas.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} source of the configuration data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final Set<Integer> killIds = new HashSet<>();
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if (n.getNodeName().equals("list"))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					final String dNodeName = d.getNodeName();
					if (dNodeName.equals("npc"))
					{
						for (Node e = d.getFirstChild(); e != null; e = e.getNextSibling())
						{
							if (e.getNodeName().equals("spawn"))
							{
								NamedNodeMap attrs = e.getAttributes();
								final int npcId = parseInteger(attrs, "npcId");
								final int flag = parseInteger(attrs, "flag");
								if (!_spawnList.containsKey(flag))
								{
									_spawnList.put(flag, new ArrayList<>());
								}
								
								for (Node f = e.getFirstChild(); f != null; f = f.getNextSibling())
								{
									final String fNodeName = f.getNodeName();
									if (fNodeName.equals("loc"))
									{
										attrs = f.getAttributes();
										
										final SODSpawn spw = new SODSpawn();
										spw.npcId = npcId;
										spw.x = parseInteger(attrs, "x");
										spw.y = parseInteger(attrs, "y");
										spw.z = parseInteger(attrs, "z");
										spw.h = parseInteger(attrs, "heading");
										spw.isNeededNextFlag = parseBoolean(attrs, "mustKill", false);
										if (spw.isNeededNextFlag)
										{
											killIds.add(npcId);
										}
										
										_spawnList.get(flag).add(spw);
									}
									else if (fNodeName.equals("zone"))
									{
										attrs = f.getAttributes();
										
										final SODSpawn spw = new SODSpawn();
										spw.npcId = npcId;
										spw.isZone = true;
										spw.zone = parseInteger(attrs, "id");
										spw.count = parseInteger(attrs, "count");
										spw.isNeededNextFlag = parseBoolean(attrs, "mustKill", false);
										if (spw.isNeededNextFlag)
										{
											killIds.add(npcId);
										}
										
										_spawnList.get(flag).add(spw);
									}
								}
							}
						}
					}
					else if (dNodeName.equals("spawnZones"))
					{
						for (Node e = d.getFirstChild(); e != null; e = e.getNextSibling())
						{
							if (e.getNodeName().equals("zone"))
							{
								NamedNodeMap attrs = e.getAttributes();
								final int id = parseInteger(attrs, "id");
								final int minz = parseInteger(attrs, "minZ");
								final int maxz = parseInteger(attrs, "maxZ");
								final PolygonTerritory ter = new PolygonTerritory(id);
								for (Node f = e.getFirstChild(); f != null; f = f.getNextSibling())
								{
									if (f.getNodeName().equals("point"))
									{
										attrs = f.getAttributes();
										final int x = parseInteger(attrs, "x");
										final int y = parseInteger(attrs, "y");
										ter.add(x, y, minz, maxz, 0);
									}
								}
								
								_spawnZoneList.put(id, ter);
							}
						}
					}
				}
			}
		}
		
		addKillId(killIds);
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It initializes the spawn state and configures doors within the {@code Instance}.<br>
	 * Doors that are part of {@code ATTACKABLE_DOORS} are set to be attackable.<br>
	 * All doors in the instance are closed.
	 * @param instance The {@code Instance} being created.
	 * @param player The {@code Player} who entered the instance.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		spawnState(instance);
		for (Door door : instance.getDoors())
		{
			if (ArrayUtil.contains(ATTACKABLE_DOORS, door.getId()))
			{
				door.setIsAttackableDoor(true);
			}
			
			door.closeMe();
		}
	}
	
	/**
	 * Checks if all required NPCs for the progress have been defeated.<br>
	 * It verifies that no living NPCs with a specific script value remain in the {@code Instance}.
	 * @param world The {@code Instance} to check.
	 * @return {@code true} if all target NPCs are dead, {@code false} otherwise.
	 */
	protected boolean checkKillProgress(Instance world)
	{
		return world.getNpcs().stream().noneMatch(n -> !n.isDead() && n.isScriptValue(1));
	}
	
	/**
	 * Spawns NPCs based on a specific flag.<br>
	 * It iterates through the spawn list associated with the provided {@code flag}.<br>
	 * If an NPC is set to a zone, it spawns at a random point within that territory.<br>
	 * Otherwise, it spawns at fixed coordinates.
	 * @param world The {@code Instance} where NPCs will be spawned.
	 * @param flag The integer ID used to identify the specific spawn group.
	 */
	private void spawnFlaggedNPCs(Instance world, int flag)
	{
		for (SODSpawn spw : _spawnList.get(flag))
		{
			if (spw.isZone)
			{
				final PolygonTerritory terr = _spawnZoneList.get(spw.zone);
				if (terr != null)
				{
					for (int i = 0; i < spw.count; i++)
					{
						final Location location = terr.getRandomPoint();
						if (location != null)
						{
							final int x = location.getX();
							final int y = location.getY();
							final int z = location.getZ();
							spawn(world, spw.npcId, x, y, GeoEngine.getInstance().getHeight(x, y, z), getRandom(65535), spw.isNeededNextFlag);
						}
					}
				}
				else
				{
					LOGGER.info("Seed of Destruction: Missing zone " + spw.zone);
				}
			}
			else
			{
				spawn(world, spw.npcId, spw.x, spw.y, spw.z, spw.h, spw.isNeededNextFlag);
			}
		}
	}
	
	/**
	 * Handles the spawning of NPCs based on the current instance status.<br>
	 * It updates the world status and opens specific doors depending on the stage.<br>
	 * This method manages transitions between different phases of the encounter.
	 * @param world The {@code Instance} where the NPCs will be spawned.
	 */
	protected void spawnState(Instance world)
	{
		world.incStatus();
		world.getAliveNpcs().forEach(n -> n.setScriptValue(0));
		switch (world.getStatus() - 1)
		{
			case 0:
			{
				spawnFlaggedNPCs(world, 0);
				break;
			}
			case 1:
			{
				world.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_ENEMIES_HAVE_ATTACKED_EVERYONE_COME_OUT_AND_FIGHT_URGH, 5, 1000));
				for (int i : ENTRANCE_ROOM_DOORS)
				{
					world.openCloseDoor(i, true);
				}
				
				spawnFlaggedNPCs(world, 1);
				break;
			}
			case 4:
			{
				world.broadcastPacket(new ExShowScreenMessage(NpcStringId.OBELISK_HAS_COLLAPSED_DON_T_LET_THE_ENEMIES_JUMP_AROUND_WILDLY_ANYMORE, 5, 1000));
				for (int i : SQUARE_DOORS)
				{
					world.openCloseDoor(i, true);
				}
				
				spawnFlaggedNPCs(world, 4);
				break;
			}
			case 5:
			{
				world.openCloseDoor(SCOUTPASS_DOOR, true);
				spawnFlaggedNPCs(world, 3);
				spawnFlaggedNPCs(world, 5);
				break;
			}
			case 6:
			{
				world.openCloseDoor(THRONE_DOOR, true);
				break;
			}
			case 7:
			{
				spawnFlaggedNPCs(world, 7);
				break;
			}
			case 8:
			{
				world.broadcastPacket(new ExShowScreenMessage(NpcStringId.COME_OUT_WARRIORS_PROTECT_SEED_OF_DESTRUCTION, 5, 1000));
				world.setParameter("deviceCount", 0);
				spawnFlaggedNPCs(world, 8);
				break;
			}
		}
	}
	
	/**
	 * Spawns a specific NPC into the provided instance.<br>
	 * This method handles special logic for traps, quest timers, and minions based on the {@code npcId}.
	 * @param world The {@code Instance} where the NPC will be spawned.
	 * @param npcId The unique identifier of the NPC to spawn.
	 * @param x The X coordinate for the spawn location.
	 * @param y The Y coordinate for the spawn location.
	 * @param z The Z coordinate for the spawn location.
	 * @param h The height value for the spawn location.
	 * @param addToKillTable Whether to add this NPC to the kill table by setting a script value.
	 */
	protected void spawn(Instance world, int npcId, int x, int y, int z, int h, boolean addToKillTable)
	{
		// traps
		if ((npcId >= 18720) && (npcId <= 18774))
		{
			addTrap(npcId, x, y, z, h, world.getId());
			return;
		}
		
		final Npc npc = addSpawn(npcId, x, y, z, h, false, 0, false, world.getId());
		if (addToKillTable)
		{
			npc.setScriptValue(1);
		}
		
		if (npc.isAttackable())
		{
			npc.asAttackable().setSeeThroughSilentMove(true);
		}
		
		if (npcId == TIAT_VIDEO_NPC)
		{
			startScriptTimer("DoorCheck", 10000, npc);
		}
		else if (npcId == SPAWN_DEVICE)
		{
			npc.disableCoreAI(true);
			startScriptTimer("Spawn", 10000, npc, true);
		}
		else if (npcId == TIAT)
		{
			for (int i = 0; i < TIAT_GUARD_NUMBER; i++)
			{
				addMinion(npc.asMonster(), TIAT_GUARD);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It disables the core AI for the spawned entity.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.disableCoreAI(true);
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method checks if the creature is a {@code Player} and triggers instance events.<br>
	 * It can initiate state changes or play movies based on the world status.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The type of {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			final Instance world = creature.getInstanceWorld();
			if ((world != null) && world.isStatus(7))
			{
				spawnState(world);
				final Npc videoNpc = world.getNpc(TIAT_VIDEO_NPC);
				if (videoNpc != null)
				{
					playMovie(World.getVisibleObjectsInRange(videoNpc, Player.class, 8000), Movie.SC_BOSS_TIAT_OPENING);
					videoNpc.deleteMe();
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks the health of specific NPCs to trigger world state changes.<br>
	 * It can also initiate new NPC spawns based on current instance status.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			if (npc.getId() == OBELISK)
			{
				if (world.isStatus(2))
				{
					world.setStatus(4);
					spawnFlaggedNPCs(world, 3);
				}
				else if (world.isStatus(3))
				{
					world.setStatus(4);
					spawnFlaggedNPCs(world, 2);
				}
			}
			else if ((world.getStatus() <= 8) && (npc.getCurrentHp() < (npc.getMaxHp() / 2)))
			{
				spawnState(world);
				startScriptTimer("TiatFullHp", 3000, npc);
				world.setReenterTime();
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates the instance status and triggers specific events based on the NPC type.<br>
	 * It manages state transitions, spawning new entities, and finishing the instance.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			switch (world.getStatus())
			{
				case 1:
				{
					if (checkKillProgress(world))
					{
						spawnState(world);
					}
					break;
				}
				case 2:
				{
					if (checkKillProgress(world))
					{
						world.incStatus();
					}
					break;
				}
				case 4:
				{
					if (npc.getId() == OBELISK)
					{
						spawnState(world);
					}
					break;
				}
				case 5:
				{
					if ((npc.getId() == POWERFUL_DEVICE) && checkKillProgress(world))
					{
						spawnState(world);
					}
					break;
				}
				case 6:
				{
					if ((npc.getId() == THRONE_POWERFUL_DEVICE) && checkKillProgress(world))
					{
						spawnState(world);
					}
					break;
				}
				default:
				{
					if (world.getStatus() >= 7)
					{
						final int npcId = npc.getId();
						if (npcId == TIAT)
						{
							world.incStatus();
							playMovie(World.getVisibleObjectsInRange(npc, Player.class, 8000), Movie.SC_BOSS_TIAT_ENDING_SUCCES);
							world.removeNpcs();
							world.finishInstance();
							GraciaSeedsManager.getInstance().increaseSoDTiatKilled();
						}
						else if (npcId == TIAT_GUARD)
						{
							addMinion(npc.asMonster().getLeader(), TIAT_GUARD);
						}
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} despawns.<br>
	 * This method cancels the "Spawn" quest timer for the specific {@code Npc}.
	 * @param npc The {@code Npc} that has despawned.
	 */
	@Override
	public void onNpcDespawn(Npc npc)
	{
		cancelScriptTimer("Spawn", npc);
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks the current state of the Seed of Destruction instance.<br>
	 * Depending on the state, it either enters the instance or teleports the player.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (npcId == ALENOS)
		{
			final int state = GraciaSeedsManager.getInstance().getSoDState();
			if (state == 1)
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
			else if (state == 2)
			{
				player.teleToLocation(ENTER_TELEPORT_2);
			}
		}
		else
		{
			player.teleToLocation(CENTER_TELEPORT);
		}
		
		return null;
	}
	
	/**
	 * Handles the logic when a {@code Trap} is activated by a {@code Creature}.<br>
	 * This method spawns specific NPCs if the action is {@code TRAP_TRIGGERED}.
	 * @param trap The {@code Trap} instance that was interacted with.
	 * @param trigger The {@code Creature} that triggered the trap.
	 * @param action The type of {@code TrapAction} performed.
	 */
	@Override
	public void onTrapAction(Trap trap, Creature trigger, TrapAction action)
	{
		final Instance world = trap.getInstanceWorld();
		if ((world != null) && (action == TrapAction.TRAP_TRIGGERED))
		{
			final int[] npcs = (trap.getId() == 18771) ? TRAP_18771_NPCS : TRAP_OTHER_NPCS;
			for (int npcId : npcs)
			{
				addSpawn(npcId, trap.getX(), trap.getY(), trap.getZ(), trap.getHeading(), true, 0, true, world.getId());
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code Stage1} class.<br>
	 * It initializes a new instance of {@code Stage1}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Stage1();
	}
}
