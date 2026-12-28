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

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.BiFunction;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.custom.ClassBalanceConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Position;
import org.l2jmobius.gameserver.entity.actor.templates.CreatureTemplate;
import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillConditionScope;
import org.l2jmobius.gameserver.mechanics.stats.MoveType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.mechanics.stats.TraitType;
import org.l2jmobius.gameserver.util.MathUtil;

/**
 * Represents the statistics and attributes of a {@code Creature}.<br>
 * This class manages various stats like health, mana, and defense for entities in the game.<br>
 * It handles calculations for modifiers, buffs, and base values.
 */
public class CreatureStat
{
	private static final int DIVINE_INSPIRATION = 1405;
	
	private final Creature _creature;
	private long _exp = 0;
	private long _sp = 0;
	private byte _level = 1;
	/** Creature's maximum buff count. */
	private int _maxBuffCount = PlayerConfig.BUFFS_MAX_AMOUNT;
	/** Speed multiplier set by admin gmspeed command. */
	private double _gmSpeedMultiplier = 1;
	
	private final Map<Integer, Double> _mpConsumeStat = new ConcurrentHashMap<>();
	private final Map<Stat, Double> _statsAdd = new EnumMap<>(Stat.class);
	private final Map<Stat, Double> _statsMul = new EnumMap<>(Stat.class);
	private final Map<Stat, Map<MoveType, Double>> _moveTypeStats = new ConcurrentHashMap<>();
	private final Map<Stat, Map<Position, Double>> _positionStats = new ConcurrentHashMap<>();
	private final Map<Integer, Deque<Double>> _skillEvasionStat = new ConcurrentHashMap<>();
	private final Map<Stat, Double> _fixedValue = new ConcurrentHashMap<>();
	
	private final float[] _attackTraitValues = new float[TraitType.values().length];
	private final float[] _defenceTraitValues = new float[TraitType.values().length];
	private final Set<TraitType> _attackTraits = EnumSet.noneOf(TraitType.class);
	private final Set<TraitType> _defenceTraits = EnumSet.noneOf(TraitType.class);
	private final Set<TraitType> _invulnerableTraits = EnumSet.noneOf(TraitType.class);
	
	private ScheduledFuture<?> _recalculateStatsTask = null;
	private final AtomicBoolean _broadcast = new AtomicBoolean();
	private final ReentrantReadWriteLock _lock = new ReentrantReadWriteLock();
	
	/**
	 * Creates a new {@code CreatureStat} instance for a specific creature.<br>
	 * This constructor initializes the internal trait values to their default states.
	 * @param creature The {@code Creature} object associated with these statistics.
	 */
	public CreatureStat(Creature creature)
	{
		_creature = creature;
		for (int i = 0; i < TraitType.values().length; i++)
		{
			_attackTraitValues[i] = 1;
			_defenceTraitValues[i] = 1;
		}
	}
	
	/**
	 * Retrieves the {@code Creature} associated with these statistics.<br>
	 * This method returns the primary entity owner of the stats.
	 * @return The {@code Creature} instance.
	 */
	public Creature getActiveChar()
	{
		return _creature;
	}
	
	/**
	 * Retrieves the current accuracy value of the creature.<br>
	 * This value is used to determine hit success in combat.
	 * @return the accuracy as an {@code int}
	 */
	public int getAccuracy()
	{
		return (int) Math.round(getValue(Stat.ACCURACY_COMBAT));
	}
	
	/**
	 * Retrieves the current attack speed multiplier for the creature.<br>
	 * This value is calculated based on the base physical attack speed of the template.
	 * @return The calculated {@code float} multiplier.
	 */
	public float getAttackSpeedMultiplier()
	{
		return (float) ((1.1 * getPAtkSpd()) / _creature.getTemplate().getBasePAtkSpd());
	}
	
	/**
	 * Calculates the critical damage value from a base value.<br>
	 * This method applies the {@code Stat.CRITICAL_DAMAGE} modifiers.
	 * @param init The initial critical damage value to use for calculation.
	 * @return The calculated critical damage as a {@code double}.
	 */
	public double getCriticalDmg(double init)
	{
		return getValue(Stat.CRITICAL_DAMAGE, init);
	}
	
	/**
	 * Calculates the critical hit rate of the creature.<br>
	 * The result is capped by the maximum rate defined in {@code PlayerConfig}.
	 * @return The final critical hit rate as an {@code int}.
	 */
	public int getCriticalHit()
	{
		return (int) (Math.min(getValue(Stat.CRITICAL_RATE), PlayerConfig.MAX_PCRIT_RATE) + .5);
	}
	
	/**
	 * Calculates the evasion rate of the creature.<br>
	 * The result is rounded to the nearest integer and capped by {@code PlayerConfig.MAX_EVASION}.
	 * @return The final evasion rate as an {@code int}.
	 */
	public int getEvasionRate()
	{
		return Math.min((int) Math.round(getValue(Stat.EVASION_RATE)), PlayerConfig.MAX_EVASION);
	}
	
	/**
	 * Retrieves the current experience points of the creature.
	 * @return the total amount of {@code exp} as a {@code long}.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Sets the experience points for the creature.<br>
	 * This updates the internal {@code _exp} field with a new value.
	 * @param value The new experience value to set.
	 */
	public void setExp(long value)
	{
		_exp = value;
	}
	
	/**
	 * Retrieves the current level of the creature.
	 * @return The level as a {@code byte}.
	 */
	public byte getLevel()
	{
		return _level;
	}
	
	/**
	 * Sets the level of the creature.<br>
	 * This updates the internal {@code _level} field.
	 * @param value The new level to set.
	 */
	public void setLevel(byte value)
	{
		_level = value;
	}
	
	/**
	 * Calculates the magical attack range for a specific skill.<br>
	 * If the {@code Skill} is provided, it uses the magic attack range formula based on that skill's cast range.<br>
	 * If the {@code Skill} is {@code null}, it returns the base attack range of the creature template.
	 * @param skill The {@code Skill} to use for the calculation.
	 * @return The calculated magical attack range as an {@code int}.
	 */
	public int getMagicalAttackRange(Skill skill)
	{
		if (skill != null)
		{
			return (int) getValue(Stat.MAGIC_ATTACK_RANGE, skill.getCastRange());
		}
		
		return _creature.getTemplate().getBaseAttackRange();
	}
	
	/**
	 * Retrieves the maximum CP value for the creature.<br>
	 * This method returns the current {@code MAX_CP} stat as an {@code int}.
	 * @return The maximum CP of the creature.
	 */
	public int getMaxCp()
	{
		return (int) getValue(Stat.MAX_CP);
	}
	
	/**
	 * Calculates the maximum amount of {@code CP} that can be recovered.<br>
	 * This value is based on the {@code MAX_RECOVERABLE_CP} stat and the current {@code getMaxCp()} value.
	 * @return The maximum recoverable {@code CP} as an {@code int}.
	 */
	public int getMaxRecoverableCp()
	{
		return (int) getValue(Stat.MAX_RECOVERABLE_CP, getMaxCp());
	}
	
	/**
	 * Retrieves the maximum health points of the creature.<br>
	 * This value is calculated based on the {@code MAX_HP} stat.
	 * @return the current maximum health as an {@code int}
	 */
	public int getMaxHp()
	{
		return (int) getValue(Stat.MAX_HP);
	}
	
	/**
	 * Calculates the maximum amount of health that can be recovered.<br>
	 * This value is based on the {@code MAX_RECOVERABLE_HP} stat.<br>
	 * It uses the current {@code getMaxHp()} as a base for the calculation.
	 * @return The maximum recoverable health as an {@code int}.
	 */
	public int getMaxRecoverableHp()
	{
		return (int) getValue(Stat.MAX_RECOVERABLE_HP, getMaxHp());
	}
	
	/**
	 * Retrieves the maximum mana points for the creature.<br>
	 * This value is calculated based on the {@code Stat.MAX_MP} statistic.
	 * @return The current maximum mana as an {@code int}.
	 */
	public int getMaxMp()
	{
		return (int) getValue(Stat.MAX_MP);
	}
	
	/**
	 * Calculates the maximum amount of {@code MP} that can be recovered.<br>
	 * This value is based on the {@code MAX_RECOVERABLE_MP} stat multiplier.<br>
	 * It uses the current {@code getMaxMp()} as a base for the calculation.
	 * @return The total maximum recoverable {@code MP}.
	 */
	public int getMaxRecoverableMp()
	{
		return (int) getValue(Stat.MAX_RECOVERABLE_MP, getMaxMp());
	}
	
	/**
	 * Retrieves the current magical attack value.<br>
	 * The result is capped by the maximum allowed magic attack in {@code PlayerConfig}.
	 * @return The magical attack amount.
	 */
	public double getMAtk()
	{
		return getValue(Stat.MAGIC_ATTACK);
	}
	
	/**
	 * Retrieves the magic attack speed of the creature.<br>
	 * The result is capped by the maximum allowed magic attack speed in {@code PlayerConfig}.
	 * @return The current magic attack speed as an {@code int}.
	 */
	public int getMAtkSpd()
	{
		return (int) Math.min(getValue(Stat.MAGIC_ATTACK_SPEED), PlayerConfig.MAX_MATK_SPEED);
	}
	
	/**
	 * Calculates the magical critical hit rate for a specific skill.<br>
	 * This method considers the target and applies class balance multipliers.<br>
	 * The final value is capped by the maximum allowed rate in {@code PlayerConfig}.
	 * @param target The {@code Creature} being attacked.
	 * @param skill The {@code Skill} being used.
	 * @return The calculated magical critical hit rate as an integer.
	 */
	public int getMCriticalHit(Creature target, Skill skill)
	{
		int val = (int) getValue(Stat.MCRITICAL_RATE) * 10;
		
		if ((skill != null) && (target != null) && _creature.isPlayable())
		{
			final int classId = _creature.asPlayer().getPlayerClass().getId();
			if (target.isPlayable())
			{
				val = (int) (val * ClassBalanceConfig.PVP_MAGICAL_SKILL_CRITICAL_CHANCE_MULTIPLIERS[classId]);
			}
			else
			{
				val = (int) (val * ClassBalanceConfig.PVE_MAGICAL_SKILL_CRITICAL_CHANCE_MULTIPLIERS[classId]);
			}
		}
		
		return Math.min(val, PlayerConfig.MAX_MCRIT_RATE);
	}
	
	/**
	 * Calculates the magical defense of a {@code Creature}.<br>
	 * This method applies class balance multipliers when a playable target is involved.
	 * @param target The {@code Creature} receiving the attack.
	 * @param skill The {@code Skill} being executed.
	 * @return The final calculated magical defense value as a {@code double}.
	 */
	public double getMDef(Creature target, Skill skill)
	{
		double defence = getValue(Stat.MAGIC_DEFENCE);
		if ((skill != null) && (target != null) && target.isPlayable())
		{
			final int classId = target.asPlayer().getPlayerClass().getId();
			if (skill.isMagic())
			{
				defence *= ClassBalanceConfig.PVE_MAGICAL_SKILL_DEFENCE_MULTIPLIERS[classId];
			}
			else
			{
				defence *= ClassBalanceConfig.PVE_PHYSICAL_SKILL_DEFENCE_MULTIPLIERS[classId];
			}
		}
		
		return defence;
	}
	
	/**
	 * Retrieves the current Constitution value.<br>
	 * This value represents the character's physical endurance.
	 * @return The integer value of the {@code CON} stat.
	 */
	public int getCON()
	{
		return (int) getValue(Stat.STAT_CON);
	}
	
	/**
	 * Retrieves the current Dexterity value.<br>
	 * This method returns the {@code int} value for the {@code STAT_DEX} statistic.
	 * @return The current Dexterity value as an {@code int}.
	 */
	public int getDEX()
	{
		return (int) getValue(Stat.STAT_DEX);
	}
	
	/**
	 * Retrieves the current {@code INT} stat value.<br>
	 * This method returns the integer representation of the {@code STAT_INT} attribute.
	 * @return The current {@code INT} value.
	 */
	public int getINT()
	{
		return (int) getValue(Stat.STAT_INT);
	}
	
	/**
	 * Retrieves the current value of the MEN stat.<br>
	 * This method returns the integer value associated with {@code Stat.STAT_MEN}.
	 * @return the current MEN stat value as an {@code int}
	 */
	public int getMEN()
	{
		return (int) getValue(Stat.STAT_MEN);
	}
	
	/**
	 * Retrieves the current Strength value.<br>
	 * This method returns the {@code int} value associated with {@code Stat.STAT_STR}.
	 * @return The current Strength stat as an {@code int}.
	 */
	public int getSTR()
	{
		return (int) getValue(Stat.STAT_STR);
	}
	
	/**
	 * Retrieves the current {@code WIT} stat value.<br>
	 * This method returns the integer value of the {@code STAT_WIT} attribute.
	 * @return The current {@code WIT} stat as an {@code int}.
	 */
	public int getWIT()
	{
		return (int) getValue(Stat.STAT_WIT);
	}
	
	/**
	 * Calculates the movement speed multiplier for the creature.<br>
	 * This value is used to normalize movement speed based on the environment.<br>
	 * It compares the current move speed against the base template speed.<br>
	 * The result accounts for whether the creature is swimming or walking.
	 * @return the calculated movement speed multiplier as a {@code double}.
	 */
	public double getMovementSpeedMultiplier()
	{
		double baseSpeed;
		if (_creature.isInsideZone(ZoneId.WATER))
		{
			baseSpeed = getBaseMoveSpeed(_creature.isRunning() ? MoveType.FAST_SWIM : MoveType.SLOW_SWIM);
		}
		else
		{
			baseSpeed = getBaseMoveSpeed(_creature.isRunning() ? MoveType.RUN : MoveType.WALK);
		}
		
		return getMoveSpeed() * (1. / baseSpeed);
	}
	
	/**
	 * Sets the speed multiplier for Game Master actions.<br>
	 * This value adjusts how fast a {@code Creature} moves or acts when in GM mode.
	 * @param multipier The multiplier to apply to the movement speed.
	 */
	public void setGmSpeedMultiplier(double multipier)
	{
		_gmSpeedMultiplier = multipier;
	}
	
	/**
	 * Retrieves the current movement speed of the creature.<br>
	 * It checks if the creature is in water to determine which stat to use.<br>
	 * If the creature is swimming, it returns the swim speed.<br>
	 * Otherwise, it returns the standard run speed.
	 * @return the current movement speed as a {@code double}.
	 */
	public double getRunSpeed()
	{
		final double baseRunSpd = _creature.isInsideZone(ZoneId.WATER) ? getSwimRunSpeed() : getBaseMoveSpeed(MoveType.RUN);
		if (baseRunSpd <= 0)
		{
			return 0;
		}
		
		return getValue(Stat.MOVE_SPEED, baseRunSpd * _gmSpeedMultiplier);
	}
	
	/**
	 * Retrieves the current walking speed of the creature.<br>
	 * This value changes depending on whether the creature is in water or on land.
	 * @return The walk speed as a {@code double}.
	 */
	public double getWalkSpeed()
	{
		final double baseWalkSpd = _creature.isInsideZone(ZoneId.WATER) ? getSwimWalkSpeed() : getBaseMoveSpeed(MoveType.WALK);
		if (baseWalkSpd <= 0)
		{
			return 0;
		}
		
		return getValue(Stat.MOVE_SPEED, baseWalkSpd * _gmSpeedMultiplier);
	}
	
	/**
	 * Calculates the current swim run speed.<br>
	 * This method retrieves the base speed for {@code MoveType.FAST_SWIM}.<br>
	 * It then applies the global multiplier and returns the final calculated value.
	 * @return the calculated swim run speed as a {@code double}.
	 */
	public double getSwimRunSpeed()
	{
		final double baseRunSpd = getBaseMoveSpeed(MoveType.FAST_SWIM);
		if (baseRunSpd <= 0)
		{
			return 0;
		}
		
		return getValue(Stat.MOVE_SPEED, baseRunSpd * _gmSpeedMultiplier);
	}
	
	/**
	 * Retrieves the current swim and walk speed.<br>
	 * This value is used to determine how fast a creature moves on land or in water.
	 * @return The movement speed as a {@code double}.
	 */
	public double getSwimWalkSpeed()
	{
		final double baseWalkSpd = getBaseMoveSpeed(MoveType.SLOW_SWIM);
		if (baseWalkSpd <= 0)
		{
			return 0;
		}
		
		return getValue(Stat.MOVE_SPEED, baseWalkSpd * _gmSpeedMultiplier);
	}
	
	/**
	 * Retrieves the base move speed for a specific movement type.<br>
	 * This value is fetched from the creature's template.
	 * @param type The {@code MoveType} to check.
	 * @return The base move speed as a {@code double}.
	 */
	public double getBaseMoveSpeed(MoveType type)
	{
		return _creature.getTemplate().getBaseMoveSpeed(type);
	}
	
	/**
	 * Retrieves the current movement speed of the creature.<br>
	 * This value depends on whether the creature is running or walking.<br>
	 * It also accounts for whether the creature is currently in water.
	 * @return the calculated movement speed as a {@code double}
	 */
	public double getMoveSpeed()
	{
		final boolean running = _creature.isRunning();
		if (_creature.isInsideZone(ZoneId.WATER))
		{
			return running ? getSwimRunSpeed() : getSwimWalkSpeed();
		}
		
		return running ? getRunSpeed() : getWalkSpeed();
	}
	
	/**
	 * Retrieves the magic reuse rate for a specific skill.<br>
	 * This method calculates the value based on the {@code Stat.MAGIC_REUSE_RATE} stat.
	 * @param skill The {@code Skill} object to check the reuse rate for.
	 * @return The calculated magic reuse rate as a {@code double}.
	 */
	public double getMReuseRate(Skill skill)
	{
		return getValue(Stat.MAGIC_REUSE_RATE, 1);
	}
	
	/**
	 * Calculates the reuse time for a specific {@code Skill}.<br>
	 * It checks if the skill has static properties.<br>
	 * If not, it scales the delay based on the skill type reuse rate.
	 * @param skill The {@code Skill} to check.
	 * @return The calculated reuse time as an {@code int}.
	 */
	public int getReuseTime(Skill skill)
	{
		final int reuseDelay = skill.getReuseDelay();
		if (skill.isStaticReuse() || skill.isStatic())
		{
			return reuseDelay;
		}
		
		return (int) (reuseDelay * getValue(skill.isMagic() ? Stat.MAGIC_REUSE_RATE : skill.isDance() ? Stat.DANCE_REUSE : Stat.P_REUSE, 1));
	}
	
	/**
	 * Retrieves the physical attack value of the creature.<br>
	 * The result is capped by the maximum allowed physical attack in {@code PlayerConfig}.
	 * @return The physical attack value.
	 */
	public double getPAtk()
	{
		return getValue(Stat.POWER_ATTACK);
	}
	
	/**
	 * Retrieves the calculated power attack speed of the creature.
	 * @return The rounded power attack speed as a {@code double}.
	 */
	public double getPAtkSpd()
	{
		return Math.round(getValue(Stat.POWER_ATTACK_SPEED));
	}
	
	/**
	 * Calculates the physical defense value of a {@code Creature}.<br>
	 * This method applies class balance multipliers based on whether the target is a player or an NPC.
	 * @param target The {@code Creature} being targeted to determine the context of the calculation.
	 * @return The final calculated physical defense value as a {@code double}.
	 */
	public double getPDef(Creature target)
	{
		final double defence = getValue(Stat.POWER_DEFENCE);
		if (_creature.isPlayable() && (target != null))
		{
			final int classId = _creature.asPlayer().getPlayerClass().getId();
			if (target.isPlayable())
			{
				return ClassBalanceConfig.PVP_PHYSICAL_ATTACK_DEFENCE_MULTIPLIERS[classId] * defence;
			}
			
			return ClassBalanceConfig.PVE_PHYSICAL_ATTACK_DEFENCE_MULTIPLIERS[classId] * defence;
		}
		
		return defence;
	}
	
	/**
	 * Retrieves the physical attack range of the creature.<br>
	 * This value is used to determine how far a character can strike enemies.
	 * @return The physical attack range as an {@code int}.
	 */
	public int getPhysicalAttackRange()
	{
		return (int) getValue(Stat.POWER_ATTACK_RANGE);
	}
	
	/**
	 * Retrieves the physical attack angle of the creature.<br>
	 * This value is currently returned as a default of {@code 0}.
	 * @return The current physical attack angle.
	 */
	public int getPhysicalAttackAngle()
	{
		return 0;
	}
	
	/**
	 * Calculates the weapon reuse modifier.<br>
	 * This method uses the {@code Stat.ATK_REUSE} stat to determine the value.
	 * @return The calculated weapon reuse modifier as a {@code double}.
	 */
	public double getWeaponReuseModifier()
	{
		return getValue(Stat.ATK_REUSE, 1);
	}
	
	/**
	 * Retrieves the shield defense value.<br>
	 * This method returns the current value for {@code Stat.SHIELD_DEFENCE}.
	 * @return The integer value of the shield defense stat.
	 */
	public int getShldDef()
	{
		return (int) getValue(Stat.SHIELD_DEFENCE);
	}
	
	/**
	 * Retrieves the current stamina points.
	 * @return the current amount of {@code sp}
	 */
	public long getSp()
	{
		return _sp;
	}
	
	/**
	 * Sets the current special points of the creature.<br>
	 * This method updates the {@code _sp} field with a new value.
	 * @param value The new amount of special points to set.
	 */
	public void setSp(long value)
	{
		_sp = value;
	}
	
	/**
	 * Retrieves the MP consumption value for a specific magic type.<br>
	 * It returns the configured value from the internal map.<br>
	 * If no specific value is found, it defaults to {@code 1.0}.
	 * @param magicType The identifier of the magic type to check.
	 * @return The MP consumption multiplier as a {@code double}.
	 */
	public double getMpConsumeTypeValue(int magicType)
	{
		final Double val = _mpConsumeStat.get(magicType);
		return val != null ? val.doubleValue() : 1d;
	}
	
	/**
	 * Merges a specific magic type consumption value into the existing stats.<br>
	 * This method uses a provided function to combine the new value with the current one.
	 * @param magicType The identifier for the type of magic being processed.
	 * @param value The numerical value to be merged.
	 * @param func The logic used to merge two {@code Double} values into a single result.
	 */
	public void mergeMpConsumeTypeValue(int magicType, double value, BiFunction<? super Double, ? super Double, ? extends Double> func)
	{
		_mpConsumeStat.merge(magicType, value, func);
	}
	
	/**
	 * Calculates the amount of MP consumed by a specific skill.<br>
	 * This method accounts for dance penalties and skill type consume rates.<br>
	 * It returns 1 if the provided {@code Skill} is {@code null}.
	 * @param skill The {@code Skill} to calculate the cost for.
	 * @return The total MP cost as an {@code int}.
	 */
	public int getMpConsume(Skill skill)
	{
		if (skill == null)
		{
			return 1;
		}
		
		final int skillMpConsume = skill.getMpConsume();
		double mpConsume = skillMpConsume;
		final double nextDanceMpCost = Math.ceil(skillMpConsume / 2.);
		final int danceCount = _creature != null ? _creature.getDanceCount() : 0;
		if (skill.isDance() && PlayerConfig.DANCE_CONSUME_ADDITIONAL_MP && (danceCount > 0))
		{
			mpConsume += danceCount * nextDanceMpCost;
		}
		
		mpConsume = getValue(Stat.MP_CONSUME, mpConsume);
		mpConsume *= getMpConsumeTypeValue(skill.getMagicType());
		if (skill.isDance())
		{
			return (int) getValue(Stat.DANCE_MP_CONSUME_RATE, mpConsume);
		}
		
		if (skill.isMagic())
		{
			return (int) getValue(Stat.MAGICAL_MP_CONSUME_RATE, mpConsume);
		}
		
		return (int) getValue(Stat.PHYSICAL_MP_CONSUME_RATE, mpConsume);
	}
	
	/**
	 * Retrieves the initial MP cost for a specific skill.<br>
	 * If the provided {@code Skill} is {@code null}, it returns a default value of 1.
	 * @param skill The {@code Skill} to check for its MP consumption.
	 * @return The amount of MP consumed initially by the skill.
	 */
	public int getMpInitialConsume(Skill skill)
	{
		return skill == null ? 1 : (int) getValue(Stat.MP_CONSUME, skill.getMpInitialConsume());
	}
	
	/**
	 * Retrieves the primary attack element of the creature.<br>
	 * This method calculates the power for all elements and returns the index of the strongest one.<br>
	 * The result corresponds to the internal constants for Fire, Water, Wind, Earth, Holy, or Dark.
	 * @return the byte value representing the strongest attack element.
	 */
	public byte getAttackElement()
	{
		final Item weaponInstance = _creature.getActiveWeaponInstance();
		
		// 1st order - weapon element
		if ((weaponInstance != null) && (weaponInstance.getAttackElementType() >= 0))
		{
			return weaponInstance.getAttackElementType();
		}
		
		int tempVal = 0;
		byte returnVal = -2;
		for (byte x = 0; x < 6; x++)
		{
			final int elementValue = getAttackElementValue(x);
			if (elementValue > tempVal)
			{
				returnVal = x;
				tempVal = elementValue;
			}
		}
		
		return returnVal;
	}
	
	/**
	 * Retrieves the calculated value for a specific attack element.<br>
	 * Equipped item bonuses are added to the template base before modifiers apply.<br>
	 * It returns {@code 0} if the provided attribute is not recognized.
	 * @param attackAttribute The type of element to retrieve, such as {@code FIRE} or {@code WATER}.
	 * @return The calculated integer value for the specified element.
	 */
	public int getAttackElementValue(byte attackAttribute)
	{
		final CreatureTemplate template = _creature.getTemplate();
		switch (attackAttribute)
		{
			case Elementals.FIRE:
			{
				return (int) getValue(Stat.FIRE_POWER, template.getBaseFire() + getPaperdollStats(Stat.FIRE_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			case Elementals.WATER:
			{
				return (int) getValue(Stat.WATER_POWER, template.getBaseWater() + getPaperdollStats(Stat.WATER_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			case Elementals.WIND:
			{
				return (int) getValue(Stat.WIND_POWER, template.getBaseWind() + getPaperdollStats(Stat.WIND_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			case Elementals.EARTH:
			{
				return (int) getValue(Stat.EARTH_POWER, template.getBaseEarth() + getPaperdollStats(Stat.EARTH_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			case Elementals.HOLY:
			{
				return (int) getValue(Stat.HOLY_POWER, template.getBaseHoly() + getPaperdollStats(Stat.HOLY_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			case Elementals.DARK:
			{
				return (int) getValue(Stat.DARK_POWER, template.getBaseDark() + getPaperdollStats(Stat.DARK_POWER)) + getPaperdollAttackElement(attackAttribute);
			}
			default:
			{
				return 0;
			}
		}
	}
	
	/**
	 * Retrieves the calculated resistance value for a specific element.<br>
	 * Equipped item bonuses are added to the template base before modifiers apply.<br>
	 * If an unknown attribute is provided, it returns the base element resistance.
	 * @param defenseAttribute The type of element to check, such as {@code FIRE}, {@code WATER}, or {@code HOLY}.
	 * @return The calculated integer value for the specified defense element.
	 */
	public int getDefenseElementValue(byte defenseAttribute)
	{
		final CreatureTemplate template = _creature.getTemplate();
		switch (defenseAttribute)
		{
			case Elementals.FIRE:
			{
				return (int) getValue(Stat.FIRE_RES, template.getBaseFireRes() + getPaperdollStats(Stat.FIRE_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			case Elementals.WATER:
			{
				return (int) getValue(Stat.WATER_RES, template.getBaseWaterRes() + getPaperdollStats(Stat.WATER_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			case Elementals.WIND:
			{
				return (int) getValue(Stat.WIND_RES, template.getBaseWindRes() + getPaperdollStats(Stat.WIND_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			case Elementals.EARTH:
			{
				return (int) getValue(Stat.EARTH_RES, template.getBaseEarthRes() + getPaperdollStats(Stat.EARTH_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			case Elementals.HOLY:
			{
				return (int) getValue(Stat.HOLY_RES, template.getBaseHolyRes() + getPaperdollStats(Stat.HOLY_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			case Elementals.DARK:
			{
				return (int) getValue(Stat.DARK_RES, template.getBaseDarkRes() + getPaperdollStats(Stat.DARK_RES)) + getPaperdollDefenceElement(defenseAttribute);
			}
			default:
			{
				return (int) template.getBaseElementRes();
			}
		}
	}
	
	/**
	 * Retrieves the summed paperdoll item contribution for a specific stat.<br>
	 * Creatures without an inventory contribute {@code 0}.
	 * @param stat The {@code Stat} to sum.
	 * @return The paperdoll contribution as a {@code double}.
	 */
	private double getPaperdollStats(Stat stat)
	{
		if (!_creature.isPlayable())
		{
			return 0;
		}
		
		final Inventory inv = _creature.getInventory();
		return inv != null ? inv.getPaperdollCache().getStats(stat) : 0;
	}
	
	/**
	 * Sums the attack attribute values of the equipped weapons matching a specific element.<br>
	 * Creatures without an inventory contribute {@code 0}.
	 * @param element The element to sum.
	 * @return The summed weapon attack attribute value.
	 */
	private int getPaperdollAttackElement(byte element)
	{
		if (!_creature.isPlayable())
		{
			return 0;
		}
		
		final Inventory inv = _creature.getInventory();
		if (inv == null)
		{
			return 0;
		}
		
		int value = 0;
		for (Item item : inv.getPaperdollItems())
		{
			if (!item.isArmor() && (item.getAttackElementType() == element))
			{
				value += item.getAttackElementPower();
			}
		}
		
		return value;
	}
	
	/**
	 * Sums the defence attribute values of the equipped armor pieces for a specific element.<br>
	 * Creatures without an inventory contribute {@code 0}.
	 * @param element The element to sum.
	 * @return The summed armor defence attribute value.
	 */
	private int getPaperdollDefenceElement(byte element)
	{
		if (!_creature.isPlayable())
		{
			return 0;
		}
		
		final Inventory inv = _creature.getInventory();
		if (inv == null)
		{
			return 0;
		}
		
		int value = 0;
		for (Item item : inv.getPaperdollItems())
		{
			if (item.isArmor())
			{
				value += item.getElementDefAttr(element);
			}
		}
		
		return value;
	}
	
	/**
	 * Adds a specific value to an attack trait.<br>
	 * This method updates the total value for the given {@code TraitType}.<br>
	 * It also ensures the trait is added to the set of active traits.
	 * @param traitType The type of the attack trait to modify.
	 * @param value The amount to add to the current trait value.
	 */
	public void mergeAttackTrait(TraitType traitType, float value)
	{
		_lock.readLock().lock();
		try
		{
			_attackTraitValues[traitType.ordinal()] += value;
			_attackTraits.add(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Removes a specific amount from an attack trait.<br>
	 * If the resulting value reaches 1, the trait is removed from the set.
	 * @param traitType The {@code TraitType} to modify.
	 * @param value The amount to subtract from the current trait value.
	 */
	public void removeAttackTrait(TraitType traitType, float value)
	{
		_lock.readLock().lock();
		try
		{
			final int traitOrdinal = traitType.ordinal();
			_attackTraitValues[traitOrdinal] -= value;
			if (_attackTraitValues[traitOrdinal] == 1)
			{
				_attackTraits.remove(traitType);
			}
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Retrieves the value of a specific attack trait.<br>
	 * This method returns the float value associated with the provided {@code TraitType}.
	 * @param traitType The type of attack trait to retrieve.
	 * @return The float value of the requested attack trait.
	 */
	public float getAttackTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			return _attackTraitValues[traitType.ordinal()];
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Checks if the actor possesses a specific attack trait.<br>
	 * This method verifies if the provided {@code TraitType} exists in the current set of traits.
	 * @param traitType The type of attack trait to check for.
	 * @return {@code true} if the actor has the specified trait, otherwise {@code false}.
	 */
	public boolean hasAttackTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			return _attackTraits.contains(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Adds a specific defense trait to the creature.<br>
	 * This method updates the total value for the given {@code TraitType}.<br>
	 * It also ensures the trait is added to the set of active traits.
	 * @param traitType The type of defense trait to modify.
	 * @param value The amount to add to the current trait value.
	 */
	public void mergeDefenceTrait(TraitType traitType, float value)
	{
		_lock.readLock().lock();
		try
		{
			_defenceTraitValues[traitType.ordinal()] += value;
			_defenceTraits.add(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Removes a specific amount from a defense trait.<br>
	 * If the resulting value reaches {@code 1}, the trait is removed from the set.
	 * @param traitType The type of the defense trait to modify.
	 * @param value The amount to subtract from the current trait value.
	 */
	public void removeDefenceTrait(TraitType traitType, float value)
	{
		_lock.readLock().lock();
		try
		{
			final int traitOrdinal = traitType.ordinal();
			_defenceTraitValues[traitOrdinal] -= value;
			if (_defenceTraitValues[traitOrdinal] == 1)
			{
				_defenceTraits.remove(traitType);
			}
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Retrieves the defense value for a specific trait type.<br>
	 * This method returns the numerical value associated with the provided {@code TraitType}.
	 * @param traitType The type of defense trait to query.
	 * @return The float value of the requested defense trait.
	 */
	public float getDefenceTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			return _defenceTraitValues[traitType.ordinal()];
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Checks if the actor possesses a specific defense trait.<br>
	 * This method returns {@code true} if the trait is present.
	 * @param traitType The type of defense trait to check.
	 * @return {@code true} if the trait exists, otherwise {@code false}.
	 */
	public boolean hasDefenceTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			return _defenceTraits.contains(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Adds a specific trait to the set of invulnerable traits.<br>
	 * This method updates the internal collection of {@code TraitType}.
	 * @param traitType The type of trait to be merged into the invulnerability list.
	 */
	public void mergeInvulnerableTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			_invulnerableTraits.add(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Removes a specific invulnerability trait from the actor.<br>
	 * This method updates the internal set of active traits.
	 * @param traitType The {@code TraitType} to be removed.
	 */
	public void removeInvulnerableTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			_invulnerableTraits.remove(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Checks if a specific trait type provides invulnerability.<br>
	 * This method returns {@code true} if the given {@code traitType} is in the invulnerable traits set.
	 * @param traitType The type of trait to check.
	 * @return {@code true} if the trait makes the actor invulnerable, otherwise {@code false}.
	 */
	public boolean isInvulnerableTrait(TraitType traitType)
	{
		_lock.readLock().lock();
		try
		{
			return _invulnerableTraits.contains(traitType);
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Retrieves the maximum number of buffs allowed.<br>
	 * This value limits how many active effects a creature can have.
	 * @return the maximum buff count as an {@code int}.
	 */
	public int getMaxBuffCount()
	{
		return _maxBuffCount + _creature.getSkillLevel(DIVINE_INSPIRATION);
	}
	
	/**
	 * Sets the maximum number of active buffs for a creature.<br>
	 * This value determines how many effects can be applied at once.
	 * @param buffCount The new maximum count of buffs to set.
	 */
	public void setMaxBuffCount(int buffCount)
	{
		_maxBuffCount = buffCount;
	}
	
	/**
	 * Adds a specific value to an existing {@code Stat}.<br>
	 * This method updates the internal collection of stats.<br>
	 * It uses the addition function defined within the {@code Stat} object.
	 * @param stat The {@code Stat} object to be updated.
	 * @param value The numeric amount to add to the statistic.
	 */
	public void mergeAdd(Stat stat, Double value)
	{
		_statsAdd.merge(stat, value, stat::functionAdd);
	}
	
	/**
	 * Multiplies a specific statistic by a given value.<br>
	 * This method updates the multiplier for the provided {@code Stat}.<br>
	 * It uses the multiplication function defined within the {@code Stat} object.
	 * @param stat The {@code Stat} to be modified.
	 * @param value The {@code Double} value to multiply by.
	 */
	public void mergeMul(Stat stat, Double value)
	{
		_statsMul.merge(stat, value, stat::functionMul);
	}
	
	/**
	 * Retrieves the additive value for a specific statistic.<br>
	 * This method calculates the total bonus without applying any multipliers.
	 * @param stat The {@code Stat} type to retrieve.
	 * @return The total additive value as a {@code double}.
	 */
	public double getAdd(Stat stat)
	{
		return getAdd(stat, 0d);
	}
	
	/**
	 * Retrieves the added value for a specific {@code Stat}.<br>
	 * If no value is found, it returns the provided default.
	 * @param stat The {@code Stat} type to look up.
	 * @param defaultValue The value to return if the stat is not present.
	 * @return The double value of the added stat or the default value.
	 */
	public double getAdd(Stat stat, double defaultValue)
	{
		_lock.readLock().lock();
		try
		{
			final Double val = _statsAdd.get(stat);
			return val != null ? val.doubleValue() : defaultValue;
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Retrieves the additional value for a specific {@code Stat}.<br>
	 * This method calculates the bonus amount based on the provided {@code Stat} object.
	 * @param stat The {@code Stat} to retrieve the value from.
	 * @return The calculated double value of the statistic.
	 */
	public double getAddValue(Stat stat)
	{
		return getAddValue(stat, 0d);
	}
	
	/**
	 * Retrieves the additional value for a specific {@code Stat}.<br>
	 * If no value is found, it returns the provided default.
	 * @param stat The {@code Stat} type to look up.
	 * @param defaultValue The value to return if the {@code Stat} is not present.
	 * @return The additional value for the {@code Stat} or the {@code defaultValue}.
	 */
	public double getAddValue(Stat stat, double defaultValue)
	{
		final Double val = _statsAdd.get(stat);
		return val != null ? val.doubleValue() : defaultValue;
	}
	
	/**
	 * Calculates the multiplier for a specific statistic.<br>
	 * This method retrieves the value of the {@code stat} modified by any active effects.
	 * @param stat The {@code Stat} object to calculate the multiplier for.
	 * @return The resulting multiplier as a {@code double}.
	 */
	public double getMul(Stat stat)
	{
		return getMul(stat, 1d);
	}
	
	/**
	 * Retrieves the multiplier for a specific {@code Stat}.<br>
	 * If no multiplier is found, it returns the provided default value.
	 * @param stat The {@code Stat} type to look up.
	 * @param defaultValue The value to return if the stat is not mapped.
	 * @return The multiplier as a {@code double}.
	 */
	public double getMul(Stat stat, double defaultValue)
	{
		_lock.readLock().lock();
		try
		{
			final Double val = _statsMul.get(stat);
			return val != null ? val.doubleValue() : defaultValue;
		}
		finally
		{
			_lock.readLock().unlock();
		}
	}
	
	/**
	 * Retrieves the multiplier value for a specific {@code Stat}.<br>
	 * This method calculates the final multiplier based on the provided stat.
	 * @param stat The {@code Stat} object to evaluate.
	 * @return The calculated multiplier as a {@code double}.
	 */
	public double getMulValue(Stat stat)
	{
		return getMulValue(stat, 1d);
	}
	
	/**
	 * Retrieves the multiplier value for a specific {@code Stat}.<br>
	 * If no multiplier is found, it returns the provided default value.
	 * @param stat The {@code Stat} type to look up.
	 * @param defaultValue The value to return if the multiplier is missing.
	 * @return The multiplier as a {@code double}.
	 */
	public double getMulValue(Stat stat, double defaultValue)
	{
		final Double val = _statsMul.get(stat);
		return val != null ? val.doubleValue() : defaultValue;
	}
	
	/**
	 * Calculates the final value for a specific {@code Stat}.<br>
	 * It first checks if there is a fixed value assigned to the stat.<br>
	 * If no fixed value exists, it uses the stat's own calculation logic.
	 * @param stat The {@code Stat} type to calculate.
	 * @param baseValue The initial value used for calculations.
	 * @return The final calculated double value.
	 */
	public double getValue(Stat stat, double baseValue)
	{
		final Double val = _fixedValue.get(stat);
		return val != null ? val.doubleValue() : stat.finalize(_creature, OptionalDouble.of(baseValue));
	}
	
	/**
	 * Retrieves the calculated value for a specific {@code Stat}.<br>
	 * It first checks if a fixed value exists in the internal cache.<br>
	 * If no fixed value is found, it calculates the value using the stat's finalization logic.
	 * @param stat The {@code Stat} to retrieve the value for.
	 * @return The calculated double value of the requested {@code Stat}.
	 */
	public double getValue(Stat stat)
	{
		final Double val = _fixedValue.get(stat);
		return val != null ? val.doubleValue() : stat.finalize(_creature, OptionalDouble.empty());
	}
	
	/**
	 * Resets all statistics to their default values.<br>
	 * This method clears the current additions and multipliers.<br>
	 * It then populates them with the base reset values defined in {@code Stat}.
	 */
	protected void resetStats()
	{
		_statsAdd.clear();
		_statsMul.clear();
		
		// Initialize default values.
		for (Stat stat : Stat.values())
		{
			final Double resetAddValue = stat.getResetAddValue();
			if (resetAddValue != 0)
			{
				_statsAdd.put(stat, resetAddValue);
			}
			
			final Double resetMulValue = stat.getResetMulValue();
			if (resetMulValue != 0)
			{
				_statsMul.put(stat, resetMulValue);
			}
		}
	}
	
	/**
	 * This method schedules a task to update the creature's statistics.<br>
	 * It processes all active effects and recalculates modifiers.<br>
	 * If {@code broadcast} is {@code true}, it notifies other clients of the changes.
	 * @param broadcast Determines if the updated stats should be sent to other players.
	 */
	public void recalculateStats(boolean broadcast)
	{
		if (broadcast)
		{
			synchronized (_broadcast)
			{
				_broadcast.compareAndSet(false, true);
			}
		}
		
		synchronized (this)
		{
			if (_recalculateStatsTask != null)
			{
				return;
			}
			
			_recalculateStatsTask = ThreadPool.schedule(() ->
			{
				synchronized (_broadcast)
				{
					// Cleared before the pump, so a change made while it runs schedules another one.
					synchronized (this)
					{
						_recalculateStatsTask = null;
					}
					
					pumpStats();
				}
			}, 50);
		}
	}
	
	/**
	 * Runs a stat recalculation that is still waiting on its task, for callers that read the final values right away.
	 */
	public void runPendingRecalculation()
	{
		// The same lock the pump holds, so one that already runs ends first.
		synchronized (_broadcast)
		{
			synchronized (this)
			{
				if (_recalculateStatsTask == null)
				{
					return;
				}
				
				_recalculateStatsTask.cancel(false);
				_recalculateStatsTask = null;
			}
			
			pumpStats();
		}
	}
	
	/**
	 * Wipes the stats and pumps every passive, option and active effect back into them, then hands the final values to {@code onRecalculateStats}.
	 */
	private void pumpStats()
	{
		synchronized (_broadcast)
		{
			final boolean broadcastChanges = _broadcast.get();
			_broadcast.compareAndSet(true, false);
			
			_lock.writeLock().lock();
			
			// Copy old data before wiping it out.
			final Map<Stat, Double> adds = !broadcastChanges ? Collections.emptyMap() : new EnumMap<>(_statsAdd);
			final Map<Stat, Double> muls = !broadcastChanges ? Collections.emptyMap() : new EnumMap<>(_statsMul);
			
			try
			{
				// Wipe all the data.
				resetStats();
				
				// Call pump to each effect.
				for (BuffInfo info : _creature.getEffectList().getPassives())
				{
					if (info.isInUse() && info.getSkill().checkConditions(SkillConditionScope.PASSIVE, _creature, _creature.getTarget()))
					{
						// A passive that ends meanwhile is pumped before its effects exit or not at all.
						synchronized (info)
						{
							if (!info.isInUse())
							{
								continue;
							}
							
							for (AbstractEffect effect : info.getEffects())
							{
								if (effect.canStart(info.getEffector(), info.getEffected(), info.getSkill()) && effect.canPump(info.getEffector(), info.getEffected(), info.getSkill()))
								{
									effect.pump(info.getEffected(), info.getSkill());
								}
							}
						}
					}
				}
				
				for (BuffInfo info : _creature.getEffectList().getOptions())
				{
					if (info.isInUse())
					{
						for (AbstractEffect effect : info.getEffects())
						{
							if (effect.canStart(info.getEffector(), info.getEffected(), info.getSkill()) && effect.canPump(info.getEffector(), info.getEffected(), info.getSkill()))
							{
								effect.pump(info.getEffected(), info.getSkill());
							}
						}
					}
				}
				
				for (BuffInfo info : _creature.getEffectList().getEffects())
				{
					if (info.isInUse())
					{
						for (AbstractEffect effect : info.getEffects())
						{
							if (effect.canStart(info.getEffector(), info.getEffected(), info.getSkill()) && effect.canPump(info.getEffector(), info.getEffected(), info.getSkill()))
							{
								effect.pump(info.getEffected(), info.getSkill());
							}
						}
					}
				}
			}
			finally
			{
				_lock.writeLock().unlock();
			}
			
			// Notify recalculation to child classes.
			onRecalculateStats(broadcastChanges);
			
			if (broadcastChanges)
			{
				// Calculate the difference between old and new stats.
				final Set<Stat> changed = EnumSet.noneOf(Stat.class);
				Double statAddResetValue;
				Double statMulResetValue;
				Double statAddValue;
				Double statMulValue;
				Double addsValue;
				Double mulsValue;
				for (Stat stat : Stat.values())
				{
					statAddResetValue = stat.getResetAddValue();
					statMulResetValue = stat.getResetMulValue();
					addsValue = adds.getOrDefault(stat, statAddResetValue);
					mulsValue = muls.getOrDefault(stat, statMulResetValue);
					statAddValue = _statsAdd.getOrDefault(stat, statAddResetValue);
					statMulValue = _statsMul.getOrDefault(stat, statMulResetValue);
					if (addsValue.equals(statAddResetValue) || mulsValue.equals(statMulResetValue) || !addsValue.equals(statAddValue) || !mulsValue.equals(statMulValue))
					{
						changed.add(stat);
					}
				}
				
				_creature.broadcastModifiedStats(changed);
			}
		}
	}
	
	/**
	 * Recalculates the creature statistics.<br>
	 * This method ensures that current CP, HP and MP do not exceed their maximum values.
	 * @param broadcast Whether to send a network packet to notify other clients of the change.
	 */
	protected void onRecalculateStats(boolean broadcast)
	{
		// Check if Max HP/MP/CP is lower than current due to new stats.
		final int maxCp = getMaxCp();
		if (_creature.getCurrentCp() > maxCp)
		{
			_creature.setCurrentCp(maxCp);
		}
		
		final int maxHp = getMaxHp();
		if (_creature.getCurrentHp() > maxHp)
		{
			_creature.setCurrentHp(maxHp);
		}
		
		final int maxMp = getMaxMp();
		if (_creature.getCurrentMp() > maxMp)
		{
			_creature.setCurrentMp(maxMp);
		}
	}
	
	/**
	 * Retrieves the specific value for a move type associated with a given stat.<br>
	 * This method checks if a mapping exists for the provided {@code Stat}.<br>
	 * It returns the corresponding double value or 0d if no value is found.
	 * @param stat The {@code Stat} to check for values.
	 * @param type The {@code MoveType} to retrieve the value for.
	 * @return The numeric value of the move type, or 0d if it does not exist.
	 */
	public double getMoveTypeValue(Stat stat, MoveType type)
	{
		final Map<MoveType, Double> map = _moveTypeStats.get(stat);
		if (map != null)
		{
			final Double val = map.get(type);
			if (val != null)
			{
				return val.doubleValue();
			}
		}
		
		return 0d;
	}
	
	/**
	 * Adds a specific value to a {@code MoveType} for a given {@code Stat}.<br>
	 * This method updates the existing total if the type already exists.<br>
	 * It uses addition to merge the new {@code value} into the current amount.
	 * @param stat The {@code Stat} object to modify.
	 * @param type The {@code MoveType} category for the modification.
	 * @param value The numeric amount to add to the stat.
	 */
	public void mergeMoveTypeValue(Stat stat, MoveType type, double value)
	{
		_moveTypeStats.computeIfAbsent(stat, _ -> new ConcurrentHashMap<>()).merge(type, value, MathUtil::add);
	}
	
	/**
	 * Retrieves the value of a specific {@code Stat} based on a {@code Position}.<br>
	 * This method checks if there is a custom multiplier for the given position.<br>
	 * If no specific value is found, it returns {@code 1d}.
	 * @param stat The {@code Stat} type to look up.
	 * @param position The {@code Position} used to determine the modifier.
	 * @return The double value associated with the position or {@code 1d} if none exists.
	 */
	public double getPositionTypeValue(Stat stat, Position position)
	{
		final Map<Position, Double> map = _positionStats.get(stat);
		if (map != null)
		{
			final Double value = map.get(position);
			if (value != null)
			{
				return value.doubleValue();
			}
		}
		
		return 1d;
	}
	
	/**
	 * Merges a value into the specific position for a given stat.<br>
	 * This method updates the internal map of stats associated with positions.
	 * @param stat The {@code Stat} object to modify.
	 * @param position The {@code Position} category for the modification.
	 * @param value The numeric amount to merge into the stat.
	 * @param func The function used to combine the existing value with the new one.
	 */
	public void mergePositionTypeValue(Stat stat, Position position, double value, BiFunction<? super Double, ? super Double, ? extends Double> func)
	{
		_positionStats.computeIfAbsent(stat, _ -> new ConcurrentHashMap<>()).merge(position, value, func);
	}
	
	/**
	 * Retrieves the evasion value for a specific magic type.<br>
	 * This method checks if any evasion values exist for the provided {@code magicType}.<br>
	 * It returns the most recent value from the stack or {@code 0d} if none are found.
	 * @param magicType The type of magic to check for evasion.
	 * @return The last recorded skill evasion value as a {@code double}.
	 */
	public double getSkillEvasionTypeValue(int magicType)
	{
		final Deque<Double> skillEvasions = _skillEvasionStat.get(magicType);
		if ((skillEvasions != null) && !skillEvasions.isEmpty())
		{
			return skillEvasions.peekLast().doubleValue();
		}
		
		return 0d;
	}
	
	/**
	 * Adds a specific evasion value for a given magic type.<br>
	 * This method stores the value in a list associated with the {@code magicType}.
	 * @param magicType The type of magic to apply the evasion to.
	 * @param value The numerical amount of evasion to add.
	 */
	public void addSkillEvasionTypeValue(int magicType, double value)
	{
		_skillEvasionStat.computeIfAbsent(magicType, _ -> new ArrayDeque<>()).add(value);
	}
	
	/**
	 * Removes a specific value from the skill evasion stats for a given magic type.<br>
	 * This method updates the internal collection of values associated with {@code magicType}.<br>
	 * If no values remain after removal, the entry is removed from the map.
	 * @param magicType The type of magic to modify.
	 * @param value The specific numerical value to remove from the list.
	 */
	public void removeSkillEvasionTypeValue(int magicType, double value)
	{
		_skillEvasionStat.computeIfPresent(magicType, (_, v) ->
		{
			v.remove(value);
			return !v.isEmpty() ? v : null;
		});
	}
	
	/**
	 * Adds a fixed value to a specific {@code Stat}.<br>
	 * This method updates the internal mapping of stats to their values.
	 * @param stat The {@code Stat} type to modify.
	 * @param value The numeric {@code Double} value to assign.
	 * @return {@code true} if the value was successfully added, or {@code false} if it already existed.
	 */
	public boolean addFixedValue(Stat stat, Double value)
	{
		return _fixedValue.put(stat, value) == null;
	}
	
	/**
	 * Removes a specific {@code Stat} from the fixed values collection.<br>
	 * Returns {@code true} if the value was successfully removed.<br>
	 * Returns {@code false} if the value was not found or already removed.
	 * @param stat The {@code Stat} object to be removed.
	 * @return {@code true} if the removal was successful, otherwise {@code false}.
	 */
	public boolean removeFixedValue(Stat stat)
	{
		return _fixedValue.remove(stat) != null;
	}
}
