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
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.config.ConquerableHallSiegeConfig;
import org.l2jmobius.gameserver.data.sql.ClanHallTable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.zone.type.ClanHallZone;
import org.l2jmobius.gameserver.mechanics.siege.Siege;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.ClanHallSiegeEngine;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic and lifecycle of Clan Hall sieges.<br>
 * It handles interactions between {@code Clan} entities and {@code SiegableHall} objects.<br>
 * This manager ensures that siege mechanics are correctly synchronized across the server.
 * @author BiggBoss, Mobius
 */
public class CHSiegeManager
{
	private static final Logger LOGGER = Logger.getLogger(CHSiegeManager.class.getName());
	private static final String SQL_LOAD_HALLS = "SELECT * FROM siegable_clanhall";
	
	private final Map<Integer, SiegableHall> _siegableHalls = new HashMap<>();
	
	/**
	 * Initializes the {@code CHSiegeManager} instance.<br>
	 * This constructor triggers the loading of clan halls from the database.
	 */
	protected CHSiegeManager()
	{
		loadClanHalls();
	}
	
	/**
	 * Loads all conquerable clan halls from the database.<br>
	 * Clears the existing {@code _siegableHalls} map before loading new data.<br>
	 * Populates the {@code ClanHallTable} with each loaded hall.
	 */
	private void loadClanHalls()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery(SQL_LOAD_HALLS))
		{
			_siegableHalls.clear();
			
			while (rs.next())
			{
				final int id = rs.getInt("clanHallId");
				final StatSet set = new StatSet();
				set.set("id", id);
				set.set("name", rs.getString("name"));
				set.set("ownerId", rs.getInt("ownerId"));
				set.set("desc", rs.getString("desc"));
				set.set("location", rs.getString("location"));
				set.set("nextSiege", rs.getLong("nextSiege"));
				set.set("siegeLength", rs.getLong("siegeLength"));
				set.set("scheduleConfig", rs.getString("schedule_config"));
				final SiegableHall hall = new SiegableHall(set);
				_siegableHalls.put(id, hall);
				ClanHallTable.getInstance().addClanHall(hall);
			}
			
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _siegableHalls.size() + " conquerable clan halls.");
		}
		catch (Exception e)
		{
			LOGGER.warning("CHSiegeManager: Could not load siegable clan halls!:" + e.getMessage());
		}
	}
	
	/**
	 * Retrieves all halls that can be conquered.<br>
	 * This method returns the internal collection of {@code SiegableHall} objects.
	 * @return A {@code Map} where the key is the hall ID and the value is the {@code SiegableHall} object.
	 */
	public Map<Integer, SiegableHall> getConquerableHalls()
	{
		return _siegableHalls;
	}
	
	/**
	 * Retrieves a {@code SiegableHall} based on the provided ID.<br>
	 * This method looks up the hall in the internal map.<br>
	 * It returns {@code null} if no hall is found.
	 * @param clanHall The unique identifier of the clan hall.
	 * @return The corresponding {@code SiegableHall} object or {@code null}.
	 */
	public SiegableHall getSiegableHall(int clanHall)
	{
		return _siegableHalls.get(clanHall);
	}
	
	/**
	 * Finds the {@code SiegableHall} closest to a specific {@code Creature}.<br>
	 * It searches within a default distance of 10000 units.
	 * @param creature The {@code Creature} used to determine the search location.
	 * @return The nearest {@code SiegableHall} or {@code null} if none are found.
	 */
	public SiegableHall getNearbyClanHall(Creature creature)
	{
		return getNearbyClanHall(creature.getX(), creature.getY(), 10000);
	}
	
	/**
	 * Finds a {@code SiegableHall} near the specified coordinates.<br>
	 * It checks all registered halls to see if they are within the given range.<br>
	 * Returns the first hall found that matches the criteria.
	 * @param x The x-coordinate of the search center.
	 * @param y The y-coordinate of the search center.
	 * @param maxDist The maximum distance to search from the coordinates.
	 * @return The {@code SiegableHall} object if found, or {@code null} if no hall is nearby.
	 */
	public SiegableHall getNearbyClanHall(int x, int y, int maxDist)
	{
		ClanHallZone zone = null;
		for (Entry<Integer, SiegableHall> ch : _siegableHalls.entrySet())
		{
			zone = ch.getValue().getZone();
			if ((zone != null) && (zone.getDistanceToZone(x, y) < maxDist))
			{
				return ch.getValue();
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code ClanHallSiegeEngine} for a creature.<br>
	 * It finds the nearest {@code SiegableHall} to the provided {@code Creature}.<br>
	 * If no hall is found, it returns {@code null}.
	 * @param creature The {@code Creature} used to locate the nearby siege.
	 * @return The {@code ClanHallSiegeEngine} associated with the hall, or {@code null}.
	 */
	public ClanHallSiegeEngine getSiege(Creature creature)
	{
		final SiegableHall hall = getNearbyClanHall(creature);
		return hall == null ? null : hall.getSiege();
	}
	
	/**
	 * Registers a {@code Clan} to participate in the siege of a specific {@code SiegableHall}.<br>
	 * This method validates the clan level, registration status, and ownership rules.<br>
	 * It sends feedback messages to the {@code Player} if any requirements are not met.<br>
	 * If all conditions are valid, the clan is added to the attacker list of the hall.
	 * @param clan The {@code Clan} attempting to register for the siege.
	 * @param hall The {@code SiegableHall} that is being contested.
	 * @param player The {@code Player} who initiated the registration request.
	 */
	public void registerClan(Clan clan, SiegableHall hall, Player player)
	{
		if (clan.getLevel() < ConquerableHallSiegeConfig.CHS_CLAN_MINLEVEL)
		{
			player.sendMessage("Only clans of level " + ConquerableHallSiegeConfig.CHS_CLAN_MINLEVEL + " or higher may register for a castle siege");
		}
		else if (hall.isWaitingBattle())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.THE_DEADLINE_TO_REGISTER_FOR_THE_SIEGE_OF_S1_HAS_PASSED);
			sm.addString(hall.getName());
			player.sendPacket(sm);
		}
		else if (hall.isInSiege())
		{
			player.sendPacket(SystemMessageId.THIS_IS_NOT_THE_TIME_FOR_SIEGE_REGISTRATION_AND_SO_REGISTRATION_AND_CANCELLATION_CANNOT_BE_DONE);
		}
		else if (hall.getOwnerId() == clan.getId())
		{
			player.sendPacket(SystemMessageId.THE_CLAN_THAT_OWNS_THE_CASTLE_IS_AUTOMATICALLY_REGISTERED_ON_THE_DEFENDING_SIDE);
		}
		else if ((clan.getCastleId() != 0) || (clan.getHideoutId() != 0))
		{
			player.sendPacket(SystemMessageId.A_CLAN_THAT_OWNS_A_CASTLE_CANNOT_PARTICIPATE_IN_ANOTHER_SIEGE);
		}
		else if (hall.getSiege().checkIsAttacker(clan))
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_ALREADY_REQUESTED_A_SIEGE_BATTLE);
		}
		else if (isClanBusy(clan, hall))
		{
			player.sendPacket(SystemMessageId.YOUR_APPLICATION_HAS_BEEN_DENIED_BECAUSE_YOU_HAVE_ALREADY_SUBMITTED_A_REQUEST_FOR_ANOTHER_SIEGE_BATTLE);
		}
		else if (hall.getSiege().getAttackers().size() >= ConquerableHallSiegeConfig.CHS_MAX_ATTACKERS)
		{
			player.sendPacket(SystemMessageId.NO_MORE_REGISTRATIONS_MAY_BE_ACCEPTED_FOR_THE_ATTACKER_SIDE);
		}
		else
		{
			hall.addAttacker(clan);
		}
	}
	
	/**
	 * Removes a {@code Clan} from the registration of a specific {@code SiegableHall}.<br>
	 * This method checks if the hall is currently accepting registrations.<br>
	 * If it is, the clan is removed from the list of attackers.
	 * @param clan The {@code Clan} to be unregistered.
	 * @param hall The {@code SiegableHall} associated with the registration.
	 */
	public void unRegisterClan(Clan clan, SiegableHall hall)
	{
		if (!hall.isRegistering())
		{
			return;
		}
		
		hall.removeAttacker(clan);
	}
	
	/**
	 * Checks if a clan already takes part in another clan hall battle, or in a castle siege on the same day as the given hall.
	 * @param clan the clan to check
	 * @param hall the hall the clan wants to fight for
	 * @return {@code true} if the clan is busy elsewhere
	 */
	public boolean isClanBusy(Clan clan, SiegableHall hall)
	{
		for (SiegableHall other : _siegableHalls.values())
		{
			if ((other != hall) && (other.getSiege() != null) && other.getSiege().checkIsAttacker(clan))
			{
				return true;
			}
		}
		
		final int day = hall.getSiegeDate().get(Calendar.DAY_OF_WEEK);
		for (Siege siege : SiegeManager.getInstance().getSieges())
		{
			if ((siege.getSiegeDate().get(Calendar.DAY_OF_WEEK) == day) && (siege.checkIsAttacker(clan) || siege.checkIsDefender(clan) || siege.checkIsDefenderWaiting(clan)))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if a specific clan is currently participating in any siege.<br>
	 * It iterates through all active halls to see if the clan is an attacker.
	 * @param clan The {@code Clan} object to check.
	 * @return {@code true} if the clan is attacking, {@code false} otherwise.
	 */
	public boolean isClanParticipating(Clan clan)
	{
		for (SiegableHall hall : _siegableHalls.values())
		{
			if ((hall.getSiege() != null) && hall.getSiege().checkIsAttacker(clan))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * This method is called when the server shuts down.<br>
	 * It saves the current attackers for all active sieges.<br>
	 * It iterates through every {@code SiegableHall} in the manager.
	 */
	public void onServerShutDown()
	{
		for (SiegableHall hall : _siegableHalls.values())
		{
			if (hall.getSiege() == null)
			{
				continue;
			}
			
			hall.getSiege().saveAttackers();
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code CHSiegeManager}.<br>
	 * This provides a global access point for siege management.
	 * @return The active {@code CHSiegeManager} instance.
	 */
	public static CHSiegeManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final CHSiegeManager INSTANCE = new CHSiegeManager();
	}
}
