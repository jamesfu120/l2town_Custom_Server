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
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.sql.ClanHallTable;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.managers.ClanHallAuctionManager;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a clan hall that can be listed on the auction house.<br>
 * This class extends {@code ClanHall} to provide specific functionality for trading residence properties.
 */
public class AuctionableHall extends ClanHall
{
	private static final int CH_RATE = 604800000;
	
	protected long _paidUntil;
	private final int _grade;
	protected boolean _paid;
	final int _lease;
	
	/**
	 * Creates a new instance of {@code AuctionableHall}.<br>
	 * This constructor initializes the hall properties from a {@code StatSet}.<br>
	 * It sets values for payment status, grade, and lease duration.
	 * @param set The {@code StatSet} containing the initial data.
	 */
	public AuctionableHall(StatSet set)
	{
		super(set);
		_paidUntil = set.getLong("paidUntil");
		_grade = set.getInt("grade");
		_paid = set.getBoolean("paid");
		_lease = set.getInt("lease");
		if (getOwnerId() != 0)
		{
			_isFree = false;
			initialyzeTask(false);
			loadFunctions();
		}
	}
	
	/**
	 * Checks if the hall has been paid for.<br>
	 * Returns {@code true} if it is currently paid.<br>
	 * Returns {@code false} otherwise.
	 * @return The payment status of the hall.
	 */
	public boolean getPaid()
	{
		return _paid;
	}
	
	/**
	 * Retrieves the lease duration of the hall.<br>
	 * This value represents how long the hall is currently leased for.
	 * @return The current {@code int} lease value.
	 */
	@Override
	public int getLease()
	{
		return _lease;
	}
	
	/**
	 * Returns the timestamp when the payment for this hall expires.<br>
	 * This value is stored in the {@code _paidUntil} field.
	 * @return The expiration timestamp as a {@code long}.
	 */
	@Override
	public long getPaidUntil()
	{
		return _paidUntil;
	}
	
	/**
	 * Retrieves the grade of this auctionable hall.<br>
	 * The value is stored in the {@code _grade} field.
	 * @return the current grade as an {@code int}.
	 */
	@Override
	public int getGrade()
	{
		return _grade;
	}
	
	/**
	 * Retrieves the deposit the owner pays to put this hall up for auction.<br>
	 * It is 500,000 adena per grade: 500,000 in Dion, 1,000,000 in Gludio and Gludin, 1,500,000 in Aden.
	 * @return the deposit in adena
	 */
	public int getDeposit()
	{
		return _grade * 500000;
	}
	
	/**
	 * Resets the payment status of this hall.<br>
	 * It sets {@code _paidUntil} to {@code 0}.<br>
	 * It sets {@code _paid} to {@code false}.
	 */
	@Override
	public void free()
	{
		super.free();
		_paidUntil = 0;
		_paid = false;
	}
	
	/**
	 * Sets the owner of this hall to a specific {@code Clan}.<br>
	 * This method updates the ownership and resets the payment status.
	 * @param clan The {@code Clan} that will own the hall.
	 */
	@Override
	public void setOwner(Clan clan)
	{
		super.setOwner(clan);
		_paidUntil = System.currentTimeMillis();
		initialyzeTask(true);
	}
	
	/**
	 * Sets up the scheduling for the {@code FeeTask}.<br>
	 * It calculates the delay based on the current payment status.
	 * @param forced Determines if the task should be scheduled immediately regardless of payment status.
	 */
	private void initialyzeTask(boolean forced)
	{
		final long currentTime = System.currentTimeMillis();
		if (_paidUntil > currentTime)
		{
			ThreadPool.schedule(new FeeTask(), _paidUntil - currentTime);
		}
		else if (!_paid && !forced)
		{
			final long now = System.currentTimeMillis();
			final long gracePeriodEnd = _paidUntil + CH_RATE;
			final long remaining = gracePeriodEnd - now;
			if (remaining <= 0)
			{
				// The grace period has already expired. Process the fee/revocation immediately.
				ThreadPool.schedule(new FeeTask(), 0);
			}
			else
			{
				// Check at most once per day, but never schedule beyond the end of the grace period.
				ThreadPool.schedule(new FeeTask(), Math.min(3600000L * 24, remaining));
			}
		}
		else
		{
			ThreadPool.schedule(new FeeTask(), 0);
		}
	}
	
	/** Fee Task */
	protected class FeeTask implements Runnable
	{
		private final Logger LOGGER = Logger.getLogger(FeeTask.class.getName());
		
		@Override
		public void run()
		{
			try
			{
				if (isFree())
				{
					return;
				}
				
				final long _time = System.currentTimeMillis();
				if (_paidUntil > _time)
				{
					ThreadPool.schedule(new FeeTask(), _paidUntil - _time);
					return;
				}
				
				final Clan clan = ClanTable.getInstance().getClan(getOwnerId());
				if (ClanTable.getInstance().getClan(getOwnerId()).getWarehouse().getAdena() >= getLease())
				{
					if (_paidUntil != 0)
					{
						while (_paidUntil <= _time)
						{
							_paidUntil += CH_RATE;
						}
					}
					else
					{
						_paidUntil = _time + CH_RATE;
					}
					
					ClanTable.getInstance().getClan(getOwnerId()).getWarehouse().destroyItemByItemId(ItemProcessType.FEE, Inventory.ADENA_ID, getLease(), null, null);
					ThreadPool.schedule(new FeeTask(), _paidUntil - _time);
					_paid = true;
					updateDb();
				}
				else
				{
					_paid = false;
					if (_time > (_paidUntil + CH_RATE))
					{
						if (ClanHallTable.getInstance().loaded())
						{
							ClanHallAuctionManager.getInstance().initNPC(getId());
							ClanHallTable.getInstance().setFree(getId());
							clan.broadcastToOnlineMembers(new SystemMessage(SystemMessageId.THE_CLAN_HALL_FEE_IS_ONE_WEEK_OVERDUE_THEREFORE_THE_CLAN_HALL_OWNERSHIP_HAS_BEEN_REVOKED));
						}
						else
						{
							ThreadPool.schedule(new FeeTask(), 3000);
						}
					}
					else
					{
						updateDb();
						final SystemMessage sm = new SystemMessage(SystemMessageId.PAYMENT_FOR_YOUR_CLAN_HALL_HAS_NOT_BEEN_MADE_PLEASE_MAKE_PAYMENT_TO_YOUR_CLAN_WAREHOUSE_BY_S1_TOMORROW);
						sm.addInt(_lease);
						clan.broadcastToOnlineMembers(sm);
						if ((_time + (3600000 * 24)) <= (_paidUntil + CH_RATE))
						{
							ThreadPool.schedule(new FeeTask(), 3600000 * 24);
						}
						else
						{
							ThreadPool.schedule(new FeeTask(), (_paidUntil + CH_RATE) - _time);
						}
					}
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "", e);
			}
		}
	}
	
	/**
	 * Updates the current hall information in the database.<br>
	 * It saves the owner ID, payment expiration, and paid status.<br>
	 * This method handles the SQL execution for the {@code clanhall} table.
	 */
	@Override
	public void updateDb()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE clanhall SET ownerId=?, paidUntil=?, paid=? WHERE id=?"))
		{
			ps.setInt(1, getOwnerId());
			ps.setLong(2, _paidUntil);
			ps.setInt(3, _paid ? 1 : 0);
			ps.setInt(4, getId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: updateOwnerInDB(Pledge clan): " + e.getMessage(), e);
		}
	}
}
