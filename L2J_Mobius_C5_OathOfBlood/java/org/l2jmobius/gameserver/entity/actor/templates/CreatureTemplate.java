/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.entity.actor.templates;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.MoveType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class serves as a data template for creatures in the game.<br>
 * It defines the base attributes and properties used to initialize {@code Creature} instances.
 * @author Zoey76
 */
public class CreatureTemplate extends ListenersContainer
{
	// BaseStats
	private int _baseSTR;
	private int _baseCON;
	private int _baseDEX;
	private int _baseINT;
	private int _baseWIT;
	private int _baseMEN;
	protected float _baseHpMax;
	private float _baseCpMax;
	protected float _baseMpMax;
	private float _baseHpReg;
	private float _baseMpReg;
	protected int _basePAtk;
	protected int _baseMAtk;
	protected int _basePDef;
	protected int _baseMDef;
	private double _basePAtkSpd;
	private int _baseMAtkSpd;
	private int _baseAttackRange;
	private int _randomDamage;
	private WeaponType _baseAttackType;
	private int _baseShldDef;
	private int _baseShldRate;
	private int _baseCritRate;
	private int _baseMCritRate;
	private double _baseAccuracy;
	private double _baseEvasion;
	
	// SpecialStats
	private int _baseBreath;
	private int _baseFire;
	private int _baseWind;
	private int _baseWater;
	private int _baseEarth;
	private int _baseHoly;
	private int _baseDark;
	private double _baseFireRes;
	private double _baseWindRes;
	private double _baseWaterRes;
	private double _baseEarthRes;
	private double _baseHolyRes;
	private double _baseDarkRes;
	private double _baseElementRes;
	/** For client info use {@link #_fCollisionRadius} */
	private int _collisionRadius;
	/** For client info use {@link #_fCollisionHeight} */
	private int _collisionHeight;
	
	private float _fCollisionRadius;
	private float _fCollisionHeight;
	
	private final double[] _moveType = new double[MoveType.values().length];
	/** The creature's race. */
	private Race _race;
	
	/**
	 * Creates a new {@code CreatureTemplate} using the provided statistics.<br>
	 * This constructor initializes the template by applying all values from the {@code StatSet}.
	 * @param set The {@code StatSet} containing the base stats for this creature.
	 */
	public CreatureTemplate(StatSet set)
	{
		set(set);
	}
	
	/**
	 * Populates the base statistics of this template from a {@code StatSet}.<br>
	 * This method maps values like strength, defense, and speeds to internal variables.<br>
	 * It also initializes collision geometry and attack types.
	 * @param set The {@code StatSet} containing the data to apply.
	 */
	public void set(StatSet set)
	{
		// Base stats
		_baseSTR = set.getInt("baseSTR", 0);
		_baseCON = set.getInt("baseCON", 0);
		_baseDEX = set.getInt("baseDEX", 0);
		_baseINT = set.getInt("baseINT", 0);
		_baseWIT = set.getInt("baseWIT", 0);
		_baseMEN = set.getInt("baseMEN", 0);
		_baseHpMax = set.getFloat("baseHpMax", 0);
		_baseCpMax = set.getFloat("baseCpMax", 0);
		_baseMpMax = set.getFloat("baseMpMax", 0);
		_baseHpReg = set.getFloat("baseHpReg", 0);
		_baseMpReg = set.getFloat("baseMpReg", 0);
		_basePAtk = set.getInt("basePAtk", 0);
		_baseMAtk = set.getInt("baseMAtk", 0);
		_basePDef = set.getInt("basePDef", 0);
		_baseMDef = set.getInt("baseMDef", 0);
		_basePAtkSpd = set.getDouble("basePAtkSpd", 300);
		_baseMAtkSpd = set.getInt("baseMAtkSpd", 333);
		_baseShldDef = set.getInt("baseShldDef", 0);
		_baseAttackRange = set.getInt("baseAtkRange", 40);
		_randomDamage = set.getInt("baseRndDam", 0);
		_baseAttackType = set.getEnum("baseAtkType", WeaponType.class, WeaponType.FIST);
		_baseShldRate = set.getInt("baseShldRate", 0);
		_baseCritRate = set.getInt("baseCritRate", 4);
		_baseMCritRate = set.getInt("baseMCritRate", 5);
		_baseAccuracy = set.getDouble("accuracy", 0);
		_baseEvasion = set.getDouble("evasion", 0);
		
		// SpecialStats
		_baseBreath = set.getInt("baseBreath", 100);
		_baseFire = set.getInt("baseFire", 0);
		_baseWind = set.getInt("baseWind", 0);
		_baseWater = set.getInt("baseWater", 0);
		_baseEarth = set.getInt("baseEarth", 0);
		_baseHoly = set.getInt("baseHoly", 0);
		_baseDark = set.getInt("baseDark", 0);
		_baseFireRes = set.getInt("baseFireRes", 0);
		_baseWindRes = set.getInt("baseWindRes", 0);
		_baseWaterRes = set.getInt("baseWaterRes", 0);
		_baseEarthRes = set.getInt("baseEarthRes", 0);
		_baseHolyRes = set.getInt("baseHolyRes", 0);
		_baseDarkRes = set.getInt("baseDarkRes", 0);
		_baseElementRes = set.getInt("baseElementRes", 0);
		
		// Geometry
		_fCollisionHeight = set.getFloat("collisionHeight", 0);
		_fCollisionRadius = set.getFloat("collisionRadius", 0);
		_collisionRadius = (int) _fCollisionRadius;
		_collisionHeight = (int) _fCollisionHeight;
		
		// speed.
		Arrays.fill(_moveType, 1);
		setBaseMoveSpeed(MoveType.RUN, set.getDouble("baseRunSpd", 120));
		setBaseMoveSpeed(MoveType.WALK, set.getDouble("baseWalkSpd", 50));
		setBaseMoveSpeed(MoveType.FAST_SWIM, set.getDouble("baseSwimRunSpd", getBaseMoveSpeed(MoveType.RUN)));
		setBaseMoveSpeed(MoveType.SLOW_SWIM, set.getDouble("baseSwimWalkSpd", getBaseMoveSpeed(MoveType.WALK)));
		setBaseMoveSpeed(MoveType.FAST_FLY, set.getDouble("baseFlyRunSpd", getBaseMoveSpeed(MoveType.RUN)));
		setBaseMoveSpeed(MoveType.SLOW_FLY, set.getDouble("baseFlyWalkSpd", getBaseMoveSpeed(MoveType.WALK)));
	}
	
	/**
	 * Retrieves the base maximum health of the creature.<br>
	 * This value is fetched from the {@code Stat.MAX_HP} entry in the internal stats map.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The base maximum health as a {@code float}.
	 */
	public float getBaseHpMax()
	{
		return _baseHpMax;
	}
	
	/**
	 * Retrieves the base fire power of the creature.<br>
	 * This value is fetched from the {@code _baseValues} map using the {@code Stat.FIRE_POWER} key.<br>
	 * If no value exists, it returns {@code 0}.
	 * @return The integer value of the base fire power.
	 */
	public int getBaseFire()
	{
		return _baseFire;
	}
	
	/**
	 * Retrieves the base wind power of the creature.<br>
	 * This value is taken from the {@code Stat.WIND_POWER} entry in the internal stats map.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The integer value of the base wind power.
	 */
	public int getBaseWind()
	{
		return _baseWind;
	}
	
	/**
	 * Retrieves the base water power of the creature.<br>
	 * This value is taken from the {@code Stat.WATER_POWER} entry in the internal stats map.<br>
	 * If no value exists, it returns 0.
	 * @return The integer value of the base water power.
	 */
	public int getBaseWater()
	{
		return _baseWater;
	}
	
	/**
	 * Retrieves the base Earth power value for this creature.<br>
	 * It looks up the {@code Stat.EARTH_POWER} in the internal stats map.<br>
	 * If no value is found, it returns 0.
	 * @return The integer value of the base Earth power.
	 */
	public int getBaseEarth()
	{
		return _baseEarth;
	}
	
	/**
	 * Retrieves the base holy power value for this creature.<br>
	 * It looks up the {@code Stat.HOLY_POWER} in the internal stats map.<br>
	 * If no value is found, it returns 0.
	 * @return The integer value of the base holy power.
	 */
	public int getBaseHoly()
	{
		return _baseHoly;
	}
	
	/**
	 * Retrieves the base dark power value for this creature.<br>
	 * It looks up the {@code Stat.DARK_POWER} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base dark power.
	 */
	public int getBaseDark()
	{
		return _baseDark;
	}
	
	/**
	 * Retrieves the base fire resistance value.<br>
	 * This value is stored in the {@code _baseValues} map.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The base fire resistance as a {@code double}.
	 */
	public double getBaseFireRes()
	{
		return _baseFireRes;
	}
	
	/**
	 * Retrieves the base wind resistance value for this creature.<br>
	 * It looks up the {@code Stat.WIND_RES} in the internal stats map.<br>
	 * Returns 0 if no value is found.
	 * @return The base wind resistance as a {@code double}.
	 */
	public double getBaseWindRes()
	{
		return _baseWindRes;
	}
	
	/**
	 * Retrieves the base water resistance value for this creature.<br>
	 * It looks up the {@code Stat.WATER_RES} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The base water resistance as a {@code double}.
	 */
	public double getBaseWaterRes()
	{
		return _baseWaterRes;
	}
	
	/**
	 * Retrieves the base earth resistance value for this creature.<br>
	 * It looks up the {@code Stat.EARTH_RES} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The base earth resistance as a {@code double}.
	 */
	public double getBaseEarthRes()
	{
		return _baseEarthRes;
	}
	
	/**
	 * Retrieves the base holy resistance value.<br>
	 * This value is fetched from the {@code Stat} map.<br>
	 * It returns {@code 0} if no value is found.
	 * @return The base holy resistance as a {@code double}.
	 */
	public double getBaseHolyRes()
	{
		return _baseHolyRes;
	}
	
	/**
	 * Retrieves the base dark resistance value for this creature.<br>
	 * It looks up the {@code DARK_RES} stat in the internal map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The base dark resistance as a {@code double}.
	 */
	public double getBaseDarkRes()
	{
		return _baseDarkRes;
	}
	
	/**
	 * Retrieves the base element resistance value.<br>
	 * This method looks up the {@code Stat.BASE_ATTRIBUTE_RES} from the internal map.<br>
	 * It returns a default value of {@code 0} if no value is found.
	 * @return The base element resistance as a {@code double}.
	 */
	public double getBaseElementRes()
	{
		return _baseElementRes;
	}
	
	/**
	 * Retrieves the base Strength value for this creature.<br>
	 * It looks up the {@code Stat.STAT_STR} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base Strength stat.
	 */
	public int getBaseSTR()
	{
		return _baseSTR;
	}
	
	/**
	 * Retrieves the base Constitution value for this creature.<br>
	 * This value is stored in the {@code _baseValues} map.<br>
	 * It returns 0 if no value is found.
	 * @return The integer value of the base Constitution stat.
	 */
	public int getBaseCON()
	{
		return _baseCON;
	}
	
	/**
	 * Retrieves the base Dexterity value for this creature.<br>
	 * It looks up the {@code Stat.STAT_DEX} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base Dexterity stat.
	 */
	public int getBaseDEX()
	{
		return _baseDEX;
	}
	
	/**
	 * Retrieves the base intelligence value for this creature.<br>
	 * It looks up the {@code Stat.STAT_INT} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base intelligence stat.
	 */
	public int getBaseINT()
	{
		return _baseINT;
	}
	
	/**
	 * Retrieves the base Wisdom value for this creature.<br>
	 * It looks up the {@code Stat.STAT_WIT} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base Wisdom stat.
	 */
	public int getBaseWIT()
	{
		return _baseWIT;
	}
	
	/**
	 * Retrieves the base Menas (MEN) stat for this creature.<br>
	 * It looks up the value in the {@code _baseValues} map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base MEN stat.
	 */
	public int getBaseMEN()
	{
		return _baseMEN;
	}
	
	/**
	 * Retrieves the base maximum CP for this creature.<br>
	 * This value is fetched from the {@code Stat.MAX_CP} entry in the internal stats map.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The base maximum CP as a {@code float}.
	 */
	public float getBaseCpMax()
	{
		return _baseCpMax;
	}
	
	/**
	 * Retrieves the base maximum mana for this creature.<br>
	 * It looks up the {@code Stat.MAX_MP} value from the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The base maximum mana as a {@code float}.
	 */
	public float getBaseMpMax()
	{
		return _baseMpMax;
	}
	
	/**
	 * Retrieves the base health regeneration rate.<br>
	 * This value is fetched from the {@code Stat.REGENERATE_HP_RATE} entry.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The base health regeneration rate as a {@code float}.
	 */
	public float getBaseHpReg()
	{
		return _baseHpReg;
	}
	
	/**
	 * Retrieves the base Mana Point regeneration rate.<br>
	 * This value is fetched from the {@code Stat.REGENERATE_MP_RATE} entry.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The base MP regeneration rate as a {@code float}.
	 */
	public float getBaseMpReg()
	{
		return _baseMpReg;
	}
	
	/**
	 * Retrieves the base physical attack value.<br>
	 * This method looks up the {@code Stat.PHYSICAL_ATTACK} in the internal stats map.<br>
	 * It returns 0 if no value is found.
	 * @return The integer value of the base physical attack.
	 */
	public int getBasePAtk()
	{
		return _basePAtk;
	}
	
	/**
	 * Retrieves the base magic attack value for this creature.<br>
	 * It looks up the {@code Stat.MAGIC_ATTACK} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base magic attack.
	 */
	public int getBaseMAtk()
	{
		return _baseMAtk;
	}
	
	/**
	 * Retrieves the base physical defense value for this creature.<br>
	 * It looks up the {@code Stat.PHYSICAL_DEFENCE} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base physical defense.
	 */
	public int getBasePDef()
	{
		return _basePDef;
	}
	
	/**
	 * Retrieves the base magical defense value for this creature.<br>
	 * It looks up the {@code Stat.MAGICAL_DEFENCE} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base magical defense.
	 */
	public int getBaseMDef()
	{
		return _baseMDef;
	}
	
	/**
	 * Retrieves the base physical attack speed of the creature.<br>
	 * This value is pulled from the {@code Stat.PHYSICAL_ATTACK_SPEED} entry in the internal stats map.<br>
	 * It returns 0 if no value is defined for this stat.
	 * @return The base physical attack speed.
	 */
	public double getBasePAtkSpd()
	{
		return _basePAtkSpd;
	}
	
	/**
	 * Retrieves the base magic attack speed of the creature.<br>
	 * This value is fetched from the {@code Stat.MAGIC_ATTACK_SPEED} entry.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The integer value of the base magic attack speed.
	 */
	public int getBaseMAtkSpd()
	{
		return _baseMAtkSpd;
	}
	
	/**
	 * Retrieves the random damage value for this creature.<br>
	 * This value is stored in the {@code _randomDamage} field.
	 * @return The integer value of the random damage.
	 */
	public int getRandomDamage()
	{
		return _randomDamage;
	}
	
	/**
	 * Retrieves the base shield defense value.<br>
	 * This method returns the {@code _baseShldDef} field from the template.
	 * @return The integer value of the base shield defense.
	 */
	public int getBaseShldDef()
	{
		return _baseShldDef;
	}
	
	/**
	 * Retrieves the base shield defense rate.<br>
	 * This value is stored in the {@code _baseValues} map.<br>
	 * It returns {@code 0} if no value is found.
	 * @return The integer value of the base shield defense rate.
	 */
	public int getBaseShldRate()
	{
		return _baseShldRate;
	}
	
	/**
	 * Retrieves the base critical rate for this creature.<br>
	 * This value is fetched from the {@code _baseValues} map.<br>
	 * It returns {@code 0} if no value is defined.
	 * @return The integer value of the base critical rate.
	 */
	public int getBaseCritRate()
	{
		return _baseCritRate;
	}
	
	/**
	 * Retrieves the base magic critical rate for this creature.<br>
	 * It looks up the {@code MAGIC_CRITICAL_RATE} value from the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base magic critical rate.
	 */
	public int getBaseMCritRate()
	{
		return _baseMCritRate;
	}
	
	/**
	 * Sets the base movement speed for a specific {@code MoveType}.<br>
	 * This updates the internal map of move speeds.
	 * @param type The {@code MoveType} to modify.
	 * @param value The new double value for the speed.
	 */
	public void setBaseMoveSpeed(MoveType type, double value)
	{
		_moveType[type.ordinal()] = value;
	}
	
	/**
	 * Retrieves the base move speed for a specific movement type.<br>
	 * This value is pulled from the internal {@code _moveType} array.
	 * @param mt The {@code MoveType} to check.
	 * @return The base speed as a {@code double}.
	 */
	public double getBaseMoveSpeed(MoveType mt)
	{
		return _moveType[mt.ordinal()];
	}
	
	/**
	 * Retrieves the template base value for a specific {@code Stat}.<br>
	 * Stats without a template field return the provided default value.
	 * @param stat The {@code Stat} to look up.
	 * @param defaultValue The value returned when the stat has no template field.
	 * @return The template base value as a {@code double}.
	 */
	public double getBaseValue(Stat stat, double defaultValue)
	{
		switch (stat)
		{
			case STAT_STR:
			{
				return _baseSTR;
			}
			case STAT_CON:
			{
				return _baseCON;
			}
			case STAT_DEX:
			{
				return _baseDEX;
			}
			case STAT_INT:
			{
				return _baseINT;
			}
			case STAT_WIT:
			{
				return _baseWIT;
			}
			case STAT_MEN:
			{
				return _baseMEN;
			}
			case MAX_HP:
			{
				return _baseHpMax;
			}
			case MAX_MP:
			{
				return _baseMpMax;
			}
			case MAX_CP:
			{
				return _baseCpMax;
			}
			case POWER_ATTACK:
			{
				return _basePAtk;
			}
			case MAGIC_ATTACK:
			{
				return _baseMAtk;
			}
			case POWER_DEFENCE:
			{
				return _basePDef;
			}
			case MAGIC_DEFENCE:
			{
				return _baseMDef;
			}
			case POWER_ATTACK_SPEED:
			{
				return _basePAtkSpd;
			}
			case MAGIC_ATTACK_SPEED:
			{
				return _baseMAtkSpd;
			}
			case CRITICAL_RATE:
			{
				return _baseCritRate;
			}
			case MCRITICAL_RATE:
			{
				return _baseMCritRate;
			}
			case ACCURACY_COMBAT:
			{
				return _baseAccuracy;
			}
			case EVASION_RATE:
			{
				return _baseEvasion;
			}
			case SHIELD_DEFENCE:
			{
				return _baseShldDef;
			}
			case SHIELD_RATE:
			{
				return _baseShldRate;
			}
			case POWER_ATTACK_RANGE:
			{
				return _baseAttackRange;
			}
			case RANDOM_DAMAGE:
			{
				return _randomDamage;
			}
			case BREATH:
			{
				return _baseBreath;
			}
			case FIRE_POWER:
			{
				return _baseFire;
			}
			case WATER_POWER:
			{
				return _baseWater;
			}
			case WIND_POWER:
			{
				return _baseWind;
			}
			case EARTH_POWER:
			{
				return _baseEarth;
			}
			case HOLY_POWER:
			{
				return _baseHoly;
			}
			case DARK_POWER:
			{
				return _baseDark;
			}
			case FIRE_RES:
			{
				return _baseFireRes;
			}
			case WATER_RES:
			{
				return _baseWaterRes;
			}
			case WIND_RES:
			{
				return _baseWindRes;
			}
			case EARTH_RES:
			{
				return _baseEarthRes;
			}
			case HOLY_RES:
			{
				return _baseHolyRes;
			}
			case DARK_RES:
			{
				return _baseDarkRes;
			}
			default:
			{
				return defaultValue;
			}
		}
	}
	
	/**
	 * Retrieves the base breath value for this creature.<br>
	 * It looks up the {@code Stat.BREATH} in the internal stats map.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer value of the base breath stat.
	 */
	public int getBaseBreath()
	{
		return _baseBreath;
	}
	
	/**
	 * Returns the collision radius of the creature.<br>
	 * This value is used to determine the physical size for collisions.
	 * @return The integer value of {@code _collisionRadius}.
	 */
	public int getCollisionRadius()
	{
		return _collisionRadius;
	}
	
	/**
	 * Retrieves the collision height of the creature.<br>
	 * This value is used for physical interactions in the game world.
	 * @return The {@code int} value representing the collision height.
	 */
	public int getCollisionHeight()
	{
		return _collisionHeight;
	}
	
	/**
	 * Returns the collision radius of the creature.<br>
	 * This value is used for client-side information.
	 * @return The {@code float} value of the collision radius.
	 */
	public float getFCollisionRadius()
	{
		return _fCollisionRadius;
	}
	
	/**
	 * Returns the collision height of the creature.<br>
	 * This value is used for physical interactions in the game world.
	 * @return The {@code float} value representing the collision height.
	 */
	public float getFCollisionHeight()
	{
		return _fCollisionHeight;
	}
	
	/**
	 * Sets the base fire element value for this creature.<br>
	 * This value determines the primary fire attribute of the template.
	 * @param baseFire The new fire value to assign.
	 */
	public void setBaseFire(int baseFire)
	{
		_baseFire = baseFire;
	}
	
	/**
	 * Sets the base water element value for this template.<br>
	 * This value determines the creature's inherent affinity with water.
	 * @param baseWater The new base water value to assign.
	 */
	public void setBaseWater(int baseWater)
	{
		_baseWater = baseWater;
	}
	
	/**
	 * Sets the base Earth element value for this creature template.<br>
	 * This value determines the primary earth attribute of the entity.
	 * @param baseEarth The integer value to set as the base Earth stat.
	 */
	public void setBaseEarth(int baseEarth)
	{
		_baseEarth = baseEarth;
	}
	
	/**
	 * Sets the base wind attribute for this creature template.<br>
	 * This value determines the primary wind element strength.
	 * @param baseWind The integer value to set as the base wind stat.
	 */
	public void setBaseWind(int baseWind)
	{
		_baseWind = baseWind;
	}
	
	/**
	 * Sets the base holy attribute for this creature template.<br>
	 * This value determines the primary holy element strength.
	 * @param baseHoly The new value to set for {@code _baseHoly}.
	 */
	public void setBaseHoly(int baseHoly)
	{
		_baseHoly = baseHoly;
	}
	
	/**
	 * Sets the base dark attribute for this creature template.<br>
	 * This value determines the primary dark element strength.
	 * @param baseDark The integer value to set as the base dark stat.
	 */
	public void setBaseDark(int baseDark)
	{
		_baseDark = baseDark;
	}
	
	/**
	 * Sets the base fire resistance for this creature.<br>
	 * This value determines how much fire damage is reduced.
	 * @param baseFireRes The new base fire resistance value.
	 */
	public void setBaseFireRes(double baseFireRes)
	{
		_baseFireRes = baseFireRes;
	}
	
	/**
	 * Sets the base water resistance for this creature.<br>
	 * This value determines how much damage from water elements is reduced.
	 * @param baseWaterRes The new base water resistance value.
	 */
	public void setBaseWaterRes(double baseWaterRes)
	{
		_baseWaterRes = baseWaterRes;
	}
	
	/**
	 * Sets the base resistance for earth element damage.<br>
	 * This value determines how much earth damage is reduced.
	 * @param baseEarthRes The new base earth resistance value.
	 */
	public void setBaseEarthRes(double baseEarthRes)
	{
		_baseEarthRes = baseEarthRes;
	}
	
	/**
	 * Sets the base resistance for wind element damage.<br>
	 * This value determines how much wind damage is reduced.
	 * @param baseWindRes The new base wind resistance value.
	 */
	public void setBaseWindRes(double baseWindRes)
	{
		_baseWindRes = baseWindRes;
	}
	
	/**
	 * Sets the base holy resistance for this creature template.<br>
	 * This value determines how much holy damage is reduced.
	 * @param baseHolyRes The new base holy resistance value.
	 */
	public void setBaseHolyRes(double baseHolyRes)
	{
		_baseHolyRes = baseHolyRes;
	}
	
	/**
	 * Sets the base resistance for dark element damage.<br>
	 * This value determines how much dark damage is reduced.
	 * @param baseDarkRes The new base dark resistance value.
	 */
	public void setBaseDarkRes(double baseDarkRes)
	{
		_baseDarkRes = baseDarkRes;
	}
	
	/**
	 * Sets the base element resistance for this creature.<br>
	 * This value determines how much damage from elements is reduced.
	 * @param baseElementRes The new base element resistance value.
	 */
	public void setBaseElementRes(double baseElementRes)
	{
		_baseElementRes = baseElementRes;
	}
	
	/**
	 * Retrieves the primary attack category for this creature.<br>
	 * This value determines how the creature interacts with different weapon types.
	 * @return the {@code WeaponType} of the base attack.
	 */
	public WeaponType getBaseAttackType()
	{
		return _baseAttackType;
	}
	
	/**
	 * Sets the primary attack category for this creature.<br>
	 * This value determines how the creature interacts with different weapon types.
	 * @param type The {@code WeaponType} to assign as the base attack type.
	 */
	public void setBaseAttackType(WeaponType type)
	{
		_baseAttackType = type;
	}
	
	/**
	 * Retrieves the base attack range for this creature.<br>
	 * This value represents the default distance at which the creature can attack.
	 * @return The integer value of the base attack range.
	 */
	public int getBaseAttackRange()
	{
		return _baseAttackRange;
	}
	
	/**
	 * Sets the base attack range for this creature.<br>
	 * This value determines how far the entity can reach to perform an attack.
	 * @param value The new integer value for the base attack range.
	 */
	public void setBaseAttackRange(int value)
	{
		_baseAttackRange = value;
	}
	
	/**
	 * Retrieves the skills associated with this template.<br>
	 * This method returns an empty map if no skills are defined.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code Skill}.
	 */
	public Map<Integer, Skill> getSkills()
	{
		return Collections.emptyMap();
	}
	
	/**
	 * Retrieves the race of the creature.<br>
	 * This method returns the {@code Race} associated with this template.
	 * @return the {@code Race} of the creature.
	 */
	public Race getRace()
	{
		return _race;
	}
	
	/**
	 * Sets the race of the creature.<br>
	 * This updates the {@code _race} field with a new value.
	 * @param race The {@code Race} to assign to this template.
	 */
	public void setRace(Race race)
	{
		_race = race;
	}
}
