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
package ai.areas.Gracia.instances.HallOfErosionAttack;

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
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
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

import quests.Q00696_ConquerTheHallOfErosion.Q00696_ConquerTheHallOfErosion;

/**
 * Handles the logic for the {@code HallOfErosionAttack} instance.<br>
 * This script manages the progression and events within this specific area.
 */
public class HallOfErosionAttack extends Script
{
	private static final int INSTANCEID = 119;
	private static final int INSTANCEPENALTY = 24;
	private static final int MOUTHOFEKIMUS = 32537;
	private static final int TUMOR_ALIVE = 18708;
	private static final int TUMOR_DEAD = 32535;
	private static int COHEMENES = 25634;
	
	protected boolean conquestEnded = false;
	private long tumorRespawnTime;
	
	private static final int[] ENTER_TELEPORT =
	{
		-179659,
		211061,
		-12784
	};
	
	private static int[] NOTMOVE =
	{
		18668,
		18711,
		18708,
		TUMOR_DEAD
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
		{22516, -180364, 211944, -12019, 0, 60, 1},
		{22516, -181616, 211413, -12015, 0, 60, 1},
		{22520, -181404, 211042, -12023, 0, 60, 1},
		{22522, -181558, 212227, -12035, 0, 60, 1},
		{22522, -180459, 212322, -12018, 0, 60, 1},
		{22524, -180428, 211180, -12014, 0, 60, 1},
		{22524, -180718, 212162, -12028, 0, 60, 1},
		
		{22532, -183114, 209397, -11923, 0, 60, 1},
		{22532, -182917, 210495, -11925, 0, 60, 1},
		{22516, -183918, 210225, -11934, 0, 60, 1},
		{22532, -183862, 209909, -11932, 0, 60, 1},
		{22532, -183246, 210631, -11923, 0, 60, 1},
		{22522, -182971, 210522, -11924, 0, 60, 1},
		{22522, -183485, 209406, -11921, 0, 60, 1},
		
		{22516, -183032, 208822, -11923, 0, 60, 1},
		{22516, -182709, 207817, -11929, 0, 60, 1},
		{22520, -182964, 207746, -11924, 0, 60, 1},
		{22520, -183385, 208847, -11922, 0, 60, 1},
		{22526, -183684, 208847, -11926, 0, 60, 1},
		{22526, -183530, 208725, -11926, 0, 60, 1},
		{22532, -183968, 207603, -11928, 0, 60, 1},
		{22532, -183608, 208567, -11926, 0, 60, 1},
		
		{22526, -181471, 207159, -12020, 0, 60, 1},
		{22526, -180213, 207042, -12013, 0, 60, 1},
		{22532, -180213, 206506, -12010, 0, 60, 1},
		{22532, -181720, 206643, -12016, 0, 60, 1},
		{22516, -181743, 206643, -12018, 0, 60, 1},
		{22516, -181028, 205739, -12030, 0, 60, 1},
		{22520, -181431, 205980, -12040, 0, 60, 1},
		
		{22524, -178964, 207168, -12014, 0, 60, 1},
		{22524, -177658, 207037, -12019, 0, 60, 1},
		{22522, -177730, 206558, -12016, 0, 60, 1},
		{22522, -179132, 206650, -12011, 0, 60, 1},
		{22526, -179132, 206155, -12017, 0, 60, 1},
		{22526, -178277, 205754, -12031, 0, 60, 1},
		{22516, -178716, 205802, -12020, 0, 60, 1},
		
		{22532, -176565, 207839, -11929, 0, 60, 1},
		{22532, -176281, 208822, -11923, 0, 60, 1},
		{22520, -175791, 208804, -11923, 0, 60, 1},
		{22520, -176259, 207689, -11923, 0, 60, 1},
		{22526, -175849, 207508, -11929, 0, 60, 1},
		{22526, -175453, 208250, -11930, 0, 60, 1},
		{22524, -175738, 207914, -11946, 0, 60, 1},
		
		{22526, -176339, 209425, -11923, 0, 60, 1},
		{22526, -176586, 210424, -11928, 0, 60, 1},
		{22516, -176586, 210546, -11923, 0, 60, 1},
		{22516, -175847, 209365, -11922, 0, 60, 1},
		{22520, -175496, 209498, -11924, 0, 60, 1},
		{22520, -175538, 210252, -11940, 0, 60, 1},
		{22524, -175527, 209744, -11928, 0, 60, 1},
		
		{22520, -177940, 210876, -12005, 0, 60, 1},
		{22520, -178935, 210903, -12018, 0, 60, 1},
		{22522, -179331, 211365, -12013, 0, 60, 1},
		{22522, -177637, 211579, -12015, 0, 60, 1},
		{22526, -177837, 212356, -12037, 0, 60, 1},
		{22526, -179030, 212261, -12018, 0, 60, 1},
		{22532, -178367, 212328, -12031, 0, 60, 1}
	};
	
	private static final int[][] ROOMS_TUMORS =
	{
		{18780, -180911, 211652, -12029, 49151, 240, 1},
		{18780, -180911, 206551, -12029, 16384, 240, 1},
		{18780, -178417, 206558, -12032, 16384, 240, 1},
		{18780, -178418, 211653, -12029, 49151, 240, 1},
		{18708, -183290, 210004, -11948, 61439, 0, 1},
		{18708, -183288, 208205, -11948, 4096, 0, 1},
		{18708, -176039, 208203, -11948, 28672, 0, 1},
		{18708, -176036, 210002, -11948, 36863, 0, 1},
		{18668, -179664, 209443, -12476, 16384, 120, 1},
		{18668, -179093, 209738, -12480, 40279, 120, 1},
		{18668, -178248, 209688, -12479, 24320, 120, 1},
		{18668, -177998, 209100, -12480, 16304, 120, 1},
		{18668, -178246, 208493, -12480, 8968, 120, 1},
		{18668, -178808, 208339, -12480, -1540, 120, 1},
		{18668, -179663, 208738, -12480, 0, 120, 1},
		{18668, -180498, 208330, -12467, 3208, 120, 1},
		{18668, -181070, 208502, -12467, -7552, 120, 1},
		{18668, -181310, 209097, -12467, -16408, 120, 1},
		{18668, -181069, 209698, -12467, -24792, 120, 1},
		{18668, -180228, 209744, -12467, 25920, 120, 1}
	};
	
	private static int[][] COHEMENES_SPAWN =
	{
		{25634, -178472, 211823, -12025, 0, 0, -1},
		{25634, -180926, 211887, -12029, 0, 0, -1},
		{25634, -180906, 206635, -12032, 0, 0, -1},
		{25634, -178492, 206426, -12023, 0, 0, -1}
		// @formatter:on
	};
	
	/**
	 * Initializes the {@code HallOfErosionAttack} script.<br>
	 * This constructor registers all necessary NPCs and IDs for the instance.<br>
	 * It sets up spawn, attack, and kill behaviors for the content.
	 */
	public HallOfErosionAttack()
	{
		addStartNpc(MOUTHOFEKIMUS);
		addTalkId(MOUTHOFEKIMUS);
		addStartNpc(TUMOR_DEAD);
		addTalkId(TUMOR_DEAD);
		
		addSpawnId(COHEMENES);
		addSpawnId(NOTMOVE);
		
		addAggroRangeEnterId(18668);
		
		addAttackId(COHEMENES);
		
		addKillId(TUMOR_ALIVE);
		addKillId(COHEMENES);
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
	 * Checks for GM status, party leadership, and command channel membership.<br>
	 * Validates group size, player levels, proximity, and quest progress.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met; {@code false} otherwise.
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
		
		final CommandChannel channel = party.getCommandChannel();
		if (channel == null)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_ENTER_BECAUSE_YOU_ARE_NOT_ASSOCIATED_WITH_THE_CURRENT_COMMAND_CHANNEL);
			return false;
		}
		
		if (channel.getLeader() != player)
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return false;
		}
		
		final int memberSize = channel.getMembers().size();
		if ((memberSize < GraciaSeedsConfig.EROSION_ATTACK_MIN_PLAYERS) || (memberSize > GraciaSeedsConfig.EROSION_ATTACK_MAX_PLAYERS))// 18 27
		{
			channel.broadcastPacket(new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY));
			return false;
		}
		
		for (Player partyMember : channel.getMembers())
		{
			final int memberLevel = partyMember.getLevel();
			if ((memberLevel < 75) || (memberLevel > 85))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				channel.broadcastPacket(sm);
				return false;
			}
			
			if (!LocationUtil.checkIfInRange(1000, player, partyMember, true))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(partyMember);
				channel.broadcastPacket(sm);
				return false;
			}
			
			if (System.currentTimeMillis() < InstanceManager.getInstance().getInstanceTime(partyMember, INSTANCEID))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_MAY_NOT_RE_ENTER_YET);
				sm.addPcName(partyMember);
				channel.broadcastPacket(sm);
				return false;
			}
			
			final QuestState qs = partyMember.getQuestState(Q00696_ConquerTheHallOfErosion.class.getSimpleName());
			if ((qs == null) || !qs.isCond(1))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_QUEST_REQUIREMENT_IS_NOT_SUFFICIENT_AND_CANNOT_BE_ENTERED);
				sm.addPcName(partyMember);
				channel.broadcastPacket(sm);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Teleports the player and their party into a new instance.<br>
	 * This method checks if the player meets the requirements to start the dungeon.<br>
	 * It creates a new {@code Instance} and handles the teleportation logic.
	 * @param player The {@code Player} who is entering the instance.
	 * @param coords The destination coordinates for the teleportation.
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
			world.setParameter("startTime", System.currentTimeMillis());
			LOGGER.info("Hall Of Erosion Attack started " + INSTANCEID + " Instance: " + world.getId() + " created by player: " + player.getName());
			final Party party = player.getParty();
			if (party != null)
			{
				for (Player partyMember : party.isInCommandChannel() ? party.getCommandChannel().getMembers() : party.getMembers())
				{
					teleportPlayer(partyMember, coords, world);
					world.addAllowed(partyMember);
				}
			}
			else
			{
				teleportPlayer(player, coords, world);
				world.addAllowed(player);
			}
			
			runTumors(world);
		}
	}
	
	/**
	 * Spawns all tumors and mobs within the instance.<br>
	 * This method initializes the NPC spawns based on predefined room data.<br>
	 * It also broadcasts a starting message to the players.
	 * @param world The {@code Instance} object representing the current instance.
	 */
	protected void runTumors(Instance world)
	{
		final int instanceId = world.getId();
		for (int[] spawn : ROOMS_MOBS)
		{
			for (int i = 0; i < spawn[6]; i++)
			{
				final Npc npc = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, instanceId);
				final Spawn npcSpawn = npc.getSpawn();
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
		
		final List<Npc> npcList = world.getParameters().getList("npcList", Npc.class);
		for (int[] spawn : ROOMS_TUMORS)
		{
			for (int i = 0; i < spawn[6]; i++)
			{
				final Npc npc = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, instanceId);
				final Spawn npcSpawn = npc.getSpawn();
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
				
				npcList.add(npc);
			}
		}
		
		broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_CAN_HEAR_THE_UNDEAD_OF_EKIMUS_RUSHING_TOWARD_YOU_S1_S2_IT_HAS_NOW_BEGUN, 2, 8000));
	}
	
	/**
	 * Removes all active tumors from the world.<br>
	 * This method iterates through the {@code npcList} in the provided {@code Instance}.<br>
	 * It deletes each {@code Npc} and then clears the list.
	 * @param world The {@code Instance} where tumors should be stopped.
	 */
	protected void stopTumors(Instance world)
	{
		final List<Npc> npcList = world.getParameters().getList("npcList", Npc.class);
		if (!npcList.isEmpty())
		{
			for (Npc npc : npcList)
			{
				if (npc != null)
				{
					npc.deleteMe();
				}
			}
		}
		
		npcList.clear();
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
	 * Handles specific events occurring within the instance.<br>
	 * This method processes logic such as warping players through tumors.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return A {@code String} result of the event processing.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			if (event.startsWith("warp"))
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
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (conquestEnded)
		{
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if (event.startsWith("TUMOR_REVIVAL_"))
		{
			final StatSet worldParams = world.getParameters();
			worldParams.getList("npcList", Npc.class).add(addSpawn(TUMOR_ALIVE, npc.getLocation(), world.getId()));
			npc.deleteMe();
			world.setParameter("tag", worldParams.getInt("tag", -1) - 1);
		}
		else if (event.startsWith("COFFIN_SPAWN_"))
		{
			final List<Npc> npcList = world.getParameters().getList("npcList", Npc.class);
			for (int i = 0; i < 4; i++)
			{
				npcList.add(addSpawn(18710, npc.getLocation(), world.getId()));
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * This method checks if the NPC is the specific entrance point.<br>
	 * If it matches, the player is teleported to the instance.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A {@code String} representing the result of the action.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == MOUTHOFEKIMUS)
		{
			enterInstance(player, ENTER_TELEPORT);
			return "";
		}
		
		return "";
	}
	
	/**
	 * This method is called when a {@code Player} enters the aggro range of an {@code Npc}.<br>
	 * It handles specific logic for spawning monsters and killing the NPC if it has a specific ID.
	 * @param npc The {@code Npc} that was entered.
	 * @param player The {@code Player} who entered the range.
	 * @param isSummon Indicates whether the action was triggered by a summon.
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
	 * Handles the logic when an {@code Npc} attacks a player.<br>
	 * This method marks the boss as attacked and applies a re-entry penalty to all players in the instance.<br>
	 * It also sends a system message notifying players of the restriction.
	 * @param npc The {@code Npc} performing the attack.
	 * @param attacker The {@code Player} being attacked.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summon.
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
					if ((player != null) && player.isOnline())
					{
						InstanceManager.getInstance().setReenterPenalty(player.getObjectId(), INSTANCEID, reenter.getTimeInMillis());
						player.sendPacket(sm);
					}
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It handles specific logic for immobile NPCs and tumor counts.<br>
	 * It updates the instance state based on the NPC type.
	 * @param npc The {@code Npc} that was just spawned.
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
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			final StatSet params = world.getParameters();
			if (npcId == TUMOR_ALIVE)
			{
				addTumorCount(world, 1);
				final Npc cohemenes = params.getObject("cohemenes", Npc.class);
				if ((params.getInt("tumorCount", 0) == 4) && (cohemenes != null))
				{
					cohemenes.deleteMe();
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.YOU_HAVE_FAILED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
					finishInstance(world);
					conquestEnded = true;
					stopTumors(world);
				}
			}
			
			if (npcId == TUMOR_DEAD)
			{
				world.setParameter("tag", params.getInt("tag", -1) + 1);
			}
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates tumor counts, drops items, and manages boss spawns.<br>
	 * It also handles quest progression and instance completion based on the NPC type.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summoned unit.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == INSTANCEID))
		{
			final Location loc = npc.getLocation();
			final int npcId = npc.getId();
			if (npcId == TUMOR_ALIVE)
			{
				addTumorCount(world, -1);
				npc.dropItem(player, 13797, getRandom(2, 5));
				npc.deleteMe();
				final StatSet params = world.getParameters();
				final int instanceId = world.getId();
				final Npc deadTumor = addSpawn(TUMOR_DEAD, loc, instanceId);
				world.setParameter("deadTumor", deadTumor);
				params.getList("deadTumors", Npc.class).add(deadTumor);
				final int tumorId = deadTumor.getObjectId();
				startScriptTimer("TUMOR_REVIVAL_" + tumorId, tumorRespawnTime, deadTumor, player);
				startScriptTimer("COFFIN_SPAWN_" + tumorId, 20000, deadTumor, player);
				if (params.getInt("tumorCount", 0) >= 1)
				{
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.THE_TUMOR_INSIDE_S1_HAS_BEEN_DESTROYED_NIN_ORDER_TO_DRAW_OUT_THE_COWARDLY_COHEMENES_YOU_MUST_DESTROY_ALL_THE_TUMORS, 2, 8000));
				}
				
				if ((params.getInt("tumorCount", 0) == 0) && (params.getObject("cohemenes", Npc.class) == null))
				{
					broadCastPacket(world, new ExShowScreenMessage(NpcStringId.ALL_THE_TUMORS_INSIDE_S1_HAVE_BEEN_DESTROYED_DRIVEN_INTO_A_CORNER_COHEMENES_APPEARS_CLOSE_BY, 2, 8000));
					final int[] spawn = COHEMENES_SPAWN[getRandom(0, COHEMENES_SPAWN.length - 1)];
					final Npc n = addSpawn(spawn[0], spawn[1], spawn[2], spawn[3], spawn[4], false, 0, false, instanceId);
					n.broadcastPacket(new NpcSay(n.getObjectId(), ChatType.SHOUT, n.getId(), NpcStringId.C_MON_C_MON_SHOW_YOUR_FACE_YOU_LITTLE_RATS_LET_ME_SEE_WHAT_THE_DOOMED_WEAKLINGS_ARE_SCHEMING));
					world.setParameter("cohemenes", n);
				}
			}
			
			if (npcId == COHEMENES)
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.SHOUT, npcId, NpcStringId.KEU_I_WILL_LEAVE_FOR_NOW_BUT_DON_T_THINK_THIS_IS_OVER_THE_SEED_OF_INFINITY_CAN_NEVER_DIE));
				for (Player plr : world.getAllowed())
				{
					if (plr != null)
					{
						final QuestState qs = plr.getQuestState(Q00696_ConquerTheHallOfErosion.class.getSimpleName());
						if ((qs != null) && qs.isCond(1))
						{
							qs.set("cohemenes", "1");
						}
					}
				}
				
				broadCastPacket(world, new ExShowScreenMessage(NpcStringId.CONGRATULATIONS_YOU_HAVE_SUCCEEDED_AT_S1_S2_THE_INSTANCE_WILL_SHORTLY_EXPIRE, 2, 8000));
				world.setParameter("cohemenes", null);
				conquestEnded = true;
				finishInstance(world);
				stopTumors(world);
				SeedOfInfinityManager.notifyCohemenesKill();
			}
			
			if (npcId == 18711)
			{
				tumorRespawnTime += 10 * 1000;
			}
		}
	}
	
	/**
	 * Handles the completion logic for an instance.<br>
	 * It calculates the next allowed entry time and updates it for all players.<br>
	 * It also resets the instance duration and empty destruction settings.
	 * @param world The {@code Instance} to process.
	 */
	private void finishInstance(Instance world)
	{
		if (world.getTemplateId() == INSTANCEID)
		{
			final Calendar reenter = Calendar.getInstance();
			reenter.set(Calendar.MINUTE, 30);
			if (reenter.get(Calendar.HOUR_OF_DAY) >= 6)
			{
				reenter.add(Calendar.DATE, 1);
			}
			
			reenter.set(Calendar.HOUR_OF_DAY, 6);
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.INSTANT_ZONE_S1_S_ENTRY_HAS_BEEN_RESTRICTED_YOU_CAN_CHECK_THE_NEXT_POSSIBLE_ENTRY_TIME_BY_USING_THE_COMMAND_INSTANCEZONE);
			sm.addInstanceName(INSTANCEID);
			
			for (Player plr : world.getAllowed())
			{
				if (plr != null)
				{
					InstanceManager.getInstance().setReenterPenalty(plr.getObjectId(), INSTANCEID, reenter.getTimeInMillis());
					if (plr.isOnline())
					{
						plr.sendPacket(sm);
					}
				}
			}
			
			world.setDuration(5);
		}
	}
	
	/**
	 * Sends a {@code ServerPacket} to all valid players in the instance.<br>
	 * It checks if the player is online and belongs to the correct {@code Instance}.
	 * @param world The {@code Instance} containing the list of allowed players.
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
