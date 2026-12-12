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

import static org.l2jmobius.gameserver.entity.itemcontainer.Inventory.ADENA_ID;
import static org.l2jmobius.gameserver.entity.itemcontainer.Inventory.MAX_ADENA;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.sql.ClanHallTable;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.ItemContainer;
import org.l2jmobius.gameserver.managers.ClanHallAuctionManager;
import org.l2jmobius.gameserver.managers.IdManager;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the auction system specifically for items within a {@code Clan} hall.<br>
 * This class handles listing, viewing, and purchasing items from the residence auction house.
 */
public class ClanHallAuction
{
	protected static final Logger LOGGER = Logger.getLogger(ClanHallAuction.class.getName());
	private int _id = 0;
	private long _endDate;
	private int _highestBidderId = 0;
	private String _highestBidderName = "";
	private long _highestBidderMaxBid = 0;
	private int _itemId = 0;
	private String _itemName = "";
	private int _itemObjectId = 0;
	private final long _itemQuantity = 0;
	private String _itemType = "";
	private int _sellerId = 0;
	private String _sellerClanName = "";
	private String _sellerName = "";
	private long _currentBid = 0;
	private long _startingBid = 0;
	private String _description = "";
	
	private final Map<Integer, Bidder> _bidders = new ConcurrentHashMap<>();
	
	private static final String[] ItemTypeName =
	{
		"ClanHall"
	};
	
	public static class Bidder
	{
		private final String _name; // TODO replace with objId
		private final String _clanName;
		private long _bid;
		private final Calendar _timeBid;
		
		public Bidder(String name, String clanName, long bid, long timeBid)
		{
			_name = name;
			_clanName = clanName;
			_bid = bid;
			_timeBid = Calendar.getInstance();
			_timeBid.setTimeInMillis(timeBid);
		}
		
		public String getName()
		{
			return _name;
		}
		
		public String getClanName()
		{
			return _clanName;
		}
		
		public long getBid()
		{
			return _bid;
		}
		
		public Calendar getTimeBid()
		{
			return _timeBid;
		}
		
		public void setTimeBid(long timeBid)
		{
			_timeBid.setTimeInMillis(timeBid);
		}
		
		public void setBid(long bid)
		{
			_bid = bid;
		}
	}
	
	/** Task Sheduler for endAuction */
	public class AutoEndTask implements Runnable
	{
		@Override
		public void run()
		{
			try
			{
				endAuction();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "", e);
			}
		}
	}
	
	/**
	 * Creates a new {@code ClanHallAuction} instance using a specific ID.<br>
	 * This constructor loads the auction data and starts its automated tasks.
	 * @param auctionId The unique identifier for the auction.
	 */
	public ClanHallAuction(int auctionId)
	{
		_id = auctionId;
		load();
		startAutoTask();
	}
	
	/**
	 * Creates a new auction for an item in the Clan Hall.<br>
	 * This constructor initializes all necessary fields for the auction process.
	 * @param itemId The unique identifier of the item being auctioned.
	 * @param clan The {@code Clan} object representing the seller's group.
	 * @param delay The time in milliseconds until the auction ends.
	 * @param bid The starting amount for the auction.
	 * @param name The display name of the item.
	 * @param description The short description written by the seller.
	 */
	public ClanHallAuction(int itemId, Clan clan, long delay, long bid, String name, String description)
	{
		_id = itemId;
		_endDate = (((System.currentTimeMillis() + delay) / 3600000) + 1) * 3600000; // Ends on the next full hour.
		_itemId = itemId;
		_itemName = name;
		_itemType = "ClanHall";
		_sellerId = clan.getLeaderId();
		_sellerName = clan.getLeaderName();
		_sellerClanName = clan.getName();
		_startingBid = bid;
		_description = description.length() > 255 ? description.substring(0, 255) : description;
	}
	
	/**
	 * Loads the auction data from the database.<br>
	 * This method retrieves all fields for a specific {@code _id}.<br>
	 * It also calls {@code loadBid()} to populate bidding information.
	 */
	private void load()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("Select * from auction where id = ?"))
		{
			ps.setInt(1, _id);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					_currentBid = rs.getLong("currentBid");
					_endDate = rs.getLong("endDate");
					_itemId = rs.getInt("itemId");
					_itemName = rs.getString("itemName");
					_itemObjectId = rs.getInt("itemObjectId");
					_itemType = rs.getString("itemType");
					_sellerId = rs.getInt("sellerId");
					_sellerClanName = rs.getString("sellerClanName");
					_sellerName = rs.getString("sellerName");
					_startingBid = rs.getLong("startingBid");
					_description = rs.getString("description");
				}
			}
			
			loadBid();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: Auction.load(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Loads the highest bid and all bidder information from the database.<br>
	 * It populates the {@code _highestBidderId}, {@code _highestBidderName}, and {@code _highestBidderMaxBid} fields.<br>
	 * All bidders for this auction are also stored in the internal map.
	 */
	private void loadBid()
	{
		_highestBidderId = 0;
		_highestBidderName = "";
		_highestBidderMaxBid = 0;
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT bidderId, bidderName, maxBid, clan_name, time_bid FROM auction_bid WHERE auctionId = ? ORDER BY maxBid DESC, time_bid ASC"))
		{
			ps.setInt(1, _id);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					if (rs.isFirst())
					{
						_highestBidderId = rs.getInt("bidderId");
						_highestBidderName = rs.getString("bidderName");
						_highestBidderMaxBid = rs.getLong("maxBid");
					}
					
					_bidders.put(rs.getInt("bidderId"), new Bidder(rs.getString("bidderName"), rs.getString("clan_name"), rs.getLong("maxBid"), rs.getLong("time_bid")));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception: Auction.loadBid(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Schedules a background task to end the auction automatically.<br>
	 * It calculates the time remaining until the {@code _endDate}.<br>
	 * If the auction has already expired, it resets the date and schedules it for 7 days later.<br>
	 * The task is executed using the {@code ThreadPool} class.
	 */
	private void startAutoTask()
	{
		final long currentTime = System.currentTimeMillis();
		long taskDelay = 0;
		if (_endDate <= currentTime)
		{
			_endDate = currentTime + (7 * 24 * 3600000);
			saveAuctionDate();
		}
		else
		{
			taskDelay = _endDate - currentTime;
		}
		
		ThreadPool.schedule(new AutoEndTask(), taskDelay);
	}
	
	/**
	 * Converts an {@code AuctionItemType} enum value into its corresponding display name.<br>
	 * This method retrieves the string representation from a predefined array based on the enum's position.
	 * @param value The {@code AuctionItemType} to convert.
	 * @return The string name of the item type.
	 */
	public static String getItemTypeName(AuctionItemType value)
	{
		return ItemTypeName[value.ordinal()];
	}
	
	/**
	 * Updates the auction end date in the database.<br>
	 * This method uses the {@code _endDate} and {@code _id} fields to modify the record.<br>
	 * It logs an error if the database operation fails.
	 */
	private void saveAuctionDate()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("Update auction set endDate = ? where id = ?"))
		{
			ps.setLong(1, _endDate);
			ps.setInt(2, _id);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: saveAuctionDate(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Updates the current bid for an auction.<br>
	 * This method checks if the new {@code bid} is valid and higher than the previous maximum.<br>
	 * It also verifies if the {@code bidder} has enough currency to complete the transaction.
	 * @param bidder The {@code Player} who is placing the new bid.
	 * @param bid The amount of adena offered for the auction item.
	 */
	public synchronized void setBid(Player bidder, long bid)
	{
		// A rebid only pays the raise over the clan's own previous bid.
		final Bidder previousBid = _bidders.get(bidder.getClanId());
		final long requiredAdena = previousBid == null ? bid : bid - previousBid.getBid();
		if ((bid >= _startingBid) && ((previousBid == null) || (bid > previousBid.getBid())) && takeItem(bidder, requiredAdena))
		{
			updateInDB(bidder, bid);
			bidder.getClan().setAuctionBiddedAt(_id, true);
			return;
		}
		
		if ((bid < _startingBid) || ((previousBid != null) && (bid <= previousBid.getBid())))
		{
			bidder.sendPacket(SystemMessageId.YOUR_BID_PRICE_MUST_BE_HIGHER_THAN_THE_MINIMUM_PRICE_CURRENTLY_BEING_BID);
		}
	}
	
	/**
	 * Returns the auction item to a specific clan warehouse.<br>
	 * This method handles adena refunds and applies an optional tax penalty.<br>
	 * It ensures that the returned amount does not exceed the maximum adena limit.
	 * @param clanName The name of the clan receiving the items.
	 * @param quantity The total amount of adena to return.
	 * @param penalty If {@code true}, a 10% tax fee is deducted from the amount.
	 */
	private void returnItem(String clanName, long quantity, boolean penalty)
	{
		long amount = quantity;
		if (penalty)
		{
			amount *= 0.9; // take 10% tax fee if needed
		}
		
		final Clan clan = ClanTable.getInstance().getClanByName(clanName);
		if (clan == null)
		{
			LOGGER.warning("Clan " + clanName + " doesn't exist!");
			return;
		}
		
		final ItemContainer cwh = clan.getWarehouse();
		if (cwh == null)
		{
			LOGGER.warning("There has been a problem with " + clanName + "'s clan warehouse!");
			return;
		}
		
		// avoid overflow on return
		final long limit = MAX_ADENA - cwh.getAdena();
		amount = Math.min(amount, limit);
		cwh.addItem(ItemProcessType.REFUND, ADENA_ID, amount, null, null);
	}
	
	/**
	 * Checks if the bidder has enough adena to complete a purchase.<br>
	 * Deducts the required amount from the clan warehouse if successful.
	 * @param bidder The {@code Player} attempting to take the item.
	 * @param quantity The amount of adena to be deducted.
	 * @return {@code true} if the transaction succeeded, {@code false} otherwise.
	 */
	private boolean takeItem(Player bidder, long quantity)
	{
		if ((bidder.getClan() != null) && (bidder.getClan().getWarehouse().getAdena() >= quantity))
		{
			bidder.getClan().getWarehouse().destroyItemByItemId(ItemProcessType.BUY, ADENA_ID, quantity, bidder, bidder);
			return true;
		}
		
		bidder.sendPacket(SystemMessageId.THERE_IS_NOT_ENOUGH_ADENA_IN_THE_CLAN_HALL_WAREHOUSE);
		return false;
	}
	
	/**
	 * Updates the auction bid information in the database.<br>
	 * This method saves the new bid for a {@code Player}.<br>
	 * It handles both updating existing bids and inserting new ones.
	 * @param bidder The {@code Player} who is placing the bid.
	 * @param bid The amount of the bid being placed.
	 */
	private void updateInDB(Player bidder, long bid)
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			final int clanId = bidder.getClanId();
			if (_bidders.get(clanId) != null)
			{
				try (PreparedStatement ps = con.prepareStatement("UPDATE auction_bid SET bidderId=?, bidderName=?, maxBid=?, time_bid=? WHERE auctionId=? AND bidderId=?"))
				{
					ps.setInt(1, clanId);
					ps.setString(2, bidder.getClan().getLeaderName());
					ps.setLong(3, bid);
					ps.setLong(4, System.currentTimeMillis());
					ps.setInt(5, _id);
					ps.setInt(6, clanId);
					ps.execute();
				}
			}
			else
			{
				try (PreparedStatement ps = con.prepareStatement("INSERT INTO auction_bid (id, auctionId, bidderId, bidderName, maxBid, clan_name, time_bid) VALUES (?, ?, ?, ?, ?, ?, ?)"))
				{
					ps.setInt(1, IdManager.getInstance().getNextId());
					ps.setInt(2, _id);
					ps.setInt(3, clanId);
					ps.setString(4, bidder.getName());
					ps.setLong(5, bid);
					ps.setString(6, bidder.getClan().getName());
					ps.setLong(7, System.currentTimeMillis());
					ps.execute();
				}
			}
			
			final long currentTime = System.currentTimeMillis();
			final Bidder currentBidder = _bidders.get(clanId);
			if (currentBidder == null)
			{
				_bidders.put(clanId, new Bidder(bidder.getClan().getLeaderName(), bidder.getClan().getName(), bid, currentTime));
			}
			else
			{
				currentBidder.setBid(bid);
				currentBidder.setTimeBid(currentTime);
			}
			
			// Bids are hidden, only a higher bid takes the lead so equal bids stay with the earliest.
			if (bid > _highestBidderMaxBid)
			{
				_highestBidderId = clanId;
				_highestBidderMaxBid = bid;
				_highestBidderName = bidder.getClan().getLeaderName();
			}
			
			bidder.sendPacket(SystemMessageId.YOUR_BID_HAS_BEEN_SUCCESSFULLY_PLACED);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: Auction.updateInDB(Player bidder, int bid): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Removes all bids associated with this auction from the database.<br>
	 * Returns items to bidders if they no longer have a valid hideout.<br>
	 * Sends a success message to players who won the auction.<br>
	 * Clears the internal list of bidders.
	 */
	private void removeBids()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM auction_bid WHERE auctionId=?"))
		{
			ps.setInt(1, _id);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: Auction.deleteFromDB(): " + e.getMessage(), e);
		}
		
		for (Bidder b : _bidders.values())
		{
			final String clanName = b.getClanName();
			if (ClanTable.getInstance().getClanByName(clanName).getHideoutId() == 0)
			{
				returnItem(clanName, b.getBid(), true); // 10 % tax
			}
			else if (World.getPlayer(b.getName()) != null)
			{
				World.getPlayer(b.getName()).sendMessage("Congratulation you have won ClanHall!");
			}
			
			ClanTable.getInstance().getClanByName(clanName).setAuctionBiddedAt(0, true);
		}
		
		_bidders.clear();
	}
	
	/**
	 * Removes this auction from the active manager.<br>
	 * Deletes the auction record from the database using the {@code _itemId}.<br>
	 * Logs an error if the database operation fails.
	 */
	public void deleteAuctionFromDB()
	{
		ClanHallAuctionManager.getInstance().getAuctions().remove(this);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM auction WHERE itemId=?"))
		{
			ps.setInt(1, _itemId);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: Auction.deleteFromDB(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Finalizes the auction process for a specific item.<br>
	 * Checks if any bids were placed and handles the distribution of items or currency.<br>
	 * Updates the database and sets the new owner of the hall if successful.
	 */
	public void endAuction()
	{
		if (ClanHallTable.getInstance().loaded())
		{
			if ((_highestBidderId == 0) && (_sellerId == 0))
			{
				startAutoTask();
				return;
			}
			
			if ((_highestBidderId == 0) && (_sellerId > 0))
			{
				// Unsold: the hall stays with the seller, the deposit is not refunded.
				deleteAuctionFromDB();
				return;
			}
			
			if (_sellerId > 0)
			{
				returnItem(_sellerClanName, _highestBidderMaxBid, true);
				returnItem(_sellerClanName, ClanHallTable.getInstance().getAuctionableHallById(_itemId).getDeposit(), false);
			}
			
			deleteAuctionFromDB();
			final Clan clan = ClanTable.getInstance().getClanByName(_bidders.get(_highestBidderId).getClanName());
			_bidders.remove(_highestBidderId);
			clan.setAuctionBiddedAt(0, true);
			removeBids();
			ClanHallTable.getInstance().setOwner(_itemId, clan);
			
			// The winner is told and the previous residents leave the hall.
			final SystemMessage sm = new SystemMessage(SystemMessageId.THE_CLAN_HALL_WHICH_WAS_PUT_UP_FOR_AUCTION_HAS_BEEN_AWARDED_TO_S1_CLAN);
			sm.addString(clan.getName());
			clan.broadcastToOnlineMembers(sm);
			ClanHallTable.getInstance().getAuctionableHallById(_itemId).banishForeigners();
		}
		else
		{
			/** Task waiting ClanHallManager is loaded every 3s */
			ThreadPool.schedule(new AutoEndTask(), 3000);
		}
	}
	
	/**
	 * Removes a specific bid from the auction.<br>
	 * This method deletes the record from the database for the given bidder.<br>
	 * It also returns any items associated with that bid to the player.<br>
	 * Finally, it refreshes the current highest bid data.
	 * @param bidder The unique identifier of the player who placed the bid.
	 */
	public synchronized void cancelBid(int bidder)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM auction_bid WHERE auctionId=? AND bidderId=?"))
		{
			ps.setInt(1, _id);
			ps.setInt(2, bidder);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: Auction.cancelBid(String bidder): " + e.getMessage(), e);
		}
		
		final String clanName = _bidders.get(bidder).getClanName();
		returnItem(clanName, _bidders.get(bidder).getBid(), true);
		ClanTable.getInstance().getClanByName(clanName).setAuctionBiddedAt(0, true);
		_bidders.clear();
		loadBid();
	}
	
	/**
	 * Cancels the current auction.<br>
	 * This method removes the auction from the database.<br>
	 * It also clears all existing bids associated with this auction.
	 */
	public void cancelAuction()
	{
		deleteAuctionFromDB();
		removeBids();
	}
	
	/**
	 * Finalizes the auction process.<br>
	 * Adds this auction to the {@code ClanHallAuctionManager} instance.<br>
	 * Saves all current auction details into the database.
	 * @param seller The {@code Player} confirming the sale, whose clan pays the hall lease.
	 * @return {@code true} if the auction was registered, {@code false} otherwise.
	 */
	public boolean confirmAuction(Player seller)
	{
		// A second confirm must not register the same auction twice.
		if (ClanHallAuctionManager.getInstance().getAuctions().contains(this))
		{
			return false;
		}
		
		// The seller clan pays the deposit of the hall it puts up for sale, endAuction gives it back.
		if (!takeItem(seller, ClanHallTable.getInstance().getAuctionableHallById(_itemId).getDeposit()))
		{
			return false;
		}
		
		ClanHallAuctionManager.getInstance().getAuctions().add(this);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO auction (id, sellerId, sellerName, sellerClanName, itemType, itemId, itemObjectId, itemName, itemQuantity, startingBid, currentBid, endDate, description) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"))
		{
			ps.setInt(1, _id);
			ps.setInt(2, _sellerId);
			ps.setString(3, _sellerName);
			ps.setString(4, _sellerClanName);
			ps.setString(5, _itemType);
			ps.setInt(6, _itemId);
			ps.setInt(7, _itemObjectId);
			ps.setString(8, _itemName);
			ps.setLong(9, _itemQuantity);
			ps.setLong(10, _startingBid);
			ps.setLong(11, _currentBid);
			ps.setLong(12, _endDate);
			ps.setString(13, _description);
			ps.execute();
			ps.close();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Exception: Auction.load(): " + e.getMessage(), e);
		}
		
		return true;
	}
	
	/**
	 * Retrieves the unique identifier for this auction.
	 * @return the {@code int} id of the auction.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the current highest bid for this auction.<br>
	 * This value represents the amount of {@code adena} currently offered.
	 * @return The current bid amount as a {@code long}.
	 */
	public long getCurrentBid()
	{
		return _currentBid;
	}
	
	/**
	 * Retrieves the end time of the auction.<br>
	 * The value is returned as a {@code long}.
	 * @return The timestamp when the auction ends.
	 */
	public long getEndDate()
	{
		return _endDate;
	}
	
	/**
	 * Retrieves the unique identifier of the player who placed the highest bid.
	 * @return The {@code int} ID of the highest bidder.
	 */
	public int getHighestBidderId()
	{
		return _highestBidderId;
	}
	
	/**
	 * Retrieves the name of the player who placed the highest bid.<br>
	 * This value is stored in the {@code _highestBidderName} field.
	 * @return The name of the highest bidder as a {@code String}.
	 */
	public String getHighestBidderName()
	{
		return _highestBidderName;
	}
	
	/**
	 * Retrieves the maximum bid amount from the highest bidder.<br>
	 * This value represents the current winning price for the auction.
	 * @return The maximum bid as a {@code long}.
	 */
	public long getHighestBidderMaxBid()
	{
		return _highestBidderMaxBid;
	}
	
	/**
	 * Retrieves the unique identifier of the item being auctioned.
	 * @return the {@code int} ID of the auction item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the description shown for this auction.
	 * @return the seller description, or the clan hall description when the seller wrote none
	 */
	public String getDescription()
	{
		return _description.isEmpty() ? ClanHallTable.getInstance().getAuctionableHallById(_itemId).getDesc() : _description;
	}
	
	/**
	 * Retrieves the name of the item being auctioned.
	 * @return The {@code String} name of the item.
	 */
	public String getItemName()
	{
		return _itemName;
	}
	
	/**
	 * Retrieves the unique object ID of the item being auctioned.<br>
	 * This is different from the base item ID.
	 * @return The {@code int} value representing the unique object ID.
	 */
	public int getItemObjectId()
	{
		return _itemObjectId;
	}
	
	/**
	 * Retrieves the total quantity of the item being auctioned.<br>
	 * This value represents how many units are available in this specific auction.
	 * @return The number of items associated with this auction as a {@code long}.
	 */
	public long getItemQuantity()
	{
		return _itemQuantity;
	}
	
	/**
	 * Retrieves the type of the item being auctioned.
	 * @return The {@code String} representation of the item type.
	 */
	public String getItemType()
	{
		return _itemType;
	}
	
	/**
	 * Retrieves the unique identifier of the seller.
	 * @return The {@code int} ID of the seller.
	 */
	public int getSellerId()
	{
		return _sellerId;
	}
	
	/**
	 * Retrieves the name of the seller for this auction.
	 * @return The {@code String} name of the seller.
	 */
	public String getSellerName()
	{
		return _sellerName;
	}
	
	/**
	 * Retrieves the name of the clan that is selling the item.
	 * @return The name of the seller clan as a {@code String}.
	 */
	public String getSellerClanName()
	{
		return _sellerClanName;
	}
	
	/**
	 * Retrieves the initial bid amount for this auction.
	 * @return The starting bid as a {@code long}.
	 */
	public long getStartingBid()
	{
		return _startingBid;
	}
	
	/**
	 * Retrieves all current bidders for this auction.
	 * @return A {@code Map} where the key is the bidder ID and the value is the {@code Bidder} object.
	 */
	public Map<Integer, Bidder> getBidders()
	{
		return _bidders;
	}
}
