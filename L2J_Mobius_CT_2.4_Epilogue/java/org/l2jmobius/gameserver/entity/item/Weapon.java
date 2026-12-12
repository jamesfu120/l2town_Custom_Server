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
package org.l2jmobius.gameserver.entity.item;

import java.util.Collections;
import java.util.List;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.conditions.Condition;
import org.l2jmobius.gameserver.mechanics.conditions.ConditionGameChance;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcSkillSee;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class is dedicated to the management of weapons.<br>
 * It handles all logic and properties specific to weapon items in the game world.
 */
public class Weapon extends ItemTemplate
{
	private WeaponType _type;
	private boolean _isMagicWeapon;
	private int _soulShotCount;
	private int _spiritShotCount;
	private int _mpConsume;
	private int _baseAttackRange;
	private int _baseAttackRadius;
	private int _baseAttackAngle;
	/**
	 * Skill that activates when item is enchanted +4 (for duals).
	 */
	private SkillHolder _enchant4Skill = null;
	private int _changeWeaponId;
	
	// Attached skills for Special Abilities
	private SkillHolder _skillsOnMagic;
	private Condition _skillsOnMagicCondition = null;
	private SkillHolder _skillsOnCrit;
	private Condition _skillsOnCritCondition = null;
	
	private int _reducedSoulshot;
	private int _reducedSoulshotChance;
	
	private int _reducedMpConsume;
	private int _reducedMpConsumeChance;
	
	private boolean _isForceEquip;
	private boolean _isAttackWeapon;
	private boolean _useWeaponSkillsOnly;
	
	/**
	 * Creates a new {@code Weapon} instance using the provided statistics.<br>
	 * This constructor initializes the weapon with its base properties.
	 * @param set The {@code StatSet} containing the initial attributes for this weapon.
	 */
	public Weapon(StatSet set)
	{
		super(set);
	}
	
	/**
	 * Updates the weapon properties using a {@code StatSet}.<br>
	 * This method initializes all internal fields from the provided data.<br>
	 * It handles values for types, magic status, and attack ranges.
	 * @param set The {@code StatSet} containing the configuration data.
	 */
	@Override
	public void set(StatSet set)
	{
		super.set(set);
		_type = WeaponType.valueOf(set.getString("weapon_type", "none").toUpperCase());
		_type1 = ItemTemplate.TYPE1_WEAPON_RING_EARRING_NECKLACE;
		_type2 = ItemTemplate.TYPE2_WEAPON;
		_isMagicWeapon = set.getBoolean("is_magic_weapon", false);
		_soulShotCount = set.getInt("soulshots", 0);
		_spiritShotCount = set.getInt("spiritshots", 0);
		_mpConsume = set.getInt("mp_consume", 0);
		_baseAttackRange = set.getInt("attack_range", 40);
		final String[] damageRange = set.getString("damage_range", "").split(";"); // 0?;0?;fan sector;base attack angle
		if ((damageRange.length > 1) && StringUtil.isNumeric(damageRange[2]) && StringUtil.isNumeric(damageRange[3]))
		{
			_baseAttackRadius = Integer.parseInt(damageRange[2]);
			_baseAttackAngle = Integer.parseInt(damageRange[3]);
		}
		else if (_type == WeaponType.POLE)
		{
			// Polearm templates that omit damage_range must still cleave nearby targets; default to the standard polearm fan instead of 40/0 (which only hits the main target).
			_baseAttackRadius = 66;
			_baseAttackAngle = 120;
		}
		else
		{
			_baseAttackRadius = 40;
			_baseAttackAngle = 0;
		}
		
		final String[] reducedSoulshots = set.getString("reduced_soulshot", "").split(",");
		_reducedSoulshotChance = (reducedSoulshots.length == 2) ? Integer.parseInt(reducedSoulshots[0]) : 0;
		_reducedSoulshot = (reducedSoulshots.length == 2) ? Integer.parseInt(reducedSoulshots[1]) : 0;
		
		final String[] reducedMpConsume = set.getString("reduced_mp_consume", "").split(",");
		_reducedMpConsumeChance = (reducedMpConsume.length == 2) ? Integer.parseInt(reducedMpConsume[0]) : 0;
		_reducedMpConsume = (reducedMpConsume.length == 2) ? Integer.parseInt(reducedMpConsume[1]) : 0;
		
		String skill = set.getString("enchant4_skill", null);
		if (skill != null)
		{
			final String[] info = skill.split("-");
			if ((info != null) && (info.length == 2))
			{
				int id = 0;
				int level = 0;
				try
				{
					id = Integer.parseInt(info[0]);
					level = Integer.parseInt(info[1]);
				}
				catch (Exception nfe)
				{
					// Incorrect syntax, do not add new skill.
					LOGGER.info("> Could not parse " + skill + " in weapon enchant skills! item " + this);
				}
				
				if ((id > 0) && (level > 0))
				{
					_enchant4Skill = new SkillHolder(id, level);
				}
			}
		}
		
		skill = set.getString("onmagic_skill", null);
		if (skill != null)
		{
			final String[] info = skill.split("-");
			final int chance = set.getInt("onmagic_chance", 100);
			if ((info != null) && (info.length == 2))
			{
				int id = 0;
				int level = 0;
				try
				{
					id = Integer.parseInt(info[0]);
					level = Integer.parseInt(info[1]);
				}
				catch (Exception nfe)
				{
					// Incorrect syntax, don't add new skill.
					LOGGER.info("> Could not parse " + skill + " in weapon onmagic skills! item " + this);
				}
				
				if ((id > 0) && (level > 0) && (chance > 0))
				{
					_skillsOnMagic = new SkillHolder(id, level);
					_skillsOnMagicCondition = new ConditionGameChance(chance);
				}
			}
		}
		
		skill = set.getString("oncrit_skill", null);
		if (skill != null)
		{
			final String[] info = skill.split("-");
			final int chance = set.getInt("oncrit_chance", 100);
			if ((info != null) && (info.length == 2))
			{
				int id = 0;
				int level = 0;
				try
				{
					id = Integer.parseInt(info[0]);
					level = Integer.parseInt(info[1]);
				}
				catch (Exception nfe)
				{
					// Incorrect syntax, don't add new skill.
					LOGGER.info("> Could not parse " + skill + " in weapon oncrit skills! item " + this);
				}
				
				if ((id > 0) && (level > 0) && (chance > 0))
				{
					_skillsOnCrit = new SkillHolder(id, level);
					_skillsOnCritCondition = new ConditionGameChance(chance);
				}
			}
		}
		
		_changeWeaponId = set.getInt("change_weaponId", 0);
		_isForceEquip = set.getBoolean("isForceEquip", false);
		_isAttackWeapon = set.getBoolean("isAttackWeapon", true);
		_useWeaponSkillsOnly = set.getBoolean("useWeaponSkillsOnly", false);
		
		// Check if ranged weapon reuse delay is missing.
		if ((_reuseDelay == 0) && _type.isRanged())
		{
			_reuseDelay = 1500;
		}
	}
	
	/**
	 * Retrieves the category of the weapon.<br>
	 * This method returns the {@code WeaponType} associated with this item.
	 * @return the {@code WeaponType} of the item.
	 */
	@Override
	public WeaponType getItemType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the bitmask associated with the weapon type.<br>
	 * This value is used to identify specific categories of weapons.
	 * @return the integer mask for the current {@code WeaponType}.
	 */
	@Override
	public int getItemMask()
	{
		return _type.mask();
	}
	
	/**
	 * Checks if the item is a weapon.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the item is a weapon.
	 */
	@Override
	public boolean isWeapon()
	{
		return true;
	}
	
	/**
	 * Checks if the weapon is classified as a magic weapon.
	 * @return {@code true} if it is a magic weapon, {@code false} otherwise.
	 */
	@Override
	public boolean isMagicWeapon()
	{
		return _isMagicWeapon;
	}
	
	/**
	 * Retrieves the total number of soul shots available for this weapon.<br>
	 * This value is used to determine how many times a soul shot can be fired.
	 * @return The current {@code int} count of soul shots.
	 */
	public int getSoulShotCount()
	{
		return _soulShotCount;
	}
	
	/**
	 * Retrieves the total number of spirit shots available for this weapon.<br>
	 * This value is used to determine how many times a spirit shot can be fired.
	 * @return The current {@code spiritShotCount}.
	 */
	public int getSpiritShotCount()
	{
		return _spiritShotCount;
	}
	
	/**
	 * Retrieves the reduced soul shot value.<br>
	 * This value is used to determine the modified count for soul shots.
	 * @return the {@code int} value of the reduced soul shot.
	 */
	public int getReducedSoulShot()
	{
		return _reducedSoulshot;
	}
	
	/**
	 * Retrieves the chance for a reduced soul shot to occur.<br>
	 * This value is used by the {@code Weapon} class to determine skill behavior.
	 * @return The integer percentage of the reduced soul shot chance.
	 */
	public int getReducedSoulShotChance()
	{
		return _reducedSoulshotChance;
	}
	
	/**
	 * Retrieves the mana cost of the weapon.<br>
	 * This value represents the amount of {@code mp} consumed when using the item.
	 * @return The current {@code mp} consumption value.
	 */
	public int getMpConsume()
	{
		return _mpConsume;
	}
	
	/**
	 * Retrieves the base attack range for this weapon.<br>
	 * This value represents the default distance a creature can strike with this item.
	 * @return The base attack range as an {@code int}.
	 */
	public int getBaseAttackRange()
	{
		return _baseAttackRange;
	}
	
	/**
	 * Retrieves the base attack radius for this weapon.<br>
	 * This value determines the circular area of effect for attacks.
	 * @return the base attack radius as an {@code int}.
	 */
	public int getBaseAttackRadius()
	{
		return _baseAttackRadius;
	}
	
	/**
	 * Retrieves the base attack angle for this weapon.<br>
	 * This value determines the default cone of attack.
	 * @return the base attack angle as an {@code int}.
	 */
	public int getBaseAttackAngle()
	{
		return _baseAttackAngle;
	}
	
	/**
	 * Retrieves the reduced MP consumption value for this weapon.<br>
	 * This value is used to determine how much mana is saved during use.
	 * @return the {@code int} value of the reduced MP consumption.
	 */
	public int getReducedMpConsume()
	{
		return _reducedMpConsume;
	}
	
	/**
	 * Gets the chance for reduced MP consumption.<br>
	 * This value determines how often a weapon reduces its mana cost.
	 * @return The chance as an integer.
	 */
	public int getReducedMpConsumeChance()
	{
		return _reducedMpConsumeChance;
	}
	
	/**
	 * Retrieves the skill associated with the fourth enchantment.<br>
	 * This method returns {@code null} if no skill is assigned.
	 * @return The {@code Skill} object or {@code null}.
	 */
	@Override
	public Skill getEnchant4Skill()
	{
		return _enchant4Skill == null ? null : _enchant4Skill.getSkill();
	}
	
	/**
	 * Retrieves the unique identifier for the weapon change.<br>
	 * This value is used to identify specific weapon swap actions.
	 * @return the {@code int} ID of the weapon change.
	 */
	public int getChangeWeaponId()
	{
		return _changeWeaponId;
	}
	
	/**
	 * Checks if the weapon is set to be equipped automatically.<br>
	 * Returns {@code true} if force equip is enabled.<br>
	 * Returns {@code false} otherwise.
	 * @return The status of the force equip property.
	 */
	public boolean isForceEquip()
	{
		return _isForceEquip;
	}
	
	/**
	 * Checks if the weapon is categorized as an attack weapon.<br>
	 * This method returns {@code true} if it can be used for attacking.
	 * @return {@code true} if this is an attack weapon, {@code false} otherwise.
	 */
	public boolean isAttackWeapon()
	{
		return _isAttackWeapon;
	}
	
	/**
	 * Checks if the weapon is restricted to using only its own skills.<br>
	 * This determines whether other skills can be used while this weapon is active.
	 * @return {@code true} if only weapon skills are allowed, {@code false} otherwise.
	 */
	public boolean useWeaponSkillsOnly()
	{
		return _useWeaponSkillsOnly;
	}
	
	/**
	 * Triggers a specific skill when the caster lands a critical hit.<br>
	 * This method checks if any skills are assigned to critical hits.<br>
	 * It also validates the required conditions before activating the skill.
	 * @param caster The {@code Creature} performing the attack.
	 * @param target The {@code Creature} receiving the attack.
	 */
	public void castOnCriticalSkill(Creature caster, Creature target)
	{
		if (_skillsOnCrit == null)
		{
			return;
		}
		
		final Skill onCritSkill = _skillsOnCrit.getSkill();
		if ((_skillsOnCritCondition != null) && !_skillsOnCritCondition.test(caster, target, onCritSkill))
		{
			// Chance not met
			return;
		}
		
		if (!onCritSkill.checkCondition(caster, target))
		{
			// Skill condition not met.
			return;
		}
		
		onCritSkill.activateSkill(caster, Collections.singletonList(target));
	}
	
	/**
	 * Activates a magic skill when specific conditions are met.<br>
	 * This method checks if the triggered {@code Skill} matches the weapon's requirements.<br>
	 * It validates effects, targets, and conditions before execution.
	 * @param caster The creature performing the action.
	 * @param target The creature receiving the effect.
	 * @param trigger The skill that initiated the check.
	 */
	public void castOnMagicSkill(Creature caster, Creature target, Skill trigger)
	{
		if (_skillsOnMagic == null)
		{
			return;
		}
		
		final Skill onMagicSkill = _skillsOnMagic.getSkill();
		
		// Trigger only if both are good or bad magic.
		final boolean onMagicSkillNegativeEffect = onMagicSkill.hasNegativeEffect();
		if (trigger.hasNegativeEffect() != onMagicSkillNegativeEffect)
		{
			return;
		}
		
		// No Trigger if not Magic Skill.
		if (!trigger.isMagic() && !onMagicSkill.isMagic())
		{
			return;
		}
		
		if (trigger.isToggle())
		{
			return;
		}
		
		if (caster.getAI().getCastTarget() != target)
		{
			return;
		}
		
		if ((_skillsOnMagicCondition != null) && !_skillsOnMagicCondition.test(caster, target, onMagicSkill))
		{
			// Chance not met
			return;
		}
		
		if (!onMagicSkill.checkCondition(caster, target))
		{
			// Skill condition not met.
			return;
		}
		
		if (onMagicSkillNegativeEffect && (Formulas.calcShldUse(caster, target, onMagicSkill) == Formulas.SHIELD_DEFENSE_PERFECT_BLOCK))
		{
			return;
		}
		
		// Launch the magic skill and calculate its effects.
		// Get the skill handler corresponding to the skill type.
		onMagicSkill.activateSkill(caster, Collections.singletonList(target));
		
		// Notify quests of a skill use.
		if (caster.isPlayer())
		{
			final List<WorldObject> targets = Collections.singletonList(target);
			World.forEachVisibleObjectInRange(caster, Npc.class, 1000, npc ->
			{
				if (EventDispatcher.getInstance().hasListener(EventType.ON_NPC_SKILL_SEE, npc))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnNpcSkillSee(npc, caster.asPlayer(), onMagicSkill, targets, false), npc);
				}
			});
		}
		
		if (caster.isPlayer())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_ACTIVATED);
			sm.addSkillName(onMagicSkill);
			caster.sendPacket(sm);
		}
	}
	
	/**
	 * Checks if the weapon is a ranged weapon.<br>
	 * This returns {@code true} if the item is a bow or a crossbow.
	 * @return {@code true} if it is a range weapon, {@code false} otherwise.
	 */
	public boolean isRange()
	{
		return isBow() || isCrossBow();
	}
	
	/**
	 * Checks if the weapon type is a bow.
	 * @return {@code true} if the item is a bow, {@code false} otherwise.
	 */
	public boolean isBow()
	{
		return _type == WeaponType.BOW;
	}
	
	/**
	 * Checks if the weapon type is a crossbow.<br>
	 * This method compares the current {@code WeaponType} against {@code WeaponType.CROSSBOW}.
	 * @return {@code true} if the weapon is a crossbow, {@code false} otherwise.
	 */
	public boolean isCrossBow()
	{
		return _type == WeaponType.CROSSBOW;
	}
}
