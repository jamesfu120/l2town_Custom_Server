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

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.l2jmobius.gameserver.GameServer;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.zone.AbstractZoneSettings;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;

/**
 * Represents a specific zone type dedicated to boss encounters.<br>
 * It handles the unique behaviors and settings required for boss-related areas.
 * @author DaRkRaGe
 */
public class BossZone extends ZoneType
{
	private int _timeInvade;
	
	private int[] _oustLoc =
	{
		0,
		0,
		0
	};
	
	public class Settings extends AbstractZoneSettings
	{
		// Track player disconnection times and allow them to log back into the zone if their logout occurred within the _timeInvade period.
		// <player objectId, expiration time in milliseconds>
		private final Map<Integer, Long> _playerAllowedReEntryTimes = new ConcurrentHashMap<>();
		
		// Track players admitted to the zone who should be allowed back in within 30 seconds of a server restart caused by downtime outside of their control.
		private final List<Integer> _playersAllowed = new CopyOnWriteArrayList<>();
		
		private final List<Creature> _raidList = new CopyOnWriteArrayList<>();
		
		protected Settings()
		{
		}
		
		public Map<Integer, Long> getPlayerAllowedReEntryTimes()
		{
			return _playerAllowedReEntryTimes;
		}
		
		public List<Integer> getPlayersAllowed()
		{
			return _playersAllowed;
		}
		
		public List<Creature> getRaidList()
		{
			return _raidList;
		}
		
		@Override
		public void clear()
		{
			_playerAllowedReEntryTimes.clear();
			_playersAllowed.clear();
			_raidList.clear();
		}
	}
	
	/**
	 * Creates a new {@code BossZone} instance with a specific identifier.<br>
	 * This constructor initializes the zone settings and registers it with the {@code GrandBossManager}.
	 * @param id The unique identification number for this boss zone.
	 */
	public BossZone(int id)
	{
		super(id);
		_oustLoc = new int[3];
		AbstractZoneSettings settings = ZoneManager.getSettings(getName());
		if (settings == null)
		{
			settings = new Settings();
		}
		
		setSettings(settings);
		GrandBossManager.getInstance().addZone(this);
	}
	
	/**
	 * Retrieves the configuration settings for this boss zone.<br>
	 * This method returns an instance of the {@code Settings} class.
	 * @return the {@code Settings} object associated with this zone.
	 */
	@Override
	public Settings getSettings()
	{
		return (Settings) super.getSettings();
	}
	
	/**
	 * Sets a specific configuration parameter for this zone.<br>
	 * This method updates internal values like {@code InvadeTime} or coordinates.<br>
	 * If the name is not recognized, it passes the value to the parent class.
	 * @param name The name of the parameter to set.
	 * @param value The string value associated with the parameter.
	 */
	@Override
	public void setParameter(String name, String value)
	{
		if (name.equals("InvadeTime"))
		{
			_timeInvade = Integer.parseInt(value);
		}
		else if (name.equals("oustX"))
		{
			_oustLoc[0] = Integer.parseInt(value);
		}
		else if (name.equals("oustY"))
		{
			_oustLoc[1] = Integer.parseInt(value);
		}
		else if (name.equals("oustZ"))
		{
			_oustLoc[2] = Integer.parseInt(value);
		}
		else
		{
			super.setParameter(name, value);
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters the boss zone.<br>
	 * It checks if the player is allowed to enter based on specific rules.<br>
	 * Players who are not permitted will be teleported out of the zone.<br>
	 * Summons are automatically removed if they enter illegally.
	 * @param creature The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			if (player.isGM())
			{
				return;
			}
			
			// if player has been (previously) cleared by npc/ai for entry and the zone is
			// set to receive players (aka not waiting for boss to respawn)
			final int objectId = player.getObjectId();
			if (getSettings().getPlayersAllowed().contains(objectId))
			{
				// Get the information about this player's last logout exit from this zone.
				final Long expirationTime = getSettings().getPlayerAllowedReEntryTimes().get(objectId);
				
				// with legal entries, do nothing.
				if (expirationTime == null) // legal null expirationTime entries
				{
					if (GameServer.getStartTime() > (System.currentTimeMillis() - _timeInvade))
					{
						return;
					}
				}
				else
				{
					// legal non-null logoutTime entries
					getSettings().getPlayerAllowedReEntryTimes().remove(objectId);
					if (expirationTime.longValue() > System.currentTimeMillis())
					{
						return;
					}
				}
				
				getSettings().getPlayersAllowed().remove(getSettings().getPlayersAllowed().indexOf(objectId));
			}
			
			// teleport out all players who attempt "illegal" (re-)entry
			if ((_oustLoc[0] != 0) && (_oustLoc[1] != 0) && (_oustLoc[2] != 0))
			{
				player.teleToLocation(_oustLoc[0], _oustLoc[1], _oustLoc[2]);
			}
			else
			{
				player.teleToLocation(TeleportWhereType.TOWN);
			}
		}
		else if (creature.isSummon())
		{
			final Player player = creature.asPlayer();
			if (player != null)
			{
				if (getSettings().getPlayersAllowed().contains(player.getObjectId()) || player.isGM())
				{
					return;
				}
				
				// Remove the summon and teleport out any owner attempting an illegal re-entry.
				if ((_oustLoc[0] != 0) && (_oustLoc[1] != 0) && (_oustLoc[2] != 0))
				{
					player.teleToLocation(_oustLoc[0], _oustLoc[1], _oustLoc[2]);
				}
				else
				{
					player.teleToLocation(TeleportWhereType.TOWN);
				}
			}
			
			creature.asSummon().unSummon(player);
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} leaves the zone.<br>
	 * It updates re-entry permissions for players and manages raid boss positions.<br>
	 * If no playable characters remain, it may trigger bosses to return home.
	 * @param creature The {@code Creature} that is exiting the zone.
	 */
	@Override
	protected void onExit(Creature creature)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			if (player.isGM())
			{
				return;
			}
			
			// Store the disconnect time if the player logs out to determine whether they should be allowed back into the zone later.
			final int objectId = player.getObjectId();
			if (!player.isOnline() && getSettings().getPlayersAllowed().contains(objectId))
			{
				// mark the time that the player left the zone
				getSettings().getPlayerAllowedReEntryTimes().put(objectId, System.currentTimeMillis() + _timeInvade);
			}
			else
			{
				if (getSettings().getPlayersAllowed().contains(objectId))
				{
					getSettings().getPlayersAllowed().remove(getSettings().getPlayersAllowed().indexOf(objectId));
				}
				
				getSettings().getPlayerAllowedReEntryTimes().remove(objectId);
			}
		}
		
		if (creature.isPlayable() && (getCharactersInside() != null) && !getCharactersInside().isEmpty())
		{
			getSettings().getRaidList().clear();
			int count = 0;
			for (Creature obj : getCharactersInside())
			{
				if (obj == null)
				{
					continue;
				}
				
				if (obj.isPlayable())
				{
					count++;
				}
				else if (obj.isAttackable() && obj.isRaid())
				{
					getSettings().getRaidList().add(obj);
				}
			}
			
			// If inside zone is not any player, force all boss instance return to its spawn points.
			if ((count == 0) && !getSettings().getRaidList().isEmpty())
			{
				for (int i = 0; i < getSettings().getRaidList().size(); i++)
				{
					final Attackable raid = getSettings().getRaidList().get(i).asAttackable();
					if ((raid == null) || (raid.getSpawn() == null) || raid.isDead())
					{
						continue;
					}
					
					if (!raid.isInsideRadius2D(raid.getSpawn(), 150))
					{
						raid.returnHome();
					}
				}
			}
		}
		
		if (creature.isAttackable() && creature.isRaid() && !creature.isDead())
		{
			creature.asAttackable().returnHome();
		}
	}
	
	/**
	 * Enables or disables this boss zone.<br>
	 * If the state changes, all current players are removed from the zone.
	 * @param flag The new enabled state to set.
	 */
	@Override
	public void setEnabled(boolean flag)
	{
		if (isEnabled() != flag)
		{
			oustAllPlayers();
		}
		
		super.setEnabled(flag);
	}
	
	/**
	 * Retrieves the invasion time for this boss zone.<br>
	 * This value determines how long players can remain in the zone during an event.
	 * @return The current invasion time as an {@code int}.
	 */
	public int getTimeInvade()
	{
		return _timeInvade;
	}
	
	/**
	 * Updates the list of players who are allowed to enter this zone.<br>
	 * If the provided {@code List<Integer>} is {@code null}, no changes occur.<br>
	 * This method clears the existing list before adding the new values.
	 * @param players The list of player IDs to allow into the zone.
	 */
	public void setAllowedPlayers(List<Integer> players)
	{
		if (players != null)
		{
			final List<Integer> playersAllowed = getSettings().getPlayersAllowed();
			playersAllowed.clear();
			playersAllowed.addAll(players);
		}
	}
	
	/**
	 * Retrieves the list of players allowed to re-enter the zone.<br>
	 * This method accesses the internal settings of the {@code BossZone}.
	 * @return a {@code List} of player IDs.
	 */
	public List<Integer> getAllowedPlayers()
	{
		return getSettings().getPlayersAllowed();
	}
	
	/**
	 * Checks if a {@code Player} is permitted to stay in the zone.<br>
	 * Returns {@code true} if the player is a GM or is on the allowed list.<br>
	 * If not allowed, the player is teleported out of the zone and returns {@code false}.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is allowed, otherwise {@code false}.
	 */
	public boolean isPlayerAllowed(Player player)
	{
		if (player.isGM() || getSettings().getPlayersAllowed().contains(player.getObjectId()))
		{
			return true;
		}
		
		if ((_oustLoc[0] != 0) && (_oustLoc[1] != 0) && (_oustLoc[2] != 0))
		{
			player.teleToLocation(_oustLoc[0], _oustLoc[1], _oustLoc[2]);
		}
		else
		{
			player.teleToLocation(TeleportWhereType.TOWN);
		}
		
		return false;
	}
	
	/**
	 * Moves all online players currently inside this zone to a new location.<br>
	 * It iterates through all creatures and checks if they are active {@code Player} objects.<br>
	 * If the player is online, it calls {@code teleToLocation} on them.
	 * @param loc The destination {@code Location} where players will be moved.
	 */
	public void movePlayersTo(Location loc)
	{
		for (Creature creature : getCharactersInside())
		{
			if ((creature != null) && creature.isPlayer())
			{
				final Player player = creature.asPlayer();
				if (player.isOnline())
				{
					player.teleToLocation(loc);
				}
			}
		}
	}
	
	/**
	 * Removes all players from the current zone.<br>
	 * Teleports online players to a specific location or the town.<br>
	 * Clears all allowed re-entry data in the settings.
	 */
	@Override
	public void oustAllPlayers()
	{
		if (getCharactersInside().isEmpty())
		{
			return;
		}
		
		for (Creature creature : getCharactersInside())
		{
			if ((creature != null) && creature.isPlayer())
			{
				final Player player = creature.asPlayer();
				if (player.isOnline())
				{
					if ((_oustLoc[0] != 0) && (_oustLoc[1] != 0) && (_oustLoc[2] != 0))
					{
						player.teleToLocation(_oustLoc[0], _oustLoc[1], _oustLoc[2]);
					}
					else
					{
						player.teleToLocation(TeleportWhereType.TOWN);
					}
				}
			}
		}
		
		getSettings().getPlayerAllowedReEntryTimes().clear();
		getSettings().getPlayersAllowed().clear();
	}
	
	/**
	 * Grants a {@code Player} permission to re-enter the zone.<br>
	 * This method adds the player to the allowed list.<br>
	 * It also sets an expiration time based on the provided duration.
	 * @param player The {@code Player} object to grant entry to.
	 * @param durationInSec The number of seconds for which entry is allowed.
	 */
	public void allowPlayerEntry(Player player, int durationInSec)
	{
		if (player.isGM())
		{
			return;
		}
		
		final int objectId = player.getObjectId();
		if (!getSettings().getPlayersAllowed().contains(objectId))
		{
			getSettings().getPlayersAllowed().add(objectId);
		}
		
		getSettings().getPlayerAllowedReEntryTimes().put(objectId, System.currentTimeMillis() + (durationInSec * 1000));
	}
	
	/**
	 * Removes a {@code Player} from the allowed list.<br>
	 * This method clears the player's entry permissions and re-entry times.<br>
	 * It does not affect players with GM status.
	 * @param player The {@code Player} to be removed from the zone settings.
	 */
	public void removePlayer(Player player)
	{
		if (player.isGM())
		{
			return;
		}
		
		final int objectId = player.getObjectId();
		getSettings().getPlayersAllowed().remove(Integer.valueOf(objectId));
		getSettings().getPlayerAllowedReEntryTimes().remove(objectId);
	}
	
	// public void updateKnownList(Npc npc)
	// {
	// if ((_characterList == null) || _characterList.isEmpty())
	// {
	// return;
	// }
	//
	// final Map<Integer, Player> npcKnownPlayers = npc.getKnownList().getKnownPlayers();
	// for (Creature creature : getCharactersInside())
	// {
	// if ((character != null) && character.isPlayer())
	// {
	// final Player player = character.asPlayer();
	// if (player.isOnline())
	// {
	// npcKnownPlayers.put(player.getObjectId(), player);
	// }
	// }
	// }
	// }
}
