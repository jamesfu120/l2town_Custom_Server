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
package org.l2jmobius.gameserver.entity.item.instance;

import static org.l2jmobius.gameserver.entity.itemcontainer.Inventory.ADENA_ID;
import static org.l2jmobius.gameserver.entity.itemcontainer.Inventory.MAX_ADENA;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.custom.TransmogConfig;
import org.l2jmobius.gameserver.data.xml.EnchantItemOptionsData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.OptionData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.WorldRegion;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.Armor;
import org.l2jmobius.gameserver.entity.item.EtcItem;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.holders.DropProtection;
import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.ItemType;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.IdManager;
import org.l2jmobius.gameserver.managers.ItemsOnGroundManager;
import org.l2jmobius.gameserver.managers.MercTicketManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerAugment;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.inventory.OnPlayerItemDrop;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.inventory.OnPlayerItemPickup;
import org.l2jmobius.gameserver.mechanics.events.holders.item.OnItemBypassEvent;
import org.l2jmobius.gameserver.mechanics.events.holders.item.OnItemTalk;
import org.l2jmobius.gameserver.mechanics.options.Augmentation;
import org.l2jmobius.gameserver.mechanics.options.EnchantOptions;
import org.l2jmobius.gameserver.mechanics.options.Options;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.stats.functions.AbstractFunction;
import org.l2jmobius.gameserver.mechanics.variables.ItemVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.DropItem;
import org.l2jmobius.gameserver.network.serverpackets.GetItem;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SpawnItem;
import org.l2jmobius.gameserver.network.serverpackets.StatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.taskmanagers.ItemLifeTimeTaskManager;
import org.l2jmobius.gameserver.taskmanagers.ItemManaTaskManager;
import org.l2jmobius.gameserver.util.GMAudit;

/**
 * This class represents an individual instance of an item within the game world.<br>
 * It manages all properties, behaviors, and state changes for items held by players or dropped on the ground.
 */
public class Item extends WorldObject
{
	private static final Logger LOGGER = Logger.getLogger(Item.class.getName());
	private static final Logger LOG_ITEMS = Logger.getLogger("item");
	
	/** Owner */
	private int _ownerId;
	private Player _owner;
	
	/** ID of who dropped the item last, used for knownlist */
	private int _dropperObjectId = 0;
	
	/** Quantity of the item */
	private long _count;
	/** Initial Quantity of the item */
	private long _initCount;
	/** Remaining time (in miliseconds) */
	private long _time;
	/** Quantity of the item can decrease */
	private boolean _decrease = false;
	
	/** ID of the item */
	private final int _itemId;
	
	/** ItemTemplate associated to the item */
	private final ItemTemplate _itemTemplate;
	
	/** Location of the item : Inventory, PaperDoll, WareHouse */
	private ItemLocation _loc;
	
	/** Slot where item is stored : Paperdoll slot, inventory order ... */
	private int _locData;
	
	/** Level of enchantment of the item */
	private int _enchantLevel;
	
	/** Wear Item */
	private boolean _wear;
	
	/** Augmented Item */
	private Augmentation _augmentation = null;
	
	/** Shadow item */
	private int _mana = -1;
	private boolean _consumingMana = false;
	
	/** Custom item types (used loto, race tickets) */
	private int _type1;
	private int _type2;
	
	private long _dropTime;
	
	private boolean _published = false;
	
	private boolean _protected;
	
	public static final int UNCHANGED = 0;
	public static final int ADDED = 1;
	public static final int REMOVED = 3;
	public static final int MODIFIED = 2;
	
	// @formatter:off
	public static final int[] DEFAULT_ENCHANT_OPTIONS = { 0, 0, 0 };
	// @formatter:on
	
	private int _lastChange = 2; // 1 ??, 2 modified, 3 removed
	private boolean _existsInDb; // If a record exists in DB.
	private boolean _storedInDb; // If DB data is up-to-date.
	
	private final ReentrantLock _dbLock = new ReentrantLock();
	
	private Elementals[] _elementals = null;
	
	private ScheduledFuture<?> _itemLootShedule = null;
	
	private final DropProtection _dropProtection = new DropProtection();
	
	private int _shotsMask = 0;
	
	private final List<Options> _enchantOptions = new ArrayList<>();
	
	/**
	 * Creates a new {@code Item} instance using specific IDs.<br>
	 * This constructor initializes the item properties from the template data.<br>
	 * It validates that the provided {@code itemId} is valid.
	 * @param objectId The unique identifier for the object in the world.
	 * @param itemId The unique identifier for the item type.
	 */
	public Item(int objectId, int itemId)
	{
		super(objectId);
		setInstanceType(InstanceType.Item);
		_itemId = itemId;
		_itemTemplate = ItemData.getInstance().getTemplate(itemId);
		if ((_itemId == 0) || (_itemTemplate == null))
		{
			throw new IllegalArgumentException();
		}
		
		super.setName(_itemTemplate.getName());
		setCount(1);
		_loc = ItemLocation.VOID;
		_type1 = 0;
		_type2 = 0;
		_dropTime = 0;
		_mana = _itemTemplate.getDuration();
		final long time = _itemTemplate.getTime();
		_time = time == -1 ? -1 : System.currentTimeMillis() + (time * 60 * 1000);
		_enchantLevel = 0;
		scheduleLifeTimeTask();
	}
	
	/**
	 * Creates a new instance of an {@code Item}.<br>
	 * This constructor initializes the item using a specific template.<br>
	 * It sets the name, location, and lifetime based on the provided data.
	 * @param objectId The unique identifier for this specific object.
	 * @param itemTemplate The {@code ItemTemplate} containing the base properties of the item.
	 */
	public Item(int objectId, ItemTemplate itemTemplate)
	{
		super(objectId);
		setInstanceType(InstanceType.Item);
		_itemId = itemTemplate.getId();
		_itemTemplate = itemTemplate;
		if (_itemId == 0)
		{
			throw new IllegalArgumentException();
		}
		
		super.setName(_itemTemplate.getName());
		setCount(1);
		_loc = ItemLocation.VOID;
		_mana = _itemTemplate.getDuration();
		final long time = _itemTemplate.getTime();
		_time = time == -1 ? -1 : System.currentTimeMillis() + (time * 60 * 1000);
		scheduleLifeTimeTask();
	}
	
	/**
	 * Creates a new {@code Item} instance using the next available unique ID.<br>
	 * This constructor automatically generates an {@code objectId}.
	 * @param itemId The unique identifier for the item type.
	 */
	public Item(int itemId)
	{
		this(IdManager.getInstance().getNextId(), itemId);
	}
	
	/**
	 * Allows a {@code Creature} to pick up this item.<br>
	 * This method handles the removal of the item from the world.<br>
	 * It also clears any active multisell states for players.<br>
	 * Finally, it notifies relevant scripts and systems.
	 * @param creature The {@code Creature} picking up the item.
	 */
	public void pickupMe(Creature creature)
	{
		final WorldRegion oldregion = getWorldRegion();
		
		// Create a server->client GetItem packet to pick up the Item.
		creature.broadcastPacket(new GetItem(this, creature.getObjectId()));
		
		synchronized (this)
		{
			setSpawned(false);
		}
		
		// If this item is a mercenary ticket, remove the spawns!
		
		if (MercTicketManager.getInstance().getTicketCastleId(_itemId) > 0)
		{
			MercTicketManager.getInstance().removeTicket(this);
			ItemsOnGroundManager.getInstance().removeObject(this);
		}
		
		// Outside of synchronized to avoid deadlocks.
		// Remove the Item from the world.
		World.removeVisibleObject(this, oldregion);
		setWorldRegion(null);
		
		// Notify to scripts
		if (creature.isPlayer())
		{
			final ItemTemplate template = getTemplate();
			if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_PICKUP, template))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemPickup(creature.asPlayer(), this), template);
			}
			else
			{
				final Player creaturePlayer = creature.asPlayer();
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_PICKUP, creaturePlayer))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemPickup(creaturePlayer, this), creaturePlayer);
				}
			}
		}
	}
	
	/**
	 * Sets the owner identifier for this item.<br>
	 * This method also handles logging and GM audit actions based on the configuration.
	 * @param process The type of process being performed.
	 * @param ownerId The new unique identifier for the owner.
	 * @param creator The player who initiated the action.
	 * @param reference An object or string used as a reference for logging purposes.
	 */
	public void setOwnerId(ItemProcessType process, int ownerId, Player creator, Object reference)
	{
		setOwnerId(ownerId);
		
		if ((GeneralConfig.LOG_ITEMS && ((!GeneralConfig.LOG_ITEMS_SMALL_LOG) && (!GeneralConfig.LOG_ITEMS_IDS_ONLY))) || (GeneralConfig.LOG_ITEMS_SMALL_LOG && (_itemTemplate.isEquipable() || (_itemTemplate.getId() == ADENA_ID))) || (GeneralConfig.LOG_ITEMS_IDS_ONLY && GeneralConfig.LOG_ITEMS_IDS_LIST.contains(_itemTemplate.getId())))
		{
			final String itemTemplateName = _itemTemplate.getName();
			if (_enchantLevel > 0)
			{
				LOG_ITEMS.info(StringUtil.concat("SETOWNER:", String.valueOf(process), ", item ", String.valueOf(getObjectId()), ":+", String.valueOf(_enchantLevel), " ", itemTemplateName, "(", String.valueOf(_count), "), ", String.valueOf(creator), ", ", String.valueOf(reference)));
			}
			else
			{
				LOG_ITEMS.info(StringUtil.concat("SETOWNER:", String.valueOf(process), ", item ", String.valueOf(getObjectId()), ":", itemTemplateName, "(", String.valueOf(_count), "), ", String.valueOf(creator), ", ", String.valueOf(reference)));
			}
		}
		
		if ((creator != null) && creator.isGM() && GeneralConfig.GMAUDIT)
		{
			final String targetName = (creator.getTarget() != null ? creator.getTarget().getName() : "no-target");
			String referenceName = "no-reference";
			if (reference instanceof WorldObject)
			{
				final WorldObject worldObj = (WorldObject) reference;
				referenceName = (worldObj.getName() != null ? worldObj.getName() : "no-name");
			}
			else if (reference instanceof String)
			{
				referenceName = (String) reference;
			}
			
			final String name = getName();
			GMAudit.logAction(creator.toString(), StringUtil.concat(String.valueOf(process), "(id: ", String.valueOf(_itemId), " name: ", name, ")"), targetName, StringUtil.concat("Object referencing this action is: ", referenceName));
		}
	}
	
	/**
	 * Sets the unique identifier for the current owner of this item.<br>
	 * This method updates the {@code _ownerId} and handles skill transfers.<br>
	 * It clears skills from the previous owner and assigns them to the new one.
	 * @param ownerId The new unique identifier for the item owner.
	 */
	public void setOwnerId(int ownerId)
	{
		if (ownerId == _ownerId)
		{
			return;
		}
		
		// Remove any inventory skills from the old owner.
		removeSkillsFromOwner();
		
		_owner = null;
		_ownerId = ownerId;
		_storedInDb = false;
		
		// Give any inventory skills to the new owner only if the item is in inventory.
		// else the skills will be given when location is set to inventory.
		giveSkillsToOwner();
	}
	
	/**
	 * Retrieves the unique identifier of the owner for this item.
	 * @return The {@code int} value representing the owner ID.
	 */
	public int getOwnerId()
	{
		return _ownerId;
	}
	
	/**
	 * Updates the location of this item.<br>
	 * This method sets the {@code ItemLocation} for the current instance.
	 * @param loc The new {@code ItemLocation} to assign.
	 */
	public void setItemLocation(ItemLocation loc)
	{
		setItemLocation(loc, 0, true);
	}
	
	/**
	 * Updates the location of this item.<br>
	 * This method sets both the {@code ItemLocation} and the associated {@code locData}.
	 * @param loc The new {@code ItemLocation} for the item.
	 * @param locData The data value associated with the new location.
	 */
	public void setItemLocation(ItemLocation loc, int locData)
	{
		setItemLocation(loc, locData, true);
	}
	
	/**
	 * Updates the current location and data for this item.<br>
	 * This method handles moving the item between different containers or slots.<br>
	 * If {@code checkSkills} is {@code true}, it manages the transfer of skills between owners.
	 * @param loc The new {@code ItemLocation} to assign to the item.
	 * @param locData The data associated with the new location slot.
	 * @param checkSkills Whether to perform skill transfers during the move.
	 */
	public void setItemLocation(ItemLocation loc, int locData, boolean checkSkills)
	{
		if ((loc == _loc) && (locData == _locData))
		{
			return;
		}
		
		if (checkSkills)
		{
			// Remove any inventory skills from the old owner.
			removeSkillsFromOwner();
		}
		
		_loc = loc;
		_locData = locData;
		_storedInDb = false;
		
		if (checkSkills)
		{
			// Give any inventory skills to the new owner only if the item is in inventory.
			// else the skills will be given when location is set to inventory.
			giveSkillsToOwner();
		}
	}
	
	/**
	 * Retrieves the current location of this item.
	 * @return the {@code ItemLocation} of the item.
	 */
	public ItemLocation getItemLocation()
	{
		return _loc;
	}
	
	/**
	 * Updates the quantity of this item.<br>
	 * If the provided {@code count} is less than {@code -1}, it defaults to {@code 0}.<br>
	 * This method resets the {@code _storedInDb} flag to {@code false}.
	 * @param count The new amount for the item.
	 */
	public void setCount(long count)
	{
		if (_count == count)
		{
			return;
		}
		
		_count = count >= -1 ? count : 0;
		_storedInDb = false;
	}
	
	/**
	 * Retrieves the current quantity of this item.
	 * @return The number of items in the stack as a {@code long}.
	 */
	public long getCount()
	{
		return _count;
	}
	
	/**
	 * Updates the current count of this item.<br>
	 * This method handles overflow limits and ensures the count does not drop below {@code 0}.<br>
	 * It also logs the change if specific configuration settings are enabled.
	 * @param process The type of process that triggered the change.
	 * @param count The amount to add or subtract from the current count.
	 * @param creator The player who performed the action.
	 * @param reference An object providing additional context for the transaction.
	 */
	public void changeCount(ItemProcessType process, long count, Player creator, Object reference)
	{
		if (count == 0)
		{
			return;
		}
		
		final long old = _count;
		final long max = _itemId == ADENA_ID ? MAX_ADENA : Long.MAX_VALUE;
		if ((count > 0) && (_count > (max - count)))
		{
			setCount(max);
		}
		else
		{
			setCount(_count + count);
		}
		
		if (_count < 0)
		{
			setCount(0);
		}
		
		_storedInDb = false;
		
		if ((process != null) && (process != ItemProcessType.NONE))
		{
			if ((GeneralConfig.LOG_ITEMS && ((!GeneralConfig.LOG_ITEMS_SMALL_LOG) && (!GeneralConfig.LOG_ITEMS_IDS_ONLY))) || (GeneralConfig.LOG_ITEMS_SMALL_LOG && (_itemTemplate.isEquipable() || (_itemTemplate.getId() == ADENA_ID))) || (GeneralConfig.LOG_ITEMS_IDS_ONLY && GeneralConfig.LOG_ITEMS_IDS_LIST.contains(_itemTemplate.getId())))
			{
				final String itemTemplateName = _itemTemplate.getName();
				if (_enchantLevel > 0)
				{
					LOG_ITEMS.info(StringUtil.concat("CHANGE:", String.valueOf(process), ", item ", String.valueOf(getObjectId()), ":+", String.valueOf(_enchantLevel), " ", itemTemplateName, "(", String.valueOf(_count), "), PrevCount(", String.valueOf(old), "), ", String.valueOf(creator), ", ", String.valueOf(reference)));
				}
				else
				{
					LOG_ITEMS.info(StringUtil.concat("CHANGE:", String.valueOf(process), ", item ", String.valueOf(getObjectId()), ":", itemTemplateName, "(", String.valueOf(_count), "), PrevCount(", String.valueOf(old), "), ", String.valueOf(creator), ", ", String.valueOf(reference)));
				}
			}
			
			if ((creator != null) && creator.isGM() && GeneralConfig.GMAUDIT)
			{
				final String targetName = (creator.getTarget() != null ? creator.getTarget().getName() : "no-target");
				String referenceName = "no-reference";
				if (reference instanceof WorldObject)
				{
					referenceName = ((WorldObject) reference).getName() != null ? ((WorldObject) reference).getName() : "no-name";
				}
				else if (reference instanceof String)
				{
					referenceName = (String) reference;
				}
				
				final String name = getName();
				GMAudit.logAction(creator.toString(), StringUtil.concat(String.valueOf(process), "(id: ", String.valueOf(_itemId), " objId: ", String.valueOf(getObjectId()), " name: ", name, " count: ", String.valueOf(count), ")"), targetName, StringUtil.concat("Object referencing this action is: ", referenceName));
			}
		}
	}
	
	/**
	 * Checks if the item can be enchanted.<br>
	 * This depends on the item template and its current location.<br>
	 * The item must be in an {@code Inventory} or {@code Paperdoll} to return {@code true}.
	 * @return {@code true} if the item is enchantable, {@code false} otherwise.
	 */
	public boolean isEnchantable()
	{
		if ((_loc == ItemLocation.INVENTORY) || (_loc == ItemLocation.PAPERDOLL))
		{
			return _itemTemplate.isEnchantable();
		}
		
		return false;
	}
	
	/**
	 * Checks if the item can be equipped by a character.<br>
	 * This method returns {@code true} if the item is linked to a specific body part.<br>
	 * It returns {@code false} if the item has no associated body part.
	 * @return {@code true} if the item is equipable, otherwise {@code false}.
	 */
	public boolean isEquipable()
	{
		return (_itemTemplate.getBodyPart() != BodyPart.NONE) && (_itemTemplate.getItemType() != EtcItemType.ARROW) && (_itemTemplate.getItemType() != EtcItemType.BOLT) && (_itemTemplate.getItemType() != EtcItemType.LURE);
	}
	
	/**
	 * Checks if the item is currently equipped by a character.<br>
	 * It returns {@code true} if the location is either {@code PAPERDOLL} or {@code PET_EQUIP}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the item is equipped, {@code false} otherwise.
	 */
	public boolean isEquipped()
	{
		return (_loc == ItemLocation.PAPERDOLL) || (_loc == ItemLocation.PET_EQUIP);
	}
	
	/**
	 * Retrieves the specific slot data for this item's location.<br>
	 * This value is used to identify where an item is placed within a container.
	 * @return The integer value of the location slot.
	 */
	public int getLocationSlot()
	{
		return _locData;
	}
	
	/**
	 * Retrieves the base template for this item.<br>
	 * This provides access to the static data of the {@code ItemTemplate}.
	 * @return the {@code ItemTemplate} associated with this instance.
	 */
	public ItemTemplate getTemplate()
	{
		return _itemTemplate;
	}
	
	/**
	 * Retrieves the first custom type value for this item.<br>
	 * This value is used to categorize items with unique properties.
	 * @return The integer value of {@code customType1}.
	 */
	public int getCustomType1()
	{
		return _type1;
	}
	
	/**
	 * Retrieves the second custom type value for this item.<br>
	 * This value is used to store additional metadata not covered by standard fields.
	 * @return The integer value of {@code _type2}.
	 */
	public int getCustomType2()
	{
		return _type2;
	}
	
	/**
	 * Updates the first custom type value for this item.<br>
	 * This method sets the {@code _type1} field to a new integer value.
	 * @param newtype The new value to assign to the first custom type.
	 */
	public void setCustomType1(int newtype)
	{
		_type1 = newtype;
	}
	
	/**
	 * Updates the custom type 2 value for this item.<br>
	 * This method sets the internal {@code _type2} field to a new integer value.
	 * @param newtype The new value to assign to custom type 2.
	 */
	public void setCustomType2(int newtype)
	{
		_type2 = newtype;
	}
	
	/**
	 * Sets the drop time for this item.<br>
	 * This value determines when the item will be dropped.
	 * @param time The new drop time to set.
	 */
	public void setDropTime(long time)
	{
		_dropTime = time;
	}
	
	/**
	 * Retrieves the time when this item was dropped.<br>
	 * This value is returned as a {@code long}.
	 * @return The drop time of the item.
	 */
	public long getDropTime()
	{
		return _dropTime;
	}
	
	/**
	 * Retrieves the type of the item.<br>
	 * This value is obtained from the associated {@code ItemTemplate}.
	 * @return the {@code ItemType} of this item.
	 */
	public ItemType getItemType()
	{
		return _itemTemplate.getItemType();
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value corresponds to the {@code itemId} defined in the data files.
	 * @return The {@code int} ID of the item.
	 */
	@Override
	public int getId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the display ID of the item template.<br>
	 * This value is used to identify how the item appears in the game UI.
	 * @return the {@code int} display ID from the {@code ItemTemplate}.
	 */
	public int getDisplayId()
	{
		return _itemTemplate.getDisplayId();
	}
	
	/**
	 * Checks if the item belongs to the {@code EtcItem} category.<br>
	 * This method verifies the type of the underlying {@code ItemTemplate}.
	 * @return {@code true} if the item is an {@code EtcItem}, otherwise {@code false}.
	 */
	public boolean isEtcItem()
	{
		return _itemTemplate instanceof EtcItem;
	}
	
	/**
	 * Checks if the item is a weapon.<br>
	 * This method returns {@code true} if the template is an instance of {@code Weapon}.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if this item is a weapon, {@code false} otherwise.
	 */
	public boolean isWeapon()
	{
		return _itemTemplate instanceof Weapon;
	}
	
	/**
	 * Checks if the item is an armor type.<br>
	 * This method verifies if the {@code ItemTemplate} belongs to the {@code Armor} class.
	 * @return {@code true} if the item is armor, {@code false} otherwise.
	 */
	public boolean isArmor()
	{
		return _itemTemplate instanceof Armor;
	}
	
	/**
	 * Retrieves the {@code EtcItem} data from the item template.<br>
	 * This method checks if the current template is an instance of {@code EtcItem}.<br>
	 * It returns {@code null} if the template does not match this type.
	 * @return the {@code EtcItem} object or {@code null} if it does not exist.
	 */
	public EtcItem getEtcItem()
	{
		if (_itemTemplate instanceof EtcItem)
		{
			return (EtcItem) _itemTemplate;
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code Weapon} data from the item template.<br>
	 * This method checks if the current template is an instance of {@code Weapon}.<br>
	 * It returns {@code null} if the item is not a weapon.
	 * @return the {@code Weapon} object or {@code null} if it does not exist.
	 */
	public Weapon getWeaponItem()
	{
		if (_itemTemplate instanceof Weapon)
		{
			return (Weapon) _itemTemplate;
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code Armor} template from this item.<br>
	 * This method checks if the underlying template is an instance of {@code Armor}.<br>
	 * It returns {@code null} if the item is not armor.
	 * @return the {@code Armor} template, or {@code null} if it does not exist.
	 */
	public Armor getArmorItem()
	{
		if (_itemTemplate instanceof Armor)
		{
			return (Armor) _itemTemplate;
		}
		
		return null;
	}
	
	/**
	 * Retrieves the number of crystals required for an enchantment.<br>
	 * This value is determined by the current {@code _enchantLevel}.
	 * @return The total crystal count as an {@code int}.
	 */
	public int getCrystalCount()
	{
		return _itemTemplate.getCrystalCount(_enchantLevel);
	}
	
	/**
	 * Retrieves the base reference price for this item.<br>
	 * This value is obtained from the associated {@code ItemTemplate}.
	 * @return The reference price as an {@code int}.
	 */
	public int getReferencePrice()
	{
		return _itemTemplate.getReferencePrice();
	}
	
	/**
	 * Retrieves the display name of the item.<br>
	 * This value is fetched from the associated {@code ItemTemplate}.
	 * @return The name of the item as a {@code String}.
	 */
	public String getItemName()
	{
		return _itemTemplate.getName();
	}
	
	/**
	 * Retrieves the reuse delay for this item.<br>
	 * This value is fetched from the associated {@code ItemTemplate}.
	 * @return The reuse delay as an {@code int}.
	 */
	public int getReuseDelay()
	{
		return _itemTemplate.getReuseDelay();
	}
	
	/**
	 * Retrieves the shared reuse group for this item.<br>
	 * This value is obtained from the underlying {@code ItemTemplate}.
	 * @return the shared reuse group as an {@code int}.
	 */
	public int getSharedReuseGroup()
	{
		return _itemTemplate.getSharedReuseGroup();
	}
	
	/**
	 * Retrieves the timestamp of the last modification.<br>
	 * This value is used to track when the item was last updated.
	 * @return The integer representing the last change time.
	 */
	public int getLastChange()
	{
		return _lastChange;
	}
	
	/**
	 * Updates the timestamp of the last change for this item.<br>
	 * This value is used to track when the item was last modified.
	 * @param lastChange The new timestamp value to set.
	 */
	public void setLastChange(int lastChange)
	{
		_lastChange = lastChange;
	}
	
	/**
	 * Checks if this item can be stacked with other items.<br>
	 * This value is retrieved from the {@code ItemTemplate}.
	 * @return {@code true} if the item is stackable, {@code false} otherwise.
	 */
	public boolean isStackable()
	{
		return _itemTemplate.isStackable();
	}
	
	/**
	 * Checks if the item can be dropped by a player.<br>
	 * This method validates several conditions including template settings and transmog status.<br>
	 * It also considers augmentation rules and visual ID requirements.
	 * @return {@code true} if the item is dropable, {@code false} otherwise.
	 */
	public boolean isDropable()
	{
		if (!_itemTemplate.isDropable())
		{
			return false;
		}
		
		if (isEquipable() && (getTransmogId() > 0))
		{
			return false;
		}
		
		if (isAugmented())
		{
			return PlayerConfig.ALT_ALLOW_AUGMENT_TRADE;
		}
		
		return true;
	}
	
	/**
	 * Checks if the item can be destroyed.<br>
	 * This method verifies the template properties and augmentation status.
	 * @return {@code true} if the item is destroyable, {@code false} otherwise.
	 */
	public boolean isDestroyable()
	{
		if (!_itemTemplate.isDestroyable())
		{
			return false;
		}
		
		if (isAugmented())
		{
			return PlayerConfig.ALT_ALLOW_AUGMENT_DESTROY;
		}
		
		return true;
	}
	
	/**
	 * Checks if the item can be traded by a player.<br>
	 * This method verifies the template settings and specific item properties.<br>
	 * It considers transmog status and augmentation rules.
	 * @return {@code true} if the item is tradeable, {@code false} otherwise.
	 */
	public boolean isTradeable()
	{
		if (!_itemTemplate.isTradeable())
		{
			return false;
		}
		
		if (isEquipable() && (getTransmogId() > 0))
		{
			return false;
		}
		
		if (isAugmented())
		{
			return PlayerConfig.ALT_ALLOW_AUGMENT_TRADE;
		}
		
		return true;
	}
	
	/**
	 * Checks if the item can be sold to a vendor.<br>
	 * This method verifies the template settings and specific item properties.<br>
	 * It considers transmog status and augmentation rules.
	 * @return {@code true} if the item is sellable, {@code false} otherwise.
	 */
	public boolean isSellable()
	{
		if (!_itemTemplate.isSellable())
		{
			return false;
		}
		
		if (isEquipable() && (getTransmogId() > 0))
		{
			return false;
		}
		
		if (isAugmented())
		{
			return PlayerConfig.ALT_ALLOW_AUGMENT_TRADE;
		}
		
		return true;
	}
	
	/**
	 * Checks if the item can be deposited into a warehouse.<br>
	 * It verifies the item template properties and current equipment status.<br>
	 * It also checks tradeability based on whether it is a shadow item.
	 * @param isPrivateWareHouse The status of the private warehouse.
	 * @return {@code true} if the item can be deposited, {@code false} otherwise.
	 */
	public boolean isDepositable(boolean isPrivateWareHouse)
	{
		if (isEquipped())
		{
			return false;
		}
		
		// Non-tradeable items follow the retail item data, unless the config lets every one of them into the private warehouse.
		if (!_itemTemplate.isDepositable() && (GeneralConfig.RETAIL_NON_TRADEABLE_WAREHOUSE || isTradeable() || !isPrivateWareHouse))
		{
			return false;
		}
		
		if (!isPrivateWareHouse && (!isTradeable() || isShadowItem()))
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if the item is a potion.<br>
	 * This method returns {@code true} if the item template is defined as a potion.
	 * @return {@code true} if it is a potion, {@code false} otherwise.
	 */
	public boolean isPotion()
	{
		return _itemTemplate.isPotion();
	}
	
	/**
	 * Checks if the item is an elixir.<br>
	 * This method returns {@code true} if the template defines it as an elixir.
	 * @return {@code true} if the item is an elixir, {@code false} otherwise.
	 */
	public boolean isElixir()
	{
		return _itemTemplate.isElixir();
	}
	
	/**
	 * Checks if the item is a scroll.<br>
	 * This method returns {@code true} if the template defines it as a scroll.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the item is a scroll, {@code false} otherwise.
	 */
	public boolean isScroll()
	{
		return _itemTemplate.isScroll();
	}
	
	/**
	 * Checks if the item is classified as a hero item.<br>
	 * This method retrieves the status from the {@code ItemTemplate}.
	 * @return {@code true} if it is a hero item, {@code false} otherwise.
	 */
	public boolean isHeroItem()
	{
		return _itemTemplate.isHeroItem();
	}
	
	/**
	 * Checks if the item is considered a common item.<br>
	 * This method returns the value from the underlying {@code ItemTemplate}.
	 * @return {@code true} if the item is common, {@code false} otherwise.
	 */
	public boolean isCommonItem()
	{
		return _itemTemplate.isCommon();
	}
	
	/**
	 * Checks if the item is allowed to be used in PvP.<br>
	 * This method returns the value from the {@code ItemTemplate}.
	 * @return {@code true} if it is a PvP item, {@code false} otherwise.
	 */
	public boolean isPvp()
	{
		return _itemTemplate.isPvpItem();
	}
	
	/**
	 * Checks if the item is restricted for use in Olympiad.<br>
	 * This method returns {@code true} if the item cannot be used in an Olympiad.
	 * @return {@code true} if the item is restricted, {@code false} otherwise.
	 */
	public boolean isOlyRestrictedItem()
	{
		return _itemTemplate.isOlyRestrictedItem();
	}
	
	/**
	 * Checks if the item can be used or interacted with by a specific player.<br>
	 * This method validates various conditions such as equipment status, quest restrictions,<br>
	 * and current actions like casting skills.
	 * @param player The {@code Player} attempting to use the item.
	 * @param allowAdena Whether to permit interactions with {@code ADENA_ID}.
	 * @param allowNonTradeable Whether to permit interactions with non-tradeable items.
	 * @return {@code true} if the item is available for use; {@code false} otherwise.
	 */
	public boolean isAvailable(Player player, boolean allowAdena, boolean allowNonTradeable)
	{
		final boolean equipped = isEquipped();
		final boolean hasSummon = player.hasSummon();
		
		return ((!equipped) // Not equipped
			&& (_itemTemplate.getType2() != ItemTemplate.TYPE2_QUEST) // Not Quest Item
			&& ((_itemTemplate.getType2() != ItemTemplate.TYPE2_MONEY) || (_itemTemplate.getType1() != ItemTemplate.TYPE1_SHIELD_ARMOR)) // not money, not shield
			&& (!hasSummon || (getObjectId() != player.getSummon().getControlObjectId())) // Not Control item of currently summoned pet.
			&& (player.getActiveEnchantItemId() != getObjectId()) // Not momentarily used enchant scroll.
			&& (player.getActiveEnchantSupportItemId() != getObjectId()) // Not momentarily used enchant support item
			&& (player.getActiveEnchantAttrItemId() != getObjectId()) // Not momentarily used enchant attribute item
			&& (allowAdena || (_itemId != ADENA_ID)) // Not Adena
			&& (!player.isCastingNow(s -> s.getSkill().getItemConsumeId() != _itemId)) && (allowNonTradeable || (isTradeable() && (!((_itemTemplate.getItemType() == EtcItemType.PET_COLLAR) && player.havePetInvItems())))));
	}
	
	/**
	 * Retrieves the current enchantment level of this item.<br>
	 * This value represents how many times the item has been enchanted.
	 * @return The current enchantment level as an {@code int}.
	 */
	public int getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	/**
	 * Checks if the item has an active enchantment.<br>
	 * It returns {@code true} if the enchantment level is greater than {@code 0}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if enchanted, {@code false} otherwise.
	 */
	public boolean isEnchanted()
	{
		return _enchantLevel > 0;
	}
	
	/**
	 * Sets the enchantment level for this item.<br>
	 * This method updates the internal level and recalculates stats.<br>
	 * It also clears any cached armor set data if a player is holding it.
	 * @param level The new enchantment level to apply.
	 */
	public void setEnchantLevel(int level)
	{
		final int newLevel = Math.max(0, level);
		if (_enchantLevel == newLevel)
		{
			return;
		}
		
		clearEnchantStats();
		_enchantLevel = newLevel;
		applyEnchantStats();
		_storedInDb = false;
	}
	
	/**
	 * Checks if the item has an augmentation.<br>
	 * Returns {@code true} if the internal augmentation field is not {@code null}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if augmented, {@code false} otherwise.
	 */
	public boolean isAugmented()
	{
		return _augmentation != null;
	}
	
	/**
	 * Retrieves the current augmentation of this item.
	 * @return the {@code Augmentation} object associated with this item.
	 */
	public Augmentation getAugmentation()
	{
		return _augmentation;
	}
	
	/**
	 * Sets the augmentation for this item.<br>
	 * This method fails if an augmentation is already assigned to the item.<br>
	 * It updates the database attributes and notifies relevant scripts.
	 * @param augmentation The {@code Augmentation} to apply to the item.
	 * @return {@code true} if the augmentation was successfully set, or {@code false} otherwise.
	 */
	public boolean setAugmentation(Augmentation augmentation)
	{
		// there shall be no previous augmentation..
		if (_augmentation != null)
		{
			LOGGER.info("Warning: Augment set for (" + getObjectId() + ") " + getName() + " owner: " + _ownerId);
			return false;
		}
		
		_augmentation = augmentation;
		try (Connection con = DatabaseFactory.getConnection())
		{
			updateItemAttributes(con);
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not update atributes for item: " + this + " from DB:", e);
		}
		
		// Notify to scripts.
		final ItemTemplate template = getTemplate();
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_AUGMENT, template))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerAugment(asPlayer(), this, augmentation, true), template);
		}
		
		return true;
	}
	
	/**
	 * Removes the augmentation from this item.<br>
	 * This method clears the {@code _augmentation} field and deletes the entry from the database.<br>
	 * It also notifies any active listeners about the removal.
	 */
	public void removeAugmentation()
	{
		if (_augmentation == null)
		{
			return;
		}
		
		// Copy augmentation before removing it.
		final Augmentation augment = _augmentation;
		_augmentation = null;
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM item_augmentations WHERE itemId = ?"))
		{
			ps.setInt(1, getObjectId());
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not remove augmentation for item: " + this + " from DB:", e);
		}
		
		// Notify to scripts.
		final ItemTemplate template = getTemplate();
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_AUGMENT, template))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerAugment(asPlayer(), this, augment, false), template);
		}
	}
	
	/**
	 * This method restores the item's unique attributes from the database.<br>
	 * It loads variation data such as mineral IDs and options.<br>
	 * It also retrieves and applies elemental attributes to the instance.
	 */
	public void restoreAttributes()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps1 = con.prepareStatement("SELECT augAttributes FROM item_augmentations WHERE itemId=?");
			PreparedStatement ps2 = con.prepareStatement("SELECT elemType,elemValue FROM item_elementals WHERE itemId=?"))
		{
			final int objectId = getObjectId();
			ps1.setInt(1, objectId);
			try (ResultSet rs = ps1.executeQuery())
			{
				if (rs.next())
				{
					final int aug_attributes = rs.getInt(1);
					if (aug_attributes != -1)
					{
						_augmentation = new Augmentation(rs.getInt("augAttributes"));
					}
				}
			}
			
			ps2.setInt(1, objectId);
			try (ResultSet rs = ps2.executeQuery())
			{
				while (rs.next())
				{
					final byte elem_type = rs.getByte(1);
					final int elem_value = rs.getInt(2);
					if ((elem_type != -1) && (elem_value != -1))
					{
						applyAttribute(elem_type, elem_value);
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore augmentation and elemental data for item " + this + " from DB: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Updates the attributes of the current item in the database.<br>
	 * It uses a {@code REPLACE INTO} statement to save the object ID and augmentation ID.<br>
	 * If no augmentation exists, it saves -1 as the value.
	 * @param con The active {@code Connection} used to execute the SQL query.
	 */
	private void updateItemAttributes(Connection con)
	{
		try (PreparedStatement ps = con.prepareStatement("REPLACE INTO item_augmentations VALUES(?,?)"))
		{
			ps.setInt(1, getObjectId());
			ps.setInt(2, _augmentation != null ? _augmentation.getAugmentationId() : -1);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not update atributes for item: " + this + " from DB:", e);
		}
	}
	
	/**
	 * Updates the elemental attributes of an item in the database.<br>
	 * This method removes existing entries and inserts new ones based on current values.<br>
	 * It handles {@code SQLException} by logging a severe error message.
	 * @param con The {@code Connection} object used to execute SQL queries.
	 */
	private void updateItemElements(Connection con)
	{
		try (PreparedStatement ps = con.prepareStatement("DELETE FROM item_elementals WHERE itemId = ?"))
		{
			ps.setInt(1, getObjectId());
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not update elementals for item: " + this + " from DB:", e);
		}
		
		if (_elementals == null)
		{
			return;
		}
		
		try (PreparedStatement ps = con.prepareStatement("INSERT INTO item_elementals VALUES(?,?,?)"))
		{
			for (Elementals elm : _elementals)
			{
				ps.setInt(1, getObjectId());
				ps.setByte(2, elm.getElement());
				ps.setInt(3, elm.getValue());
				ps.executeUpdate();
				ps.clearParameters();
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not update elementals for item: " + this + " from DB:", e);
		}
	}
	
	/**
	 * Retrieves the list of elementals associated with this item.
	 * @return an array of {@code Elementals} objects.
	 */
	public Elementals[] getElementals()
	{
		return _elementals;
	}
	
	/**
	 * Retrieves a specific elemental based on its attribute.<br>
	 * This method searches through the list of elementals.<br>
	 * It returns the first matching {@code Elementals} object found.<br>
	 * If no match is found or the list is empty, it returns {@code null}.
	 * @param attribute The attribute value to search for.
	 * @return The matching {@code Elementals} object or {@code null}.
	 */
	public Elementals getElemental(byte attribute)
	{
		if (_elementals == null)
		{
			return null;
		}
		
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
	 * Retrieves the elemental type of the weapon. <br>
	 * This method checks if the item is a weapon first.<br>
	 * It returns the element from the template or the current instance.<br>
	 * If no element is found, it returns -2.
	 * @return The elemental type as a {@code byte}, or -2 if not applicable.
	 */
	public byte getAttackElementType()
	{
		if (!isWeapon())
		{
			return -2;
		}
		else if (_itemTemplate.getElementals() != null)
		{
			return _itemTemplate.getElementals()[0].getElement();
		}
		else if (_elementals != null)
		{
			return _elementals[0].getElement();
		}
		
		return -2;
	}
	
	/**
	 * Retrieves the power value of the attack element for this item.<br>
	 * This method returns {@code 0} if the item is not a weapon.<br>
	 * It checks both the template data and the instance data for elemental values.
	 * @return The integer power value of the first elemental effect, or {@code 0} if none exist.
	 */
	public int getAttackElementPower()
	{
		if (!isWeapon())
		{
			return 0;
		}
		else if (_itemTemplate.getElementals() != null)
		{
			return _itemTemplate.getElementals()[0].getValue();
		}
		else if (_elementals != null)
		{
			return _elementals[0].getValue();
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the elemental value for a specific element.<br>
	 * This method only returns values if the item is an armor type.<br>
	 * It checks both the template data and the instance data for values.
	 * @param element The type of element to check.
	 * @return The integer value associated with the element, or 0 if none exists.
	 */
	public int getElementDefAttr(byte element)
	{
		if (!isArmor())
		{
			return 0;
		}
		else if (_itemTemplate.getElementals() != null)
		{
			final Elementals elm = _itemTemplate.getElemental(element);
			if (elm != null)
			{
				return elm.getValue();
			}
		}
		else if (_elementals != null)
		{
			final Elementals elm = getElemental(element);
			if (elm != null)
			{
				return elm.getValue();
			}
		}
		
		return 0;
	}
	
	/**
	 * Updates or adds an elemental attribute to the item.<br>
	 * If the {@code element} already exists, its value is updated to {@code value}.<br>
	 * If it does not exist, a new entry is created in the internal array.
	 * @param element The type of the elemental attribute.
	 * @param value The numerical value to assign to this attribute.
	 */
	private void applyAttribute(byte element, int value)
	{
		if (_elementals == null)
		{
			_elementals = new Elementals[1];
			_elementals[0] = new Elementals(element, value);
		}
		else
		{
			Elementals elm = getElemental(element);
			if (elm != null)
			{
				elm.setValue(value);
			}
			else
			{
				elm = new Elementals(element, value);
				final Elementals[] array = new Elementals[_elementals.length + 1];
				System.arraycopy(_elementals, 0, array, 0, _elementals.length);
				array[_elementals.length] = elm;
				_elementals = array;
			}
		}
	}
	
	/**
	 * Updates the elemental attribute of an item.<br>
	 * This method applies a new value to the specified {@code byte} element.<br>
	 * It also synchronizes the changes with the database.
	 * @param element The type of element to modify.
	 * @param value The new value to assign to the element.
	 */
	public void setElementAttr(byte element, int value)
	{
		applyAttribute(element, value);
		try (Connection con = DatabaseFactory.getConnection())
		{
			updateItemElements(con);
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not update elementals for item: " + this + " from DB:", e);
		}
	}
	
	/**
	 * Removes a specific elemental enchantment from the item.<br>
	 * This method updates both the internal memory and the database records.<br>
	 * If the provided value is -1, all elemental enchantments are removed.
	 * @param element The type of element to remove, or -1 to remove all elements.
	 */
	public void clearElementAttr(byte element)
	{
		if ((getElemental(element) == null) && (element != -1))
		{
			return;
		}
		
		Elementals[] array = null;
		if ((element != -1) && (_elementals != null) && (_elementals.length > 1))
		{
			array = new Elementals[_elementals.length - 1];
			int i = 0;
			for (Elementals elm : _elementals)
			{
				if (elm.getElement() != element)
				{
					array[i++] = elm;
				}
			}
		}
		
		_elementals = array;
		
		final String query = (element != -1) ? "DELETE FROM item_elementals WHERE itemId = ? AND elemType = ?" : "DELETE FROM item_elementals WHERE itemId = ?";
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(query))
		{
			if (element != -1)
			{
				// Item can have still others
				ps.setInt(2, element);
			}
			
			ps.setInt(1, getObjectId());
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not remove elemental enchant for item: " + this + " from DB:", e);
		}
	}
	
	/**
	 * Checks if the item is currently considered a shadow item.<br>
	 * This method returns {@code true} if the mana value is zero or greater.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the item is a shadow item, {@code false} otherwise.
	 */
	public boolean isShadowItem()
	{
		return _mana >= 0;
	}
	
	/**
	 * Retrieves the current mana value of the item.<br>
	 * This method returns the amount stored in the {@code _mana} field.
	 * @return The current mana as an {@code int}.
	 */
	public int getMana()
	{
		return _mana;
	}
	
	/**
	 * Reduces the mana of the entity.<br>
	 * This method handles the deduction logic for mana usage.
	 * @param resetConsumingMana Determines if the consuming mana should be reset to {@code true} or {@code false}.
	 */
	public void decreaseMana(boolean resetConsumingMana)
	{
		decreaseMana(resetConsumingMana, 1);
	}
	
	/**
	 * Reduces the mana of a shadow item by a specific amount.<br>
	 * This method handles item destruction if mana reaches {@code 0}.<br>
	 * It also sends system messages to the player regarding remaining mana.
	 * @param resetConsumingMana Set to {@code true} to stop the automatic mana consumption task.
	 * @param count The amount of mana to subtract from the item.
	 */
	public void decreaseMana(boolean resetConsumingMana, int count)
	{
		if (!isShadowItem())
		{
			return;
		}
		
		if ((_mana - count) >= 0)
		{
			_mana -= count;
		}
		else
		{
			_mana = 0;
		}
		
		if (_storedInDb)
		{
			_storedInDb = false;
		}
		
		if (resetConsumingMana)
		{
			_consumingMana = false;
		}
		
		final Player player = asPlayer();
		if (player == null)
		{
			return;
		}
		
		SystemMessage sm;
		switch (_mana)
		{
			case 10:
			{
				sm = new SystemMessage(SystemMessageId.S1_S_REMAINING_MANA_IS_NOW_10);
				sm.addItemName(_itemTemplate);
				player.sendPacket(sm);
				break;
			}
			case 5:
			{
				sm = new SystemMessage(SystemMessageId.S1_S_REMAINING_MANA_IS_NOW_5);
				sm.addItemName(_itemTemplate);
				player.sendPacket(sm);
				break;
			}
			case 1:
			{
				sm = new SystemMessage(SystemMessageId.S1_S_REMAINING_MANA_IS_NOW_1_IT_WILL_DISAPPEAR_SOON);
				sm.addItemName(_itemTemplate);
				player.sendPacket(sm);
				break;
			}
		}
		
		if (_mana == 0) // The life time has expired.
		{
			sm = new SystemMessage(SystemMessageId.S1_S_REMAINING_MANA_IS_NOW_0_AND_THE_ITEM_HAS_DISAPPEARED);
			sm.addItemName(_itemTemplate);
			player.sendPacket(sm);
			
			// Unequip.
			if (isEquipped())
			{
				final InventoryUpdate iu = new InventoryUpdate();
				for (Item item : player.getInventory().unEquipItemInSlotAndRecord(getLocationSlot()))
				{
					item.unChargeAllShots();
					iu.addModifiedItem(item);
				}
				
				player.sendInventoryUpdate(iu);
				player.broadcastUserInfo();
			}
			
			if (_loc != ItemLocation.WAREHOUSE)
			{
				// Destroy.
				player.getInventory().destroyItem(ItemProcessType.DESTROY, this, player, null);
				
				// Send update.
				final InventoryUpdate iu = new InventoryUpdate();
				iu.addRemovedItem(this);
				player.sendInventoryUpdate(iu);
				
				final StatusUpdate su = new StatusUpdate(player);
				su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
				player.sendPacket(su);
			}
			else
			{
				player.getWarehouse().destroyItem(ItemProcessType.DESTROY, this, player, null);
			}
			
			// Delete from world. (redundant - already removed by destroyItem)
			// World.removeObject(this);
		}
		else
		{
			// Reschedule if still equipped.
			if (!_consumingMana && isEquipped())
			{
				scheduleConsumeManaTask();
			}
			
			if (_loc != ItemLocation.WAREHOUSE)
			{
				final InventoryUpdate iu = new InventoryUpdate();
				iu.addModifiedItem(this);
				player.sendInventoryUpdate(iu);
			}
		}
	}
	
	/**
	 * Schedules a task to consume mana for this item.<br>
	 * This method checks if the consumption process is already active.<br>
	 * If not, it sets the status and adds the item to the {@code ItemManaTaskManager}.
	 */
	public void scheduleConsumeManaTask()
	{
		if (_consumingMana)
		{
			return;
		}
		
		_consumingMana = true;
		ItemManaTaskManager.getInstance().add(this);
	}
	
	/**
	 * Checks if the item can be attacked by a specific creature.<br>
	 * This method currently always returns {@code false}.
	 * @param attacker The {@code Creature} attempting to attack the item.
	 * @return {@code false} regardless of the input.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		return false;
	}
	
	/**
	 * Retrieves the list of stat functions for a specific item based on a creature.<br>
	 * This method uses the {@code ItemTemplate} to determine applicable stats.
	 * @param creature The {@code Creature} used to calculate the statistics.
	 * @return A {@code List} of {@code AbstractFunction} objects.
	 */
	public List<AbstractFunction> getStatFuncs(Creature creature)
	{
		return _itemTemplate.getStatFuncs(this, creature);
	}
	
	/**
	 * Updates the current item information in the database.<br>
	 * This method saves the state of the {@code Item} instance to the persistent storage.
	 */
	public void updateDatabase()
	{
		updateDatabase(false);
	}
	
	/**
	 * Updates the current item data in the database.<br>
	 * This method handles inserting, updating, or removing records based on the item state.<br>
	 * It respects the {@code GeneralConfig.LAZY_ITEMS_UPDATE} setting unless forced.
	 * @param force If {@code true}, the update will occur regardless of lazy loading settings.
	 */
	public void updateDatabase(boolean force)
	{
		_dbLock.lock();
		
		try
		{
			if (_existsInDb)
			{
				if ((_ownerId == 0) || (_loc == ItemLocation.VOID) || (_loc == ItemLocation.REFUND) || ((_count == 0) && (_loc != ItemLocation.LEASE)))
				{
					removeFromDb();
				}
				else if (!GeneralConfig.LAZY_ITEMS_UPDATE || force)
				{
					updateInDb();
				}
			}
			else
			{
				if ((_ownerId == 0) || (_loc == ItemLocation.VOID) || (_loc == ItemLocation.REFUND) || ((_count == 0) && (_loc != ItemLocation.LEASE)))
				{
					return;
				}
				
				insertIntoDb();
			}
		}
		finally
		{
			_dbLock.unlock();
		}
	}
	
	/**
	 * Creates an {@code Item} instance from a database result set.<br>
	 * This method maps the columns in the {@code ResultSet} to the properties of a new item.<br>
	 * It handles data extraction for attributes like count, location, and enchant levels.<br>
	 * Returns {@code null} if any error occurs during restoration or if the template is missing.
	 * @param ownerId The unique identifier of the player who owns the item.
	 * @param rs The {@code ResultSet} containing the database row for the item.
	 * @return The restored {@code Item} object, or {@code null} if creation fails.
	 */
	public static Item restoreFromDb(int ownerId, ResultSet rs)
	{
		Item inst = null;
		int objectId;
		int itemId;
		int locData;
		int enchantLevel;
		int customType1;
		int customType2;
		int manaLeft;
		long time;
		long count;
		ItemLocation loc;
		try
		{
			objectId = rs.getInt(1);
			itemId = rs.getInt("item_id");
			count = rs.getLong("count");
			loc = ItemLocation.valueOf(rs.getString("loc"));
			locData = rs.getInt("loc_data");
			enchantLevel = rs.getInt("enchant_level");
			customType1 = rs.getInt("custom_type1");
			customType2 = rs.getInt("custom_type2");
			manaLeft = rs.getInt("mana_left");
			time = rs.getLong("time");
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore an item owned by " + ownerId + " from DB:", e);
			return null;
		}
		
		final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
		if (item == null)
		{
			LOGGER.severe("Item item_id=" + itemId + " not known, object_id=" + objectId);
			return null;
		}
		
		inst = new Item(objectId, item);
		inst._ownerId = ownerId;
		inst.setCount(count);
		inst._enchantLevel = enchantLevel;
		inst._type1 = customType1;
		inst._type2 = customType2;
		inst._loc = loc;
		inst._locData = locData;
		inst._existsInDb = true;
		inst._storedInDb = true;
		
		// Setup life time for shadow weapons.
		inst._mana = manaLeft;
		inst._time = time;
		
		// load augmentation and elemental enchant
		if (inst.isEquipable())
		{
			inst.restoreAttributes();
		}
		
		return inst;
	}
	
	/**
	 * Drops the item into the world at a specific location.<br>
	 * This method handles position validation and updates the visible object list.<br>
	 * It also manages ownership and triggers relevant events if dropped by a player.
	 * @param dropper The {@code Creature} that drops the item, or {@code null} for a global drop.
	 * @param locX The target X coordinate.
	 * @param locY The target Y coordinate.
	 * @param locZ The target Z coordinate.
	 */
	public void dropMe(Creature dropper, int locX, int locY, int locZ)
	{
		int x = locX;
		int y = locY;
		int z = locZ;
		
		if (dropper != null)
		{
			final Instance instance = dropper.getInstanceWorld();
			final Location dropDest = GeoEngine.getInstance().getValidLocation(dropper.getX(), dropper.getY(), dropper.getZ(), x, y, z, instance);
			x = dropDest.getX();
			y = dropDest.getY();
			z = dropDest.getZ();
			setInstance(instance); // Inherit instancezone when dropped in visible world.
		}
		else
		{
			setInstance(null); // No dropper? Make it a global item...
		}
		
		// Set the x,y,z position of the Item dropped and update its world region.
		setSpawned(true);
		setXYZ(x, y, z);
		
		setDropTime(System.currentTimeMillis());
		setDropperObjectId(dropper != null ? dropper.getObjectId() : 0); // Set the dropper Id for the knownlist packets in sendInfo.
		
		// Add the Item dropped in the world as a visible object.
		final WorldRegion region = getWorldRegion();
		region.addVisibleObject(this);
		World.addVisibleObject(this, region);
		if (GeneralConfig.SAVE_DROPPED_ITEM)
		{
			ItemsOnGroundManager.getInstance().save(this);
		}
		
		setDropperObjectId(0); // Set the dropper Id back to 0 so it no longer shows the drop packet.
		
		if ((dropper != null) && dropper.isPlayer())
		{
			_owner = null;
			
			// Notify to scripts
			final ItemTemplate template = getTemplate();
			if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_DROP, template))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemDrop(dropper.asPlayer(), this, new Location(x, y, z)), template);
			}
		}
	}
	
	/**
	 * Updates the current item data in the database.<br>
	 * This method saves properties like owner ID, count, and location.<br>
	 * It also updates augmentation and elemental data if they exist.
	 */
	private void updateInDb()
	{
		if (!_existsInDb || _wear || _storedInDb)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE items SET owner_id=?,count=?,loc=?,loc_data=?,enchant_level=?,custom_type1=?,custom_type2=?,mana_left=?,time=? WHERE object_id = ?"))
		{
			ps.setInt(1, _ownerId);
			ps.setLong(2, _count);
			ps.setString(3, _loc.name());
			ps.setInt(4, _locData);
			ps.setInt(5, _enchantLevel);
			ps.setInt(6, _type1);
			ps.setInt(7, _type2);
			ps.setInt(8, _mana);
			ps.setLong(9, _time);
			ps.setInt(10, getObjectId());
			ps.executeUpdate();
			_existsInDb = true;
			_storedInDb = true;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not update item " + this + " in DB: Reason: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the current item data to the database.<br>
	 * This method checks if the item is already stored or currently worn before inserting.<br>
	 * It updates related options and elements if they exist.
	 */
	private void insertIntoDb()
	{
		if (_existsInDb || (getObjectId() == 0) || _wear)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO items (owner_id,item_id,count,loc,loc_data,enchant_level,object_id,custom_type1,custom_type2,mana_left,time) VALUES (?,?,?,?,?,?,?,?,?,?,?)"))
		{
			ps.setInt(1, _ownerId);
			ps.setInt(2, _itemId);
			ps.setLong(3, _count);
			ps.setString(4, _loc.name());
			ps.setInt(5, _locData);
			ps.setInt(6, _enchantLevel);
			ps.setInt(7, getObjectId());
			ps.setInt(8, _type1);
			ps.setInt(9, _type2);
			ps.setInt(10, _mana);
			ps.setLong(11, _time);
			
			ps.executeUpdate();
			_existsInDb = true;
			_storedInDb = true;
			
			if (_augmentation != null)
			{
				updateItemAttributes(con);
			}
			
			if (_elementals != null)
			{
				updateItemElements(con);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not insert item " + this + " into DB: Reason: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Removes the item data from the database.<br>
	 * This method deletes records from multiple tables associated with this object.<br>
	 * It only executes if the item exists in the database and is not currently worn.
	 */
	private void removeFromDb()
	{
		if (!_existsInDb || _wear)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM items WHERE object_id = ?"))
			{
				ps.setInt(1, getObjectId());
				ps.executeUpdate();
				_existsInDb = false;
				_storedInDb = false;
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM item_augmentations WHERE itemId = ?"))
			{
				ps.setInt(1, getObjectId());
				ps.executeUpdate();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM item_elementals WHERE itemId = ?"))
			{
				ps.setInt(1, getObjectId());
				ps.executeUpdate();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM item_variables WHERE id = ?"))
			{
				ps.setInt(1, getObjectId());
				ps.executeUpdate();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not delete item " + this + " in DB: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Cancels the active loot schedule for this item.<br>
	 * This method sets the {@code _itemLootShedule} to {@code null}.
	 */
	public void resetOwnerTimer()
	{
		if (_itemLootShedule != null)
		{
			_itemLootShedule.cancel(true);
			_itemLootShedule = null;
		}
	}
	
	/**
	 * Sets the scheduled task for item looting.<br>
	 * This method assigns a {@code ScheduledFuture<?>} to the internal schedule variable.
	 * @param sf The {@code ScheduledFuture<?>} representing the loot schedule.
	 */
	public void setItemLootShedule(ScheduledFuture<?> sf)
	{
		_itemLootShedule = sf;
	}
	
	/**
	 * Retrieves the scheduled task for item looting.<br>
	 * This returns a {@code ScheduledFuture} object representing the loot process.
	 * @return The {@code ScheduledFuture} for the item loot schedule.
	 */
	public ScheduledFuture<?> getItemLootShedule()
	{
		return _itemLootShedule;
	}
	
	/**
	 * Sets whether the item is protected.<br>
	 * Use {@code true} to protect the item from being moved or modified.<br>
	 * Use {@code false} to allow normal interactions.
	 * @param isProtected The protection status of the item.
	 */
	public void setProtected(boolean isProtected)
	{
		_protected = isProtected;
	}
	
	/**
	 * Checks if the item is currently protected.<br>
	 * This status determines if the item can be moved or interacted with by others.
	 * @return {@code true} if the item is protected, {@code false} otherwise.
	 */
	public boolean isProtected()
	{
		return _protected;
	}
	
	/**
	 * Checks if the item is a night lure.<br>
	 * This method verifies if the {@code _itemId} falls within specific ranges.<br>
	 * It returns {@code true} for items with IDs between 8505 and 8513, or ID 8485.
	 * @return {@code true} if the item is a night lure, {@code false} otherwise.
	 */
	public boolean isNightLure()
	{
		return (((_itemId >= 8505) && (_itemId <= 8513)) || (_itemId == 8485));
	}
	
	/**
	 * Updates the internal state for decreasing the item count.<br>
	 * This method sets the {@code _decrease} flag based on the provided value.
	 * @param decrease The boolean value to set for the decrease operation.
	 */
	public void setCountDecrease(boolean decrease)
	{
		_decrease = decrease;
	}
	
	/**
	 * Checks if the item count is currently decreasing.
	 * @return {@code true} if the count is decreasing, {@code false} otherwise.
	 */
	public boolean getCountDecrease()
	{
		return _decrease;
	}
	
	/**
	 * Sets the initial count for this item.<br>
	 * This value is used during the initialization process.
	 * @param initCount The number of items to set as the initial count.
	 */
	public void setInitCount(int initCount)
	{
		_initCount = initCount;
	}
	
	/**
	 * Retrieves the initial count of this item.<br>
	 * This value represents the quantity at the time of initialization.
	 * @return the initial count as a {@code long}.
	 */
	public long getInitCount()
	{
		return _initCount;
	}
	
	/**
	 * Resets the item count to its initial value.<br>
	 * This method is only called if the {@code _decrease} flag is true.<br>
	 * It uses the stored {@code _initCount} value.
	 */
	public void restoreInitCount()
	{
		if (_decrease)
		{
			setCount(_initCount);
		}
	}
	
	/**
	 * Checks if the item has a time limit.<br>
	 * Returns {@code true} if the time value is greater than {@code 0}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the item is time limited, {@code false} otherwise.
	 */
	public boolean isTimeLimitedItem()
	{
		return _time > 0;
	}
	
	/**
	 * Retrieves the current time of the item.
	 * @return the current time as a {@code long} value.
	 */
	public long getTime()
	{
		return _time;
	}
	
	/**
	 * Calculates the time remaining for this item.<br>
	 * It subtracts the current system time from the expiration timestamp.
	 * @return The remaining time in milliseconds as a {@code long}.
	 */
	public long getRemainingTime()
	{
		return _time - System.currentTimeMillis();
	}
	
	/**
	 * Handles the expiration of an item.<br>
	 * This method removes the item from the player's inventory or warehouse.<br>
	 * It also sends a notification to the player that the item has expired.
	 */
	public void endOfLife()
	{
		final Player player = asPlayer();
		if (player == null)
		{
			return;
		}
		
		if (isEquipped())
		{
			final InventoryUpdate iu = new InventoryUpdate();
			for (Item item : player.getInventory().unEquipItemInSlotAndRecord(getLocationSlot()))
			{
				item.unChargeAllShots();
				iu.addModifiedItem(item);
			}
			
			player.sendInventoryUpdate(iu);
			player.broadcastUserInfo();
		}
		
		if (_loc != ItemLocation.WAREHOUSE)
		{
			// Destroy.
			player.getInventory().destroyItem(ItemProcessType.DESTROY, this, player, null);
			
			// Send update.
			final InventoryUpdate iu = new InventoryUpdate();
			iu.addRemovedItem(this);
			player.sendInventoryUpdate(iu);
			
			final StatusUpdate su = new StatusUpdate(player);
			su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
			player.sendPacket(su);
		}
		else
		{
			player.getWarehouse().destroyItem(ItemProcessType.DESTROY, this, player, null);
		}
		
		player.sendPacket(SystemMessageId.THE_LIMITED_TIME_ITEM_HAS_DISAPPEARED_BECAUSE_THE_REMAINING_TIME_RAN_OUT);
		
		// Delete from world. (redundant - already removed by destroyItem)
		// World.removeObject(this);
	}
	
	/**
	 * Schedules the expiration task for this item.<br>
	 * This method checks if the item has a limited lifetime.<br>
	 * If the time has expired, it calls {@code endOfLife()}.<br>
	 * Otherwise, it adds the item to the {@code ItemLifeTimeTaskManager} for tracking.
	 */
	public void scheduleLifeTimeTask()
	{
		if (!isTimeLimitedItem())
		{
			return;
		}
		
		if (getRemainingTime() <= 0)
		{
			endOfLife();
		}
		else
		{
			ItemLifeTimeTaskManager.getInstance().add(this, getTime());
		}
	}
	
	/**
	 * Updates the bonuses for all elemental effects on an item.<br>
	 * This method checks if any elementals exist before applying updates.<br>
	 * It iterates through each {@code Elementals} object and calls its update method.
	 * @param player The {@code Player} who owns the item.
	 */
	public void updateElementAttrBonus(Player player)
	{
		if (_elementals == null)
		{
			return;
		}
		
		for (Elementals elm : _elementals)
		{
			elm.updateBonus(player, isArmor());
		}
	}
	
	/**
	 * Removes all bonuses provided by elemental items from the player.<br>
	 * This method iterates through all active elementals and calls their remove bonus logic.
	 * @param player The {@code Player} instance to remove bonuses from.
	 */
	public void removeElementAttrBonus(Player player)
	{
		if (_elementals == null)
		{
			return;
		}
		
		for (Elementals elm : _elementals)
		{
			elm.removeBonus(player);
		}
	}
	
	/**
	 * Sets the unique identifier for the dropper object.<br>
	 * This value is used to link the item to a specific dropper entity.
	 * @param id The {@code int} ID of the dropper object.
	 */
	public void setDropperObjectId(int id)
	{
		_dropperObjectId = id;
	}
	
	/**
	 * Sends the necessary network packet to a {@code Player}.<br>
	 * This method determines whether to send a {@code DropItem} or {@code SpawnItem} packet.<br>
	 * The choice depends on whether the item was dropped by another object.
	 * @param player The {@code Player} who will receive the information.
	 */
	@Override
	public void sendInfo(Player player)
	{
		if (_dropperObjectId != 0)
		{
			player.sendPacket(new DropItem(this, _dropperObjectId));
		}
		else
		{
			player.sendPacket(new SpawnItem(this));
		}
	}
	
	/**
	 * Retrieves the current drop protection status.<br>
	 * This value determines if the item can be dropped by the owner.
	 * @return the {@code DropProtection} status of this item.
	 */
	public DropProtection getDropProtection()
	{
		return _dropProtection;
	}
	
	/**
	 * Checks if the item has been published.
	 * @return {@code true} if the item is published, {@code false} otherwise.
	 */
	public boolean isPublished()
	{
		return _published;
	}
	
	/**
	 * Updates the publication status of this item.<br>
	 * Sets the {@code _published} flag to {@code true}.
	 */
	public void publish()
	{
		_published = true;
	}
	
	/**
	 * Removes the item from the world if dropped items are set to save in the configuration.<br>
	 * This method then calls the parent {@code decayMe()} logic.
	 * @return {@code true} if the item was successfully decayed, and {@code false} otherwise.
	 */
	@Override
	public boolean decayMe()
	{
		if (GeneralConfig.SAVE_DROPPED_ITEM)
		{
			ItemsOnGroundManager.getInstance().removeObject(this);
		}
		
		return super.decayMe();
	}
	
	/**
	 * Checks if the item is designated as a quest item.<br>
	 * This method retrieves the status from the {@code ItemTemplate}.
	 * @return {@code true} if it is a quest item, {@code false} otherwise.
	 */
	public boolean isQuestItem()
	{
		return _itemTemplate.isQuestItem();
	}
	
	/**
	 * Checks if the item can be affected by elements.<br>
	 * This check only applies if the item is in an {@code Inventory} or on a {@code Paperdoll}.<br>
	 * It returns the value from the associated {@code ItemTemplate}.
	 * @return {@code true} if the item is elementable and in a valid location, {@code false} otherwise.
	 */
	public boolean isElementable()
	{
		return ((_loc == ItemLocation.INVENTORY) || (_loc == ItemLocation.PAPERDOLL)) && _itemTemplate.isElementable();
	}
	
	/**
	 * Checks if the item can be transported as freight.<br>
	 * This method returns the value from the associated {@code ItemTemplate}.
	 * @return {@code true} if the item is freightable, {@code false} otherwise.
	 */
	public boolean isFreightable()
	{
		return _itemTemplate.isFreightable();
	}
	
	/**
	 * Retrieves the skill cooldown time for this item.<br>
	 * This value is fetched from the {@code ItemTemplate}.
	 * @return The cooldown time as an {@code int}.
	 */
	public int useSkillDisTime()
	{
		return _itemTemplate.useSkillDisTime();
	}
	
	/**
	 * Retrieves the enchantment level of this item.<br>
	 * This method checks if the owner is in Olympiad mode.<br>
	 * If so, it caps the level based on {@code OlympiadConfig} limits.
	 * @return The effective enchantment level as an {@code int}.
	 */
	public int getOlyEnchantLevel()
	{
		final Player player = asPlayer();
		int enchant = _enchantLevel;
		
		if (player == null)
		{
			return enchant;
		}
		
		if (player.isInOlympiadMode() && (OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT >= 0) && (enchant > OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT))
		{
			enchant = OlympiadConfig.OLYMPIAD_ENCHANT_LIMIT;
		}
		
		return enchant;
	}
	
	/**
	 * Retrieves the default enchantment level for this item.<br>
	 * This value is fetched from the {@code ItemTemplate}.
	 * @return the default enchantment level as an {@code int}.
	 */
	public int getDefaultEnchantLevel()
	{
		return _itemTemplate.getDefaultEnchantLevel();
	}
	
	/**
	 * Checks if the item provides passive skills.<br>
	 * This is true only for enchantment attribute runes located in an inventory.<br>
	 * The item must have a valid owner and contain normal skills.
	 * @return {@code true} if the item has passive skills, {@code false} otherwise.
	 */
	public boolean hasPassiveSkills()
	{
		final ItemType itemType = _itemTemplate.getItemType();
		return ((itemType == EtcItemType.RUNE) || (itemType == EtcItemType.RUNE_SELECT)) && (_loc == ItemLocation.INVENTORY) && (_ownerId > 0) && _itemTemplate.hasSkills();
	}
	
	/**
	 * Applies skills from this item to the owner.<br>
	 * This method checks if the item is equipped or has passive skills.<br>
	 * It then adds normal and enchantment passive skills to the {@code Player}.<br>
	 * If a skill already exists, it updates the level if necessary.
	 */
	public void giveSkillsToOwner()
	{
		if (!_itemTemplate.hasSkills())
		{
			return;
		}
		
		if (!isEquipped() && !hasPassiveSkills())
		{
			return;
		}
		
		final Player player = asPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_itemTemplate.getItemType() == EtcItemType.RUNE_SELECT)
		{
			applyRuneSelectSkill(player, false);
			return;
		}
		
		for (SkillHolder holder : _itemTemplate.getSkills())
		{
			final Skill skill = holder.getSkill();
			if (skill.isPassive())
			{
				player.addSkill(skill, false);
			}
		}
	}
	
	/**
	 * Removes skills from the owner of this item.<br>
	 * This method checks for passive skills provided by the item template.<br>
	 * It removes skills if they no longer meet the required conditions or levels.<br>
	 * Finally, it refreshes the inventory skills for the player.
	 */
	public void removeSkillsFromOwner()
	{
		if (!hasPassiveSkills())
		{
			return;
		}
		
		final Player player = asPlayer();
		if (player != null)
		{
			if (_itemTemplate.getItemType() == EtcItemType.RUNE_SELECT)
			{
				applyRuneSelectSkill(player, true);
				return;
			}
			
			for (SkillHolder holder : _itemTemplate.getSkills())
			{
				final Skill skill = holder.getSkill();
				if (skill.isPassive())
				{
					player.removeSkill(skill, false, true);
				}
			}
		}
	}
	
	/**
	 * Grants the rune_select skill at the level the owner's runes earn.<br>
	 * Every rune of the same family raises the level by one, up to the highest level the template declares.
	 * @param player The owner of this item.
	 * @param excludeThis Set to {@code true} when this item is leaving the inventory, so it no longer counts.
	 */
	private void applyRuneSelectSkill(Player player, boolean excludeThis)
	{
		final SkillHolder[] holders = _itemTemplate.getSkills();
		final int skillId = holders[0].getSkillId();
		int maxLevel = 0;
		for (SkillHolder holder : holders)
		{
			if (holder.getSkillLevel() > maxLevel)
			{
				maxLevel = holder.getSkillLevel();
			}
		}
		
		// The inventory does not hold this item yet while it is being added, so it counts itself.
		long count = excludeThis ? 0 : getCount();
		for (Item item : player.getInventory().getItems())
		{
			if (item == this)
			{
				continue;
			}
			
			final ItemTemplate template = item.getTemplate();
			if ((template.getItemType() == EtcItemType.RUNE_SELECT) && template.hasSkills() && (template.getSkills()[0].getSkillId() == skillId))
			{
				count += item.getCount();
			}
		}
		
		if (count == 0)
		{
			player.removeSkill(holders[0].getSkill(), false, true);
			return;
		}
		
		player.addSkill(SkillData.getInstance().getSkill(skillId, (int) Math.min(count, maxLevel)), false);
	}
	
	/**
	 * Checks if the current object is an item.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the object is an item.
	 */
	@Override
	public boolean isItem()
	{
		return true;
	}
	
	/**
	 * Retrieves the {@code Player} who owns this item.<br>
	 * If the owner is not currently loaded, it attempts to fetch them using the {@code _ownerId}.
	 * @return the {@code Player} object owning the item, or {@code null} if no owner exists.
	 */
	@Override
	public Player asPlayer()
	{
		if ((_owner == null) && (_ownerId != 0))
		{
			_owner = World.getPlayer(_ownerId);
		}
		
		return _owner;
	}
	
	/**
	 * Retrieves the reuse delay for this item.<br>
	 * This value is fetched from the associated {@code ItemTemplate}.
	 * @return the reuse delay as an {@code int}.
	 */
	public int getEquipReuseDelay()
	{
		return _itemTemplate.getEquipReuseDelay();
	}
	
	/**
	 * Handles feedback when a player interacts with an item via a bypass command.<br>
	 * This method parses the {@code command} to identify specific scripts or events.<br>
	 * It triggers the appropriate event based on whether an event name is provided.
	 * @param player The {@code Player} who triggered the interaction.
	 * @param command The raw command string starting with "Script".
	 */
	public void onBypassFeedback(Player player, String command)
	{
		if (!command.startsWith("Script"))
		{
			return;
		}
		
		final String questName = command.substring(6);
		String event = null;
		final int idx = questName.indexOf(' ');
		if (idx > 0)
		{
			event = questName.substring(idx).trim();
		}
		
		if (event != null)
		{
			final ItemTemplate template = getTemplate();
			if (EventDispatcher.getInstance().hasListener(EventType.ON_ITEM_BYPASS_EVENT, template))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnItemBypassEvent(this, player, event), template);
			}
		}
		else
		{
			final ItemTemplate template = getTemplate();
			if (EventDispatcher.getInstance().hasListener(EventType.ON_ITEM_TALK, template))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnItemTalk(this, player), template);
			}
		}
	}
	
	/**
	 * Checks if the item has a specific shot type enabled.<br>
	 * This method compares the {@code shotsMask} against the mask of the provided {@code ShotType}.
	 * @param type The {@code ShotType} to check for.
	 * @return {@code true} if the shot type is included in the mask, otherwise {@code false}.
	 */
	@Override
	public boolean isChargedShot(ShotType type)
	{
		return (_shotsMask & type.getMask()) == type.getMask();
	}
	
	/**
	 * Updates the charged status of a specific shot type.<br>
	 * This method modifies the internal mask based on whether the shot is charged or not.
	 * @param type The {@code ShotType} to update.
	 * @param charged Set to {@code true} if the shot is charged, or {@code false} otherwise.
	 */
	@Override
	public void setChargedShot(ShotType type, boolean charged)
	{
		if (charged)
		{
			_shotsMask |= type.getMask();
		}
		else
		{
			_shotsMask &= ~type.getMask();
		}
	}
	
	/**
	 * Resets the shot mask to {@code 0}.<br>
	 * This clears all active shots for the item.
	 */
	public void unChargeAllShots()
	{
		_shotsMask = 0;
	}
	
	/**
	 * Retrieves the enchantment options for this item.<br>
	 * It returns specific options if they are defined in the data.<br>
	 * If no specific options exist, it returns the default values.
	 * @return an {@code int[]} array containing the enchantment options.
	 */
	public int[] getEnchantOptions()
	{
		final EnchantOptions op = EnchantItemOptionsData.getInstance().getOptions(this);
		if (op != null)
		{
			return op.getOptions();
		}
		
		return DEFAULT_ENCHANT_OPTIONS;
	}
	
	/**
	 * Removes all enchantment options from the item.<br>
	 * If the owner is not a {@code Player}, it clears the internal list immediately.<br>
	 * Otherwise, it removes each option from the player before clearing the list.
	 */
	public void clearEnchantStats()
	{
		final Player player = asPlayer();
		if (player == null)
		{
			_enchantOptions.clear();
			return;
		}
		
		for (Options op : _enchantOptions)
		{
			op.remove(player);
		}
		
		_enchantOptions.clear();
	}
	
	/**
	 * Applies the enchantment statistics of this item to the owner.<br>
	 * This method checks if the item is equipped and has valid enchant options.<br>
	 * It iterates through all active enchant IDs and applies their effects to the {@code Player}.
	 */
	public void applyEnchantStats()
	{
		final Player player = asPlayer();
		if (!isEquipped() || (player == null) || (getEnchantOptions() == DEFAULT_ENCHANT_OPTIONS))
		{
			return;
		}
		
		for (int id : getEnchantOptions())
		{
			final Options options = OptionData.getInstance().getOptions(id);
			if (options != null)
			{
				options.apply(player);
				_enchantOptions.add(options);
			}
			else if (id != 0)
			{
				LOGGER.info("Item applyEnchantStats could not find option " + id + " " + this + " " + player);
			}
		}
	}
	
	/**
	 * Sets the heading value for this item.<br>
	 * This updates the internal {@code heading} property.
	 * @param heading The new heading value to assign.
	 */
	@Override
	public void setHeading(int heading)
	{
	}
	
	/**
	 * Stops all active tasks associated with this item.<br>
	 * This method removes the item from {@code ItemLifeTimeTaskManager}.<br>
	 * It also removes the item from {@code ItemAppearanceTaskManager}.
	 */
	public void stopAllTasks()
	{
		ItemLifeTimeTaskManager.getInstance().remove(this);
	}
	
	/**
	 * Retrieves the variables associated with this item.<br>
	 * If no variables exist, a new {@code ItemVariables} object is created and added.
	 * @return the {@code ItemVariables} instance for this item.
	 */
	public ItemVariables getVariables()
	{
		final ItemVariables vars = getScript(ItemVariables.class);
		return vars != null ? vars : addScript(new ItemVariables(getObjectId()));
	}
	
	/**
	 * Retrieves the unique identifier for a transmog item.<br>
	 * This method checks if transmogs are enabled in {@code TransmogConfig}.<br>
	 * If disabled, it returns {@code 0}.<br>
	 * Otherwise, it returns the value stored under {@code ItemVariables.TRANSMOG_ID}.
	 * @return The transmog ID as an {@code int}.
	 */
	public int getTransmogId()
	{
		if (!TransmogConfig.ENABLE_TRANSMOG)
		{
			return 0;
		}
		
		return getVariables().getInt(ItemVariables.TRANSMOG_ID, 0);
	}
	
	/**
	 * Sets the unique identifier for a transmog effect.<br>
	 * This method updates the {@code TRANSMOG_ID} variable and saves it to the database.
	 * @param transmogId The new ID to assign to this item.
	 */
	public void setTransmogId(int transmogId)
	{
		final ItemVariables variables = getVariables();
		variables.set(ItemVariables.TRANSMOG_ID, transmogId);
		variables.storeMe();
	}
	
	/**
	 * Removes the transmog identifier from this item.<br>
	 * This method updates the internal variables and saves the changes to the database.
	 */
	public void removeTransmog()
	{
		getVariables().remove(ItemVariables.TRANSMOG_ID);
		getVariables().storeMe();
	}
	
	/**
	 * Returns a string representation of the item.<br>
	 * This includes the template name and the unique object ID.
	 * @return A string containing the item details.
	 */
	@Override
	public String toString()
	{
		final StringBuilder sb = new StringBuilder();
		sb.append(_itemTemplate);
		sb.append('[');
		sb.append(getObjectId());
		sb.append(']');
		return sb.toString();
	}
}
