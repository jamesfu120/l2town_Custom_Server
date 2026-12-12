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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the collection of contacts for a {@code Player}.<br>
 * It handles adding, removing, and retrieving players from the user's contact list.<br>
 * This class interacts with the database to persist contact information.
 * @author UnAfraid, mrTJO, JankisLT
 */
public class ContactList
{
	private static final Logger LOGGER = Logger.getLogger(ContactList.class.getName());
	
	private final Player _player;
	private final Set<String> _contacts = ConcurrentHashMap.newKeySet();
	
	private static final String QUERY_ADD = "REPLACE INTO character_contacts (charId, contactId) VALUES (?, ?)";
	private static final String QUERY_REMOVE = "DELETE FROM character_contacts WHERE charId = ? and contactId = ?";
	private static final String QUERY_LOAD = "SELECT contactId FROM character_contacts WHERE charId = ?";
	
	/**
	 * Creates a new {@code ContactList} for a specific player.<br>
	 * This constructor initializes the list and loads existing data from the database.
	 * @param player The {@code Player} object associated with this contact list.
	 */
	public ContactList(Player player)
	{
		_player = player;
		restore();
	}
	
	/**
	 * Reloads the contact list from the database.<br>
	 * This method clears the current {@code _contacts} set.<br>
	 * It then fetches all valid contacts for the associated {@code Player}.<br>
	 * Any errors during the database operation are logged as a warning.
	 */
	public void restore()
	{
		_contacts.clear();
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(QUERY_LOAD))
		{
			final int objectId = _player.getObjectId();
			statement.setInt(1, objectId);
			try (ResultSet rset = statement.executeQuery())
			{
				int contactId;
				String contactName;
				while (rset.next())
				{
					contactId = rset.getInt(1);
					contactName = PlayerInfoTable.getInstance().getNameById(contactId);
					if ((contactName == null) || contactName.equals(_player.getName()) || (contactId == objectId))
					{
						continue;
					}
					
					_contacts.add(contactName);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error found in " + _player.getName() + "'s ContactsList: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Adds a new name to the player's contact list.<br>
	 * This method checks if the name is valid and not already present.<br>
	 * It also verifies that the list does not exceed the maximum size of 100.
	 * @param name The name of the contact to add.
	 * @return {@code true} if the name was added successfully, or {@code false} otherwise.
	 */
	public boolean add(String name)
	{
		if (_contacts.contains(name))
		{
			_player.sendPacket(SystemMessageId.THE_NAME_ALREADY_EXISTS_ON_THE_ADDED_LIST);
			return false;
		}
		
		final String playerName = _player.getName();
		// Names are found case-insensitively, so a case-sensitive self check let a player add themselves.
		if (playerName.equalsIgnoreCase(name))
		{
			_player.sendPacket(SystemMessageId.YOU_CANNOT_ADD_YOUR_OWN_NAME);
			return false;
		}
		
		if (_contacts.size() >= 100)
		{
			_player.sendPacket(SystemMessageId.THE_MAXIMUM_NUMBER_OF_NAMES_100_HAS_BEEN_REACHED_YOU_CANNOT_REGISTER_ANY_MORE);
			return false;
		}
		
		final int contactId = PlayerInfoTable.getInstance().getIdByName(name);
		SystemMessage sm;
		if (contactId < 1)
		{
			sm = new SystemMessage(SystemMessageId.THE_NAME_S1_DOESN_T_EXIST_PLEASE_TRY_ANOTHER_NAME);
			sm.addString(name);
			_player.sendPacket(sm);
			return false;
		}
		
		for (String contactName : _contacts)
		{
			if (contactName.equalsIgnoreCase(name))
			{
				_player.sendPacket(SystemMessageId.THE_NAME_ALREADY_EXISTS_ON_THE_ADDED_LIST);
				return false;
			}
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(QUERY_ADD))
		{
			statement.setInt(1, _player.getObjectId());
			statement.setInt(2, contactId);
			statement.execute();
			
			// Keep the stored spelling; the typed one only matched until the list was reloaded on login.
			final String contactName = PlayerInfoTable.getInstance().getNameById(contactId);
			_contacts.add(contactName != null ? contactName : name);
			
			sm = new SystemMessage(SystemMessageId.S1_WAS_SUCCESSFULLY_ADDED_TO_YOUR_CONTACT_LIST);
			sm.addString(name);
			_player.sendPacket(sm);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error found in " + playerName + "'s ContactsList: " + e.getMessage(), e);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Removes a contact from the player's list.<br>
	 * This method deletes the entry from the database and updates the local set.<br>
	 * If the name is not found, it sends a system message to the {@code Player}.
	 * @param name The name of the contact to remove.
	 */
	public void remove(String name)
	{
		// The client may still list the name as it was typed, while the stored entry has the real spelling.
		String stored = null;
		for (String contactName : _contacts)
		{
			if (contactName.equalsIgnoreCase(name))
			{
				stored = contactName;
				break;
			}
		}
		
		if (stored == null)
		{
			_player.sendPacket(SystemMessageId.THE_NAME_IS_NOT_CURRENTLY_REGISTERED);
			return;
		}
		
		final int contactId = PlayerInfoTable.getInstance().getIdByName(name);
		if (contactId < 1)
		{
			// TODO: Message?
			return;
		}
		
		_contacts.remove(stored);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(QUERY_REMOVE))
		{
			statement.setInt(1, _player.getObjectId());
			statement.setInt(2, contactId);
			statement.execute();
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_WAS_SUCCESSFULLY_DELETED_FROM_YOUR_CONTACT_LIST);
			sm.addString(name);
			_player.sendPacket(sm);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error found in " + _player.getName() + "'s ContactsList: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves all contacts for the current player.<br>
	 * This method returns a {@code Set} of contact names.
	 * @return A {@code Set<String>} containing all registered contacts.
	 */
	public Set<String> getAllContacts()
	{
		return _contacts;
	}
}
