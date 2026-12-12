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
package org.l2jmobius.gameserver.entity.zone.type;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.OlympiadManager;
import org.l2jmobius.gameserver.entity.zone.AbstractZoneSettings;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneRespawn;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameTask;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a specific zone configuration for an olympiad stadium.<br>
 * This class handles the unique behaviors and settings required for olympiad events.
 * @author durgus, DS
 */
public class OlympiadStadiumZone extends ZoneRespawn
{
	private List<Location> _spectatorLocations;
	
	/**
	 * Creates a new {@code OlympiadStadiumZone} instance.<br>
	 * This constructor initializes the zone with a specific ID.<br>
	 * It also loads or creates the default settings for this zone.
	 * @param id The unique identifier for the stadium zone.
	 */
	public OlympiadStadiumZone(int id)
	{
		super(id);
		AbstractZoneSettings settings = ZoneManager.getSettings(getName());
		if (settings == null)
		{
			settings = new Settings();
		}
		
		setSettings(settings);
		
		_checkAffected = true;
	}
	
	public class Settings extends AbstractZoneSettings
	{
		private OlympiadGameTask _task = null;
		
		protected Settings()
		{
		}
		
		public OlympiadGameTask getOlympiadTask()
		{
			return _task;
		}
		
		protected void setTask(OlympiadGameTask task)
		{
			_task = task;
		}
		
		@Override
		public void clear()
		{
			_task = null;
		}
	}
	
	/**
	 * Retrieves the configuration settings for this zone.<br>
	 * This method returns a {@code Settings} object.
	 * @return the {@code Settings} of the current zone.
	 */
	@Override
	public Settings getSettings()
	{
		return (Settings) super.getSettings();
	}
	
	/**
	 * Adds a new task to the olympiad stadium settings.<br>
	 * This method links an {@code OlympiadGameTask} to the current zone.
	 * @param task The {@code OlympiadGameTask} to be registered.
	 */
	public void registerTask(OlympiadGameTask task)
	{
		getSettings().setTask(task);
	}
	
	/**
	 * Opens all closed doors in the current instance.<br>
	 * This method iterates through every {@code Door} object.<br>
	 * It calls {@code openMe()} on any door that is not already open.
	 */
	public void openDoors()
	{
		for (Door door : InstanceManager.getInstance().getInstance(getInstanceId()).getDoors())
		{
			if ((door != null) && !door.isOpen())
			{
				door.openMe();
			}
		}
	}
	
	/**
	 * Closes all open doors in the current instance.<br>
	 * This method iterates through every {@code Door} object.<br>
	 * It checks if the door is not {@code null} and currently open.<br>
	 * If both conditions are met, it calls {@code closeMe()} on that door.
	 */
	public void closeDoors()
	{
		for (Door door : InstanceManager.getInstance().getInstance(getInstanceId()).getDoors())
		{
			if ((door != null) && door.isOpen())
			{
				door.closeMe();
			}
		}
	}
	
	/**
	 * Spawns the buffer NPCs within the current instance.<br>
	 * This method checks all {@code Npc} objects in the zone.<br>
	 * It triggers {@code spawnMe()} for any {@code OlympiadManager} that is not yet spawned.
	 */
	public void spawnBuffers()
	{
		for (Npc buffer : InstanceManager.getInstance().getInstance(getInstanceId()).getNpcs())
		{
			if ((buffer instanceof OlympiadManager) && !buffer.isSpawned())
			{
				buffer.spawnMe();
			}
		}
	}
	
	/**
	 * Removes all active buffers from the current instance.<br>
	 * This method iterates through all {@code Npc} objects in the zone.<br>
	 * It checks if an {@code OlympiadManager} is spawned and calls its decay method.
	 */
	public void deleteBuffers()
	{
		for (Npc buffer : InstanceManager.getInstance().getInstance(getInstanceId()).getNpcs())
		{
			if ((buffer instanceof OlympiadManager) && buffer.isSpawned())
			{
				buffer.decayMe();
			}
		}
	}
	
	/**
	 * Sends the current olympiad information to relevant players.<br>
	 * This method identifies observers and opponents within the same instance.<br>
	 * It then sends an {@code ExOlympiadUserInfo} packet to those targets.
	 * @param player The {@code Player} whose status needs to be broadcast.
	 */
	public void broadcastStatusUpdate(Player player)
	{
		final ExOlympiadUserInfo packet = new ExOlympiadUserInfo(player);
		for (Player target : getPlayersInside())
		{
			if ((target != null) && (target.getObserverMode().isActive() || (target.getOlympiadSide() != player.getOlympiadSide())) && (target.getInstanceId() == player.getInstanceId()))
			{
				target.sendPacket(packet);
			}
		}
	}
	
	/**
	 * Sends a specific packet to all players in observer mode.<br>
	 * This method checks if the player is currently observing the zone.<br>
	 * It ensures the player belongs to the correct instance before sending.
	 * @param packet The {@code ServerPacket} to be sent to the observers.
	 */
	public void broadcastPacketToObservers(ServerPacket packet)
	{
		for (Player creature : getPlayersInside())
		{
			if ((creature != null) && creature.getObserverMode().isActive() && (creature.getInstanceId() == getInstanceId()))
			{
				creature.sendPacket(packet);
			}
		}
	}
	
	/**
	 * Sends a packet to all players currently inside this zone.<br>
	 * It checks if the player belongs to the same instance before sending.
	 * @param packet The {@code ServerPacket} to be sent to the players.
	 */
	@Override
	public void broadcastPacket(ServerPacket packet)
	{
		for (Player creature : getPlayersInside())
		{
			if ((creature != null) && (creature.getInstanceId() == getInstanceId()))
			{
				creature.sendPacket(packet);
			}
		}
	}
	
	/**
	 * Checks if a {@code Creature} is affected by this zone.<br>
	 * It verifies the creature's instance ID matches the current zone.
	 * @param creature The {@code Creature} to check.
	 * @return {@code true} if the creature is affected, {@code false} otherwise.
	 */
	@Override
	protected boolean isAffected(Creature creature)
	{
		if (super.isAffected(creature))
		{
			if (creature.getInstanceId() != getInstanceId())
			{
				return false;
			}
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Handles logic when a {@code Creature} enters the zone.<br>
	 * It sets the PVP status and checks for olympiad requirements.<br>
	 * Players who do not meet the entry criteria will be kicked.<br>
	 * Pets are automatically unsummoned if they are present.
	 * @param creature The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
		creature.setInsideZone(ZoneId.PVP, true);
		
		if (creature.isPlayer() && (getSettings().getOlympiadTask() != null) && getSettings().getOlympiadTask().isBattleStarted())
		{
			creature.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_A_COMBAT_ZONE);
			getSettings().getOlympiadTask().getGame().sendOlympiadInfo(creature);
		}
		
		if (!creature.isPlayable())
		{
			return;
		}
		
		final Player player = creature.asPlayer();
		if (player != null)
		{
			// only participants, observers and GMs allowed
			if (!player.isGM() && !player.isInOlympiadMode() && !player.getObserverMode().isActive())
			{
				ThreadPool.execute(new KickPlayer(player));
			}
			else
			{
				// check for pet
				if (player.hasPet())
				{
					player.getSummon().unSummon(player);
				}
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} leaves the zone.<br>
	 * It updates the {@code ZoneId} status for the creature.<br>
	 * It sends specific packets if a player leaves during an active olympiad task.
	 * @param creature The {@code Creature} that is exiting the zone.
	 */
	@Override
	protected void onExit(Creature creature)
	{
		creature.setInsideZone(ZoneId.PVP, false);
		
		if (creature.isPlayer() && (getSettings().getOlympiadTask() != null) && getSettings().getOlympiadTask().isBattleStarted())
		{
			creature.sendPacket(SystemMessageId.YOU_HAVE_LEFT_A_COMBAT_ZONE);
			creature.sendPacket(ExOlympiadMatchEnd.STATIC_PACKET);
		}
	}
	
	/**
	 * Updates the zone status for all characters currently inside this zone.<br>
	 * It checks if an olympiad battle has started based on the zone settings.<br>
	 * Players receive a system message and updated PVP status depending on the battle state.
	 */
	public void updateZoneStatusForCharactersInside()
	{
		if (getSettings().getOlympiadTask() == null)
		{
			return;
		}
		
		final boolean battleStarted = getSettings().getOlympiadTask().isBattleStarted();
		final SystemMessage sm = battleStarted ? new SystemMessage(SystemMessageId.YOU_HAVE_ENTERED_A_COMBAT_ZONE) : new SystemMessage(SystemMessageId.YOU_HAVE_LEFT_A_COMBAT_ZONE);
		for (Creature creature : getCharactersInside())
		{
			if (creature == null)
			{
				continue;
			}
			
			if (creature.getInstanceId() != getInstanceId())
			{
				continue;
			}
			
			if (battleStarted)
			{
				creature.setInsideZone(ZoneId.PVP, true);
				if (creature.isPlayer())
				{
					creature.sendPacket(sm);
				}
			}
			else
			{
				creature.setInsideZone(ZoneId.PVP, false);
				if (creature.isPlayer())
				{
					creature.sendPacket(sm);
					creature.sendPacket(ExOlympiadMatchEnd.STATIC_PACKET);
				}
			}
			
			creature.broadcastInfo();
		}
	}
	
	private static class KickPlayer implements Runnable
	{
		private Player _player;
		
		public KickPlayer(Player player)
		{
			_player = player;
		}
		
		@Override
		public void run()
		{
			if (_player == null)
			{
				return;
			}
			
			if (_player.hasSummon())
			{
				_player.getSummon().unSummon(_player);
			}
			
			_player.teleToLocation(TeleportWhereType.TOWN);
			_player.setInstanceById(0);
			_player = null;
		}
	}
	
	/**
	 * Parses a location from the configuration file.<br>
	 * It handles specific types like {@code spectatorSpawn}.<br>
	 * If the type is not recognized, it uses the parent class logic.
	 * @param x The X coordinate of the location.
	 * @param y The Y coordinate of the location.
	 * @param z The Z coordinate of the location.
	 * @param type The type of location to parse.
	 */
	@Override
	public void parseLoc(int x, int y, int z, String type)
	{
		if ((type != null) && type.equals("spectatorSpawn"))
		{
			if (_spectatorLocations == null)
			{
				_spectatorLocations = new ArrayList<>();
			}
			
			_spectatorLocations.add(new Location(x, y, z));
		}
		else
		{
			super.parseLoc(x, y, z, type);
		}
	}
	
	/**
	 * Retrieves the list of locations where spectators can spawn.<br>
	 * This method returns all predefined spectator points in the stadium.
	 * @return a {@code List} of {@code Location} objects representing spectator spawns.
	 */
	public List<Location> getSpectatorSpawns()
	{
		return _spectatorLocations;
	}
}
