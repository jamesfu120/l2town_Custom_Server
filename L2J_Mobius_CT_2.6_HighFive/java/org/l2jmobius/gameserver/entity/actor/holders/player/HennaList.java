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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.HennaData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.Henna;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerHennaRemove;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.HennaInfo;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the hennas of a {@code Player}.<br>
 * It handles adding, removing and expiring the dyes worn in the henna slots.<br>
 * This class interacts with the database to persist the henna information.
 * @author Mobius
 */
public class HennaList
{
	private static final Logger LOGGER = Logger.getLogger(HennaList.class.getName());
	
	private static final String RESTORE_CHAR_HENNAS = "SELECT slot,symbol_id FROM character_hennas WHERE charId=? AND class_index=?";
	private static final String ADD_CHAR_HENNA = "INSERT INTO character_hennas (charId,symbol_id,slot,class_index) VALUES (?,?,?,?)";
	private static final String DELETE_CHAR_HENNA = "DELETE FROM character_hennas WHERE charId=? AND slot=? AND class_index=?";
	
	private final Player _player;
	private final Henna[] _hennas = new Henna[3];
	private int _statSTR;
	private int _statINT;
	private int _statDEX;
	private int _statMEN;
	private int _statWIT;
	private int _statCON;
	
	/**
	 * Creates a new {@code HennaList} for a specific player.
	 * @param player The {@code Player} object associated with this henna list.
	 */
	public HennaList(Player player)
	{
		_player = player;
	}
	
	/**
	 * Restores the character's henna data from the database.<br>
	 * This method clears existing henna tasks and schedules new ones based on remaining duration.<br>
	 * It also applies any skills associated with the restored hennas.<br>
	 * Finally, it recalculates the player's stats based on the updated henna modifiers.
	 */
	public void restore()
	{
		for (int i = 0; i < 3; i++)
		{
			_hennas[i] = null;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_CHAR_HENNAS))
		{
			ps.setInt(1, _player.getObjectId());
			ps.setInt(2, _player.getClassIndex());
			try (ResultSet rs = ps.executeQuery())
			{
				int slot;
				int symbolId;
				while (rs.next())
				{
					slot = rs.getInt("slot");
					if ((slot < 1) || (slot > 3))
					{
						continue;
					}
					
					symbolId = rs.getInt("symbol_id");
					if (symbolId == 0)
					{
						continue;
					}
					
					_hennas[slot - 1] = HennaData.getInstance().getHenna(symbolId);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed restoring character " + _player + " hennas.", e);
		}
		
		// Calculate henna modifiers of this player.
		recalculate();
	}
	
	/**
	 * Adds a new {@code Henna} to the player.<br>
	 * This method checks for available slots and validates premium requirements.<br>
	 * It updates character stats, saves data to the database, and handles duration tasks.
	 * @param henna The {@code Henna} object to be added.
	 * @return {@code true} if the henna was successfully added, {@code false} otherwise.
	 */
	public boolean add(Henna henna)
	{
		for (int i = 0; i < 3; i++)
		{
			if (_hennas[i] == null)
			{
				_hennas[i] = henna;
				
				// Calculate Henna modifiers of this Player.
				recalculate();
				
				try (Connection con = DatabaseFactory.getConnection();
					PreparedStatement ps = con.prepareStatement(ADD_CHAR_HENNA))
				{
					ps.setInt(1, _player.getObjectId());
					ps.setInt(2, henna.getDyeId());
					ps.setInt(3, i + 1);
					ps.setInt(4, _player.getClassIndex());
					ps.execute();
				}
				catch (Exception e)
				{
					LOGGER.log(Level.SEVERE, "Failed saving character henna.", e);
				}
				
				// Send Server->Client HennaInfo packet to this Player.
				_player.sendPacket(new HennaInfo(_player));
				
				// Send Server->Client UserInfo packet to this Player.
				_player.updateUserInfo();
				
				// Notify to scripts.
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_HENNA_REMOVE, _player))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerHennaRemove(_player, henna), _player);
				}
				
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Removes the henna from a specific slot.<br>
	 * This method updates the database and recalculates player stats.<br>
	 * It also handles dye restoration and skill removal.
	 * @param slot The index of the henna slot to clear.
	 * @return {@code true} if the henna was successfully removed, {@code false} otherwise.
	 */
	public boolean remove(int slot)
	{
		if ((slot < 1) || (slot > 3))
		{
			return false;
		}
		
		final Henna henna = _hennas[slot - 1];
		if (henna == null)
		{
			return false;
		}
		
		_hennas[slot - 1] = null;
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(DELETE_CHAR_HENNA))
		{
			statement.setInt(1, _player.getObjectId());
			statement.setInt(2, slot);
			statement.setInt(3, _player.getClassIndex());
			statement.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed removing character henna.", e);
		}
		
		// Calculate Henna modifiers of this Player.
		recalculate();
		
		// Send Server->Client HennaInfo packet to this Player.
		_player.sendPacket(new HennaInfo(_player));
		
		// Send Server->Client UserInfo packet to this Player.
		_player.updateUserInfo();
		
		// Add the recovered dyes to the player's inventory and notify them.
		final int dyeItemId = henna.getDyeItemId();
		final long cancelCount = henna.getCancelCount();
		_player.getInventory().addItem(ItemProcessType.RESTORE, dyeItemId, cancelCount, _player, null);
		_player.reduceAdena(ItemProcessType.FEE, henna.getCancelFee(), _player, false);
		
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S2_S1_S);
		sm.addItemName(dyeItemId);
		sm.addLong(cancelCount);
		_player.sendPacket(sm);
		_player.sendPacket(SystemMessageId.THE_SYMBOL_HAS_BEEN_DELETED);
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_HENNA_REMOVE, _player))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerHennaRemove(_player, henna), _player);
		}
		
		return true;
	}
	
	/**
	 * Calculates the number of henna slots the player class allows.<br>
	 * No slot before the first class change, 2 after it and 3 from the second class change on.
	 * @return The maximum henna slot count.
	 */
	public int getMaxSlots()
	{
		final int classLevel = _player.getPlayerClass().level();
		if (classLevel == 1)
		{
			return 2;
		}
		
		return classLevel > 1 ? 3 : 0;
	}
	
	/**
	 * Calculates the number of available empty henna slots.<br>
	 * The total capacity depends on the player class level.<br>
	 * It subtracts occupied slots from the maximum allowed amount.
	 * @return The count of remaining empty henna slots.
	 */
	public int getEmptySlots()
	{
		int totalSlots = getMaxSlots();
		for (int i = 0; i < 3; i++)
		{
			if (_hennas[i] != null)
			{
				totalSlots--;
			}
		}
		
		if (totalSlots <= 0)
		{
			return 0;
		}
		
		return totalSlots;
	}
	
	/**
	 * Retrieves a {@code Henna} object from a specific slot.<br>
	 * The valid range for the slot is between 1 and 3 inclusive.
	 * @param slot The index of the henna slot to retrieve.
	 * @return The {@code Henna} object at the given slot, or {@code null} if the slot is invalid.
	 */
	public Henna get(int slot)
	{
		return (slot < 1) || (slot > 3) ? null : _hennas[slot - 1];
	}
	
	/**
	 * Checks if the character has any active hennas.<br>
	 * It iterates through the internal henna collection.
	 * @return {@code true} if at least one non-null henna exists, otherwise {@code false}.
	 */
	public boolean hasAny()
	{
		for (Henna henna : _hennas)
		{
			if (henna != null)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Retrieves the list of henna items.
	 * @return an array of {@code Henna} objects.
	 */
	public Henna[] getAll()
	{
		return _hennas;
	}
	
	/**
	 * Retrieves the current henna integer value.<br>
	 * This value is used to track specific henna-related data for the player.
	 * @return The current {@code int} value of the henna statistic.
	 */
	public int getStatINT()
	{
		return _statINT;
	}
	
	/**
	 * Retrieves the current Strength value from the Henna effect.<br>
	 * This value is used to calculate bonuses provided by the henna.
	 * @return The strength value as an {@code int}.
	 */
	public int getStatSTR()
	{
		return _statSTR;
	}
	
	/**
	 * Retrieves the current Henna CON value.
	 * @return The {@code int} value of the Henna CON statistic.
	 */
	public int getStatCON()
	{
		return _statCON;
	}
	
	/**
	 * Retrieves the current Henna MEN stat value.
	 * @return The integer value of the {@code hennaStatMEN}.
	 */
	public int getStatMEN()
	{
		return _statMEN;
	}
	
	/**
	 * Retrieves the current Henna WIT value.<br>
	 * This value is used to determine specific character attributes.
	 * @return the {@code int} value of the henna WIT statistic.
	 */
	public int getStatWIT()
	{
		return _statWIT;
	}
	
	/**
	 * Retrieves the current Henna DEX value.<br>
	 * This value is used to calculate specific character stats.
	 * @return The integer value of the Henna DEX stat.
	 */
	public int getStatDEX()
	{
		return _statDEX;
	}
	
	/**
	 * Recalculates the total henna statistics for the player.<br>
	 * It sums up stats from all active {@code Henna} items.<br>
	 * Each individual stat is capped at a maximum value of 5.
	 */
	private void recalculate()
	{
		_statINT = 0;
		_statSTR = 0;
		_statCON = 0;
		_statMEN = 0;
		_statWIT = 0;
		_statDEX = 0;
		for (Henna h : _hennas)
		{
			if (h == null)
			{
				continue;
			}
			
			final int statINT = h.getStatINT();
			_statINT += ((_statINT + statINT) > 5) ? 5 - _statINT : statINT;
			final int statSTR = h.getStatSTR();
			_statSTR += ((_statSTR + statSTR) > 5) ? 5 - _statSTR : statSTR;
			final int statMEN = h.getStatMEN();
			_statMEN += ((_statMEN + statMEN) > 5) ? 5 - _statMEN : statMEN;
			final int statCON = h.getStatCON();
			_statCON += ((_statCON + statCON) > 5) ? 5 - _statCON : statCON;
			final int statWIT = h.getStatWIT();
			_statWIT += ((_statWIT + statWIT) > 5) ? 5 - _statWIT : statWIT;
			final int statDEX = h.getStatDEX();
			_statDEX += ((_statDEX + statDEX) > 5) ? 5 - _statDEX : statDEX;
		}
	}
}
