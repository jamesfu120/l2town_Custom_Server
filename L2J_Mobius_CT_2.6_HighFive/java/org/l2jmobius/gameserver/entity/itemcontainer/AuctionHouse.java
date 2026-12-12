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
package org.l2jmobius.gameserver.entity.itemcontainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.managers.AuctionHouseManager;
import org.l2jmobius.gameserver.managers.AuctionHouseManager.AuctionHouseEntrance;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionCondition;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionArmorType;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionEtcType;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionForPet;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionHandler;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionIcon;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionName;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionSkill;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionSlot;
import org.l2jmobius.gameserver.mechanics.conditions.AuctionConditions.AuctionConditionWeaponType;

public enum AuctionHouse
{
	ITEM_PET_WEAPON("Pet Weapon", "Pet Goods", new AuctionConditionSlot(BodyPart.R_HAND.getMask()), new AuctionConditionForPet(true)),
	ITEM_PET_ARMOR("Pet Armor", "Pet Goods", new AuctionConditionSlot(BodyPart.CHEST.getMask()), new AuctionConditionForPet(true)),
	ITEM_PET_JEWEL("Pet Jewel", "Pet Goods", new AuctionConditionSlot(BodyPart.NECK.getMask()), new AuctionConditionForPet(true)),
	ITEM_PET_COLLAR("Pet Collar", "Pet Goods", new AuctionConditionEtcType(EtcItemType.PET_COLLAR)),
	ITEM_PET_SUPPLIES("Pet Supplies", "Pet Goods", new AuctionConditionForPet(true)),
	
	ITEM_WEAPON_ONE_HANDED_SWORD("1-H Sword", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.SWORD)),
	ITEM_WEAPON_ONE_HANDED_MAGIC_SWORD("1-H Magic Sword", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.MAGICAL_WEAPON, WeaponType.SWORD)),
	ITEM_WEAPON_DAGGER("Dagger", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.DAGGER)),
	ITEM_WEAPON_RAPIER("Rapier", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.RAPIER)),
	ITEM_WEAPON_TWO_HANDED_SWORD("2-H Sword", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.SWORD)),
	ITEM_WEAPON_ANCIENT_SWORD("Ancient Sword", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.ANCIENTSWORD)),
	ITEM_WEAPON_DUAL_SWORD("Dual Sword", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.DUAL)),
	ITEM_WEAPON_DUAL_DAGGER("Dual Dagger", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.DUALDAGGER)),
	ITEM_WEAPON_ONE_HANDED_BLUNT("1-H Blunt", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.BLUNT)),
	ITEM_WEAPON_ONE_HANDED_MAGIC_BLUNT("1-H Magic Blunt", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.MAGICAL_WEAPON, WeaponType.BLUNT)),
	ITEM_WEAPON_TWO_HANDED_BLUNT("2-H Blunt", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.BLUNT)),
	ITEM_WEAPON_TWO_HANDED_MAGIC_BLUNT("2-H Magic Blunt", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.MAGICAL_WEAPON, WeaponType.BLUNT)),
	ITEM_WEAPON_BOW("Bow", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.BOW)),
	ITEM_WEAPON_CROSSBOW("Crossbow", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.CROSSBOW)),
	ITEM_WEAPON_POLE("Pole", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.POLE)),
	ITEM_WEAPON_FIST("Fists", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.DUALFIST)),
	ITEM_WEAPON_OTHER("Other", "Weapon", new AuctionConditionWeaponType(AuctionHouseManager.NORMAL_WEAPON, WeaponType.ETC)),
	
	ITEM_ARMOR_HELMET("Helmet", "Armor", new AuctionConditionSlot(BodyPart.HEAD.getMask())),
	ITEM_ARMOR_UPPER_PIECE("Upper Piece", "Armor", new AuctionConditionSlot(BodyPart.CHEST.getMask())),
	ITEM_ARMOR_LOWER_PIECE("Lower Piece", "Armor", new AuctionConditionSlot(BodyPart.LEGS.getMask())),
	ITEM_ARMOR_FULL_BODY("Full Body", "Armor", new AuctionConditionSlot(BodyPart.FULL_ARMOR.getMask())),
	ITEM_ARMOR_GLOVES("Gloves", "Armor", new AuctionConditionSlot(BodyPart.GLOVES.getMask())),
	ITEM_ARMOR_BOOTS("Boots", "Armor", new AuctionConditionSlot(BodyPart.FEET.getMask())),
	ITEM_ARMOR_SHIELD("Shield", "Armor", new AuctionConditionSlot(BodyPart.L_HAND.getMask()), new AuctionConditionArmorType(ArmorType.SHIELD)),
	ITEM_ARMOR_SIGIL("Sigil", "Armor", new AuctionConditionSlot(BodyPart.L_HAND.getMask()), new AuctionConditionArmorType(ArmorType.SIGIL)),
	ITEM_ARMOR_UNDERWEAR("Underwear", "Armor", new AuctionConditionSlot(BodyPart.UNDERWEAR.getMask())),
	ITEM_ARMOR_CLOAK("Cloak", "Armor", new AuctionConditionSlot(BodyPart.BACK.getMask())),
	
	ITEM_ACCESORY_RING("Ring", "Accesory", new AuctionConditionSlot(BodyPart.LR_FINGER.getMask())),
	ITEM_ACCESORY_EARRING("Earring", "Accesory", new AuctionConditionSlot(BodyPart.LR_EAR.getMask())),
	ITEM_ACCESORY_NECKLACE("Necklace", "Accesory", new AuctionConditionSlot(BodyPart.NECK.getMask())),
	ITEM_ACCESORY_BELT("Belt", "Accesory", new AuctionConditionSlot(BodyPart.BELT.getMask())),
	ITEM_ACCESORY_BRACELET("Bracelet", "Accesory", new AuctionConditionSlot(BodyPart.LR_HAND.getMask())),
	ITEM_ACCESORY_HAIR("Hair Accesory", "Accesory", new AuctionConditionSlot(BodyPart.HAIR.getMask(), BodyPart.HAIR2.getMask(), BodyPart.HAIRALL.getMask())),
	
	ITEM_SUPPLY_POTION("Potion", "Supplies", new AuctionConditionEtcType(EtcItemType.POTION)),
	ITEM_SUPPLY_SCROLL_ENCHANT_WEAPON("Scroll: Enchant Weapon", "Supplies", new AuctionConditionEtcType(EtcItemType.SCRL_ENCHANT_WP, EtcItemType.BLESS_SCRL_ENCHANT_WP, EtcItemType.ANCIENT_CRYSTAL_ENCHANT_WP, EtcItemType.SCRL_INC_ENCHANT_PROP_WP)),
	ITEM_SUPPLY_SCROLL_ENCHANT_ARMOR("Scroll: Enchant Armor", "Supplies", new AuctionConditionEtcType(EtcItemType.SCRL_ENCHANT_AM, EtcItemType.BLESS_SCRL_ENCHANT_AM, EtcItemType.ANCIENT_CRYSTAL_ENCHANT_AM, EtcItemType.SCRL_INC_ENCHANT_PROP_AM)),
	ITEM_SUPPLY_SCROLL_OTHER("Scroll: Other", "Supplies", new AuctionConditionEtcType(EtcItemType.SCROLL)),
	ITEM_SUPPLY_SOULSHOT("Soulshot", "Supplies", new AuctionConditionHandler("SoulShots", "BeastSoulShot")),
	ITEM_SUPPLY_SPIRITSHOT("Spiritshot", "Supplies", new AuctionConditionHandler("SpiritShot", "BlessedSpiritShot", "BeastSpiritShot")),
	
	ITEM_ETC_ATTRIBUTE_STONE("Attribute Stone", "Etc", new AuctionConditionHandler("EnchantAttribute")),
	ITEM_ETC_LIFE_STONE("Life Stone", "Etc", new AuctionConditionIcon("icon.etc_mineral")),
	ITEM_ETC_SOUL_CRYSTAL("Soul Crystal", "Etc", new AuctionConditionSkill(2096)),
	ITEM_ETC_SPELLBOOK("Spellbook", "Etc", new AuctionConditionIcon("icon.etc_spell_books_element_")),
	ITEM_ETC_CRYSTAL("Crystal", "Etc", new AuctionConditionName("Crystal:")),
	ITEM_ETC_GEMSTONE("Gemstone", "Etc", new AuctionConditionEtcType(EtcItemType.MATERIAL), new AuctionConditionName("Gemstone")),
	ITEM_ETC_POUCH("Magic Pouch", "Etc", new AuctionConditionIcon("icon.pouch_")),
	ITEM_ETC_PIN("Magic Pin", "Etc", new AuctionConditionIcon("icon.icon.pin_")),
	ITEM_ETC_MAGIC_ORNAMENT("Magic Ornament", "Etc", new AuctionConditionIcon("icon.etc_belt_deco_")),
	ITEM_ETC_MAGIC_CLIP("Magic Rune Clip", "Etc", new AuctionConditionIcon("icon.etc_rune_clip_")),
	ITEM_ETC_DYE("Dyes", "Etc", new AuctionConditionEtcType(EtcItemType.DYE)),
	ITEM_ETC_RECIPE("Recipe", "Etc", new AuctionConditionEtcType(EtcItemType.RECIPE)),
	ITEM_ETC_CRAFTING_INGREDIENTS("Crafting Ingredients", "Etc", new AuctionConditionEtcType(EtcItemType.MATERIAL)),
	ITEM_ETC_OTHER("Other Items", "Etc");
	
	private final String _name;
	private final String _category;
	private final List<AuctionCondition> _conditions = new ArrayList<>();
	
	private AuctionHouse(String name, String category)
	{
		_name = name;
		_category = category;
	}
	
	private AuctionHouse(String name, String category, AuctionCondition... conditions)
	{
		_name = name;
		_category = category;
		
		for (AuctionCondition cond : conditions)
		{
			_conditions.add(cond);
		}
	}
	
	public int getTopId()
	{
		return ordinal();
	}
	
	public String getTopName()
	{
		return _name;
	}
	
	public String getCategory()
	{
		return _category;
	}
	
	public List<AuctionCondition> getConditions()
	{
		return _conditions;
	}
	
	public static void generateEntrances(Map<Integer, AuctionHouseEntrance> rankings)
	{
		for (AuctionHouse rank : AuctionHouse.values())
		{
			rankings.put(rank.getTopId(), new AuctionHouseEntrance(rank.getTopId(), rank.getTopName(), rank.getCategory()));
		}
	}
	
	public static AuctionHouse getEntranceIdFromItem(Item item)
	{
		boolean found;
		for (AuctionHouse rank : AuctionHouse.values())
		{
			found = true;
			for (AuctionCondition cond : rank.getConditions())
			{
				if (!cond.checkCondition(item, rank))
				{
					found = false;
					break;
				}
			}
			
			if (found)
			{
				return rank;
			}
		}
		
		return ITEM_ETC_OTHER;
	}
}
