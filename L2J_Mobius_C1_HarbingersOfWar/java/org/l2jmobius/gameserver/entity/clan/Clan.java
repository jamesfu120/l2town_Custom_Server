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
package org.l2jmobius.gameserver.entity.clan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.communitybbs.BB.Forum;
import org.l2jmobius.gameserver.communitybbs.Manager.ForumsBBSManager;
import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.sql.CrestTable;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.BlockList;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.ClanWarehouse;
import org.l2jmobius.gameserver.entity.itemcontainer.ItemContainer;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.SiegeManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanJoin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanLeaderChange;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanLeft;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.clan.OnPlayerClanLvlUp;
import org.l2jmobius.gameserver.mechanics.siege.Siege;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.CreatureSay;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListAll;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListDeleteAll;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdate;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a clan entity within the game world.<br>
 * This class manages clan-related data, members, and shared mechanics such as warehouses and skills.<br>
 * It handles all logic for clan progression, leadership, and interactions between players.
 * @author Mobius
 */
public class Clan
{
	private static final Logger LOGGER = Logger.getLogger(Clan.class.getName());
	
	// Community board forums of the clan.
	public static final String ANNOUNCEMENT_BOARD = "Announcement";
	public static final String FREE_BOARD = "Free Board";
	
	// SQL queries
	private static final String INSERT_CLAN_DATA = "INSERT INTO clan_data (clan_id,clan_name,clan_level,hasCastle,blood_alliance_count,blood_oath_count,ally_id,ally_name,leader_id,crest_id,crest_large_id,ally_crest_id,new_leader_id) values (?,?,?,?,?,?,?,?,?,?,?,?,?)";
	private static final String SELECT_CLAN_DATA = "SELECT * FROM clan_data where clan_id=?";
	
	// Ally Penalty Types
	/** Clan leaved ally */
	public static final int PENALTY_TYPE_CLAN_LEAVED = 1;
	/** Clan was dismissed from ally */
	public static final int PENALTY_TYPE_CLAN_DISMISSED = 2;
	/** Leader clan dismiss clan from ally */
	public static final int PENALTY_TYPE_DISMISS_CLAN = 3;
	/** Leader clan dissolve ally */
	public static final int PENALTY_TYPE_DISSOLVE_ALLY = 4;
	
	private String _name;
	private int _clanId;
	private ClanMember _leader;
	private final Map<Integer, ClanMember> _members = new ConcurrentHashMap<>();
	
	private String _allyName;
	private int _allyId = 0;
	private int _level;
	private int _castleId;
	private int _hideoutId;
	private int _hiredGuards;
	private int _crestId;
	private int _crestLargeId;
	private int _allyCrestId;
	private int _auctionBiddedAt = 0;
	private long _allyPenaltyExpiryTime;
	private int _allyPenaltyType;
	private long _charPenaltyExpiryTime;
	private long _dissolvingExpiryTime;
	private int _bloodAllianceCount;
	private int _bloodOathCount;
	
	private final ItemContainer _warehouse = new ClanWarehouse(this);
	private final Set<Integer> _atWarWith = ConcurrentHashMap.newKeySet();
	private final Set<Integer> _atWarAttackers = ConcurrentHashMap.newKeySet();
	
	private Forum _forum;
	
	private final Map<Integer, RankPrivs> _privs = new ConcurrentHashMap<>();
	private int _rank = 0;
	
	private String _notice;
	private boolean _noticeEnabled = false;
	private static final int MAX_NOTICE_LENGTH = 8192;
	private int _newLeaderId;
	
	private final AtomicInteger _siegeKills = new AtomicInteger();
	private final AtomicInteger _siegeDeaths = new AtomicInteger();
	
	/**
	 * Creates a new {@code Clan} instance using the provided unique identifier.<br>
	 * This constructor initializes the clan's privileges and restores its data from the database.<br>
	 * It also sets up initial reward bonuses for online members and hunting monsters.
	 * @param clanId The unique identification number of the clan.
	 */
	public Clan(int clanId)
	{
		_clanId = clanId;
		initializePrivs();
		restore();
		_warehouse.restore();
	}
	
	/**
	 * Creates a new {@code Clan} instance with a specific ID and name.<br>
	 * This constructor also initializes the clan privileges.
	 * @param clanId The unique identifier for the clan.
	 * @param clanName The display name of the clan.
	 */
	public Clan(int clanId, String clanName)
	{
		_clanId = clanId;
		_name = clanName;
		initializePrivs();
	}
	
	/**
	 * Retrieves the unique identifier for this clan.
	 * @return the {@code int} ID of the clan.
	 */
	public int getId()
	{
		return _clanId;
	}
	
	/**
	 * Sets the unique identifier for this clan.<br>
	 * This updates the internal {@code _clanId} field.
	 * @param clanId The new unique ID to assign to the clan.
	 */
	public void setClanId(int clanId)
	{
		_clanId = clanId;
	}
	
	/**
	 * Retrieves the unique identifier of the clan leader.<br>
	 * Returns {@code 0} if there is no leader assigned.
	 * @return The {@code int} object ID of the leader.
	 */
	public int getLeaderId()
	{
		return _leader != null ? _leader.getObjectId() : 0;
	}
	
	/**
	 * Retrieves the current leader of the clan.
	 * @return the {@code ClanMember} object representing the leader.
	 */
	public ClanMember getLeader()
	{
		return _leader;
	}
	
	/**
	 * Sets the current leader of the clan.<br>
	 * This method updates the {@code _leader} field.<br>
	 * It also adds the new leader to the internal members collection.
	 * @param leader The {@code ClanMember} object to be set as the new leader.
	 */
	public void setLeader(ClanMember leader)
	{
		_leader = leader;
		_members.put(leader.getObjectId(), leader);
	}
	
	/**
	 * Sets a new leader for the clan.<br>
	 * This method handles all privilege transfers and updates for both old and new leaders.<br>
	 * It also notifies listeners and broadcasts the change to online members.
	 * @param member The {@code ClanMember} who will become the new leader.
	 */
	public void setNewLeader(ClanMember member)
	{
		final Player newLeader = member.getPlayer();
		final ClanMember exMember = _leader;
		final Player exLeader = exMember.getPlayer();
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_LEADER_CHANGE))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanLeaderChange(exMember, member, this));
		}
		
		if (exLeader != null)
		{
			if (exLeader.isFlying())
			{
				exLeader.dismount();
			}
			
			if (getLevel() >= SiegeManager.getInstance().getSiegeClanMinLevel())
			{
				SiegeManager.getInstance().removeSiegeSkills(exLeader);
			}
			
			exLeader.getClanPrivileges().disableAll();
			exLeader.broadcastUserInfo();
		}
		else
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("UPDATE characters SET clan_privs = ? WHERE charId = ?"))
			{
				ps.setInt(1, 0);
				ps.setInt(2, getLeaderId());
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Couldn't update clan privs for old clan leader", e);
			}
		}
		
		setLeader(member);
		if (_newLeaderId != 0)
		{
			setNewLeaderId(0, true);
		}
		
		updateClanInDB();
		
		if (exLeader != null)
		{
			exLeader.setPledgeClass(ClanMember.calculatePledgeClass(exLeader));
			exLeader.broadcastUserInfo();
			exLeader.checkItemRestriction();
		}
		
		if (newLeader != null)
		{
			newLeader.setPledgeClass(ClanMember.calculatePledgeClass(newLeader));
			newLeader.getClanPrivileges().enableAll();
			
			if (getLevel() >= SiegeManager.getInstance().getSiegeClanMinLevel())
			{
				SiegeManager.getInstance().addSiegeSkills(newLeader);
			}
			
			newLeader.broadcastUserInfo();
		}
		else
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("UPDATE characters SET clan_privs = ? WHERE charId = ?"))
			{
				ps.setInt(1, ClanPrivileges.getCompleteMask());
				ps.setInt(2, getLeaderId());
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Couldn't update clan privs for new clan leader", e);
			}
		}
		
		broadcastClanStatus();
		final String memberName = member.getName();
		broadcastToOnlineMembers("Clan lord privileges have been transferred to " + memberName + ".");
		
		LOGGER.log(Level.INFO, "Leader of Clan: " + getName() + " changed to: " + memberName + " ex leader: " + exMember.getName());
	}
	
	/**
	 * Retrieves the name of the current clan leader.<br>
	 * If no leader exists, it returns an empty {@code String}.
	 * @return The name of the leader as a {@code String}.
	 */
	public String getLeaderName()
	{
		if (_leader == null)
		{
			LOGGER.warning(Clan.class.getName() + ": Clan " + getName() + " without clan leader!");
			return "";
		}
		
		return _leader.getName();
	}
	
	/**
	 * Retrieves the name of the clan.
	 * @return The {@code String} name of the clan.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Sets the name of the clan.<br>
	 * This updates the internal {@code _name} field with the provided value.
	 * @param name The new name to assign to the clan.
	 */
	public void setName(String name)
	{
		_name = name;
	}
	
	/**
	 * Adds a new {@code ClanMember} to the internal collection.<br>
	 * This method updates the list of members for this clan.
	 * @param member The {@code ClanMember} object to be added.
	 */
	private void addClanMember(ClanMember member)
	{
		_members.put(member.getObjectId(), member);
	}
	
	/**
	 * Adds a new {@code Player} to the clan.<br>
	 * This method creates a {@code ClanMember} object for the player.<br>
	 * It updates the player's status and sends necessary network packets.<br>
	 * It also notifies any active listeners of the join event.
	 * @param player The {@code Player} to be added to the clan.
	 */
	public void addClanMember(Player player)
	{
		final ClanMember member = new ClanMember(this, player);
		member.setPlayer(player);
		addClanMember(member);
		
		player.setClan(this);
		player.setPledgeClass(ClanMember.calculatePledgeClass(player));
		player.sendPacket(new PledgeShowMemberListUpdate(player));
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_JOIN))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanJoin(member, this));
		}
	}
	
	/**
	 * Updates the clan membership information for a specific {@code Player}.<br>
	 * This method creates a new {@code ClanMember} object.<br>
	 * It also sets the leader if the player is currently the leader.<br>
	 * Finally, it adds the member to the internal collection.
	 * @param player The {@code Player} whose clan membership needs updating.
	 */
	public void updateClanMember(Player player)
	{
		final ClanMember member = new ClanMember(player.getClan(), player);
		if (player.isClanLeader())
		{
			setLeader(member);
		}
		
		addClanMember(member);
	}
	
	/**
	 * Finds a {@code ClanMember} by their name.<br>
	 * It searches through all members of the clan.
	 * @param name The name of the member to find.
	 * @return The matching {@code ClanMember} object, or {@code null} if no match is found.
	 */
	public ClanMember getClanMember(String name)
	{
		for (ClanMember temp : _members.values())
		{
			if (temp.getName().equals(name))
			{
				return temp;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a {@code ClanMember} based on their unique object ID.
	 * @param objectId The unique identifier of the clan member to find.
	 * @return The {@code ClanMember} associated with the provided {@code objectId}, or {@code null} if not found.
	 */
	public ClanMember getClanMember(int objectId)
	{
		return _members.get(objectId);
	}
	
	/**
	 * Removes a member from the clan based on their unique object ID.<br>
	 * This method handles all necessary cleanup for apprentices, sponsors, and sub-pledge leaders.<br>
	 * It also updates player skills, titles, and database records if the member is online or offline.
	 * @param objectId The unique identifier of the clan member to remove.
	 * @param clanJoinExpiryTime The timestamp used to set the new join expiry time for the player.
	 */
	public void removeClanMember(int objectId, long clanJoinExpiryTime)
	{
		final ClanMember exMember = _members.remove(objectId);
		if (exMember == null)
		{
			LOGGER.warning("Member Object ID: " + objectId + " not found in clan while trying to remove");
			return;
		}
		
		if (PlayerConfig.REMOVE_CASTLE_CIRCLETS)
		{
			CastleManager.getInstance().removeCirclet(exMember, getCastleId());
		}
		
		final Player player = exMember.getPlayer();
		if (player != null)
		{
			if (!player.isNoble())
			{
				player.setTitle("");
			}
			
			if (player.isClanLeader())
			{
				SiegeManager.getInstance().removeSiegeSkills(player);
				player.setClanCreateExpiryTime(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(PlayerConfig.ALT_CLAN_CREATE_DAYS));
			}
			
			player.sendSkillList();
			player.setClan(null);
			
			// Players leaving from clan academy have no penalty.
			if (exMember.getPledgeType() != -1)
			{
				player.setClanJoinExpiryTime(clanJoinExpiryTime);
			}
			
			player.setPledgeClass(ClanMember.calculatePledgeClass(player));
			player.broadcastUserInfo();
			
			// Disable clan tab.
			player.sendPacket(PledgeShowMemberListDeleteAll.STATIC_PACKET);
		}
		else
		{
			removeMemberInDatabase(exMember.getObjectId(), clanJoinExpiryTime, getLeaderId() == objectId ? System.currentTimeMillis() + TimeUnit.DAYS.toMillis(PlayerConfig.ALT_CLAN_CREATE_DAYS) : 0);
		}
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_LEFT))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanLeft(exMember, this));
		}
	}
	
	/**
	 * Retrieves all members belonging to this clan.
	 * @return a {@code Collection} of {@code ClanMember} objects.
	 */
	public Collection<ClanMember> getMembers()
	{
		return _members.values();
	}
	
	/**
	 * Retrieves a list of IDs for all members who are currently offline.<br>
	 * It iterates through the internal member collection to find inactive players.
	 * @return A {@code List<Integer>} containing the unique object IDs of offline members.
	 */
	public List<Integer> getOfflineMembersIds()
	{
		final List<Integer> list = new ArrayList<>();
		for (ClanMember temp : _members.values())
		{
			if ((temp != null) && !temp.isOnline())
			{
				list.add(temp.getObjectId());
			}
		}
		
		return list;
	}
	
	/**
	 * Retrieves the total number of members in this clan.<br>
	 * This method returns the size of the internal member collection.
	 * @return The count of all members currently in the clan as an {@code int}.
	 */
	public int getMembersCount()
	{
		return _members.size();
	}
	
	/**
	 * Calculates the number of members belonging to a specific pledge type.<br>
	 * It iterates through all current clan members and counts those that match the provided ID.
	 * @param subpl The pledge type identifier to filter by.
	 * @return The total count of members with the matching pledge type.
	 */
	public int getSubPledgeMembersCount(int subpl)
	{
		int result = 0;
		for (ClanMember temp : _members.values())
		{
			if (temp.getPledgeType() == subpl)
			{
				result++;
			}
		}
		
		return result;
	}
	
	/**
	 * Calculates the maximum number of members allowed for a specific pledge type.<br>
	 * The result depends on both the {@code pledgeType} and the current clan level.
	 * @param pledgeType The unique identifier for the pledge type.
	 * @return The maximum number of members as an {@code int}.
	 */
	public int getMaxNrOfMembers(int pledgeType)
	{
		int limit = 0;
		
		switch (pledgeType)
		{
			case 0:
			{
				switch (_level)
				{
					case 3:
					{
						limit = 30;
						break;
					}
					case 2:
					{
						limit = 20;
						break;
					}
					case 1:
					{
						limit = 15;
						break;
					}
					case 0:
					{
						limit = 10;
						break;
					}
					default:
					{
						limit = 40;
						break;
					}
				}
				break;
			}
			case -1:
			{
				limit = 20;
				break;
			}
			case 100:
			case 200:
			{
				switch (_level)
				{
					case 11:
					{
						limit = 30;
						break;
					}
					default:
					{
						limit = 20;
						break;
					}
				}
				break;
			}
			case 1001:
			case 1002:
			case 2001:
			case 2002:
			{
				switch (_level)
				{
					case 9:
					case 10:
					case 11:
					{
						limit = 25;
						break;
					}
					default:
					{
						limit = 10;
						break;
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
		
		return limit;
	}
	
	/**
	 * Retrieves a list of all online members belonging to this clan.<br>
	 * It filters out the member with the specified object ID.
	 * @param exclude The {@code int} object ID of the member to ignore.
	 * @return A {@code List} of {@code Player} objects who are currently online.
	 */
	public List<Player> getOnlineMembers(int exclude)
	{
		final List<Player> onlineMembers = new ArrayList<>();
		for (ClanMember temp : _members.values())
		{
			if ((temp != null) && temp.isOnline() && (temp.getObjectId() != exclude))
			{
				onlineMembers.add(temp.getPlayer());
			}
		}
		
		return onlineMembers;
	}
	
	/**
	 * Retrieves the total number of members who are currently online.<br>
	 * This method iterates through all clan members and checks their status.
	 * @return The count of online members as an {@code int}.
	 */
	public int getOnlineMembersCount()
	{
		int count = 0;
		for (ClanMember temp : _members.values())
		{
			if ((temp == null) || !temp.isOnline())
			{
				continue;
			}
			
			count++;
		}
		
		return count;
	}
	
	/**
	 * Retrieves the unique identifier of the allied clan.
	 * @return the {@code int} ID of the ally.
	 */
	public int getAllyId()
	{
		return _allyId;
	}
	
	/**
	 * Retrieves the name of the clan's ally.
	 * @return The {@code String} name of the ally.
	 */
	public String getAllyName()
	{
		return _allyName;
	}
	
	/**
	 * Sets the unique identifier for the alliance crest.<br>
	 * This value is used to identify which crest belongs to the allied clan.
	 * @param allyCrestId The {@code int} ID of the alliance crest.
	 */
	public void setAllyCrestId(int allyCrestId)
	{
		_allyCrestId = allyCrestId;
	}
	
	/**
	 * Retrieves the unique identifier for the clan's ally crest.
	 * @return the {@code int} value of the ally crest ID.
	 */
	public int getAllyCrestId()
	{
		return _allyCrestId;
	}
	
	/**
	 * Retrieves the current level of the clan.
	 * @return the current level as an {@code int}
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Updates the clan level and initializes the community board.<br>
	 * This method checks if the level is at least {@code 2}.<br>
	 * It creates a new forum if it does not already exist.
	 * @param level The new level to set for the clan.
	 */
	private void setLevel(int level)
	{
		_level = level;
		if ((_level >= 2) && (_forum == null) && GeneralConfig.ENABLE_COMMUNITY_BOARD)
		{
			final Forum forum = ForumsBBSManager.getInstance().getForumByName("ClanRoot");
			if (forum != null)
			{
				_forum = forum.getChildByName(_name);
				if (_forum == null)
				{
					_forum = ForumsBBSManager.getInstance().createNewForum(_name, ForumsBBSManager.getInstance().getForumByName("ClanRoot"), Forum.CLAN, Forum.CLANMEMBERONLY, getId());
				}
			}
		}
	}
	
	/**
	 * Retrieves a community board forum of this clan, creating it on first use.
	 * @param name the board name, {@code ANNOUNCEMENT_BOARD} or {@code FREE_BOARD}.
	 * @return the board {@code Forum}, or {@code null} while the clan has no forum.
	 */
	public Forum getBoard(String name)
	{
		if (_forum == null)
		{
			return null;
		}
		
		final Forum board = _forum.getChildByName(name);
		return (board != null) ? board : ForumsBBSManager.getInstance().createNewForum(name, _forum, Forum.CLAN, Forum.CLANMEMBERONLY, getId());
	}
	
	/**
	 * Retrieves the unique identifier for the castle.
	 * @return the {@code int} value of the castle ID.
	 */
	public int getCastleId()
	{
		return _castleId;
	}
	
	/**
	 * Retrieves the unique identifier for the clan hideout.
	 * @return the {@code int} ID of the hideout.
	 */
	public int getHideoutId()
	{
		return _hideoutId;
	}
	
	/**
	 * Sets the unique identifier for the clan's crest.<br>
	 * This value is stored in the {@code _crestId} field.
	 * @param crestId The new ID to assign to the crest.
	 */
	public void setCrestId(int crestId)
	{
		_crestId = crestId;
	}
	
	/**
	 * Retrieves the unique identifier for the clan crest.
	 * @return the {@code int} value of the crest ID.
	 */
	public int getCrestId()
	{
		return _crestId;
	}
	
	/**
	 * Sets the unique identifier for the large crest.<br>
	 * This value is used to identify which large crest belongs to the clan.
	 * @param crestLargeId The {@code int} ID of the large crest.
	 */
	public void setCrestLargeId(int crestLargeId)
	{
		_crestLargeId = crestLargeId;
	}
	
	/**
	 * Retrieves the unique identifier for the large crest.
	 * @return the {@code int} value of the large crest ID.
	 */
	public int getCrestLargeId()
	{
		return _crestLargeId;
	}
	
	/**
	 * Sets the unique identifier for the clan's ally.<br>
	 * This value is stored in the {@code _allyId} field.
	 * @param allyId The unique ID of the allied clan.
	 */
	public void setAllyId(int allyId)
	{
		_allyId = allyId;
	}
	
	/**
	 * Sets the name of the ally for this clan.<br>
	 * This updates the {@code _allyName} field with the provided value.
	 * @param allyName The new name to assign to the ally.
	 */
	public void setAllyName(String allyName)
	{
		_allyName = allyName;
	}
	
	/**
	 * Sets the unique identifier for the clan's castle.<br>
	 * This updates the {@code _castleId} field within the {@code Clan} object.
	 * @param castleId The new ID to assign to the castle.
	 */
	public void setCastleId(int castleId)
	{
		_castleId = castleId;
	}
	
	/**
	 * Sets the unique identifier for the clan hideout.<br>
	 * This value is used to associate a specific location with the clan.
	 * @param hideoutId The {@code int} ID of the hideout.
	 */
	public void setHideoutId(int hideoutId)
	{
		_hideoutId = hideoutId;
	}
	
	/**
	 * Checks if a member exists in the clan based on their unique identifier.<br>
	 * The method returns {@code true} if the {@code id} is not {@code 0} and is present in the members list.<br>
	 * Otherwise, it returns {@code false}.
	 * @param id The unique identifier of the member to check.
	 * @return {@code true} if the member exists, {@code false} otherwise.
	 */
	public boolean isMember(int id)
	{
		return (id != 0) && _members.containsKey(id);
	}
	
	/**
	 * Retrieves the current number of blood alliances.
	 * @return The total count of blood alliances.
	 */
	public int getBloodAllianceCount()
	{
		return _bloodAllianceCount;
	}
	
	/**
	 * Increases the blood alliance count for this clan.<br>
	 * This method retrieves the reward from {@code SiegeManager}.<br>
	 * It then updates the value in the database.
	 */
	public void increaseBloodAllianceCount()
	{
		_bloodAllianceCount += SiegeManager.getInstance().getBloodAllianceReward();
		updateBloodAllianceCountInDB();
	}
	
	/**
	 * Resets the blood alliance count to {@code 0}.<br>
	 * Updates the database with the new value.
	 */
	public void resetBloodAllianceCount()
	{
		_bloodAllianceCount = 0;
		updateBloodAllianceCountInDB();
	}
	
	/**
	 * Updates the blood alliance count for the current clan in the database.<br>
	 * This method uses a {@code PreparedStatement} to execute an {@code UPDATE} query.<br>
	 * It logs a warning if any exception occurs during the process.
	 */
	public void updateBloodAllianceCountInDB()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET blood_alliance_count=? WHERE clan_id=?"))
		{
			ps.setInt(1, _bloodAllianceCount);
			ps.setInt(2, _clanId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on updateBloodAllianceCountInDB(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the current number of blood oaths.<br>
	 * This value represents the total count for the clan.
	 * @return The total number of blood oaths as an {@code int}.
	 */
	public int getBloodOathCount()
	{
		return _bloodOathCount;
	}
	
	/**
	 * Increases the current blood oath count.<br>
	 * This method adds a value from {@code FeatureConfig}.<br>
	 * It also updates the count in the database.
	 */
	public void increaseBloodOathCount()
	{
		_bloodOathCount += FeatureConfig.FS_BLOOD_OATH_COUNT;
		updateBloodOathCountInDB();
	}
	
	/**
	 * Resets the blood oath count to {@code 0}.<br>
	 * This method also updates the value in the database.
	 */
	public void resetBloodOathCount()
	{
		_bloodOathCount = 0;
		updateBloodOathCountInDB();
	}
	
	/**
	 * Updates the blood oath count for the current clan in the database.<br>
	 * This method saves the value of {@code _bloodOathCount} to the {@code clan_data} table.<br>
	 * It uses the unique {@code _clanId} to identify which record to update.
	 */
	public void updateBloodOathCountInDB()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET blood_oath_count=? WHERE clan_id=?"))
		{
			ps.setInt(1, _bloodOathCount);
			ps.setInt(2, _clanId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on updateBloodAllianceCountInDB(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the current state of the clan to the database.<br>
	 * This method updates all relevant fields in the {@code clan_data} table.<br>
	 * It handles the connection and execution using a {@code PreparedStatement}.<br>
	 * Any errors during the update process are logged as severe errors.
	 */
	public void updateClanInDB()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET leader_id=?,ally_id=?,ally_name=?,reputation_score=?,ally_penalty_expiry_time=?,ally_penalty_type=?,char_penalty_expiry_time=?,dissolving_expiry_time=?,new_leader_id=? WHERE clan_id=?"))
		{
			ps.setInt(1, getLeaderId());
			ps.setInt(2, _allyId);
			ps.setString(3, _allyName);
			ps.setInt(4, 0); // _reputationScore
			ps.setLong(5, _allyPenaltyExpiryTime);
			ps.setInt(6, _allyPenaltyType);
			ps.setLong(7, _charPenaltyExpiryTime);
			ps.setLong(8, _dissolvingExpiryTime);
			ps.setInt(9, _newLeaderId);
			ps.setInt(10, _clanId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error saving clan: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the current clan data to the database.<br>
	 * This method inserts a new record into the clan table.<br>
	 * It handles all necessary fields including name, level, and leader information.
	 */
	public void store()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(INSERT_CLAN_DATA))
		{
			ps.setInt(1, _clanId);
			ps.setString(2, _name);
			ps.setInt(3, _level);
			ps.setInt(4, _castleId);
			ps.setInt(5, _bloodAllianceCount);
			ps.setInt(6, _bloodOathCount);
			ps.setInt(7, _allyId);
			ps.setString(8, _allyName);
			ps.setInt(9, getLeaderId());
			ps.setInt(10, _crestId);
			ps.setInt(11, _crestLargeId);
			ps.setInt(12, _allyCrestId);
			ps.setInt(13, _newLeaderId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error saving new clan: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Removes a player from their current clan in the database.<br>
	 * This method resets all clan-related fields for the specified character.
	 * @param playerId The unique identifier of the character to update.
	 * @param clanJoinExpiryTime The expiry time for joining the clan.
	 * @param clanCreateExpiryTime The expiry time for creating the clan.
	 */
	private void removeMemberInDatabase(int playerId, long clanJoinExpiryTime, long clanCreateExpiryTime)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps1 = con.prepareStatement("UPDATE characters SET clanid=0, title=?, clan_join_expiry_time=?, clan_create_expiry_time=?, clan_privs=0, wantspeace=0, subpledge=0, lvl_joined_academy=0, apprentice=0, sponsor=0 WHERE charId=?"))
		{
			// Remove clan member.
			ps1.setString(1, "");
			ps1.setLong(2, clanJoinExpiryTime);
			ps1.setLong(3, clanCreateExpiryTime);
			ps1.setInt(4, playerId);
			ps1.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error removing clan member: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Loads the clan data from the database.<br>
	 * This method populates all fields including names, levels, and crests.<br>
	 * It also restores sub-pledges, ranks, skills, and notices.
	 */
	private void restore()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SELECT_CLAN_DATA))
		{
			ps.setInt(1, _clanId);
			try (ResultSet clanData = ps.executeQuery())
			{
				if (clanData.next())
				{
					setName(clanData.getString("clan_name"));
					setLevel(clanData.getInt("clan_level"));
					setCastleId(clanData.getInt("hasCastle"));
					_bloodAllianceCount = clanData.getInt("blood_alliance_count");
					_bloodOathCount = clanData.getInt("blood_oath_count");
					setAllyId(clanData.getInt("ally_id"));
					setAllyName(clanData.getString("ally_name"));
					setAllyPenaltyExpiryTime(clanData.getLong("ally_penalty_expiry_time"), clanData.getInt("ally_penalty_type"));
					if (_allyPenaltyExpiryTime < System.currentTimeMillis())
					{
						setAllyPenaltyExpiryTime(0, 0);
					}
					
					setCharPenaltyExpiryTime(clanData.getLong("char_penalty_expiry_time"));
					if ((_charPenaltyExpiryTime + (PlayerConfig.ALT_CLAN_JOIN_DAYS * 86400000)) < System.currentTimeMillis()) // 24*60*60*1000 = 86400000
					{
						setCharPenaltyExpiryTime(0);
					}
					
					setDissolvingExpiryTime(clanData.getLong("dissolving_expiry_time"));
					
					setCrestId(clanData.getInt("crest_id"));
					setCrestLargeId(clanData.getInt("crest_large_id"));
					setAllyCrestId(clanData.getInt("ally_crest_id"));
					
					setAuctionBiddedAt(clanData.getInt("auction_bid_at"), false);
					setNewLeaderId(clanData.getInt("new_leader_id"), false);
					
					final int leaderId = clanData.getInt("leader_id");
					ps.clearParameters();
					
					try (PreparedStatement select = con.prepareStatement("SELECT char_name,level,classid,charId,title,power_grade,subpledge,apprentice,sponsor,sex,race,clan_privs FROM characters WHERE clanid=?"))
					{
						select.setInt(1, _clanId);
						try (ResultSet clanMember = select.executeQuery())
						{
							ClanMember member = null;
							while (clanMember.next())
							{
								member = new ClanMember(this, clanMember);
								if (member.getObjectId() == leaderId)
								{
									setLeader(member);
								}
								else
								{
									addClanMember(member);
								}
							}
						}
					}
				}
			}
			
			restoreRankPrivs();
			restoreNotice();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring clan data: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Loads the clan notice data from the database.<br>
	 * It updates the {@code _noticeEnabled} and {@code _notice} fields.<br>
	 * Any errors during the database operation are logged as severe.
	 */
	private void restoreNotice()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT enabled,notice FROM clan_notices WHERE clan_id=?"))
		{
			ps.setInt(1, _clanId);
			try (ResultSet noticeData = ps.executeQuery())
			{
				while (noticeData.next())
				{
					_noticeEnabled = Boolean.parseBoolean(noticeData.getString("enabled"));
					_notice = noticeData.getString("notice");
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring clan notice: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the clan notice to the database.<br>
	 * This method handles null values and enforces a maximum length.<br>
	 * It updates the record if it already exists.
	 * @param noticeValue The text content of the notice to store.
	 * @param enabled Whether the notice should be active.
	 */
	private void storeNotice(String noticeValue, boolean enabled)
	{
		String notice = noticeValue;
		if (notice == null)
		{
			notice = "";
		}
		
		if (notice.length() > MAX_NOTICE_LENGTH)
		{
			notice = notice.substring(0, MAX_NOTICE_LENGTH);
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO clan_notices (clan_id,notice,enabled) values (?,?,?) ON DUPLICATE KEY UPDATE notice=?,enabled=?"))
		{
			ps.setInt(1, _clanId);
			ps.setString(2, notice);
			if (enabled)
			{
				ps.setString(3, "true");
			}
			else
			{
				ps.setString(3, "false");
			}
			
			ps.setString(4, notice);
			if (enabled)
			{
				ps.setString(5, "true");
			}
			else
			{
				ps.setString(5, "false");
			}
			
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error could not store clan notice: " + e.getMessage(), e);
		}
		
		_notice = notice;
		_noticeEnabled = enabled;
	}
	
	/**
	 * Enables or disables the clan notice feature.<br>
	 * This method updates the status of notices for the clan.
	 * @param enabled The boolean value to set for enabling or disabling notices.
	 */
	public void setNoticeEnabled(boolean enabled)
	{
		storeNotice(getNotice(), enabled);
	}
	
	/**
	 * Updates the clan notice message.<br>
	 * This method stores the provided {@code String} in the database.
	 * @param notice The new notice text to display.
	 */
	public void setNotice(String notice)
	{
		storeNotice(notice, _noticeEnabled);
	}
	
	/**
	 * Checks if the clan notice feature is currently active.
	 * @return {@code true} if notices are enabled, {@code false} otherwise.
	 */
	public boolean isNoticeEnabled()
	{
		return _noticeEnabled;
	}
	
	/**
	 * Retrieves the clan notice message.<br>
	 * This method removes all HTML-style tags from the text.<br>
	 * It returns an empty {@code String} if the notice is null or contains specific exploit keywords.
	 * @return The cleaned notice text as a {@code String}.
	 */
	public String getNotice()
	{
		if (_notice == null)
		{
			return "";
		}
		
		// Bypass exploit check.
		final String text = _notice.toLowerCase();
		if (text.contains("action") && text.contains("bypass"))
		{
			return "";
		}
		
		// Returns text without tags.
		return _notice.replaceAll("<.*?>", "");
	}
	
	/**
	 * Sends a packet to all online members of allied clans.<br>
	 * This method iterates through all allies based on the current clan's ally ID.<br>
	 * It calls {@code broadcastToOnlineMembers} for each ally found in {@code ClanTable}.
	 * @param packet The {@code ServerPacket} to be sent to the members.
	 */
	public void broadcastToOnlineAllyMembers(ServerPacket packet)
	{
		for (Clan clan : ClanTable.getInstance().getClanAllies(getAllyId()))
		{
			clan.broadcastToOnlineMembers(packet);
		}
	}
	
	/**
	 * Sends a specific packet to all members of the clan who are currently online.<br>
	 * This method iterates through all registered members and checks their online status.<br>
	 * If a member is online, the {@code ServerPacket} is delivered to them.
	 * @param packet The {@code ServerPacket} to be sent to each online member.
	 */
	public void broadcastToOnlineMembers(ServerPacket packet)
	{
		for (ClanMember member : _members.values())
		{
			if ((member != null) && member.isOnline())
			{
				final Player player = member.getPlayer();
				if (player != null)
				{
					player.sendPacket(packet);
				}
			}
		}
	}
	
	/**
	 * Sends a message to all members of the clan who are currently online.<br>
	 * It iterates through the internal member list and checks their status.<br>
	 * If a member is online, it calls {@code sendMessage} on their {@code Player} object.
	 * @param message The text content to be sent to each online member.
	 */
	public void broadcastToOnlineMembers(String message)
	{
		for (ClanMember member : _members.values())
		{
			if ((member != null) && member.isOnline())
			{
				member.getPlayer().sendMessage(message);
			}
		}
	}
	
	/**
	 * Sends a chat packet to all online members of the clan.<br>
	 * It checks if the member is currently online.<br>
	 * It also ensures the recipient is not blocked by the broadcaster.
	 * @param packet The {@code CreatureSay} packet to be sent.
	 * @param broadcaster The {@code Player} who is sending the message.
	 */
	public void broadcastCSToOnlineMembers(CreatureSay packet, Player broadcaster)
	{
		for (ClanMember member : _members.values())
		{
			if ((member != null) && member.isOnline())
			{
				final Player memberPlayer = member.getPlayer();
				if ((memberPlayer != null) && !BlockList.isBlocked(memberPlayer, broadcaster))
				{
					memberPlayer.sendPacket(packet);
				}
			}
		}
	}
	
	/**
	 * Sends a specific packet to all online members of the clan.<br>
	 * This method excludes the original {@code Player} who triggered the action.<br>
	 * It iterates through all registered {@code ClanMember} objects.
	 * @param packet The {@code ServerPacket} to be sent to other members.
	 * @param player The {@code Player} who initiated the broadcast.
	 */
	public void broadcastToOtherOnlineMembers(ServerPacket packet, Player player)
	{
		for (ClanMember member : _members.values())
		{
			if ((member != null) && member.isOnline())
			{
				final Player memberPlayer = member.getPlayer();
				if ((memberPlayer != null) && (memberPlayer != player))
				{
					memberPlayer.sendPacket(packet);
				}
			}
		}
	}
	
	/**
	 * Returns a string representation of the {@code Clan}.<br>
	 * The format includes the clan name and the unique ID.
	 * @return A string containing the name and ID.
	 */
	@Override
	public String toString()
	{
		return _name + "[" + _clanId + "]";
	}
	
	/**
	 * Retrieves the warehouse associated with this clan.
	 * @return the {@code ItemContainer} object representing the warehouse.
	 */
	public ItemContainer getWarehouse()
	{
		return _warehouse;
	}
	
	/**
	 * Checks if this clan is currently at war with another clan.<br>
	 * It looks up the provided ID in the internal list of enemies.
	 * @param id The unique identifier of the clan to check.
	 * @return {@code true} if the clan is at war with the given ID, {@code false} otherwise.
	 */
	public boolean isAtWarWith(int id)
	{
		if (_atWarWith.contains(id))
		{
			return true;
		}
		
		// Members of alliances at war are enemies of each other.
		if (_allyId == 0)
		{
			return false;
		}
		
		final Clan clan = ClanTable.getInstance().getClan(id);
		return (clan != null) && (clan.getAllyId() != 0) && ClanTable.getInstance().isAtAllyWar(_allyId, clan.getAllyId());
	}
	
	/**
	 * Checks for a clan war only, ignoring alliance wars.
	 * @param id The unique identifier of the clan to check.
	 * @return {@code true} if this clan declared a clan war on the given clan.
	 */
	public boolean isAtClanWarWith(int id)
	{
		return _atWarWith.contains(id);
	}
	
	/**
	 * Checks if this clan is currently at war with another clan.<br>
	 * It returns {@code true} if the target clan exists in the war list.<br>
	 * It returns {@code false} if the clan is not at war or if the input is {@code null}.
	 * @param clan The {@code Clan} to check against.
	 * @return {@code true} if a state of war exists, otherwise {@code false}.
	 */
	public boolean isAtWarWith(Clan clan)
	{
		return isAtWarWith(clan.getId());
	}
	
	/**
	 * Checks if a specific entity is currently attacking the clan.<br>
	 * This method verifies if the provided {@code id} exists in the internal attacker list.
	 * @param id The unique identifier of the entity to check.
	 * @return {@code true} if the entity is an attacker, {@code false} otherwise.
	 */
	public boolean isAtWarAttacker(int id)
	{
		return _atWarAttackers.contains(id);
	}
	
	/**
	 * Sets the enemy clan for this entity.<br>
	 * This method adds the {@code Clan} ID to the internal war list.
	 * @param clan The {@code Clan} object representing the enemy.
	 */
	public void setEnemyClan(Clan clan)
	{
		_atWarWith.add(clan.getId());
	}
	
	/**
	 * Adds a clan to the list of enemies that this clan is at war with.<br>
	 * This updates the internal state of warring factions.
	 * @param id The {@code int} ID of the enemy clan.
	 */
	public void setEnemyClan(int id)
	{
		_atWarWith.add(id);
	}
	
	/**
	 * Adds a clan to the list of current attackers.<br>
	 * This method updates the internal state of active enemies.
	 * @param clan The {@code Clan} object to be added as an attacker.
	 */
	public void setAttackerClan(Clan clan)
	{
		_atWarAttackers.add(clan.getId());
	}
	
	/**
	 * Adds a clan to the list of current attackers.<br>
	 * This method tracks which clans are currently attacking.
	 * @param clan The {@code int} ID of the clan to add.
	 */
	public void setAttackerClan(int clan)
	{
		_atWarAttackers.add(clan);
	}
	
	/**
	 * Removes the specified clan from the war list.<br>
	 * This method updates the internal state of the current entity.
	 * @param clan The {@code Clan} object to be removed from the war tracking.
	 */
	public void deleteEnemyClan(Clan clan)
	{
		_atWarWith.remove(clan.getId());
	}
	
	/**
	 * Removes a clan from the list of active attackers.<br>
	 * This method updates the internal state to stop tracking the clan as an attacker.
	 * @param clan The {@code Clan} object to be removed.
	 */
	public void deleteAttackerClan(Clan clan)
	{
		_atWarAttackers.remove(clan.getId());
	}
	
	/**
	 * Retrieves the total number of hired guards.
	 * @return the count of hired guards as an {@code int}.
	 */
	public int getHiredGuards()
	{
		return _hiredGuards;
	}
	
	/**
	 * Increases the count of hired guards for this clan.<br>
	 * This method updates the {@code _hiredGuards} counter.
	 */
	public void incrementHiredGuards()
	{
		_hiredGuards++;
	}
	
	/**
	 * Checks if the clan is currently in a state of war.<br>
	 * It returns {@code true} if there are any enemies listed.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the clan is at war, {@code false} otherwise.
	 */
	public boolean isAtWar()
	{
		return (_atWarWith != null) && !_atWarWith.isEmpty();
	}
	
	/**
	 * Retrieves the list of clan IDs that this clan is currently at war with.
	 * @return a {@code Set<Integer>} containing the IDs of warring clans.
	 */
	public Set<Integer> getWarList()
	{
		return _atWarWith;
	}
	
	/**
	 * Retrieves the list of current attackers.<br>
	 * This method returns a {@code Set} of unique IDs for entities attacking the clan.
	 * @return A {@code Set} containing the IDs of all active attackers.
	 */
	public Set<Integer> getAttackerList()
	{
		return _atWarAttackers;
	}
	
	/**
	 * Sends the current clan member list to all online members.<br>
	 * This method refreshes the UI for every player in the clan.<br>
	 * It clears existing lists and sends a new update packet.
	 */
	public void broadcastClanStatus()
	{
		for (Player member : getOnlineMembers(0))
		{
			member.sendPacket(PledgeShowMemberListDeleteAll.STATIC_PACKET);
			member.sendPacket(new PledgeShowMemberListAll(this, member));
		}
	}
	
	public static class RankPrivs
	{
		private final int _rankId;
		private final int _party; // TODO: Find out what this stuff means and implement it.
		private final ClanPrivileges _rankPrivs;
		
		public RankPrivs(int rank, int party, int privs)
		{
			_rankId = rank;
			_party = party;
			_rankPrivs = new ClanPrivileges(privs);
		}
		
		public RankPrivs(int rank, int party, ClanPrivileges rankPrivs)
		{
			_rankId = rank;
			_party = party;
			_rankPrivs = rankPrivs;
		}
		
		public int getRank()
		{
			return _rankId;
		}
		
		public int getParty()
		{
			return _party;
		}
		
		public ClanPrivileges getPrivs()
		{
			return _rankPrivs;
		}
		
		public void setPrivs(int privs)
		{
			_rankPrivs.setMask(privs);
		}
	}
	
	/**
	 * Restores the privileges for each rank from the database.<br>
	 * This method fetches data from the {@code clan_privs} table.<br>
	 * It updates the {@code _privs} map with values for all valid ranks.
	 */
	private void restoreRankPrivs()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT privs,`rank`,party FROM clan_privs WHERE clan_id=?"))
		{
			// Retrieve all skills of this Player from the database.
			ps.setInt(1, _clanId);
			// LOGGER.warning("clanPrivs restore for ClanId : "+getClanId());
			try (ResultSet rset = ps.executeQuery())
			{
				// Go though the recordset of this SQL query.
				while (rset.next())
				{
					final int rank = rset.getInt("rank");
					
					// Create a SubPledge object for each record.
					if (rank == -1)
					{
						continue;
					}
					
					// int party = rset.getInt("party");
					final int privileges = rset.getInt("privs");
					_privs.get(rank).setPrivs(privileges);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring clan privs by rank: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Initializes the default privileges for clan ranks.<br>
	 * This method populates the {@code _privs} map with {@code RankPrivs} objects.<br>
	 * It creates entries for rank IDs from 1 to 9.
	 */
	public void initializePrivs()
	{
		for (int i = 1; i < 10; i++)
		{
			_privs.put(i, new RankPrivs(i, 0, new ClanPrivileges()));
		}
	}
	
	/**
	 * Retrieves the privileges associated with a specific rank.<br>
	 * If no privileges are found for the given {@code rank}, it returns an empty {@code ClanPrivileges} object.
	 * @param rank The numerical rank to look up.
	 * @return The {@code ClanPrivileges} object for the specified rank or a new instance if none exists.
	 */
	public ClanPrivileges getRankPrivs(int rank)
	{
		return _privs.get(rank) != null ? _privs.get(rank).getPrivs() : new ClanPrivileges();
	}
	
	/**
	 * Updates the privileges associated with a specific rank.<br>
	 * This method saves the new privileges to the database.<br>
	 * It also updates online members who hold this rank and broadcasts the change.
	 * @param rank The unique identifier for the clan rank.
	 * @param privs The bitmask representing the permissions for this rank.
	 */
	public void setRankPrivs(int rank, int privs)
	{
		if (_privs.get(rank) != null)
		{
			_privs.get(rank).setPrivs(privs);
			
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("REPLACE INTO clan_privs (clan_id,`rank`,party,privs) VALUES (?,?,?,?)"))
			{
				// Retrieve all skills of this Player from the database.
				ps.setInt(1, _clanId);
				ps.setInt(2, rank);
				ps.setInt(3, 0);
				ps.setInt(4, privs);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Could not store clan privs for rank: " + e.getMessage(), e);
			}
			
			for (ClanMember cm : getMembers())
			{
				if (cm.isOnline() && (cm.getPowerGrade() == rank) && (cm.getPlayer() != null))
				{
					final Player player = cm.getPlayer();
					player.getClanPrivileges().setMask(privs);
					player.updateUserInfo();
				}
			}
			
			broadcastClanStatus();
		}
		else
		{
			_privs.put(rank, new RankPrivs(rank, 0, privs));
			
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("REPLACE INTO clan_privs (clan_id,`rank`,party,privs) VALUES (?,?,?,?)"))
			{
				// Retrieve all skills of this Player from the database.
				ps.setInt(1, _clanId);
				ps.setInt(2, rank);
				ps.setInt(3, 0);
				ps.setInt(4, privs);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Could not create new rank and store clan privs for rank: " + e.getMessage(), e);
			}
		}
	}
	
	/**
	 * Retrieves all privileges associated with the clan rank.<br>
	 * This method returns a collection of {@code RankPrivs}.<br>
	 * If no privileges exist, it returns an empty list.
	 * @return A {@code Collection} of {@code RankPrivs} objects.
	 */
	public Collection<RankPrivs> getAllRankPrivs()
	{
		return _privs.values();
	}
	
	/**
	 * Updates the current rank of a clan member.<br>
	 * This method is synchronized to ensure thread safety during updates.
	 * @param rank The new {@code int} value for the rank.
	 */
	public synchronized void setRank(int rank)
	{
		_rank = rank;
	}
	
	/**
	 * Retrieves the current rank of the clan member.
	 * @return The integer value representing the rank.
	 */
	public int getRank()
	{
		return _rank;
	}
	
	/**
	 * Retrieves the timestamp of when the auction was last bid on.
	 * @return The time value representing the last bid.
	 */
	public int getAuctionBiddedAt()
	{
		return _auctionBiddedAt;
	}
	
	/**
	 * Sets the timestamp of when an auction was bid.<br>
	 * This method updates the internal field and optionally saves it to the database.
	 * @param id The new auction bid timestamp.
	 * @param storeInDb Set to {@code true} to persist the change in the database.
	 */
	public void setAuctionBiddedAt(int id, boolean storeInDb)
	{
		_auctionBiddedAt = id;
		if (storeInDb)
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET auction_bid_at=? WHERE clan_id=?"))
			{
				ps.setInt(1, id);
				ps.setInt(2, _clanId);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Could not store auction for clan: " + e.getMessage(), e);
			}
		}
	}
	
	/**
	 * Checks if a player can join the clan based on various requirements.<br>
	 * It verifies permissions, target validity, and cooldown periods.<br>
	 * It also checks for existing memberships and pledge capacity limits.
	 * @param player The {@code Player} attempting to perform the action.
	 * @param target The {@code Player} who wants to join the clan.
	 * @param pledgeType The type of pledge being joined.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	public boolean checkClanJoinCondition(Player player, Player target, int pledgeType)
	{
		if (player == null)
		{
			return false;
		}
		
		if (!player.hasAccess(ClanAccess.INVITE_MEMBER))
		{
			player.sendMessage("You are not authorized to do that.");
			return false;
		}
		
		if (target == null)
		{
			player.sendPacket(SystemMessageId.WRONG_TARGET_HAS_BEEN_INVITED);
			return false;
		}
		
		if (player.getObjectId() == target.getObjectId())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_ASK_YOURSELF_TO_APPLY_TO_A_CLAN);
			return false;
		}
		
		if (_charPenaltyExpiryTime > System.currentTimeMillis())
		{
			player.sendPacket(SystemMessageId.A_NEW_MEMBER_CANNOT_JOIN_WITHIN_5_DAYS_OF_A_CLAN_MEMBER_S_EXPULSION);
			return false;
		}
		
		if (target.getClanId() != 0)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_WORKING_WITH_ANOTHER_CLAN);
			sm.addString(target.getName());
			player.sendPacket(sm);
			return false;
		}
		
		if (target.getClanJoinExpiryTime() > System.currentTimeMillis())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CANNOT_JOIN_THE_CLAN_BECAUSE_FIVE_DAYS_HAVE_NOT_YET_PASSED_SINCE_HE_SHE_LEFT_ANOTHER_CLAN);
			sm.addString(target.getName());
			player.sendPacket(sm);
			return false;
		}
		
		if (getSubPledgeMembersCount(pledgeType) >= getMaxNrOfMembers(pledgeType))
		{
			if (pledgeType == 0)
			{
				player.sendMessage(_name + " is full and cannot accept additional clan members at this time.");
			}
			else
			{
				player.sendPacket(SystemMessageId.THE_CLAN_IS_FULL_AND_CANNOT_ACCEPT_NEW_MEMBERS);
			}
			
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if a player can join an alliance with another clan.<br>
	 * This method validates several conditions including leadership status, penalty timers, and war states.<br>
	 * It also ensures the target is eligible and that the alliance limit has not been exceeded.
	 * @param player The {@code Player} attempting to initiate the alliance join.
	 * @param target The {@code Player} who is the leader of the clan being joined.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	public boolean checkAllyJoinCondition(Player player, Player target)
	{
		if (player == null)
		{
			return false;
		}
		
		final int playerAllyId = player.getAllyId();
		if ((playerAllyId == 0) || !player.isClanLeader() || (player.getClanId() != playerAllyId))
		{
			player.sendPacket(SystemMessageId.FEATURE_AVAILABLE_TO_ALLIANCE_LEADERS_ONLY);
			return false;
		}
		
		final Clan leaderClan = player.getClan();
		if ((leaderClan.getAllyPenaltyExpiryTime() > System.currentTimeMillis()) && (leaderClan.getAllyPenaltyType() == PENALTY_TYPE_DISMISS_CLAN))
		{
			player.sendPacket(SystemMessageId.YOU_MAY_NOT_ACCEPT_ANY_CLAN_WITHIN_A_DAY_AFTER_EXPELLING_ANOTHER_CLAN);
			return false;
		}
		
		if (target == null)
		{
			player.sendPacket(SystemMessageId.WRONG_TARGET_HAS_BEEN_INVITED);
			return false;
		}
		
		if (player.getObjectId() == target.getObjectId())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_ASK_YOURSELF_TO_APPLY_TO_A_CLAN);
			return false;
		}
		
		if (target.getClan() == null)
		{
			player.sendPacket(SystemMessageId.THE_TARGET_MUST_BE_A_CLAN_MEMBER);
			return false;
		}
		
		if (!target.isClanLeader())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_NOT_A_CLAN_LEADER);
			sm.addString(target.getName());
			player.sendPacket(sm);
			return false;
		}
		
		final Clan targetClan = target.getClan();
		if (target.getAllyId() != 0)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CLAN_IS_ALREADY_A_MEMBER_OF_S2_ALLIANCE);
			sm.addString(targetClan.getName());
			sm.addString(targetClan.getAllyName());
			player.sendPacket(sm);
			return false;
		}
		
		if (targetClan.getAllyPenaltyExpiryTime() > System.currentTimeMillis())
		{
			if (targetClan.getAllyPenaltyType() == PENALTY_TYPE_CLAN_LEAVED)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CLAN_CANNOT_JOIN_THE_ALLIANCE_BECAUSE_ONE_DAY_HAS_NOT_YET_PASSED_SINCE_IT_LEFT_ANOTHER_ALLIANCE);
				sm.addString(targetClan.getName());
				sm.addString(targetClan.getAllyName());
				player.sendPacket(sm);
				return false;
			}
			
			if (targetClan.getAllyPenaltyType() == PENALTY_TYPE_CLAN_DISMISSED)
			{
				player.sendPacket(SystemMessageId.A_CLAN_THAT_HAS_WITHDRAWN_OR_BEEN_EXPELLED_CANNOT_ENTER_INTO_AN_ALLIANCE_WITHIN_ONE_DAY_OF_WITHDRAWAL_OR_EXPULSION);
				return false;
			}
		}
		
		if (player.isInsideZone(ZoneId.SIEGE) && target.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.THE_OPPOSING_CLAN_IS_PARTICIPATING_IN_A_SIEGE_BATTLE);
			return false;
		}
		
		for (Clan allyClan : ClanTable.getInstance().getClanAllies(playerAllyId))
		{
			if (allyClan.isSiegeEnemyOf(targetClan))
			{
				player.sendPacket(SystemMessageId.AS_THERE_IS_A_CONFLICT_IN_THE_SIEGE_RELATIONSHIP_WITH_A_CLAN_IN_THE_ALLIANCE_YOU_CANNOT_INVITE_THAT_CLAN_TO_THE_ALLIANCE);
				return false;
			}
		}
		
		if (!PlayerConfig.ALT_ALLY_WITH_CLANS_AT_WAR && (leaderClan.isAtWarWith(targetClan.getId()) || targetClan.isAtWarWith(leaderClan.getId())))
		{
			player.sendPacket(SystemMessageId.YOU_MAY_NOT_ALLY_WITH_A_CLAN_YOU_ARE_AT_BATTLE_WITH);
			return false;
		}
		
		if (ClanTable.getInstance().getClanAllies(playerAllyId).size() >= PlayerConfig.ALT_MAX_NUM_OF_CLANS_IN_ALLY)
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_EXCEEDED_THE_LIMIT);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves the expiration time for the ally penalty.<br>
	 * This value is returned as a {@code long}.
	 * @return The expiration time of the ally penalty.
	 */
	public long getAllyPenaltyExpiryTime()
	{
		return _allyPenaltyExpiryTime;
	}
	
	/**
	 * Retrieves the current penalty type for allies.<br>
	 * This value determines how penalties are applied to allied entities.
	 * @return the {@code int} representing the ally penalty type.
	 */
	public int getAllyPenaltyType()
	{
		return _allyPenaltyType;
	}
	
	/**
	 * Sets the expiration time for an ally penalty.<br>
	 * This method updates both the duration and the type of the penalty.
	 * @param expiryTime The time when the penalty should expire.
	 * @param penaltyType The specific type of penalty to apply.
	 */
	public void setAllyPenaltyExpiryTime(long expiryTime, int penaltyType)
	{
		_allyPenaltyExpiryTime = expiryTime;
		_allyPenaltyType = penaltyType;
	}
	
	/**
	 * Retrieves the expiration time for the character penalty.<br>
	 * This value is returned as a {@code long}.
	 * @return The timestamp when the character penalty expires.
	 */
	public long getCharPenaltyExpiryTime()
	{
		return _charPenaltyExpiryTime;
	}
	
	/**
	 * Sets the expiration time for character penalties.<br>
	 * This value determines when a penalty will no longer apply to a character.
	 * @param time The new expiry time in milliseconds.
	 */
	public void setCharPenaltyExpiryTime(long time)
	{
		_charPenaltyExpiryTime = time;
	}
	
	/**
	 * Retrieves the expiration time for the clan dissolution.<br>
	 * This value is used to determine when a clan will be fully removed.
	 * @return The {@code long} timestamp of the dissolution expiry.
	 */
	public long getDissolvingExpiryTime()
	{
		return _dissolvingExpiryTime;
	}
	
	/**
	 * Sets the expiration time for the clan dissolution process.<br>
	 * This value determines when a dissolving clan will be fully removed.
	 * @param time The expiration time in milliseconds.
	 */
	public void setDissolvingExpiryTime(long time)
	{
		_dissolvingExpiryTime = time;
	}
	
	/**
	 * Creates a new alliance for the clan led by the specified player.<br>
	 * This method checks if the leader meets all requirements such as level and status.<br>
	 * It also validates that the provided name is unique and follows naming rules.
	 * @param player The {@code Player} who must be the current clan leader.
	 * @param allyName The desired name for the new alliance.
	 */
	public void createAlly(Player player, String allyName)
	{
		if (player == null)
		{
			return;
		}
		
		if (!player.isClanLeader())
		{
			player.sendPacket(SystemMessageId.ONLY_CLAN_LEADERS_MAY_CREATE_ALLIANCES);
			return;
		}
		
		if (_allyId != 0)
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_ALREADY_JOINED_AN_ALLIANCE);
			return;
		}
		
		if (_level < 5)
		{
			player.sendPacket(SystemMessageId.TO_CREATE_AN_ALLIANCE_YOUR_CLAN_MUST_BE_LEVEL_5_OR_HIGHER);
			return;
		}
		
		if (isInSiegeBattle())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_CREATE_AN_ALLIANCE_WHILE_PARTICIPATING_IN_A_SIEGE);
			return;
		}
		
		if ((_allyPenaltyExpiryTime > System.currentTimeMillis()) && (_allyPenaltyType == PENALTY_TYPE_DISSOLVE_ALLY))
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_CREATE_A_NEW_ALLIANCE_WITHIN_10_DAYS_AFTER_DISSOLUTION);
			return;
		}
		
		if (_dissolvingExpiryTime > System.currentTimeMillis())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_CREATE_AN_ALLIANCE_DURING_THE_TERM_OF_DISSOLUTION_POSTPONEMENT);
			return;
		}
		
		if (!StringUtil.isAlphaNumeric(allyName))
		{
			player.sendPacket(SystemMessageId.INCORRECT_ALLIANCE_NAME);
			return;
		}
		
		final int nameLength = allyName.length();
		if ((nameLength > 16) || (nameLength < 2))
		{
			player.sendPacket(SystemMessageId.INCORRECT_LENGTH_FOR_AN_ALLIANCE_NAME);
			return;
		}
		
		if (ClanTable.getInstance().isAllyExists(allyName))
		{
			player.sendPacket(SystemMessageId.THE_FOLLOWING_ALLIANCE_ALREADY_EXISTS);
			return;
		}
		
		setAllyId(_clanId);
		setAllyName(allyName.trim());
		setAllyPenaltyExpiryTime(0, 0);
		updateClanInDB();
		
		player.updateUserInfo();
		
		// TODO: Need correct message id
		player.sendMessage("Alliance " + allyName + " has been created.");
	}
	
	/**
	 * Dissolves the current alliance for the player's clan.<br>
	 * This method checks if the player is a leader and not in a siege zone.<br>
	 * It removes all alliance links from other clans and updates the database.
	 * @param player The {@code Player} who is attempting to dissolve the alliance.
	 */
	public void dissolveAlly(Player player)
	{
		if (_allyId == 0)
		{
			player.sendPacket(SystemMessageId.NO_CURRENT_ALLIANCES);
			return;
		}
		
		if (!player.isClanLeader() || (_clanId != _allyId))
		{
			player.sendPacket(SystemMessageId.FEATURE_AVAILABLE_TO_ALLIANCE_LEADERS_ONLY);
			return;
		}
		
		if (player.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_AN_ALLIANCE_WHILE_AN_AFFILIATED_CLAN_IS_PARTICIPATING_IN_A_SIEGE_BATTLE);
			return;
		}
		
		for (Clan allyClan : ClanTable.getInstance().getClanAllies(_allyId))
		{
			if (allyClan.isInSiegeBattle())
			{
				player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_AN_ALLIANCE_WHILE_AN_AFFILIATED_CLAN_IS_PARTICIPATING_IN_A_SIEGE_BATTLE);
				return;
			}
		}
		
		broadcastToOnlineAllyMembers(new SystemMessage(SystemMessageId.THE_ALLIANCE_HAS_DISSOLVED));
		ClanTable.getInstance().deleteAllyWars(_allyId);
		
		final long currentTime = System.currentTimeMillis();
		for (Clan clan : ClanTable.getInstance().getClanAllies(getAllyId()))
		{
			if (clan.getId() != getId())
			{
				clan.setAllyId(0);
				clan.setAllyName(null);
				clan.setAllyPenaltyExpiryTime(0, 0);
				clan.updateClanInDB();
			}
		}
		
		setAllyId(0);
		setAllyName(null);
		changeAllyCrest(0, false);
		setAllyPenaltyExpiryTime(currentTime + (PlayerConfig.ALT_CREATE_ALLY_DAYS_WHEN_DISSOLVED * 86400000), PENALTY_TYPE_DISSOLVE_ALLY); // 24*60*60*1000 = 86400000
		updateClanInDB();
	}
	
	/**
	 * Checks if this clan fights as attacker or defender in a castle siege that is in progress.
	 * @return {@code true} if the clan takes part in a running siege, {@code false} otherwise.
	 */
	public boolean isInSiegeBattle()
	{
		for (Siege siege : SiegeManager.getInstance().getSieges())
		{
			if (siege.isInProgress() && (siege.checkIsAttacker(this) || siege.checkIsDefender(this)))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if this clan and the given clan are registered on opposite sides of a castle siege.
	 * @param clan The {@code Clan} to compare with.
	 * @return {@code true} if one clan attacks where the other defends, {@code false} otherwise.
	 */
	public boolean isSiegeEnemyOf(Clan clan)
	{
		for (Siege siege : SiegeManager.getInstance().getSieges())
		{
			if ((siege.checkIsAttacker(this) && siege.checkIsDefender(clan)) || (siege.checkIsDefender(this) && siege.checkIsAttacker(clan)))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Attempts to increase the current clan level.<br>
	 * Checks if the {@code Player} is the leader and meets all required costs.<br>
	 * Deducts necessary resources like SP, Adena, items, or reputation points.<br>
	 * Updates the clan level and notifies relevant systems on success.
	 * @param player The {@code Player} attempting to level up the clan.
	 * @return {@code true} if the level up was successful, {@code false} otherwise.
	 */
	public boolean levelUpClan(Player player)
	{
		if (!player.isClanLeader())
		{
			player.sendMessage("You are not authorized to do that.");
			return false;
		}
		
		if (System.currentTimeMillis() < _dissolvingExpiryTime)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_RAISE_YOUR_CLAN_LEVEL_DURING_THE_TERM_OF_DISPERSION_POSTPONEMENT);
			return false;
		}
		
		boolean increaseClanLevel = false;
		
		switch (_level)
		{
			case 0:
			{
				// Upgrade to 1
				final long sp = player.getSp();
				if ((sp >= 30000) && (player.getAdena() >= 650000) && player.reduceAdena(ItemProcessType.FEE, 650000, player.getTarget(), true))
				{
					player.setSp(sp - 30000);
					final SystemMessage spMsg = new SystemMessage(SystemMessageId.SP_HAS_DECREASED_BY_S1);
					spMsg.addInt(30000);
					player.sendPacket(spMsg);
					increaseClanLevel = true;
				}
				break;
			}
			case 1:
			{
				// Upgrade to 2
				final long sp = player.getSp();
				if ((sp >= 150000) && (player.getAdena() >= 2500000) && player.reduceAdena(ItemProcessType.FEE, 2500000, player.getTarget(), true))
				{
					player.setSp(sp - 150000);
					final SystemMessage spMsg = new SystemMessage(SystemMessageId.SP_HAS_DECREASED_BY_S1);
					spMsg.addInt(150000);
					player.sendPacket(spMsg);
					increaseClanLevel = true;
				}
				break;
			}
			case 2:
			{
				// Upgrade to 3
				final long sp = player.getSp();
				if ((sp >= 500000) && (player.getInventory().getItemByItemId(1419) != null) && player.destroyItemByItemId(ItemProcessType.FEE, 1419, 1, player.getTarget(), false))
				{
					player.setSp(sp - 500000);
					final SystemMessage spMsg = new SystemMessage(SystemMessageId.SP_HAS_DECREASED_BY_S1);
					spMsg.addInt(500000);
					player.sendPacket(spMsg);
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
					sm.addItemName(1419);
					player.sendPacket(sm);
					increaseClanLevel = true;
				}
				break;
			}
			case 3:
			{
				// Upgrade to 4 (itemId 3874 = Alliance Manifesto).
				final long sp = player.getSp();
				if ((sp >= 1400000) && (player.getInventory().getItemByItemId(3874) != null) && player.destroyItemByItemId(ItemProcessType.FEE, 3874, 1, player.getTarget(), false))
				{
					player.setSp(sp - 1400000);
					final SystemMessage spMsg = new SystemMessage(SystemMessageId.SP_HAS_DECREASED_BY_S1);
					spMsg.addInt(1400000);
					player.sendPacket(spMsg);
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
					sm.addItemName(3874);
					player.sendPacket(sm);
					increaseClanLevel = true;
				}
				break;
			}
			case 4:
			{
				// Upgrade to 5 (itemId 3870 = Seal of Aspiration).
				final long sp = player.getSp();
				if ((sp >= 3500000) && (player.getInventory().getItemByItemId(3870) != null) && player.destroyItemByItemId(ItemProcessType.FEE, 3870, 1, player.getTarget(), false))
				{
					player.setSp(sp - 3500000);
					final SystemMessage spMsg = new SystemMessage(SystemMessageId.SP_HAS_DECREASED_BY_S1);
					spMsg.addInt(3500000);
					player.sendPacket(spMsg);
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
					sm.addItemName(3870);
					player.sendPacket(sm);
					increaseClanLevel = true;
				}
				break;
			}
			default:
			{
				return false;
			}
		}
		
		if (!increaseClanLevel)
		{
			player.sendMessage("The conditions necessary to increase the clan's level have not been met.");
			return false;
		}
		
		// the player should know that he has less sp now :p
		player.updateUserInfo();
		
		player.sendItemList(false);
		changeLevel(_level + 1);
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_CLAN_LEVELUP))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerClanLvlUp(player, this));
		}
		
		return true;
	}
	
	/**
	 * Updates the clan level in the database and memory.<br>
	 * This method also updates the leader's siege skills based on the new level.<br>
	 * It broadcasts a notification to all online members about the change.
	 * @param level The new level to set for the clan.
	 */
	public void changeLevel(int level)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET clan_level = ? WHERE clan_id = ?"))
		{
			ps.setInt(1, level);
			ps.setInt(2, _clanId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "could not increase clan level:" + e.getMessage(), e);
		}
		
		setLevel(level);
		setRank(ClanTable.getInstance().getClanRank(this));
		
		if (_leader.isOnline())
		{
			final Player leader = _leader.getPlayer();
			if (level >= SiegeManager.getInstance().getSiegeClanMinLevel())
			{
				SiegeManager.getInstance().addSiegeSkills(leader);
			}
			else
			{
				SiegeManager.getInstance().removeSiegeSkills(leader);
			}
			
			if (level > 4)
			{
				leader.sendMessage("Now that your clan level is above Level 5, it can accumulate clan reputation points.");
			}
		}
		
		// The pledge class of every member depends on the clan level.
		for (Player member : getOnlineMembers(0))
		{
			member.setPledgeClass(ClanMember.calculatePledgeClass(member));
			member.broadcastUserInfo();
		}
		
		// Notify all the members about it.
		broadcastToOnlineMembers(new SystemMessage(SystemMessageId.CLAN_S_SKILL_LEVEL_HAS_INCREASED));
		broadcastToOnlineMembers(new PledgeShowInfoUpdate(this));
	}
	
	/**
	 * Updates the clan crest to a new identifier.<br>
	 * This method removes the old crest if one exists.<br>
	 * It updates the database and broadcasts the change to all online members.
	 * @param crestId The new unique identifier for the clan crest.
	 */
	public void changeClanCrest(int crestId)
	{
		if (_crestId != 0)
		{
			CrestTable.getInstance().removeCrest(getCrestId());
		}
		
		setCrestId(crestId);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET crest_id = ? WHERE clan_id = ?"))
		{
			ps.setInt(1, crestId);
			ps.setInt(2, _clanId);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "Could not update crest for clan " + _name + " [" + _clanId + "] : " + e.getMessage(), e);
		}
		
		for (Player member : getOnlineMembers(0))
		{
			member.broadcastUserInfo();
		}
	}
	
	/**
	 * Updates the ally crest for a specific clan or its allies.<br>
	 * This method modifies the database and broadcasts changes to online players.
	 * @param crestId The unique identifier of the new crest to apply.
	 * @param onlyThisClan If {@code true}, only updates the current clan. If {@code false}, it updates all clans associated with the ally.
	 */
	public void changeAllyCrest(int crestId, boolean onlyThisClan)
	{
		String sqlStatement = "UPDATE clan_data SET ally_crest_id = ? WHERE clan_id = ?";
		int allyId = _clanId;
		if (!onlyThisClan)
		{
			if (_allyCrestId != 0)
			{
				CrestTable.getInstance().removeCrest(getAllyCrestId());
			}
			
			sqlStatement = "UPDATE clan_data SET ally_crest_id = ? WHERE ally_id = ?";
			allyId = _allyId;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(sqlStatement))
		{
			ps.setInt(1, crestId);
			ps.setInt(2, allyId);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "Could not update ally crest for ally/clan id " + allyId + " : " + e.getMessage(), e);
		}
		
		if (onlyThisClan)
		{
			setAllyCrestId(crestId);
			for (Player member : getOnlineMembers(0))
			{
				member.broadcastUserInfo();
			}
		}
		else
		{
			for (Clan clan : ClanTable.getInstance().getClanAllies(getAllyId()))
			{
				clan.setAllyCrestId(crestId);
				for (Player member : clan.getOnlineMembers(0))
				{
					member.broadcastUserInfo();
				}
			}
		}
	}
	
	/**
	 * Updates the large crest associated with this clan.<br>
	 * This method removes the old crest if it exists and saves the new one to the database.<br>
	 * It also broadcasts the updated information to all online members.
	 * @param crestId The unique identifier for the new large crest.
	 */
	public void changeLargeCrest(int crestId)
	{
		if (_crestLargeId != 0)
		{
			CrestTable.getInstance().removeCrest(getCrestLargeId());
		}
		
		setCrestLargeId(crestId);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clan_data SET crest_large_id = ? WHERE clan_id = ?"))
		{
			ps.setInt(1, crestId);
			ps.setInt(2, _clanId);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "Could not update large crest for clan " + _name + " [" + _clanId + "] : " + e.getMessage(), e);
		}
		
		for (Player member : getOnlineMembers(0))
		{
			member.broadcastUserInfo();
		}
	}
	
	/**
	 * Sets the ID of the new leader for the clan.<br>
	 * If {@code storeInDb} is {@code true}, it updates the database immediately.
	 * @param objectId The unique identifier of the new leader.
	 * @param storeInDb Whether to save this change to the database.
	 */
	public void setNewLeaderId(int objectId, boolean storeInDb)
	{
		_newLeaderId = objectId;
		if (storeInDb)
		{
			updateClanInDB();
		}
	}
	
	/**
	 * Retrieves the ID of the new clan leader.<br>
	 * This value is used during the process of changing leadership.
	 * @return the {@code int} ID of the new leader.
	 */
	public int getNewLeaderId()
	{
		return _newLeaderId;
	}
	
	/**
	 * Retrieves the {@code Player} object for the new leader.<br>
	 * This method uses the internal ID to fetch the player from the world.
	 * @return the {@code Player} instance of the new leader.
	 */
	public Player getNewLeader()
	{
		return World.getPlayer(_newLeaderId);
	}
	
	/**
	 * Retrieves the name of the new clan leader.<br>
	 * This method looks up the name using the {@code _newLeaderId}.
	 * @return The name of the new leader as a {@code String}.
	 */
	public String getNewLeaderName()
	{
		return PlayerInfoTable.getInstance().getNameById(_newLeaderId);
	}
	
	/**
	 * Retrieves the total number of siege kills for this clan.
	 * @return The current count of siege kills as an {@code int}.
	 */
	public int getSiegeKills()
	{
		return _siegeKills.get();
	}
	
	/**
	 * Retrieves the total number of deaths during a siege.
	 * @return The current count of siege deaths as an {@code int}.
	 */
	public int getSiegeDeaths()
	{
		return _siegeDeaths.get();
	}
	
	/**
	 * Increments the total number of siege kills for the clan.<br>
	 * This method updates the internal counter and returns the new value.
	 * @return The updated count of siege kills as an {@code int}.
	 */
	public int addSiegeKill()
	{
		return _siegeKills.incrementAndGet();
	}
	
	/**
	 * Increments the total number of siege deaths.<br>
	 * This method updates the internal counter for siege fatalities.
	 * @return The new total count of siege deaths as an {@code int}.
	 */
	public int addSiegeDeath()
	{
		return _siegeDeaths.incrementAndGet();
	}
	
	/**
	 * Resets the siege kills counter to {@code 0}.<br>
	 * This method clears the current progress for siege kills.
	 */
	public void clearSiegeKills()
	{
		_siegeKills.set(0);
	}
	
	/**
	 * Resets the siege death counter to {@code 0}.<br>
	 * This method clears the current count of deaths recorded during a siege.
	 */
	public void clearSiegeDeaths()
	{
		_siegeDeaths.set(0);
	}
}
