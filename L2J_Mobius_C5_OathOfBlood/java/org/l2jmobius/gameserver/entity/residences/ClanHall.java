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
package org.l2jmobius.gameserver.entity.residences;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.zone.type.ClanHallZone;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a clan-owned residence and headquarters in the game world.
 */
public abstract class ClanHall
{
	protected static final Logger LOGGER = Logger.getLogger(ClanHall.class.getName());
	
	final int _clanHallId;
	private List<Door> _doors;
	private final String _name;
	private int _ownerId;
	private final String _desc;
	private final String _location;
	private ClanHallZone _zone;
	protected boolean _isFree = true;
	private final Map<Integer, ClanHallFunction> _functions;
	
	/** Clan Hall Functions */
	public static final int FUNC_TELEPORT = 1;
	public static final int FUNC_ITEM_CREATE = 2;
	public static final int FUNC_RESTORE_HP = 3;
	public static final int FUNC_RESTORE_MP = 4;
	public static final int FUNC_RESTORE_EXP = 5;
	public static final int FUNC_SUPPORT = 6;
	public static final int FUNC_DECO_FRONTPLATEFORM = 7; // Only Auctionable Halls
	public static final int FUNC_DECO_CURTAINS = 8; // Only Auctionable Halls
	
	public class ClanHallFunction
	{
		final int _type;
		private int _level;
		protected int _fee;
		protected int _tempFee;
		final long _rate;
		long _endDate;
		protected boolean _inDebt;
		public boolean _cwh; // first activating clanhall function is payed from player inventory, any others from clan warehouse
		
		public ClanHallFunction(int type, int lvl, int lease, int tempLease, long rate, long time, boolean cwh)
		{
			_type = type;
			_level = lvl;
			_fee = lease;
			_tempFee = tempLease;
			_rate = rate;
			_endDate = time;
			initializeTask(cwh);
		}
		
		public int getType()
		{
			return _type;
		}
		
		public int getLevel()
		{
			return _level;
		}
		
		public int getLease()
		{
			return _fee;
		}
		
		public long getRate()
		{
			return _rate;
		}
		
		public long getEndTime()
		{
			return _endDate;
		}
		
		public void setLevel(int level)
		{
			_level = level;
		}
		
		public void setLease(int lease)
		{
			_fee = lease;
		}
		
		public void setEndTime(long time)
		{
			_endDate = time;
		}
		
		private void initializeTask(boolean cwh)
		{
			if (_isFree)
			{
				return;
			}
			
			final long currentTime = System.currentTimeMillis();
			if (_endDate > currentTime)
			{
				ThreadPool.schedule(new FunctionTask(cwh), _endDate - currentTime);
			}
			else
			{
				ThreadPool.schedule(new FunctionTask(cwh), 0);
			}
		}
		
		private class FunctionTask implements Runnable
		{
			public FunctionTask(boolean cwh)
			{
				_cwh = cwh;
			}
			
			@Override
			public void run()
			{
				try
				{
					if (_isFree)
					{
						return;
					}
					
					if ((ClanTable.getInstance().getClan(getOwnerId()).getWarehouse().getAdena() >= _fee) || !_cwh)
					{
						final int fee = _endDate == -1 ? _tempFee : _fee;
						setEndTime(System.currentTimeMillis() + _rate);
						dbSave();
						if (_cwh)
						{
							ClanTable.getInstance().getClan(getOwnerId()).getWarehouse().destroyItemByItemId(ItemProcessType.FEE, Inventory.ADENA_ID, fee, null, null);
						}
						
						ThreadPool.schedule(new FunctionTask(true), _rate);
					}
					else
					{
						removeFunction(_type);
					}
				}
				catch (Exception e)
				{
					LOGGER.log(Level.SEVERE, "", e);
				}
			}
		}
		
		public void dbSave()
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("REPLACE INTO clanhall_functions (hall_id, type, lvl, lease, rate, endTime) VALUES (?,?,?,?,?,?)"))
			{
				ps.setInt(1, _clanHallId);
				ps.setInt(2, _type);
				ps.setInt(3, _level);
				ps.setInt(4, _fee);
				ps.setLong(5, _rate);
				ps.setLong(6, _endDate);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "Exception: ClanHall.updateFunctions(int type, int lvl, int lease, long rate, long time, boolean addNew): " + e.getMessage(), e);
			}
		}
	}
	
	/**
	 * Creates a clan hall from the given configuration, linking it to its owner clan or freeing it if the clan is missing.
	 * @param set The {@code StatSet} with the hall configuration.
	 */
	public ClanHall(StatSet set)
	{
		_clanHallId = set.getInt("id");
		_name = set.getString("name");
		_ownerId = set.getInt("ownerId");
		_desc = set.getString("desc");
		_location = set.getString("location");
		_functions = new ConcurrentHashMap<>();
		if (_ownerId <= 0)
		{
			return;
		}
		
		final Clan clan = ClanTable.getInstance().getClan(_ownerId);
		if (clan != null)
		{
			clan.setHideoutId(_clanHallId);
		}
		else
		{
			free();
		}
	}
	
	/**
	 * Retrieves the unique id of this hall.
	 * @return The hall id as an {@code int}.
	 */
	public int getId()
	{
		return _clanHallId;
	}
	
	/**
	 * Retrieves the name of this hall.
	 * @return The name as a {@code String}.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the owning clan id, or {@code 0} if unowned.
	 * @return The owner clan id, or {@code 0}.
	 */
	public int getOwnerId()
	{
		return _ownerId;
	}
	
	/**
	 * Retrieves the description of this hall.
	 * @return The description as a {@code String}.
	 */
	public String getDesc()
	{
		return _desc;
	}
	
	/**
	 * Retrieves the location of this hall.
	 * @return The location as a {@code String}.
	 */
	public String getLocation()
	{
		return _location;
	}
	
	/**
	 * Retrieves the doors of this hall, creating an empty list if none exist.
	 * @return A {@code List} of {@code Door}.
	 */
	public List<Door> getDoors()
	{
		if (_doors == null)
		{
			_doors = new ArrayList<>();
		}
		
		return _doors;
	}
	
	/**
	 * Retrieves a door by its id.
	 * @param doorId The door id.
	 * @return The matching {@code Door}, or {@code null} if none.
	 */
	public Door getDoor(int doorId)
	{
		if (doorId <= 0)
		{
			return null;
		}
		
		for (Door door : getDoors())
		{
			if (door.getId() == doorId)
			{
				return door;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the function of the given type.
	 * @param type The function type id.
	 * @return The {@code ClanHallFunction}, or {@code null} if absent.
	 */
	public ClanHallFunction getFunction(int type)
	{
		return _functions.get(type);
	}
	
	/**
	 * Sets the zone of this hall.
	 * @param zone The {@code ClanHallZone} to assign.
	 */
	public void setZone(ClanHallZone zone)
	{
		_zone = zone;
	}
	
	/**
	 * Checks whether the given coordinates lie inside this hall zone.
	 * @param x The X coordinate.
	 * @param y The Y coordinate.
	 * @param z The Z coordinate.
	 * @return {@code true} if inside the zone, {@code false} otherwise.
	 */
	public boolean checkIfInZone(int x, int y, int z)
	{
		return _zone.isInsideZone(x, y, z);
	}
	
	/**
	 * Retrieves the zone of this hall.
	 * @return The {@code ClanHallZone}.
	 */
	public ClanHallZone getZone()
	{
		return _zone;
	}
	
	/**
	 * Resets the hall, removing functions, clearing ownership, marking it free and persisting the change.
	 */
	public void free()
	{
		_ownerId = 0;
		_isFree = true;
		for (Integer fc : _functions.keySet())
		{
			removeFunction(fc);
		}
		
		_functions.clear();
		updateDb();
	}
	
	/**
	 * Assigns the given clan as owner when the hall is free, updating the hideout and broadcasting the change.
	 * @param clan The {@code Clan} to set as owner.
	 */
	public void setOwner(Clan clan)
	{
		// Verify that this ClanHall is Free and Clan isn't null.
		if ((_ownerId > 0) || (clan == null))
		{
			return;
		}
		
		_ownerId = clan.getId();
		_isFree = false;
		clan.setHideoutId(_clanHallId);
		
		// Announce to Online member new ClanHall.
		clan.broadcastToOnlineMembers(new PledgeShowInfoUpdate(clan));
		updateDb();
	}
	
	/**
	 * Opens or closes a door, only if the player owns this hall.
	 * @param player The interacting {@code Player}.
	 * @param doorId The door id.
	 * @param open {@code true} to open, {@code false} to close.
	 */
	public void openCloseDoor(Player player, int doorId, boolean open)
	{
		if ((player != null) && (player.getClanId() == _ownerId))
		{
			openCloseDoor(doorId, open);
		}
	}
	
	/**
	 * Opens or closes the door with the given id.
	 * @param doorId The door id.
	 * @param open {@code true} to open, {@code false} to close.
	 */
	public void openCloseDoor(int doorId, boolean open)
	{
		openCloseDoor(getDoor(doorId), open);
	}
	
	/**
	 * Opens or closes the given door.
	 * @param door The {@code Door} to modify.
	 * @param open {@code true} to open, {@code false} to close.
	 */
	public void openCloseDoor(Door door, boolean open)
	{
		if (door != null)
		{
			if (open)
			{
				door.openMe();
			}
			else
			{
				door.closeMe();
			}
		}
	}
	
	/**
	 * Opens or closes all doors, only if the player owns this hall.
	 * @param player The {@code Player} toggling the doors.
	 * @param open {@code true} to open, {@code false} to close.
	 */
	public void openCloseDoors(Player player, boolean open)
	{
		if ((player != null) && (player.getClanId() == _ownerId))
		{
			openCloseDoors(open);
		}
	}
	
	/**
	 * Opens or closes every door of this hall.
	 * @param open {@code true} to open, {@code false} to close.
	 */
	public void openCloseDoors(boolean open)
	{
		for (Door door : getDoors())
		{
			if (door != null)
			{
				if (open)
				{
					door.openMe();
				}
				else
				{
					door.closeMe();
				}
			}
		}
	}
	
	/**
	 * Banishes players not in the owner clan from the zone.
	 */
	public void banishForeigners()
	{
		if (_zone != null)
		{
			_zone.banishForeigners(_ownerId);
		}
		else
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Zone is null for clan hall: " + _clanHallId + " " + _name);
		}
	}
	
	/**
	 * Loads this hall functions from the database into the functions map.
	 */
	protected void loadFunctions()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM clanhall_functions WHERE hall_id = ?"))
		{
			ps.setInt(1, _clanHallId);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					_functions.put(rs.getInt("type"), new ClanHallFunction(rs.getInt("type"), rs.getInt("lvl"), rs.getInt("lease"), 0, rs.getLong("rate"), rs.getLong("endTime"), true));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: ClanHall.loadFunctions(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Removes the given function from the map and the database.
	 * @param functionType The function type id.
	 */
	public void removeFunction(int functionType)
	{
		_functions.remove(functionType);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM clanhall_functions WHERE hall_id=? AND type=?"))
		{
			ps.setInt(1, _clanHallId);
			ps.setInt(2, functionType);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: ClanHall.removeFunctions(int functionType): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Adds or updates a function, charging the lease to the player.
	 * @param player The acting {@code Player}.
	 * @param type The function type id.
	 * @param level The function level.
	 * @param lease The lease fee to deduct.
	 * @param rate The function rate.
	 * @param addNew {@code true} to add a new function, {@code false} to update.
	 * @return {@code true} on success, {@code false} otherwise.
	 */
	public boolean updateFunctions(Player player, int type, int level, int lease, long rate, boolean addNew)
	{
		if ((player == null) || ((lease > 0) && !player.destroyItemByItemId(null, Inventory.ADENA_ID, lease, null, true)))
		{
			return false;
		}
		
		if (addNew)
		{
			_functions.put(type, new ClanHallFunction(type, level, lease, 0, rate, 0, false));
		}
		else if ((level == 0) && (lease == 0))
		{
			removeFunction(type);
		}
		else if ((lease - _functions.get(type).getLease()) > 0)
		{
			_functions.remove(type);
			_functions.put(type, new ClanHallFunction(type, level, lease, 0, rate, -1, false));
		}
		else
		{
			_functions.get(type).setLease(lease);
			_functions.get(type).setLevel(level);
			_functions.get(type).dbSave();
		}
		
		return true;
	}
	
	/**
	 * Retrieves the grade of this hall.
	 * @return The grade as an {@code int} ({@code 0} in this base class).
	 */
	public int getGrade()
	{
		return 0;
	}
	
	/**
	 * Retrieves the lease paid-until timestamp.
	 * @return The timestamp as a {@code long} ({@code 0} in this base class).
	 */
	public long getPaidUntil()
	{
		return 0;
	}
	
	/**
	 * Retrieves the lease amount of this hall.
	 * @return The lease as an {@code int} ({@code 0} in this base class).
	 */
	public int getLease()
	{
		return 0;
	}
	
	/**
	 * Indicates whether this hall can be sieged.
	 * @return {@code true} if siegable, {@code false} otherwise ({@code false} in this base class).
	 */
	public boolean isSiegableHall()
	{
		return false;
	}
	
	/**
	 * Indicates whether this hall is currently free.
	 * @return {@code true} if free, {@code false} otherwise.
	 */
	public boolean isFree()
	{
		return _isFree;
	}
	
	public abstract void updateDb();
}
