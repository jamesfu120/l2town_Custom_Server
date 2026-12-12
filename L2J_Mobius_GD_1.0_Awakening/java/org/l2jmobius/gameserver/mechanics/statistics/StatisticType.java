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
package org.l2jmobius.gameserver.mechanics.statistics;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.type.CrystalType;

/**
 * Statistic categories shown by the museum world statistics window.<br>
 * Ids, parameters and value units follow the client StatisticName-e.dat table.<br>
 * Durations are stored in seconds, the client converts them to minutes.
 * @author Mobius
 */
public enum StatisticType
{
	ACQUIRED_XP(0, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	ACQUIRED_ADENA(1, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PLAY_DURATION(2, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	BATTLE_DURATION(3, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PARTY_DURATION(4, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	FULL_PARTY_DURATION(5, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PRIVATE_STORE_SALES(11, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	QUEST_CLEAR(12, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	SOULSHOT_USAGE(13, ValueMode.ACCUMULATE, ParamKind.GRADE, false),
	SPIRITSHOT_USAGE(14, ValueMode.ACCUMULATE, ParamKind.GRADE, false),
	RESURRECTIONS_CAST(18, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	RESURRECTIONS_RECEIVED(19, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	DEATHS(20, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	WEAPON_MAX_ENCHANT(21, ValueMode.MAX, ParamKind.GRADE, false),
	WEAPON_ENCHANT_ATTEMPTS(22, ValueMode.ACCUMULATE, ParamKind.GRADE, false),
	ARMOR_MAX_ENCHANT(23, ValueMode.MAX, ParamKind.GRADE, false),
	ARMOR_ENCHANT_ATTEMPTS(24, ValueMode.ACCUMULATE, ParamKind.GRADE, false),
	MONSTER_KILLS(1000, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	MONSTER_KILL_XP(1001, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	DEATHS_BY_MONSTERS(1002, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	MAX_MONSTER_HIT(1003, ValueMode.MAX, ParamKind.CLASS, false),
	MONSTER_DAMAGE_DEALT(1004, ValueMode.ACCUMULATE, ParamKind.CLASS, false),
	MONSTER_DAMAGE_RECEIVED(1005, ValueMode.ACCUMULATE, ParamKind.CLASS, false),
	RAID_KILLS(1006, ValueMode.ACCUMULATE, ParamKind.RAID, false),
	PK_DEFEATS(2001, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PVP_DEFEATS(2002, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PK_VICTORIES(2004, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	PVP_VICTORIES(2005, ValueMode.ACCUMULATE, ParamKind.NONE, false),
	MAX_PVP_HIT(2006, ValueMode.MAX, ParamKind.CLASS, false),
	PVP_DAMAGE_DEALT(2007, ValueMode.ACCUMULATE, ParamKind.CLASS, false),
	PVP_DAMAGE_RECEIVED(2008, ValueMode.ACCUMULATE, ParamKind.CLASS, false),
	CLAN_MEMBERS(3000, ValueMode.CURRENT, ParamKind.NONE, true),
	CLAN_JOINS(3001, ValueMode.ACCUMULATE, ParamKind.NONE, true),
	CLAN_WITHDRAWALS(3002, ValueMode.ACCUMULATE, ParamKind.NONE, true),
	CLAN_FAME(3003, ValueMode.CURRENT, ParamKind.NONE, true),
	CLAN_ASSET(3004, ValueMode.CURRENT, ParamKind.NONE, true),
	CLAN_PVP_COUNT(3005, ValueMode.ACCUMULATE, ParamKind.NONE, true),
	CLAN_WARS_WON(3006, ValueMode.ACCUMULATE, ParamKind.NONE, true);
	
	/**
	 * How a new value combines with the stored value.
	 */
	public enum ValueMode
	{
		ACCUMULATE,
		MAX,
		CURRENT
	}
	
	/**
	 * What the parameter of a statistic identifies.
	 */
	public enum ParamKind
	{
		NONE,
		GRADE,
		CLASS,
		RAID
	}
	
	private static final Map<Integer, StatisticType> BY_ID = new HashMap<>();
	static
	{
		for (StatisticType type : values())
		{
			BY_ID.put(type._id, type);
		}
	}
	
	private final int _id;
	private final ValueMode _valueMode;
	private final ParamKind _paramKind;
	private final boolean _clan;
	
	StatisticType(int id, ValueMode valueMode, ParamKind paramKind, boolean clan)
	{
		_id = id;
		_valueMode = valueMode;
		_paramKind = paramKind;
		_clan = clan;
	}
	
	public int getId()
	{
		return _id;
	}
	
	public ValueMode getValueMode()
	{
		return _valueMode;
	}
	
	public ParamKind getParamKind()
	{
		return _paramKind;
	}
	
	/**
	 * @return {@code true} when the statistic ranks clans instead of players.
	 */
	public boolean isClan()
	{
		return _clan;
	}
	
	/**
	 * Finds a statistic by its client id.
	 * @param id The client statistic id.
	 * @return The {@code StatisticType}, or {@code null} when unknown.
	 */
	public static StatisticType getById(int id)
	{
		return BY_ID.get(id);
	}
	
	/**
	 * Converts an item grade to the parameter the client uses for grade based statistics.
	 * @param crystalType The item {@code CrystalType}.
	 * @return The client grade parameter, 0 for no grade.
	 */
	public static int gradeParam(CrystalType crystalType)
	{
		switch (crystalType)
		{
			case D:
			{
				return 1;
			}
			case C:
			{
				return 2;
			}
			case B:
			{
				return 3;
			}
			case A:
			{
				return 4;
			}
			case S:
			{
				return 5;
			}
			case S80:
			{
				return 6;
			}
			case S84:
			{
				return 7;
			}
			case R:
			{
				return 8;
			}
			case R95:
			{
				return 10;
			}
			case R99:
			{
				return 11;
			}
			default:
			{
				return 0;
			}
		}
	}
}
