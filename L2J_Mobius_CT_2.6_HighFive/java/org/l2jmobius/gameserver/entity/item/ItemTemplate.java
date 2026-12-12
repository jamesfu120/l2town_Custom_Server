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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemGrade;
import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.item.holders.ExtractableProduct;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ActionType;
import org.l2jmobius.gameserver.entity.item.type.CrystalType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.ItemType;
import org.l2jmobius.gameserver.entity.item.type.MaterialType;
import org.l2jmobius.gameserver.mechanics.conditions.Condition;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.mechanics.stats.functions.AbstractFunction;
import org.l2jmobius.gameserver.mechanics.stats.functions.FuncTemplate;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class contains all information concerning an item such as weapons or armor.<br>
 * It serves as the base class for {@code Armor}, {@code EtcItem}, and {@code Weapon}.
 */
public abstract class ItemTemplate extends ListenersContainer
{
	protected static final Logger LOGGER = Logger.getLogger(ItemTemplate.class.getName());
	
	public static final int TYPE1_WEAPON_RING_EARRING_NECKLACE = 0;
	public static final int TYPE1_SHIELD_ARMOR = 1;
	public static final int TYPE1_ITEM_QUESTITEM_ADENA = 4;
	
	public static final int TYPE2_WEAPON = 0;
	public static final int TYPE2_SHIELD_ARMOR = 1;
	public static final int TYPE2_ACCESSORY = 2;
	public static final int TYPE2_QUEST = 3;
	public static final int TYPE2_MONEY = 4;
	public static final int TYPE2_OTHER = 5;
	
	private int _itemId;
	private int _displayId;
	private String _name;
	private String _icon;
	private int _weight;
	private boolean _stackable;
	private MaterialType _materialType;
	private CrystalType _crystalType;
	private int _equipReuseDelay;
	private int _duration;
	private long _time;
	private int _autoDestroyTime;
	private BodyPart _bodyPart;
	private int _referencePrice;
	private int _crystalCount;
	private boolean _sellable;
	private boolean _dropable;
	private boolean _destroyable;
	private boolean _tradeable;
	private boolean _depositable;
	private boolean _enchantable;
	private boolean _elementable;
	private boolean _questItem;
	private boolean _freightable;
	private boolean _allowSelfResurrection;
	private boolean _isOlyRestricted;
	private boolean _forNpc;
	private boolean _common;
	private boolean _heroItem;
	private boolean _pvpItem;
	private boolean _immediateEffect;
	private boolean _exImmediateEffect;
	private int _defaultEnchantLevel;
	private ActionType _defaultAction;
	
	protected int _type1; // Needed for item list (inventory).
	protected int _type2; // Different lists for armor, weapon, etc.
	protected Elementals[] _elementals = null;
	protected List<FuncTemplate> _funcTemplates;
	private Map<Stat, Double> _stats;
	private Map<Stat, Double> _mulStats;
	protected List<Condition> _preConditions;
	private SkillHolder[] _skillHolder;
	private SkillHolder _unequipSkill = null;
	
	private int _useSkillDisTime;
	protected int _reuseDelay;
	private int _sharedReuseGroup;
	
	/**
	 * Creates a new {@code ItemTemplate} using the provided statistics.<br>
	 * This constructor initializes the template with a specific {@code StatSet}.
	 * @param set The {@code StatSet} containing the item's attributes.
	 */
	protected ItemTemplate(StatSet set)
	{
		set(set);
	}
	
	/**
	 * Initializes the item properties from a {@code StatSet}.<br>
	 * This method populates all internal fields like IDs, names, and weights.<br>
	 * It also handles specific logic for quest items and depositable status.
	 * @param set The {@code StatSet} containing the data to apply.
	 */
	public void set(StatSet set)
	{
		_itemId = set.getInt("item_id");
		_displayId = set.getInt("displayId", _itemId);
		_name = set.getString("name");
		_icon = set.getString("icon", null);
		_weight = set.getInt("weight", 0);
		_materialType = set.getEnum("material", MaterialType.class, MaterialType.STEEL);
		_equipReuseDelay = set.getInt("equip_reuse_delay", 0) * 1000;
		_duration = set.getInt("duration", -1);
		_time = set.getInt("time", -1);
		_autoDestroyTime = set.getInt("auto_destroy_time", -1) * 1000;
		_bodyPart = BodyPart.fromName(set.getString("bodypart", "none"));
		_referencePrice = set.getInt("price", 0);
		_crystalType = set.getEnum("crystal_type", CrystalType.class, CrystalType.NONE);
		_crystalCount = set.getInt("crystal_count", 0);
		_stackable = set.getBoolean("is_stackable", false);
		_sellable = set.getBoolean("is_sellable", true);
		_dropable = set.getBoolean("is_dropable", true);
		_destroyable = set.getBoolean("is_destroyable", true);
		_tradeable = set.getBoolean("is_tradable", true);
		_questItem = set.getBoolean("is_questitem", false);
		_depositable = set.getBoolean("is_depositable", true);
		_elementable = set.getBoolean("element_enabled", false);
		_enchantable = set.getBoolean("enchant_enabled", false);
		_freightable = set.getBoolean("is_freightable", false);
		_allowSelfResurrection = set.getBoolean("allow_self_resurrection", false);
		_isOlyRestricted = set.getBoolean("is_oly_restricted", false);
		_forNpc = set.getBoolean("for_npc", false);
		_immediateEffect = set.getBoolean("immediate_effect", false);
		_exImmediateEffect = set.getBoolean("ex_immediate_effect", false);
		_defaultAction = set.getEnum("default_action", ActionType.class, ActionType.NONE);
		_useSkillDisTime = set.getInt("useSkillDisTime", 0);
		_defaultEnchantLevel = set.getInt("enchanted", 0);
		_reuseDelay = set.getInt("reuse_delay", 0);
		_sharedReuseGroup = set.getInt("shared_reuse_group", 0);
		
		String skills = set.getString("item_skill", null);
		if (skills != null)
		{
			final String[] skillsSplit = skills.split(";");
			_skillHolder = new SkillHolder[skillsSplit.length];
			int used = 0;
			for (String element : skillsSplit)
			{
				try
				{
					final String[] skillSplit = element.split("-");
					final int id = Integer.parseInt(skillSplit[0]);
					if (id == 0)
					{
						LOGGER.info("Ignoring item_skill(" + element + ") for item " + this + ". Skill id is 0!");
						continue;
					}
					
					final int level = Integer.parseInt(skillSplit[1]);
					if (level == 0)
					{
						LOGGER.info("Ignoring item_skill(" + element + ") for item " + this + ". Skill level is 0!");
						continue;
					}
					
					_skillHolder[used] = new SkillHolder(id, level);
					++used;
				}
				catch (Exception e)
				{
					LOGGER.warning("Failed to parse item_skill(" + element + ") for item " + this + "! Format: SkillId0-SkillLevel0[;SkillIdN-SkillLevelN]");
				}
			}
			
			// this is only loading? just don't leave a null or use a collection?
			if (used != _skillHolder.length)
			{
				final SkillHolder[] skillHolder = new SkillHolder[used];
				System.arraycopy(_skillHolder, 0, skillHolder, 0, used);
				_skillHolder = skillHolder;
			}
		}
		
		skills = set.getString("unequip_skill", null);
		if (skills != null)
		{
			final String[] info = skills.split("-");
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
					LOGGER.info("Could not parse " + skills + " in weapon unequip skills! item " + this);
				}
				
				if ((id > 0) && (level > 0))
				{
					_unequipSkill = new SkillHolder(id, level);
				}
			}
		}
		
		_common = ((_itemId >= 11605) && (_itemId <= 12361));
		_heroItem = ((_itemId >= 6611) && (_itemId <= 6621)) || ((_itemId >= 9388) && (_itemId <= 9390)) || (_itemId == 6842);
		_pvpItem = ((_itemId >= 10667) && (_itemId <= 10835)) || ((_itemId >= 12852) && (_itemId <= 12977)) || ((_itemId >= 14363) && (_itemId <= 14525)) || (_itemId == 14528) || (_itemId == 14529) || (_itemId == 14558) || ((_itemId >= 15913) && (_itemId <= 16024)) || ((_itemId >= 16134) && (_itemId <= 16147)) || (_itemId == 16149) || (_itemId == 16151) || (_itemId == 16153) || (_itemId == 16155) || (_itemId == 16157) || (_itemId == 16159) || ((_itemId >= 16168) && (_itemId <= 16176)) || ((_itemId >= 16179) && (_itemId <= 16220)) || ((_itemId >= 21932) && (_itemId <= 21934)) || (_itemId == 21938) || ((_itemId >= 21952) && (_itemId <= 21954)) || (_itemId == 21958) || ((_itemId >= 21970) && (_itemId <= 21972));
	}
	
	/**
	 * Returns the itemType.
	 * @return Enum
	 */
	public abstract ItemType getItemType();
	
	/**
	 * Checks if the item is an {@code Etc} type.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the item is an {@code Etc} item, otherwise {@code false}.
	 */
	public boolean isEtcItem()
	{
		return false;
	}
	
	/**
	 * Checks if the item is an armor type.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the item is armor, otherwise {@code false}.
	 */
	public boolean isArmor()
	{
		return false;
	}
	
	/**
	 * Checks if the item is a weapon.<br>
	 * This method returns {@code false} for all items currently.
	 * @return {@code true} if the item is a weapon, otherwise {@code false}.
	 */
	public boolean isWeapon()
	{
		return false;
	}
	
	/**
	 * Checks if the item is classified as a magic weapon.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the item is a magic weapon, otherwise {@code false}.
	 */
	public boolean isMagicWeapon()
	{
		return false;
	}
	
	/**
	 * Retrieves the reuse delay for this equipment.<br>
	 * This value determines how long a player must wait before reusing the item.
	 * @return The reuse delay as an {@code int}.
	 */
	public int getEquipReuseDelay()
	{
		return _equipReuseDelay;
	}
	
	/**
	 * Retrieves the total duration of the item.<br>
	 * This value represents how long the effect lasts in seconds.
	 * @return The duration as an {@code int}.
	 */
	public int getDuration()
	{
		return _duration;
	}
	
	/**
	 * Retrieves the current time value of the item.<br>
	 * This value is stored in the internal {@code _time} field.
	 * @return The current time as a {@code long}.
	 */
	public long getTime()
	{
		return _time;
	}
	
	/**
	 * Returns the time in seconds before an item automatically destroys.<br>
	 * This value determines how long the item remains active.
	 * @return The auto destroy time as an {@code int}.
	 */
	public int getAutoDestroyTime()
	{
		return _autoDestroyTime;
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value corresponds to the internal ID used by the system.
	 * @return The {@code int} ID of the item.
	 */
	public int getId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the unique identifier used for display purposes.<br>
	 * This ID is different from the internal database ID.
	 * @return the {@code int} value of the display ID.
	 */
	public int getDisplayId()
	{
		return _displayId;
	}
	
	public abstract int getItemMask();
	
	/**
	 * Retrieves the material type of this item.<br>
	 * This value determines how the item behaves as a crafting material.
	 * @return the {@code MaterialType} of the item.
	 */
	public MaterialType getMaterialType()
	{
		return _materialType;
	}
	
	/**
	 * Retrieves the secondary type of the item.<br>
	 * This value is used to categorize items into specific groups.
	 * @return the {@code int} value representing the second item type.
	 */
	public int getType2()
	{
		return _type2;
	}
	
	/**
	 * Retrieves the weight of the item.<br>
	 * This value represents how heavy the item is in the game world.
	 * @return The weight as an {@code int}.
	 */
	public int getWeight()
	{
		return _weight;
	}
	
	/**
	 * Checks if the item can be used to create crystals.<br>
	 * This returns {@code true} only if a valid {@code CrystalType} is assigned.<br>
	 * It also requires the {@code crystalCount} to be greater than {@code 0}.
	 * @return {@code true} if the item is crystallizable, {@code false} otherwise.
	 */
	public boolean isCrystallizable()
	{
		return (_crystalType != CrystalType.NONE) && (_crystalCount > 0);
	}
	
	/**
	 * Retrieves the grade of the item.<br>
	 * This method returns the {@code ItemGrade} based on the internal crystal type.
	 * @return the current {@code ItemGrade} of this item.
	 */
	public ItemGrade getItemGrade()
	{
		return ItemGrade.valueOf(_crystalType);
	}
	
	/**
	 * Retrieves the crystal type associated with this item.
	 * @return the {@code CrystalType} of the item.
	 */
	public CrystalType getCrystalType()
	{
		return _crystalType;
	}
	
	/**
	 * Retrieves the unique identifier for the crystal type.<br>
	 * This value is obtained from the {@code CrystalType} associated with this item.
	 * @return The {@code int} ID of the crystal.
	 */
	public int getCrystalItemId()
	{
		return _crystalType.getCrystalId();
	}
	
	/**
	 * Retrieves the simplified crystal type for this item.<br>
	 * It maps specific high-level types like {@code S80} or {@code R95} to their base categories.
	 * @return The simplified {@code CrystalType}.
	 */
	public CrystalType getCrystalTypePlus()
	{
		switch (_crystalType)
		{
			case S80:
			case S84:
			{
				return CrystalType.S;
			}
			default:
			{
				return _crystalType;
			}
		}
	}
	
	/**
	 * Retrieves the total number of crystals associated with this item.
	 * @return the current {@code crystalCount} as an {@code int}.
	 */
	public int getCrystalCount()
	{
		return _crystalCount;
	}
	
	/**
	 * Calculates the total crystal count for an item based on its enchantment level.<br>
	 * This method applies specific bonuses depending on the item type and {@code enchantLevel}.<br>
	 * It returns the base {@code _crystalCount} plus any applicable bonuses.
	 * @param enchantLevel The current enchantment level of the item.
	 * @return The total calculated crystal count as an {@code int}.
	 */
	public int getCrystalCount(int enchantLevel)
	{
		if (enchantLevel > 3)
		{
			switch (_type2)
			{
				case TYPE2_SHIELD_ARMOR:
				case TYPE2_ACCESSORY:
				{
					return _crystalCount + (_crystalType.getCrystalEnchantBonusArmor() * ((3 * enchantLevel) - 6));
				}
				case TYPE2_WEAPON:
				{
					return _crystalCount + (_crystalType.getCrystalEnchantBonusWeapon() * ((2 * enchantLevel) - 3));
				}
				default:
				{
					return _crystalCount;
				}
			}
		}
		
		if (enchantLevel <= 0)
		{
			return _crystalCount;
		}
		
		switch (_type2)
		{
			case TYPE2_SHIELD_ARMOR:
			case TYPE2_ACCESSORY:
			{
				return _crystalCount + (_crystalType.getCrystalEnchantBonusArmor() * enchantLevel);
			}
			case TYPE2_WEAPON:
			{
				return _crystalCount + (_crystalType.getCrystalEnchantBonusWeapon() * enchantLevel);
			}
			default:
			{
				return _crystalCount;
			}
		}
	}
	
	/**
	 * Retrieves the display name of the item.
	 * @return The {@code String} name of the item.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the array of {@code Elementals} associated with this item.
	 * @return an array of {@code Elementals} objects.
	 */
	public Elementals[] getElementals()
	{
		return _elementals;
	}
	
	/**
	 * Retrieves a specific elemental based on its attribute.<br>
	 * This method searches through the list of elementals.<br>
	 * It returns the first matching {@code Elementals} object found.
	 * @param attribute The byte value representing the desired attribute.
	 * @return The matching {@code Elementals} object, or {@code null} if no match exists.
	 */
	public Elementals getElemental(byte attribute)
	{
		for (Elementals elm : _elementals)
		{
			if (elm.getElement() == attribute)
			{
				return elm;
			}
		}
		
		return null;
	}
	
	/**
	 * Sets the elemental properties for this item.<br>
	 * If an elemental with the same attribute already exists, its value is updated.<br>
	 * Otherwise, a new elemental is added to the collection.
	 * @param element The {@code Elementals} object to set or update.
	 */
	public void setElementals(Elementals element)
	{
		if (_elementals == null)
		{
			_elementals = new Elementals[1];
			_elementals[0] = element;
		}
		else
		{
			Elementals elm = getElemental(element.getElement());
			if (elm != null)
			{
				elm.setValue(element.getValue());
			}
			else
			{
				elm = element;
				final Elementals[] array = new Elementals[_elementals.length + 1];
				System.arraycopy(_elementals, 0, array, 0, _elementals.length);
				array[_elementals.length] = elm;
				_elementals = array;
			}
		}
	}
	
	/**
	 * Retrieves the body part associated with this item.<br>
	 * This indicates where on the character the item is equipped.
	 * @return the {@code BodyPart} of the item.
	 */
	public BodyPart getBodyPart()
	{
		return _bodyPart;
	}
	
	/**
	 * Retrieves the primary type identifier for this item.<br>
	 * This value corresponds to the {@code type1} field in the database.
	 * @return The integer value of the item's primary type.
	 */
	public int getType1()
	{
		return _type1;
	}
	
	/**
	 * Checks if this item can be stacked.<br>
	 * Returns {@code true} if multiple units of the item can occupy a single slot.<br>
	 * Returns {@code false} if each unit must occupy its own slot.
	 * @return the stackable status of the item.
	 */
	public boolean isStackable()
	{
		return _stackable;
	}
	
	/**
	 * Checks if the item can be equipped by a character.<br>
	 * This returns {@code true} if the item has a valid body part and is not an {@code EtcItemType}.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the item is equipable, {@code false} otherwise.
	 */
	public boolean isEquipable()
	{
		return (_bodyPart != BodyPart.NONE) && !(getItemType() instanceof EtcItemType);
	}
	
	/**
	 * Retrieves the base price of the item.<br>
	 * This value represents the standard market cost for this specific item.
	 * @return The reference price as an {@code int}.
	 */
	public int getReferencePrice()
	{
		return _referencePrice;
	}
	
	/**
	 * Checks if the item can be sold.<br>
	 * Returns {@code true} if it is sellable, and {@code false} otherwise.
	 * @return a boolean value indicating sellability.
	 */
	public boolean isSellable()
	{
		return _sellable;
	}
	
	/**
	 * Checks if the item can be dropped by a player.
	 * @return {@code true} if the item is dropable, {@code false} otherwise.
	 */
	public boolean isDropable()
	{
		return _dropable;
	}
	
	/**
	 * Checks if the item can be destroyed.<br>
	 * Returns {@code true} if the item is destroyable.<br>
	 * Returns {@code false} if the item cannot be destroyed.
	 * @return a boolean indicating if the item is destroyable
	 */
	public boolean isDestroyable()
	{
		return _destroyable;
	}
	
	/**
	 * Checks if the item can be traded.<br>
	 * Returns {@code true} if trading is allowed.<br>
	 * Returns {@code false} if trading is restricted.
	 * @return a boolean indicating tradeability.
	 */
	public boolean isTradeable()
	{
		return _tradeable;
	}
	
	/**
	 * Checks if the item can be deposited.<br>
	 * Returns {@code true} if it is depositable, otherwise returns {@code false}.
	 * @return a boolean indicating if the item is depositable.
	 */
	public boolean isDepositable()
	{
		return _depositable;
	}
	
	/**
	 * Checks if the item can be enchanted.<br>
	 * This method verifies that the item is not on the {@code PlayerConfig.ENCHANT_BLACKLIST}.<br>
	 * It also checks the internal {@code _enchantable} flag.
	 * @return {@code true} if the item can be enchanted, {@code false} otherwise.
	 */
	public boolean isEnchantable()
	{
		return (Arrays.binarySearch(PlayerConfig.ENCHANT_BLACKLIST, _itemId) < 0) && _enchantable;
	}
	
	/**
	 * Checks if the item can be affected by elemental properties.<br>
	 * Returns {@code true} if the item is elementable.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean indicating if the item is elementable.
	 */
	public boolean isElementable()
	{
		return _elementable;
	}
	
	/**
	 * Checks if the item is classified as a common item.
	 * @return {@code true} if the item is common, {@code false} otherwise.
	 */
	public boolean isCommon()
	{
		return _common;
	}
	
	/**
	 * Checks if the item is classified as a hero item.
	 * @return {@code true} if it is a hero item, {@code false} otherwise.
	 */
	public boolean isHeroItem()
	{
		return _heroItem;
	}
	
	/**
	 * Checks if the item is designated for Player vs Player combat.
	 * @return {@code true} if it is a PvP item, {@code false} otherwise.
	 */
	public boolean isPvpItem()
	{
		return _pvpItem;
	}
	
	/**
	 * Checks if the item is a potion.<br>
	 * This method returns {@code true} if the item type matches {@code EtcItemType.POTION}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if this is a potion, {@code false} otherwise.
	 */
	public boolean isPotion()
	{
		return getItemType() == EtcItemType.POTION;
	}
	
	/**
	 * Checks if the item is an elixir.<br>
	 * This method returns {@code true} if the item type matches {@code EtcItemType.ELIXIR}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if this is an elixir, {@code false} otherwise.
	 */
	public boolean isElixir()
	{
		return getItemType() == EtcItemType.ELIXIR;
	}
	
	/**
	 * Checks if the item is a scroll.<br>
	 * This method returns {@code true} if the item type matches {@code EtcItemType.SCROLL}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the item is a scroll, {@code false} otherwise.
	 */
	public boolean isScroll()
	{
		return getItemType() == EtcItemType.SCROLL;
	}
	
	/**
	 * Retrieves the list of active stat functions for a specific item and creature.<br>
	 * This method processes all registered templates to generate applicable {@code AbstractFunction} objects.<br>
	 * It returns an empty list if no templates are available or if no functions are generated.
	 * @param item The {@code Item} instance being evaluated.
	 * @param creature The {@code Creature} entity interacting with the item.
	 * @return A {@code List} of {@code AbstractFunction} objects that apply to this interaction.
	 */
	public List<AbstractFunction> getStatFuncs(Item item, Creature creature)
	{
		if ((_funcTemplates == null) || _funcTemplates.isEmpty())
		{
			return Collections.<AbstractFunction> emptyList();
		}
		
		final List<AbstractFunction> funcs = new ArrayList<>(_funcTemplates.size());
		for (FuncTemplate t : _funcTemplates)
		{
			final AbstractFunction f = t.getFunc(creature, creature, item, item);
			if (f != null)
			{
				funcs.add(f);
			}
		}
		
		return funcs;
	}
	
	/**
	 * Stores an additive stat value provided by this item template.<br>
	 * Weapon values replace the wielder base stat while armor values are summed over the paperdoll.
	 * @param stat The {@code Stat} the value belongs to.
	 * @param value The value to store.
	 */
	public void addStats(Stat stat, double value)
	{
		if (_stats == null)
		{
			_stats = new EnumMap<>(Stat.class);
		}
		
		_stats.put(stat, Double.valueOf(value));
	}
	
	/**
	 * Retrieves the additive value this item template provides for a specific stat.
	 * @param stat The {@code Stat} to look up.
	 * @param defaultValue The value returned when the stat is not present.
	 * @return The stored value or the {@code defaultValue}.
	 */
	public double getStats(Stat stat, double defaultValue)
	{
		if (_stats == null)
		{
			return defaultValue;
		}
		
		final Double value = _stats.get(stat);
		return value != null ? value.doubleValue() : defaultValue;
	}
	
	/**
	 * Stores a multiplied stat value provided by this item template.
	 * @param stat The {@code Stat} the multiplier belongs to.
	 * @param value The multiplier to store.
	 */
	public void addMulStats(Stat stat, double value)
	{
		if (_mulStats == null)
		{
			_mulStats = new EnumMap<>(Stat.class);
		}
		
		_mulStats.put(stat, Double.valueOf(value));
	}
	
	/**
	 * Retrieves the multiplier this item template provides for a specific stat.
	 * @param stat The {@code Stat} to look up.
	 * @param defaultValue The value returned when the stat is not present.
	 * @return The stored multiplier or the {@code defaultValue}.
	 */
	public double getMulStats(Stat stat, double defaultValue)
	{
		if (_mulStats == null)
		{
			return defaultValue;
		}
		
		final Double value = _mulStats.get(stat);
		return value != null ? value.doubleValue() : defaultValue;
	}
	
	/**
	 * Checks if the item contains a specific function template.<br>
	 * It iterates through all registered templates to find a match.
	 * @param functionClass The {@code Class} of the {@code AbstractFunction} to search for.
	 * @return {@code true} if the class is found, otherwise {@code false}.
	 */
	public boolean hasFunction(Class<? extends AbstractFunction> functionClass)
	{
		if ((_funcTemplates == null) || _funcTemplates.isEmpty())
		{
			return false;
		}
		
		for (FuncTemplate template : _funcTemplates)
		{
			if (template.getClass().equals(functionClass))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Applies the stats from a {@code FuncTemplate} to this item.<br>
	 * It updates the elementals based on specific stat types.<br>
	 * The template is also added to the internal list of templates.
	 * @param f The {@code FuncTemplate} to apply and store.
	 */
	public void attach(FuncTemplate f)
	{
		switch (f.getStat())
		{
			case FIRE_RES:
			case FIRE_POWER:
			{
				setElementals(new Elementals(Elementals.FIRE, (int) f.getValue()));
				break;
			}
			case WATER_RES:
			case WATER_POWER:
			{
				setElementals(new Elementals(Elementals.WATER, (int) f.getValue()));
				break;
			}
			case WIND_RES:
			case WIND_POWER:
			{
				setElementals(new Elementals(Elementals.WIND, (int) f.getValue()));
				break;
			}
			case EARTH_RES:
			case EARTH_POWER:
			{
				setElementals(new Elementals(Elementals.EARTH, (int) f.getValue()));
				break;
			}
			case HOLY_RES:
			case HOLY_POWER:
			{
				setElementals(new Elementals(Elementals.HOLY, (int) f.getValue()));
				break;
			}
			case DARK_RES:
			case DARK_POWER:
			{
				setElementals(new Elementals(Elementals.DARK, (int) f.getValue()));
				break;
			}
		}
		
		if (_funcTemplates == null)
		{
			_funcTemplates = new ArrayList<>(1);
		}
		
		_funcTemplates.add(f);
	}
	
	/**
	 * Adds a new condition to the list of required pre-conditions.<br>
	 * This method ensures that the {@code Condition} is not added multiple times.
	 * @param c The {@code Condition} to attach.
	 */
	public void attach(Condition c)
	{
		if (_preConditions == null)
		{
			_preConditions = new ArrayList<>(1);
		}
		
		if (!_preConditions.contains(c))
		{
			_preConditions.add(c);
		}
	}
	
	/**
	 * Checks if the item contains any skills.<br>
	 * Returns {@code true} if the internal skill list is not {@code null}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the item has skills, {@code false} otherwise.
	 */
	public boolean hasSkills()
	{
		return _skillHolder != null;
	}
	
	/**
	 * Retrieves the skill holder associated with this item.<br>
	 * This method returns the {@code SkillHolder} object if it exists.
	 * @return an array of {@code SkillHolder} objects.
	 */
	public SkillHolder[] getSkills()
	{
		return _skillHolder;
	}
	
	/**
	 * Retrieves the skill associated with unequipping this item.<br>
	 * It returns {@code null} if no such skill is defined.
	 * @return The {@code Skill} object or {@code null}.
	 */
	public Skill getUnequipSkill()
	{
		return _unequipSkill == null ? null : _unequipSkill.getSkill();
	}
	
	/**
	 * Checks if a {@code Creature} can use or equip the item based on various restrictions.<br>
	 * This method validates GM permissions, Olympiad rules, event restrictions, and custom conditions.
	 * @param creature The {@code Creature} attempting to perform the action.
	 * @param object The {@code WorldObject} associated with the item.
	 * @param sendMessage Whether to send a descriptive message to the player if a condition fails.
	 * @return {@code true} if all conditions are met, {@code false} otherwise.
	 */
	public boolean checkCondition(Creature creature, WorldObject object, boolean sendMessage)
	{
		if (creature.isGM() && !GeneralConfig.GM_ITEM_RESTRICTION)
		{
			return true;
		}
		
		// Don't allow hero equipment and restricted items during Olympiad.
		if ((isOlyRestrictedItem() || _heroItem) && creature.isPlayer() && creature.asPlayer().isInOlympiadMode())
		{
			if (isEquipable())
			{
				creature.sendPacket(SystemMessageId.YOU_CANNOT_EQUIP_THAT_ITEM_IN_A_GRAND_OLYMPIAD_MATCH);
			}
			else
			{
				creature.sendPacket(SystemMessageId.YOU_CANNOT_USE_THAT_ITEM_IN_A_GRAND_OLYMPIAD_MATCH);
			}
			
			return false;
		}
		
		if (!isConditionAttached())
		{
			return true;
		}
		
		final Creature target = object.isCreature() ? object.asCreature() : null;
		for (Condition preCondition : _preConditions)
		{
			if (preCondition == null)
			{
				continue;
			}
			
			if (!preCondition.test(creature, target, null, null))
			{
				if (creature.isSummon())
				{
					creature.sendPacket(SystemMessageId.THIS_PET_CANNOT_USE_THIS_ITEM);
					return false;
				}
				
				if (sendMessage)
				{
					final String msg = preCondition.getMessage();
					final int msgId = preCondition.getMessageId();
					if (msg != null)
					{
						creature.sendMessage(msg);
					}
					else if (msgId != 0)
					{
						final SystemMessage sm = new SystemMessage(msgId);
						if (preCondition.isAddName())
						{
							sm.addItemName(_itemId);
						}
						
						creature.sendPacket(sm);
					}
				}
				
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if there are any pre-conditions attached to this item.<br>
	 * It returns {@code true} if the {@code _preConditions} list is not {@code null} and contains items.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if conditions exist, {@code false} otherwise.
	 */
	public boolean isConditionAttached()
	{
		return (_preConditions != null) && !_preConditions.isEmpty();
	}
	
	/**
	 * Checks if the item is designated as a quest item.
	 * @return {@code true} if it is a quest item, {@code false} otherwise.
	 */
	public boolean isQuestItem()
	{
		return _questItem;
	}
	
	/**
	 * Checks if the item can be transported as freight.
	 * @return {@code true} if the item is freightable, {@code false} otherwise.
	 */
	public boolean isFreightable()
	{
		return _freightable;
	}
	
	/**
	 * Checks if the item allows for self-resurrection.
	 * @return {@code true} if resurrection is allowed, {@code false} otherwise.
	 */
	public boolean isAllowSelfResurrection()
	{
		return _allowSelfResurrection;
	}
	
	/**
	 * Checks if the item is restricted during an Olympiad.<br>
	 * This method returns {@code true} if the item is marked as restricted in the configuration.<br>
	 * It also checks the global restriction flag for this specific item type.
	 * @return {@code true} if the item cannot be used or traded in an Olympiad, {@code false} otherwise.
	 */
	public boolean isOlyRestrictedItem()
	{
		return _isOlyRestricted || OlympiadConfig.LIST_OLY_RESTRICTED_ITEMS.contains(_itemId);
	}
	
	/**
	 * Checks if this item is intended for NPC use.<br>
	 * Returns {@code true} if the item is for NPCs.<br>
	 * Returns {@code false} if it is not.
	 * @return a boolean value indicating if the item is for an NPC.
	 */
	public boolean isForNpc()
	{
		return _forNpc;
	}
	
	/**
	 * Checks if the item has an immediate effect.<br>
	 * This value determines if the effect triggers instantly.
	 * @return {@code true} if the effect is immediate, {@code false} otherwise.
	 */
	public boolean hasExImmediateEffect()
	{
		return _exImmediateEffect;
	}
	
	/**
	 * Checks if the item has an immediate effect.<br>
	 * This determines if the effect happens instantly upon use.
	 * @return {@code true} if the effect is immediate, {@code false} otherwise.
	 */
	public boolean hasImmediateEffect()
	{
		return _immediateEffect;
	}
	
	/**
	 * Retrieves the default action for this item.<br>
	 * This value is used when no specific action is defined.
	 * @return the {@code ActionType} of the default action
	 */
	public ActionType getDefaultAction()
	{
		return _defaultAction;
	}
	
	/**
	 * Returns the skill cooldown time for this item.<br>
	 * This value determines how long a player must wait before using a skill again.
	 * @return The cooldown time as an {@code int}.
	 */
	public int useSkillDisTime()
	{
		return _useSkillDisTime;
	}
	
	/**
	 * Gets the reuse delay for this item.<br>
	 * This value determines how long a player must wait before using the item again.
	 * @return The reuse delay as an {@code int}.
	 */
	public int getReuseDelay()
	{
		return _reuseDelay;
	}
	
	/**
	 * Retrieves the shared reuse group for this item.<br>
	 * This value determines how the item behaves during reuse actions.
	 * @return the {@code int} value of the shared reuse group.
	 */
	public int getSharedReuseGroup()
	{
		return _sharedReuseGroup;
	}
	
	/**
	 * Retrieves the icon associated with this item.
	 * @return The {@code String} representing the icon.
	 */
	public String getIcon()
	{
		return _icon;
	}
	
	/**
	 * Retrieves the default enchantment level for this item.<br>
	 * This value is used when no specific level is defined.
	 * @return The default enchantment level as an {@code int}.
	 */
	public int getDefaultEnchantLevel()
	{
		return _defaultEnchantLevel;
	}
	
	/**
	 * Checks if the item is a pet collar.<br>
	 * This method returns {@code true} if the item type matches {@code EtcItemType.PET_COLLAR}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the item is a pet collar, {@code false} otherwise.
	 */
	public boolean isPetItem()
	{
		return getItemType() == EtcItemType.PET_COLLAR;
	}
	
	/**
	 * Adds a new {@code ExtractableProduct} to the list of items.<br>
	 * This method registers an item that can be extracted from another object.
	 * @param extractableProduct The {@code ExtractableProduct} to add.
	 */
	public void addCapsuledItem(ExtractableProduct extractableProduct)
	{
	}
	
	/**
	 * Retrieves the skill associated with the 4th enchantment level.<br>
	 * This method currently returns {@code null}.
	 * @return the {@code Skill} object or {@code null} if no skill is defined.
	 */
	public Skill getEnchant4Skill()
	{
		return null;
	}
	
	public boolean isJewel()
	{
		return (_bodyPart == BodyPart.LR_FINGER) || (_bodyPart == BodyPart.LR_EAR) || (_bodyPart == BodyPart.NECK);
	}
	
	public double getValueFromStatFunc(Player activeChar, Item item, String stat, String order)
	{
		try
		{
			double value = 0;
			for (FuncTemplate t : _funcTemplates)
			{
				if (!t.getStat().getValue().equalsIgnoreCase(stat))
				{
					continue;
				}
				
				if (t.getOrder() != Integer.decode(order))
				{
					continue;
				}
				
				value = t.getValue();
				break;
			}
			
			for (FuncTemplate t : _funcTemplates)
			{
				if (!t.getStat().getValue().equalsIgnoreCase(stat))
				{
					continue;
				}
				
				if (!t.getClass().getSimpleName().equalsIgnoreCase("FuncEnchant"))
				{
					continue;
				}
				
				AbstractFunction func = t.getFunc(activeChar, activeChar, item, activeChar);
				if (func == null)
				{
					continue;
				}
				
				double env = func.calc(activeChar, activeChar, null, value);
				return value + env;
			}
		}
		catch (NumberFormatException e)
		{
		}
		
		return 0;
	}
	
	/**
	 * Returns a string representation of the item.<br>
	 * This includes the name and the {@code _itemId}.
	 * @return A formatted string containing the name and ID.
	 */
	@Override
	public String toString()
	{
		return StringUtil.concat(_name, "(", String.valueOf(_itemId), ")");
	}
}
