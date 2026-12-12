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

import java.util.OptionalDouble;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.data.holders.PetLevelData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.instance.Pet;
import org.l2jmobius.gameserver.entity.actor.transform.Transform;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;

/**
 * Represents a functional interface for calculating or modifying character statistics.<br>
 * It allows for dynamic computation of stats based on various game mechanics and conditions.
 * @author UnAfraid, Mobius
 */
@FunctionalInterface
public interface IStatFunction
{
	/**
	 * Checks if the provided {@code OptionalDouble} contains a value.<br>
	 * Throws an {@code IllegalArgumentException} if a value is present.
	 * @param base The {@code OptionalDouble} to check.
	 */
	default void throwIfPresent(OptionalDouble base)
	{
		if (base.isPresent())
		{
			throw new IllegalArgumentException("base should not be set for " + getClass().getSimpleName());
		}
	}
	
	/**
	 * Calculates the base value of a specific {@code Stat} for a given {@code Creature}.<br>
	 * The active weapon template value replaces the creature template value when present.<br>
	 * This method accounts for transformations and pet levels.
	 * @param creature The {@code Creature} to calculate the stat for.
	 * @param stat The {@code Stat} type to retrieve.
	 * @return The calculated base value as a {@code double}.
	 */
	default double calcWeaponBaseValue(Creature creature, Stat stat)
	{
		final double baseTemplateValue = creature.getTemplate().getBaseValue(stat, 0);
		if (creature.isPet())
		{
			final Pet pet = creature.asPet();
			final PetLevelData petLevelData = pet.getPetLevelData();
			final double baseValue = stat == Stat.POWER_ATTACK ? petLevelData.getPetPAtk() : stat == Stat.MAGIC_ATTACK ? petLevelData.getPetMAtk() : baseTemplateValue;
			final Item petWeapon = pet.getActiveWeaponInstance();
			return baseValue + (petWeapon != null ? petWeapon.getTemplate().getStats(stat, 0) : 0);
		}
		
		if (creature.isPlayer())
		{
			final Transform transform = creature.getTransformation();
			if (transform != null)
			{
				final double transformValue = transform.getStat(creature.asPlayer(), stat);
				if (transformValue > 0)
				{
					return transformValue;
				}
			}
			
			if ((transform == null) || transform.canUseWeaponStats())
			{
				final Item weapon = creature.getActiveWeaponInstance();
				if (weapon != null)
				{
					return weapon.getTemplate().getStats(stat, baseTemplateValue);
				}
			}
		}
		
		return baseTemplateValue;
	}
	
	/**
	 * Calculates the total base value for a specific {@code Stat}.<br>
	 * This includes values from the creature template and transformations.<br>
	 * It also adds equipment bonuses if the creature is playable.
	 * @param creature The {@code Creature} to calculate stats for.
	 * @param stat The {@code Stat} type to evaluate.
	 * @return The final calculated base value as a {@code double}.
	 */
	default double calcWeaponPlusBaseValue(Creature creature, Stat stat)
	{
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		if (creature.isPlayer())
		{
			final Transform transform = creature.getTransformation();
			if (transform != null)
			{
				final double transformValue = transform.getStat(creature.asPlayer(), stat);
				if (transformValue > 0)
				{
					baseValue = transformValue;
				}
			}
		}
		
		if (creature.isPlayable())
		{
			final Inventory inv = creature.getInventory();
			if (inv != null)
			{
				baseValue += inv.getPaperdollCache().getStats(stat);
			}
		}
		
		return baseValue;
	}
	
	/**
	 * Calculates the total bonus from enchanted items for a specific stat.<br>
	 * It iterates through all equipped enchanted items in the creature's inventory.<br>
	 * Weapons contribute to P. Atk. and M. Atk. while armor pieces, shields and accessories contribute to their defence stat.<br>
	 * The calculation accounts for the olympiad enchant limit.
	 * @param creature The {@code Creature} whose stats are being calculated.
	 * @param stat The specific {@code Stat} to calculate the bonus for.
	 * @return The total calculated bonus as a {@code double}.
	 */
	default double calcEnchantedItemBonus(Creature creature, Stat stat)
	{
		final Inventory inv = creature.getInventory();
		if (inv == null)
		{
			return 0;
		}
		
		final boolean isPlayerInOlympiad = creature.isPlayer() && creature.asPlayer().isInOlympiadMode();
		double value = 0;
		for (Item item : inv.getPaperdollItems(Item::isEnchanted))
		{
			int enchant = item.getEnchantLevel();
			int overenchant = 0;
			if (enchant > 3)
			{
				overenchant = enchant - 3;
				enchant = 3;
			}
			
			if (isPlayerInOlympiad && (OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT >= 0) && ((enchant + overenchant) > OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT))
			{
				if (OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT > 3)
				{
					overenchant = OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT - 3;
				}
				else
				{
					overenchant = 0;
					enchant = OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT;
				}
			}
			
			final ItemTemplate template = item.getTemplate();
			if (item.isArmor())
			{
				// Shields enchant shield defence, accessories magic defence and the remaining armor pieces physical defence.
				if (item.getItemType() == ArmorType.SHIELD)
				{
					if (stat == Stat.SHIELD_DEFENCE)
					{
						value += enchant + (3 * overenchant);
					}
				}
				else if ((template.getType1() == ItemTemplate.TYPE1_WEAPON_RING_EARRING_NECKLACE) && (template.getType2() == ItemTemplate.TYPE2_ACCESSORY))
				{
					if (stat == Stat.MAGIC_DEFENCE)
					{
						value += enchant + (3 * overenchant);
					}
				}
				else if (stat == Stat.POWER_DEFENCE)
				{
					value += enchant + (3 * overenchant);
				}
				continue;
			}
			
			if (!item.isWeapon())
			{
				continue;
			}
			
			if (stat == Stat.MAGIC_ATTACK)
			{
				switch (template.getCrystalTypePlus())
				{
					case S:
					{
						// M. Atk. increases by 4 for all weapons.
						// Starting at +4, M. Atk. bonus double.
						value += (4 * enchant) + (8 * overenchant);
						break;
					}
					case A:
					case B:
					case C:
					{
						// M. Atk. increases by 3 for all weapons.
						// Starting at +4, M. Atk. bonus double.
						value += (3 * enchant) + (6 * overenchant);
						break;
					}
					default:
					{
						// M. Atk. increases by 2 for all weapons.
						// Starting at +4, M. Atk. bonus double.
						value += (2 * enchant) + (4 * overenchant);
						break;
					}
				}
			}
			else if (stat == Stat.POWER_ATTACK)
			{
				final WeaponType type = (WeaponType) item.getItemType();
				final boolean isTwoHanded = (item.getWeaponItem().getBodyPart() == BodyPart.LR_HAND) && (type != WeaponType.POLE);
				switch (template.getCrystalTypePlus())
				{
					case S:
					{
						if (isTwoHanded)
						{
							if (type == WeaponType.BOW)
							{
								// P. Atk. increases by 10 for bows.
								// Starting at +4, P. Atk. bonus double.
								value += (10 * enchant) + (20 * overenchant);
							}
							else if (type == WeaponType.CROSSBOW)
							{
								// P. Atk. increases by 7 for crossbows.
								// Starting at +4, P. Atk. bonus double.
								value += (7 * enchant) + (14 * overenchant);
							}
							else
							{
								// P. Atk. increases by 6 for two-handed swords, two-handed blunts, dualswords and two-handed combat weapons.
								// Starting at +4, P. Atk. bonus double.
								value += (6 * enchant) + (12 * overenchant);
							}
						}
						else
						{
							// P. Atk. increases by 5 for one-handed swords, one-handed blunts, daggers, spears and other weapons.
							// Starting at +4, P. Atk. bonus double.
							value += (5 * enchant) + (10 * overenchant);
						}
						break;
					}
					case A:
					{
						if (isTwoHanded)
						{
							if (type == WeaponType.BOW)
							{
								// P. Atk. increases by 8 for bows.
								// Starting at +4, P. Atk. bonus double.
								value += (8 * enchant) + (16 * overenchant);
							}
							else if (type == WeaponType.CROSSBOW)
							{
								// P. Atk. increases by 6 for crossbows.
								// Starting at +4, P. Atk. bonus double.
								value += (6 * enchant) + (12 * overenchant);
							}
							else
							{
								// P. Atk. increases by 5 for two-handed swords, two-handed blunts, dualswords and two-handed combat weapons.
								// Starting at +4, P. Atk. bonus double.
								value += (5 * enchant) + (10 * overenchant);
							}
						}
						else
						{
							// P. Atk. increases by 4 for one-handed swords, one-handed blunts, daggers, spears and other weapons.
							// Starting at +4, P. Atk. bonus double.
							value += (4 * enchant) + (8 * overenchant);
						}
						break;
					}
					case B:
					case C:
					{
						if (isTwoHanded)
						{
							if (type == WeaponType.BOW)
							{
								// P. Atk. increases by 6 for bows.
								// Starting at +4, P. Atk. bonus double.
								value += (6 * enchant) + (12 * overenchant);
							}
							else if (type == WeaponType.CROSSBOW)
							{
								// P. Atk. increases by 5 for crossbows.
								// Starting at +4, P. Atk. bonus double.
								value += (5 * enchant) + (10 * overenchant);
							}
							else
							{
								// P. Atk. increases by 4 for two-handed swords, two-handed blunts, dualswords and two-handed combat weapons.
								// Starting at +4, P. Atk. bonus double.
								value += (4 * enchant) + (8 * overenchant);
							}
						}
						else
						{
							// P. Atk. increases by 3 for one-handed swords, one-handed blunts, daggers, spears and other weapons.
							// Starting at +4, P. Atk. bonus double.
							value += (3 * enchant) + (6 * overenchant);
						}
						break;
					}
					default:
					{
						if (type == WeaponType.BOW)
						{
							// Bows increase by 4.
							// Starting at +4, P. Atk. bonus double.
							value += (4 * enchant) + (8 * overenchant);
						}
						else if (type == WeaponType.CROSSBOW)
						{
							// Crossbows increase by 3.
							// Starting at +4, P. Atk. bonus double.
							value += (3 * enchant) + (6 * overenchant);
						}
						else
						{
							// P. Atk. increases by 2 for all weapons with the exception of bows.
							// Starting at +4, P. Atk. bonus double.
							value += (2 * enchant) + (4 * overenchant);
						}
						break;
					}
				}
			}
		}
		
		return value;
	}
	
	/**
	 * Checks if a given value is within the allowed range.<br>
	 * It caps the result between {@code minValue} and {@code maxValue}.<br>
	 * This method ensures that stats do not exceed defined limits.
	 * @param creature The {@code Creature} being checked.
	 * @param value The raw value to validate.
	 * @param minValue The minimum allowed value.
	 * @param maxValue The maximum allowed value.
	 * @return The validated double value.
	 */
	default double validateValue(Creature creature, double value, double minValue, double maxValue)
	{
		if (value > maxValue)
		{
			return maxValue;
		}
		
		return Math.max(minValue, value);
	}
	
	double calc(Creature creature, OptionalDouble base, Stat stat);
}
