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
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.SiegeManager;

/**
 * This class represents an individual member within a {@code Clan}.<br>
 * It stores all relevant data and properties associated with that specific membership.
 */
public class ClanMember
{
	private static final Logger LOGGER = Logger.getLogger(ClanMember.class.getName());
	
	private final Clan _clan;
	private int _objectId;
	private String _name;
	private String _title;
	private int _powerGrade;
	private int _level;
	private int _classId;
	private boolean _sex;
	private int _raceOrdinal;
	private Player _player;
	private int _pledgeType;
	private int _clanPrivileges;
	
	/**
	 * Creates a new {@code ClanMember} instance using data from a database result set.<br>
	 * This constructor populates the member's attributes like name, level, and power grade.
	 * @param clan The {@code Clan} object that this member belongs to.
	 * @param clanMember The {@code ResultSet} containing the member's database information.
	 * @throws SQLException If a database error occurs while reading the result set.
	 */
	public ClanMember(Clan clan, ResultSet clanMember) throws SQLException
	{
		if (clan == null)
		{
			throw new IllegalArgumentException("Cannot create a Clan Member with a null clan.");
		}
		
		_clan = clan;
		_name = clanMember.getString("char_name");
		_level = clanMember.getInt("level");
		_classId = clanMember.getInt("classid");
		_objectId = clanMember.getInt("charId");
		_pledgeType = clanMember.getInt("subpledge");
		_title = clanMember.getString("title");
		_powerGrade = clanMember.getInt("power_grade");
		_sex = clanMember.getInt("sex") != 0;
		_raceOrdinal = clanMember.getInt("race");
		_clanPrivileges = clanMember.getInt("clan_privs");
	}
	
	/**
	 * Creates a new {@code ClanMember} instance.<br>
	 * This constructor initializes the member data using information from a {@code Player}.<br>
	 * It sets properties like name, level, and class ID based on the provided {@code Player} object.
	 * @param clan The {@code Clan} that this member belongs to.
	 * @param player The {@code Player} whose data will be used to populate the member details.
	 */
	public ClanMember(Clan clan, Player player)
	{
		if (clan == null)
		{
			throw new IllegalArgumentException("Cannot create a Clan Member if player has a null clan.");
		}
		
		_player = player;
		_clan = clan;
		_name = player.getName();
		_level = player.getLevel();
		_classId = player.getPlayerClass().getId();
		_objectId = player.getObjectId();
		_pledgeType = player.getPledgeType();
		_powerGrade = player.getPowerGrade();
		_title = player.getTitle();
		_sex = player.getAppearance().isFemale();
		_raceOrdinal = player.getRace().ordinal();
	}
	
	/**
	 * Sets the {@code Player} associated with this clan member.<br>
	 * If the new {@code Player} is {@code null}, it saves the current player data.<br>
	 * If a valid {@code Player} is provided, it updates clan skills and leader status.
	 * @param player the {@code Player} to set for this member
	 */
	public void setPlayer(Player player)
	{
		if ((player == null) && (_player != null))
		{
			// This is here to keep the data when the player logs off.
			_name = _player.getName();
			_level = _player.getLevel();
			_classId = _player.getPlayerClass().getId();
			_objectId = _player.getObjectId();
			_powerGrade = _player.getPowerGrade();
			_pledgeType = _player.getPledgeType();
			_title = _player.getTitle();
			_sex = _player.getAppearance().isFemale();
			_raceOrdinal = _player.getRace().ordinal();
			_clanPrivileges = _player.getClanPrivileges().getMask();
		}
		
		if (player != null)
		{
			player.getClanPrivileges().setMask(_clanPrivileges);
			final boolean isClanLeader = player.isClanLeader();
			if ((_clan.getLevel() > 3) && isClanLeader)
			{
				SiegeManager.getInstance().addSiegeSkills(player);
			}
			
			if (isClanLeader)
			{
				_clan.setLeader(this);
			}
		}
		
		_player = player;
	}
	
	/**
	 * Retrieves the privilege level for this clan member.<br>
	 * It checks if the {@code Player} object is not {@code null}.<br>
	 * If the player exists, it returns the mask from their privileges.<br>
	 * Otherwise, it returns the default {@code _clanPrivileges} value.
	 * @return the integer representing the clan privileges.
	 */
	public int getClanPrivileges()
	{
		// Note the .getMask() at the end of _player.getClanPrivileges().
		return _player != null ? _player.getClanPrivileges().getMask() : _clanPrivileges;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this clan member.
	 * @return the {@code Player} object or {@code null} if no player is assigned.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Checks if the clan member is currently online.<br>
	 * This method verifies that the associated {@code Player} is active and connected.
	 * @return {@code true} if the player is online and not detached, {@code false} otherwise.
	 */
	public boolean isOnline()
	{
		return (_player != null) && _player.isOnline() && !_player.getOfflineMode().isEnabled();
	}
	
	/**
	 * Retrieves the class identifier for this clan member.<br>
	 * It returns the ID from the {@code Player} object if it exists.<br>
	 * Otherwise, it returns the stored {@code _classId}.
	 * @return the integer ID of the character's class.
	 */
	public int getClassId()
	{
		return _player != null ? _player.getPlayerClass().getId() : _classId;
	}
	
	/**
	 * Retrieves the current level of the clan member.<br>
	 * It returns the level from the {@code Player} object if it is online.<br>
	 * Otherwise, it returns the stored level value.
	 * @return the current level as an {@code int}.
	 */
	public int getLevel()
	{
		return _player != null ? _player.getLevel() : _level;
	}
	
	/**
	 * Retrieves the name of the clan member.<br>
	 * It returns the name from the {@code Player} object if it exists.<br>
	 * Otherwise, it returns the stored {@code _name} field.
	 * @return The name of the clan member as a {@code String}.
	 */
	public String getName()
	{
		return _player != null ? _player.getName() : _name;
	}
	
	/**
	 * Retrieves the unique identifier for this clan member.<br>
	 * It returns the {@code Player} object ID if a player is linked.<br>
	 * Otherwise, it returns the internal {@code _objectId}.
	 * @return the unique integer ID of the member.
	 */
	public int getObjectId()
	{
		return _player != null ? _player.getObjectId() : _objectId;
	}
	
	/**
	 * Retrieves the title of the clan member.<br>
	 * It returns the title from the {@code Player} object if it exists.<br>
	 * Otherwise, it returns the stored {@code _title}.
	 * @return the title as a {@code String}.
	 */
	public String getTitle()
	{
		return _player != null ? _player.getTitle() : _title;
	}
	
	/**
	 * Retrieves the pledge type for this clan member.<br>
	 * It returns the value from the {@code Player} object if it exists.<br>
	 * Otherwise, it returns the local {@code _pledgeType} value.
	 * @return the current pledge type as an {@code int}.
	 */
	public int getPledgeType()
	{
		return _player != null ? _player.getPledgeType() : _pledgeType;
	}
	
	/**
	 * Sets the pledge type for this clan member.<br>
	 * This method updates the internal value and syncs it with the {@code Player} object if they are online.<br>
	 * If the player is offline, it triggers a database update.
	 * @param pledgeType The new pledge type to assign.
	 */
	public void setPledgeType(int pledgeType)
	{
		_pledgeType = pledgeType;
		if (_player != null)
		{
			_player.setPledgeType(pledgeType);
		}
		else
		{
			// Db save if char not logged in.
			updatePledgeType();
		}
	}
	
	/**
	 * Updates the {@code subpledge} value in the database.<br>
	 * This method saves the current {@code _pledgeType} for the character.<br>
	 * It uses the unique object ID to identify the correct record.
	 */
	public void updatePledgeType()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE characters SET subpledge=? WHERE charId=?"))
		{
			ps.setLong(1, _pledgeType);
			ps.setInt(2, getObjectId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not update pledge type: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the power grade of the clan member.<br>
	 * It returns the value from the {@code Player} object if it is not {@code null}.<br>
	 * Otherwise, it returns the local {@code _powerGrade} value.
	 * @return the current power grade as an {@code int}.
	 */
	public int getPowerGrade()
	{
		return _player != null ? _player.getPowerGrade() : _powerGrade;
	}
	
	/**
	 * Sets the power grade for this clan member.<br>
	 * This method updates the internal value and syncs it with the {@code Player} object if they are online.<br>
	 * If the player is offline, it triggers a database update.
	 * @param powerGrade The new power grade to assign.
	 */
	public void setPowerGrade(int powerGrade)
	{
		_powerGrade = powerGrade;
		if (_player != null)
		{
			_player.setPowerGrade(powerGrade);
		}
		else
		{
			// Db save if char not logged in.
			updatePowerGrade();
		}
	}
	
	/**
	 * Updates the {@code power_grade} in the database.<br>
	 * This method saves the current value of {@code _powerGrade} for the character.<br>
	 * It uses the unique identifier provided by {@code getObjectId()}.
	 */
	public void updatePowerGrade()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE characters SET power_grade=? WHERE charId=?"))
		{
			ps.setLong(1, _powerGrade);
			ps.setInt(2, getObjectId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not update power _grade: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the ordinal value of the player's race.<br>
	 * It returns the ordinal from the {@code Player} object if it exists.<br>
	 * Otherwise, it returns the stored {@code _raceOrdinal} value.
	 * @return the integer ordinal of the race.
	 */
	public int getRaceOrdinal()
	{
		return _player != null ? _player.getRace().ordinal() : _raceOrdinal;
	}
	
	/**
	 * Checks if the clan member is female.<br>
	 * This method returns {@code true} if the player is female.<br>
	 * It falls back to the internal {@code _sex} value if the player is null.
	 * @return {@code true} if female, {@code false} otherwise.
	 */
	public boolean getSex()
	{
		return _player != null ? _player.getAppearance().isFemale() : _sex;
	}
	
	/**
	 * Retrieves the {@code Clan} associated with this member.
	 * @return the {@code Clan} object.
	 */
	public Clan getClan()
	{
		return _clan;
	}
	
	/**
	 * Calculates the pledge class for a given {@code Player}.<br>
	 * This method determines the rank based on clan level, leadership status, and pledge type.<br>
	 * It also applies special overrides for noble or hero statuses.
	 * @param player The {@code Player} to calculate the pledge class for.
	 * @return The calculated pledge class as an {@code int}.
	 */
	public static int calculatePledgeClass(Player player)
	{
		int pledgeClass = 0;
		if (player == null)
		{
			return pledgeClass;
		}
		
		final Clan clan = player.getClan();
		if (clan != null)
		{
			switch (clan.getLevel())
			{
				case 4:
				{
					if (player.isClanLeader())
					{
						pledgeClass = 3;
					}
					break;
				}
				case 5:
				{
					if (player.isClanLeader())
					{
						pledgeClass = 4;
					}
					else
					{
						pledgeClass = 2;
					}
					break;
				}
				case 6:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 2;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 5;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 4;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 3;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				case 7:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 3;
							break;
						}
						case 1001:
						case 1002:
						case 2001:
						case 2002:
						{
							pledgeClass = 2;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 7;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 6;
								// break;
								// }
								// case 1001:
								// case 1002:
								// case 2001:
								// case 2002:
								// {
								// pledgeClass = 5;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 4;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				case 8:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 4;
							break;
						}
						case 1001:
						case 1002:
						case 2001:
						case 2002:
						{
							pledgeClass = 3;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 8;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 7;
								// break;
								// }
								// case 1001:
								// case 1002:
								// case 2001:
								// case 2002:
								// {
								// pledgeClass = 6;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 5;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				case 9:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 5;
							break;
						}
						case 1001:
						case 1002:
						case 2001:
						case 2002:
						{
							pledgeClass = 4;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 9;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 8;
								// break;
								// }
								// case 1001:
								// case 1002:
								// case 2001:
								// case 2002:
								// {
								// pledgeClass = 7;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 6;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				case 10:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 6;
							break;
						}
						case 1001:
						case 1002:
						case 2001:
						case 2002:
						{
							pledgeClass = 5;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 10;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 9;
								// break;
								// }
								// case 1001:
								// case 1002:
								// case 2001:
								// case 2002:
								// {
								// pledgeClass = 8;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 7;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				case 11:
				{
					switch (player.getPledgeType())
					{
						case -1:
						{
							pledgeClass = 1;
							break;
						}
						case 100:
						case 200:
						{
							pledgeClass = 7;
							break;
						}
						case 1001:
						case 1002:
						case 2001:
						case 2002:
						{
							pledgeClass = 6;
							break;
						}
						case 0:
						{
							if (player.isClanLeader())
							{
								pledgeClass = 11;
							}
							else
							{
								// switch (clan.getLeaderSubPledge(player.getObjectId()))
								// {
								// case 100:
								// case 200:
								// {
								// pledgeClass = 10;
								// break;
								// }
								// case 1001:
								// case 1002:
								// case 2001:
								// case 2002:
								// {
								// pledgeClass = 9;
								// break;
								// }
								// case -1:
								// default:
								// {
								pledgeClass = 8;
								
								// break;
								// }
								// }
							}
							break;
						}
					}
					break;
				}
				default:
				{
					pledgeClass = 1;
					break;
				}
			}
		}
		
		final boolean isNoble = player.isNoble();
		if (isNoble && (pledgeClass < 5))
		{
			pledgeClass = 5;
		}
		
		if (player.isHero() && (pledgeClass < 8))
		{
			pledgeClass = 8;
		}
		
		return pledgeClass;
	}
}
