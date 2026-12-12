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
package ai.areas.Gracia.instances.HeartInfinityAttack;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.l2jmobius.gameserver.config.GraciaSeedsConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.CommandChannel;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the logic for the {@code HeartInfinityAttack} instance in Gracia.<br>
 * This script manages NPC behaviors and events within this specific area.<br>
 * It coordinates interactions between players, NPCs, and the environment.
 */
public class HeartInfinityAttack extends Script
{
	private static final String qn = "HeartInfinityAttack";
	
	private static final int INSTANCEID = 121;
	private static final int INSTANCEPENALTY = 24;
	
	private static final ZoneType ZONE = ZoneManager.getInstance().getZoneByName("Heart of Infinity Attack");
	
	private static final int ABYSSGAZE = 32539;
	private static final int ALIVETUMOR = 18708;
	private static final int DEADTUMOR = 32535;
	private static final int EKIMUS = 29150;
	private static final int HOUND = 29151;
	private static final int COFFIN = 18710;
	
	private long tumorRespawnTime;
	private boolean conquestBegun = false;
	protected boolean conquestEnded = false;
	private boolean houndBlocked = false;
	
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
	
	private static final int[][] ROOMS_MOBS =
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
	
	private static final int[][] ROOMS_TUMORS =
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
		// @formatter:on
	};
	
	/**
	 * Initializes the {@code HeartInfinityAttack} instance.<br>
	 * This constructor registers all required NPCs, talk IDs, and spawn locations.<br>
	 * It also configures aggro ranges, attack behaviors, and kill rewards.<br>
	 * Finally, it sets the tumor respawn time to 180 seconds.
	 */
	public HeartInfinityAttack()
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
		
		addAggroRangeEnterId(18668);
		
		addAttackId(EKIMUS);
		
		addKillId(ALIVETUMOR);
		addKillId(EKIMUS);
		addKillId(18711);
		
		tumorRespawnTime = 180 * 1000;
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
	 * Verifies if the {@code Player} meets all requirements to enter the instance.<br>
	 * Checks if the player is a party leader and has the correct number of members.<br>
	 * Validates that all members are within the required level range and location.<br>
	 * Ensures no member is currently under a re-entry cooldown.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	private boolean checkConditions(Player player)
	{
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
		if ((memberSize < GraciaSeedsConfig.HEART_ATTACK_MIN_PLAYERS) || (memberSize > GraciaSeedsConfig.HEART_ATTACK_MAX_PLAYERS))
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
	 * Handles the logic for a player entering the instance.<br>
	 * It checks if the player is already in an instance or meets entry requirements.<br>
	 * If conditions are met, it creates a new world and teleports the player and their party.
	 * @param player The {@code Player} who is attempting to enter the instance.
	 * @param coords The {@code int[]} array containing the target coordinates for teleportation.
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
			world.setParameter("startroom", new ArrayList<>());
			world.setParameter("deadTumors", new ArrayList<>());
			world.setParameter("hounds", new ArrayList<>(2));
			LOGGER.info("Heart Infinity Attack started " + INSTANCEID + " Instance: " + world.getId() + " created by player: " + player.getName());
			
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
			
			broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_WILL_PARTICIPATE_IN_S1_S2_SHORTLY_BE_PREPARED_FOR_ANYTHING, 2, 8000));
			world.getParameters().getList("startroom", Npc.class).add(addSpawn(32536, -179376, 206111, -15538, 16384, false, 0, false, world.getId()));
		}
	}
	
	/**
	 * This method handles the initial sequence when entering the Echmus area.<br>
	 * It triggers a cinematic movie and schedules the start of the conquest.<br>
	 * The process is prevented from running multiple times using the {@code conquestBegun} flag.
	 * @param world The {@code Instance} where the event occurs.
	 * @param player The {@code Player} the timers are bound to.
	 */
	protected void notifyEchmusEntrance(Instance world, Player player)
	{
		if (conquestBegun)
		{
			return;
		}
		
		conquestBegun = true;
		final int instanceId = world.getId();
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("ECHMUS_OPENING_" + instanceId, params, 20000, null, player);
	}
	
	/**
	 * Starts the conquest event within the instance.<br>
	 * Clears existing NPCs from the start room and spawns new tumors and mobs.<br>
	 * Opens the door to the boss area and broadcasts a system message.<br>
	 * Spawns the boss and hounds while starting the event timer.
	 * @param world The {@code Instance} where the conquest begins.
	 * @param player The {@code Player} the timers are bound to.
	 */
	protected void conquestBegins(Instance world, Player player)
	{
		final StatSet params = world.getParameters();
		final List<Npc> startroom = params.getList("startroom", Npc.class);
		if (!startroom.isEmpty())
		{
			for (Npc npc : startroom)
			{
				if (npc != null)
				{
					npc.deleteMe();
				}
			}
			
			startroom.clear();
		}
		
		final int worldId = world.getId();
		final List<Npc> npcList = params.getList("npcList", Npc.class);
		for (int[] spawn : ROOMS_TUMORS)
		{
			for (int i = 0; i < spawn[6]; i++)
			{
				final Npc npc = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, worldId);
				npc.setCurrentHp(npc.getMaxHp() * .5);
				npcList.add(npc);
			}
		}
		
		for (int[] spawn : ROOMS_MOBS)
		{
			for (int i = 0; i < spawn[6]; i++)
			{
				final Spawn npcSpawn = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, worldId).getSpawn();
				npcSpawn.setRespawnDelay(spawn[5]);
				npcSpawn.setAmount(1);
				if (spawn[5] > 0)
				{
					npcSpawn.startRespawn();
				}
				else
				{
					npcSpawn.stopRespawn();
				}
			}
		}
		
		world.getDoor(14240102).openMe();
		broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_CAN_HEAR_THE_UNDEAD_OF_EKIMUS_RUSHING_TOWARD_YOU_S1_S2_IT_HAS_NOW_BEGUN, 2, 8000));
		final Npc ekimus = addSpawn(EKIMUS, -179537, 208854, -15504, 16384, false, 0, false, worldId);
		ekimus.broadcastPacket(new NpcSay(ekimus.getObjectId(), ChatType.SHOUT, ekimus.getId(), NpcStringId.I_SHALL_ACCEPT_YOUR_CHALLENGE_S1_COME_AND_DIE_IN_THE_ARMS_OF_IMMORTALITY));
		world.setParameter("ekimus", ekimus);
		final List<Npc> hounds = params.getList("hounds", Npc.class);
		hounds.add(addSpawn(HOUND, -179224, 209624, -15504, 16384, false, 0, false, worldId));
		hounds.add(addSpawn(HOUND, -179880, 209464, -15504, 16384, false, 0, false, worldId));
		world.setParameter("startTime", System.currentTimeMillis());
		final StatSet timerParams = new StatSet();
		timerParams.set("world", world);
		startScriptTimer("TIMER_TASK_" + world.getId(), timerParams, 298 * 1000, 5 * 60 * 1000, null, player);
	}
	
	/**
	 * Adjusts the tumor counter of the given instance by the provided amount.
	 * @param world The {@code Instance} whose tumor count is updated.
	 * @param value The amount to add, which may be negative.
	 */
	private synchronized void addTumorCount(Instance world, int value)
	{
		world.setParameter("tumorCount", world.getParameters().getInt("tumorCount", 0) + value);
	}
	
	/**
	 * Handles specific game events within the instance.<br>
	 * This method processes teleportation and item destruction based on the event string.<br>
	 * It manages party movements and notifies world changes.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return An empty {@code String}.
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
				
				notifyEchmusEntrance(world, player);
			}
			else if (event.startsWith("reenterechmus"))
			{
				player.destroyItemByItemId(ItemProcessType.FEE, 13797, 3, player, true);
				notifyEkimusRoomEntrance(world, player);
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
		if (event.startsWith("ECHMUS_OPENING_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			playMovie(world, Movie.SC_ECHMUS_OPENING);
			startScriptTimer("CONQUEST_BEGINS_" + world.getId(), params, 62500, null, player);
		}
		else if (event.startsWith("CONQUEST_BEGINS_"))
		{
			conquestBegins(params.getObject("world", Instance.class), player);
		}
		else if (event.startsWith("TIMER_TASK_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			if ((((world.getParameters().getLong("startTime", 0) + (25 * 60 * 1000)) - System.currentTimeMillis()) / 60000) == 0)
			{
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_HAVE_FAILED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
				conquestEnded = true;
				final Instance inst = InstanceManager.getInstance().getInstance(world.getId());
				if (inst != null)
				{
					inst.removeNpcs();
					inst.setDuration(5);
				}
			}
			else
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
		else if (event.startsWith("TUMOR_REVIVAL_"))
		{
			if (conquestEnded)
			{
				return;
			}
			
			final Instance world = npc.getInstanceWorld();
			final StatSet worldParams = world.getParameters();
			final Npc alivetumor = addSpawn(ALIVETUMOR, npc.getLocation(), world.getId());
			alivetumor.setCurrentHp(alivetumor.getMaxHp() * .25);
			notifyTumorRevival(world);
			worldParams.getList("npcList", Npc.class).add(alivetumor);
			npc.deleteMe();
			world.setParameter("tag", worldParams.getInt("tag", -1) - 1);
		}
		else if (event.startsWith("COFFIN_SPAWN_"))
		{
			if (conquestEnded)
			{
				return;
			}
			
			final Instance world = npc.getInstanceWorld();
			final List<Npc> npcList = world.getParameters().getList("npcList", Npc.class);
			for (int i = 0; i < 4; i++)
			{
				npcList.add(addSpawn(COFFIN, npc.getLocation(), world.getId()));
			}
		}
		else if (event.startsWith("ABNORMAL_ACTIVITY_"))
		{
			broadCastPacket(params.getObject("world", Instance.class), new ExShowScreenMessage(NpcStringId.EKIMUS_HAS_SENSED_ABNORMAL_ACTIVITY_NTHE_ADVANCING_PARTY_IS_FORCEFULLY_EXPELLED, 2, 8000));
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks if the {@code Npc} is the teleportation point.<br>
	 * If it is, the player enters the instance at the specified coordinates.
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
	 * It handles specific logic for certain NPCs within the instance world.<br>
	 * For example, it can trigger new monster spawns and cause the original NPC to die.
	 * @param npc The {@code Npc} that was entered by the player.
	 * @param player The {@code Player} who entered the aggro range.
	 * @param isSummon A boolean indicating if the action was triggered by a summon.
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
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method updates the boss attack status and restricts instance re-entry.<br>
	 * It also triggers specific behaviors for hounds if the target is {@code EKIMUS}.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Indicates if the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (!world.getParameters().getBoolean("isBossAttacked", false))
			{
				world.setParameter("isBossAttacked", true);
				final Calendar reenter = Calendar.getInstance();
				reenter.add(Calendar.HOUR, INSTANCEPENALTY);
				
				final SystemMessage sm = new SystemMessage(SystemMessageId.INSTANT_ZONE_S1_S_ENTRY_HAS_BEEN_RESTRICTED_YOU_CAN_CHECK_THE_NEXT_POSSIBLE_ENTRY_TIME_BY_USING_THE_COMMAND_INSTANCEZONE);
				sm.addInstanceName(INSTANCEID);
				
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
			}
			
			if (npc.getId() == EKIMUS)
			{
				for (Npc mob : world.getParameters().getList("hounds", Npc.class))
				{
					mob.asMonster().addDamageHate(attacker, 0, 500);
					mob.setRunning();
					mob.getAI().setIntentionAttack(attacker);
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It configures movement for specific NPC IDs.<br>
	 * It also updates world parameters and tumor counts based on the spawned entity.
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
		
		if (npcId == HOUND)
		{
			npc.setRandomWalking(false);
			npc.setImmobilized(true);
		}
		
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (npcId == ALIVETUMOR)
			{
				addTumorCount(world, 1);
				handleEkimusStats(world);
			}
			
			if (npcId == DEADTUMOR)
			{
				world.setParameter("tag", world.getParameters().getInt("tag", -1) + 1);
			}
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates world states, drops items, and triggers specific events based on the NPC type.<br>
	 * It manages tumor counts, hound invulnerability, and victory conditions for the instance.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was performed by a summon.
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
				addTumorCount(world, -1);
				npc.dropItem(player, 13797, getRandom(2, 5));
				npc.deleteMe();
				final StatSet params = world.getParameters();
				final Npc deadTumor = addSpawn(DEADTUMOR, loc, world.getId());
				world.setParameter("deadTumor", deadTumor);
				params.getList("deadTumors", Npc.class).add(deadTumor);
				final int tumorId = deadTumor.getObjectId();
				startScriptTimer("TUMOR_REVIVAL_" + tumorId, tumorRespawnTime, deadTumor, player);
				startScriptTimer("COFFIN_SPAWN_" + tumorId, 20000, deadTumor, player);
				if (params.getInt("tumorCount", 0) < 1)
				{
					houndBlocked = true;
					for (Npc hound : params.getList("hounds", Npc.class))
					{
						hound.setInvul(true);
					}
					
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.WITH_ALL_CONNECTIONS_TO_THE_TUMOR_SEVERED_EKIMUS_HAS_LOST_ITS_POWER_TO_CONTROL_THE_FERAL_HOUND, 2, 8000));
				}
				else
				{
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_THAT_HAS_PROVIDED_ENERGY_N_TO_EKIMUS_IS_DESTROYED, 2, 8000));
				}
				
				handleEkimusStats(world);
			}
			
			if (npcId == EKIMUS)
			{
				conquestConclusion(world);
				SeedOfInfinityManager.notifyEkimusKill();
				playMovie(world, Movie.SC_ECHMUS_SUCCESS);
			}
			
			if (npcId == 18711)
			{
				tumorRespawnTime += 8 * 1000;
			}
		}
	}
	
	/**
	 * Sends a notification message when the tumor is revived.<br>
	 * This method updates the status of the Feral Hound and Ekimus stats.
	 * @param world The {@code Instance} containing the current state.
	 */
	protected void notifyTumorRevival(Instance world)
	{
		final StatSet params = world.getParameters();
		if ((params.getInt("tumorCount", 0) == 1) && houndBlocked)
		{
			houndBlocked = false;
			for (Npc hound : params.getList("hounds", Npc.class))
			{
				hound.setInvul(false);
			}
			
			broadCastPacket(world, new ExShowScreenMessage(NpcStringId.WITH_THE_CONNECTION_TO_THE_TUMOR_RESTORED_EKIMUS_HAS_REGAINED_CONTROL_OVER_THE_FERAL_HOUND, 2, 8000));
		}
		else
		{
			broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_HAS_BEEN_COMPLETELY_RESURRECTED_N_AND_STARTED_TO_ENERGIZE_EKIMUS_AGAIN, 2, 8000));
		}
		
		handleEkimusStats(world);
	}
	
	/**
	 * This method handles the statistics for the Ekimus boss.<br>
	 * It calculates and applies various stat multipliers to the boss entity.
	 * @param world The {@code Instance} containing the boss data.
	 */
	private void handleEkimusStats(Instance world)
	{
		// TODO FIXME
		// double[] a = getStatMultiplier(world);
		// world.ekimus.removeStatsOwner(this);
		// world.ekimus.addStatFunc(new FuncGet(Stats.POWER_ATTACK, 0x30, this, world.ekimus.getTemplate().getBasePAtk() * 3));
		// world.ekimus.addStatFunc(new FuncGet(Stats.MAGIC_ATTACK, 0x30, this, world.ekimus.getTemplate().getBaseMAtk() * 10));
		// world.ekimus.addStatFunc(new FuncGet(Stats.POWER_DEFENCE, 0x30, this, world.ekimus.getTemplate().getBasePDef() * a[1]));
		// world.ekimus.addStatFunc(new FuncGet(Stats.MAGIC_DEFENCE, 0x30, this, world.ekimus.getTemplate().getBaseMDef() * a[0]));
		// world.ekimus.addStatFunc(new FuncGet(Stats.REGENERATE_HP_RATE, 0x30, this, world.ekimus.getTemplate().getBaseHpReg() * a[2]));
	}
	
	/**
	 * Retrieves the stat multipliers based on the current tumor count.<br>
	 * The values are determined by the {@code tumorCount} parameter.
	 * @param world The {@code Instance} containing the current state.
	 * @return A {@code double[]} array containing three multiplier values.
	 */
	@SuppressWarnings("unused")
	private double[] getStatMultiplier(Instance world)
	{
		final double[] a = new double[3];
		switch (world.getParameters().getInt("tumorCount", 0))
		{
			case 6:
			{
				a[0] = 2;
				a[1] = 1;
				a[2] = 4;
				break;
			}
			case 5:
			{
				a[0] = 1.9;
				a[1] = 0.9;
				a[2] = 3.5;
				break;
			}
			case 4:
			{
				a[0] = 1.5;
				a[1] = 0.6;
				a[2] = 3.0;
				break;
			}
			case 3:
			{
				a[0] = 1.0;
				a[1] = 0.4;
				a[2] = 2.5;
				break;
			}
			case 2:
			{
				a[0] = 0.7;
				a[1] = 0.3;
				a[2] = 2.0;
				break;
			}
			case 1:
			{
				a[0] = 0.3;
				a[1] = 0.15;
				a[2] = 1.0;
				break;
			}
			case 0:
			{
				a[0] = 0.12;
				a[1] = 0.06;
				a[2] = 0.25;
				break;
			}
		}
		
		return a;
	}
	
	/**
	 * Teleports all players to the specific Ekimus room location.<br>
	 * Sends a screen message to the players after a delay.
	 * @param world The {@code Instance} used for broadcasting packets.
	 * @param eventPlayer The {@code Player} the timers are bound to.
	 */
	public void notifyEkimusRoomEntrance(Instance world, Player eventPlayer)
	{
		for (Player player : ZONE.getPlayersInside())
		{
			if (player != null)
			{
				player.teleToLocation(-179537, 211233, -15472, 0, true);
			}
		}
		
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("ABNORMAL_ACTIVITY_" + world.getId(), params, 10000, null, eventPlayer);
	}
	
	/**
	 * Handles the logic for finishing a conquest.<br>
	 * It cancels active timers and notifies players of their success.<br>
	 * The method also updates the instance state and sets a new duration.
	 * @param world The {@code Instance} object containing the current instance data.
	 */
	protected void conquestConclusion(Instance world)
	{
		final int instanceId = world.getId();
		cancelScriptTimers("TIMER_TASK_" + instanceId);
		
		broadCastPacket(world, new ExShowScreenMessage(NpcStringId.CONGRATULATIONS_YOU_HAVE_SUCCEEDED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
		conquestEnded = true;
		final Instance inst = InstanceManager.getInstance().getInstance(instanceId);
		if (inst != null)
		{
			inst.removeNpcs();
			inst.setDuration(5);
		}
	}
	
	/**
	 * Sends a specific packet to all online players in the instance.<br>
	 * It checks if the player is currently inside the correct {@code Instance}.
	 * @param world The current instance world context.
	 * @param packet The {@code ServerPacket} to be sent to the players.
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
