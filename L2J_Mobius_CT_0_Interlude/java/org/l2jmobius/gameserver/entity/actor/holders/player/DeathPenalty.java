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

import java.util.logging.Logger;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.EtcStatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the Death Penalty debuff of a {@code Player}, called Shilen's Breath since Ertheia.<br>
 * It reads the current level from the effect list and raises or lowers it through the skill.
 * @author Mobius
 */
public class DeathPenalty
{
	private static final Logger LOGGER = Logger.getLogger(DeathPenalty.class.getName());
	
	private final Player _player;
	private int _level = 0;
	
	/**
	 * Creates a new {@code DeathPenalty} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public DeathPenalty(Player player)
	{
		_player = player;
	}
	
	/**
	 * Retrieves the current level of the death penalty buff.<br>
	 * This value indicates how many levels the death penalty is currently at.
	 * @return The integer level of the death penalty buff.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Sets the current death penalty buff level for the player.<br>
	 * This value determines the severity of the penalty applied after death.
	 * @param level The new death penalty level to set.
	 */
	public void setLevel(int level)
	{
		_level = level;
	}
	
	/**
	 * Calculates and updates the death penalty buff level based on the killer.<br>
	 * This method checks if the player is eligible for a penalty.<br>
	 * It applies different reduction stats depending on whether the killer is a raid, monster, or playable character.<br>
	 * If a random roll succeeds, it calls {@code increase()}.
	 * @param killer The {@code Creature} that killed the player.
	 */
	public void calculate(Creature killer)
	{
		if (killer == null)
		{
			LOGGER.warning(_player + " called DeathPenalty.calculate with killer null!");
			return;
		}
		
		if (_player.isResurrectSpecialAffected() || _player.isLucky() || _player.isOnEvent() || _player.isInsideZone(ZoneId.PVP) || _player.isInsideZone(ZoneId.SIEGE) || _player.isGM())
		{
			return;
		}
		
		double percent = 1.0;
		if (killer.isRaid())
		{
			percent *= _player.getStat().getValue(Stat.REDUCE_DEATH_PENALTY_BY_RAID, 1);
		}
		else if (killer.isMonster())
		{
			percent *= _player.getStat().getValue(Stat.REDUCE_DEATH_PENALTY_BY_MOB, 1);
		}
		else if (killer.isPlayable())
		{
			percent *= _player.getStat().getValue(Stat.REDUCE_DEATH_PENALTY_BY_PVP, 1);
		}
		
		if (((_player.getKarma() > 0) || (Rnd.get(1, 100) <= ((PlayerConfig.DEATH_PENALTY_CHANCE) * percent))) && (!killer.isPlayable() || (_player.getKarma() > 0)))
		{
			increase();
		}
	}
	
	/**
	 * Increases the current death penalty buff level for the player.<br>
	 * This method checks if the level is below 15 before proceeding.<br>
	 * It removes the old skill and adds a new one based on the updated level.<br>
	 * A message is sent to the player to notify them of the change.
	 */
	public void increase()
	{
		if (_level >= 15)
		{
			return;
		}
		
		if (_level != 0)
		{
			final Skill skill = SkillData.getInstance().getSkill(5076, getLevel());
			if (skill != null)
			{
				_player.removeSkill(skill, true);
			}
		}
		
		_level++;
		_player.addSkill(SkillData.getInstance().getSkill(5076, getLevel()), false);
		_player.sendPacket(new EtcStatusUpdate(_player));
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_DEATH_PENALTY_IS_NOW_LEVEL_S1);
		sm.addInt(_level);
		_player.sendPacket(sm);
	}
	
	/**
	 * Reduces the current death penalty buff level by one.<br>
	 * This method removes the old skill and adds a new one if applicable.<br>
	 * It also sends a message to the player regarding their status.
	 */
	public void decrease()
	{
		if (_level <= 0)
		{
			return;
		}
		
		final Skill skill = SkillData.getInstance().getSkill(5076, getLevel());
		if (skill != null)
		{
			_player.removeSkill(skill, true);
		}
		
		_level--;
		
		if (_level > 0)
		{
			_player.addSkill(SkillData.getInstance().getSkill(5076, getLevel()), false);
			_player.sendPacket(new EtcStatusUpdate(_player));
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_DEATH_PENALTY_IS_NOW_LEVEL_S1);
			sm.addInt(_level);
			_player.sendPacket(sm);
		}
		else
		{
			_player.sendPacket(new EtcStatusUpdate(_player));
			_player.sendPacket(SystemMessageId.YOUR_DEATH_PENALTY_HAS_BEEN_LIFTED);
		}
	}
	
	/**
	 * Restores the death penalty buff to the player.<br>
	 * This method checks if the {@code _level} is greater than {@code 0}.<br>
	 * If valid, it adds the corresponding skill from {@code SkillData}.
	 */
	public void restore()
	{
		if (_level > 0)
		{
			_player.addSkill(SkillData.getInstance().getSkill(5076, getLevel()), false);
		}
	}
}
