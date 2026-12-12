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
package org.l2jmobius.gameserver.mechanics.stats;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.stat.CreatureStat;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.BaseStatFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MAttackFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MAttackSpeedFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MCritRateFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MDefenseFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MagicSuccResFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MaxCpFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MaxHpFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.MaxMpFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PAccuracyFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PAttackFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PAttackSpeedFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PCriticalRateFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PDefenseFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PEvasionRateFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.PRangeFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.ShieldDefenceFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.ShieldDefenceRateFinalizer;
import org.l2jmobius.gameserver.mechanics.stats.finalizers.SpeedFinalizer;
import org.l2jmobius.gameserver.util.MathUtil;

/**
 * Basic in-game statistics registry identifying attribute and mechanic types.
 * @author mkizub, Mobius
 */
public enum Stat
{
	// HP, MP & CP
	MAX_HP("maxHp", new MaxHpFinalizer()),
	MAX_MP("maxMp", new MaxMpFinalizer()),
	MAX_CP("maxCp", new MaxCpFinalizer()),
	MAX_RECOVERABLE_HP("maxRecoverableHp"), // The maximum HP that is able to be recovered trough heals.
	MAX_RECOVERABLE_MP("maxRecoverableMp"),
	MAX_RECOVERABLE_CP("maxRecoverableCp"),
	REGENERATE_HP_RATE("regHp"),
	REGENERATE_CP_RATE("regCp"),
	REGENERATE_MP_RATE("regMp"),
	MANA_CHARGE("manaCharge"),
	HEAL_EFFECT("healEffect"),
	
	// ATTACK & DEFENCE
	POWER_DEFENCE("pDef", new PDefenseFinalizer()),
	MAGIC_DEFENCE("mDef", new MDefenseFinalizer()),
	POWER_ATTACK("pAtk", new PAttackFinalizer()),
	MAGIC_ATTACK("mAtk", new MAttackFinalizer()),
	PHYSICAL_SKILL_POWER("physicalSkillPower"),
	POWER_ATTACK_SPEED("pAtkSpd", new PAttackSpeedFinalizer()),
	MAGIC_ATTACK_SPEED("mAtkSpd", new MAttackSpeedFinalizer()), // Magic Skill Casting Time Rate
	ATK_REUSE("atkReuse"), // Bows Hits Reuse Rate
	P_REUSE("pReuse"), // Physical Skill Reuse Rate
	MAGIC_REUSE_RATE("mReuse"), // Magic Skill Reuse Rate
	DANCE_REUSE("dReuse"), // Dance Skill Reuse Rate
	SHIELD_DEFENCE("sDef", new ShieldDefenceFinalizer()),
	
	CRITICAL_DAMAGE("critDmg"),
	CRITICAL_DAMAGE_ADD("critDmgAdd"), // this is another type for special critical damage mods - vicious stance, critical power and critical damage SA
	MAGIC_CRIT_DMG("mCritPower"),
	
	// PVP BONUS
	PVP_PHYSICAL_DMG("pvpPhysDmg"),
	PVP_MAGICAL_DMG("pvpMagicalDmg"),
	PVP_PHYS_SKILL_DMG("pvpPhysSkillsDmg"),
	PVP_PHYSICAL_DEF("pvpPhysDef"),
	PVP_MAGICAL_DEF("pvpMagicalDef"),
	PVP_PHYS_SKILL_DEF("pvpPhysSkillsDef"),
	
	// PVE BONUS
	PVE_PHYSICAL_DMG("pvePhysDmg"),
	PVE_PHYS_SKILL_DMG("pvePhysSkillsDmg"),
	PVE_BOW_DMG("pveBowDmg"),
	PVE_BOW_SKILL_DMG("pveBowSkillsDmg"),
	PVE_MAGICAL_DMG("pveMagicalDmg"),
	
	// ATTACK & DEFENCE RATES
	EVASION_RATE("rEvas", new PEvasionRateFinalizer()),
	P_SKILL_EVASION("pSkillEvas"),
	DEFENCE_CRITICAL_RATE("defCritRate"),
	DEFENCE_CRITICAL_RATE_ADD("defCritRateAdd"),
	DEFENCE_CRITICAL_DAMAGE("defCritDamage"),
	DEFENCE_CRITICAL_DAMAGE_ADD("defCritDamageAdd"), // Resistance to critical damage in value (Example: +100 will be 100 more critical damage, NOT 100% more).
	SHIELD_RATE("rShld", new ShieldDefenceRateFinalizer()),
	CRITICAL_RATE("critRate", new PCriticalRateFinalizer()),
	BLOW_RATE("blowRate"),
	MCRITICAL_RATE("mCritRate", new MCritRateFinalizer()),
	EXPSP_RATE("rExp"),
	BONUS_EXP("bonusExp"),
	BONUS_SP("bonusSp"),
	BONUS_DROP_ADENA("bonusDropAdena"),
	BONUS_DROP_AMOUNT("bonusDropAmount"),
	BONUS_DROP_RATE("bonusDropRate"),
	BONUS_SPOIL_RATE("bonusSpoilRate"),
	ATTACK_CANCEL("cancel"),
	
	// ACCURACY & RANGE
	ACCURACY_COMBAT("accCombat", new PAccuracyFinalizer()),
	POWER_ATTACK_RANGE("pAtkRange", new PRangeFinalizer()),
	MAGIC_ATTACK_RANGE("mAtkRange"),
	ATTACK_COUNT_MAX("atkCountMax"),
	
	// Run speed, walk & escape speed are calculated proportionally, magic speed is a buff.
	MOVE_SPEED("runSpd", new SpeedFinalizer()),
	
	// BASIC STATS
	STAT_STR("STR", new BaseStatFinalizer()),
	STAT_CON("CON", new BaseStatFinalizer()),
	STAT_DEX("DEX", new BaseStatFinalizer()),
	STAT_INT("INT", new BaseStatFinalizer()),
	STAT_WIT("WIT", new BaseStatFinalizer()),
	STAT_MEN("MEN", new BaseStatFinalizer()),
	
	// VARIOUS
	BREATH("breath"),
	FALL("fall"),
	
	// VULNERABILITIES
	DAMAGE_ZONE_VULN("damageZoneVuln"),
	MOVEMENT_VULN("movementVuln"),
	CANCEL_VULN("cancelVuln"), // Resistance for cancel type skills
	DEBUFF_VULN("debuffVuln"),
	BUFF_VULN("buffVuln"),
	
	// RESISTANCES
	FIRE_RES("fireRes"),
	WIND_RES("windRes"),
	WATER_RES("waterRes"),
	EARTH_RES("earthRes"),
	HOLY_RES("holyRes"),
	DARK_RES("darkRes"),
	MAGIC_SUCCESS_RES("magicSuccRes", new MagicSuccResFinalizer()),
	
	// BUFF_IMMUNITY("buffImmunity"), // TODO: Implement me
	DEBUFF_IMMUNITY("debuffImmunity"),
	
	// ELEMENT POWER
	FIRE_POWER("firePower"),
	WATER_POWER("waterPower"),
	WIND_POWER("windPower"),
	EARTH_POWER("earthPower"),
	HOLY_POWER("holyPower"),
	DARK_POWER("darkPower"),
	
	// PROFICIENCY
	CANCEL_PROF("cancelProf"),
	
	REFLECT_DAMAGE_PERCENT("reflectDam"),
	REFLECT_SKILL_MAGIC("reflectSkillMagic"),
	REFLECT_SKILL_PHYSIC("reflectSkillPhysic"),
	VENGEANCE_SKILL_MAGIC_DAMAGE("vengeanceMdam"),
	VENGEANCE_SKILL_PHYSICAL_DAMAGE("vengeancePdam"),
	ABSORB_DAMAGE_PERCENT("absorbDam"),
	TRANSFER_DAMAGE_PERCENT("transDam"),
	MANA_SHIELD_PERCENT("manaShield"),
	TRANSFER_DAMAGE_TO_PLAYER("transDamToPlayer"),
	ABSORB_MANA_DAMAGE_PERCENT("absorbDamMana"),
	
	WEIGHT_LIMIT("weightLimit"),
	WEIGHT_PENALTY("weightPenalty"),
	
	// ExSkill
	INV_LIM("inventoryLimit"),
	WH_LIM("whLimit"),
	FREIGHT_LIM("freightLimit"),
	P_SELL_LIM("privateSellLimit"),
	P_BUY_LIM("privateBuyLimit"),
	REC_D_LIM("dwarfRecipeLimit"),
	REC_C_LIM("commonRecipeLimit"),
	
	// C4 Stats
	PHYSICAL_MP_CONSUME_RATE("physicalMpConsumeRate"),
	MAGICAL_MP_CONSUME_RATE("magicalMpConsumeRate"),
	DANCE_MP_CONSUME_RATE("danceMpConsumeRate"),
	BOW_MP_CONSUME_RATE("bowMpConsumeRate"),
	MP_CONSUME("mpConsume"),
	
	// Shield Stats
	SHIELD_DEFENCE_ANGLE("shieldDefAngle"),
	
	// Skill mastery
	SKILL_MASTERY("skillMastery"),
	SKILL_MASTERY_RATE("skillMasteryRate"),
	
	// Vitality
	VITALITY_CONSUME_RATE("vitalityConsumeRate"),
	
	// Souls
	MAX_SOULS("maxSouls"),
	
	REDUCE_EXP_LOST_BY_PVP("reduceExpLostByPvp"),
	REDUCE_EXP_LOST_BY_MOB("reduceExpLostByMob"),
	REDUCE_EXP_LOST_BY_RAID("reduceExpLostByRaid"),
	
	REDUCE_DEATH_PENALTY_BY_PVP("reduceDeathPenaltyByPvp"),
	REDUCE_DEATH_PENALTY_BY_MOB("reduceDeathPenaltyByMob"),
	REDUCE_DEATH_PENALTY_BY_RAID("reduceDeathPenaltyByRaid"),
	
	// Fishing
	FISHING_EXPERTISE("fishingExpertise"),
	
	// Affects the random weapon damage.
	RANDOM_DAMAGE("randomDamage");
	
	public static final int NUM_STATS = values().length;
	
	private final String _value;
	private final IStatFunction _valueFinalizer;
	private final DoubleBinaryOperator _addFunction;
	private final DoubleBinaryOperator _mulFunction;
	private final Double _resetAddValue;
	private final Double _resetMulValue;
	
	/**
	 * Returns the XML name of this stat.
	 * @return the XML name string
	 */
	public String getValue()
	{
		return _value;
	}
	
	/**
	 * Constructs a stat backed by the given XML name using default finalizer and math functions.
	 * @param xmlString XML name identifying this stat
	 */
	Stat(String xmlString)
	{
		this(xmlString, Stat::defaultValue, MathUtil::add, MathUtil::mul, 0, 1);
	}
	
	/**
	 * Constructs a stat with the given XML name and value finalizer using default math functions.
	 * @param xmlString XML name identifying this stat
	 * @param valueFinalizer function that finalizes this stat value
	 */
	Stat(String xmlString, IStatFunction valueFinalizer)
	{
		this(xmlString, valueFinalizer, MathUtil::add, MathUtil::mul, 0, 1);
	}
	
	/**
	 * Constructs a stat with the given XML name, finalizer, add/multiply operators and reset baselines.
	 * @param xmlString XML name identifying this stat
	 * @param valueFinalizer function that finalizes this stat value
	 * @param addFunction operator combining additive modifiers
	 * @param mulFunction operator combining multiplicative modifiers
	 * @param resetAddValue additive baseline applied on reset
	 * @param resetMulValue multiplicative baseline applied on reset
	 */
	Stat(String xmlString, IStatFunction valueFinalizer, DoubleBinaryOperator addFunction, DoubleBinaryOperator mulFunction, double resetAddValue, double resetMulValue)
	{
		_value = xmlString;
		_valueFinalizer = valueFinalizer;
		_addFunction = addFunction;
		_mulFunction = mulFunction;
		_resetAddValue = resetAddValue;
		_resetMulValue = resetMulValue;
	}
	
	private static final Map<String, Stat> BY_XML_NAME = new HashMap<>(values().length);
	static
	{
		for (Stat s : values())
		{
			BY_XML_NAME.put(s.getValue(), s);
		}
	}
	
	/**
	 * Returns the stat registered under the given XML name.
	 * @param name XML name to look up
	 * @return the matching stat
	 * @throws NoSuchElementException if no stat matches the name
	 */
	public static Stat valueOfXml(String name)
	{
		final String internName = name.intern();
		final Stat stat = BY_XML_NAME.get(internName);
		if (stat == null)
		{
			throw new NoSuchElementException("Unknown name '" + internName + "' for enum " + Stat.class.getSimpleName());
		}
		
		return stat;
	}
	
	/**
	 * Finalizes this stat for the given creature, falling back to the default value on error.
	 * @param creature creature to compute the stat for
	 * @param baseValue optional base value
	 * @return the finalized stat value
	 */
	public double finalize(Creature creature, OptionalDouble baseValue)
	{
		try
		{
			return _valueFinalizer.calc(creature, baseValue, this);
		}
		catch (Exception e)
		{
			return defaultValue(creature, baseValue, this);
		}
	}
	
	/**
	 * Applies this stat add operator to combine the given values.
	 * @param oldValue current accumulated value
	 * @param value value to add
	 * @return the combined result
	 */
	public double functionAdd(double oldValue, double value)
	{
		return _addFunction.applyAsDouble(oldValue, value);
	}
	
	/**
	 * Applies this stat multiply operator to combine the given values.
	 * @param oldValue current accumulated value
	 * @param value multiplier to apply
	 * @return the combined result
	 */
	public double functionMul(double oldValue, double value)
	{
		return _mulFunction.applyAsDouble(oldValue, value);
	}
	
	/**
	 * Returns the additive baseline applied on reset.
	 * @return the reset add value
	 */
	public Double getResetAddValue()
	{
		return _resetAddValue;
	}
	
	/**
	 * Returns the multiplicative baseline applied on reset.
	 * @return the reset multiply value
	 */
	public Double getResetMulValue()
	{
		return _resetMulValue;
	}
	
	/**
	 * Computes the default stat value, using the base when present or the creature stat contribution otherwise.
	 * @param creature creature to compute the stat for
	 * @param base optional base value
	 * @param stat stat being computed
	 * @return the default stat value
	 */
	public static double defaultValue(Creature creature, OptionalDouble base, Stat stat)
	{
		if (base.isPresent())
		{
			return defaultValue(creature, stat, base.getAsDouble());
		}
		
		final CreatureStat creatureStat = creature.getStat();
		return creatureStat.getMulValue(stat) * (creatureStat.getAddValue(stat) + creatureStat.getMoveTypeValue(stat, creature.getMoveType()));
	}
	
	/**
	 * Computes the default stat value by applying multiplier, addition and move-type contribution to the base.
	 * @param creature creature to compute the stat for
	 * @param stat stat being computed
	 * @param baseValue base value before modifiers
	 * @return the default stat value
	 */
	public static double defaultValue(Creature creature, Stat stat, double baseValue)
	{
		final CreatureStat creatureStat = creature.getStat();
		return (creatureStat.getMulValue(stat) * baseValue) + creatureStat.getAddValue(stat) + creatureStat.getMoveTypeValue(stat, creature.getMoveType());
	}
}
