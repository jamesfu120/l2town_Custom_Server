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
package org.l2jmobius.gameserver.mechanics.sevensigns;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.managers.DimensionalRiftManager;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;

/**
 * Manages the logic and behavior of a {@code DimensionalRift} instance.<br>
 * This class handles the lifecycle, spawning, and interactions associated with this mechanic.
 * @author kombat, BazookaRpm, Mobius
 */
public class DimensionalRift
{
	protected byte _type;
	protected Party _party;
	protected List<Byte> _completedRooms = new ArrayList<>();
	private static final long FIVE_SECONDS = 5000;
	protected byte currentJump = 1; // Initialize to 1 to count the initial room.
	
	private Timer teleporterTimer;
	private TimerTask teleporterTimerTask;
	private Timer spawnTimer;
	private TimerTask spawnTimerTask;
	
	private Future<?> earthQuakeTask;
	
	protected byte _choosenRoom = -1;
	protected Collection<Player> _deadPlayers = ConcurrentHashMap.newKeySet();
	protected Collection<Player> _revivedInWaitingRoom = ConcurrentHashMap.newKeySet();
	private boolean isBossRoom = false;
	
	/**
	 * Creates a new {@code DimensionalRift} instance for a specific party.<br>
	 * This method initializes the rift type and room data.<br>
	 * It also teleports all party members to the correct coordinates.<br>
	 * Finally, it starts the necessary spawn and teleport timers.
	 * @param party The {@code Party} entering the rift.
	 * @param type The type of the dimensional rift.
	 * @param room The specific room number for this instance.
	 */
	public DimensionalRift(Party party, byte type, byte room)
	{
		DimensionalRiftManager.getInstance().getRoom(type, room).setPartyInside(true);
		
		_type = type;
		_party = party;
		_choosenRoom = room;
		
		final Location coords = getRoomCoord(room);
		party.setDimensionalRift(this);
		for (Player p : party.getMembers())
		{
			final Quest riftQuest = ScriptManager.getInstance().getQuest(635);
			if (riftQuest != null)
			{
				QuestState qs = p.getQuestState(riftQuest.getName());
				if (qs == null)
				{
					qs = riftQuest.newQuestState(p);
				}
				
				if (!qs.isStarted())
				{
					qs.startQuest();
				}
			}
			
			p.teleToLocation(coords);
		}
		
		createSpawnTimer(_choosenRoom);
		createTeleporterTimer(true);
	}
	
	/**
	 * Retrieves the type of the {@code DimensionalRift}.
	 * @return The {@code byte} value representing the rift type.
	 */
	public byte getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the current room identifier.<br>
	 * This value represents the specific room the rift is currently in.
	 * @return The {@code byte} ID of the current room.
	 */
	public byte getCurrentRoom()
	{
		return _choosenRoom;
	}
	
	/**
	 * Initializes the timer for teleporting to the next room.<br>
	 * This method cancels any existing timers before creating a new one.<br>
	 * It handles different behaviors based on whether the teleport is automatic or manual.
	 * @param reasonTP A boolean indicating if the teleport should follow standard jump logic.
	 */
	protected void createTeleporterTimer(boolean reasonTP)
	{
		if (_party == null)
		{
			return;
		}
		
		if (teleporterTimerTask != null)
		{
			teleporterTimerTask.cancel();
			teleporterTimerTask = null;
		}
		
		if (teleporterTimer != null)
		{
			teleporterTimer.cancel();
			teleporterTimer = null;
		}
		
		if (earthQuakeTask != null)
		{
			earthQuakeTask.cancel(false);
			earthQuakeTask = null;
		}
		
		teleporterTimer = new Timer();
		teleporterTimerTask = new TimerTask()
		{
			@Override
			public void run()
			{
				if (_choosenRoom > -1)
				{
					DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).unspawn().setPartyInside(false);
				}
				
				// Check if there are still available jumps.
				if (reasonTP && (currentJump < getMaxJumps()) && (_party.getMemberCount() > _deadPlayers.size()))
				{
					currentJump++;
					
					_completedRooms.add(_choosenRoom);
					_choosenRoom = -1;
					
					for (Player p : _party.getMembers())
					{
						if (!_revivedInWaitingRoom.contains(p))
						{
							teleportToNextRoom(p);
						}
					}
					
					createTeleporterTimer(true);
					createSpawnTimer(_choosenRoom);
				}
				else
				{
					for (Player p : _party.getMembers())
					{
						if (!_revivedInWaitingRoom.contains(p))
						{
							teleportToWaitingRoom(p);
						}
					}
					
					killRift();
					cancel();
				}
			}
		};
		
		if (reasonTP)
		{
			final long jumpTime = calcTimeToNextJump();
			teleporterTimer.schedule(teleporterTimerTask, jumpTime); // Teleporter task, 8-10 minutes
			
			earthQuakeTask = ThreadPool.schedule(() ->
			{
				for (Player p : _party.getMembers())
				{
					if (!_revivedInWaitingRoom.contains(p))
					{
						p.sendPacket(new Earthquake(p.getX(), p.getY(), p.getZ(), 65, 9));
					}
				}
			}, jumpTime - 7000);
		}
		else
		{
			teleporterTimer.schedule(teleporterTimerTask, FIVE_SECONDS); // incorrect party member invited.
		}
	}
	
	/**
	 * Initializes a new timer to spawn entities in a specific room.<br>
	 * This method cancels any existing {@code spawnTimer} before creating a new one.<br>
	 * It schedules the spawn action based on the delay defined in {@code GeneralConfig}.
	 * @param room The identifier for the room where spawning should occur.
	 */
	public void createSpawnTimer(byte room)
	{
		if (spawnTimerTask != null)
		{
			spawnTimerTask.cancel();
			spawnTimerTask = null;
		}
		
		if (spawnTimer != null)
		{
			spawnTimer.cancel();
			spawnTimer = null;
		}
		
		spawnTimer = new Timer();
		spawnTimerTask = new TimerTask()
		{
			@Override
			public void run()
			{
				DimensionalRiftManager.getInstance().getRoom(_type, room).spawn();
			}
		};
		
		spawnTimer.schedule(spawnTimerTask, GeneralConfig.RIFT_SPAWN_DELAY);
	}
	
	/**
	 * Handles the logic when a new member joins the party.<br>
	 * A party change inside the rift sends the whole party back to the waiting room and ends the rift.
	 */
	public void partyMemberInvited()
	{
		for (Player member : _party.getMembers())
		{
			teleportToWaitingRoom(member);
		}
		
		killRift();
	}
	
	/**
	 * Handles the logic when a {@code Player} leaves the party.<br>
	 * A party change inside the rift sends the leaving player and the whole party back to the waiting room and ends the rift.
	 * @param player The {@code Player} who has exited the party.
	 */
	public void partyMemberExited(Player player)
	{
		if (player.isOnline())
		{
			teleportToWaitingRoom(player);
		}
		
		for (Player member : _party.getMembers())
		{
			teleportToWaitingRoom(member);
		}
		
		killRift();
	}
	
	/**
	 * Manually teleports the party to the next room.<br>
	 * This method checks if the player is the leader and has jumps remaining.<br>
	 * It updates the jump counter and moves all party members to the new location.
	 * @param player The {@code Player} who initiates the teleport.
	 * @param npc The {@code Npc} used to display information messages.
	 */
	public void manualTeleport(Player player, Npc npc)
	{
		final Party party = player.getParty();
		if ((party == null) || !party.isInDimensionalRift())
		{
			return;
		}
		
		if (player.getObjectId() != party.getLeaderObjectId())
		{
			DimensionalRiftManager.getInstance().showHtmlFile(player, "data/html/seven_signs/rift/NotPartyLeader.htm", npc);
			return;
		}
		
		// Check if the maximum jump limit has been reached.
		if (currentJump >= getMaxJumps())
		{
			DimensionalRiftManager.getInstance().showHtmlFile(player, "data/html/seven_signs/rift/AlreadyTeleported.htm", npc);
			return;
		}
		
		// Increase the jump counter.
		currentJump++;
		
		DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).unspawn().setPartyInside(false);
		_completedRooms.add(_choosenRoom);
		_choosenRoom = -1;
		
		for (Player p : _party.getMembers())
		{
			teleportToNextRoom(p);
		}
		
		DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).setPartyInside(true);
		
		createSpawnTimer(_choosenRoom);
		createTeleporterTimer(true);
	}
	
	/**
	 * Manually ends the current dimensional rift for a party.<br>
	 * This method checks if the {@code Player} is the leader of the party.<br>
	 * It teleports all members to the waiting room and destroys the rift.
	 * @param player The {@code Player} who initiated the exit.
	 * @param npc The {@code Npc} associated with the current rift.
	 */
	public void manualExitRift(Player player, Npc npc)
	{
		final Party party = player.getParty();
		if ((party == null) || !party.isInDimensionalRift())
		{
			return;
		}
		
		if (player.getObjectId() != party.getLeaderObjectId())
		{
			DimensionalRiftManager.getInstance().showHtmlFile(player, "data/html/seven_signs/rift/NotPartyLeader.htm", npc);
			return;
		}
		
		for (Player p : party.getMembers())
		{
			teleportToWaitingRoom(p);
		}
		
		killRift();
	}
	
	/**
	 * Moves the specified player to the next available room in the rift.<br>
	 * This method selects a random free room that has not been completed yet.<br>
	 * It updates the room status and moves the {@code Player} to the new coordinates.
	 * @param player The {@code Player} instance to teleport.
	 */
	protected void teleportToNextRoom(Player player)
	{
		if (_choosenRoom == -1)
		{
			List<Byte> emptyRooms;
			do
			{
				emptyRooms = DimensionalRiftManager.getInstance().getFreeRooms(_type);
				
				// Do not tp in the same room a second time
				emptyRooms.removeAll(_completedRooms);
				
				// If no room left, find any empty
				if (emptyRooms.isEmpty())
				{
					emptyRooms = DimensionalRiftManager.getInstance().getFreeRooms(_type);
				}
				
				_choosenRoom = emptyRooms.get(Rnd.get(1, emptyRooms.size()) - 1);
			}
			while (DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).isPartyInside());
		}
		
		DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).setPartyInside(true);
		checkBossRoom(_choosenRoom);
		player.teleToLocation(getRoomCoord(_choosenRoom));
	}
	
	/**
	 * Moves the specified player to the waiting room.<br>
	 * This method also checks if the player should complete quest 635.
	 * @param player The {@code Player} to teleport.
	 */
	protected void teleportToWaitingRoom(Player player)
	{
		DimensionalRiftManager.getInstance().teleportToWaitingRoom(player);
		final Quest riftQuest = ScriptManager.getInstance().getQuest(635);
		if (riftQuest != null)
		{
			final QuestState qs = player.getQuestState(riftQuest.getName());
			if ((qs != null) && qs.isCond(1))
			{
				qs.exitQuest(true, true);
			}
		}
	}
	
	/**
	 * Ends the current dimensional rift instance.<br>
	 * Clears all progress and resets internal state variables.<br>
	 * Removes the party association from the {@code Party} object.<br>
	 * Cancels active tasks and notifies the {@code DimensionalRiftManager}.
	 */
	public void killRift()
	{
		_completedRooms.clear();
		
		if (_party != null)
		{
			_party.setDimensionalRift(null);
		}
		
		_party = null;
		_revivedInWaitingRoom = null;
		_deadPlayers = null;
		
		if (earthQuakeTask != null)
		{
			earthQuakeTask.cancel(false);
			earthQuakeTask = null;
		}
		
		DimensionalRiftManager.getInstance().getRoom(_type, _choosenRoom).unspawn().setPartyInside(false);
		DimensionalRiftManager.getInstance().killRift(this);
	}
	
	/**
	 * Retrieves the timer responsible for handling teleportation.<br>
	 * This timer manages the timing of jumps between rooms.
	 * @return The {@code Timer} object used for teleportation.
	 */
	public Timer getTeleportTimer()
	{
		return teleporterTimer;
	}
	
	/**
	 * Retrieves the current {@code TimerTask} responsible for teleportation.
	 * @return the {@code TimerTask} instance or {@code null} if it is not initialized.
	 */
	public TimerTask getTeleportTimerTask()
	{
		return teleporterTimerTask;
	}
	
	/**
	 * Retrieves the timer responsible for spawning entities.
	 * @return the {@code Timer} instance used for spawning.
	 */
	public Timer getSpawnTimer()
	{
		return spawnTimer;
	}
	
	/**
	 * Retrieves the current {@code TimerTask} responsible for spawning.
	 * @return the {@code TimerTask} used for spawning, or {@code null} if none exists.
	 */
	public TimerTask getSpawnTimerTask()
	{
		return spawnTimerTask;
	}
	
	/**
	 * Sets the {@code Timer} used for teleportation.<br>
	 * This updates the internal {@code teleporterTimer} field.
	 * @param t The {@code Timer} to be used for teleporting.
	 */
	public void setTeleportTimer(Timer t)
	{
		teleporterTimer = t;
	}
	
	/**
	 * Sets the {@code TimerTask} for the teleporter timer.<br>
	 * This method updates the internal reference to the teleportation task.
	 * @param tt The {@code TimerTask} to be assigned.
	 */
	public void setTeleportTimerTask(TimerTask tt)
	{
		teleporterTimerTask = tt;
	}
	
	/**
	 * Sets the {@code spawnTimer} for this rift.<br>
	 * This method updates the internal timer used to manage spawning.
	 * @param t The {@code Timer} instance to be assigned to the spawn timer.
	 */
	public void setSpawnTimer(Timer t)
	{
		spawnTimer = t;
	}
	
	/**
	 * Sets the task for the spawn timer.<br>
	 * This method updates the {@code spawnTimerTask} field with a new {@code TimerTask}.
	 * @param st The {@code TimerTask} to be assigned.
	 */
	public void setSpawnTimerTask(TimerTask st)
	{
		spawnTimerTask = st;
	}
	
	/**
	 * Calculates the time until the next automatic jump occurs.<br>
	 * It uses a random value from {@code GeneralConfig}.<br>
	 * The result is multiplied if the current room is a boss room.
	 * @return the calculated time in milliseconds.
	 */
	private long calcTimeToNextJump()
	{
		final int time = Rnd.get(GeneralConfig.RIFT_AUTO_JUMPS_TIME_MIN, GeneralConfig.RIFT_AUTO_JUMPS_TIME_MAX) * 1000;
		
		if (isBossRoom)
		{
			return (long) (time * GeneralConfig.RIFT_BOSS_ROOM_TIME_MUTIPLY);
		}
		
		return time;
	}
	
	/**
	 * Handles the logic when a party member dies inside the rift.<br>
	 * This method adds the {@code Player} to the internal list of dead players.
	 * @param player The {@code Player} who has died.
	 */
	public void memberDead(Player player)
	{
		if (!_deadPlayers.contains(player))
		{
			_deadPlayers.add(player);
		}
	}
	
	/**
	 * Removes a {@code Player} from the list of dead members.<br>
	 * This is called when a member is revived within the rift.
	 * @param player The {@code Player} who was resurrected.
	 */
	public void memberRessurected(Player player)
	{
		_deadPlayers.remove(player);
	}
	
	/**
	 * Handles the logic when a player uses a teleport.<br>
	 * It updates the status of the {@code Player} in internal lists.<br>
	 * If the active party size falls below the minimum required by {@code GeneralConfig}, it teleports members and ends the rift.
	 * @param player The {@code Player} who used the teleport.
	 */
	public void usedTeleport(Player player)
	{
		if (!_revivedInWaitingRoom.contains(player))
		{
			_revivedInWaitingRoom.add(player);
		}
		
		if (!_deadPlayers.contains(player))
		{
			_deadPlayers.add(player);
		}
		
		if ((_party.getMemberCount() - _revivedInWaitingRoom.size()) < GeneralConfig.RIFT_MIN_PARTY_SIZE)
		{
			// int pcm = _party.getMemberCount();
			// int rev = revivedInWaitingRoom.size();
			// int min = Config.RIFT_MIN_PARTY_SIZE;
			
			for (Player p : _party.getMembers())
			{
				if ((p != null) && !_revivedInWaitingRoom.contains(p))
				{
					teleportToWaitingRoom(p);
				}
			}
			
			killRift();
		}
	}
	
	/**
	 * Retrieves the list of players who are currently dead.<br>
	 * This method returns a {@code Collection} of {@code Player} objects.
	 * @return A collection containing all dead {@code Player} instances.
	 */
	public Collection<Player> getDeadMemberList()
	{
		return _deadPlayers;
	}
	
	/**
	 * Retrieves the list of players who were revived while in the waiting room.
	 * @return A {@code Collection} of {@code Player} objects.
	 */
	public Collection<Player> getRevivedAtWaitingRoom()
	{
		return _revivedInWaitingRoom;
	}
	
	/**
	 * Checks if the current room is a boss room.<br>
	 * This method updates the {@code isBossRoom} flag based on the provided room ID.
	 * @param room The unique identifier for the room to check.
	 */
	public void checkBossRoom(byte room)
	{
		isBossRoom = DimensionalRiftManager.getInstance().getRoom(_type, room).isBossRoom();
	}
	
	/**
	 * Retrieves the teleport coordinates for a specific room.<br>
	 * This method uses the rift type and room ID to find the correct location.
	 * @param room The unique identifier of the room.
	 * @return The {@code Location} object containing the teleport coordinates.
	 */
	public Location getRoomCoord(byte room)
	{
		return DimensionalRiftManager.getInstance().getRoom(_type, room).getTeleportCoorinates();
	}
	
	/**
	 * Retrieves the maximum number of jumps allowed in a rift.<br>
	 * It checks the value defined in {@code GeneralConfig}.<br>
	 * If the config value is outside the range of {@code 1} to {@code 8}, it returns {@code 4}.
	 * @return The maximum jump count as a {@code byte}.
	 */
	public byte getMaxJumps()
	{
		if ((GeneralConfig.RIFT_MAX_JUMPS <= 8) && (GeneralConfig.RIFT_MAX_JUMPS >= 1))
		{
			return (byte) GeneralConfig.RIFT_MAX_JUMPS;
		}
		
		return 4;
	}
}
