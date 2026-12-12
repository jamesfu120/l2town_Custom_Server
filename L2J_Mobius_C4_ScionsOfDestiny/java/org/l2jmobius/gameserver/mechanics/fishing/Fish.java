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
package org.l2jmobius.gameserver.mechanics.fishing;

import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a {@code Fish} object within the fishing mechanics.<br>
 * This class stores the data and properties associated with a caught fish.
 * @author nonom
 */
public class Fish implements Cloneable
{
	private final int _fishId;
	private final int _itemId;
	private final String _itemName;
	private int _fishGroup;
	private final int _fishLevel;
	private final double _fishBiteRate;
	private final double _fishGuts;
	private final int _fishHp;
	private final int _fishMaxLength;
	private final double _fishLengthRate;
	private final double _hpRegen;
	private final int _startCombatTime;
	private final int _combatDuration;
	private final int _gutsCheckTime;
	private final double _gutsCheckProbability;
	private final double _cheatingProb;
	private final int _fishGrade;
	
	/**
	 * Creates a new {@code Fish} instance using the provided statistics.<br>
	 * This constructor initializes all fish properties from a {@code StatSet}.
	 * @param set The {@code StatSet} containing the data for the fish.
	 */
	public Fish(StatSet set)
	{
		_fishId = set.getInt("fishId");
		_itemId = set.getInt("itemId");
		_itemName = set.getString("itemName");
		_fishGroup = getGroupId(set.getString("fishGroup"));
		_fishLevel = set.getInt("fishLevel");
		_fishBiteRate = set.getDouble("fishBiteRate"); // TODO: Support needed.
		_fishGuts = set.getDouble("fishGuts");
		_fishHp = set.getInt("fishHp");
		_fishMaxLength = set.getInt("fishMaxLength"); // TODO: Support needed.
		_fishLengthRate = set.getDouble("fishLengthRate"); // TODO: Support needed.
		_hpRegen = set.getDouble("hpRegen");
		_startCombatTime = set.getInt("startCombatTime");
		_combatDuration = set.getInt("combatDuration");
		_gutsCheckTime = set.getInt("gutsCheckTime");
		_gutsCheckProbability = set.getDouble("gutsCheckProbability"); // TODO: Support needed.
		_cheatingProb = set.getDouble("cheatingProb"); // TODO: Support needed.
		_fishGrade = getGradeId(set.getString("fishGrade"));
	}
	
	/**
	 * Creates a new copy of the current {@code Fish} object.<br>
	 * This method performs a shallow copy of all fields.
	 * @return A new {@code Fish} instance or {@code null} if cloning fails.
	 */
	@Override
	public Fish clone()
	{
		try
		{
			return (Fish) super.clone();
		}
		catch (CloneNotSupportedException e)
		{
			return null;
		}
	}
	
	/**
	 * Retrieves the unique identifier for this fish.<br>
	 * This value is used to identify the specific type of fish.
	 * @return The {@code int} ID of the fish.
	 */
	public int getFishId()
	{
		return _fishId;
	}
	
	/**
	 * Retrieves the unique item identifier for this fish.<br>
	 * This value is used to identify the specific item in the game database.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the display name of the fish.<br>
	 * This method returns the {@code String} value stored in the internal item name field.
	 * @return The name of the fish as a {@code String}.
	 */
	public String getItemName()
	{
		return _itemName;
	}
	
	/**
	 * Retrieves the group identifier for this fish.<br>
	 * This value is used to categorize different types of fish.
	 * @return the {@code int} value representing the fish group.
	 */
	public int getFishGroup()
	{
		return _fishGroup;
	}
	
	/**
	 * Retrieves the level of the fish.<br>
	 * This value represents the specific level assigned to the {@code Fish}.
	 * @return The current level of the fish as an {@code int}.
	 */
	public int getFishLevel()
	{
		return _fishLevel;
	}
	
	/**
	 * Retrieves the bite rate for this fish.<br>
	 * This value determines how often a fish will bite the hook.
	 * @return The {@code double} value representing the bite rate.
	 */
	public double getFishBiteRate()
	{
		return _fishBiteRate;
	}
	
	/**
	 * Retrieves the guts value of the fish.<br>
	 * This value is used to determine the success of a guts check.
	 * @return the {@code double} value representing the fish guts.
	 */
	public double getFishGuts()
	{
		return _fishGuts;
	}
	
	/**
	 * Retrieves the current health points of the fish.<br>
	 * This value represents how much damage the fish can take.
	 * @return The current {@code int} health points of the fish.
	 */
	public int getFishHp()
	{
		return _fishHp;
	}
	
	/**
	 * Retrieves the maximum length of the fish.<br>
	 * This value represents the upper limit for a fish's size.
	 * @return the maximum length as an {@code int}.
	 */
	public int getFishMaxLength()
	{
		return _fishMaxLength;
	}
	
	/**
	 * Retrieves the length rate for the fish.<br>
	 * This value determines how long the fish grows relative to its maximum size.
	 * @return The current {@code double} value of the fish length rate.
	 */
	public double getFishLengthRate()
	{
		return _fishLengthRate;
	}
	
	/**
	 * Retrieves the health regeneration rate of the fish.<br>
	 * This value determines how quickly the fish recovers health.
	 * @return The {@code double} value representing the health regeneration rate.
	 */
	public double getHpRegen()
	{
		return _hpRegen;
	}
	
	/**
	 * Retrieves the time when the combat with the fish begins.<br>
	 * This value is used to calculate the timing of fishing mechanics.
	 * @return the start combat time as an {@code int}.
	 */
	public int getStartCombatTime()
	{
		return _startCombatTime;
	}
	
	/**
	 * Retrieves the total duration of the combat.<br>
	 * This value represents how long the fight with the fish lasts.
	 * @return the length of the combat as an {@code int}.
	 */
	public int getCombatDuration()
	{
		return _combatDuration;
	}
	
	/**
	 * Retrieves the time duration for a guts check.<br>
	 * This value is used during fishing mechanics.
	 * @return the {@code int} value of the guts check time.
	 */
	public int getGutsCheckTime()
	{
		return _gutsCheckTime;
	}
	
	/**
	 * Retrieves the probability of a guts check occurring.<br>
	 * This value is used to determine if a player must pass a test to catch the fish.
	 * @return The {@code double} probability value for the guts check.
	 */
	public double getGutsCheckProbability()
	{
		return _gutsCheckProbability;
	}
	
	/**
	 * Retrieves the probability of cheating for this fish.<br>
	 * This value is stored as a {@code double}.
	 * @return The cheating probability.
	 */
	public double getCheatingProb()
	{
		return _cheatingProb;
	}
	
	/**
	 * Retrieves the grade of the fish.<br>
	 * This value represents the rarity or quality level.
	 * @return The {@code int} value representing the fish grade.
	 */
	public int getFishGrade()
	{
		return _fishGrade;
	}
	
	/**
	 * Sets the group identifier for this {@code Fish}.<br>
	 * This value determines which category the fish belongs to.
	 * @param fg The new group ID to assign.
	 */
	public void setFishGroup(int fg)
	{
		_fishGroup = fg;
	}
	
	/**
	 * Retrieves the group identifier based on a specific name.<br>
	 * This method maps string keys to their corresponding integer IDs.
	 * @param name The name used to identify the fish group.
	 * @return The integer ID of the group, or 0 if no match is found.
	 */
	private int getGroupId(String name)
	{
		switch (name)
		{
			case "swift":
			{
				return 1;
			}
			case "ugly":
			{
				return 2;
			}
			case "fish_box":
			{
				return 3;
			}
			case "easy_wide":
			{
				return 4;
			}
			case "easy_swift":
			{
				return 5;
			}
			case "easy_ugly":
			{
				return 6;
			}
			case "hard_wide":
			{
				return 7;
			}
			case "hard_swift":
			{
				return 8;
			}
			case "hard_ugly":
			{
				return 9;
			}
			case "hs_fish":
			{
				return 10; // FIXME: Verify the ID
			}
			case "wide":
			default:
			{
				return 0;
			}
		}
	}
	
	/**
	 * Retrieves the grade identifier based on a specific name.<br>
	 * This method maps string keys to their corresponding integer IDs.<br>
	 * It defaults to {@code 1} if the name is not recognized.
	 * @param name The name of the fish grade to look up.
	 * @return The integer ID associated with the provided name.
	 */
	private int getGradeId(String name)
	{
		switch (name)
		{
			case "fish_easy":
			{
				return 0;
			}
			case "fish_hard":
			{
				return 2;
			}
			case "fish_normal":
			default:
			{
				return 1;
			}
		}
	}
}
