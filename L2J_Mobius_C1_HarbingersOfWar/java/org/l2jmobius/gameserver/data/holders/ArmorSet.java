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
package org.l2jmobius.gameserver.data.holders;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * Represents a collection of armor items that provide specific bonuses when worn together.<br>
 * This class manages the logic for identifying and applying set effects to a {@code Player}.
 * @author Luno, Mobius
 */
public class ArmorSet
{
	private int _chestId;
	private final List<Integer> _legs;
	private final List<Integer> _head;
	private final List<Integer> _gloves;
	private final List<Integer> _feet;
	private final List<Integer> _shield;
	
	private final List<SkillHolder> _skills;
	private final List<SkillHolder> _shieldSkills;
	private final List<SkillHolder> _enchant6Skill;
	
	private int _con;
	private int _dex;
	private int _str;
	private int _men;
	private int _wit;
	private int _int;
	
	// Retail-style numeric set bonuses, keyed by Stat. Shield-suffixed maps apply only when wearing the set's shield.
	private final Map<Stat, Double> _statAdd;
	private final Map<Stat, Double> _statMul;
	private final Map<Stat, Double> _statAddShield;
	private final Map<Stat, Double> _statMulShield;
	
	/**
	 * Creates a new instance of the {@code ArmorSet} class.<br>
	 * This constructor initializes all internal lists and maps to empty states.
	 */
	public ArmorSet()
	{
		_legs = new ArrayList<>();
		_head = new ArrayList<>();
		_gloves = new ArrayList<>();
		_feet = new ArrayList<>();
		_shield = new ArrayList<>();
		_skills = new ArrayList<>();
		_shieldSkills = new ArrayList<>();
		_enchant6Skill = new ArrayList<>();
		_statAdd = new EnumMap<>(Stat.class);
		_statMul = new EnumMap<>(Stat.class);
		_statAddShield = new EnumMap<>(Stat.class);
		_statMulShield = new EnumMap<>(Stat.class);
	}
	
	/**
	 * Sets the unique identifier for the chest piece of this armor set.<br>
	 * This value is stored in the {@code _chestId} field.
	 * @param id The unique ID of the chest item.
	 */
	public void addChest(int id)
	{
		_chestId = id;
	}
	
	/**
	 * Adds a new leg item ID to the {@code ArmorSet}.<br>
	 * This updates the internal list of valid legs for this set.
	 * @param id The unique identifier of the leg item.
	 */
	public void addLegs(int id)
	{
		_legs.add(id);
	}
	
	/**
	 * Adds a head item ID to the set.<br>
	 * This updates the {@code _head} list within the {@code ArmorSet}.
	 * @param id The unique identifier of the head item.
	 */
	public void addHead(int id)
	{
		_head.add(id);
	}
	
	/**
	 * Adds a glove item ID to the armor set.<br>
	 * This updates the internal list of valid gloves for this set.
	 * @param id The unique identifier of the glove item.
	 */
	public void addGloves(int id)
	{
		_gloves.add(id);
	}
	
	/**
	 * Adds a new item ID to the feet collection.<br>
	 * This updates the list of valid footwear for this {@code ArmorSet}.
	 * @param id The unique identifier of the footwear item.
	 */
	public void addFeet(int id)
	{
		_feet.add(id);
	}
	
	/**
	 * Adds a shield item to the armor set.<br>
	 * This updates the internal list of valid shields for this set.
	 * @param id The unique identifier of the shield to add.
	 */
	public void addShield(int id)
	{
		_shield.add(id);
	}
	
	/**
	 * Adds a new skill to the armor set.<br>
	 * This method stores the provided {@code SkillHolder} in the internal skills list.
	 * @param holder The {@code SkillHolder} object to be added.
	 */
	public void addSkill(SkillHolder holder)
	{
		_skills.add(holder);
	}
	
	/**
	 * Adds a skill to the shield-specific bonus list.<br>
	 * This skill is only active when the set's shield is equipped.
	 * @param holder The {@code SkillHolder} object to add.
	 */
	public void addShieldSkill(SkillHolder holder)
	{
		_shieldSkills.add(holder);
	}
	
	/**
	 * Adds a new skill to the enchant 6 list.<br>
	 * This method registers a {@code SkillHolder} for specific set bonuses.
	 * @param holder The {@code SkillHolder} object to be added.
	 */
	public void addEnchant6Skill(SkillHolder holder)
	{
		_enchant6Skill.add(holder);
	}
	
	/**
	 * Sets the constitution value for this armor set.<br>
	 * This updates the internal {@code _con} field.
	 * @param value The new constitution value to assign.
	 */
	public void addCon(int value)
	{
		_con = value;
	}
	
	/**
	 * Sets the dexterity value for this armor set.<br>
	 * This updates the internal {@code _dex} field.
	 * @param value The new dexterity value to assign.
	 */
	public void addDex(int value)
	{
		_dex = value;
	}
	
	/**
	 * Sets the strength value for this armor set.<br>
	 * This method updates the {@code _str} field with the provided amount.
	 * @param value The new strength value to assign.
	 */
	public void addStr(int value)
	{
		_str = value;
	}
	
	/**
	 * Sets the Men's power value for this armor set.<br>
	 * The {@code value} provided will be stored in the internal field.
	 * @param value The new Men's power value to assign.
	 */
	public void addMen(int value)
	{
		_men = value;
	}
	
	/**
	 * Sets the {@code wit} stat for this armor set.<br>
	 * The provided {@code value} replaces the current {@code wit} amount.
	 * @param value The new {@code wit} value to assign.
	 */
	public void addWit(int value)
	{
		_wit = value;
	}
	
	/**
	 * Sets the {@code _int} stat for this armor set.<br>
	 * The new value is stored in the internal variable.
	 * @param value The integer value to assign.
	 */
	public void addInt(int value)
	{
		_int = value;
	}
	
	/**
	 * Adds a flat bonus to a specific stat for the armor set.<br>
	 * This method updates either the standard or the shield-specific stat map.
	 * @param stat The {@code Stat} type to modify.
	 * @param value The numeric amount to add to the stat.
	 * @param shield If {@code true}, this bonus applies only when wearing the set's shield.
	 */
	public void addStatAdd(Stat stat, double value, boolean shield)
	{
		final Map<Stat, Double> map = shield ? _statAddShield : _statAdd;
		map.merge(stat, value, Double::sum);
	}
	
	/**
	 * Adds a multiplicative bonus to a specific {@code Stat}.<br>
	 * This method updates the multiplier for either the general set or the shield-specific set.
	 * @param stat The {@code Stat} type to modify.
	 * @param value The numeric value to multiply by.
	 * @param shield Set to {@code true} if the bonus applies only when wearing the set's shield, otherwise {@code false}.
	 */
	public void addStatMul(Stat stat, double value, boolean shield)
	{
		final Map<Stat, Double> map = shield ? _statMulShield : _statMul;
		map.merge(stat, value, (a, b) -> a * b);
	}
	
	/**
	 * Retrieves the additive bonus for a specific statistic.<br>
	 * This value is returned from the internal set bonuses map.
	 * @param stat The {@code Stat} type to check.
	 * @return The numeric bonus as a {@code Double}, or {@code null} if no bonus exists.
	 */
	public Double getStatAdd(Stat stat)
	{
		return _statAdd.get(stat);
	}
	
	/**
	 * Retrieves the multiplier for a specific statistic.<br>
	 * This value is used to calculate set bonuses.
	 * @param stat The {@code Stat} type to look up.
	 * @return The multiplier as a {@code Double}, or {@code null} if not found.
	 */
	public Double getStatMul(Stat stat)
	{
		return _statMul.get(stat);
	}
	
	/**
	 * Retrieves the additional stat value granted by this set when wearing a shield.<br>
	 * This value is specific to the shield-related bonuses of the armor set.
	 * @param stat The {@code Stat} type to look up.
	 * @return The bonus value as a {@code Double}, or {@code null} if no bonus exists.
	 */
	public Double getStatAddShield(Stat stat)
	{
		return _statAddShield.get(stat);
	}
	
	/**
	 * Retrieves the multiplier for a specific stat when wearing the set shield.<br>
	 * This value is only applied if the shield from this {@code ArmorSet} is equipped.
	 * @param stat The {@code Stat} type to check.
	 * @return The multiplier value as a {@code Double}, or {@code null} if not defined.
	 */
	public Double getStatMulShield(Stat stat)
	{
		return _statMulShield.get(stat);
	}
	
	/**
	 * Checks if the {@code Player} is wearing all pieces of this armor set.<br>
	 * It verifies the items in the head, legs, gloves, feet, and chest slots.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if all required pieces are equipped, {@code false} otherwise.
	 */
	public boolean containAll(Player player)
	{
		final Inventory inv = player.getInventory();
		final Item legsItem = inv.getPaperdollItem(Inventory.PAPERDOLL_LEGS);
		final Item headItem = inv.getPaperdollItem(Inventory.PAPERDOLL_HEAD);
		final Item glovesItem = inv.getPaperdollItem(Inventory.PAPERDOLL_GLOVES);
		final Item feetItem = inv.getPaperdollItem(Inventory.PAPERDOLL_FEET);
		int legs = 0;
		int head = 0;
		int gloves = 0;
		int feet = 0;
		if (legsItem != null)
		{
			legs = legsItem.getId();
		}
		
		if (headItem != null)
		{
			head = headItem.getId();
		}
		
		if (glovesItem != null)
		{
			gloves = glovesItem.getId();
		}
		
		if (feetItem != null)
		{
			feet = feetItem.getId();
		}
		
		return containAll(_chestId, legs, head, gloves, feet);
	}
	
	/**
	 * Checks if the provided item IDs match the requirements of this armor set.<br>
	 * It verifies each piece against the defined allowed values.
	 * @param chest The ID of the chest piece.
	 * @param legs The ID of the legs piece.
	 * @param head The ID of the head piece.
	 * @param gloves The ID of the gloves piece.
	 * @param feet The ID of the feet piece.
	 * @return {@code true} if all provided items are valid for this set, otherwise {@code false}.
	 */
	public boolean containAll(int chest, int legs, int head, int gloves, int feet)
	{
		if ((_chestId != 0) && (_chestId != chest))
		{
			return false;
		}
		
		if (!_legs.isEmpty() && !_legs.contains(legs))
		{
			return false;
		}
		
		if (!_head.isEmpty() && !_head.contains(head))
		{
			return false;
		}
		
		if (!_gloves.isEmpty() && !_gloves.contains(gloves))
		{
			return false;
		}
		
		if (!_feet.isEmpty() && !_feet.contains(feet))
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if a specific item is part of the armor set for a given slot.<br>
	 * This method compares the provided {@code itemId} against the items required for the specified {@code slot}.
	 * @param slot The inventory slot to check, such as {@code Inventory.PAPERDOLL_CHEST}.
	 * @param itemId The unique identifier of the item to verify.
	 * @return {@code true} if the item matches the set requirement for that slot, otherwise {@code false}.
	 */
	public boolean containItem(int slot, int itemId)
	{
		switch (slot)
		{
			case Inventory.PAPERDOLL_CHEST:
			{
				return _chestId == itemId;
			}
			case Inventory.PAPERDOLL_LEGS:
			{
				return _legs.contains(itemId);
			}
			case Inventory.PAPERDOLL_HEAD:
			{
				return _head.contains(itemId);
			}
			case Inventory.PAPERDOLL_GLOVES:
			{
				return _gloves.contains(itemId);
			}
			case Inventory.PAPERDOLL_FEET:
			{
				return _feet.contains(itemId);
			}
			default:
			{
				return false;
			}
		}
	}
	
	/**
	 * Retrieves the unique identifier for the chest piece.<br>
	 * This value is used to identify which chest item belongs to this {@code ArmorSet}.
	 * @return The {@code int} ID of the chest piece.
	 */
	public int getChestId()
	{
		return _chestId;
	}
	
	/**
	 * Retrieves the list of skills associated with this armor set.
	 * @return a {@code List} of {@code SkillHolder} objects.
	 */
	public List<SkillHolder> getSkills()
	{
		return _skills;
	}
	
	/**
	 * Checks if the player is holding a valid shield from this set.<br>
	 * It looks at the left hand slot of the {@code Player}.<br>
	 * Returns {@code true} if the item matches an ID in the set's shield list.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if a valid shield is equipped, {@code false} otherwise.
	 */
	public boolean containShield(Player player)
	{
		final Inventory inv = player.getInventory();
		final Item shieldItem = inv.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		return ((shieldItem != null) && _shield.contains(shieldItem.getId()));
	}
	
	/**
	 * Checks if the armor set includes a specific shield.<br>
	 * This method verifies if the provided {@code shieldId} exists in the set's shield list.
	 * @param shieldId The unique identifier of the shield to check.
	 * @return {@code true} if the shield is part of the set, otherwise {@code false}.
	 */
	public boolean containShield(int shieldId)
	{
		if (_shield.isEmpty())
		{
			return false;
		}
		
		return _shield.contains(shieldId);
	}
	
	/**
	 * Retrieves the list of skills associated with the shield.<br>
	 * These skills are only active when the set's shield is equipped.
	 * @return a {@code List} of {@code SkillHolder} objects.
	 */
	public List<SkillHolder> getShieldSkillId()
	{
		return _shieldSkills;
	}
	
	/**
	 * Retrieves the list of skills associated with the level 6 enchantment.
	 * @return a {@code List} of {@code SkillHolder} objects.
	 */
	public List<SkillHolder> getEnchant6skillId()
	{
		return _enchant6Skill;
	}
	
	/**
	 * Checks if the player is wearing a full set of armor with an enchantment level of at least 6.<br>
	 * This method verifies that all required pieces in the set are equipped and meet the enchantment requirement.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player meets all requirements, {@code false} otherwise.
	 */
	public boolean isEnchanted6(Player player)
	{
		// Player don't have full set.
		if (!containAll(player))
		{
			return false;
		}
		
		final Inventory inv = player.getInventory();
		final Item chestItem = inv.getPaperdollItem(Inventory.PAPERDOLL_CHEST);
		if ((chestItem == null) || (chestItem.getEnchantLevel() < 6))
		{
			return false;
		}
		
		final Item legsItem = inv.getPaperdollItem(Inventory.PAPERDOLL_LEGS);
		if (!_legs.isEmpty() && ((legsItem == null) || (legsItem.getEnchantLevel() < 6)))
		{
			return false;
		}
		
		final Item glovesItem = inv.getPaperdollItem(Inventory.PAPERDOLL_GLOVES);
		if (!_gloves.isEmpty() && ((glovesItem == null) || (glovesItem.getEnchantLevel() < 6)))
		{
			return false;
		}
		
		final Item headItem = inv.getPaperdollItem(Inventory.PAPERDOLL_HEAD);
		if (!_head.isEmpty() && ((headItem == null) || (headItem.getEnchantLevel() < 6)))
		{
			return false;
		}
		
		final Item feetItem = inv.getPaperdollItem(Inventory.PAPERDOLL_FEET);
		if (!_feet.isEmpty() && ((feetItem == null) || (feetItem.getEnchantLevel() < 6)))
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves the constitution value of the armor set.
	 * @return the current {@code con} value.
	 */
	public int getCON()
	{
		return _con;
	}
	
	/**
	 * Retrieves the dexterity value for this armor set.
	 * @return the current {@code dex} value.
	 */
	public int getDEX()
	{
		return _dex;
	}
	
	/**
	 * Retrieves the strength value of the armor set.
	 * @return the current {@code str} value.
	 */
	public int getSTR()
	{
		return _str;
	}
	
	/**
	 * Retrieves the current Men value of the armor set.
	 * @return the {@code int} value for Men.
	 */
	public int getMEN()
	{
		return _men;
	}
	
	/**
	 * Retrieves the Wisdom value for this armor set.
	 * @return The current {@code wit} value.
	 */
	public int getWIT()
	{
		return _wit;
	}
	
	/**
	 * Retrieves the integer value for the set's intelligence stat.
	 * @return The current {@code int} value of the intelligence stat.
	 */
	public int getINT()
	{
		return _int;
	}
}
