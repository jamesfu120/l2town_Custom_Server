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
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.ConquerableHallSiegeConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Defender;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.CHSiegeManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.siege.Siegable;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClan;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClanType;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class serves as the core engine for managing clan hall siege mechanics.<br>
 * It handles the logic for siegable structures and coordinates interactions between clans during a siege.<br>
 * It extends {@code Script} to allow for custom behavior through scriptable actions.
 * @author BiggBoss
 */
public abstract class ClanHallSiegeEngine extends Script implements Siegable
{
	private static final String SQL_LOAD_ATTACKERS = "SELECT attacker_id FROM clanhall_siege_attackers WHERE clanhall_id = ?";
	private static final String SQL_SAVE_ATTACKERS = "INSERT INTO clanhall_siege_attackers VALUES (?,?)";
	private static final String SQL_LOAD_GUARDS = "SELECT * FROM clanhall_siege_guards WHERE clanHallId = ?";
	
	public static final int FORTRESS_RESSISTANCE = 21;
	public static final int DEVASTATED_CASTLE = 34;
	public static final int BANDIT_STRONGHOLD = 35;
	
	protected final Logger LOGGER;
	
	private final Map<Integer, SiegeClan> _attackers = new ConcurrentHashMap<>();
	private Collection<Spawn> _guards;
	
	public SiegableHall _hall;
	public ScheduledFuture<?> _siegeTask;
	private ScheduledFuture<?> _guardAggroTask;
	public boolean _missionAccomplished = false;
	
	/**
	 * Initializes a new instance of the {@code ClanHallSiegeEngine}.<br>
	 * This constructor links the engine to a specific hall and schedules the siege task.<br>
	 * It also loads the list of attackers from the database.
	 * @param hallId The unique identifier for the clan hall.
	 */
	public ClanHallSiegeEngine(int hallId)
	{
		LOGGER = Logger.getLogger(getClass().getName());
		_hall = CHSiegeManager.getInstance().getSiegableHall(hallId);
		_hall.setSiege(this);
		
		_siegeTask = ThreadPool.schedule(new PrepareOwner(), _hall.getNextSiegeTime() - System.currentTimeMillis() - 3600000);
		LOGGER.config(_hall.getName() + " siege scheduled for " + _hall.getSiegeDate().getTime() + ".");
		loadAttackers();
	}
	
	/**
	 * Loads the list of attacking clans from the database.<br>
	 * This method populates the {@code _attackers} map using the hall ID.<br>
	 * It logs a warning if an error occurs during the loading process.
	 */
	public void loadAttackers()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_LOAD_ATTACKERS))
		{
			ps.setInt(1, _hall.getId());
			try (ResultSet rset = ps.executeQuery())
			{
				while (rset.next())
				{
					final int id = rset.getInt("attacker_id");
					_attackers.put(id, new SiegeClan(id, SiegeClanType.ATTACKER));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getName() + ": Could not load siege attackers!");
		}
	}
	
	/**
	 * Saves the current list of attackers to the database.<br>
	 * This method removes old records for the specific hall and inserts new ones.<br>
	 * It logs a warning if any error occurs during the database operation.
	 */
	public void saveAttackers()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM clanhall_siege_attackers WHERE clanhall_id = ?"))
		{
			final int _hallId = _hall.getId();
			ps.setInt(1, _hallId);
			ps.execute();
			
			if (!_attackers.isEmpty())
			{
				try (PreparedStatement insert = con.prepareStatement(SQL_SAVE_ATTACKERS))
				{
					for (SiegeClan clan : _attackers.values())
					{
						insert.setInt(1, _hallId);
						insert.setInt(2, clan.getClanId());
						insert.execute();
						insert.clearParameters();
					}
				}
			}
			
			LOGGER.config(getName() + ": Successfully saved attackers to database.");
		}
		catch (Exception e)
		{
			LOGGER.warning(getName() + ": Couldn't save attacker list!");
		}
	}
	
	/**
	 * Loads the siege guards from the database.<br>
	 * This method populates the internal list of {@code Spawn} objects for the hall.<br>
	 * If the guards are already loaded, it restarts their respawn timers.
	 */
	public void loadGuards()
	{
		if (_guards != null)
		{
			_guards.forEach(Spawn::startRespawn);
			return;
		}
		
		_guards = new ArrayList<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_LOAD_GUARDS))
		{
			ps.setInt(1, _hall.getId());
			final ResultSet rset = ps.executeQuery();
			while (rset.next())
			{
				final Spawn spawn = new Spawn(rset.getInt("npcId"));
				spawn.setXYZ(rset.getInt("x"), rset.getInt("y"), rset.getInt("z"));
				spawn.setHeading(rset.getInt("heading"));
				spawn.setRespawnDelay(rset.getInt("respawnDelay"));
				spawn.setAmount(1);
				_guards.add(spawn);
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getName() + ": Could not load siege guards!");
		}
	}
	
	/**
	 * Initializes and spawns the siege guards.<br>
	 * This method iterates through all guard {@code Spawn} objects.<br>
	 * It calls {@code init()} on each spawn to prepare it for the world.<br>
	 * If a respawn delay is set to {@code 0}, it disables the respawn logic.
	 */
	private void spawnSiegeGuards()
	{
		for (Spawn guard : _guards)
		{
			guard.init();
			if (guard.getRespawnDelay() == 0)
			{
				guard.stopRespawn();
			}
		}
	}
	
	/**
	 * Removes the siege guards from the game world.<br>
	 * This method stops respawning for all active guards.<br>
	 * It also deletes any existing guard entities if they were previously spawned.
	 */
	private void unSpawnSiegeGuards()
	{
		if (_guards != null)
		{
			for (Spawn guard : _guards)
			{
				guard.stopRespawn();
				
				final Npc lastSpawn = guard.getLastSpawn();
				if (lastSpawn != null)
				{
					lastSpawn.deleteMe();
				}
			}
		}
	}
	
	/**
	 * Retrieves the flags associated with a specific {@code Clan}.<br>
	 * This method finds the {@code SiegeClan} for the provided clan and returns its flags.<br>
	 * If the clan is not an attacker, it returns {@code null}.
	 * @param clan The {@code Clan} to check for flags.
	 * @return A {@code Set} of {@code Npc} objects representing the flags, or {@code null} if no flags exist.
	 */
	@Override
	public Set<Npc> getFlag(Clan clan)
	{
		Set<Npc> result = null;
		final SiegeClan sClan = getAttackerClan(clan);
		if (sClan != null)
		{
			result = sClan.getFlag();
		}
		
		return result;
	}
	
	/**
	 * Retrieves the map of all clans currently attacking.<br>
	 * The keys are clan IDs and the values are {@code SiegeClan} objects.
	 * @return a {@code Map} containing the attackers.
	 */
	public Map<Integer, SiegeClan> getAttackers()
	{
		return _attackers;
	}
	
	/**
	 * Checks if the provided {@code Clan} is currently participating as an attacker.<br>
	 * It returns {@code true} if the clan ID exists in the attackers map.<br>
	 * Returns {@code false} if the clan is not an attacker or if the input is {@code null}.
	 * @param clan The {@code Clan} to check.
	 * @return {@code true} if the clan is an attacker, otherwise {@code false}.
	 */
	@Override
	public boolean checkIsAttacker(Clan clan)
	{
		if (clan == null)
		{
			return false;
		}
		
		return _attackers.containsKey(clan.getId());
	}
	
	/**
	 * Checks if the provided {@code Clan} is currently defending the siege.<br>
	 * This method returns {@code false} by default.
	 * @param clan The {@code Clan} to check.
	 * @return {@code true} if the clan is a defender, otherwise {@code false}.
	 */
	@Override
	public boolean checkIsDefender(Clan clan)
	{
		return false;
	}
	
	/**
	 * Retrieves the {@code SiegeClan} object for a specific clan ID.<br>
	 * This method looks up the attacker data from the internal map.
	 * @param clanId The unique identifier of the clan to look up.
	 * @return The {@code SiegeClan} associated with the provided {@code clanId}, or {@code null} if not found.
	 */
	@Override
	public SiegeClan getAttackerClan(int clanId)
	{
		return _attackers.get(clanId);
	}
	
	/**
	 * Retrieves the {@code SiegeClan} associated with a specific {@code Clan}.<br>
	 * This method looks up the attacker data using the unique ID of the provided clan.
	 * @param clan The {@code Clan} object to check.
	 * @return The corresponding {@code SiegeClan} for the given clan.
	 */
	@Override
	public SiegeClan getAttackerClan(Clan clan)
	{
		return getAttackerClan(clan.getId());
	}
	
	/**
	 * Retrieves all clans currently participating as attackers.<br>
	 * The returned collection is unmodifiable to prevent direct changes.
	 * @return a {@code Collection} of {@code SiegeClan} objects representing the attackers.
	 */
	@Override
	public Collection<SiegeClan> getAttackerClans()
	{
		return Collections.unmodifiableCollection(_attackers.values());
	}
	
	/**
	 * Retrieves a list of players currently inside the siege zone who are part of an attacking clan.<br>
	 * This method checks if each player's {@code Clan} is registered in the internal attackers map.
	 * @return A {@code List} of {@code Player} objects that meet the attacker criteria.
	 */
	@Override
	public List<Player> getAttackersInZone()
	{
		final List<Player> attackers = new ArrayList<>();
		for (Player pc : _hall.getSiegeZone().getPlayersInside())
		{
			final Clan clan = pc.getClan();
			if ((clan != null) && _attackers.containsKey(clan.getId()))
			{
				attackers.add(pc);
			}
		}
		
		return attackers;
	}
	
	/**
	 * Retrieves the {@code SiegeClan} for a specific clan ID.<br>
	 * This method currently returns {@code null}.
	 * @param clanId The unique identifier of the clan to check.
	 * @return The {@code SiegeClan} associated with the provided ID, or {@code null}.
	 */
	@Override
	public SiegeClan getDefenderClan(int clanId)
	{
		return null;
	}
	
	/**
	 * Retrieves the {@code SiegeClan} object for a specific defender.<br>
	 * This method currently returns {@code null}.
	 * @param clan The {@code Clan} of the defender to look up.
	 * @return The {@code SiegeClan} associated with the provided {@code Clan}, or {@code null}.
	 */
	@Override
	public SiegeClan getDefenderClan(Clan clan)
	{
		return null;
	}
	
	/**
	 * Retrieves a list of all clans currently defending the siege.
	 * @return A {@code List} of {@code SiegeClan} objects representing the defenders.
	 */
	@Override
	public List<SiegeClan> getDefenderClans()
	{
		return null;
	}
	
	/**
	 * Prepares the siege state for the clan hall.<br>
	 * This method initializes the attacker list if an owner exists.<br>
	 * It also clears the hall and broadcasts a registration message to all players.<br>
	 * Finally, it schedules the start of the siege task.
	 */
	public void prepareOwner()
	{
		if (_hall.getOwnerId() > 0)
		{
			final SiegeClan clan = new SiegeClan(_hall.getOwnerId(), SiegeClanType.ATTACKER);
			final int clanId = clan.getClanId();
			_attackers.put(clanId, new SiegeClan(clanId, SiegeClanType.ATTACKER));
		}
		
		_hall.free();
		_hall.banishForeigners();
		final SystemMessage msg = new SystemMessage(SystemMessageId.THE_REGISTRATION_TERM_FOR_S1_HAS_ENDED);
		msg.addString(getName());
		World.broadcastToAllOnlinePlayers(msg);
		_hall.updateSiegeStatus(SiegeStatus.WAITING_BATTLE);
		
		_siegeTask = ThreadPool.schedule(new SiegeStarts(), 3600000);
	}
	
	/**
	 * Starts the siege process for the clan hall.<br>
	 * This method checks if there are enough attackers to begin.<br>
	 * If no attackers are present, it cancels the siege and schedules a new owner.<br>
	 * Otherwise, it spawns guards, updates the zone status, and sets the player states.
	 */
	@Override
	public void startSiege()
	{
		if ((_attackers.isEmpty()) && (_hall.getId() != 21)) // Fortress of resistance don't have attacker list.
		{
			onSiegeEnds();
			_attackers.clear();
			_hall.updateNextSiege();
			_siegeTask = ThreadPool.schedule(new PrepareOwner(), _hall.getSiegeDate().getTimeInMillis());
			_hall.updateSiegeStatus(SiegeStatus.WAITING_BATTLE);
			World.broadcastToAllOnlinePlayers("The siege of " + _hall.getName() + " has been canceled due to lack of interest.");
			return;
		}
		
		_hall.spawnDoor();
		loadGuards();
		spawnSiegeGuards();
		_hall.updateSiegeZone(true);
		
		final byte state = 1;
		for (SiegeClan sClan : _attackers.values())
		{
			final Clan clan = ClanTable.getInstance().getClan(sClan.getClanId());
			if (clan == null)
			{
				continue;
			}
			
			for (Player pc : clan.getOnlineMembers(0))
			{
				pc.setSiegeState(state);
				pc.broadcastUserInfo();
				pc.setInHideoutSiege(true);
			}
		}
		
		_hall.updateSiegeStatus(SiegeStatus.RUNNING);
		onSiegeStarts();
		_guardAggroTask = ThreadPool.scheduleAtFixedRate(this::checkGuardsAggro, 3000, 3000);
		_siegeTask = ThreadPool.schedule(new SiegeEnds(), _hall.getSiegeLength());
	}
	
	/**
	 * Ends the current siege process.<br>
	 * This method determines the winner and updates the hall owner.<br>
	 * It broadcasts the final results to all online players.<br>
	 * All siege-related states are reset for participants.
	 */
	@Override
	public void endSiege()
	{
		final SystemMessage end = new SystemMessage(SystemMessageId.THE_SIEGE_OF_S1_HAS_FINISHED);
		final String hallName = _hall.getName();
		end.addString(hallName);
		World.broadcastToAllOnlinePlayers(end);
		
		final Clan winner = getWinner();
		String finalMsg = null;
		if (_missionAccomplished && (winner != null))
		{
			_hall.setOwner(winner);
			winner.setHideoutId(_hall.getId());
			finalMsg = "Clan " + winner.getName() + " is victorious over " + hallName + "'s castle siege!";
		}
		else
		{
			finalMsg = "The siege of " + hallName + " has ended in a draw.";
		}
		World.broadcastToAllOnlinePlayers(finalMsg);
		
		_missionAccomplished = false;
		_hall.updateSiegeZone(false);
		_hall.updateNextSiege();
		_hall.spawnDoor(false);
		_hall.banishForeigners();
		
		final byte state = 0;
		for (SiegeClan sClan : _attackers.values())
		{
			final Clan clan = ClanTable.getInstance().getClan(sClan.getClanId());
			if (clan == null)
			{
				continue;
			}
			
			for (Player player : clan.getOnlineMembers(0))
			{
				player.setSiegeState(state);
				player.broadcastUserInfo();
				player.setInHideoutSiege(false);
			}
		}
		
		// Update pvp flag for winners when siege zone becomes inactive.
		for (Creature chr : _hall.getSiegeZone().getCharactersInside())
		{
			if ((chr != null) && chr.isPlayer())
			{
				chr.asPlayer().startPvPFlag();
			}
		}
		
		_attackers.clear();
		
		onSiegeEnds();
		
		_siegeTask = ThreadPool.schedule(new PrepareOwner(), _hall.getNextSiegeTime() - System.currentTimeMillis() - 3600000);
		LOGGER.config("Siege of " + hallName + " scheduled for " + _hall.getSiegeDate().getTime() + ".");
		_hall.updateSiegeStatus(SiegeStatus.REGISTERING);
		if (_guardAggroTask != null)
		{
			_guardAggroTask.cancel(false);
			_guardAggroTask = null;
		}
		
		unSpawnSiegeGuards();
	}
	
	/**
	 * Orders every idle hall guard to seek a valid enemy within its aggro range.<br>
	 * Allied players registered on the guard are never targeted.
	 */
	private void checkGuardsAggro()
	{
		for (Creature creature : _hall.getSiegeZone().getCharactersInside())
		{
			if (!(creature instanceof Defender) || creature.isDead() || creature.isInCombat())
			{
				continue;
			}
			
			final Defender guard = (Defender) creature;
			final WorldObject target = guard.getTarget();
			final Creature targetCreature = (target != null) && target.isCreature() ? target.asCreature() : null;
			if ((targetCreature != null) && !targetCreature.isDead() && !targetCreature.isInvisible() && !targetCreature.isInvul() && (guard.calculateDistance2D(targetCreature) < guard.getAggroRange()))
			{
				continue;
			}
			
			// Find first valid target within aggro range and start attacking it.
			World.forFirstVisibleObjectInRange(guard, Playable.class, guard.getAggroRange(), nearby -> !nearby.isDead() && !nearby.isInvisible() && !nearby.isInvul() && GeoEngine.getInstance().canSeeTarget(guard, nearby) && guard.isAutoAttackable(nearby) && !guard.getAlly().contains(nearby.getObjectId()), nearby -> guard.addDamageHate(nearby, 0, 999));
		}
	}
	
	/**
	 * Updates the schedule for the next siege event.<br>
	 * This method cancels any existing task and schedules a new {@code PrepareOwner} task.<br>
	 * The task is scheduled to run one hour before the next siege date.
	 */
	@Override
	public void updateSiege()
	{
		cancelSiegeTask();
		_siegeTask = ThreadPool.schedule(new PrepareOwner(), _hall.getNextSiegeTime() - 3600000);
		LOGGER.config(_hall.getName() + " siege scheduled for " + _hall.getSiegeDate().getTime() + ".");
	}
	
	/**
	 * Stops the currently running siege task.<br>
	 * This method checks if {@code _siegeTask} is not {@code null}.<br>
	 * If a task exists, it calls {@code cancel(false)} on it.
	 */
	public void cancelSiegeTask()
	{
		if (_siegeTask != null)
		{
			_siegeTask.cancel(false);
		}
	}
	
	/**
	 * Retrieves the scheduled date for the siege.<br>
	 * This method fetches the date from the hall data.
	 * @return a {@code Calendar} object representing the siege date.
	 */
	@Override
	public Calendar getSiegeDate()
	{
		return _hall.getSiegeDate();
	}
	
	/**
	 * Checks if the fame system is enabled for this siege.<br>
	 * This value is retrieved from {@code ConquerableHallSiegeConfig}.
	 * @return {@code true} if fame is enabled, {@code false} otherwise.
	 */
	@Override
	public boolean giveFame()
	{
		return ConquerableHallSiegeConfig.CHS_ENABLE_FAME;
	}
	
	/**
	 * Retrieves the amount of fame awarded during a siege.<br>
	 * This value is pulled from the {@code ConquerableHallSiegeConfig} configuration.
	 * @return The total fame amount as an {@code int}.
	 */
	@Override
	public int getFameAmount()
	{
		return ConquerableHallSiegeConfig.CHS_FAME_AMOUNT;
	}
	
	/**
	 * Retrieves the frequency of fame rewards.<br>
	 * This value is taken from {@code ConquerableHallSiegeConfig}.
	 * @return the fame frequency as an {@code int}.
	 */
	@Override
	public int getFameFrequency()
	{
		return ConquerableHallSiegeConfig.CHS_FAME_FREQUENCY;
	}
	
	/**
	 * Sends a chat message from an {@code Npc} to all players in the same region.<br>
	 * This method creates an {@code NpcSay} packet and broadcasts it locally.
	 * @param npc The {@code Npc} that is speaking the message.
	 * @param type The {@code ChatType} of the message.
	 * @param message The text content to be displayed.
	 */
	public void broadcastNpcSay(Npc npc, ChatType type, String message)
	{
		final NpcSay npcSay = new NpcSay(npc.getObjectId(), type, npc.getId(), message);
		final int sourceRegion = MapRegionData.getInstance().getMapRegionLocId(npc);
		for (Player pc : World.getPlayers())
		{
			if ((pc != null) && (MapRegionData.getInstance().getMapRegionLocId(pc) == sourceRegion))
			{
				pc.sendPacket(npcSay);
			}
		}
	}
	
	/**
	 * Retrieves the inner spawn location for a specific player.<br>
	 * This method is currently not implemented and returns {@code null}.
	 * @param player The {@code Player} object to check.
	 * @return The {@code Location} of the inner spawn, or {@code null}.
	 */
	public Location getInnerSpawnLoc(Player player)
	{
		return null;
	}
	
	/**
	 * Checks if a flag can be planted during the siege.<br>
	 * This method currently always returns {@code true}.
	 * @return {@code true} if the flag can be planted, otherwise {@code false}.
	 */
	public boolean canPlantFlag()
	{
		return true;
	}
	
	/**
	 * Checks if the door can be attacked by automated systems.<br>
	 * This method currently always returns {@code true}.
	 * @return {@code true} if the door is auto-attackable, {@code false} otherwise.
	 */
	public boolean doorIsAutoAttackable()
	{
		return true;
	}
	
	/**
	 * This method is called when a siege event begins.<br>
	 * It initializes the necessary logic for the siege to start.
	 */
	public void onSiegeStarts()
	{
	}
	
	/**
	 * This method is called when a siege event finishes.<br>
	 * It handles the cleanup and finalization logic for the siege.
	 */
	public void onSiegeEnds()
	{
	}
	
	public abstract Clan getWinner();
	
	public class PrepareOwner implements Runnable
	{
		@Override
		public void run()
		{
			prepareOwner();
		}
	}
	
	public class SiegeStarts implements Runnable
	{
		@Override
		public void run()
		{
			startSiege();
		}
	}
	
	public class SiegeEnds implements Runnable
	{
		@Override
		public void run()
		{
			endSiege();
		}
	}
}
