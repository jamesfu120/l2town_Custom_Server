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
package org.l2jmobius.gameserver.entity.actor.stat;

import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.data.xml.PetData;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.type.SwampZone;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.playable.OnPlayableExpChanged;
import org.l2jmobius.gameserver.mechanics.events.returns.TerminateReturn;

/**
 * Represents the statistics specific to a {@code Playable} entity.<br>
 * This class handles attributes that are unique to players and other playable characters in the game world.
 */
public class PlayableStat extends CreatureStat
{
	protected static final Logger LOGGER = Logger.getLogger(PlayableStat.class.getName());
	
	/**
	 * Creates a new {@code PlayableStat} instance for a specific character.<br>
	 * This constructor initializes the statistics using the provided {@code Playable} object.
	 * @param activeChar The {@code Playable} character whose stats are being initialized.
	 */
	public PlayableStat(Playable activeChar)
	{
		super(activeChar);
	}
	
	/**
	 * Adds a specific amount of experience to the character.<br>
	 * This method updates the level if the new experience threshold is met.<br>
	 * It also handles special logic for pets and sends packets to players when they level up.
	 * @param amount The amount of experience to add.
	 * @return {@code true} if the experience was added successfully, or {@code false} if the action was terminated by an event.
	 */
	public boolean addExp(long amount)
	{
		final Playable playable = getActiveChar();
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYABLE_EXP_CHANGED, playable))
		{
			final TerminateReturn term = EventDispatcher.getInstance().notifyEvent(new OnPlayableExpChanged(playable, getExp(), getExp() + amount), playable, TerminateReturn.class);
			if ((term != null) && term.terminate())
			{
				return false;
			}
		}
		
		if (((getExp() + amount) < 0) || ((amount > 0) && (getExp() == (getExpForLevel(getMaxLevel()) - 1))))
		{
			return true;
		}
		
		long value = amount;
		if ((getExp() + value) >= getExpForLevel(getMaxLevel()))
		{
			value = getExpForLevel(getMaxLevel()) - 1 - getExp();
		}
		
		setExp(getExp() + value);
		byte minimumLevel = 1;
		if (playable.isPet())
		{
			// Get minimum level from NpcTemplate.
			minimumLevel = (byte) PetData.getInstance().getPetMinLevel(playable.asPet().getTemplate().getId());
		}
		
		byte level = minimumLevel; // minimum level
		for (byte tmp = level; tmp <= getMaxLevel(); tmp++)
		{
			if (getExp() >= getExpForLevel(tmp))
			{
				continue;
			}
			
			level = --tmp;
			break;
		}
		
		if ((level != getLevel()) && (level >= minimumLevel))
		{
			addLevel((byte) (level - getLevel()));
		}
		
		return true;
	}
	
	/**
	 * Removes a specific amount of experience from the actor.<br>
	 * This method ensures that the remaining experience does not drop below the required level threshold.<br>
	 * It also handles level reduction if the experience loss causes a level down.
	 * @param amount The amount of experience to remove.
	 * @return {@code true} if the operation was successful.
	 */
	public boolean removeExp(long amount)
	{
		long value = amount;
		if ((getExp() - value) < 0)
		{
			value = getExp() - 1;
		}
		
		setExp(getExp() - value);
		byte minimumLevel = 1;
		final Playable playable = getActiveChar();
		if (playable.isPet())
		{
			// Get minimum level from NpcTemplate.
			minimumLevel = (byte) PetData.getInstance().getPetMinLevel(playable.asPet().getTemplate().getId());
		}
		
		byte level = minimumLevel;
		for (byte tmp = level; tmp <= getMaxLevel(); tmp++)
		{
			if (getExp() >= getExpForLevel(tmp))
			{
				continue;
			}
			
			level = --tmp;
			break;
		}
		
		if ((level != getLevel()) && (level >= minimumLevel))
		{
			addLevel((byte) (level - getLevel()));
		}
		
		return true;
	}
	
	/**
	 * Removes a specified amount of experience and skill points.<br>
	 * This method checks if the provided values are greater than {@code 0}.<br>
	 * It attempts to subtract both values from the current totals.
	 * @param removeExp The amount of experience to remove.
	 * @param removeSp The amount of skill points to remove.
	 * @return {@code true} if either experience or skill points were successfully removed, otherwise {@code false}.
	 */
	public boolean removeExpAndSp(long removeExp, long removeSp)
	{
		boolean expRemoved = false;
		boolean spRemoved = false;
		if (removeExp > 0)
		{
			expRemoved = removeExp(removeExp);
		}
		
		if (removeSp > 0)
		{
			spRemoved = removeSp(removeSp);
		}
		
		return expRemoved || spRemoved;
	}
	
	/**
	 * Increases the level of the playable character by a specific amount.<br>
	 * This method checks if the new level exceeds the maximum allowed limit.<br>
	 * It also updates the experience points and restores health and mana.
	 * @param amount The number of levels to add.
	 * @return {@code true} if the level was successfully increased, otherwise {@code false}.
	 */
	public boolean addLevel(byte amount)
	{
		byte value = amount;
		if ((getLevel() + value) > (getMaxLevel() - 1))
		{
			if (getLevel() < (getMaxLevel() - 1))
			{
				value = (byte) (getMaxLevel() - 1 - getLevel());
			}
			else
			{
				return false;
			}
		}
		
		final boolean levelIncreased = (getLevel() + value) > getLevel();
		value += getLevel();
		setLevel(value);
		
		// Sync up exp with current level.
		if ((getExp() >= getExpForLevel(getLevel() + 1)) || (getExpForLevel(getLevel()) > getExp()))
		{
			setExp(getExpForLevel(getLevel()));
		}
		
		final Playable playable = getActiveChar();
		if (!levelIncreased && playable.isPlayer() && !playable.isGM() && PlayerConfig.DECREASE_SKILL_LEVEL)
		{
			playable.asPlayer().checkPlayerSkills();
		}
		
		if (!levelIncreased)
		{
			return false;
		}
		
		playable.getStatus().setCurrentHp(playable.getStat().getMaxHp());
		playable.getStatus().setCurrentMp(playable.getStat().getMaxMp());
		
		return true;
	}
	
	/**
	 * Adds a specific amount of SP to the character.<br>
	 * This method ensures that the total SP does not exceed {@code PlayerConfig.MAX_SP}.<br>
	 * It returns {@code false} if the amount is negative or if the character is already at maximum SP.
	 * @param amount The amount of SP to add.
	 * @return {@code true} if the SP was successfully updated, and {@code false} otherwise.
	 */
	public boolean addSp(long amount)
	{
		if (amount < 0)
		{
			LOGGER.warning("wrong usage");
			return false;
		}
		
		final long currentSp = getSp();
		if (currentSp >= PlayerConfig.MAX_SP)
		{
			return false;
		}
		
		long value = amount;
		if (currentSp > (PlayerConfig.MAX_SP - value))
		{
			value = PlayerConfig.MAX_SP - currentSp;
		}
		
		setSp(currentSp + value);
		return true;
	}
	
	/**
	 * Reduces the current SP of the actor.<br>
	 * If the requested {@code amount} is greater than the current SP, it sets the SP to 0.
	 * @param amount The amount of SP to remove.
	 * @return Always returns {@code true}.
	 */
	public boolean removeSp(long amount)
	{
		final long currentSp = getSp();
		if (currentSp < amount)
		{
			setSp(getSp() - currentSp);
			return true;
		}
		
		setSp(getSp() - amount);
		return true;
	}
	
	/**
	 * Retrieves the total experience required to reach a specific level.<br>
	 * This value is fetched from the {@code ExperienceData} configuration.
	 * @param level The target level to check.
	 * @return The amount of experience needed for the given {@code level}.
	 */
	public long getExpForLevel(int level)
	{
		return ExperienceData.getInstance().getExpForLevel(level);
	}
	
	/**
	 * Returns the current movement speed of the character.<br>
	 * This value accounts for any active zone modifiers.<br>
	 * For example, it applies a bonus if the character is in a {@code SwampZone}.
	 * @return The calculated run speed as a {@code double}.
	 */
	@Override
	public double getRunSpeed()
	{
		final Playable playable = getActiveChar();
		if (playable.isInsideZone(ZoneId.SWAMP))
		{
			final SwampZone zone = ZoneManager.getInstance().getZone(playable, SwampZone.class);
			if (zone != null)
			{
				return super.getRunSpeed() * zone.getMoveBonus();
			}
		}
		
		return super.getRunSpeed();
	}
	
	/**
	 * Returns the current walking speed of the character.<br>
	 * This value is adjusted if the character is inside a {@code SwampZone}.<br>
	 * The calculation applies the move bonus from the zone to the base walk speed.
	 * @return the calculated walk speed as a {@code double}
	 */
	@Override
	public double getWalkSpeed()
	{
		final Playable playable = getActiveChar();
		if (playable.isInsideZone(ZoneId.SWAMP))
		{
			final SwampZone zone = ZoneManager.getInstance().getZone(playable, SwampZone.class);
			if (zone != null)
			{
				return super.getWalkSpeed() * zone.getMoveBonus();
			}
		}
		
		return super.getWalkSpeed();
	}
	
	/**
	 * Retrieves the current active character.<br>
	 * This method returns the {@code Playable} entity associated with these stats.
	 * @return The active {@code Playable} object.
	 */
	@Override
	public Playable getActiveChar()
	{
		return super.getActiveChar().asPlayable();
	}
	
	/**
	 * Retrieves the maximum level allowed for a character.<br>
	 * This value is fetched from the {@code ExperienceData} configuration.
	 * @return The maximum level as an {@code int}.
	 */
	public int getMaxLevel()
	{
		return ExperienceData.getInstance().getMaxLevel();
	}
	
	/**
	 * Retrieves the physical attack angle for the character.<br>
	 * It checks if the character is holding a {@code Weapon}.<br>
	 * If a weapon exists, it returns the base attack angle from that weapon.<br>
	 * Otherwise, it returns the default value from the parent class.
	 * @return The integer value of the physical attack angle.
	 */
	@Override
	public int getPhysicalAttackAngle()
	{
		final Weapon weapon = getActiveChar().getActiveWeaponItem();
		return weapon != null ? weapon.getBaseAttackAngle() : super.getPhysicalAttackAngle();
	}
}
