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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.config.ConfigReader;
import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.SiegeFlag;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.siege.Siegable;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClan;
import org.l2jmobius.gameserver.mechanics.siege.TerritoryWard;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Manages the logic and state for territory wars within the game world.<br>
 * This class handles the mechanics of capturing, defending, and maintaining territories.<br>
 * It coordinates interactions between {@code Clan} entities and various siegeable objects.
 */
public class TerritoryWarManager implements Siegable
{
	private static final Logger LOGGER = Logger.getLogger(TerritoryWarManager.class.getName());
	
	private static final String TW_CONFIG_FILE = "./config/TerritoryWar.ini";
	
	// SQL
	private static final String DELETE = "DELETE FROM territory_registrations WHERE castleId = ? and registeredId = ?";
	private static final String INSERT = "INSERT INTO territory_registrations (castleId, registeredId) values (?, ?)";
	public static final Map<Integer, Integer> TERRITORY_ITEM_IDS = new HashMap<>();
	static
	{
		TERRITORY_ITEM_IDS.put(81, 13757);
		TERRITORY_ITEM_IDS.put(82, 13758);
		TERRITORY_ITEM_IDS.put(83, 13759);
		TERRITORY_ITEM_IDS.put(84, 13760);
		TERRITORY_ITEM_IDS.put(85, 13761);
		TERRITORY_ITEM_IDS.put(86, 13762);
		TERRITORY_ITEM_IDS.put(87, 13763);
		TERRITORY_ITEM_IDS.put(88, 13764);
		TERRITORY_ITEM_IDS.put(89, 13765);
	}
	
	public static String qn = "TerritoryWarSuperClass";
	public static String GLOBAL_VARIABLE = "nextTWStartDate";
	public static int DEFENDERMAXCLANS; // Max number of clans
	public static int DEFENDERMAXPLAYERS; // Max number of individual player
	public static int CLANMINLEVEL;
	public static int PLAYERMINLEVEL;
	public static int MINTWBADGEFORNOBLESS;
	public static int MINTWBADGEFORSTRIDERS;
	public static int MINTWBADGEFORBIGSTRIDER;
	public static Long WARLENGTH;
	public static boolean PLAYER_WITH_WARD_CAN_BE_KILLED_IN_PEACEZONE;
	public static boolean SPAWN_WARDS_WHEN_TW_IS_NOT_IN_PROGRESS;
	public static boolean RETURN_WARDS_WHEN_TW_STARTS;
	
	// Territory War settings
	private final Map<Integer, List<Clan>> _registeredClans = new ConcurrentHashMap<>();
	private final Map<Integer, List<Integer>> _registeredMercenaries = new ConcurrentHashMap<>();
	private final Map<Integer, Territory> _territoryList = new ConcurrentHashMap<>();
	protected Collection<Integer> _disguisedPlayers = ConcurrentHashMap.newKeySet();
	private final Collection<TerritoryWard> _territoryWards = ConcurrentHashMap.newKeySet();
	private final Map<Clan, SiegeFlag> _clanFlags = new ConcurrentHashMap<>();
	private final Map<Integer, Integer[]> _participantPoints = new ConcurrentHashMap<>();
	protected Calendar _startTWDate = Calendar.getInstance();
	protected boolean _isRegistrationOver = true;
	protected boolean _isTWChannelOpen = false;
	boolean _isTWInProgress = false;
	protected ScheduledFuture<?> _scheduledStartTWTask = null;
	protected ScheduledFuture<?> _scheduledEndTWTask = null;
	protected ScheduledFuture<?> _scheduledRewardOnlineTask = null;
	
	/**
	 * Initializes the {@code TerritoryWarManager}.<br>
	 * This constructor calls the {@code load()} method to prepare data.
	 */
	protected TerritoryWarManager()
	{
		load();
	}
	
	/**
	 * Retrieves the territory ID associated with a specific {@code Player}.<br>
	 * This method checks if the player belongs to a registered clan or is a mercenary.<br>
	 * It returns {@code 0} if no registration is found or if requirements are not met.
	 * @param player The {@code Player} object to check for territory registration.
	 * @return The calculated territory ID, or {@code 0} if the player is not registered.
	 */
	public int getRegisteredTerritoryId(Player player)
	{
		if ((player == null) || !_isTWChannelOpen || (player.getLevel() < PLAYERMINLEVEL))
		{
			return 0;
		}
		
		final Clan clan = player.getClan();
		if (clan != null)
		{
			if (clan.getCastleId() > 0)
			{
				return clan.getCastleId() + 80;
			}
			
			for (int cId : _registeredClans.keySet())
			{
				if (_registeredClans.get(cId).contains(clan))
				{
					return cId + 80;
				}
			}
		}
		
		for (int cId : _registeredMercenaries.keySet())
		{
			if (_registeredMercenaries.get(cId).contains(player.getObjectId()))
			{
				return cId + 80;
			}
		}
		
		return 0;
	}
	
	/**
	 * Checks if a specific field belongs to the player's side.<br>
	 * This method verifies the siege side of the {@code Player}.<br>
	 * It also checks for territory ownership based on the provided {@code fieldId}.
	 * @param player The {@code Player} object to check.
	 * @param fieldId The unique identifier of the field.
	 * @return {@code true} if the field is an ally field, {@code false} otherwise.
	 */
	public boolean isAllyField(Player player, int fieldId)
	{
		if ((player == null) || (player.getSiegeSide() == 0))
		{
			return false;
		}
		else if ((player.getSiegeSide() - 80) == fieldId)
		{
			return true;
		}
		else if ((fieldId > 100) && _territoryList.containsKey((player.getSiegeSide() - 80)) && (_territoryList.get((player.getSiegeSide() - 80)).getFortId() == fieldId))
		{
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if a specific {@code Clan} is registered for a given castle.<br>
	 * This method validates the registration status based on the provided {@code castleId}.<br>
	 * It returns {@code true} if the clan is found in the registry.
	 * @param castleId The unique identifier of the castle to check.
	 * @param clan The {@code Clan} object to verify.
	 * @return {@code true} if the clan is registered, otherwise {@code false}.
	 */
	public boolean checkIsRegistered(int castleId, Clan clan)
	{
		if (clan == null)
		{
			return false;
		}
		
		if (clan.getCastleId() > 0)
		{
			return (castleId == -1 ? true : (clan.getCastleId() == castleId));
		}
		
		if (castleId == -1)
		{
			for (int cId : _registeredClans.keySet())
			{
				if (_registeredClans.get(cId).contains(clan))
				{
					return true;
				}
			}
			
			return false;
		}
		
		return _registeredClans.get(castleId).contains(clan);
	}
	
	/**
	 * Checks if a specific object is registered as a mercenary.<br>
	 * It searches for the {@code objId} within the registered mercenaries of a castle.<br>
	 * If {@code castleId} is -1, it checks all castles.
	 * @param castleId The unique identifier for the castle. Use -1 to check all castles.
	 * @param objId The unique identifier of the object or player to check.
	 * @return {@code true} if the object is registered, {@code false} otherwise.
	 */
	public boolean checkIsRegistered(int castleId, int objId)
	{
		if (castleId == -1)
		{
			for (int cId : _registeredMercenaries.keySet())
			{
				if (_registeredMercenaries.get(cId).contains(objId))
				{
					return true;
				}
			}
			
			return false;
		}
		
		return _registeredMercenaries.get(castleId).contains(objId);
	}
	
	/**
	 * Retrieves a {@code Territory} object based on the provided castle ID.<br>
	 * This method looks up the territory in the internal list.
	 * @param castleId The unique identifier for the castle.
	 * @return The {@code Territory} associated with the given {@code castleId}, or {@code null} if not found.
	 */
	public Territory getTerritory(int castleId)
	{
		return _territoryList.get(castleId);
	}
	
	/**
	 * Retrieves a list of all territories that have an owner.<br>
	 * This method filters out any territories where the owner is {@code null}.
	 * @return A {@code List} of {@code Territory} objects that are currently owned.
	 */
	public List<Territory> getAllTerritories()
	{
		final List<Territory> ret = new ArrayList<>();
		for (Territory t : _territoryList.values())
		{
			if (t.getOwnerClan() != null)
			{
				ret.add(t);
			}
		}
		
		return ret;
	}
	
	/**
	 * Retrieves the list of clans registered to a specific castle.<br>
	 * This method looks up the registration based on the provided {@code castleId}.
	 * @param castleId The unique identifier for the castle.
	 * @return A {@code List} of {@code Clan} objects associated with the castle, or {@code null} if none exist.
	 */
	public List<Clan> getRegisteredClans(int castleId)
	{
		return _registeredClans.get(castleId);
	}
	
	/**
	 * Adds a player to the list of disguised players.<br>
	 * This method registers a specific {@code int} ID for disguise tracking.
	 * @param playerObjId The unique identifier of the player to disguise.
	 */
	public void addDisguisedPlayer(int playerObjId)
	{
		_disguisedPlayers.add(playerObjId);
	}
	
	/**
	 * Checks if a specific player is currently disguised.<br>
	 * This method looks up the {@code playerObjId} in the internal list of disguised players.
	 * @param playerObjId The unique identifier of the player to check.
	 * @return {@code true} if the player is disguised, {@code false} otherwise.
	 */
	public boolean isDisguised(int playerObjId)
	{
		return _disguisedPlayers.contains(playerObjId);
	}
	
	/**
	 * Retrieves the list of registered mercenaries for a specific castle.<br>
	 * This method looks up the IDs based on the provided {@code castleId}.
	 * @param castleId The unique identifier of the castle.
	 * @return A {@code List} of mercenary IDs associated with the castle.
	 */
	public List<Integer> getRegisteredMercenaries(int castleId)
	{
		return _registeredMercenaries.get(castleId);
	}
	
	/**
	 * Returns the start time of the Territory War.<br>
	 * The value is represented in milliseconds.
	 * @return the start time as a {@code long}.
	 */
	public long getTWStartTimeInMillis()
	{
		return _startTWDate.getTimeInMillis();
	}
	
	/**
	 * Retrieves the start date and time for Territory Wars.
	 * @return a {@code Calendar} object representing the start time.
	 */
	public Calendar getTWStart()
	{
		return _startTWDate;
	}
	
	/**
	 * Sets the start time for Territory War in milliseconds.<br>
	 * This method updates the internal start date and reschedules the relevant tasks.
	 * @param time The time in milliseconds to set as the start time.
	 */
	public void setTWStartTimeInMillis(long time)
	{
		_startTWDate.setTimeInMillis(time);
		if (_isTWInProgress)
		{
			if (_scheduledEndTWTask != null)
			{
				_scheduledEndTWTask.cancel(false);
			}
			
			_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), 1000);
		}
		else
		{
			if (_scheduledStartTWTask != null)
			{
				_scheduledStartTWTask.cancel(false);
			}
			
			_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), 1000);
		}
	}
	
	/**
	 * Checks if the Territory War channel is currently open.<br>
	 * This method returns the current status of the {@code _isTWChannelOpen} flag.
	 * @return {@code true} if the channel is open, {@code false} otherwise.
	 */
	public boolean isTWChannelOpen()
	{
		return _isTWChannelOpen;
	}
	
	/**
	 * Registers a {@code Clan} to a specific castle.<br>
	 * This method adds the clan to the registration list for the given {@code castleId}.<br>
	 * It ensures that the clan is not already registered before adding it.
	 * @param castleId The unique identifier of the castle.
	 * @param clan The {@code Clan} object to register.
	 */
	public void registerClan(int castleId, Clan clan)
	{
		if ((clan == null) || ((_registeredClans.get(castleId) != null) && _registeredClans.get(castleId).contains(clan)))
		{
			return;
		}
		
		_registeredClans.putIfAbsent(castleId, new CopyOnWriteArrayList<>());
		_registeredClans.get(castleId).add(clan);
		changeRegistration(castleId, clan.getId(), false);
	}
	
	/**
	 * Registers a {@code Player} as a mercenary for a specific castle.<br>
	 * This method checks if the player meets the minimum level requirements.<br>
	 * It also ensures the player is not already registered for this castle.
	 * @param castleId The unique identifier of the castle.
	 * @param player The {@code Player} object to register as a mercenary.
	 */
	public void registerMerc(int castleId, Player player)
	{
		if ((player == null) || (player.getLevel() < PLAYERMINLEVEL) || ((_registeredMercenaries.get(castleId) != null) && _registeredMercenaries.get(castleId).contains(player.getObjectId())))
		{
			return;
		}
		
		_registeredMercenaries.putIfAbsent(castleId, new CopyOnWriteArrayList<>());
		_registeredMercenaries.get(castleId).add(player.getObjectId());
		changeRegistration(castleId, player.getObjectId(), false);
	}
	
	/**
	 * Removes a specific {@code Clan} from the registration of a castle.<br>
	 * This method updates the internal registry and changes the registration status.
	 * @param castleId The unique identifier for the castle.
	 * @param clan The {@code Clan} object to be removed.
	 */
	public void removeClan(int castleId, Clan clan)
	{
		if ((clan != null) && (_registeredClans.get(castleId) != null) && _registeredClans.get(castleId).remove(clan))
		{
			changeRegistration(castleId, clan.getId(), true);
		}
	}
	
	/**
	 * Removes a mercenary from the registration list of a specific castle.<br>
	 * This method checks if the {@code Player} is currently registered for the given {@code castleId}.<br>
	 * If found, it removes the player and updates their registration status.
	 * @param castleId The unique identifier of the castle.
	 * @param player The {@code Player} object to be removed from the mercenary list.
	 */
	public void removeMerc(int castleId, Player player)
	{
		if ((player != null) && (_registeredMercenaries.get(castleId) != null) && _registeredMercenaries.get(castleId).contains(player.getObjectId()))
		{
			_registeredMercenaries.get(castleId).remove(_registeredMercenaries.get(castleId).indexOf(player.getObjectId()));
			changeRegistration(castleId, player.getObjectId(), true);
		}
	}
	
	/**
	 * Checks if the registration period has ended.<br>
	 * This method returns {@code true} if players can no longer register for territory wars.
	 * @return {@code true} if registration is closed, {@code false} otherwise.
	 */
	public boolean isRegistrationOver()
	{
		return _isRegistrationOver;
	}
	
	/**
	 * Checks if a Territory War is currently active.
	 * @return {@code true} if the war is in progress, {@code false} otherwise.
	 */
	public boolean isTWInProgress()
	{
		return _isTWInProgress;
	}
	
	/**
	 * This method handles the destruction of a territory catapult.<br>
	 * It updates the NPC spawn settings for the specified castle.<br>
	 * It also opens all doors associated with the castle.
	 * @param castleId The unique identifier of the castle to update.
	 */
	public void territoryCatapultDestroyed(int castleId)
	{
		if (_territoryList.get(castleId) != null)
		{
			_territoryList.get(castleId).changeNPCsSpawn(2, false);
		}
		
		for (Door door : CastleManager.getInstance().getCastleById(castleId).getDoors())
		{
			door.openMe();
		}
	}
	
	/**
	 * Spawns a ward NPC and updates ownership between two territories.<br>
	 * This method handles the transfer of a ward from an old owner to a new one.<br>
	 * It also manages skill distribution for clan members based on territory ownership.<br>
	 * If {@code broadcastMessage} is {@code true}, it announces the capture to participants.
	 * @param territoryId The unique identifier for the specific ward being moved.
	 * @param newOwnerId The ID of the territory that will receive the ward.
	 * @param oldOwnerId The ID of the territory that is losing the ward.
	 * @param broadcastMessage Determines if a system message should be sent to players.
	 * @return The spawned {@code Npc} object, or {@code null} if spawning failed.
	 */
	public Npc addTerritoryWard(int territoryId, int newOwnerId, int oldOwnerId, boolean broadcastMessage)
	{
		Npc ret = null;
		final Territory terNew = _territoryList.get(newOwnerId);
		if (terNew != null)
		{
			final TerritoryNPCSpawn ward = terNew.getFreeWardSpawnPlace();
			if (ward != null)
			{
				ward._npcId = territoryId;
				ret = spawnNPC(36491 + territoryId, ward.getLocation());
				ward.setNPC(ret);
				if (!_isTWInProgress && !SPAWN_WARDS_WHEN_TW_IS_NOT_IN_PROGRESS)
				{
					ret.decayMe();
				}
				
				if ((terNew.getOwnerClan() != null) && terNew.getOwnedWardIds().contains(newOwnerId + 80))
				{
					for (int wardId : terNew.getOwnedWardIds())
					{
						final List<SkillLearn> residentialSkills = SkillTreeData.getInstance().getAvailableResidentialSkills(wardId);
						for (SkillLearn s : residentialSkills)
						{
							final Skill sk = SkillData.getInstance().getSkill(s.getSkillId(), s.getSkillLevel());
							if (sk != null)
							{
								for (Player member : terNew.getOwnerClan().getOnlineMembers(0))
								{
									if (!member.isInOlympiadMode())
									{
										member.addSkill(sk, false);
									}
								}
							}
						}
					}
				}
			}
			
			final Territory terOld = _territoryList.get(oldOwnerId);
			if (terOld != null)
			{
				terOld.removeWard(territoryId);
				updateTerritoryData(terOld);
				updateTerritoryData(terNew);
				if (broadcastMessage)
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.CLAN_S1_HAS_SUCCEEDED_IN_CAPTURING_S2_S_TERRITORY_WARD);
					sm.addString(terNew.getOwnerClan().getName());
					sm.addCastleId(territoryId);
					announceToParticipants(sm, 135000, 13500);
				}
				
				if (terOld.getOwnerClan() != null)
				{
					final List<SkillLearn> territorySkills = SkillTreeData.getInstance().getAvailableResidentialSkills(territoryId);
					for (SkillLearn s : territorySkills)
					{
						final Skill sk = SkillData.getInstance().getSkill(s.getSkillId(), s.getSkillLevel());
						if (sk != null)
						{
							for (Player member : terOld.getOwnerClan().getOnlineMembers(0))
							{
								member.removeSkill(sk, false);
							}
						}
					}
					
					if (!terOld.getOwnedWardIds().isEmpty() && !terOld.getOwnedWardIds().contains(oldOwnerId + 80))
					{
						for (int wardId : terOld.getOwnedWardIds())
						{
							final List<SkillLearn> wardSkills = SkillTreeData.getInstance().getAvailableResidentialSkills(wardId);
							for (SkillLearn s : wardSkills)
							{
								final Skill sk = SkillData.getInstance().getSkill(s.getSkillId(), s.getSkillLevel());
								if (sk != null)
								{
									for (Player member : terOld.getOwnerClan().getOnlineMembers(0))
									{
										member.removeSkill(sk, false);
									}
								}
							}
						}
					}
				}
			}
		}
		else
		{
			LOGGER.warning(getClass().getSimpleName() + ": Missing territory for new Ward owner: " + newOwnerId + ";" + territoryId);
		}
		
		return ret;
	}
	
	/**
	 * Retrieves the headquarters flag for a specific clan.<br>
	 * This method checks if the {@code Clan} owns a castle.<br>
	 * If it does, it returns the associated {@code SiegeFlag}.<br>
	 * It returns {@code null} if the clan is not registered to any castle.
	 * @param clan The {@code Clan} object to check.
	 * @return The {@code SiegeFlag} of the headquarters or {@code null}.
	 */
	public SiegeFlag getHQForClan(Clan clan)
	{
		if (clan.getCastleId() > 0)
		{
			return _territoryList.get(clan.getCastleId()).getHQ();
		}
		
		return null;
	}
	
	/**
	 * Retrieves the headquarters for a specific territory.<br>
	 * This method looks up the {@code SiegeFlag} associated with the given ID.
	 * @param territoryId The unique identifier of the territory.
	 * @return The {@code SiegeFlag} representing the headquarters.
	 */
	public SiegeFlag getHQForTerritory(int territoryId)
	{
		return _territoryList.get(territoryId - 80).getHQ();
	}
	
	/**
	 * Sets the headquarters for a specific territory.<br>
	 * This method updates the {@code SiegeFlag} of the territory associated with the provided {@code Clan}.<br>
	 * It only performs the update if the {@code Clan} has a valid castle ID.
	 * @param clan The {@code Clan} object that owns the territory.
	 * @param hq The {@code SiegeFlag} to be set as the new headquarters.
	 */
	public void setHQForClan(Clan clan, SiegeFlag hq)
	{
		if (clan.getCastleId() > 0)
		{
			_territoryList.get(clan.getCastleId()).setHQ(hq);
		}
	}
	
	/**
	 * Assigns a specific {@code SiegeFlag} to a {@code Clan}.<br>
	 * This method updates the internal mapping of clan flags.
	 * @param clan The {@code Clan} object to receive the flag.
	 * @param flag The {@code SiegeFlag} to be assigned to the clan.
	 */
	public void addClanFlag(Clan clan, SiegeFlag flag)
	{
		_clanFlags.put(clan, flag);
	}
	
	/**
	 * Checks if a specific clan has any active flags.<br>
	 * This method looks up the {@code Clan} in the internal flag map.
	 * @param clan The {@code Clan} object to check.
	 * @return {@code true} if the clan has a flag, {@code false} otherwise.
	 */
	public boolean isClanHasFlag(Clan clan)
	{
		return _clanFlags.containsKey(clan);
	}
	
	/**
	 * Retrieves the {@code SiegeFlag} associated with a specific {@code Clan}.<br>
	 * This method looks up the flag from the internal clan flags map.
	 * @param clan The {@code Clan} object to check for a flag.
	 * @return The {@code SiegeFlag} assigned to the clan, or {@code null} if none exists.
	 */
	public SiegeFlag getFlagForClan(Clan clan)
	{
		return _clanFlags.get(clan);
	}
	
	/**
	 * Removes a specific clan from the internal flag collection.<br>
	 * This method updates the list of active flags for the manager.
	 * @param clan The {@code Clan} object to be removed.
	 */
	public void removeClanFlag(Clan clan)
	{
		_clanFlags.remove(clan);
	}
	
	/**
	 * Retrieves all the current territory wards.
	 * @return a {@code Collection} of {@code TerritoryWard} objects.
	 */
	public Collection<TerritoryWard> getAllTerritoryWards()
	{
		return _territoryWards;
	}
	
	/**
	 * Finds the {@code TerritoryWard} associated with a specific castle.<br>
	 * It searches through all registered wards to find a match for the provided ID.
	 * @param castleId The unique identifier of the castle to search for.
	 * @return The matching {@code TerritoryWard} object, or {@code null} if no ward is found.
	 */
	public TerritoryWard getTerritoryWardForOwner(int castleId)
	{
		for (TerritoryWard twWard : _territoryWards)
		{
			if (twWard.getTerritoryId() == castleId)
			{
				return twWard;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a specific {@code TerritoryWard} based on its unique ID.<br>
	 * This method searches through all registered wards to find a match.<br>
	 * It returns {@code null} if no ward with the given ID is found.
	 * @param territoryId The unique identifier of the territory ward to locate.
	 * @return The matching {@code TerritoryWard} object, or {@code null} if not found.
	 */
	public TerritoryWard getTerritoryWard(int territoryId)
	{
		for (TerritoryWard twWard : _territoryWards)
		{
			if (twWard.getTerritoryId() == territoryId)
			{
				return twWard;
			}
		}
		
		return null;
	}
	
	/**
	 * Finds the {@code TerritoryWard} associated with a specific {@code Player}.<br>
	 * It searches through all registered wards to find a match for the player's object ID.
	 * @param player The {@code Player} to search for.
	 * @return The matching {@code TerritoryWard} or {@code null} if no ward is found.
	 */
	public TerritoryWard getTerritoryWard(Player player)
	{
		for (TerritoryWard twWard : _territoryWards)
		{
			if (twWard.playerId == player.getObjectId())
			{
				return twWard;
			}
		}
		
		return null;
	}
	
	/**
	 * Removes a territory ward from a {@code Player}.<br>
	 * Handles the logic for respawning or dropping the ward based on combat status.
	 * @param player The {@code Player} who currently owns the ward.
	 * @param isKilled Whether the player was killed during the process.
	 * @param isSpawnBack Whether the player should be spawned back into position.
	 */
	public void dropCombatFlag(Player player, boolean isKilled, boolean isSpawnBack)
	{
		for (TerritoryWard twWard : _territoryWards)
		{
			if (twWard.playerId == player.getObjectId())
			{
				twWard.dropIt();
				if (_isTWInProgress)
				{
					if (isKilled)
					{
						twWard.spawnMe();
					}
					else if (isSpawnBack)
					{
						twWard.spawnBack();
					}
					else
					{
						for (TerritoryNPCSpawn wardSpawn : _territoryList.get(twWard.getOwnerCastleId()).getOwnedWard())
						{
							if (wardSpawn.getId() == twWard.getTerritoryId())
							{
								wardSpawn.setNPC(wardSpawn.getNpc().getSpawn().doSpawn(false));
								twWard.unSpawnMe();
								twWard.setNpc(wardSpawn.getNpc());
							}
						}
					}
				}
				
				if (isKilled)
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_CHARACTER_THAT_ACQUIRED_S1_S_WARD_HAS_BEEN_KILLED);
					sm.addString(twWard.getNpc().getName().replace(" Ward", ""));
					announceToParticipants(sm, 0, 0);
				}
			}
		}
	}
	
	/**
	 * Awards a quest point to the specified player.<br>
	 * This method updates the internal tracking for territory war points.<br>
	 * It ensures the player exists in the participant map before incrementing their score.
	 * @param player The {@code Player} who will receive the quest point.
	 */
	public void giveTWQuestPoint(Player player)
	{
		_participantPoints.putIfAbsent(player.getObjectId(), new Integer[]
		{
			player.getSiegeSide(),
			0,
			0,
			0,
			0,
			0,
			0
		});
		_participantPoints.get(player.getObjectId())[2]++;
	}
	
	/**
	 * Awards territory war points to the killer or their party members.<br>
	 * This method updates the {@code _participantPoints} map based on the kill type.<br>
	 * It checks for proximity and siege side requirements before awarding points.
	 * @param killer The {@code Player} who performed the action.
	 * @param victimSide The side identifier of the victim.
	 * @param type The specific point category to increment.
	 */
	public void giveTWPoint(Player killer, int victimSide, int type)
	{
		if (victimSide == 0)
		{
			return;
		}
		
		if ((killer.getParty() != null) && (type < 5))
		{
			for (Player pl : killer.getParty().getMembers())
			{
				if ((pl.getSiegeSide() == victimSide) || (pl.getSiegeSide() == 0) || !LocationUtil.checkIfInRange(2000, killer, pl, false))
				{
					continue;
				}
				
				_participantPoints.putIfAbsent(pl.getObjectId(), new Integer[]
				{
					pl.getSiegeSide(),
					0,
					0,
					0,
					0,
					0,
					0
				});
				_participantPoints.get(pl.getObjectId())[type]++;
			}
		}
		else
		{
			if ((killer.getSiegeSide() == victimSide) || (killer.getSiegeSide() == 0))
			{
				return;
			}
			
			_participantPoints.putIfAbsent(killer.getObjectId(), new Integer[]
			{
				killer.getSiegeSide(),
				0,
				0,
				0,
				0,
				0,
				0
			});
			_participantPoints.get(killer.getObjectId())[type]++;
		}
	}
	
	/**
	 * Calculates the rewards for a player based on their participation points.<br>
	 * The method checks if the player has been online for at least 10 minutes to qualify for rewards.<br>
	 * It computes badges from kills, quests, and territory objectives.
	 * @param player The {@code Player} object whose rewards are being calculated.
	 * @return An {@code int[]} array where the first element is the base reward and the second is the total badges.
	 */
	public int[] calcReward(Player player)
	{
		if (_participantPoints.containsKey(player.getObjectId()))
		{
			final int[] reward = new int[2];
			final Integer[] temp = _participantPoints.get(player.getObjectId());
			reward[0] = temp[0];
			reward[1] = 0;
			
			// Players must be online for at least 10 minutes to receive rewards, which also prevents duplicate claims.
			if (temp[6] < 10)
			{
				return reward;
			}
			
			reward[1] += (temp[6] > 70 ? 7 : (int) (temp[6] * 0.1));
			
			// badges for player Quests
			reward[1] += temp[2] * 7;
			
			// badges for player Kills
			if (temp[1] < 50)
			{
				reward[1] += temp[1] * 0.1;
			}
			else if (temp[1] < 120)
			{
				reward[1] += (5 + ((temp[1] - 50) / 14));
			}
			else
			{
				reward[1] += 10;
			}
			
			// badges for territory npcs
			reward[1] += temp[3];
			
			// badges for territory catapults
			reward[1] += temp[4] * 2;
			
			// badges for territory Wards
			reward[1] += (temp[5] > 0 ? 5 : 0);
			
			// badges for territory quest done
			reward[1] += Math.min(_territoryList.get(temp[0] - 80).getQuestDone()[0], 10);
			reward[1] += _territoryList.get(temp[0] - 80).getQuestDone()[1];
			reward[1] += _territoryList.get(temp[0] - 80).getOwnedWardIds().size();
			return reward;
		}
		
		return new int[]
		{
			0,
			0
		};
	}
	
	/**
	 * Sends debug information about rewards and points to the player.<br>
	 * It displays personal statistics like kills and online time.<br>
	 * It also shows specific territory job progress if available.
	 * @param player The {@code Player} who will receive the debug messages.
	 */
	public void debugReward(Player player)
	{
		player.sendMessage("Registred TerrId: " + player.getSiegeSide());
		if (_participantPoints.containsKey(player.getObjectId()))
		{
			final Integer[] temp = _participantPoints.get(player.getObjectId());
			player.sendMessage("TerrId: " + temp[0]);
			player.sendMessage("PcKill: " + temp[1]);
			player.sendMessage("PcQuests: " + temp[2]);
			player.sendMessage("npcKill: " + temp[3]);
			player.sendMessage("CatatKill: " + temp[4]);
			player.sendMessage("WardKill: " + temp[5]);
			player.sendMessage("onlineTime: " + temp[6]);
		}
		else
		{
			player.sendMessage("No points for you!");
		}
		
		if (_territoryList.containsKey(player.getSiegeSide() - 80))
		{
			player.sendMessage("Your Territory's jobs:");
			player.sendMessage("npcKill: " + _territoryList.get(player.getSiegeSide() - 80).getQuestDone()[0]);
			player.sendMessage("WardCaptured: " + _territoryList.get(player.getSiegeSide() - 80).getQuestDone()[1]);
		}
	}
	
	/**
	 * Resets the participant points for a specific player.<br>
	 * This method sets the sixth index of the point array to {@code 0}.<br>
	 * It only performs this action if the player is currently in the participants map.
	 * @param player The {@code Player} whose rewards need to be reset.
	 */
	public void resetReward(Player player)
	{
		if (_participantPoints.containsKey(player.getObjectId()))
		{
			_participantPoints.get(player.getObjectId())[6] = 0;
		}
	}
	
	/**
	 * Creates and spawns a new {@code Npc} at the specified location.<br>
	 * This method initializes a single spawn instance based on the provided ID.<br>
	 * It returns the created {@code Npc} object or {@code null} if an error occurs.
	 * @param npcId The unique identifier for the NPC to be spawned.
	 * @param loc The {@code Location} where the NPC will appear.
	 * @return The spawned {@code Npc} instance, or {@code null} if spawning fails.
	 */
	public Npc spawnNPC(int npcId, Location loc)
	{
		try
		{
			final Spawn spawnDat = new Spawn(npcId);
			spawnDat.setAmount(1);
			spawnDat.setXYZ(loc);
			spawnDat.setHeading(loc.getHeading());
			spawnDat.stopRespawn();
			return spawnDat.doSpawn(false);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": " + e.getMessage(), e);
		}
		
		return null;
	}
	
	/**
	 * Updates the registration status for a specific object in a territory.<br>
	 * This method performs an {@code INSERT} or {@code DELETE} operation based on the provided boolean.
	 * @param castleId The unique identifier of the castle.
	 * @param objId The unique identifier of the object to register or remove.
	 * @param delete Set to {@code true} to remove the registration, or {@code false} to add it.
	 */
	private void changeRegistration(int castleId, int objId, boolean delete)
	{
		final String query = delete ? DELETE : INSERT;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(query))
		{
			ps.setInt(1, castleId);
			ps.setInt(2, objId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: Territory War registration: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Updates the owned ward IDs in the database for a specific territory.<br>
	 * This method builds a semicolon-separated string of all ward IDs.<br>
	 * It then executes an {@code UPDATE} query on the territories table.<br>
	 * Any exceptions during the database operation are logged as warnings.
	 * @param ter The {@code Territory} object containing the data to update.
	 */
	private void updateTerritoryData(Territory ter)
	{
		final StringBuilder wardList = new StringBuilder();
		for (int i : ter.getOwnedWardIds())
		{
			wardList.append(i + ";");
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE territories SET ownedWardIds=? WHERE territoryId=?"))
		{
			ps.setString(1, wardList.toString());
			ps.setInt(2, ter.getTerritoryId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: Territory Data update: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Loads the territory war configuration and data from files and the database.<br>
	 * It reads siege settings from the config file.<br>
	 * It populates spawn lists, territories, and registrations from the database.
	 */
	private void load()
	{
		final ConfigReader territoryWarConfig = new ConfigReader(TW_CONFIG_FILE);
		
		// Siege configurations.
		DEFENDERMAXCLANS = territoryWarConfig.getInt("DefenderMaxClans", 500);
		DEFENDERMAXPLAYERS = territoryWarConfig.getInt("DefenderMaxPlayers", 500);
		CLANMINLEVEL = territoryWarConfig.getInt("ClanMinLevel", 0);
		PLAYERMINLEVEL = territoryWarConfig.getInt("PlayerMinLevel", 40);
		WARLENGTH = territoryWarConfig.getLong("WarLength", 120) * 60000;
		PLAYER_WITH_WARD_CAN_BE_KILLED_IN_PEACEZONE = territoryWarConfig.getBoolean("PlayerWithWardCanBeKilledInPeaceZone", false);
		SPAWN_WARDS_WHEN_TW_IS_NOT_IN_PROGRESS = territoryWarConfig.getBoolean("SpawnWardsWhenTWIsNotInProgress", false);
		RETURN_WARDS_WHEN_TW_STARTS = territoryWarConfig.getBoolean("ReturnWardsWhenTWStarts", false);
		MINTWBADGEFORNOBLESS = territoryWarConfig.getInt("MinTerritoryBadgeForNobless", 100);
		MINTWBADGEFORSTRIDERS = territoryWarConfig.getInt("MinTerritoryBadgeForStriders", 50);
		MINTWBADGEFORBIGSTRIDER = territoryWarConfig.getInt("MinTerritoryBadgeForBigStrider", 80);
		
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * FROM territory_spawnlist"))
		{
			while (rs.next())
			{
				final int castleId = rs.getInt("castleId");
				final int npcId = rs.getInt("npcId");
				final Location loc = new Location(rs.getInt("x"), rs.getInt("y"), rs.getInt("z"), rs.getInt("heading"));
				final int spawnType = rs.getInt("spawnType");
				_territoryList.computeIfAbsent(castleId, k -> new Territory(castleId));
				
				switch (spawnType)
				{
					case 0: // town npcs
					case 1: // fortress npcs
					case 2: // castle npcs
					{
						_territoryList.get(castleId).getSpawnList().add(new TerritoryNPCSpawn(castleId, loc, npcId, spawnType, null));
						break;
					}
					case 3: // ward spawns
					{
						_territoryList.get(castleId).addWardSpawnPlace(loc);
						break;
					}
					default:
					{
						LOGGER.warning(getClass().getSimpleName() + ": Unknown npc type for " + rs.getInt("id"));
						break;
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": SpawnList error: " + e.getMessage(), e);
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * FROM territories"))
		{
			while (rs.next())
			{
				final int castleId = rs.getInt("castleId");
				final int fortId = rs.getInt("fortId");
				final String ownedWardIds = rs.getString("OwnedWardIds");
				final Territory t = _territoryList.get(castleId);
				if (t != null)
				{
					t._fortId = fortId;
					if (CastleManager.getInstance().getCastleById(castleId).getOwnerId() > 0)
					{
						t.setOwnerClan(ClanTable.getInstance().getClan(CastleManager.getInstance().getCastleById(castleId).getOwnerId()));
						t.changeNPCsSpawn(0, true);
					}
					
					if (!ownedWardIds.isEmpty())
					{
						for (String wardId : ownedWardIds.split(";"))
						{
							if (Integer.parseInt(wardId) > 0)
							{
								addTerritoryWard(Integer.parseInt(wardId), castleId, 0, false);
							}
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": territory list error(): " + e.getMessage(), e);
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * FROM territory_registrations"))
		{
			while (rs.next())
			{
				final int castleId = rs.getInt("castleId");
				final int registeredId = rs.getInt("registeredId");
				if (ClanTable.getInstance().getClan(registeredId) != null)
				{
					if (_registeredClans.get(castleId) == null)
					{
						_registeredClans.putIfAbsent(castleId, new CopyOnWriteArrayList<>());
					}
					
					_registeredClans.get(castleId).add(ClanTable.getInstance().getClan(registeredId));
				}
				else
				{
					if (_registeredMercenaries.get(castleId) == null)
					{
						_registeredMercenaries.put(castleId, new CopyOnWriteArrayList<>());
					}
					
					_registeredMercenaries.get(castleId).add(registeredId);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": registration list error: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Starts the territory war event.<br>
	 * This method initializes all active territories and their associated castles or forts.<br>
	 * It updates zone statuses, spawns necessary NPCs, and resets quest progress.<br>
	 * Finally, it broadcasts a message to all online players.
	 */
	protected void startTerritoryWar()
	{
		if (_territoryList == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": TerritoryList is NULL!");
			return;
		}
		
		final List<Territory> activeTerritoryList = new ArrayList<>();
		for (Territory t : _territoryList.values())
		{
			final Castle castle = CastleManager.getInstance().getCastleById(t.getCastleId());
			if (castle != null)
			{
				if (castle.getOwnerId() > 0)
				{
					activeTerritoryList.add(t);
				}
			}
			else
			{
				LOGGER.warning(getClass().getSimpleName() + ": Castle missing! CastleId: " + t.getCastleId());
			}
		}
		
		if (activeTerritoryList.size() < 2)
		{
			return;
		}
		
		_isTWInProgress = true;
		updatePlayerTWStateFlags(false);
		
		// teleportPlayer(Siege.TeleportWhoType.Attacker, MapRegionTable.TeleportWhereType.Town); // Teleport to the closest town
		for (Territory t : activeTerritoryList)
		{
			final Castle castle = CastleManager.getInstance().getCastleById(t.getCastleId());
			final Fort fort = FortManager.getInstance().getFortById(t.getFortId());
			
			// spawnControlTower(t.getCastleId()); // Spawn control tower
			if (castle != null)
			{
				t.changeNPCsSpawn(2, true);
				castle.restoreDoors(); // Restore castle doors.
				castle.getZone().setSiegeInstance(this);
				castle.getZone().setActive(true);
				castle.getZone().updateZoneStatusForCharactersInside();
			}
			else
			{
				LOGGER.warning(getClass().getSimpleName() + ": Castle missing! CastleId: " + t.getCastleId());
			}
			
			if (fort != null)
			{
				t.changeNPCsSpawn(1, true);
				fort.resetDoors(); // Spawn door
				fort.getZone().setSiegeInstance(this);
				fort.getZone().setActive(true);
				fort.getZone().updateZoneStatusForCharactersInside();
			}
			else
			{
				LOGGER.warning(getClass().getSimpleName() + ": Fort missing! FortId: " + t.getFortId());
			}
			
			for (TerritoryNPCSpawn ward : t.getOwnedWard())
			{
				if ((ward.getNpc() != null) && (t.getOwnerClan() != null))
				{
					if (!ward.getNpc().isSpawned())
					{
						ward.setNPC(ward.getNpc().getSpawn().doSpawn(false));
					}
					
					_territoryWards.add(new TerritoryWard(ward.getId(), ward.getLocation().getX(), ward.getLocation().getY(), ward.getLocation().getZ(), 0, ward.getId() + 13479, t.getCastleId(), ward.getNpc()));
				}
			}
			
			t.getQuestDone()[0] = 0; // killed npc
			t.getQuestDone()[1] = 0; // captured wards
		}
		
		_participantPoints.clear();
		
		if (RETURN_WARDS_WHEN_TW_STARTS)
		{
			for (TerritoryWard ward : _territoryWards)
			{
				if (ward.getOwnerCastleId() != (ward.getTerritoryId() - 80))
				{
					ward.unSpawnMe();
					ward.setNpc(addTerritoryWard(ward.getTerritoryId(), ward.getTerritoryId() - 80, ward.getOwnerCastleId(), false));
					ward.setOwnerCastleId(ward.getTerritoryId() - 80);
				}
			}
		}
		
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.TERRITORY_WAR_HAS_BEGUN));
	}
	
	/**
	 * Ends the current territory war and resets the game state.<br>
	 * This method updates player flags, removes siege wards, and restores castle zones.<br>
	 * It also clears clan flags and notifies all online players that the war has finished.
	 */
	protected void endTerritoryWar()
	{
		_isTWInProgress = false;
		if (_territoryList == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": TerritoryList is NULL!");
			return;
		}
		
		final List<Territory> activeTerritoryList = new ArrayList<>();
		for (Territory t : _territoryList.values())
		{
			final Castle castle = CastleManager.getInstance().getCastleById(t.getCastleId());
			if (castle != null)
			{
				if (castle.getOwnerId() > 0)
				{
					activeTerritoryList.add(t);
				}
			}
			else
			{
				LOGGER.warning(getClass().getSimpleName() + ": Castle missing! CastleId: " + t.getCastleId());
			}
		}
		
		updatePlayerTWStateFlags(true);
		
		for (TerritoryWard twWard : _territoryWards)
		{
			twWard.unSpawnMe();
		}
		
		_territoryWards.clear();
		
		// teleportPlayer(Siege.TeleportWhoType.Attacker, MapRegionTable.TeleportWhereType.Town); // Teleport to the closest town
		if (activeTerritoryList.size() > 1)
		{
			for (Territory t : activeTerritoryList)
			{
				final Castle castle = CastleManager.getInstance().getCastleById(t.getCastleId());
				final Fort fort = FortManager.getInstance().getFortById(t.getFortId());
				if (castle != null)
				{
					castle.restoreDoors(); // Restore castle doors.
					t.changeNPCsSpawn(2, false);
					castle.getZone().setActive(false);
					castle.getZone().updateZoneStatusForCharactersInside();
					castle.getZone().setSiegeInstance(null);
				}
				else
				{
					LOGGER.warning(getClass().getSimpleName() + ": Castle missing! CastleId: " + t.getCastleId());
				}
				
				if (fort != null)
				{
					t.changeNPCsSpawn(1, false);
					fort.getZone().setActive(false);
					fort.getZone().updateZoneStatusForCharactersInside();
					fort.getZone().setSiegeInstance(null);
				}
				else
				{
					LOGGER.warning(getClass().getSimpleName() + ": Fort missing! FortId: " + t.getFortId());
				}
				
				if (t.getHQ() != null)
				{
					t.getHQ().deleteMe();
				}
				
				for (TerritoryNPCSpawn ward : t.getOwnedWard())
				{
					if (ward.getNpc() != null)
					{
						if (!ward.getNpc().isSpawned() && SPAWN_WARDS_WHEN_TW_IS_NOT_IN_PROGRESS)
						{
							ward.setNPC(ward.getNpc().getSpawn().doSpawn(false));
						}
						else if (ward.getNpc().isSpawned() && !SPAWN_WARDS_WHEN_TW_IS_NOT_IN_PROGRESS)
						{
							ward.getNpc().decayMe();
						}
					}
				}
			}
		}
		
		for (SiegeFlag flag : _clanFlags.values())
		{
			flag.deleteMe();
		}
		
		_clanFlags.clear();
		
		for (Integer castleId : _registeredClans.keySet())
		{
			for (Clan clan : _registeredClans.get(castleId))
			{
				changeRegistration(castleId, clan.getId(), true);
			}
		}
		
		for (Integer castleId : _registeredMercenaries.keySet())
		{
			for (Integer pl_objId : _registeredMercenaries.get(castleId))
			{
				changeRegistration(castleId, pl_objId, true);
			}
		}
		
		// Change next TW date.
		setNextTWDate();
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.TERRITORY_WAR_HAS_ENDED));
	}
	
	/**
	 * Updates the next Territory War start time in the global variables.<br>
	 * This method checks if a future date is already set.<br>
	 * If no valid future date exists, it calculates the next upcoming weekend based on castle ownership.<br>
	 * It then updates the {@code TWStartTimeInMillis} value.
	 */
	public void setNextTWDate()
	{
		final Calendar cal = Calendar.getInstance();
		final long nextSiegeDate = GlobalVariablesManager.getInstance().getLong(GLOBAL_VARIABLE, 0);
		if (nextSiegeDate > System.currentTimeMillis())
		{
			cal.setTimeInMillis(nextSiegeDate);
		}
		else
		{
			// Let's check if territory war date was in the past.
			if (cal.before(Calendar.getInstance()))
			{
				cal.setTimeInMillis(System.currentTimeMillis());
			}
			
			final boolean hasOwnedCastle = CastleManager.getInstance().hasOwnedCastle();
			cal.set(Calendar.DAY_OF_WEEK, hasOwnedCastle ? Calendar.SATURDAY : Calendar.SUNDAY);
			cal.set(Calendar.HOUR_OF_DAY, hasOwnedCastle ? 20 : 22);
			cal.set(Calendar.MINUTE, 0);
			cal.set(Calendar.SECOND, 0);
			if (cal.before(Calendar.getInstance()))
			{
				cal.add(Calendar.WEEK_OF_YEAR, 2);
			}
			
			GlobalVariablesManager.getInstance().set(GLOBAL_VARIABLE, cal.getTimeInMillis());
		}
		
		setTWStartTimeInMillis(cal.getTimeInMillis());
	}
	
	/**
	 * Updates the Territory War state flags for all registered players.<br>
	 * This method handles siege states and sides for clans, mercenaries, and territory owners.
	 * @param clear If {@code true}, it resets the player states to default values. If {@code false}, it assigns the correct siege side based on their registration.
	 */
	protected void updatePlayerTWStateFlags(boolean clear)
	{
		final Quest twQuest = ScriptManager.getInstance().getScript(qn);
		if (twQuest != null)
		{
			twQuest.setOnEnterWorld(_isTWInProgress);
		}
		
		for (int castleId : _registeredClans.keySet())
		{
			for (Clan clan : _registeredClans.get(castleId))
			{
				for (Player player : clan.getOnlineMembers(0))
				{
					if (clear)
					{
						player.setSiegeState((byte) 0);
						if (!_isTWChannelOpen)
						{
							player.setSiegeSide(0);
						}
					}
					else
					{
						if ((player.getLevel() < PLAYERMINLEVEL) || (player.getPlayerClass().level() < 2))
						{
							continue;
						}
						
						if (_isTWInProgress)
						{
							player.setSiegeState((byte) 1);
						}
						
						player.setSiegeSide(80 + castleId);
					}
					
					player.broadcastUserInfo();
				}
			}
		}
		
		for (int castleId : _registeredMercenaries.keySet())
		{
			for (int objId : _registeredMercenaries.get(castleId))
			{
				final Player player = World.getPlayer(objId);
				if (player == null)
				{
					continue;
				}
				
				if (clear)
				{
					player.setSiegeState((byte) 0);
					if (!_isTWChannelOpen)
					{
						player.setSiegeSide(0);
					}
				}
				else
				{
					if (_isTWInProgress)
					{
						player.setSiegeState((byte) 1);
					}
					
					player.setSiegeSide(80 + castleId);
				}
				
				player.broadcastUserInfo();
			}
		}
		
		for (Territory terr : _territoryList.values())
		{
			if (terr.getOwnerClan() != null)
			{
				for (Player player : terr.getOwnerClan().getOnlineMembers(0))
				{
					if (player == null)
					{
						continue;
					}
					
					if (clear)
					{
						player.setSiegeState((byte) 0);
						if (!_isTWChannelOpen)
						{
							player.setSiegeSide(0);
						}
					}
					else
					{
						if ((player.getLevel() < PLAYERMINLEVEL) || (player.getPlayerClass().level() < 2))
						{
							continue;
						}
						
						if (_isTWInProgress)
						{
							player.setSiegeState((byte) 1);
						}
						
						player.setSiegeSide(80 + terr.getCastleId());
					}
					
					player.broadcastUserInfo();
				}
			}
		}
	}
	
	protected class RewardOnlineParticipants implements Runnable
	{
		@Override
		public void run()
		{
			if (_isTWInProgress)
			{
				for (Player player : World.getPlayers())
				{
					if ((player != null) && (player.getSiegeSide() > 0))
					{
						giveTWPoint(player, 1000, 6);
					}
				}
			}
			else
			{
				_scheduledRewardOnlineTask.cancel(false);
			}
		}
	}
	
	protected class ScheduleStartTWTask implements Runnable
	{
		private final Logger LOGGER = Logger.getLogger(ScheduleStartTWTask.class.getName());
		
		@Override
		public void run()
		{
			_scheduledStartTWTask.cancel(false);
			try
			{
				final long timeRemaining = _startTWDate.getTimeInMillis() - System.currentTimeMillis();
				if (timeRemaining > 7200000)
				{
					_isRegistrationOver = false;
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining - 7200000); // Prepare task for 2h before TW start to end registration
				}
				else if ((timeRemaining <= 7200000) && (timeRemaining > 1200000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_REQUEST_PERIOD_HAS_ENDED);
					World.broadcastToAllOnlinePlayers(sm);
					_isRegistrationOver = true;
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining - 1200000); // Prepare task for 20 mins left before TW start.
				}
				else if ((timeRemaining <= 1200000) && (timeRemaining > 600000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_WILL_BEGIN_IN_20_MINUTES_TERRITORY_RELATED_FUNCTIONS_I_E_BATTLEFIELD_CHANNEL_DISGUISE_SCROLLS_TRANSFORMATIONS_ETC_CAN_NOW_BE_USED);
					World.broadcastToAllOnlinePlayers(sm);
					_isTWChannelOpen = true;
					_isRegistrationOver = true;
					updatePlayerTWStateFlags(false);
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining - 600000); // Prepare task for 10 mins left before TW start.
				}
				else if ((timeRemaining <= 600000) && (timeRemaining > 300000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_BEGINS_IN_10_MINUTES);
					World.broadcastToAllOnlinePlayers(sm);
					_isTWChannelOpen = true;
					_isRegistrationOver = true;
					updatePlayerTWStateFlags(false);
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining - 300000); // Prepare task for 5 mins left before TW start.
				}
				else if ((timeRemaining <= 300000) && (timeRemaining > 60000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_BEGINS_IN_5_MINUTES);
					World.broadcastToAllOnlinePlayers(sm);
					_isTWChannelOpen = true;
					_isRegistrationOver = true;
					updatePlayerTWStateFlags(false);
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining - 60000); // Prepare task for 1 min left before TW start.
				}
				else if ((timeRemaining <= 60000) && (timeRemaining > 0))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_BEGINS_IN_1_MINUTE);
					World.broadcastToAllOnlinePlayers(sm);
					_isTWChannelOpen = true;
					_isRegistrationOver = true;
					updatePlayerTWStateFlags(false);
					_scheduledStartTWTask = ThreadPool.schedule(new ScheduleStartTWTask(), timeRemaining); // Prepare task for TW start.
				}
				else if ((timeRemaining + WARLENGTH) > 0)
				{
					_isTWChannelOpen = true;
					_isRegistrationOver = true;
					startTerritoryWar();
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), 1000); // Prepare task for TW end.
					_scheduledRewardOnlineTask = ThreadPool.scheduleAtFixedRate(new RewardOnlineParticipants(), 60000, 60000);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "", e);
			}
		}
	}
	
	private class ScheduleEndTWTask implements Runnable
	{
		private final Logger LOGGER = Logger.getLogger(ScheduleEndTWTask.class.getName());
		
		protected ScheduleEndTWTask()
		{
		}
		
		@Override
		public void run()
		{
			try
			{
				_scheduledEndTWTask.cancel(false);
				final long timeRemaining = (_startTWDate.getTimeInMillis() + WARLENGTH) - System.currentTimeMillis();
				if (timeRemaining > 3600000)
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_WILL_END_IN_S1_HOUR_S);
					sm.addInt(2);
					announceToParticipants(sm, 0, 0);
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), timeRemaining - 3600000); // Prepare task for 1 hr left.
				}
				else if ((timeRemaining <= 3600000) && (timeRemaining > 600000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_WILL_END_IN_S1_MINUTE_S);
					sm.addInt((int) (timeRemaining / 60000));
					announceToParticipants(sm, 0, 0);
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), timeRemaining - 600000); // Prepare task for 10 minute left.
				}
				else if ((timeRemaining <= 600000) && (timeRemaining > 300000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_WILL_END_IN_S1_MINUTE_S);
					sm.addInt((int) (timeRemaining / 60000));
					announceToParticipants(sm, 0, 0);
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), timeRemaining - 300000); // Prepare task for 5 minute left.
				}
				else if ((timeRemaining <= 300000) && (timeRemaining > 10000))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.THE_TERRITORY_WAR_WILL_END_IN_S1_MINUTE_S);
					sm.addInt((int) (timeRemaining / 60000));
					announceToParticipants(sm, 0, 0);
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), timeRemaining - 10000); // Prepare task for 10 seconds count down
				}
				else if ((timeRemaining <= 10000) && (timeRemaining > 0))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_SECOND_S_TO_THE_END_OF_TERRITORY_WAR);
					sm.addInt((int) (timeRemaining / 1000));
					announceToParticipants(sm, 0, 0);
					_scheduledEndTWTask = ThreadPool.schedule(new ScheduleEndTWTask(), timeRemaining); // Prepare task for second count down
				}
				else
				{
					endTerritoryWar();
					// _scheduledStartTWTask = ThreadPoolManager.schedule(new ScheduleStartTWTask(), 1000);
					ThreadPool.schedule(new closeTerritoryChannelTask(), 600000);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "", e);
			}
		}
	}
	
	private class closeTerritoryChannelTask implements Runnable
	{
		public closeTerritoryChannelTask()
		{
		}
		
		@Override
		public void run()
		{
			_isTWChannelOpen = false;
			_disguisedPlayers.clear();
			updatePlayerTWStateFlags(true);
		}
	}
	
	/**
	 * Sends a {@code ServerPacket} to all relevant participants.<br>
	 * This includes members of clans that own territories.<br>
	 * It also sends the packet to all registered clans and their online members.<br>
	 * Finally, it broadcasts to all registered mercenaries.<br>
	 * If either {@code exp} or {@code sp} is greater than {@code 0}, these values are added to each participant.
	 * @param sm The {@code ServerPacket} to be sent to the participants.
	 * @param exp The amount of experience to add to each participant.
	 * @param sp The amount of skill points to add to each participant.
	 */
	public void announceToParticipants(ServerPacket sm, int exp, int sp)
	{
		// broadcast to clan members
		for (Territory ter : _territoryList.values())
		{
			if (ter.getOwnerClan() != null)
			{
				for (Player member : ter.getOwnerClan().getOnlineMembers(0))
				{
					member.sendPacket(sm);
					if ((exp > 0) || (sp > 0))
					{
						member.addExpAndSp(exp, sp);
					}
				}
			}
		}
		
		for (List<Clan> list : _registeredClans.values())
		{
			for (Clan c : list)
			{
				for (Player member : c.getOnlineMembers(0))
				{
					member.sendPacket(sm);
					if ((exp > 0) || (sp > 0))
					{
						member.addExpAndSp(exp, sp);
					}
				}
			}
		}
		
		// broadcast to mercenaries
		for (List<Integer> list : _registeredMercenaries.values())
		{
			for (int objId : list)
			{
				final Player player = World.getPlayer(objId);
				if ((player != null) && ((player.getClan() == null) || !checkIsRegistered(-1, player.getClan())))
				{
					player.sendPacket(sm);
					if ((exp > 0) || (sp > 0))
					{
						player.addExpAndSp(exp, sp);
					}
				}
			}
		}
	}
	
	public static class TerritoryNPCSpawn
	{
		private final Location _location;
		protected int _npcId;
		private final int _castleId;
		private final int _type;
		private Npc _npc;
		
		public TerritoryNPCSpawn(int castleId, Location loc, int npcId, int type, Npc npc)
		{
			_castleId = castleId;
			_location = loc;
			_npcId = npcId;
			_type = type;
			_npc = npc;
		}
		
		public int getCastleId()
		{
			return _castleId;
		}
		
		/**
		 * Gets the NPC ID.
		 * @return the NPC ID
		 */
		public int getId()
		{
			return _npcId;
		}
		
		public int getType()
		{
			return _type;
		}
		
		public void setNPC(Npc npc)
		{
			if (_npc != null)
			{
				_npc.deleteMe();
			}
			
			_npc = npc;
		}
		
		public Npc getNpc()
		{
			return _npc;
		}
		
		public Location getLocation()
		{
			return _location;
		}
	}
	
	public class Territory
	{
		private final Logger LOGGER = Logger.getLogger(Territory.class.getName());
		
		private final int _territoryId;
		private final int _castleId; // territory Castle
		protected int _fortId; // territory Fortress
		private Clan _ownerClan;
		private final List<TerritoryNPCSpawn> _spawnList = new ArrayList<>();
		private final TerritoryNPCSpawn[] _territoryWardSpawnPlaces;
		private boolean _isInProgress = false;
		private SiegeFlag _territoryHQ = null;
		private final int[] _questDone;
		
		public Territory(int castleId)
		{
			_castleId = castleId;
			_territoryId = castleId + 80;
			_territoryWardSpawnPlaces = new TerritoryNPCSpawn[9];
			_questDone = new int[2];
		}
		
		protected void addWardSpawnPlace(Location loc)
		{
			for (int i = 0; i < _territoryWardSpawnPlaces.length; i++)
			{
				if (_territoryWardSpawnPlaces[i] == null)
				{
					_territoryWardSpawnPlaces[i] = new TerritoryNPCSpawn(_castleId, loc, 0, 4, null);
					return;
				}
			}
		}
		
		protected TerritoryNPCSpawn getFreeWardSpawnPlace()
		{
			for (TerritoryNPCSpawn _territoryWardSpawnPlace : _territoryWardSpawnPlaces)
			{
				if ((_territoryWardSpawnPlace != null) && (_territoryWardSpawnPlace.getNpc() == null))
				{
					return _territoryWardSpawnPlace;
				}
			}
			
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": no free Ward spawn found for territory: " + _territoryId);
			for (int i = 0; i < _territoryWardSpawnPlaces.length; i++)
			{
				if (_territoryWardSpawnPlaces[i] == null)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": territory ward spawn place " + i + " is null!");
				}
				else if (_territoryWardSpawnPlaces[i].getNpc() != null)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": territory ward spawn place " + i + " has npc name: " + _territoryWardSpawnPlaces[i].getNpc().getName());
				}
				else
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": territory ward spawn place " + i + " is empty!");
				}
			}
			
			return null;
		}
		
		public List<TerritoryNPCSpawn> getSpawnList()
		{
			return _spawnList;
		}
		
		protected void changeNPCsSpawn(int type, boolean isSpawn)
		{
			if ((type < 0) || (type > 3))
			{
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": wrong type(" + type + ") for NPCs spawn change!");
				return;
			}
			
			for (TerritoryNPCSpawn twSpawn : _spawnList)
			{
				if (twSpawn.getType() != type)
				{
					continue;
				}
				
				if (isSpawn)
				{
					twSpawn.setNPC(spawnNPC(twSpawn.getId(), twSpawn.getLocation()));
				}
				else
				{
					final Npc npc = twSpawn.getNpc();
					if ((npc != null) && !npc.isDead())
					{
						npc.deleteMe();
					}
					
					twSpawn.setNPC(null);
				}
			}
		}
		
		protected void removeWard(int wardId)
		{
			for (TerritoryNPCSpawn wardSpawn : _territoryWardSpawnPlaces)
			{
				if (wardSpawn.getId() == wardId)
				{
					wardSpawn.getNpc().deleteMe();
					wardSpawn.setNPC(null);
					wardSpawn._npcId = 0;
					return;
				}
			}
			
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Can't delete wardId: " + wardId + " for territory: " + _territoryId);
		}
		
		public int getTerritoryId()
		{
			return _territoryId;
		}
		
		public int getCastleId()
		{
			return _castleId;
		}
		
		public int getFortId()
		{
			return _fortId;
		}
		
		public Clan getOwnerClan()
		{
			return _ownerClan;
		}
		
		public void setOwnerClan(Clan newOwner)
		{
			_ownerClan = newOwner;
		}
		
		public void setHQ(SiegeFlag hq)
		{
			_territoryHQ = hq;
		}
		
		public SiegeFlag getHQ()
		{
			return _territoryHQ;
		}
		
		public TerritoryNPCSpawn[] getOwnedWard()
		{
			return _territoryWardSpawnPlaces;
		}
		
		public int[] getQuestDone()
		{
			return _questDone;
		}
		
		public List<Integer> getOwnedWardIds()
		{
			final List<Integer> ret = new ArrayList<>();
			for (TerritoryNPCSpawn wardSpawn : _territoryWardSpawnPlaces)
			{
				if (wardSpawn.getId() > 0)
				{
					ret.add(wardSpawn.getId());
				}
			}
			
			return ret;
		}
		
		public boolean isInProgress()
		{
			return _isInProgress;
		}
		
		public void setInProgress(boolean value)
		{
			_isInProgress = value;
		}
	}
	
	/**
	 * Starts the siege event process.<br>
	 * This method is currently not implemented and will throw an {@code UnsupportedOperationException}.
	 */
	@Override
	public void startSiege()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Ends the current siege event.<br>
	 * This method stops all active siege activities.<br>
	 * It currently throws an {@code UnsupportedOperationException}.
	 */
	@Override
	public void endSiege()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the {@code SiegeClan} associated with a specific clan ID.<br>
	 * This method is currently not implemented and will throw an exception.
	 * @param clanId The unique identifier of the clan to look up.
	 * @return The {@code SiegeClan} object for the given ID.
	 */
	@Override
	public SiegeClan getAttackerClan(int clanId)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the {@code SiegeClan} associated with a specific {@code Clan}.<br>
	 * This method is currently not implemented.
	 * @param clan The {@code Clan} to check for an attacking status.
	 * @return The {@code SiegeClan} of the attacker, or {@code null} if none exists.
	 */
	@Override
	public SiegeClan getAttackerClan(Clan clan)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the list of clans currently attacking.<br>
	 * This method is not yet implemented and will throw an exception if called.
	 * @return a {@code List} of {@code SiegeClan} objects.
	 */
	@Override
	public List<SiegeClan> getAttackerClans()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves a list of all players currently attacking within the zone.<br>
	 * This method is not yet implemented and will throw an exception if called.
	 * @return a {@code List} of {@code Player} objects.
	 */
	@Override
	public List<Player> getAttackersInZone()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Checks if the provided {@code Clan} is currently an attacker.<br>
	 * This method is not yet implemented and will throw an exception.
	 * @param clan The {@code Clan} object to check.
	 * @return {@code true} if the clan is an attacker, {@code false} otherwise.
	 */
	@Override
	public boolean checkIsAttacker(Clan clan)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the {@code SiegeClan} for a specific clan. <br>
	 * This method is currently not implemented.
	 * @param clanId The unique identifier of the clan.
	 * @return The {@code SiegeClan} associated with the provided ID.
	 */
	@Override
	public SiegeClan getDefenderClan(int clanId)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the {@code SiegeClan} associated with a specific {@code Clan}.<br>
	 * This method is currently not implemented.
	 * @param clan The {@code Clan} to check for a defender.
	 * @return The corresponding {@code SiegeClan} object.
	 */
	@Override
	public SiegeClan getDefenderClan(Clan clan)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the list of clans currently defending a siege.<br>
	 * This method is not yet implemented and will throw an exception if called.
	 * @return a {@code List} of {@code SiegeClan} objects.
	 */
	@Override
	public List<SiegeClan> getDefenderClans()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Checks if the provided {@code Clan} is a defender.<br>
	 * This method currently throws an {@code UnsupportedOperationException}.
	 * @param clan The {@code Clan} object to check.
	 * @return {@code true} if the clan is a defender, otherwise {@code false}.
	 */
	@Override
	public boolean checkIsDefender(Clan clan)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the flags associated with a specific {@code Clan}.<br>
	 * This method is currently not implemented.
	 * @param clan The {@code Clan} to check for flags.
	 * @return A {@code Set} of {@code Npc} objects representing the flags.
	 */
	@Override
	public Set<Npc> getFlag(Clan clan)
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * Retrieves the date and time for the upcoming siege.<br>
	 * This method is currently not implemented.
	 * @return a {@code Calendar} object representing the siege date.
	 */
	@Override
	public Calendar getSiegeDate()
	{
		throw new UnsupportedOperationException();
	}
	
	/**
	 * This method provides fame to the character.<br>
	 * It currently always returns {@code true}.
	 * @return {@code true} if the fame was successfully given.
	 */
	@Override
	public boolean giveFame()
	{
		return true;
	}
	
	/**
	 * Retrieves the frequency for fame tasks in the castle zone.<br>
	 * This value is pulled from the {@code PlayerConfig} class.
	 * @return The integer frequency value.
	 */
	@Override
	public int getFameFrequency()
	{
		return PlayerConfig.CASTLE_ZONE_FAME_TASK_FREQUENCY;
	}
	
	/**
	 * Retrieves the amount of fame points acquired in a castle zone.<br>
	 * This value is pulled from the {@code PlayerConfig} class.
	 * @return the total fame points for the castle zone.
	 */
	@Override
	public int getFameAmount()
	{
		return PlayerConfig.CASTLE_ZONE_FAME_AQUIRE_POINTS;
	}
	
	/**
	 * Updates the current state of all active sieges.<br>
	 * This method refreshes siege data and handles logic updates for ongoing events.
	 */
	@Override
	public void updateSiege()
	{
	}
	
	/**
	 * Retrieves the singleton instance of the {@code TerritoryWarManager}.<br>
	 * This provides a global point of access to the territory war logic.
	 * @return The active {@code TerritoryWarManager} instance.
	 */
	public static TerritoryWarManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final TerritoryWarManager INSTANCE = new TerritoryWarManager();
	}
}
