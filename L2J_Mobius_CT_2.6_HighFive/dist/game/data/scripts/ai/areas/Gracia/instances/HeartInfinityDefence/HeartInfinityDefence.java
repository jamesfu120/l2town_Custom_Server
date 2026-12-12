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
package ai.areas.Gracia.instances.HeartInfinityDefence;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.config.GraciaSeedsConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.CommandChannel;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q00697_DefendTheHallOfErosion.Q00697_DefendTheHallOfErosion;

/**
 * Manages the logic for the {@code HeartInfinityDefence} instance.<br>
 * This script handles the defense mechanics and progression for players within this specific area.
 */
public class HeartInfinityDefence extends Script
{
	private static final String qn = "HeartInfinityDefence";
	private static final int INSTANCEID = 122;
	
	private static final int ABYSSGAZE = 32539;
	private static final int ALIVETUMOR = 18708;
	private static final int DEADTUMOR = 32535;
	private static final int SOULWAGON = 22523;
	private static final int REGENERATION_COFFIN = 18709;
	private static final int maxCoffins = 20;
	
	Npc preawakenedEchmus = null;
	protected int coffinsCreated = 0;
	protected long tumorRespawnTime = 0;
	protected long wagonRespawnTime = 0;
	protected boolean conquestBegun = false;
	protected boolean conquestEnded = false;
	
	private static final int[] ENTER_TELEPORT =
	{
		-179284,
		205990,
		-15520
	};
	
	private static int[] NOTMOVE =
	{
		18668,
		18711,
		ALIVETUMOR,
		DEADTUMOR
	};
	
	private static final int[] MONSTERS =
	{
		22516,
		22520,
		22522,
		22524
	};
	
	protected static final int[][] ROOMS_MOBS =
	{
		// @formatter:off
		{22520, -179949, 206751, -15521, 0, 60, 1},
		{22522, -179949, 206505, -15522, 0, 60, 1},
		{22532, -180207, 206362, -15512, 0, 60, 1},
		{22520, -180046, 206109, -15511, 0, 60, 1},
		{22526, -179843, 205686, -15511, 0, 60, 1},
		{22522, -179658, 206002, -15518, 0, 60, 1},
		{22526, -179465, 205648, -15498, 0, 60, 1},
		{22520, -179262, 205896, -15536, 0, 60, 1},
		{22526, -178907, 205950, -15509, 0, 60, 1},
		{22532, -179128, 206423, -15528, 0, 60, 1},
		{22522, -179262, 206890, -15524, 0, 60, 1},
		{22516, -177238, 208020, -15521, 0, 60, 1},
		{22522, -177202, 207533, -15516, 0, 60, 1},
		{22532, -176900, 207515, -15511, 0, 60, 1},
		{22524, -176847, 208022, -15523, 0, 60, 1},
		{22516, -176187, 207648, -15499, 0, 60, 1},
		{22522, -176044, 208039, -15524, 0, 60, 1},
		{22532, -176346, 208233, -15533, 0, 60, 1},
		{22524, -176440, 208594, -15527, 0, 60, 1},
		{22516, -176938, 208543, -15529, 0, 60, 1},
		{22524, -176763, 208108, -15523, 0, 60, 1},
		{22522, -176483, 207762, -15520, 0, 60, 1},
		{22526, -177125, 210766, -15517, 0, 60, 1},
		{22520, -176810, 210587, -15515, 0, 60, 1},
		{22522, -176820, 210975, -15528, 0, 60, 1},
		{22524, -176412, 210873, -15510, 0, 60, 1},
		{22526, -176261, 211197, -15511, 0, 60, 1},
		{22520, -176241, 211649, -15503, 0, 60, 1},
		{22522, -176656, 211884, -15516, 0, 60, 1},
		{22524, -176798, 211540, -15541, 0, 60, 1},
		{22526, -177130, 211694, -15533, 0, 60, 1},
		{22520, -177436, 211384, -15519, 0, 60, 1},
		{22522, -177138, 211159, -15524, 0, 60, 1},
		{22526, -179311, 212338, -15521, 0, 60, 1},
		{22522, -178985, 212502, -15513, 0, 60, 1},
		{22516, -179313, 212730, -15522, 0, 60, 1},
		{22520, -178966, 213036, -15510, 0, 60, 1},
		{22526, -179352, 213172, -15511, 0, 60, 1},
		{22522, -179696, 213427, -15514, 0, 60, 1},
		{22516, -180096, 213140, -15519, 0, 60, 1},
		{22520, -179957, 212724, -15530, 0, 60, 1},
		{22522, -180240, 212578, -15518, 0, 60, 1},
		{22520, -179891, 212271, -15520, 0, 60, 1},
		{22516, -179593, 212488, -15523, 0, 60, 1},
		{22516, -181746, 211163, -15515, 0, 60, 1},
		{22522, -182002, 211394, -15522, 0, 60, 1},
		{22526, -181796, 211647, -15511, 0, 60, 1},
		{22516, -182160, 211615, -15518, 0, 60, 1},
		{22520, -182322, 211843, -15510, 0, 60, 1},
		{22522, -182720, 211686, -15519, 0, 60, 1},
		{22520, -182721, 211231, -15535, 0, 60, 1},
		{22516, -182957, 210874, -15515, 0, 60, 1},
		{22526, -182705, 210606, -15526, 0, 60, 1},
		{22520, -182359, 210871, -15526, 0, 60, 1},
		{22522, -182051, 210644, -15521, 0, 60, 1},
		{22524, -181994, 208452, -15514, 0, 60, 1},
		{22516, -182342, 208661, -15510, 0, 60, 1},
		{22526, -182471, 208349, -15519, 0, 60, 1},
		{22520, -182960, 208335, -15504, 0, 60, 1},
		{22524, -182751, 207925, -15514, 0, 60, 1},
		{22516, -182671, 207442, -15531, 0, 60, 1},
		{22520, -182276, 207438, -15527, 0, 60, 1},
		{22526, -181975, 207353, -15520, 0, 60, 1},
		{22524, -181989, 207795, -15527, 0, 60, 1},
		{22516, -181744, 207997, -15520, 0, 60, 1},
		{22520, -182318, 208070, -15523, 0, 60, 1},
		{18667, -178430, 211520, -15504, 28672, 120, 1},
		{18668, -177341, 209129, -15504, 16384, 120, 1},
		{18711, -178067, 207862, -15504, 8192, 120, 1},
		{18667, -180679, 207614, -15520, 61439, 120, 1},
		{18668, -181761, 209949, -15520, 49151, 120, 1},
		{18711, -180328, 211686, -15504, 36863, 120, 1}
	};
	
	protected static final int[][] ROOMS_TUMORS =
	{
		{32535, -179779, 212540, -15520, 49151, 0, 1},
		{32535, -177028, 211135, -15520, 36863, 0, 1},
		{32535, -176355, 208043, -15520, 28672, 0, 1},
		{32535, -179284, 205990, -15520, 16384, 0, 1},
		{32535, -182268, 208218, -15520, 4096, 0, 1},
		{32535, -182069, 211140, -15520, 61439, 0, 1}
	};
	
	protected static final int[][] ROOMS_ALIVE_TUMORS =
	{
		{18708, -179779, 212540, -15520, 49151, 0, 1},
		{18708, -177028, 211135, -15520, 36863, 0, 1},
		{18708, -176355, 208043, -15520, 28672, 0, 1},
		{18708, -179284, 205990, -15520, 16384, 0, 1},
		{18708, -182268, 208218, -15520, 4096, 0, 1},
		{18708, -182069, 211140, -15520, 61439, 0, 1}
	};
	
	protected static final int[][] ROOMS_BOSSES =
	{
		{25637, -179303, 213090, -15504, 49151, 0, 1},
		{25638, -176426, 211219, -15504, 36863, 0, 1},
		{25639, -177040, 207870, -15504, 28672, 0, 1},
		{25640, -179762, 206479, -15504, 16384, 0, 1},
		{25641, -182388, 207599, -15504, 4096, 0, 1},
		{25642, -182733, 211096, -15504, 61439, 0, 1}
	};
	
	protected static int[][] SOULWAGON_SPAWN =
	{
		{SOULWAGON, -180003, 206703, -15520, 0, 0, -1},
		{SOULWAGON, -180056, 216162, -15511, 0, 0, -1},
		{SOULWAGON, -179586, 205657, -15499, 0, 0, -1},
		{SOULWAGON, -179029, 205991, -15518, 0, 0, -1},
		{SOULWAGON, -178960, 206658, -15526, 0, 0, -1},
		{SOULWAGON, -179350, 206484, -15524, 0, 0, -1},
		{SOULWAGON, -179526, 206900, -15520, 0, 0, -1},
		{SOULWAGON, -179329, 205916, -15532, 0, 0, -1}
		// @formatter:on
	};
	
	/**
	 * Initializes the {@code HeartInfinityDefence} instance.<br>
	 * This constructor registers all necessary NPCs, spawn IDs, and event handlers.<br>
	 * It also sets the default respawn times for tumors and wagons.
	 */
	public HeartInfinityDefence()
	{
		addStartNpc(ABYSSGAZE);
		addTalkId(ABYSSGAZE);
		addStartNpc(DEADTUMOR);
		addTalkId(DEADTUMOR);
		addStartNpc(32536);
		addTalkId(32536);
		
		for (int id : NOTMOVE)
		{
			addSpawnId(id);
		}
		
		addSpawnId(SOULWAGON);
		
		addAggroRangeEnterId(18668);
		
		addKillId(ALIVETUMOR);
		addKillId(18711);
		
		tumorRespawnTime = 180 * 1000;
		wagonRespawnTime = 60 * 1000;
		
		addEnterZoneId(200032);
	}
	
	/**
	 * Moves a {@code Player} to a specific location.<br>
	 * This method updates the player's instance and coordinates.
	 * @param player The {@code Player} object to move.
	 * @param coords An array containing the X, Y, and Z coordinates.
	 * @param world The target {@code Instance}.
	 */
	private void teleportPlayer(Player player, int[] coords, Instance world)
	{
		player.teleToLocation(coords[0], coords[1], coords[2], world);
	}
	
	/**
	 * Verifies if a {@code Player} meets the requirements to enter the instance.<br>
	 * Checks for GM status, party leadership, and group size limits.<br>
	 * Validates that all members are within the correct level range and physical distance.<br>
	 * Ensures no member is currently under a re-entry cooldown.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	private boolean checkConditions(Player player)
	{
		if (player.isGM())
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
		
		final CommandChannel commandChannel = party.getCommandChannel();
		if ((commandChannel == null) || (commandChannel.getLeader() != player))
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return false;
		}
		
		final int memberSize = commandChannel.getMembers().size();
		if ((memberSize < GraciaSeedsConfig.HEART_DEFENCE_MIN_PLAYERS) || (memberSize > GraciaSeedsConfig.HEART_DEFENCE_MAX_PLAYERS)) // 18 27
		{
			commandChannel.broadcastPacket(new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY));
			return false;
		}
		
		for (Player partyMember : commandChannel.getMembers())
		{
			final int memberLevel = partyMember.getLevel();
			if ((memberLevel < 75) || (memberLevel > 85))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				commandChannel.broadcastPacket(sm);
				return false;
			}
			
			if (!LocationUtil.checkIfInRange(1000, player, partyMember, true))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(partyMember);
				commandChannel.broadcastPacket(sm);
				return false;
			}
			
			if (System.currentTimeMillis() < InstanceManager.getInstance().getInstanceTime(partyMember, INSTANCEID))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_MAY_NOT_RE_ENTER_YET);
				sm.addPcName(partyMember);
				commandChannel.broadcastPacket(sm);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Moves a {@code Player} into the instance at the specified coordinates.<br>
	 * This method checks if the player is already in an instance before proceeding.<br>
	 * If conditions are met, it creates a new {@code Instance} and teleports all relevant members.
	 * @param player The {@code Player} entering the instance.
	 * @param coords The destination coordinates for teleportation.
	 */
	protected void enterInstance(Player player, int[] coords)
	{
		Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		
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
			world.setParameter("npcList", new ArrayList<>());
			world.setParameter("deadTumors", new ArrayList<>());
			LOGGER.info("Heart Infinity Defence started " + INSTANCEID + " Instance: " + world.getId() + " created by player: " + player.getName());
			
			if (player.isGM())
			{
				teleportPlayer(player, coords, world);
				world.addAllowed(player);
			}
			
			final Party party = player.getParty();
			if ((party == null) || (party.getCommandChannel() == null))
			{
				teleportPlayer(player, coords, world);
				world.addAllowed(player);
			}
			else
			{
				for (Player partyMember : party.getCommandChannel().getMembers())
				{
					teleportPlayer(partyMember, coords, world);
					world.addAllowed(partyMember);
					if (partyMember.getQuestState(qn) == null)
					{
						newQuestState(partyMember);
					}
				}
			}
			
			world.setParameter("startTime", System.currentTimeMillis());
			final StatSet params = new StatSet();
			params.set("world", world);
			startScriptTimer("FINISH_TASK_" + world.getId(), params, 30 * 60000, null, player);
			startScriptTimer("TIMER_TASK_" + world.getId(), params, 298 * 1000, 5 * 60 * 1000, null, player);
			conquestBegins(world, player);
		}
	}
	
	/**
	 * This method initiates the conquest sequence within the instance.<br>
	 * It schedules a series of events including mob spawning and door opening.<br>
	 * It also sets up periodic tasks for tumor respawns and wagon spawns.
	 * @param world The {@code Instance} object representing the current instance environment.
	 * @param player The {@code Player} the timers are bound to.
	 */
	private void conquestBegins(Instance world, Player player)
	{
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("CONQUEST_BEGINS_" + world.getId(), params, 20000, null, player);
	}
	
	/**
	 * Spawns a regeneration coffin at the location of an {@code Npc}.<br>
	 * This method adds the coffin to the current {@code Instance}.
	 * @param npc The {@code Npc} used to determine the spawn location.
	 * @param world The {@code Instance} where the coffin will be spawned.
	 */
	void spawnCoffin(Npc npc, Instance world)
	{
		addSpawn(REGENERATION_COFFIN, npc.getLocation(), world.getId());
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method processes warping logic and item consumption based on the event name.
	 * @param event The unique identifier for the event to be processed.
	 * @param npc The {@code Npc} entity associated with the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} value, which is always an empty string.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (event.startsWith("warpechmus"))
			{
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.S1_S_PARTY_HAS_MOVED_TO_A_DIFFERENT_LOCATION_THROUGH_THE_CRACK_IN_THE_TUMOR, 2, 8000));
				for (Player partyMember : player.getParty().getMembers())
				{
					if (partyMember.isInsideRadius3D(player, 800))
					{
						partyMember.teleToLocation(-179548, 209584, -15504, 0, true);
					}
				}
			}
			else if (event.startsWith("reenterechmus"))
			{
				player.destroyItemByItemId(ItemProcessType.FEE, 13797, 3, player, true);
				for (Player partyMember : player.getParty().getMembers())
				{
					if (partyMember.isInsideRadius3D(player, 400))
					{
						partyMember.teleToLocation(-179548, 209584, -15504, 0, true);
					}
				}
			}
			else if (event.startsWith("warp"))
			{
				final StatSet params = world.getParameters();
				final List<Npc> deadTumors = params.getList("deadTumors", Npc.class);
				final Npc victim = params.getObject("deadTumor", Npc.class);
				if (victim != null)
				{
					deadTumors.add(victim);
				}
				
				player.destroyItemByItemId(ItemProcessType.FEE, 13797, 1, player, true);
				final Location loc = deadTumors.get(getRandom(deadTumors.size())).getLocation();
				if (loc != null)
				{
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.S1_S_PARTY_HAS_MOVED_TO_A_DIFFERENT_LOCATION_THROUGH_THE_CRACK_IN_THE_TUMOR, 2, 8000));
					for (Player partyMember : player.getParty().getMembers())
					{
						if (partyMember.isInsideRadius3D(player, 500))
						{
							partyMember.teleToLocation(loc, true);
						}
					}
				}
			}
		}
		
		return "";
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.startsWith("CONQUEST_BEGINS_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_CAN_HEAR_THE_UNDEAD_OF_EKIMUS_RUSHING_TOWARD_YOU_S1_S2_IT_HAS_NOW_BEGUN, 2, 8000));
			final int worldId = world.getId();
			for (int[] spawn1 : ROOMS_MOBS)
			{
				for (int i1 = 0; i1 < spawn1[6]; i1++)
				{
					final Spawn npcSpawn = addSpawn(spawn1[0], spawn1[1], spawn1[2], spawn1[3], spawn1[4], false, 0, false, worldId).getSpawn();
					npcSpawn.setRespawnDelay(spawn1[5]);
					npcSpawn.setAmount(1);
					if (spawn1[5] > 0)
					{
						npcSpawn.startRespawn();
					}
					else
					{
						npcSpawn.stopRespawn();
					}
				}
			}
			
			final List<Npc> deadTumors = world.getParameters().getList("deadTumors", Npc.class);
			for (int[] spawn2 : ROOMS_TUMORS)
			{
				for (int i2 = 0; i2 < spawn2[6]; i2++)
				{
					deadTumors.add(addSpawn(spawn2[0], spawn2[1], spawn2[2], spawn2[3], spawn2[4], false, 0, false, worldId));
				}
			}
			
			world.getDoor(14240102).openMe();
			preawakenedEchmus = addSpawn(29161, -179534, 208510, -15496, 16342, false, 0, false, worldId);
			
			final StatSet timerParams = new StatSet();
			timerParams.set("world", world);
			startScriptTimer("SPAWN_COFFINS_" + worldId, timerParams, 60000, null, player);
			startScriptTimer("ALIVE_TUMORS_" + worldId, timerParams, tumorRespawnTime, null, player);
			startScriptTimer("WAGON_SPAWN_" + worldId, timerParams, 1000, wagonRespawnTime, null, player);
		}
		else if (event.startsWith("SPAWN_COFFINS_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			final List<Npc> deadTumors = world.getParameters().getList("deadTumors", Npc.class);
			if (!conquestEnded && !deadTumors.isEmpty())
			{
				for (Npc deadTumor : deadTumors)
				{
					if (deadTumor != null)
					{
						spawnCoffin(deadTumor, world);
					}
				}
			}
		}
		else if (event.startsWith("ALIVE_TUMORS_"))
		{
			if (!conquestEnded)
			{
				final Instance world = params.getObject("world", Instance.class);
				final List<Npc> deadTumors = world.getParameters().getList("deadTumors", Npc.class);
				if (!deadTumors.isEmpty())
				{
					for (Npc npc3 : deadTumors)
					{
						if (npc3 != null)
						{
							npc3.deleteMe();
						}
					}
					
					deadTumors.clear();
				}
				
				final int worldId = world.getId();
				for (int[] spawn : ROOMS_ALIVE_TUMORS)
				{
					for (int i = 0; i < spawn[6]; i++)
					{
						final Npc npc4 = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, worldId);
						npc4.setCurrentHp(npc4.getMaxHp() * .5);
						deadTumors.add(npc4);
					}
				}
				
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_HAS_COMPLETELY_REVIVED_NEKIMUS_STARTED_TO_REGAIN_HIS_ENERGY_AND_IS_DESPERATELY_LOOKING_FOR_HIS_PREY, 2, 8000));
			}
		}
		else if (event.startsWith("WAGON_SPAWN_"))
		{
			addSpawn(SOULWAGON, -179544, 207400, -15496, 0, false, 0, false, params.getObject("world", Instance.class).getId());
		}
		else if (event.startsWith("TUMOR_REVIVAL_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			final StatSet worldParams = world.getParameters();
			worldParams.getObject("deadTumor", Npc.class).deleteMe();
			final Npc alivetumor = addSpawn(ALIVETUMOR, params.getObject("loc", Location.class), world.getId());
			alivetumor.setCurrentHp(alivetumor.getMaxHp() * .25);
			worldParams.getList("npcList", Npc.class).add(alivetumor);
			wagonRespawnTime -= 10000;
			broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_HAS_COMPLETELY_REVIVED_NEKIMUS_STARTED_TO_REGAIN_HIS_ENERGY_AND_IS_DESPERATELY_LOOKING_FOR_HIS_PREY, 2, 8000));
		}
		else if (event.startsWith("TIMER_TASK_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			final long time = ((world.getParameters().getLong("startTime", 0) + (25 * 60 * 1000)) - System.currentTimeMillis()) / 60000;
			if (time == 0)
			{
				conquestConclusion(world);
			}
			else
			{
				if (time == 15)
				{
					for (int[] spawn : ROOMS_BOSSES)
					{
						for (int i = 0; i < spawn[6]; i++)
						{
							addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, world.getId());
						}
					}
				}
			}
		}
		else if (event.startsWith("FINISH_TASK_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			conquestEnded = true;
			final Instance inst = InstanceManager.getInstance().getInstance(world.getId());
			if (inst != null)
			{
				for (Player member : world.getAllowed())
				{
					final QuestState qs = member.getQuestState(Q00697_DefendTheHallOfErosion.class.getSimpleName());
					if ((qs != null) && qs.isCond(1))
					{
						qs.set("defenceDone", 1);
					}
				}
				
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.CONGRATULATIONS_YOU_HAVE_SUCCEEDED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
				inst.removeNpcs();
				inst.setDuration(5);
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * This method checks if the player has started the quest and teleports them if they talk to specific NPCs.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return An empty {@code String}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		QuestState qs = player.getQuestState(qn);
		if (qs == null)
		{
			qs = newQuestState(player);
		}
		
		if (npcId == ABYSSGAZE)
		{
			enterInstance(player, ENTER_TELEPORT);
		}
		
		return "";
	}
	
	/**
	 * This method is called when a {@code Player} enters the aggro range of an {@code Npc}.<br>
	 * It handles specific logic for spawning monsters and killing the NPC if certain conditions are met.
	 * @param npc The {@code Npc} that was entered by the player.
	 * @param player The {@code Player} who entered the aggro range.
	 * @param isSummon A boolean indicating if the action involves a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (npc.getId() == 18668)
			{
				for (int i = 0; i < getRandom(1, 4); i++)
				{
					addSpawn(getRandomEntry(MONSTERS), npc.getLocation(), world.getId());
				}
				
				npc.doDie(npc);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It configures the movement and AI behavior of the spawned entity.<br>
	 * Specific logic is applied to non-moving NPCs and the soul wagon.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(NOTMOVE, npcId))
		{
			npc.setRandomWalking(false);
			npc.setImmobilized(true);
		}
		
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID) && (npcId == SOULWAGON))
		{
			// npc.asMonster().setPassive(true);
			npc.asMonster().getAI().setIntentionIdle();
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles specific logic for unique NPCs like the tumor.<br>
	 * It manages item drops, world state updates, and scheduled respawns.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who killed the NPC.
	 * @param isSummon Indicates if the NPC was a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			final Location loc = npc.getLocation();
			final int npcId = npc.getId();
			if (npcId == ALIVETUMOR)
			{
				npc.dropItem(player, 13797, getRandom(2, 5));
				npc.deleteMe();
				final Npc deadTumor = addSpawn(DEADTUMOR, loc, world.getId());
				world.setParameter("deadTumor", deadTumor);
				world.getParameters().getList("deadTumors", Npc.class).add(deadTumor);
				wagonRespawnTime += 10000;
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_HAS_BEEN_DESTROYED_NTHE_SPEED_THAT_EKIMUS_CALLS_OUT_HIS_PREY_HAS_SLOWED_DOWN, 2, 8000));
				
				final StatSet timerParams = new StatSet();
				timerParams.set("world", world);
				timerParams.set("loc", loc);
				startScriptTimer("TUMOR_REVIVAL_" + deadTumor.getObjectId(), timerParams, tumorRespawnTime, null, player);
			}
			
			if (npcId == 18711)
			{
				tumorRespawnTime += 5 * 1000;
			}
		}
	}
	
	/**
	 * This method is called when a wagon arrives at its destination.<br>
	 * It checks if the required number of coffins have been created.<br>
	 * If the goal is met, it triggers the conquest conclusion.<br>
	 * Otherwise, it broadcasts a message to all players regarding the remaining count.
	 * @param npc The {@code Npc} that triggered the arrival event.
	 * @param world The {@code Instance} where the action occurs.
	 */
	protected void notifyWagonArrived(Npc npc, Instance world)
	{
		coffinsCreated++;
		if (coffinsCreated == 20)
		{
			conquestConclusion(world);
		}
		else
		{
			preawakenedEchmus.broadcastPacket(new NpcSay(preawakenedEchmus.getObjectId(), ChatType.SHOUT, preawakenedEchmus.getId(), NpcStringId.BRING_MORE_MORE_SOULS));
			final ExShowScreenMessage message = new ExShowScreenMessage(NpcStringId.THE_SOUL_COFFIN_HAS_AWAKENED_EKIMUS_IF_S1_MORE_SOUL_COFFIN_S_ARE_CREATED_THE_DEFENSE_OF_THE_HEART_OF_IMMORTALITY_WILL_FAIL, 2, 8000);
			message.addStringParameter(Integer.toString(maxCoffins - coffinsCreated));
			broadCastPacket(world, message);
		}
	}
	
	/**
	 * Handles the logic for ending a conquest.<br>
	 * This method cancels all active timer tasks in the world.<br>
	 * It broadcasts a failure message to all players.<br>
	 * Finally, it cleans up NPCs and resets the instance duration.
	 * @param world The {@code Instance} object containing the current instance data.
	 */
	protected void conquestConclusion(Instance world)
	{
		final int instanceId = world.getId();
		cancelScriptTimers("TIMER_TASK_" + instanceId);
		cancelScriptTimers("FINISH_TASK_" + instanceId);
		cancelScriptTimers("WAGON_SPAWN_" + instanceId);
		
		broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_HAVE_FAILED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
		
		conquestEnded = true;
		final Instance inst = InstanceManager.getInstance().getInstance(world.getId());
		if (inst != null)
		{
			inst.removeNpcs();
			inst.setDuration(5);
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method checks if the creature is an attackable entity.<br>
	 * It specifically handles the arrival of the soul wagon in the world.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of the zone entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isAttackable())
		{
			final Attackable npc = creature.asAttackable();
			final Instance world = npc.getInstanceWorld();
			if ((world != null) && (world.getTemplateId() == INSTANCEID))
			{
				if (npc.getId() == SOULWAGON)
				{
					notifyWagonArrived(npc, world);
					npc.deleteMe();
				}
			}
		}
	}
	
	/**
	 * Sends a {@code ServerPacket} to all online players in the instance.<br>
	 * It checks if the player is currently inside the correct {@code Instance}.
	 * @param world The {@code Instance} containing the players.
	 * @param packet The {@code ServerPacket} to be sent to each player.
	 */
	protected void broadCastPacket(Instance world, ServerPacket packet)
	{
		for (Player player : world.getAllowed())
		{
			if ((player != null) && player.isOnline() && (player.getInstanceId() == world.getId()))
			{
				player.sendPacket(packet);
			}
		}
	}
}
