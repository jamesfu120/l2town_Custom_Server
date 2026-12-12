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
package instances.ChambersOfDelusion;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.stream.IntStream;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code ChambersOfDelusion} instance.<br>
 * It manages the script events and mechanics specific to this dungeon.
 * @author GKR
 */
public class ChamberOfDelusion extends InstanceScript
{
	// NPCs
	private static final Map<Integer, Integer> ENTRANCE_GATEKEEPER = new HashMap<>();
	private static final int[] ROOM_GATEKEEPERS = IntStream.range(32664, 32702).toArray();
	private static final int[] AENKINEL =
	{
		25690, // East
		25691, // West
		25692, // South
		25693, // North
		25694, // Square
		25695, // Tower
	};
	private static final int[] BOX =
	{
		18838, // East, West, South, North
		18820, // Square
		18823, // Tower
	};
	
	// Items
	private static final int ENRIA = 4042;
	private static final int ASOFE = 4043;
	private static final int THONS = 4044;
	private static final int LEONARD = 9628;
	private static final int DELUSION_MARK = 15311;
	
	// Skills
	private static final SkillHolder SUCCESS_SKILL = new SkillHolder(5758, 1);
	private static final SkillHolder FAIL_SKILL = new SkillHolder(5376, 4);
	
	// Timers
	private static final int ROOM_CHANGE_INTERVAL = 480; // 8 min
	private static final int ROOM_CHANGE_RANDOM_TIME = 120; // 2 min
	
	static
	{
		ENTRANCE_GATEKEEPER.put(32658, 127); // East
		ENTRANCE_GATEKEEPER.put(32659, 128); // West
		ENTRANCE_GATEKEEPER.put(32660, 129); // South
		ENTRANCE_GATEKEEPER.put(32661, 130); // North
		ENTRANCE_GATEKEEPER.put(32662, 131); // Square
		ENTRANCE_GATEKEEPER.put(32663, 132); // Tower
	}
	
	/**
	 * Initializes the {@code ChamberOfDelusion} instance script.<br>
	 * This constructor registers all necessary NPCs and IDs for the dungeon.<br>
	 * It sets up starting points, talkable entities, and interaction handlers.
	 */
	public ChamberOfDelusion()
	{
		super(ENTRANCE_GATEKEEPER.values().stream().mapToInt(Integer::valueOf).toArray());
		final Set<Integer> entranceGatekeeperKeys = ENTRANCE_GATEKEEPER.keySet();
		addStartNpc(entranceGatekeeperKeys);
		addStartNpc(ROOM_GATEKEEPERS);
		addTalkId(entranceGatekeeperKeys);
		addTalkId(ROOM_GATEKEEPERS);
		addKillId(AENKINEL);
		addAttackId(BOX);
		addSpellFinishedId(BOX);
		addEventReceivedId(BOX);
		final Collection<Integer> entranceGatekeeperValues = ENTRANCE_GATEKEEPER.values();
		addInstanceCreatedId(entranceGatekeeperValues);
		addInstanceDestroyId(entranceGatekeeperValues);
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It initializes the starting room and sets up the banish task.<br>
	 * The banish task checks for solo players to finish the instance.
	 * @param instance The {@code Instance} that was just created.
	 * @param player The {@code Player} who triggered the creation.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		// Choose start room
		changeRoom(instance);
		
		// Start banish task
		final StatSet params = new StatSet();
		params.set("instance", instance);
		startScriptTimer("BANISH_" + instance.getId(), params, 60000, 60000, null, player);
	}
	
	/**
	 * This method is called when an {@code Instance} is destroyed.<br>
	 * It stops the room change task for the instance.<br>
	 * It also cancels any active banish tasks associated with the instance.
	 * @param instance The {@code Instance} being destroyed.
	 */
	@Override
	public void onInstanceDestroy(Instance instance)
	{
		// Stop room change task
		stopRoomChangeTask(instance);
		
		// Stop banish task
		cancelScriptTimers("BANISH_" + instance.getId());
	}
	
	/**
	 * Handles logic when a player enters the instance.<br>
	 * This method manages item collection for new entries.
	 * @param player The {@code Player} entering the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		// Teleport player to instance
		super.onEnter(player, instance, firstEnter);
		
		// Take items
		if (firstEnter)
		{
			if (hasQuestItems(player, DELUSION_MARK))
			{
				takeItems(player, DELUSION_MARK, -1);
			}
			
			if (player.getParty().isLeader(player))
			{
				giveItems(player, DELUSION_MARK, 1);
			}
		}
	}
	
	/**
	 * Moves a player to the correct location inside an instance.<br>
	 * This method retrieves the current room from the {@code Instance} parameters.<br>
	 * It then teleports the {@code Player} to the corresponding coordinates.
	 * @param player The {@code Player} who will be moved.
	 * @param instance The {@code Instance} containing the teleport data.
	 */
	@Override
	protected void teleportPlayerIn(Player player, Instance instance)
	{
		final int room = instance.getParameters().getInt("currentRoom");
		final Location loc = instance.getEnterLocations().get(room);
		player.teleToLocation(loc, instance);
	}
	
	/**
	 * Handles specific events triggered by NPCs within the instance.<br>
	 * This method checks for room transitions and party requirements.<br>
	 * It returns an HTML file name if a condition is not met.
	 * @param event The type of event being triggered.
	 * @param npc The NPC that triggered the event.
	 * @param player The player interacting with the NPC.
	 * @return The name of the HTML message to display, or {@code null} if no message is needed.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		
		final Instance world = npc.getInstanceWorld();
		if ((player != null) && (world != null) && ArrayUtil.contains(ROOM_GATEKEEPERS, npc.getId()))
		{
			switch (event)
			{
				case "next_room":
				{
					if (player.isInParty())
					{
						htmltext = "no_party.html";
					}
					else if (player.getParty().isLeader(player))
					{
						htmltext = "no_leader.html";
					}
					else if (!hasQuestItems(player, DELUSION_MARK))
					{
						htmltext = "no_item.html";
					}
					else
					{
						takeItems(player, DELUSION_MARK, 1);
						stopRoomChangeTask(world);
						changeRoom(world);
					}
					break;
				}
				case "go_out":
				{
					if (player.isInParty())
					{
						htmltext = "no_party.html";
					}
					else if (player.getParty().isLeader(player))
					{
						htmltext = "no_leader.html";
					}
					else
					{
						world.finishInstance(0);
					}
					break;
				}
				case "look_party":
				{
					if (player.isInParty() && world.isAllowed(player))
					{
						teleportPlayerIn(player, world);
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.startsWith("BANISH_"))
		{
			final Instance instance = params.getObject("instance", Instance.class);
			if (instance.getRemainingTime() < 60000)
			{
				cancelScriptTimer("BANISH_" + instance.getId(), player);
			}
			else
			{
				for (Player plr : instance.getAllowed())
				{
					if ((plr != null) && plr.isOnline() && !plr.isInParty())
					{
						instance.finishInstance(0);
						break;
					}
				}
			}
		}
		else if (event.startsWith("ROOM_CHANGE_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			try
			{
				// Send earthquake packet
				for (Player member : world.getPlayers())
				{
					member.sendPacket(new Earthquake(member, 20, 10));
				}
				
				// Wait for a while
				Thread.sleep(5000);
				
				// Change room
				changeRoom(world);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Error occurred in room change task: ", e);
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks if the {@code Npc} is an entrance gatekeeper.<br>
	 * If it is, the player enters the instance based on the correct template.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return Returns {@code null} after processing the logic.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		final Integer template = ENTRANCE_GATEKEEPER.get(npcId);
		if (template != null)
		{
			enterInstance(player, npc, template);
		}
		
		return null;
	}
	
	/**
	 * Handles logic after a spell is completed.<br>
	 * This method checks if the {@code Npc} belongs to specific boxes.<br>
	 * It triggers death for the {@code Npc} if it uses certain skills.
	 * @param npc The {@code Npc} that cast or was affected by the skill.
	 * @param player The {@code Player} who performed the action.
	 * @param skill The {@code Skill} that was just finished.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (!npc.isDead() && ArrayUtil.contains(BOX, npc.getId()) && ((skill.getId() == FAIL_SKILL.getSkillId()) || (skill.getId() == SUCCESS_SKILL.getSkillId())))
		{
			final int skillId = skill.getId();
			if ((skillId == FAIL_SKILL.getSkillId()) || (skillId == SUCCESS_SKILL.getSkillId()))
			{
				npc.doDie(player);
			}
		}
	}
	
	/**
	 * Handles specific events received between two {@code Npc} entities.<br>
	 * This method processes logic for special skills or interactions.
	 * @param eventName The name of the event being triggered.
	 * @param sender The {@code Npc} that initiated the event.
	 * @param receiver The {@code Npc} that is responding to the event.
	 * @param reference The {@code WorldObject} associated with this interaction.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEventReceived(String eventName, Npc sender, Npc receiver, WorldObject reference)
	{
		switch (eventName)
		{
			case "SCE_LUCKY":
			{
				receiver.setBusy(true);
				receiver.doCast(SUCCESS_SKILL.getSkill());
				break;
			}
			case "SCE_DREAM_FIRE_IN_THE_HOLE":
			{
				receiver.setBusy(true);
				receiver.doCast(FAIL_SKILL.getSkill());
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles logic when a player or pet attacks an {@code Npc}.<br>
	 * Checks if the {@code Npc} is low on health and not busy.<br>
	 * Triggers random item drops and special events based on success chances.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isPet Whether the attack was performed by a pet.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isPet, Skill skill)
	{
		if (!npc.isBusy() && (npc.getCurrentHp() < (npc.getMaxHp() / 10)))
		{
			npc.setBusy(true);
			if (getRandom(100) < 25) // 25% chance to reward
			{
				if (getRandom(100) < 33)
				{
					npc.dropItem(attacker, ENRIA, 3);
				}
				
				if (getRandom(100) < 50)
				{
					npc.dropItem(attacker, THONS, 4);
				}
				
				if (getRandom(100) < 50)
				{
					npc.dropItem(attacker, ASOFE, 4);
				}
				
				if (getRandom(100) < 16)
				{
					npc.dropItem(attacker, LEONARD, 2);
				}
				
				npc.broadcastEvent("SCE_LUCKY", 2000, null);
				npc.doCast(SUCCESS_SKILL.getSkill());
			}
			else
			{
				npc.broadcastEvent("SCE_DREAM_FIRE_IN_THE_HOLE", 2000, null);
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates the instance state and spawns new objects.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who performed the kill.
	 * @param isPet Whether the kill was performed by a pet instead of the player.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			if (isBigChamber(world))
			{
				world.setReenterTime();
				if (world.getRemainingTime() > (GeneralConfig.INSTANCE_FINISH_TIME * 60000))
				{
					world.finishInstance();
				}
			}
			else
			{
				stopRoomChangeTask(world);
				scheduleRoomChange(world, true);
			}
			
			world.spawnGroup("boxes");
		}
	}
	
	/**
	 * Checks if the current instance is a big chamber.<br>
	 * It retrieves the {@code isBigRoom} boolean from the template parameters.
	 * @param world The {@code Instance} to check.
	 * @return {@code true} if it is a big room, {@code false} otherwise.
	 */
	private boolean isBigChamber(Instance world)
	{
		return world.getTemplateParameters().getBoolean("isBigRoom");
	}
	
	/**
	 * Checks if the specified room is the boss room.<br>
	 * It compares the {@code room} index to the last location in the instance.
	 * @param world The {@code Instance} object representing the current world.
	 * @param room The index of the room to check.
	 * @return {@code true} if it is the boss room, {@code false} otherwise.
	 */
	private boolean isBossRoom(Instance world, int room)
	{
		return room == (world.getEnterLocations().size() - 1);
	}
	
	/**
	 * Handles the logic for moving players to a different room within the instance.<br>
	 * It determines the next room based on current progress and remaining time.<br>
	 * This method also updates the instance duration if a raid room is reached.
	 * @param world The {@code Instance} object representing the current game world.
	 */
	protected void changeRoom(Instance world)
	{
		final StatSet params = world.getParameters();
		final List<Location> locations = world.getEnterLocations();
		int newRoom = params.getInt("currentRoom", 0);
		if (isBigChamber(world))
		{
			// Do nothing, if there are raid room of Sqare or Tower Chamber
			if (isBossRoom(world, newRoom))
			{
				return;
			}
			
			// Teleport to raid room 10 min or lesser before instance end time for Tower and Square Chambers
			else if (world.getRemainingTime() < 600000)
			{
				newRoom = locations.size() - 1;
			}
		}
		// 10% chance for teleport to raid room if not here already for Northern, Southern, Western and Eastern Chambers
		else if (!isBossRoom(world, newRoom) && (getRandom(100) < 10))
		{
			newRoom = locations.size() - 1;
		}
		else
		{
			// otherwise teleport to another room, except current
			while (newRoom == params.getInt("currentRoom", 0))
			{
				newRoom = getRandom(locations.size() - 1);
			}
		}
		
		world.setParameter("currentRoom", newRoom);
		
		// Teleport players into new room
		world.getPlayers().forEach(p -> teleportPlayerIn(p, world));
		
		// Do not schedule room change for Square and Tower Chambers, if raid room is reached
		if (isBigChamber(world) && isBossRoom(world, newRoom))
		{
			// Add 20 min to instance time if raid room is reached
			world.setDuration((int) (TimeUnit.MILLISECONDS.toMinutes(world.getRemainingTime() + 1200000)));
			
			// Broadcast instance duration change (NPC message)
			final int raidGatekeeper = world.getTemplateParameters().getInt("raidGatekeeper");
			final Npc gatekeeper = world.getNpc(raidGatekeeper);
			if (gatekeeper != null)
			{
				gatekeeper.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.TWENTY_MINUTES_ARE_ADDED_TO_THE_REMAINING_TIME_IN_THE_INSTANT_ZONE);
			}
		}
		else
		{
			scheduleRoomChange(world, false);
		}
	}
	
	/**
	 * Schedules a task to transition the instance to a new room.<br>
	 * It calculates the delay based on whether the current area is a boss room.<br>
	 * The task sends an earthquake packet and waits before calling {@code changeRoom}.
	 * @param world The {@code Instance} where the change will occur.
	 * @param bossRoom A boolean indicating if the current room is a boss room.
	 */
	protected void scheduleRoomChange(Instance world, boolean bossRoom)
	{
		// Schedule next room change only if remaining time is enough
		final long nextInterval = (bossRoom) ? 60000 : (ROOM_CHANGE_INTERVAL + getRandom(ROOM_CHANGE_RANDOM_TIME)) * 1000;
		if (world.getRemainingTime() > nextInterval)
		{
			final StatSet params = new StatSet();
			params.set("world", world);
			startScriptTimer("ROOM_CHANGE_" + world.getId(), params, nextInterval - 5000, null, world.getFirstPlayer());
		}
	}
	
	/**
	 * Stops the scheduled room change task for a specific instance.
	 * @param world The {@code Instance} where the task should be stopped.
	 */
	protected void stopRoomChangeTask(Instance world)
	{
		cancelScriptTimers("ROOM_CHANGE_" + world.getId());
	}
	
	/**
	 * This is the entry point for the {@code ChamberOfDelusion} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ChamberOfDelusion();
	}
}
