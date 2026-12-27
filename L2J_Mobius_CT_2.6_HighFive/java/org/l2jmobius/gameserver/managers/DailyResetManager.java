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
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.Recommendations;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.OnDailyReset;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSignsFestival;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.ExNevitAdventTimeChange;
import org.l2jmobius.gameserver.network.serverpackets.ExVoteSystemInfo;

/**
 * Manages the server-wide daily reset process.<br>
 * This class handles resetting various game mechanics, rewards, and data structures at a scheduled time.<br>
 * It ensures that daily content is refreshed for all players on the {@code World}.
 * @author Mobius
 */
public class DailyResetManager
{
	private static final Logger LOGGER = Logger.getLogger(DailyResetManager.class.getName());
	
	private static final int[] RESET_SKILLS =
	{
		2510, // Wondrous Cubic
		22180, // Wondrous Cubic - 1 time use
	};
	public static final Set<Integer> RESET_ITEMS = new HashSet<>();
	
	/**
	 * Initializes the daily reset manager.<br>
	 * This constructor schedules the {@code onReset} task to run every day at 6:30 AM.<br>
	 * It also schedules a global save task to run every 30 minutes.
	 */
	protected DailyResetManager()
	{
		// Schedule reset everyday at 6:30.
		final long nextResetTime = TimeUtil.getNextTime(6, 30).getTimeInMillis();
		final long currentTime = System.currentTimeMillis();
		
		// Get today's 6:30 AM timestamp.
		final Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.HOUR_OF_DAY, 6);
		calendar.set(Calendar.MINUTE, 30);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		final long currentResetTime = calendar.getTimeInMillis();
		
		// Check if 24 hours have passed since the last daily reset.
		if ((currentTime < currentResetTime) || (GlobalVariablesManager.getInstance().getLong(GlobalVariablesManager.DAILY_TASK_RESET, 0) > currentResetTime))
		{
			LOGGER.info(getClass().getSimpleName() + ": Next schedule at " + TimeUtil.getDateTimeString(nextResetTime) + ".");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": Daily task will run now.");
			onReset();
		}
		
		// Clan leader changes also apply on server start, as after a regular maintenance or an unexpected server down.
		clanLeaderApply();
		
		// Daily reset task.
		final long startDelay = Math.max(0, nextResetTime - currentTime);
		ThreadPool.scheduleAtFixedRate(this::onReset, startDelay, 86400000); // 86400000 = 1 day
		
		// Global save task.
		ThreadPool.scheduleAtFixedRate(this::onSave, 1800000, 1800000); // 1800000 = 30 minutes
		
		// Castle tax rates set at the chamberlain take effect at midnight, a midnight missed while offline applies now.
		applyCastleTaxes();
		ThreadPool.scheduleAtFixedRate(this::applyCastleTaxes, TimeUtil.getNextTime(0, 0).getTimeInMillis() - System.currentTimeMillis(), 86400000); // 86400000 = 1 day
	}
	
	/**
	 * Performs the daily reset of all game tasks.<br>
	 * Updates global variables and resets various player mechanics.<br>
	 * Handles specific logic for weekly and monthly events.<br>
	 * Notifies listeners and saves current player variables.
	 */
	private void onReset()
	{
		LOGGER.info("Starting reset of daily tasks...");
		
		// Store last reset time.
		GlobalVariablesManager.getInstance().set(GlobalVariablesManager.DAILY_TASK_RESET, System.currentTimeMillis());
		
		// Wednesday weekly tasks.
		final Calendar calendar = Calendar.getInstance();
		if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY)
		{
			clanLeaderApply();
		}
		
		// Daily tasks.
		resetDailySkills();
		resetDailyItems();
		resetNevit();
		resetRecommends();
		PetitionManager.getInstance().clearCompletedPetitions(); // They count towards the daily limit.
		
		// Trigger daily reset event.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_DAILY_RESET))
		{
			EventDispatcher.getInstance().notifyEvent(new OnDailyReset());
		}
		
		// Store player variables.
		for (Player player : World.getPlayers())
		{
			player.getVariables().storeMe();
			player.getAccountVariables().storeMe();
		}
		
		LOGGER.info("Daily tasks reset completed.");
	}
	
	/**
	 * Applies the pending castle tax rates whose midnight has passed.
	 */
	private void applyCastleTaxes()
	{
		for (Castle castle : CastleManager.getInstance().getCastles())
		{
			castle.applyNextTaxPercent();
		}
	}
	
	/**
	 * Saves the current state of various game systems.<br>
	 * It stores data for {@code GlobalVariablesManager}.<br>
	 * It also saves {@code Olympiad} status if a competition is active.
	 */
	private void onSave()
	{
		GlobalVariablesManager.getInstance().storeMe();
		
		if (Olympiad.getInstance().inCompPeriod())
		{
			Olympiad.getInstance().saveOlympiadStatus();
			LOGGER.info("Olympiad System: Data updated.");
		}
		
		SevenSigns.getInstance().saveSevenSignsStatus();
		if (!SevenSigns.getInstance().isSealValidationPeriod())
		{
			SevenSignsFestival.getInstance().saveFestivalData(false);
		}
		LOGGER.info("SevenSigns: Data updated.");
	}
	
	/**
	 * Updates the leader of each clan in the database.<br>
	 * This method checks for new leader IDs and assigns them to the correct {@code ClanMember}.<br>
	 * It logs a message once all updates are complete.
	 */
	private void clanLeaderApply()
	{
		for (Clan clan : ClanTable.getInstance().getClans())
		{
			if (clan.getNewLeaderId() != 0)
			{
				final ClanMember member = clan.getClanMember(clan.getNewLeaderId());
				if (member == null)
				{
					continue;
				}
				
				clan.setNewLeader(member);
			}
		}
		
		LOGGER.info("Clan leaders have been updated.");
	}
	
	/**
	 * Resets the daily usage for specific skills.<br>
	 * This method removes records from the database for offline characters.<br>
	 * It iterates through all IDs defined in {@code RESET_SKILLS}.
	 */
	private void resetDailySkills()
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			for (int skillId : RESET_SKILLS)
			{
				try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_skills_save WHERE skill_id=? AND charId IN (SELECT charId FROM characters WHERE online = 0)"))
				{
					ps.setInt(1, skillId);
					ps.execute();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.severe(getClass().getSimpleName() + ": Could not reset daily skill reuse: " + e);
		}
		
		// Update data for online players.
		for (int skillId : RESET_SKILLS)
		{
			final Skill skill = SkillData.getInstance().getSkill(skillId, 1 /* No known need for more levels */);
			if (skill != null)
			{
				for (Player player : World.getPlayers())
				{
					if (player.hasSkillReuse(skill.getReuseHashCode()))
					{
						player.removeTimeStamp(skill);
					}
				}
			}
		}
		
		LOGGER.info("Daily skill reuse cleaned.");
	}
	
	/**
	 * Resets the daily reuse timers for specific items.<br>
	 * This method clears data for offline players in the database.<br>
	 * It also updates the inventory of all online {@code Player} objects.
	 */
	private void resetDailyItems()
	{
		// Update data for offline players.
		try (Connection con = DatabaseFactory.getConnection())
		{
			for (int itemId : RESET_ITEMS)
			{
				try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_item_reuse_save WHERE itemId=? AND charId IN (SELECT charId FROM characters WHERE online = 0)"))
				{
					ps.setInt(1, itemId);
					ps.execute();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not reset daily item reuse: ", e);
		}
		
		// Update data for online players.
		boolean update;
		for (Player player : World.getPlayers())
		{
			update = false;
			for (int itemId : RESET_ITEMS)
			{
				for (Item item : player.getInventory().getAllItemsByItemId(itemId))
				{
					player.getItemReuseTimeStamps().remove(item.getObjectId());
					update = true;
				}
			}
			
			if (update)
			{
				player.sendItemList(false);
			}
		}
		
		LOGGER.info("Daily item reuse cleaned.");
	}
	
	/**
	 * Resets the Nevit hunting time for all online players.<br>
	 * This method checks if {@code PlayerConfig.NEVIT_ENABLED} is {@code true}.<br>
	 * It updates the {@code hunting_time} variable to {@code 0} for every active {@code Player}.<br>
	 * A new {@code ExNevitAdventTimeChange} packet is sent to each player.
	 */
	private void resetNevit()
	{
		if (!PlayerConfig.NEVIT_ENABLED)
		{
			return;
		}
		
		for (Player player : World.getPlayers())
		{
			if ((player == null) || !player.isOnline())
			{
				continue;
			}
			
			player.getVariables().set("hunting_time", 0);
			player.sendPacket(new ExNevitAdventTimeChange(0, true));
		}
	}
	
	/**
	 * Resets the recommendation system data for all characters.<br>
	 * Updates the database records for character recommendations.<br>
	 * Synchronizes the local player data with the new values.<br>
	 * Sends updated information to all active players.
	 */
	private void resetRecommends()
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			try (PreparedStatement ps = con.prepareStatement("UPDATE character_reco_bonus SET rec_left=?, time_left=?, rec_have=0 WHERE rec_have <=  20"))
			{
				ps.setInt(1, 20); // Rec left = 20
				ps.setInt(2, 3600000); // Timer = 1 hour
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("UPDATE character_reco_bonus SET rec_left=?, time_left=?, rec_have=GREATEST(rec_have-20,0) WHERE rec_have > 20"))
			{
				ps.setInt(1, 20); // Rec left = 20
				ps.setInt(2, 3600000); // Timer = 1 hour
				ps.execute();
			}
		}
		catch (Exception e)
		{
			LOGGER.severe(getClass().getSimpleName() + ": Could not reset Recommendations System: " + e);
		}
		
		for (Player player : World.getPlayers())
		{
			final Recommendations recommendations = player.getRecommendations();
			recommendations.setLeft(0);
			recommendations.setHave(recommendations.getHave() - 20);
			player.sendPacket(new ExVoteSystemInfo(player));
			player.broadcastUserInfo();
		}
		
		// Refresh reco bonus for online players.
		if (PlayerConfig.NEVIT_ENABLED)
		{
			for (Player player : World.getPlayers())
			{
				if (player != null)
				{
					player.stopNevitHourglassTask();
					player.startNevitHourglassTask();
				}
			}
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code DailyResetManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The active {@code DailyResetManager} instance.
	 */
	public static DailyResetManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final DailyResetManager INSTANCE = new DailyResetManager();
	}
}
