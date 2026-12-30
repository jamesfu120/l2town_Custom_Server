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
package org.l2jmobius.gameserver.config;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.config.ConfigReader;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.util.ItemHolderParser;

/**
 * This class loads all the Conquest related configurations.<br>
 * It provides access to settings used by the {@code Conquest} system.
 * @author Mobius
 */
public class ConquestConfig
{
	// File
	private static final String CONQUEST_CONFIG_FILE = "./config/Conquest.ini";
	
	// Constants
	public static boolean CONQUEST_SYSTEM_ENABLED;
	public static boolean CONQUEST_SCHEDULE_ENABLED;
	public static boolean CONQUEST_EIGIS_ENABLED;
	public static int CONQUEST_CURRENT_CYCLE;
	public static long CONQUEST_SEASON_END;
	public static String CONQUEST_RESET_DAY;
	public static String CONQUEST_RESET_TIME;
	public static List<Integer> CONQUEST_AVAILABLE_DAYS1;
	public static String CONQUEST_START_HOUR1;
	public static String CONQUEST_END_HOUR1;
	public static String CONQUEST_START_HOUR2;
	public static String CONQUEST_END_HOUR2;
	public static List<Integer> CONQUEST_AVAILABLE_DAYS2;
	public static String CONQUEST_START_HOUR3;
	public static String CONQUEST_END_HOUR3;
	public static int CONQUEST_TELEPORT_REQUIRED_LEVEL;
	public static int CONQUEST_RATE_PERSONAL_POINTS;
	public static int CONQUEST_RATE_SERVER_POINTS;
	public static int CONQUEST_RATE_SERVER_SOUL_ORBS;
	public static int CONQUEST_RATE_ZONE_POINTS;
	public static int CONQUEST_RATE_BLOODY_COINS;
	public static int CONQUEST_ATTACK_POINTS;
	public static int CONQUEST_LIFE_POINTS;
	public static boolean CONQUEST_PVP_ZONE;
	public static int CONQUEST_PERSONAL_REWARD_MIN_POINTS;
	public static int CONQUEST_SERVER_REWARD_MIN_POINTS;
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_1 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_2 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_3 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_4 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_5 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_6 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_7 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_8 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_9 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_10 = new ArrayList<>();
	public static List<ItemHolder> CONQUEST_REWARDS_RANK_PARTICIPANT = new ArrayList<>();
	
	/**
	 * Loads the conquest configuration from the server files.<br>
	 * This method populates all static variables with values from {@code Conquest.ini}.<br>
	 * It also parses item rewards for each rank using {@code ItemHolderParser}.
	 */
	public static void load()
	{
		final ConfigReader config = new ConfigReader(CONQUEST_CONFIG_FILE);
		CONQUEST_SYSTEM_ENABLED = config.getBoolean("ConquestSystemEnabled", true);
		CONQUEST_SCHEDULE_ENABLED = config.getBoolean("ConquestScheduleEnabled", true);
		CONQUEST_EIGIS_ENABLED = config.getBoolean("ConquestEigisEnabled", true);
		CONQUEST_CURRENT_CYCLE = config.getInt("ConquestCurrentCycle", 1);
		CONQUEST_SEASON_END = config.getLong("ConquestSeasonEnd", 0);
		CONQUEST_RESET_DAY = config.getString("ConquestResetDay", "01");
		CONQUEST_RESET_TIME = config.getString("ConquestResetTime", "00:00");
		CONQUEST_AVAILABLE_DAYS1 = new ArrayList<>();
		for (String day : config.getString("ConquestAvailableDays1", "").trim().split(","))
		{
			if (StringUtil.isNumeric(day))
			{
				CONQUEST_AVAILABLE_DAYS1.add(Integer.parseInt(day));
			}
		}
		CONQUEST_START_HOUR1 = config.getString("ConquestStartHour1", "10:00");
		CONQUEST_END_HOUR1 = config.getString("ConquestEndHour1", "12:00");
		CONQUEST_START_HOUR2 = config.getString("ConquestStartHour2", "22:00");
		CONQUEST_END_HOUR2 = config.getString("ConquestEndHour2", "00:00");
		CONQUEST_AVAILABLE_DAYS2 = new ArrayList<>();
		for (String day : config.getString("ConquestAvailableDays2", "").trim().split(","))
		{
			if (StringUtil.isNumeric(day))
			{
				CONQUEST_AVAILABLE_DAYS2.add(Integer.parseInt(day));
			}
		}
		CONQUEST_START_HOUR3 = config.getString("ConquestStartHour3", "20:00");
		CONQUEST_END_HOUR3 = config.getString("ConquestEndHour3", "01:00");
		CONQUEST_TELEPORT_REQUIRED_LEVEL = config.getInt("ConquestTeleportRequiredLevel", 110);
		CONQUEST_RATE_PERSONAL_POINTS = config.getInt("ConquestRatePersonalPoints", 1);
		CONQUEST_RATE_SERVER_POINTS = config.getInt("ConquestRateServerPoints", 1);
		CONQUEST_RATE_SERVER_SOUL_ORBS = config.getInt("ConquestRateServerSoulOrbs", 100);
		CONQUEST_RATE_ZONE_POINTS = config.getInt("ConquestRateZonePoints", 1);
		CONQUEST_RATE_BLOODY_COINS = config.getInt("ConquestRateBloodyCoins", 1);
		CONQUEST_ATTACK_POINTS = config.getInt("ConquestCharacterAttackPoints", 100);
		CONQUEST_LIFE_POINTS = config.getInt("ConquestCharacterLifePoints", 20);
		CONQUEST_PVP_ZONE = config.getBoolean("ConquestIsPvpZone", false);
		CONQUEST_PERSONAL_REWARD_MIN_POINTS = config.getInt("ConquestPersonalRewardMinPoints", 1000);
		CONQUEST_SERVER_REWARD_MIN_POINTS = config.getInt("ConquestServerRewardMinPoints", 1);
		CONQUEST_REWARDS_RANK_1.clear();
		CONQUEST_REWARDS_RANK_1.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank1", ""));
		CONQUEST_REWARDS_RANK_2.clear();
		CONQUEST_REWARDS_RANK_2.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank2", ""));
		CONQUEST_REWARDS_RANK_3.clear();
		CONQUEST_REWARDS_RANK_3.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank3", ""));
		CONQUEST_REWARDS_RANK_4.clear();
		CONQUEST_REWARDS_RANK_4.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank4", ""));
		CONQUEST_REWARDS_RANK_5.clear();
		CONQUEST_REWARDS_RANK_5.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank5", ""));
		CONQUEST_REWARDS_RANK_6.clear();
		CONQUEST_REWARDS_RANK_6.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank6", ""));
		CONQUEST_REWARDS_RANK_7.clear();
		CONQUEST_REWARDS_RANK_7.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank7", ""));
		CONQUEST_REWARDS_RANK_8.clear();
		CONQUEST_REWARDS_RANK_8.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank8", ""));
		CONQUEST_REWARDS_RANK_9.clear();
		CONQUEST_REWARDS_RANK_9.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank9", ""));
		CONQUEST_REWARDS_RANK_10.clear();
		CONQUEST_REWARDS_RANK_10.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRank10", ""));
		CONQUEST_REWARDS_RANK_PARTICIPANT.clear();
		CONQUEST_REWARDS_RANK_PARTICIPANT.addAll(ItemHolderParser.parseItemHolders(config, "ConquestRewardsRankParticipant", ""));
	}
}
