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
package org.l2jmobius.gameserver.mechanics.siege.clanhalls;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Calendar;
import java.util.logging.Level;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.residences.ClanHall;
import org.l2jmobius.gameserver.entity.zone.type.SiegableHallZone;
import org.l2jmobius.gameserver.entity.zone.type.SiegeZone;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClan;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClanType;
import org.l2jmobius.gameserver.network.serverpackets.SiegeInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a clan hall that can be captured and contested during siege events.<br>
 * This class handles the specific mechanics for {@code SiegableHallZone} areas.<br>
 * It manages ownership transitions between different {@code Clan} entities.
 * @author BiggBoss
 */
public class SiegableHall extends ClanHall
{
	private static final String SQL_SAVE = "UPDATE siegable_clanhall SET ownerId=?, nextSiege=? WHERE clanHallId=?";
	
	private Calendar _nextSiege;
	private final long _siegeLength;
	private final int[] _scheduleConfig =
	{
		7,
		0,
		0,
		12,
		0
	};
	
	private SiegeStatus _status = SiegeStatus.REGISTERING;
	private SiegeZone _siegeZone;
	
	private ClanHallSiegeEngine _siege;
	
	/**
	 * Creates a new instance of {@code SiegableHall} using the provided statistics.<br>
	 * This constructor initializes siege length, schedule configurations, and next siege dates.<br>
	 * It also determines if the hall is free based on the owner ID.
	 * @param set The {@code StatSet} containing configuration data for this hall.
	 */
	public SiegableHall(StatSet set)
	{
		super(set);
		_siegeLength = set.getLong("siegeLength");
		final String[] rawSchConfig = set.getString("scheduleConfig").split(";");
		if (rawSchConfig.length == 5)
		{
			for (int i = 0; i < 5; i++)
			{
				try
				{
					_scheduleConfig[i] = Integer.parseInt(rawSchConfig[i]);
				}
				catch (Exception e)
				{
					LOGGER.warning("SiegableHall - " + getName() + ": Wrong schedule_config parameters!");
				}
			}
		}
		else
		{
			LOGGER.warning(getName() + ": Wrong schedule_config value in siegable_halls table, using default (7 days)");
		}
		
		_nextSiege = Calendar.getInstance();
		final long nextSiege = set.getLong("nextSiege");
		if ((nextSiege - System.currentTimeMillis() - 3600000) < 0)
		{
			updateNextSiege();
		}
		else
		{
			_nextSiege.setTimeInMillis(nextSiege);
		}
		
		if (getOwnerId() != 0)
		{
			_isFree = false;
			loadFunctions();
		}
	}
	
	/**
	 * Creates a new {@code Door} instance for the hall.<br>
	 * This method calls {@code spawnDoor(false)} by default.
	 */
	public void spawnDoor()
	{
		spawnDoor(false);
	}
	
	/**
	 * Spawns and initializes the doors for this hall.<br>
	 * It revives dead doors and sets their health based on the provided flag.<br>
	 * Any open doors are automatically closed during this process.
	 * @param isDoorWeak Set to {@code true} to spawn doors with half of their maximum health. Set to {@code false} to spawn doors with full health.
	 */
	public void spawnDoor(boolean isDoorWeak)
	{
		for (Door door : getDoors())
		{
			if (door.isDead())
			{
				door.doRevive();
				if (isDoorWeak)
				{
					door.setCurrentHp(door.getMaxHp() / 2);
				}
				else
				{
					door.setCurrentHp(door.getMaxHp());
				}
			}
			
			if (door.isOpen())
			{
				door.closeMe();
			}
		}
	}
	
	/**
	 * Updates the current hall information in the database.<br>
	 * It saves the owner ID and the next siege time.<br>
	 * Any errors during the process are logged as a warning.
	 */
	@Override
	public void updateDb()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_SAVE))
		{
			ps.setInt(1, getOwnerId());
			ps.setLong(2, getNextSiegeTime());
			ps.setInt(3, getId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: SiegableHall.updateDb(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Sets the siege engine for this hall.<br>
	 * This method updates the internal {@code _siege} field.<br>
	 * It also links the engine to the associated {@code SiegeZone}.
	 * @param siegable The {@code ClanHallSiegeEngine} instance to assign.
	 */
	public void setSiege(ClanHallSiegeEngine siegable)
	{
		_siege = siegable;
		_siegeZone.setSiegeInstance(siegable);
	}
	
	/**
	 * Retrieves the {@code ClanHallSiegeEngine} associated with this hall.<br>
	 * This engine handles the logic for the siege mechanics.
	 * @return the {@code ClanHallSiegeEngine} instance or {@code null} if none exists.
	 */
	public ClanHallSiegeEngine getSiege()
	{
		return _siege;
	}
	
	/**
	 * Retrieves the date of the next scheduled siege.<br>
	 * This method returns the {@code Calendar} object stored in the private field.
	 * @return The {@code Calendar} representing the next siege date.
	 */
	public Calendar getSiegeDate()
	{
		return _nextSiege;
	}
	
	/**
	 * Retrieves the timestamp for the next scheduled siege.<br>
	 * This value is returned in milliseconds.
	 * @return The time of the next siege as a {@code long}.
	 */
	public long getNextSiegeTime()
	{
		return _nextSiege.getTimeInMillis();
	}
	
	/**
	 * Retrieves the duration of the siege.<br>
	 * This value represents how long the siege lasts in milliseconds.
	 * @return The length of the siege as a {@code long}.
	 */
	public long getSiegeLength()
	{
		return _siegeLength;
	}
	
	/**
	 * Sets the date for the next siege.<br>
	 * This method updates the internal {@code Calendar} object with a new timestamp.
	 * @param date The time in milliseconds to set as the next siege date.
	 */
	public void setNextSiegeDate(long date)
	{
		_nextSiege.setTimeInMillis(date);
	}
	
	/**
	 * Sets the date for the next siege.<br>
	 * This method updates the internal {@code _nextSiege} field.
	 * @param c The {@code Calendar} object representing the new siege date.
	 */
	public void setNextSiegeDate(Calendar c)
	{
		_nextSiege = c;
	}
	
	/**
	 * Calculates the next siege date based on the internal schedule configuration.<br>
	 * This method updates the {@code _nextSiege} field and saves the new value to the database.
	 */
	public void updateNextSiege()
	{
		final Calendar callendar = Calendar.getInstance();
		callendar.add(Calendar.DAY_OF_YEAR, _scheduleConfig[0]);
		callendar.add(Calendar.MONTH, _scheduleConfig[1]);
		callendar.add(Calendar.YEAR, _scheduleConfig[2]);
		callendar.set(Calendar.HOUR_OF_DAY, _scheduleConfig[3]);
		callendar.set(Calendar.MINUTE, _scheduleConfig[4]);
		callendar.set(Calendar.SECOND, 0);
		setNextSiegeDate(callendar);
		updateDb();
	}
	
	/**
	 * Adds a clan to the list of attackers for the current siege.<br>
	 * This method updates the {@code ClanHallSiegeEngine} with the new attacker.
	 * @param clan The {@code Clan} that is joining the attack.
	 */
	public void addAttacker(Clan clan)
	{
		if (_siege != null)
		{
			final int clanId = clan.getId();
			_siege.getAttackers().put(clanId, new SiegeClan(clanId, SiegeClanType.ATTACKER));
		}
	}
	
	/**
	 * Removes a specific clan from the list of attackers.<br>
	 * This method checks if a siege engine is active before removing the {@code Clan}.
	 * @param clan The {@code Clan} to be removed from the attacker list.
	 */
	public void removeAttacker(Clan clan)
	{
		if (_siege != null)
		{
			_siege.getAttackers().remove(clan.getId());
		}
	}
	
	/**
	 * Checks if a specific clan is registered as an attacker.<br>
	 * This method verifies that the {@code Clan} is part of the current siege.
	 * @param clan The {@code Clan} to check.
	 * @return {@code true} if the clan is registered, {@code false} otherwise.
	 */
	public boolean isRegistered(Clan clan)
	{
		return (_siege != null) && _siege.checkIsAttacker(clan);
	}
	
	/**
	 * Retrieves the current status of the siege.
	 * @return the current {@code SiegeStatus} of this hall.
	 */
	public SiegeStatus getSiegeStatus()
	{
		return _status;
	}
	
	/**
	 * Checks if the hall is currently in the registration phase.<br>
	 * This method returns {@code true} if the current status is {@code REGISTERING}.
	 * @return {@code true} if registering, {@code false} otherwise.
	 */
	public boolean isRegistering()
	{
		return _status == SiegeStatus.REGISTERING;
	}
	
	/**
	 * Checks if the hall is currently in a siege state.<br>
	 * It returns {@code true} if the status is {@code RUNNING}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the siege is active, {@code false} otherwise.
	 */
	public boolean isInSiege()
	{
		return _status == SiegeStatus.RUNNING;
	}
	
	/**
	 * Checks if the hall is currently in the waiting state for a battle.<br>
	 * This occurs when registration is complete but the siege has not started yet.
	 * @return {@code true} if the status is {@code WAITING_BATTLE}, otherwise {@code false}.
	 */
	public boolean isWaitingBattle()
	{
		return _status == SiegeStatus.WAITING_BATTLE;
	}
	
	/**
	 * Updates the current siege state of the hall.<br>
	 * This method changes the {@code _status} field to the provided value.
	 * @param status The new {@code SiegeStatus} to apply.
	 */
	public void updateSiegeStatus(SiegeStatus status)
	{
		_status = status;
	}
	
	/**
	 * Retrieves the current {@code SiegeZone} associated with this hall.<br>
	 * This may return {@code null} if no zone is currently assigned.
	 * @return the {@code SiegeZone} object or {@code null}.
	 */
	public SiegeZone getSiegeZone()
	{
		return _siegeZone;
	}
	
	/**
	 * Sets the {@code SiegeZone} for this hall.<br>
	 * This updates the internal {@code _siegeZone} field.
	 * @param zone The {@code SiegeZone} to assign.
	 */
	public void setSiegeZone(SiegeZone zone)
	{
		_siegeZone = zone;
	}
	
	/**
	 * Updates the active state of the {@code SiegeZone}.<br>
	 * This method toggles whether the zone is currently enabled.
	 * @param active The new status to set for the zone.
	 */
	public void updateSiegeZone(boolean active)
	{
		_siegeZone.setActive(active);
	}
	
	/**
	 * Sends the current siege information to a specific player.<br>
	 * This method creates and sends a {@code SiegeInfo} packet.
	 * @param player The {@code Player} who will receive the information.
	 */
	public void showSiegeInfo(Player player)
	{
		player.sendPacket(new SiegeInfo(this, player));
	}
	
	/**
	 * Checks if the hall is a siegable type.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the hall can be besieged.
	 */
	@Override
	public boolean isSiegableHall()
	{
		return true;
	}
	
	/**
	 * Retrieves the specific zone associated with this hall.<br>
	 * This method casts the base zone to a {@code SiegableHallZone}.
	 * @return the {@code SiegableHallZone} for this instance.
	 */
	@Override
	public SiegableHallZone getZone()
	{
		return (SiegableHallZone) super.getZone();
	}
}
