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
package org.l2jmobius.gameserver.mechanics.olympiad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.custom.DualboxCheckConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.AntiFeedManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the core logic and lifecycle of the Olympiad system.<br>
 * This class handles event registration, competition rules, and player participation.<br>
 * It coordinates interactions between players, categories, and rewards.
 * @author godson, Mobius
 */
public class Olympiad extends ListenersContainer
{
	protected static final Logger LOGGER = Logger.getLogger(Olympiad.class.getName());
	protected static final Logger LOGGER_OLYMPIAD = Logger.getLogger("olympiad");
	
	private static final Map<Integer, StatSet> NOBLES = new ConcurrentHashMap<>();
	protected static List<StatSet> HEROS_TO_BE;
	private static Map<Integer, Integer> NOBLES_RANK = new HashMap<>();
	private static List<Player> _nonClassBasedRegisters;
	private static Map<Integer, List<Player>> _classBasedRegisters;
	
	public static final String OLYMPIAD_HTML_PATH = "data/html/olympiad/";
	private static final String OLYMPIAD_LOAD_DATA = "SELECT current_cycle, period, olympiad_end, validation_end, next_weekly_change FROM olympiad_data WHERE id = 0";
	private static final String OLYMPIAD_SAVE_DATA = "INSERT INTO olympiad_data (id, current_cycle, period, olympiad_end, validation_end, next_weekly_change) VALUES (0,?,?,?,?,?) ON DUPLICATE KEY UPDATE current_cycle=?, period=?, olympiad_end=?, validation_end=?, next_weekly_change=?";
	private static final String OLYMPIAD_LOAD_NOBLES = "SELECT olympiad_nobles.charId, olympiad_nobles.class_id, characters.char_name, olympiad_nobles.olympiad_points, olympiad_nobles.competitions_done, olympiad_nobles.competitions_won, olympiad_nobles.competitions_lost, olympiad_nobles.competitions_drawn FROM olympiad_nobles, characters WHERE characters.charId = olympiad_nobles.charId";
	private static final String OLYMPIAD_SAVE_NOBLES = "INSERT INTO olympiad_nobles (`charId`,`class_id`,`olympiad_points`,`competitions_done`,`competitions_won`,`competitions_lost`,`competitions_drawn`) VALUES (?,?,?,?,?,?,?)";
	private static final String OLYMPIAD_UPDATE_NOBLES = "UPDATE olympiad_nobles SET olympiad_points = ?, competitions_done = ?, competitions_won = ?, competitions_lost = ?, competitions_drawn = ? WHERE charId = ?";
	private static final String OLYMPIAD_GET_HEROS = "SELECT olympiad_nobles.charId, characters.char_name, olympiad_nobles.olympiad_points, olympiad_nobles.competitions_done, olympiad_nobles.competitions_won FROM olympiad_nobles, characters WHERE characters.charId = olympiad_nobles.charId AND olympiad_nobles.class_id = ? AND olympiad_nobles.competitions_done >= 5 AND olympiad_nobles.competitions_won > 0 ORDER BY olympiad_nobles.olympiad_points DESC, olympiad_nobles.competitions_won DESC, (olympiad_nobles.competitions_won / olympiad_nobles.competitions_done) DESC";
	private static final String GET_ALL_CLASSIFIED_NOBLESS = "SELECT charId from olympiad_nobles_eom WHERE competitions_done >= 9 ORDER BY olympiad_points DESC, competitions_done DESC, competitions_won DESC";
	private static final String GET_EACH_CLASS_LEADER = "SELECT characters.char_name, olympiad_nobles_eom.olympiad_points from olympiad_nobles_eom, characters WHERE characters.charId = olympiad_nobles_eom.charId AND olympiad_nobles_eom.class_id = ? AND olympiad_nobles_eom.competitions_done >= 4 ORDER BY olympiad_nobles_eom.olympiad_points DESC, olympiad_nobles_eom.competitions_done DESC, olympiad_nobles_eom.competitions_won DESC LIMIT 15";
	private static final String GET_EACH_CLASS_LEADER_CURRENT = "SELECT characters.char_name, olympiad_nobles.olympiad_points from olympiad_nobles, characters WHERE characters.charId = olympiad_nobles.charId AND olympiad_nobles.class_id = ? AND olympiad_nobles.competitions_done >= 4 ORDER BY olympiad_nobles.olympiad_points DESC, olympiad_nobles.competitions_done DESC, olympiad_nobles.competitions_won DESC LIMIT 15";
	private static final String GET_EACH_CLASS_LEADER_SOULHOUND = "SELECT characters.char_name, olympiad_nobles_eom.olympiad_points from olympiad_nobles_eom, characters WHERE characters.charId = olympiad_nobles_eom.charId AND (olympiad_nobles_eom.class_id = ? OR olympiad_nobles_eom.class_id = 133) AND olympiad_nobles_eom.competitions_done >= 4 ORDER BY olympiad_nobles_eom.olympiad_points DESC, olympiad_nobles_eom.competitions_done DESC, olympiad_nobles_eom.competitions_won DESC LIMIT 15";
	private static final String GET_EACH_CLASS_LEADER_CURRENT_SOULHOUND = "SELECT characters.char_name, olympiad_nobles.olympiad_points from olympiad_nobles, characters WHERE characters.charId = olympiad_nobles.charId AND (olympiad_nobles.class_id = ? OR olympiad_nobles.class_id = 133) AND olympiad_nobles.competitions_done >= 4 ORDER BY olympiad_nobles.olympiad_points DESC, olympiad_nobles.competitions_done DESC, olympiad_nobles.competitions_won DESC LIMIT 15";
	
	private static final String REMOVE_UNCLAIMED_POINTS = "DELETE FROM character_variables WHERE charId=? AND var=?";
	private static final String INSERT_UNCLAIMED_POINTS = "INSERT INTO character_variables (charId, var, val) VALUES (?, ?, ?)";
	public static final String UNCLAIMED_OLYMPIAD_PASSES_VAR = "UNCLAIMED_OLYMPIAD_POINTS";
	
	private static final String OLYMPIAD_DELETE_ALL = "TRUNCATE olympiad_nobles";
	private static final String OLYMPIAD_MONTH_CLEAR = "TRUNCATE olympiad_nobles_eom";
	private static final String OLYMPIAD_MONTH_CREATE = "INSERT INTO olympiad_nobles_eom SELECT * FROM olympiad_nobles";
	private static final int[] HERO_IDS =
	{
		88,
		89,
		90,
		91,
		92,
		93,
		94,
		95,
		96,
		97,
		98,
		99,
		100,
		101,
		102,
		103,
		104,
		105,
		106,
		107,
		108,
		109,
		110,
		111,
		112,
		113,
		114,
		115,
		116,
		117,
		118,
		131,
		132,
		133,
		134
	};
	
	private static final int COMP_START = OlympiadConfig.OLYMPIAD_START_TIME; // 6PM
	private static final int COMP_MIN = OlympiadConfig.OLYMPIAD_MIN; // 00 mins
	private static final long COMP_PERIOD = OlympiadConfig.OLYMPIAD_CPERIOD; // 6 hours
	protected static final long WEEKLY_PERIOD = OlympiadConfig.OLYMPIAD_WPERIOD; // 1 week
	protected static final long VALIDATION_PERIOD = OlympiadConfig.OLYMPIAD_VPERIOD; // 24 hours
	
	protected static final int DEFAULT_POINTS = OlympiadConfig.OLYMPIAD_START_POINTS;
	protected static final int WEEKLY_POINTS = OlympiadConfig.OLYMPIAD_WEEKLY_POINTS;
	
	public static final String CHAR_ID = "charId";
	public static final String CLASS_ID = "class_id";
	public static final String CHAR_NAME = "char_name";
	public static final String POINTS = "olympiad_points";
	public static final String COMP_DONE = "competitions_done";
	public static final String COMP_WON = "competitions_won";
	public static final String COMP_LOST = "competitions_lost";
	public static final String COMP_DRAWN = "competitions_drawn";
	
	protected long _olympiadEnd;
	protected long _validationEnd;
	
	/**
	 * The current period of the olympiad.<br>
	 * <b>0 -</b> Competition period<br>
	 * <b>1 -</b> Validation Period
	 */
	protected int _period;
	protected long _nextWeeklyChange;
	protected int _currentCycle;
	private long _compEnd;
	private Calendar _compStart;
	protected static boolean _inCompPeriod;
	protected static boolean _compStarted = false;
	protected ScheduledFuture<?> _scheduledCompStart;
	protected ScheduledFuture<?> _scheduledCompEnd;
	protected ScheduledFuture<?> _scheduledOlympiadEnd;
	protected ScheduledFuture<?> _scheduledWeeklyTask;
	protected ScheduledFuture<?> _scheduledValdationTask;
	
	/**
	 * Initializes the {@code Olympiad} system if it is enabled in the configuration.<br>
	 * This method loads necessary data and registers events with the {@code AntiFeedManager}.<br>
	 * It also calls {@code init} if no period is specified.
	 */
	Olympiad()
	{
		if (OlympiadConfig.OLYMPIAD_ENABLED)
		{
			load();
			AntiFeedManager.getInstance().registerEvent(AntiFeedManager.OLYMPIAD_ID);
			
			if (_period == 0)
			{
				init();
			}
		}
		else
		{
			LOGGER.log(Level.INFO, "Disabled.");
		}
	}
	
	/**
	 * Retrieves the total number of stadiums available.<br>
	 * This value is derived from the {@code OlympiadManager} configuration.
	 * @return The count of stadiums as an {@code Integer}.
	 */
	public static Integer getStadiumCount()
	{
		return OlympiadManager.STADIUMS.length;
	}
	
	/**
	 * Loads the olympiad data from the database.<br>
	 * This method initializes the current cycle, period, and end times.<br>
	 * It also populates the noble statistics into the {@code NOBLES} map.<br>
	 * Finally, it logs the remaining time until the next event.
	 */
	private void load()
	{
		NOBLES.clear();
		
		boolean loaded = false;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(OLYMPIAD_LOAD_DATA);
			ResultSet rset = statement.executeQuery())
		{
			while (rset.next())
			{
				_currentCycle = rset.getInt("current_cycle");
				_period = rset.getInt("period");
				_olympiadEnd = rset.getLong("olympiad_end");
				_validationEnd = rset.getLong("validation_end");
				_nextWeeklyChange = rset.getLong("next_weekly_change");
				loaded = true;
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Olympiad System: Error loading olympiad data from database: ", e);
		}
		
		if (!loaded)
		{
			_currentCycle = 1;
			_period = 0;
			_olympiadEnd = 0;
			_validationEnd = 0;
			_nextWeeklyChange = 0;
		}
		
		final long currentTime = System.currentTimeMillis();
		switch (_period)
		{
			case 0:
			{
				if ((_olympiadEnd == 0) || (_olympiadEnd < currentTime))
				{
					setNewOlympiadEnd();
				}
				else
				{
					scheduleWeeklyChange();
				}
				break;
			}
			case 1:
			{
				if (_validationEnd > currentTime)
				{
					loadNoblesRank();
					_scheduledValdationTask = ThreadPool.schedule(new ValidationEndTask(), getMillisToValidationEnd());
				}
				else
				{
					_currentCycle++;
					_period = 0;
					deleteNobles();
					setNewOlympiadEnd();
				}
				break;
			}
			default:
			{
				LOGGER.warning("Olympiad System: Omg something went wrong in loading!! Period = " + _period);
				return;
			}
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(OLYMPIAD_LOAD_NOBLES);
			ResultSet rset = statement.executeQuery())
		{
			StatSet statData;
			while (rset.next())
			{
				statData = new StatSet();
				final int charId = rset.getInt(CHAR_ID);
				statData.set(CLASS_ID, rset.getInt(CLASS_ID));
				statData.set(CHAR_NAME, rset.getString(CHAR_NAME));
				final int compDone = rset.getInt(COMP_DONE);
				statData.set(POINTS, Math.clamp(rset.getInt(POINTS), 0, (OlympiadConfig.OLYMPIAD_MAX_POINTS * compDone) + (OlympiadConfig.OLYMPIAD_WEEKLY_POINTS * 4)));
				statData.set(COMP_DONE, compDone);
				statData.set(COMP_WON, rset.getInt(COMP_WON));
				statData.set(COMP_LOST, rset.getInt(COMP_LOST));
				statData.set(COMP_DRAWN, rset.getInt(COMP_DRAWN));
				statData.set("to_save", false);
				
				NOBLES.put(charId, statData);
			}
			
			rset.close();
			statement.close();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Olympiad System: Error loading noblesse data from database: ", e);
		}
		
		LOGGER.info("Olympiad System: Loading Olympiad System....");
		if (_period == 0)
		{
			LOGGER.info("Olympiad System: Currently in Olympiad Period");
		}
		else
		{
			LOGGER.info("Olympiad System: Currently in Validation Period");
		}
		
		long milliToEnd;
		if (_period == 0)
		{
			milliToEnd = getMillisToOlympiadEnd();
		}
		else
		{
			milliToEnd = getMillisToValidationEnd();
		}
		
		final double numSecs = (milliToEnd / 1000) % 60;
		double countDown = ((milliToEnd / 1000.) - numSecs) / 60;
		final int numMins = (int) (countDown % 60);
		countDown = (countDown - numMins) / 60;
		final int numHours = (int) (countDown % 24);
		final int numDays = (int) ((countDown - numHours) / 24);
		
		LOGGER.info("Olympiad System: " + numDays + " days, " + numHours + " hours and " + numMins + " mins until period ends.");
		
		if (_period == 0)
		{
			milliToEnd = getMillisToWeekChange();
			final double numSecs2 = (milliToEnd / 1000) % 60;
			double countDown2 = ((milliToEnd / 1000.) - numSecs2) / 60;
			final int numMins2 = (int) (countDown % 60);
			countDown2 = (countDown2 - numMins) / 60;
			final int numHours2 = (int) (countDown2 % 24);
			final int numDays2 = (int) ((countDown2 - numHours) / 24);
			
			LOGGER.info("Olympiad System: Next weekly change is in " + numDays2 + " days, " + numHours2 + " hours and " + numMins2 + " mins.");
		}
		
		LOGGER.info("Olympiad System: Loaded " + NOBLES.size() + " Nobles");
	}
	
	/**
	 * Loads the ranking data for nobles from the database.<br>
	 * This method populates the {@code NOBLES_RANK} map based on character positions.<br>
	 * It also updates and stores unclaimed olympiad points for all active nobles.
	 */
	public void loadNoblesRank()
	{
		NOBLES_RANK.clear();
		final Map<Integer, Integer> tmpPlace = new HashMap<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(GET_ALL_CLASSIFIED_NOBLESS);
			ResultSet rset = statement.executeQuery())
		{
			int place = 1;
			while (rset.next())
			{
				tmpPlace.put(rset.getInt(CHAR_ID), place++);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Olympiad System: Error loading noblesse data from database for Ranking: ", e);
		}
		
		final int tmpPlaceSize = tmpPlace.size();
		int rank1 = (int) Math.round(tmpPlaceSize * 0.01);
		int rank2 = (int) Math.round(tmpPlaceSize * 0.10);
		int rank3 = (int) Math.round(tmpPlaceSize * 0.25);
		int rank4 = (int) Math.round(tmpPlaceSize * 0.50);
		if (rank1 == 0)
		{
			rank1 = 1;
			rank2++;
			rank3++;
			rank4++;
		}
		
		for (Entry<Integer, Integer> chr : tmpPlace.entrySet())
		{
			final Integer key = chr.getKey();
			if (chr.getValue() <= rank1)
			{
				NOBLES_RANK.put(key, 1);
			}
			else if (tmpPlace.get(key) <= rank2)
			{
				NOBLES_RANK.put(key, 2);
			}
			else if (tmpPlace.get(key) <= rank3)
			{
				NOBLES_RANK.put(key, 3);
			}
			else if (tmpPlace.get(key) <= rank4)
			{
				NOBLES_RANK.put(key, 4);
			}
			else
			{
				NOBLES_RANK.put(key, 5);
			}
		}
		
		// Store remaining hero reward points to player variables.
		final Map<Integer, Integer> absent = new HashMap<>();
		for (int noblesId : NOBLES.keySet())
		{
			final int points = getNoblessePasses(noblesId);
			if (points <= 0)
			{
				continue;
			}
			
			final Player player = World.getPlayer(noblesId);
			if (player == null)
			{
				absent.put(Integer.valueOf(noblesId), Integer.valueOf(points));
				continue;
			}
			
			player.getVariables().set(UNCLAIMED_OLYMPIAD_PASSES_VAR, points);
		}
		
		if (absent.isEmpty())
		{
			return;
		}
		
		// One connection carries every noble who is away, where each of them used to take two of its own.
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement remove = con.prepareStatement(REMOVE_UNCLAIMED_POINTS);
			PreparedStatement insert = con.prepareStatement(INSERT_UNCLAIMED_POINTS))
		{
			for (Entry<Integer, Integer> entry : absent.entrySet())
			{
				// The previous record goes before the new value takes its place.
				remove.setInt(1, entry.getKey().intValue());
				remove.setString(2, UNCLAIMED_OLYMPIAD_PASSES_VAR);
				remove.execute();
				
				insert.setInt(1, entry.getKey().intValue());
				insert.setString(2, UNCLAIMED_OLYMPIAD_PASSES_VAR);
				insert.setString(3, String.valueOf(entry.getValue()));
				insert.execute();
			}
		}
		catch (SQLException e)
		{
			LOGGER.warning("Olympiad System: Couldn't store unclaimed olympiad points to DB!");
		}
	}
	
	/**
	 * Initializes the competition period settings.<br>
	 * This method calculates the start and end times for the olympiad.<br>
	 * It schedules the {@code OlympiadEndTask} if it is not already running.<br>
	 * It also updates the current competition status.
	 */
	protected void init()
	{
		if (_period == 1)
		{
			return;
		}
		
		_nonClassBasedRegisters = new ArrayList<>();
		_classBasedRegisters = new HashMap<>();
		
		_compStart = Calendar.getInstance();
		if (OlympiadConfig.OLYMPIAD_USE_CUSTOM_PERIOD_SETTINGS)
		{
			final int currentDay = _compStart.get(Calendar.DAY_OF_WEEK);
			boolean dayFound = false;
			int dayCounter = 0;
			for (int i = currentDay; i < 8; i++)
			{
				if (OlympiadConfig.OLYMPIAD_COMPETITION_DAYS.contains(i))
				{
					dayFound = true;
					break;
				}
				
				dayCounter++;
			}
			
			if (!dayFound)
			{
				for (int i = 1; i < 8; i++)
				{
					if (OlympiadConfig.OLYMPIAD_COMPETITION_DAYS.contains(i))
					{
						break;
					}
					
					dayCounter++;
				}
			}
			
			if (dayCounter > 0)
			{
				_compStart.add(Calendar.DAY_OF_MONTH, dayCounter);
			}
		}
		
		_compStart.set(Calendar.HOUR_OF_DAY, COMP_START);
		_compStart.set(Calendar.MINUTE, COMP_MIN);
		_compEnd = _compStart.getTimeInMillis() + COMP_PERIOD;
		
		if (_scheduledOlympiadEnd != null)
		{
			_scheduledOlympiadEnd.cancel(true);
		}
		
		_scheduledOlympiadEnd = ThreadPool.schedule(new OlympiadEndTask(), getMillisToOlympiadEnd());
		
		updateCompStatus();
	}
	
	protected class OlympiadEndTask implements Runnable
	{
		@Override
		public void run()
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.PERIOD_S1_OF_THE_GRAND_OLYMPIAD_GAMES_HAS_NOW_ENDED);
			sm.addInt(_currentCycle);
			
			World.broadcastToAllOnlinePlayers(sm);
			World.broadcastToAllOnlinePlayers("Olympiad Validation Period has began");
			
			if (_scheduledWeeklyTask != null)
			{
				_scheduledWeeklyTask.cancel(true);
			}
			
			saveNobleData();
			
			_period = 1;
			sortHerosToBe();
			Hero.getInstance().resetData();
			Hero.getInstance().computeNewHeroes(HEROS_TO_BE);
			
			saveOlympiadStatus();
			updateMonthlyData();
			
			final Calendar validationEnd = Calendar.getInstance();
			_validationEnd = validationEnd.getTimeInMillis() + VALIDATION_PERIOD;
			
			loadNoblesRank();
			_scheduledValdationTask = ThreadPool.schedule(new ValidationEndTask(), getMillisToValidationEnd());
		}
	}
	
	protected class ValidationEndTask implements Runnable
	{
		@Override
		public void run()
		{
			World.broadcastToAllOnlinePlayers("Olympiad Validation Period has ended");
			_period = 0;
			_currentCycle++;
			deleteNobles();
			setNewOlympiadEnd();
			init();
		}
	}
	
	/**
	 * Registers a {@code Player} for the Olympiad competition.<br>
	 * This method checks if the player meets all requirements such as being a noble and having enough points.<br>
	 * It handles registration for both class-based and non-class-based game types.
	 * @param noble The {@code Player} attempting to register.
	 * @param classBased A boolean indicating if the registration is for a class-based game.
	 * @return {@code true} if the player was successfully registered, otherwise {@code false}.
	 */
	public boolean registerNoble(Player noble, boolean classBased)
	{
		SystemMessage sm;
		
		/*
		 * if (_compStarted) { noble.sendMessage("Cannot Register whilst competition is under way"); return false; }
		 */
		
		if (!_inCompPeriod)
		{
			sm = new SystemMessage(SystemMessageId.THE_GRAND_OLYMPIAD_GAMES_ARE_NOT_CURRENTLY_IN_PROGRESS);
			noble.sendPacket(sm);
			return false;
		}
		
		if (noble.isFishing())
		{
			noble.sendPacket(SystemMessageId.YOU_CANNOT_DO_THAT_WHILE_FISHING);
			return false;
		}
		
		if (!noble.isNoble())
		{
			sm = new SystemMessage(SystemMessageId.C1_DOES_NOT_MEET_THE_PARTICIPATION_REQUIREMENTS_ONLY_NOBLESSE_CAN_PARTICIPATE_IN_THE_OLYMPIAD);
			sm.addPcName(noble);
			noble.sendPacket(sm);
			return false;
		}
		
		/** Begin Olympiad Restrictions */
		final int playerClassId = noble.getPlayerClass().getId();
		if (noble.getBaseClass() != playerClassId)
		{
			sm = new SystemMessage(SystemMessageId.C1_DOES_NOT_MEET_THE_PARTICIPATION_REQUIREMENTS_A_SUB_CLASS_CHARACTER_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD);
			sm.addPcName(noble);
			noble.sendPacket(sm);
			return false;
		}
		
		if (noble.isCursedWeaponEquipped())
		{
			sm = new SystemMessage(SystemMessageId.C1_DOES_NOT_MEET_THE_PARTICIPATION_REQUIREMENTS_THE_OWNER_OF_S2_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD);
			sm.addPcName(noble);
			sm.addItemName(noble.getCursedWeaponEquippedId());
			noble.sendPacket(sm);
			return false;
		}
		
		if (((noble.getInventoryLimit() * 0.8) <= noble.getInventory().getSize()) || (noble.getWeightPenalty() >= 3))
		{
			sm = new SystemMessage(SystemMessageId.C1_DOES_NOT_MEET_THE_PARTICIPATION_REQUIREMENTS_YOU_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD_BECAUSE_YOUR_INVENTORY_SLOT_EXCEEDS_80);
			sm.addPcName(noble);
			noble.sendPacket(sm);
			return false;
		}
		
		if (getMillisToCompEnd() < 600000)
		{
			sm = new SystemMessage(SystemMessageId.PARTICIPATION_REQUESTS_ARE_NO_LONGER_BEING_ACCEPTED);
			noble.sendPacket(sm);
			return false;
		}
		
		if (noble.isRegisteredOnEvent())
		{
			noble.sendMessage("You can't join olympiad while participating on events.");
			return false;
		}
		/** End Olympiad Restrictions */
		
		if (_classBasedRegisters.containsKey(playerClassId))
		{
			final List<Player> classed = _classBasedRegisters.get(playerClassId);
			for (Player participant : classed)
			{
				if (participant.getObjectId() == noble.getObjectId())
				{
					sm = new SystemMessage(SystemMessageId.C1_IS_ALREADY_REGISTERED_ON_THE_CLASS_MATCH_WAITING_LIST);
					sm.addPcName(noble);
					noble.sendPacket(sm);
					return false;
				}
			}
		}
		
		if (isRegisteredInComp(noble))
		{
			sm = new SystemMessage(SystemMessageId.C1_IS_ALREADY_REGISTERED_ON_THE_WAITING_LIST_FOR_THE_CLASS_IRRELEVANT_INDIVIDUAL_MATCH);
			sm.addPcName(noble);
			noble.sendPacket(sm);
			return false;
		}
		
		final int objectId = noble.getObjectId();
		if (!NOBLES.containsKey(objectId))
		{
			final StatSet statDat = new StatSet();
			statDat.set(CLASS_ID, playerClassId);
			statDat.set(CHAR_NAME, noble.getName());
			statDat.set(POINTS, DEFAULT_POINTS);
			statDat.set(COMP_DONE, 0);
			statDat.set(COMP_WON, 0);
			statDat.set(COMP_LOST, 0);
			statDat.set(COMP_DRAWN, 0);
			statDat.set("to_save", true);
			
			NOBLES.put(objectId, statDat);
		}
		
		if (classBased && (getNoblePoints(objectId) < 3))
		{
			noble.sendMessage("Cannot register when you have less than 3 points");
			return false;
		}
		
		if (!classBased && (getNoblePoints(objectId) < 5))
		{
			noble.sendMessage("Cannot register when you have less than 5 points");
			return false;
		}
		
		if (classBased)
		{
			if (_classBasedRegisters.containsKey(playerClassId))
			{
				final List<Player> classed = _classBasedRegisters.get(playerClassId);
				classed.add(noble);
				
				_classBasedRegisters.remove(playerClassId);
				_classBasedRegisters.put(playerClassId, classed);
			}
			else
			{
				final List<Player> classed = new ArrayList<>();
				classed.add(noble);
				
				_classBasedRegisters.put(playerClassId, classed);
			}
			
			sm = new SystemMessage(SystemMessageId.YOU_HAVE_BEEN_REGISTERED_IN_THE_GRAND_OLYMPIAD_GAMES_WAITING_LIST_FOR_A_CLASS_SPECIFIC_MATCH);
			noble.sendPacket(sm);
		}
		else
		{
			_nonClassBasedRegisters.add(noble);
			sm = new SystemMessage(SystemMessageId.YOU_ARE_CURRENTLY_REGISTERED_FOR_A_1V1_CLASS_IRRELEVANT_MATCH);
			noble.sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Retrieves the total number of nobles currently registered.<br>
	 * This method returns the size of the {@code NOBLES} map.
	 * @return The current count of nobles as an {@code int}.
	 */
	protected static int getNobleCount()
	{
		return NOBLES.size();
	}
	
	/**
	 * Retrieves the {@code StatSet} for a specific noble.<br>
	 * This method looks up the stats using the provided {@code playerId}.
	 * @param playerId The unique identifier of the player.
	 * @return The {@code StatSet} associated with the player, or {@code null} if not found.
	 */
	protected static StatSet getNobleStats(int playerId)
	{
		return NOBLES.get(playerId);
	}
	
	/**
	 * Retrieves the list of players registered for non-class based competitions.
	 * @return a {@code List} of {@code Player} objects.
	 */
	protected static List<Player> getRegisteredNonClassBased()
	{
		return _nonClassBasedRegisters;
	}
	
	/**
	 * Retrieves the map of class-based registered players.<br>
	 * The keys represent the class IDs.
	 * @return a {@code Map<Integer, List<Player>>} containing the registrations.
	 */
	protected static Map<Integer, List<Player>> getRegisteredClassBased()
	{
		return _classBasedRegisters;
	}
	
	/**
	 * Checks if there are enough registered players for each class.<br>
	 * It compares the current count against {@code OlympiadConfig.OLYMPIAD_CLASSED}.<br>
	 * Returns a list of valid class IDs or {@code null} if none meet the requirement.
	 * @return A {@code List} of integers representing classes with enough players, or {@code null}.
	 */
	protected static List<Integer> hasEnoughRegisteredClassed()
	{
		final List<Integer> result = new ArrayList<>();
		
		for (Integer classList : getRegisteredClassBased().keySet())
		{
			if (getRegisteredClassBased().get(classList).size() >= OlympiadConfig.OLYMPIAD_CLASSED)
			{
				result.add(classList);
			}
		}
		
		if (!result.isEmpty())
		{
			return result;
		}
		
		return null;
	}
	
	/**
	 * Checks if the number of registered non-classed players meets the required amount.<br>
	 * It compares the size of {@code getRegisteredNonClassed()} against {@code OlympiadConfig#OLYMPIAD_NONCLASSED}.
	 * @return {@code true} if there are enough players, {@code false} otherwise.
	 */
	protected static boolean hasEnoughRegisteredNonClassed()
	{
		return Olympiad.getRegisteredNonClassBased().size() >= OlympiadConfig.OLYMPIAD_NONCLASSED;
	}
	
	/**
	 * Clears all registered participants from the internal maps.<br>
	 * This method empties both {@code _nonClassBasedRegisters} and {@code _classBasedRegisters}.
	 */
	protected static void clearRegistered()
	{
		_nonClassBasedRegisters.clear();
		_classBasedRegisters.clear();
	}
	
	/**
	 * Checks if a specific player is currently registered as a noble.<br>
	 * This method looks through both class-based and non-class-based registration lists.
	 * @param noble The {@code Player} to check.
	 * @return {@code true} if the player is registered, otherwise {@code false}.
	 */
	public boolean isRegistered(Player noble)
	{
		boolean result = false;
		
		if ((_nonClassBasedRegisters != null) && _nonClassBasedRegisters.contains(noble))
		{
			result = true;
		}
		else if ((_classBasedRegisters != null) && _classBasedRegisters.containsKey(noble.getPlayerClass().getId()))
		{
			final List<Player> classed = _classBasedRegisters.get(noble.getPlayerClass().getId());
			if ((classed != null) && classed.contains(noble))
			{
				result = true;
			}
		}
		
		return result;
	}
	
	/**
	 * Removes a player from the Olympiad waiting list.<br>
	 * This method checks if the game is active and if the player is eligible to deregister.<br>
	 * It prevents removal if the player is already selected for an ongoing match.
	 * @param noble The {@code Player} to remove from the registration.
	 * @return {@code true} if the player was successfully removed, {@code false} otherwise.
	 */
	public boolean unRegisterNoble(Player noble)
	{
		SystemMessage sm;
		
		if (!_inCompPeriod)
		{
			sm = new SystemMessage(SystemMessageId.THE_GRAND_OLYMPIAD_GAMES_ARE_NOT_CURRENTLY_IN_PROGRESS);
			noble.sendPacket(sm);
			return false;
		}
		
		if (!noble.isNoble())
		{
			sm = new SystemMessage(SystemMessageId.C1_DOES_NOT_MEET_THE_PARTICIPATION_REQUIREMENTS_ONLY_NOBLESSE_CAN_PARTICIPATE_IN_THE_OLYMPIAD);
			sm.addString(noble.getName());
			noble.sendPacket(sm);
			return false;
		}
		
		if (!isRegistered(noble))
		{
			sm = new SystemMessage(SystemMessageId.YOU_ARE_NOT_CURRENTLY_REGISTERED_ON_ANY_GRAND_OLYMPIAD_GAMES_WAITING_LIST);
			noble.sendPacket(sm);
			return false;
		}
		
		for (OlympiadGame game : OlympiadManager.getInstance().getOlympiadGames().values())
		{
			if (game == null)
			{
				continue;
			}
			
			final int objectId = noble.getObjectId();
			if ((game._playerOneID == objectId) || (game._playerTwoID == objectId))
			{
				noble.sendMessage("Can't deregister whilst you are already selected for a game");
				return false;
			}
		}
		
		if (_nonClassBasedRegisters.contains(noble))
		{
			_nonClassBasedRegisters.remove(noble);
		}
		else
		{
			final int classId = noble.getPlayerClass().getId();
			final List<Player> classed = _classBasedRegisters.get(classId);
			classed.remove(noble);
			
			_classBasedRegisters.remove(classId);
			_classBasedRegisters.put(classId, classed);
		}
		
		sm = new SystemMessage(SystemMessageId.YOU_HAVE_BEEN_REMOVED_FROM_THE_GRAND_OLYMPIAD_GAMES_WAITING_LIST);
		noble.sendPacket(sm);
		
		if (DualboxCheckConfig.DUALBOX_CHECK_MAX_OLYMPIAD_PARTICIPANTS_PER_IP > 0)
		{
			AntiFeedManager.getInstance().removePlayer(AntiFeedManager.OLYMPIAD_ID, noble);
		}
		
		return true;
	}
	
	/**
	 * Removes a {@code Player} from the active olympiad competition.<br>
	 * This method handles the disconnection logic for the specific game instance.<br>
	 * It also cleans up the player from both class-based and non-class-based registers.
	 * @param player The {@code Player} who has disconnected.
	 */
	public void removeDisconnectedCompetitor(Player player)
	{
		final OlympiadGame olympiadGame = OlympiadManager.getInstance().getOlympiadGame(player.getOlympiadGameId());
		if (olympiadGame != null)
		{
			olympiadGame.handleDisconnect(player);
		}
		
		final List<Player> classed = _classBasedRegisters.get(player.getPlayerClass().getId());
		
		if (_nonClassBasedRegisters.contains(player))
		{
			_nonClassBasedRegisters.remove(player);
		}
		else if ((classed != null) && classed.contains(player))
		{
			classed.remove(player);
			
			final int playerClassId = player.getPlayerClass().getId();
			_classBasedRegisters.remove(playerClassId);
			_classBasedRegisters.put(playerClassId, classed);
		}
	}
	
	/**
	 * Updates the damage statistics for a specific competitor in an olympiad game.<br>
	 * This method checks if the {@code gameId} exists before applying the damage.
	 * @param player The {@code Player} who dealt the damage.
	 * @param damage The amount of damage to record.
	 * @param gameId The unique identifier for the olympiad game.
	 */
	public void notifyCompetitorDamage(Player player, int damage, int gameId)
	{
		if (OlympiadManager.getInstance().getOlympiadGames().get(gameId) != null)
		{
			OlympiadManager.getInstance().getOlympiadGames().get(gameId).addDamage(player, damage);
		}
	}
	
	/**
	 * Updates the competition status and schedules related tasks.<br>
	 * This method calculates the time until the next competition starts.<br>
	 * It schedules the start of the Olympiad games and their corresponding end events.<br>
	 * It also handles broadcasting system messages to all online players.
	 */
	private void updateCompStatus()
	{
		// _compStarted = false;
		
		final long milliToStart = getMillisToCompBegin();
		final double numSecs = (milliToStart / 1000) % 60;
		double countDown = ((milliToStart / 1000) - numSecs) / 60;
		final int numMins = (int) (countDown % 60);
		countDown = (countDown - numMins) / 60;
		final int numHours = (int) (countDown % 24);
		final int numDays = (int) ((countDown - numHours) / 24);
		LOGGER.info("Olympiad System: Competition Period Starts in " + numDays + " days, " + numHours + " hours and " + numMins + " mins.");
		LOGGER.info("Olympiad System: Event starts/started : " + _compStart.getTime());
		
		_scheduledCompStart = ThreadPool.schedule(() ->
		{
			if (isOlympiadEnd())
			{
				return;
			}
			
			_inCompPeriod = true;
			final OlympiadManager om = OlympiadManager.getInstance();
			
			World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.SHARPEN_YOUR_SWORDS_TIGHTEN_THE_STITCHINGS_IN_YOUR_ARMOR_AND_MAKE_HASTE_TO_A_GRAND_OLYMPIAD_MANAGER_BATTLES_IN_THE_GRAND_OLYMPIAD_GAMES_ARE_NOW_TAKING_PLACE));
			LOGGER.info("Olympiad System: Olympiad Game Started");
			LOGGER_OLYMPIAD.info("Result,Player1,Player2,Player1 HP,Player2 HP,Player1 Damage,Player2 Damage,Points,Classed");
			
			final Thread olyCycle = new Thread(om);
			olyCycle.start();
			
			final long regEnd = getMillisToCompEnd() - 600000;
			if (regEnd > 0)
			{
				ThreadPool.schedule(() -> World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.THE_GRAND_OLYMPIAD_REGISTRATION_PERIOD_HAS_ENDED)), regEnd);
			}
			
			_scheduledCompEnd = ThreadPool.schedule(() ->
			{
				if (isOlympiadEnd())
				{
					return;
				}
				
				_inCompPeriod = false;
				World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.MUCH_CARNAGE_HAS_BEEN_LEFT_FOR_THE_CLEANUP_CREW_OF_THE_OLYMPIAD_STADIUM_BATTLES_IN_THE_GRAND_OLYMPIAD_GAMES_ARE_NOW_OVER));
				LOGGER.info("Olympiad System: Olympiad Game Ended");
				
				while (OlympiadGame._battleStarted)
				{
					try
					{
						// wait 1 minutes for end of pendings games
						Thread.sleep(60000);
					}
					catch (Exception e)
					{
						// Ignore.
					}
				}
				
				saveOlympiadStatus();
				
				init();
			}, getMillisToCompEnd());
		}, getMillisToCompBegin());
	}
	
	/**
	 * Calculates the remaining time until the olympiad ends.<br>
	 * This method returns the difference between the end timestamp and the current system time.
	 * @return The number of milliseconds left before the olympiad finishes.
	 */
	public long getMillisToOlympiadEnd()
	{
		// if (_olympiadEnd > System.currentTimeMillis())
		return (_olympiadEnd - System.currentTimeMillis());
		// return 10L;
	}
	
	/**
	 * Manually triggers the selection of heroes.<br>
	 * This method cancels any existing scheduled end tasks.<br>
	 * It then schedules a new {@code OlympiadEndTask} to run immediately.
	 */
	public void manualSelectHeroes()
	{
		if (_scheduledOlympiadEnd != null)
		{
			_scheduledOlympiadEnd.cancel(true);
		}
		
		_scheduledOlympiadEnd = ThreadPool.schedule(new OlympiadEndTask(), 0);
	}
	
	/**
	 * Calculates the remaining time until the validation period ends.<br>
	 * Returns the difference in milliseconds between the current time and {@code _validationEnd}.<br>
	 * If the validation period has already passed, it returns a default value of {@code 10}.
	 * @return The number of milliseconds remaining until validation ends.
	 */
	protected long getMillisToValidationEnd()
	{
		final long currentTime = System.currentTimeMillis();
		if (_validationEnd > currentTime)
		{
			return (_validationEnd - currentTime);
		}
		
		return 10L;
	}
	
	/**
	 * Checks if there is an active Olympiad period.<br>
	 * Returns {@code true} if the current period is not {@code 0}.<br>
	 * Returns {@code false} if no period is currently active.
	 * @return {@code true} if the Olympiad has ended or is active, {@code false} otherwise.
	 */
	public boolean isOlympiadEnd()
	{
		return (_period != 0);
	}
	
	/**
	 * Updates the end time for the current Olympiad cycle.<br>
	 * It broadcasts a system message to all online players.<br>
	 * The method calculates the new end time based on {@code OlympiadConfig} settings.<br>
	 * It also schedules the next weekly change.
	 */
	protected void setNewOlympiadEnd()
	{
		final SystemMessage sm = new SystemMessage(SystemMessageId.PERIOD_S1_OF_THE_GRAND_OLYMPIAD_GAMES_HAS_STARTED);
		sm.addInt(_currentCycle);
		World.broadcastToAllOnlinePlayers(sm);
		
		if (!OlympiadConfig.OLYMPIAD_USE_CUSTOM_PERIOD_SETTINGS)
		{
			final Calendar currentTime = Calendar.getInstance();
			currentTime.add(Calendar.MONTH, 1);
			currentTime.set(Calendar.DAY_OF_MONTH, 1);
			currentTime.set(Calendar.AM_PM, Calendar.AM);
			currentTime.set(Calendar.HOUR_OF_DAY, 12);
			currentTime.set(Calendar.MINUTE, 0);
			currentTime.set(Calendar.SECOND, 0);
			_olympiadEnd = currentTime.getTimeInMillis();
			
			final Calendar nextChange = Calendar.getInstance();
			_nextWeeklyChange = nextChange.getTimeInMillis() + WEEKLY_PERIOD;
		}
		else
		{
			final Calendar currentTime = Calendar.getInstance();
			currentTime.set(Calendar.AM_PM, Calendar.AM);
			currentTime.set(Calendar.HOUR_OF_DAY, 12);
			currentTime.set(Calendar.MINUTE, 0);
			currentTime.set(Calendar.SECOND, 0);
			
			final Calendar nextChange = Calendar.getInstance();
			final long nextChangeTimeMillis = nextChange.getTimeInMillis();
			
			switch (OlympiadConfig.OLYMPIAD_PERIOD)
			{
				case "DAY":
				{
					currentTime.add(Calendar.DAY_OF_MONTH, OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER);
					currentTime.add(Calendar.DAY_OF_MONTH, -1); // last day is for validation
					
					if (OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER >= 14)
					{
						_nextWeeklyChange = nextChangeTimeMillis + WEEKLY_PERIOD;
					}
					else if (OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER >= 7)
					{
						_nextWeeklyChange = nextChangeTimeMillis + (WEEKLY_PERIOD / 2);
					}
					else
					{
						LOGGER.warning("Invalid config value for Config.OLYMPIAD_PERIOD_MULTIPLIER, must be >= 7");
					}
					break;
				}
				case "WEEK":
				{
					currentTime.add(Calendar.WEEK_OF_MONTH, OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER);
					currentTime.add(Calendar.DAY_OF_MONTH, -1); // last day is for validation
					
					if (OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER > 1)
					{
						_nextWeeklyChange = nextChangeTimeMillis + WEEKLY_PERIOD;
					}
					else
					{
						_nextWeeklyChange = nextChangeTimeMillis + (WEEKLY_PERIOD / 2);
					}
					break;
				}
				case "MONTH":
				{
					currentTime.add(Calendar.MONTH, OlympiadConfig.OLYMPIAD_PERIOD_MULTIPLIER);
					currentTime.add(Calendar.DAY_OF_MONTH, -1); // last day is for validation
					
					_nextWeeklyChange = nextChangeTimeMillis + WEEKLY_PERIOD;
					break;
				}
			}
			
			_olympiadEnd = currentTime.getTimeInMillis();
		}
		
		scheduleWeeklyChange();
	}
	
	/**
	 * Checks if the current time falls within the competition period.
	 * @return {@code true} if the server is currently in a competition period, {@code false} otherwise.
	 */
	public boolean inCompPeriod()
	{
		return _inCompPeriod;
	}
	
	/**
	 * Calculates the remaining time until the competition begins.<br>
	 * Returns a fixed value of {@code 10} if the competition is currently active.<br>
	 * If the competition has not started, it returns the difference between the start time and current time.<br>
	 * Otherwise, it triggers a reset of the competition start time.
	 * @return The number of milliseconds remaining until the competition starts.
	 */
	private long getMillisToCompBegin()
	{
		final long currentTime = System.currentTimeMillis();
		if ((_compStart.getTimeInMillis() < currentTime) && (_compEnd > currentTime))
		{
			return 10;
		}
		
		final long compStartTime = _compStart.getTimeInMillis();
		if (compStartTime > currentTime)
		{
			return compStartTime - currentTime;
		}
		
		return setNewCompBegin();
	}
	
	/**
	 * Calculates and sets the start time for the next competition period.<br>
	 * This method updates the internal schedule based on configuration settings.<br>
	 * It handles custom day logic and calculates the remaining milliseconds until the start.
	 * @return The number of milliseconds remaining until the next competition begins.
	 */
	private long setNewCompBegin()
	{
		_compStart = Calendar.getInstance();
		
		int currentDay = _compStart.get(Calendar.DAY_OF_WEEK);
		_compStart.set(Calendar.HOUR_OF_DAY, COMP_START);
		_compStart.set(Calendar.MINUTE, COMP_MIN);
		
		// Today's competitions ended, start checking from next day.
		if (currentDay == _compStart.get(Calendar.DAY_OF_WEEK))
		{
			if (currentDay == Calendar.SATURDAY)
			{
				currentDay = Calendar.SUNDAY;
			}
			else
			{
				currentDay++;
			}
		}
		
		if (OlympiadConfig.OLYMPIAD_USE_CUSTOM_PERIOD_SETTINGS)
		{
			boolean dayFound = false;
			int dayCounter = 0;
			for (int i = currentDay; i < 8; i++)
			{
				if (OlympiadConfig.OLYMPIAD_COMPETITION_DAYS.contains(i))
				{
					dayFound = true;
					break;
				}
				
				dayCounter++;
			}
			
			if (!dayFound)
			{
				for (int i = 1; i < 8; i++)
				{
					if (OlympiadConfig.OLYMPIAD_COMPETITION_DAYS.contains(i))
					{
						break;
					}
					
					dayCounter++;
				}
			}
			
			if (dayCounter > 0)
			{
				_compStart.add(Calendar.DAY_OF_MONTH, dayCounter);
			}
		}
		
		_compStart.add(Calendar.HOUR_OF_DAY, 24);
		final long timeInMillis = _compStart.getTimeInMillis();
		_compEnd = timeInMillis + COMP_PERIOD;
		
		LOGGER.info("Olympiad System: New Schedule @ " + _compStart.getTime());
		
		return timeInMillis - System.currentTimeMillis();
	}
	
	/**
	 * Calculates the remaining time until the competition ends.<br>
	 * This value is returned in milliseconds.
	 * @return The number of milliseconds left before the competition finishes.
	 */
	protected long getMillisToCompEnd()
	{
		// if (_compEnd > System.currentTimeMillis())
		return (_compEnd - System.currentTimeMillis());
		// return 10L;
	}
	
	/**
	 * Calculates the remaining time until the next weekly change.<br>
	 * It returns the difference in milliseconds between the current time and the scheduled change.<br>
	 * If the change has already occurred, it returns a default value of {@code 10}.
	 * @return The number of milliseconds remaining until the next weekly change.
	 */
	public long getMillisToWeekChange()
	{
		final long currentTime = System.currentTimeMillis();
		if (_nextWeeklyChange > currentTime)
		{
			return (_nextWeeklyChange - currentTime);
		}
		
		return 10L;
	}
	
	/**
	 * Schedules a recurring task to handle weekly updates.<br>
	 * This method uses {@code ThreadPool} to run every {@code WEEKLY_PERIOD}.<br>
	 * It calls {@code addWeeklyPoints()} and {@code resetWeeklyMatches()}.
	 */
	private void scheduleWeeklyChange()
	{
		_scheduledWeeklyTask = ThreadPool.scheduleAtFixedRate(() ->
		{
			addWeeklyPoints();
			LOGGER.info("Olympiad System: Added weekly points to nobles");
			
			final Calendar nextChange = Calendar.getInstance();
			_nextWeeklyChange = nextChange.getTimeInMillis() + WEEKLY_PERIOD;
		}, getMillisToWeekChange(), WEEKLY_PERIOD);
	}
	
	/**
	 * This method updates the points for all nobles.<br>
	 * It checks if the current {@code _period} is greater than {@code 1}.<br>
	 * Each noble receives a fixed amount of {@code WEEKLY_POINTS}.<br>
	 * The total points are clamped based on completed competitions and configuration limits.
	 */
	protected void addWeeklyPoints()
	{
		if (_period == 1)
		{
			return;
		}
		
		for (StatSet nobleInfo : NOBLES.values())
		{
			nobleInfo.set(POINTS, Math.clamp(nobleInfo.getInt(POINTS, 0) + WEEKLY_POINTS, 0, (nobleInfo.getInt(COMP_DONE, 0) * OlympiadConfig.OLYMPIAD_MAX_POINTS) + (OlympiadConfig.OLYMPIAD_WEEKLY_POINTS * 4)));
		}
	}
	
	/**
	 * Retrieves all available titles from the manager.
	 * @return A {@code Map<Integer, String>} containing all titles.
	 */
	public Map<Integer, String> getMatchList()
	{
		return OlympiadManager.getInstance().getAllTitles();
	}
	
	// returns the players for the given olympiad game Id
	/**
	 * Retrieves the list of players for a specific olympiad game.<br>
	 * This method checks if the game exists before returning the players.
	 * @param id The unique identifier of the olympiad game.
	 * @return An array of {@code Player} objects, or {@code null} if the game does not exist.
	 */
	public Player[] getPlayers(int id)
	{
		if (OlympiadManager.getInstance().getOlympiadGame(id) == null)
		{
			return null;
		}
		
		return OlympiadManager.getInstance().getOlympiadGame(id).getPlayers();
	}
	
	/**
	 * Retrieves the current olympiad cycle.
	 * @return The current cycle as an {@code int}.
	 */
	public int getCurrentCycle()
	{
		return _currentCycle;
	}
	
	/**
	 * Adds a {@code Player} as a spectator to a specific stadium.<br>
	 * This method checks if the game is active and if the player is eligible to watch.<br>
	 * It also handles coordinate storage based on the provided flag.
	 * @param id The unique identifier for the stadium.
	 * @param spectator The {@code Player} object who will watch the event.
	 * @param storeCoords A boolean indicating whether to save the player's coordinates.
	 */
	public static void addSpectator(int id, Player spectator, boolean storeCoords)
	{
		if (!Olympiad.getInstance().inCompPeriod())
		{
			spectator.sendPacket(SystemMessageId.THE_GRAND_OLYMPIAD_GAMES_ARE_NOT_CURRENTLY_IN_PROGRESS);
			return;
		}
		
		if (getInstance().isRegisteredInComp(spectator))
		{
			spectator.sendPacket(SystemMessageId.YOU_MAY_NOT_OBSERVE_A_GRAND_OLYMPIAD_GAMES_MATCH_WHILE_YOU_ARE_ON_THE_WAITING_LIST);
			return;
		}
		
		if (spectator.isRegisteredOnEvent())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_ALREADY_REGISTERED_ON_THE_MATCH_WAITING_LIST);
			sm.addString(spectator.getName());
			spectator.sendPacket(sm);
			return;
		}
		
		OlympiadManager.STADIUMS[id].addSpectator(id, spectator, storeCoords);
		
		if (storeCoords)
		{
			handleSpectatorEnter(id, spectator); // npc bypass
		}
	}
	
	/**
	 * Finds the index of the stadium where a player is watching.<br>
	 * It checks all available stadiums in {@code OlympiadManager}.<br>
	 * Returns the index if found, otherwise returns -1.
	 * @param player The {@code Player} to check for spectator status.
	 * @return The integer index of the stadium or -1 if not found.
	 */
	public static int getSpectatorArena(Player player)
	{
		for (int i = 0; i < OlympiadManager.STADIUMS.length; i++)
		{
			if (OlympiadManager.STADIUMS[i].getSpectators().contains(player))
			{
				return i;
			}
		}
		
		return -1;
	}
	
	/**
	 * Removes a specific spectator from an olympiad stadium.<br>
	 * This method uses the provided {@code id} to locate the correct stadium.<br>
	 * It handles potential errors if the stadium index is invalid.
	 * @param id The unique identifier for the stadium.
	 * @param spectator The {@code Player} object representing the spectator to remove.
	 */
	public static void removeSpectator(int id, Player spectator)
	{
		try
		{
			OlympiadManager.STADIUMS[id].removeSpectator(spectator);
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
			LOGGER.log(Level.SEVERE, "removeSpectator()", e);
		}
	}
	
	/**
	 * Retrieves the list of spectators for a specific olympiad game.<br>
	 * This method checks if the game exists before accessing the stadium data.<br>
	 * It returns {@code null} if the game ID is invalid or not found.
	 * @param id The unique identifier of the olympiad game.
	 * @return A {@code List} of {@code Player} objects who are watching, or {@code null} if no game exists.
	 */
	public List<Player> getSpectators(int id)
	{
		try
		{
			if (OlympiadManager.getInstance().getOlympiadGame(id) == null)
			{
				return null;
			}
			
			return OlympiadManager.STADIUMS[id].getSpectators();
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
			return null;
		}
	}
	
	/**
	 * Retrieves all active olympiad games.<br>
	 * This method fetches the current list of games from the {@code OlympiadManager}.
	 * @return A {@code Map} where the key is the game ID and the value is the {@code OlympiadGame} object.
	 */
	public Map<Integer, OlympiadGame> getOlympiadGames()
	{
		return OlympiadManager.getInstance().getOlympiadGames();
	}
	
	/**
	 * Checks if the specified player is currently inside an olympiad stadium.<br>
	 * This method queries the {@code ZoneManager} to verify the player's location.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the player is in a stadium, {@code false} otherwise.
	 */
	public boolean playerInStadia(Player player)
	{
		return (ZoneManager.getInstance().getOlympiadStadium(player) != null);
	}
	
	/**
	 * Retrieves the current count of registered competitors.<br>
	 * It returns an array containing two values.<br>
	 * The first value is the total number of class-based registrations.<br>
	 * The second value is the total number of non-class-based registrations.
	 * @return an {@code int[]} containing the counts, or {@code null} if not in a competition period.
	 */
	public int[] getWaitingList()
	{
		final int[] array = new int[2];
		
		if (!inCompPeriod())
		{
			return null;
		}
		
		int classCount = 0;
		
		if (!_classBasedRegisters.isEmpty())
		{
			for (List<Player> classed : _classBasedRegisters.values())
			{
				classCount += classed.size();
			}
		}
		
		array[0] = classCount;
		array[1] = _nonClassBasedRegisters.size();
		
		return array;
	}
	
	/**
	 * Saves the current noble statistics to the database.<br>
	 * This method iterates through all entries in the {@code NOBLES} map.<br>
	 * It determines whether to insert or update records based on the {@code to_save} flag.<br>
	 * Errors during database operations are logged as severe errors.
	 */
	protected synchronized void saveNobleData()
	{
		if (NOBLES.isEmpty())
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			final List<Entry<Integer, StatSet>> nobleList = new ArrayList<>(NOBLES.entrySet());
			for (Entry<Integer, StatSet> entry : nobleList)
			{
				final StatSet nobleInfo = entry.getValue();
				if (nobleInfo == null)
				{
					continue;
				}
				
				final int charId = entry.getKey();
				final int classId = nobleInfo.getInt(CLASS_ID);
				final int points = nobleInfo.getInt(POINTS);
				final int compDone = nobleInfo.getInt(COMP_DONE);
				final int compWon = nobleInfo.getInt(COMP_WON);
				final int compLost = nobleInfo.getInt(COMP_LOST);
				final int compDrawn = nobleInfo.getInt(COMP_DRAWN);
				final boolean toSave = nobleInfo.getBoolean("to_save");
				
				try (PreparedStatement statement = con.prepareStatement(toSave ? OLYMPIAD_SAVE_NOBLES : OLYMPIAD_UPDATE_NOBLES))
				{
					if (toSave)
					{
						statement.setInt(1, charId);
						statement.setInt(2, classId);
						statement.setInt(3, points);
						statement.setInt(4, compDone);
						statement.setInt(5, compWon);
						statement.setInt(6, compLost);
						statement.setInt(7, compDrawn);
						
						nobleInfo.set("to_save", false);
					}
					else
					{
						statement.setInt(1, points);
						statement.setInt(2, compDone);
						statement.setInt(3, compWon);
						statement.setInt(4, compLost);
						statement.setInt(5, compDrawn);
						statement.setInt(6, charId);
					}
					
					statement.execute();
					statement.close();
				}
				catch (SQLException e)
				{
					LOGGER.log(Level.SEVERE, "Olympiad System: Failed to save noble data for charId " + charId, e);
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Olympiad System: Failed to save noblesse data to database: ", e);
		}
	}
	
	/**
	 * Saves the current state of the Olympiad system to the database.<br>
	 * This method calls {@code saveNobleData()} before persisting cycle and period information.<br>
	 * It handles potential {@code SQLException} by logging a severe error message.
	 */
	public void saveOlympiadStatus()
	{
		saveNobleData();
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(OLYMPIAD_SAVE_DATA))
		{
			statement.setInt(1, _currentCycle);
			statement.setInt(2, _period);
			statement.setLong(3, _olympiadEnd);
			statement.setLong(4, _validationEnd);
			statement.setLong(5, _nextWeeklyChange);
			statement.setInt(6, _currentCycle);
			statement.setInt(7, _period);
			statement.setLong(8, _olympiadEnd);
			statement.setLong(9, _validationEnd);
			statement.setLong(10, _nextWeeklyChange);
			statement.execute();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Olympiad System: Failed to save olympiad data to database: ", e);
		}
	}
	
	/**
	 * Updates the monthly noble data in the database.<br>
	 * This method executes the SQL queries defined by {@code OLYMPIAD_MONTH_CLEAR} and {@code OLYMPIAD_MONTH_CREATE}.<br>
	 * It handles any {@code SQLException} by logging a severe error message.
	 */
	protected void updateMonthlyData()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps1 = con.prepareStatement(OLYMPIAD_MONTH_CLEAR);
			PreparedStatement ps2 = con.prepareStatement(OLYMPIAD_MONTH_CREATE))
		{
			ps1.execute();
			ps2.execute();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Olympiad System: Failed to update monthly noblese data: ", e);
		}
	}
	
	/**
	 * Fetches the list of heroes to be used in the Olympiad.<br>
	 * This method retrieves hero data from the database based on {@code HERO_IDS}.<br>
	 * It handles special logic for Soulhounds by selecting a winner based on points, completions, and wins.<br>
	 * The results are stored in the {@code HEROS_TO_BE} list.
	 */
	protected void sortHerosToBe()
	{
		if (_period != 1)
		{
			return;
		}
		
		LogRecord record;
		if (NOBLES != null)
		{
			LOGGER_OLYMPIAD.info("Noble,charid,classid,compDone,points");
			StatSet nobleInfo;
			for (Entry<Integer, StatSet> entry : NOBLES.entrySet())
			{
				nobleInfo = entry.getValue();
				if (nobleInfo == null)
				{
					continue;
				}
				
				final int charId = entry.getKey();
				final int classId = nobleInfo.getInt(CLASS_ID);
				final String charName = nobleInfo.getString(CHAR_NAME);
				final int points = nobleInfo.getInt(POINTS);
				final int compDone = nobleInfo.getInt(COMP_DONE);
				
				record = new LogRecord(Level.INFO, charName);
				record.setParameters(new Object[]
				{
					charId,
					classId,
					compDone,
					points
				});
				LOGGER_OLYMPIAD.log(record);
			}
		}
		
		HEROS_TO_BE = new ArrayList<>();
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(OLYMPIAD_GET_HEROS))
		{
			StatSet hero;
			final List<StatSet> soulHounds = new ArrayList<>();
			for (int element : HERO_IDS)
			{
				statement.setInt(1, element);
				
				try (ResultSet rset = statement.executeQuery())
				{
					if (rset.next())
					{
						hero = new StatSet();
						hero.set(CLASS_ID, element);
						hero.set(CHAR_ID, rset.getInt(CHAR_ID));
						hero.set(CHAR_NAME, rset.getString(CHAR_NAME));
						
						// Equal points, wins and win rate with the runner-up give no Hero for this class.
						final int points = rset.getInt(POINTS);
						final int done = rset.getInt(COMP_DONE);
						final int won = rset.getInt(COMP_WON);
						if (rset.next() && (rset.getInt(POINTS) == points) && (rset.getInt(COMP_WON) == won) && (rset.getInt(COMP_DONE) == done))
						{
							continue;
						}
						
						if ((element == 132) || (element == 133)) // Male & Female Soulhounds rank as one hero class
						{
							final int charId = hero.getInt(CHAR_ID);
							hero = NOBLES.get(charId);
							hero.set(CHAR_ID, charId);
							soulHounds.add(hero);
						}
						else
						{
							record = new LogRecord(Level.INFO, "Hero " + hero.getString(CHAR_NAME));
							record.setParameters(new Object[]
							{
								hero.getInt(CHAR_ID),
								hero.getInt(CLASS_ID)
							});
							LOGGER_OLYMPIAD.log(record);
							HEROS_TO_BE.add(hero);
						}
					}
				}
			}
			
			switch (soulHounds.size())
			{
				case 0:
				{
					break;
				}
				case 1:
				{
					hero = new StatSet();
					final StatSet winner = soulHounds.get(0);
					hero.set(CLASS_ID, winner.getInt(CLASS_ID));
					hero.set(CHAR_ID, winner.getInt(CHAR_ID));
					hero.set(CHAR_NAME, winner.getString(CHAR_NAME));
					
					record = new LogRecord(Level.INFO, "Hero " + hero.getString(CHAR_NAME));
					record.setParameters(new Object[]
					{
						hero.getInt(CHAR_ID),
						hero.getInt(CLASS_ID)
					});
					LOGGER_OLYMPIAD.log(record);
					HEROS_TO_BE.add(hero);
					break;
				}
				case 2:
				{
					hero = new StatSet();
					StatSet winner;
					final StatSet hero1 = soulHounds.get(0);
					final StatSet hero2 = soulHounds.get(1);
					final int hero1Points = hero1.getInt(POINTS);
					final int hero2Points = hero2.getInt(POINTS);
					final int hero1Comps = hero1.getInt(COMP_DONE);
					final int hero2Comps = hero2.getInt(COMP_DONE);
					final int hero1Wins = hero1.getInt(COMP_WON);
					final int hero2Wins = hero2.getInt(COMP_WON);
					
					if (hero1Points > hero2Points)
					{
						winner = hero1;
					}
					else if (hero2Points > hero1Points)
					{
						winner = hero2;
					}
					else
					{
						if (hero1Comps > hero2Comps)
						{
							winner = hero1;
						}
						else if (hero2Comps > hero1Comps)
						{
							winner = hero2;
						}
						else
						{
							if (hero1Wins > hero2Wins)
							{
								winner = hero1;
							}
							else
							{
								winner = hero2;
							}
						}
					}
					
					hero.set(CLASS_ID, winner.getInt(CLASS_ID));
					hero.set(CHAR_ID, winner.getInt(CHAR_ID));
					hero.set(CHAR_NAME, winner.getString(CHAR_NAME));
					
					record = new LogRecord(Level.INFO, "Hero " + hero.getString(CHAR_NAME));
					record.setParameters(new Object[]
					{
						hero.getInt(CHAR_ID),
						hero.getInt(CLASS_ID)
					});
					LOGGER_OLYMPIAD.log(record);
					HEROS_TO_BE.add(hero);
					break;
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.warning("Olympiad System: Could not load heros from DB");
		}
	}
	
	/**
	 * Retrieves a list of character names for the class leaderboard.<br>
	 * This method fetches winners based on the current configuration settings.<br>
	 * It handles specific logic for different player classes.
	 * @param classId The unique identifier for the player class.
	 * @return A {@code List} of strings containing the names of the leaders.
	 */
	public List<String> getClassLeaderBoard(int classId)
	{
		final List<String> names = new ArrayList<>();
		final String query = OlympiadConfig.OLYMPIAD_SHOW_MONTHLY_WINNERS ? ((classId == 132) ? GET_EACH_CLASS_LEADER_SOULHOUND : GET_EACH_CLASS_LEADER) : ((classId == 132) ? GET_EACH_CLASS_LEADER_CURRENT_SOULHOUND : GET_EACH_CLASS_LEADER_CURRENT);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(query))
		{
			ps.setInt(1, classId);
			try (ResultSet rset = ps.executeQuery())
			{
				int lastPoints = 0;
				while (rset.next())
				{
					// After the top ten, only players tied with the tenth place are added, up to 15 names.
					final int points = rset.getInt(POINTS);
					if ((names.size() >= 10) && (points != lastPoints))
					{
						break;
					}
					
					names.add(rset.getString(CHAR_NAME));
					lastPoints = points;
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.warning("Olympiad System: Couldn't load olympiad leaders from DB!");
		}
		
		// The top ten are picked by points but listed by name, so the ranking order stays hidden.
		names.sort(String.CASE_INSENSITIVE_ORDER);
		return names;
	}
	
	/**
	 * Calculates the total passes for a noble based on their rank.<br>
	 * It checks if the period is valid and if the object exists in the ranking.<br>
	 * The method also applies a hero point bonus if applicable.<br>
	 * It resets the points to 0 after calculation.
	 * @param objectId The unique identifier of the noble.
	 * @return The total number of passes calculated for the noble.
	 */
	private int getNoblessePasses(int objectId)
	{
		if ((_period != 1) || NOBLES_RANK.isEmpty())
		{
			return 0;
		}
		
		if (!NOBLES_RANK.containsKey(objectId))
		{
			return 0;
		}
		
		final StatSet noble = NOBLES.get(objectId);
		if ((noble == null) || (noble.getInt(POINTS) == 0))
		{
			return 0;
		}
		
		// Hero point bonus
		int points = Hero.getInstance().isHero(objectId) ? OlympiadConfig.OLYMPIAD_HERO_POINTS : 0;
		
		// Rank point bonus
		switch (NOBLES_RANK.get(objectId))
		{
			case 1:
			{
				points += OlympiadConfig.OLYMPIAD_RANK1_POINTS;
				break;
			}
			case 2:
			{
				points += OlympiadConfig.OLYMPIAD_RANK2_POINTS;
				break;
			}
			case 3:
			{
				points += OlympiadConfig.OLYMPIAD_RANK3_POINTS;
				break;
			}
			case 4:
			{
				points += OlympiadConfig.OLYMPIAD_RANK4_POINTS;
				break;
			}
			default:
			{
				points += OlympiadConfig.OLYMPIAD_RANK5_POINTS;
			}
		}
		
		// This is a one time calculation; the Olympiad manager turns the points into passes (OlympiadGPPerPoint each) when claimed.
		noble.set(POINTS, 0);
		
		return points;
	}
	
	/**
	 * Checks if a {@code Player} is currently registered in an olympiad competition.<br>
	 * This method verifies both the general registration status and active game participation.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is registered or in a game, {@code false} otherwise.
	 */
	public boolean isRegisteredInComp(Player player)
	{
		boolean result = isRegistered(player);
		
		if (_inCompPeriod)
		{
			for (OlympiadGame game : OlympiadManager.getInstance().getOlympiadGames().values())
			{
				final int objectId = player.getObjectId();
				if ((game._playerOneID == objectId) || (game._playerTwoID == objectId))
				{
					result = true;
					break;
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the current noble points for a specific object.<br>
	 * It checks if any nobles are registered in the system.<br>
	 * If the object is not found or no nobles exist, it returns 0.
	 * @param objId The unique identifier of the object to check.
	 * @return The number of noble points associated with the given {@code objId}.
	 */
	public int getNoblePoints(int objId)
	{
		if (NOBLES.isEmpty())
		{
			return 0;
		}
		
		final StatSet noble = NOBLES.get(objId);
		if (noble == null)
		{
			return 0;
		}
		
		return noble.getInt(POINTS);
	}
	
	/**
	 * Retrieves the last recorded Olympiad points for a specific character.<br>
	 * This method queries the database using the provided {@code objId}.<br>
	 * It returns 0 if no record is found or an error occurs.
	 * @param objId The unique identifier of the character.
	 * @return The number of points earned in the last Olympiad.
	 */
	public int getLastNobleOlympiadPoints(int objId)
	{
		int result = 0;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT olympiad_points FROM olympiad_nobles_eom WHERE charId = ?"))
		{
			ps.setInt(1, objId);
			try (ResultSet rs = ps.executeQuery())
			{
				if (rs.first())
				{
					result = rs.getInt(1);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not load last olympiad points:", e);
		}
		
		return result;
	}
	
	/**
	 * Retrieves the completion status of a competition for a specific object.<br>
	 * It checks if the object exists in the {@code NOBLES} map.<br>
	 * If it does not exist, it returns {@code 0}.<br>
	 * Otherwise, it returns the value associated with the {@code COMP_DONE} stat.
	 * @param objId The unique identifier of the object to check.
	 * @return The competition completion status as an {@code int}.
	 */
	public int getCompetitionDone(int objId)
	{
		if (NOBLES.isEmpty())
		{
			return 0;
		}
		
		final StatSet noble = NOBLES.get(objId);
		if (noble == null)
		{
			return 0;
		}
		
		return noble.getInt(COMP_DONE);
	}
	
	/**
	 * Retrieves the number of competitions won by a specific noble.<br>
	 * It checks if the noble exists in the {@code NOBLES} map.<br>
	 * If the noble is not found, it returns {@code 0}.
	 * @param objId The unique identifier of the noble.
	 * @return The total count of competitions won by the noble.
	 */
	public int getCompetitionWon(int objId)
	{
		if (NOBLES.isEmpty())
		{
			return 0;
		}
		
		final StatSet noble = NOBLES.get(objId);
		if (noble == null)
		{
			return 0;
		}
		
		return noble.getInt(COMP_WON);
	}
	
	/**
	 * Retrieves the number of lost competitions for a specific noble.<br>
	 * It checks if the noble exists in the {@code NOBLES} map.<br>
	 * If the noble is not found, it returns {@code 0}.<br>
	 * Otherwise, it returns the value associated with {@code COMP_LOST}.
	 * @param objId The unique identifier of the noble.
	 * @return The total count of lost competitions.
	 */
	public int getCompetitionLost(int objId)
	{
		if (NOBLES.isEmpty())
		{
			return 0;
		}
		
		final StatSet noble = NOBLES.get(objId);
		if (noble == null)
		{
			return 0;
		}
		
		return noble.getInt(COMP_LOST);
	}
	
	/**
	 * Removes all noble data from the database.<br>
	 * Clears the {@code NOBLES} map in memory.<br>
	 * Logs a warning if a {@code SQLException} occurs during deletion.
	 */
	protected void deleteNobles()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(OLYMPIAD_DELETE_ALL))
		{
			statement.execute();
		}
		catch (SQLException e)
		{
			LOGGER.warning("Olympiad System: Couldn't delete nobles from DB!");
		}
		
		NOBLES.clear();
	}
	
	/**
	 * Sends a list of current olympiad matches to the specified player.<br>
	 * This method generates an {@code NpcHtmlMessage} containing the status and players for all stadiums.<br>
	 * It then sends this message as a packet to the {@code Player}.
	 * @param player The {@code Player} who will receive the match list.
	 */
	public static void sendMatchList(Player player)
	{
		final NpcHtmlMessage message = new NpcHtmlMessage(0);
		message.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "olympiad_observe2.htm");
		
		final Map<Integer, String> matches = getInstance().getMatchList();
		for (int i = 0; i < Olympiad.getStadiumCount(); i++)
		{
			final int arenaId = i + 1;
			String state = "Initial State";
			String players = "&nbsp;";
			final String matchPlayers = matches.get(i);
			if (matchPlayers != null)
			{
				if (OlympiadGame._gameIsStarted)
				{
					state = "Playing";
				}
				else
				{
					state = "Standby";
				}
				
				players = matchPlayers;
			}
			
			message.replace("%state" + arenaId + "%", state);
			message.replace("%players" + arenaId + "%", players);
		}
		
		player.sendPacket(message);
	}
	
	/**
	 * Handles the logic when a player enters an olympiad game as a spectator.<br>
	 * It checks if the game is active and both players have started.<br>
	 * If valid, it sends the information of both players to the {@code Player}.
	 * @param gameId The unique identifier for the olympiad game.
	 * @param player The {@code Player} who is entering as a spectator.
	 */
	private static void handleSpectatorEnter(int gameId, Player player)
	{
		final OlympiadGame game = OlympiadManager.getInstance().getOlympiadGame(gameId);
		if (game != null)
		{
			if ((game._playerOne == null) || !game._playerOne.isInOlympiadMode() || !game._playerOne.isOlympiadStart())
			{
				return;
			}
			
			if ((game._playerTwo == null) || !game._playerTwo.isInOlympiadMode() || !game._playerTwo.isOlympiadStart())
			{
				return;
			}
			
			player.sendPacket(new ExOlympiadUserInfo(game._playerOne, 1));
			player.sendPacket(new ExOlympiadUserInfo(game._playerTwo, 2));
		}
	}
	
	/**
	 * Moves a spectator to a different arena based on a command.<br>
	 * This method checks if the {@code Player} is in observer mode.<br>
	 * It removes the player from their current arena and adds them to a new one.
	 * @param command The command string containing the target arena ID.
	 * @param player The {@code Player} object representing the spectator.
	 */
	public static void bypassChangeArena(String command, Player player)
	{
		if (!player.getObserverMode().isActive())
		{
			return;
		}
		
		final String[] commands = command.split(" ");
		final int id = Integer.parseInt(commands[1]);
		final int arena = getSpectatorArena(player);
		if (arena >= 0)
		{
			Olympiad.removeSpectator(arena, player);
			player.sendPacket(ExOlympiadMatchEnd.STATIC_PACKET);
		}
		else
		{
			return;
		}
		
		Olympiad.addSpectator(id, player, false);
		
		handleSpectatorEnter(id, player);
	}
	
	/**
	 * Retrieves the singleton instance of the {@code Olympiad} class.<br>
	 * This method provides a global access point to the olympiad manager.
	 * @return The active {@code Olympiad} instance.
	 */
	public static Olympiad getInstance()
	{
		return SingletonHolder._instance;
	}
	
	private static class SingletonHolder
	{
		protected static final Olympiad _instance = new Olympiad();
	}
}
