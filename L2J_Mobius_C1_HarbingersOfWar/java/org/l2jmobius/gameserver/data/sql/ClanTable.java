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
package org.l2jmobius.gameserver.data.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.communitybbs.Manager.ForumsBBSManager;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.clan.ClanPrivileges;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.residences.ClanHallAuction;
import org.l2jmobius.gameserver.managers.CHSiegeManager;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.ClanHallAuctionManager;
import org.l2jmobius.gameserver.managers.IdManager;
import org.l2jmobius.gameserver.managers.SiegeManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanCreate;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanDestroy;
import org.l2jmobius.gameserver.mechanics.events.holders.clan.OnClanWarFinish;
import org.l2jmobius.gameserver.mechanics.events.holders.clan.OnClanWarStart;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Siege;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListAll;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class handles the loading and management of all clan-related data from the database.<br>
 * It provides access to persistent information for clans, members, and associated structures.
 */
public class ClanTable
{
	private static final Logger LOGGER = Logger.getLogger(ClanTable.class.getName());
	
	/** Clan wars may run against at most this many clans at once. */
	public static final int MAX_CLAN_WARS = 10;
	
	/** Alliance wars may run against at most this many alliances at once. */
	public static final int MAX_ALLY_WARS = 5;
	
	private final Map<Integer, Clan> _clans = new ConcurrentHashMap<>();
	private final Map<Integer, Set<Integer>> _allyWars = new ConcurrentHashMap<>();
	private final Map<String, Clan> _clansByName = new ConcurrentHashMap<>();
	
	/**
	 * Initializes the {@code ClanTable} by loading data from the database.<br>
	 * It populates the clan list and sets up background tasks for rank updates.<br>
	 * This constructor also initializes community board data if enabled in configuration.
	 */
	protected ClanTable()
	{
		// Forums has to be loaded before clan data, because of last forum id used should have also memo included.
		if (GeneralConfig.ENABLE_COMMUNITY_BOARD)
		{
			ForumsBBSManager.getInstance().initRoot();
		}
		
		// Get all clan ids.
		final List<Integer> cids = new ArrayList<>();
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT clan_id FROM clan_data"))
		{
			while (rs.next())
			{
				cids.add(rs.getInt("clan_id"));
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring ClanTable.", e);
		}
		
		// Create clans.
		for (int cid : cids)
		{
			final Clan clan = new Clan(cid);
			_clans.put(cid, clan);
			
			final String name = clan.getName();
			if (name != null)
			{
				_clansByName.putIfAbsent(name.toLowerCase(), clan);
			}
			
			if (clan.getDissolvingExpiryTime() != 0)
			{
				scheduleRemoveClan(clan.getId());
			}
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Restored " + cids.size() + " clans from the database.");
		allianceCheck();
		restoreClanWars();
		restoreAllyWars();
		
		ThreadPool.scheduleAtFixedRate(this::updateClanRanks, 1000, 1200000); // 20 minutes.
	}
	
	/**
	 * Retrieves all clans currently stored in the system.
	 * @return a {@code Collection} of {@code Clan} objects.
	 */
	public Collection<Clan> getClans()
	{
		return _clans.values();
	}
	
	/**
	 * Retrieves the total number of clans currently in the system.<br>
	 * This method returns the size of the internal clan collection.
	 * @return The total count of clans as an {@code int}.
	 */
	public int getClanCount()
	{
		return _clans.size();
	}
	
	/**
	 * Retrieves a {@code Clan} object based on its unique identifier.<br>
	 * This method looks up the clan in the internal data map.
	 * @param clanId The unique ID of the clan to retrieve.
	 * @return The {@code Clan} associated with the provided ID, or {@code null} if not found.
	 */
	public Clan getClan(int clanId)
	{
		return _clans.get(clanId);
	}
	
	/**
	 * Retrieves a {@code Clan} object based on its name.<br>
	 * The search is case-insensitive.
	 * @param clanName The name of the clan to find.
	 * @return The matching {@code Clan} object, or {@code null} if not found.
	 */
	public Clan getClanByName(String clanName)
	{
		if (clanName == null)
		{
			return null;
		}
		
		return _clansByName.get(clanName.toLowerCase());
	}
	
	/**
	 * Creates a new {@code Clan} for the specified player.<br>
	 * This method validates the player level, existing membership, and name requirements.<br>
	 * It also checks if the clan name is unique before saving to the database.
	 * @param player The {@code Player} attempting to create the clan.
	 * @param clanName The desired name for the new clan.
	 * @return The created {@code Clan} object, or {@code null} if creation fails.
	 */
	public Clan createClan(Player player, String clanName)
	{
		if (player == null)
		{
			return null;
		}
		
		if (10 > player.getLevel())
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_QUALIFIED_TO_CREATE_A_CLAN);
			return null;
		}
		
		if (0 != player.getClanId())
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_FAILED_TO_CREATE_A_CLAN);
			return null;
		}
		
		if (System.currentTimeMillis() < player.getClanCreateExpiryTime())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_CREATE_A_NEW_CLAN_WITHIN_10_DAYS_OF_DISPERSION);
			return null;
		}
		
		final int clanNameLength = clanName.length();
		if (!StringUtil.isAlphaNumeric(clanName) || (2 > clanNameLength))
		{
			player.sendPacket(SystemMessageId.CLAN_NAME_IS_INCORRECT);
			return null;
		}
		
		if (16 < clanNameLength)
		{
			player.sendPacket(SystemMessageId.CLAN_NAME_S_LENGTH_IS_INCORRECT);
			return null;
		}
		
		final Clan clan = new Clan(IdManager.getInstance().getNextId(), clanName);
		if (_clansByName.putIfAbsent(clanName.toLowerCase(), clan) != null)
		{
			// Clan name is already taken (atomic check + claim).
			IdManager.getInstance().releaseId(clan.getId());
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_ALREADY_EXISTS);
			sm.addString(clanName);
			player.sendPacket(sm);
			return null;
		}
		
		final ClanMember leader = new ClanMember(clan, player);
		clan.setLeader(leader);
		leader.setPlayer(player);
		clan.store();
		player.setClan(clan);
		player.setPledgeClass(ClanMember.calculatePledgeClass(player));
		
		final ClanPrivileges privileges = new ClanPrivileges();
		privileges.enableAll();
		player.setClanPrivileges(privileges);
		
		_clans.put(clan.getId(), clan);
		
		// Should be update packet only.
		player.sendPacket(new PledgeShowInfoUpdate(clan));
		player.sendPacket(new PledgeShowMemberListAll(clan, player));
		player.updateUserInfo();
		player.sendPacket(new PledgeShowMemberListUpdate(player));
		player.sendPacket(SystemMessageId.CLAN_HAS_BEEN_CREATED);
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_CREATE))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanCreate(player, clan));
		}
		
		return clan;
	}
	
	/**
	 * Removes a clan from the game and deletes its data.<br>
	 * This method handles all cleanup tasks including members, items, and database records.<br>
	 * It also notifies online members of the dispersal.
	 * @param clanId The unique identifier of the clan to be destroyed.
	 */
	public synchronized void destroyClan(int clanId)
	{
		final Clan clan = getClan(clanId);
		if (clan == null)
		{
			return;
		}
		
		clan.broadcastToOnlineMembers(new SystemMessage(SystemMessageId.CLAN_HAS_DISPERSED));
		
		// The wars are deleted from the database below; forget them in memory as well.
		for (Clan other : getClans())
		{
			other.deleteEnemyClan(clan);
			other.deleteAttackerClan(clan);
		}
		final int castleId = clan.getCastleId();
		if (castleId == 0)
		{
			for (Siege siege : SiegeManager.getInstance().getSieges())
			{
				siege.removeSiegeClan(clan);
			}
		}
		else
		{
			// A disbanded clan must not keep its castle (removeOwner also clears circlets and residential skills).
			final Castle castle = CastleManager.getInstance().getCastleById(castleId);
			if ((castle != null) && (castle.getOwnerId() == clanId))
			{
				castle.removeOwner(clan);
			}
		}
		
		final int hallId = clan.getHideoutId();
		if (hallId == 0)
		{
			for (SiegableHall hall : CHSiegeManager.getInstance().getConquerableHalls().values())
			{
				hall.removeAttacker(clan);
			}
		}
		
		final ClanHallAuction auction = ClanHallAuctionManager.getInstance().getAuction(clan.getAuctionBiddedAt());
		if (auction != null)
		{
			auction.cancelBid(clan.getId());
		}
		
		final ClanMember leaderMember = clan.getLeader();
		clan.getWarehouse().destroyAllItems(ItemProcessType.DESTROY, leaderMember == null ? null : leaderMember.getPlayer(), null);
		
		for (ClanMember member : clan.getMembers())
		{
			clan.removeClanMember(member.getObjectId(), 0);
		}
		
		_clans.remove(clanId);
		final String name = clan.getName();
		if (name != null)
		{
			_clansByName.remove(name.toLowerCase(), clan);
		}
		
		IdManager.getInstance().releaseId(clanId);
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM clan_data WHERE clan_id=?"))
			{
				ps.setInt(1, clanId);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM clan_privs WHERE clan_id=?"))
			{
				ps.setInt(1, clanId);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM clan_wars WHERE clan1=? OR clan2=?"))
			{
				ps.setInt(1, clanId);
				ps.setInt(2, clanId);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM ally_wars WHERE ally1=? OR ally2=?"))
			{
				ps.setInt(1, clanId);
				ps.setInt(2, clanId);
				ps.execute();
			}
			
			removeAllyWars(clanId);
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM clan_notices WHERE clan_id=?"))
			{
				ps.setInt(1, clanId);
				ps.execute();
			}
			
			if (castleId != 0)
			{
				try (PreparedStatement ps = con.prepareStatement("UPDATE castle SET taxPercent = 0 WHERE id = ?"))
				{
					ps.setInt(1, castleId);
					ps.execute();
				}
			}
			
			if (hallId != 0)
			{
				final SiegableHall hall = CHSiegeManager.getInstance().getSiegableHall(hallId);
				if ((hall != null) && (hall.getOwnerId() == clanId))
				{
					hall.free();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error removing clan from DB.", e);
		}
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_DESTROY))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanDestroy(leaderMember, clan));
		}
	}
	
	/**
	 * Schedules the removal of a clan after a specific delay.<br>
	 * This method checks if the clan exists and calculates the remaining time until it should be destroyed.<br>
	 * It uses a {@code ThreadPool} to execute the {@code destroyClan} action automatically.
	 * @param clanId The unique identifier of the clan to be removed.
	 */
	public void scheduleRemoveClan(int clanId)
	{
		final Clan clan = getClan(clanId);
		if (clan == null)
		{
			return;
		}
		
		final long delay = Math.max(clan.getDissolvingExpiryTime() - System.currentTimeMillis(), 300000);
		ThreadPool.schedule(() ->
		{
			final Clan c = getClan(clanId);
			if ((c != null) && (c.getDissolvingExpiryTime() != 0))
			{
				destroyClan(clanId);
			}
		}, delay);
	}
	
	/**
	 * Checks if any clan has a specific ally name assigned.<br>
	 * This method iterates through all clans to find a match.
	 * @param allyName The name of the ally to search for.
	 * @return {@code true} if a matching ally name is found, otherwise {@code false}.
	 */
	public boolean isAllyExists(String allyName)
	{
		for (Clan clan : _clans.values())
		{
			final String clanAllyName = clan.getAllyName();
			if ((clanAllyName != null) && clanAllyName.equalsIgnoreCase(allyName))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * This method initiates a war between two clans.<br>
	 * It updates the clan statuses and notifies all online members.<br>
	 * The war data is saved to the database with default peace values.
	 * @param clanId1 The unique identifier for the first clan.
	 * @param clanId2 The unique identifier for the second clan.
	 */
	public void storeClanWars(int clanId1, int clanId2)
	{
		final Clan clan1 = getClan(clanId1);
		final Clan clan2 = getClan(clanId2);
		
		if (EventDispatcher.getInstance().hasListener(EventType.ON_CLAN_WAR_START))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnClanWarStart(clan1, clan2));
		}
		
		// Accepted clan wars are mutual.
		clan1.setEnemyClan(clan2);
		clan1.setAttackerClan(clan2);
		clan2.setEnemyClan(clan1);
		clan2.setAttackerClan(clan1);
		clan1.broadcastClanStatus();
		clan2.broadcastClanStatus();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO clan_wars (clan1, clan2, wantspeace1, wantspeace2) VALUES(?,?,?,?)"))
		{
			ps.setInt(1, clanId1);
			ps.setInt(2, clanId2);
			ps.setInt(3, 0);
			ps.setInt(4, 0);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error storing clan wars data.", e);
		}
		
		final SystemMessage attackerMessage = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_HAS_BEGUN);
		attackerMessage.addString(clan2.getName());
		clan1.broadcastToOnlineMembers(attackerMessage);
		
		final SystemMessage defenderMessage = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_HAS_BEGUN);
		defenderMessage.addString(clan1.getName());
		clan2.broadcastToOnlineMembers(defenderMessage);
	}
	
	/**
	 * Removes the war record between two specific clans.<br>
	 * This method updates both {@code Clan} objects and deletes the entry from the database.<br>
	 * It also triggers a broadcast to notify players of the status change.
	 * @param clanId1 The unique identifier for the first clan.
	 * @param clanId2 The unique identifier for the second clan.
	 */
	public void deleteClanWars(int clanId1, int clanId2)
	{
		final Clan clan1 = getClan(clanId1);
		final Clan clan2 = getClan(clanId2);
		
		if ((clan1 != null) && (clan2 != null))
		{
			if (EventDispatcher.getInstance().hasListener(EventType.ON_CLAN_WAR_FINISH))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnClanWarFinish(clan1, clan2));
			}
			
			clan1.deleteEnemyClan(clan2);
			clan1.deleteAttackerClan(clan2);
			clan2.deleteEnemyClan(clan1);
			clan2.deleteAttackerClan(clan1);
			clan1.broadcastClanStatus();
			clan2.broadcastClanStatus();
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM clan_wars WHERE (clan1=? AND clan2=?) OR (clan2=? AND clan1=?)"))
		{
			ps.setInt(1, clanId1);
			ps.setInt(2, clanId2);
			ps.setInt(3, clanId1);
			ps.setInt(4, clanId2);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error removing clan wars data.", e);
		}
		
		if ((clan1 != null) && (clan2 != null))
		{
			final SystemMessage clan1Message = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_HAS_ENDED);
			clan1Message.addString(clan2.getName());
			clan1.broadcastToOnlineMembers(clan1Message);
			
			final SystemMessage clan2Message = new SystemMessage(SystemMessageId.WAR_WITH_THE_S1_CLAN_HAS_ENDED);
			clan2Message.addString(clan1.getName());
			clan2.broadcastToOnlineMembers(clan2Message);
		}
	}
	
	/**
	 * Checks if {@code clan1} should surrender to {@code clan2}.<br>
	 * This happens if all members of {@code clan1} except one want peace.<br>
	 * If the condition is met, it removes both clans as enemies and deletes their war status.
	 * @param clan1 The clan that may perform the surrender.
	 * @param clan2 The clan that will receive the surrender.
	 */
	public void checkSurrender(Clan clan1, Clan clan2)
	{
		int count = 0;
		for (ClanMember member : clan1.getMembers())
		{
			if ((member != null) && (member.getPlayer().getWantsPeace() == 1))
			{
				count++;
			}
		}
		
		if (count == (clan1.getMembers().size() - 1))
		{
			clan1.deleteEnemyClan(clan2);
			clan2.deleteEnemyClan(clan1);
			deleteClanWars(clan1.getId(), clan2.getId());
		}
	}
	
	/**
	 * Loads all historical clan war records from the database.<br>
	 * It populates the {@code ClanWar} objects for each clan.<br>
	 * This method ensures that previous war data is available in memory.
	 */
	private void restoreClanWars()
	{
		Clan clan1;
		Clan clan2;
		try (Connection con = DatabaseFactory.getConnection();
			Statement statement = con.createStatement();
			ResultSet rset = statement.executeQuery("SELECT clan1, clan2 FROM clan_wars"))
		{
			while (rset.next())
			{
				final int id = rset.getInt("clan1");
				final int id2 = rset.getInt("clan2");
				clan1 = getClan(id);
				clan2 = getClan(id2);
				if ((clan1 != null) && (clan2 != null))
				{
					clan1.setEnemyClan(id2);
					clan1.setAttackerClan(id2);
					clan2.setEnemyClan(id);
					clan2.setAttackerClan(id);
				}
				else
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": restorewars one of clans is null clan1:" + clan1 + " clan2:" + clan2);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error restoring clan wars data.", e);
		}
	}
	
	/**
	 * Loads the alliance wars from the database. Both alliances of a war are at war with each other.
	 */
	private void restoreAllyWars()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement statement = con.createStatement();
			ResultSet rset = statement.executeQuery("SELECT ally1, ally2 FROM ally_wars"))
		{
			while (rset.next())
			{
				final int allyId1 = rset.getInt("ally1");
				final int allyId2 = rset.getInt("ally2");
				addAllyWar(allyId1, allyId2);
				addAllyWar(allyId2, allyId1);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error restoring alliance wars data.", e);
		}
	}
	
	/**
	 * Records that one alliance is at war with another, in memory only.
	 * @param allyId the alliance id
	 * @param enemyAllyId the enemy alliance id
	 */
	private void addAllyWar(int allyId, int enemyAllyId)
	{
		Set<Integer> enemies = _allyWars.get(allyId);
		if (enemies == null)
		{
			enemies = ConcurrentHashMap.newKeySet();
			_allyWars.put(allyId, enemies);
		}
		
		enemies.add(enemyAllyId);
	}
	
	/**
	 * Forgets every alliance war of an alliance, in memory only.
	 * @param allyId the alliance id
	 */
	private void removeAllyWars(int allyId)
	{
		final Set<Integer> enemies = _allyWars.remove(allyId);
		if (enemies == null)
		{
			return;
		}
		
		for (int enemyAllyId : enemies)
		{
			final Set<Integer> enemyWars = _allyWars.get(enemyAllyId);
			if (enemyWars != null)
			{
				enemyWars.remove(allyId);
			}
		}
	}
	
	/**
	 * @param allyId1 an alliance id
	 * @param allyId2 another alliance id
	 * @return {@code true} if both alliances are at war with each other
	 */
	public boolean isAtAllyWar(int allyId1, int allyId2)
	{
		final Set<Integer> enemies = _allyWars.get(allyId1);
		return (enemies != null) && enemies.contains(allyId2);
	}
	
	/**
	 * @param allyId the alliance id
	 * @return the number of alliances this alliance is at war with
	 */
	public int getAllyWarCount(int allyId)
	{
		final Set<Integer> enemies = _allyWars.get(allyId);
		return enemies == null ? 0 : enemies.size();
	}
	
	/**
	 * Starts an alliance war between two alliances and stores it.
	 * @param allyId1 the attacking alliance id
	 * @param allyId2 the defending alliance id
	 */
	public void storeAllyWar(int allyId1, int allyId2)
	{
		addAllyWar(allyId1, allyId2);
		addAllyWar(allyId2, allyId1);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO ally_wars (ally1, ally2) VALUES (?,?)"))
		{
			ps.setInt(1, allyId1);
			ps.setInt(2, allyId2);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error storing alliance war data.", e);
		}
	}
	
	/**
	 * Ends the alliance war between two alliances.
	 * @param allyId1 an alliance id
	 * @param allyId2 the other alliance id
	 */
	public void deleteAllyWar(int allyId1, int allyId2)
	{
		final Set<Integer> enemies1 = _allyWars.get(allyId1);
		if (enemies1 != null)
		{
			enemies1.remove(allyId2);
		}
		
		final Set<Integer> enemies2 = _allyWars.get(allyId2);
		if (enemies2 != null)
		{
			enemies2.remove(allyId1);
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM ally_wars WHERE (ally1=? AND ally2=?) OR (ally1=? AND ally2=?)"))
		{
			ps.setInt(1, allyId1);
			ps.setInt(2, allyId2);
			ps.setInt(3, allyId2);
			ps.setInt(4, allyId1);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error removing alliance war data.", e);
		}
	}
	
	/**
	 * Ends every alliance war of a dissolving alliance and refreshes the war marks of its former enemies.
	 * @param allyId the alliance id
	 */
	public void deleteAllyWars(int allyId)
	{
		final Set<Integer> enemies = _allyWars.get(allyId);
		if (enemies == null)
		{
			return;
		}
		
		final List<Integer> formerEnemies = new ArrayList<>(enemies);
		removeAllyWars(allyId);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM ally_wars WHERE ally1=? OR ally2=?"))
		{
			ps.setInt(1, allyId);
			ps.setInt(2, allyId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error removing alliance wars data.", e);
		}
		
		for (int enemyAllyId : formerEnemies)
		{
			refreshAllyMembers(enemyAllyId);
		}
	}
	
	/**
	 * @param allyName the alliance name
	 * @return the leader clan of the alliance with that name, or {@code null}
	 */
	public Clan getAllyLeaderClan(String allyName)
	{
		for (Clan clan : _clans.values())
		{
			if ((clan.getAllyId() == clan.getId()) && allyName.equalsIgnoreCase(clan.getAllyName()))
			{
				return clan;
			}
		}
		
		return null;
	}
	
	/**
	 * Resends the character info of every online member of an alliance, so war marks appear or disappear.
	 * @param allyId the alliance id
	 */
	public void refreshAllyMembers(int allyId)
	{
		for (Clan clan : getClanAllies(allyId))
		{
			for (Player member : clan.getOnlineMembers(0))
			{
				member.broadcastUserInfo();
			}
		}
	}
	
	/**
	 * Validates that every clan has a valid alliance association.<br>
	 * It checks if the ally ID belongs to an existing clan in the system.<br>
	 * If the ally does not exist, it resets the clan's alliance data and updates the database.
	 */
	private void allianceCheck()
	{
		for (Clan clan : _clans.values())
		{
			final int allyId = clan.getAllyId();
			if ((allyId != 0) && (clan.getId() != allyId) && !_clans.containsKey(allyId))
			{
				clan.setAllyId(0);
				clan.setAllyName(null);
				clan.changeAllyCrest(0, true);
				clan.updateClanInDB();
				LOGGER.info(getClass().getSimpleName() + ": Removed alliance from clan: " + clan);
			}
		}
	}
	
	/**
	 * Retrieves a list of all clans belonging to a specific alliance.<br>
	 * This method filters the existing clans based on the provided {@code allianceId}.<br>
	 * If the {@code allianceId} is 0, it returns an empty list.
	 * @param allianceId The unique identifier for the alliance.
	 * @return A {@code List} of {@code Clan} objects that are part of the specified alliance.
	 */
	public List<Clan> getClanAllies(int allianceId)
	{
		final List<Clan> clanAllies = new ArrayList<>();
		if (allianceId != 0)
		{
			for (Clan clan : _clans.values())
			{
				if ((clan != null) && (clan.getAllyId() == allianceId))
				{
					clanAllies.add(clan);
				}
			}
		}
		
		return clanAllies;
	}
	
	/**
	 * Shuts down the current database operations.<br>
	 * This method saves all active {@code Clan} data to the database.<br>
	 * It ensures that clan variables and war records are persisted.
	 */
	public void shutdown()
	{
		for (Clan clan : _clans.values())
		{
			clan.updateClanInDB();
		}
	}
	
	/**
	 * Updates the rank of every {@code Clan} in the system.<br>
	 * Clans with a level lower than {@code 3} are assigned a rank of {@code 0}.<br>
	 * Other clans are ranked based on their level.<br>
	 * Tied clans share the same rank based on their position in the sorted list.
	 */
	private void updateClanRanks()
	{
		// O(n log n) bulk rank pass; preserves tie semantics of getClanRank
		// (this legacy version compares only by clan level; tied clans share the lowest position).
		final List<Clan> qualified = new ArrayList<>(_clans.size());
		for (Clan clan : _clans.values())
		{
			if (clan.getLevel() < 3)
			{
				clan.setRank(0);
			}
			else
			{
				qualified.add(clan);
			}
		}
		
		qualified.sort((a, b) -> b.getLevel() - a.getLevel());
		
		int i = 0;
		final int n = qualified.size();
		while (i < n)
		{
			final int groupLevel = qualified.get(i).getLevel();
			int j = i + 1;
			while ((j < n) && (qualified.get(j).getLevel() == groupLevel))
			{
				j++;
			}
			
			// Legacy strict-less semantics: tied clans share the lowest rank in the group (= i + 1).
			final int rank = i + 1;
			for (int k = i; k < j; k++)
			{
				qualified.get(k).setRank(rank);
			}
			
			i = j;
		}
	}
	
	/**
	 * Retrieves the numerical rank of a specific {@code Clan}.<br>
	 * The rank is determined by comparing levels and reputation scores.<br>
	 * Clans with a level lower than 3 are assigned a rank of 0.
	 * @param clan The {@code Clan} object to check.
	 * @return The calculated rank as an {@code int}.
	 */
	public int getClanRank(Clan clan)
	{
		if (clan.getLevel() < 3)
		{
			return 0;
		}
		
		final int clanLevel = clan.getLevel();
		int rank = 1;
		for (Clan c : _clans.values())
		{
			if ((clan != c) && (clanLevel < c.getLevel()))
			{
				rank++;
			}
		}
		
		return rank;
	}
	
	/**
	 * Provides the singleton instance of the {@code ClanTable} class.<br>
	 * Use this method to access the global clan data manager.
	 * @return The singleton instance of {@code ClanTable}.
	 */
	public static ClanTable getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final ClanTable INSTANCE = new ClanTable();
	}
}
