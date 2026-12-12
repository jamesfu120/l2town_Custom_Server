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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.cache.PaperdollCache;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.custom.TransmogConfig;
import org.l2jmobius.gameserver.data.holders.ArmorSet;
import org.l2jmobius.gameserver.data.xml.ArmorSetData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemUnequip;
import org.l2jmobius.gameserver.mechanics.options.Augmentation;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.SkillCoolTime;

/**
 * This class manages the inventory system for entities.<br>
 * It handles the storage, organization, and manipulation of {@code Item} instances within a container.
 */
public abstract class Inventory extends ItemContainer
{
	protected static final Logger LOGGER = Logger.getLogger(Inventory.class.getName());
	
	public interface PaperdollListener
	{
		void notifyEquiped(int slot, Item inst, Inventory inventory);
		
		void notifyUnequiped(int slot, Item inst, Inventory inventory);
	}
	
	// Common Items
	public static final int ADENA_ID = 57;
	public static final int ANCIENT_ADENA_ID = 5575;
	
	public static final long MAX_ADENA = PlayerConfig.MAX_ADENA;
	
	public static final int PAPERDOLL_UNDER = 0;
	public static final int PAPERDOLL_HEAD = 1;
	public static final int PAPERDOLL_HAIR = 2;
	public static final int PAPERDOLL_HAIR2 = 3;
	public static final int PAPERDOLL_NECK = 4;
	public static final int PAPERDOLL_RHAND = 5;
	public static final int PAPERDOLL_CHEST = 6;
	public static final int PAPERDOLL_LHAND = 7;
	public static final int PAPERDOLL_REAR = 8;
	public static final int PAPERDOLL_LEAR = 9;
	public static final int PAPERDOLL_GLOVES = 10;
	public static final int PAPERDOLL_LEGS = 11;
	public static final int PAPERDOLL_FEET = 12;
	public static final int PAPERDOLL_RFINGER = 13;
	public static final int PAPERDOLL_LFINGER = 14;
	public static final int PAPERDOLL_LBRACELET = 15;
	public static final int PAPERDOLL_RBRACELET = 16;
	public static final int PAPERDOLL_DECO1 = 17;
	public static final int PAPERDOLL_DECO2 = 18;
	public static final int PAPERDOLL_DECO3 = 19;
	public static final int PAPERDOLL_DECO4 = 20;
	public static final int PAPERDOLL_DECO5 = 21;
	public static final int PAPERDOLL_DECO6 = 22;
	public static final int PAPERDOLL_CLOAK = 23;
	public static final int PAPERDOLL_BELT = 24;
	public static final int PAPERDOLL_TOTALSLOTS = 25;
	
	// Speed percentage mods
	public static final double MAX_ARMOR_WEIGHT = 12000;
	
	private final Item[] _paperdoll;
	private final PaperdollCache _paperdollCache = new PaperdollCache();
	private final List<PaperdollListener> _paperdollListeners;
	
	// protected to be accessed from child classes only
	protected int _totalWeight;
	
	// used to quickly check for using of items of special type
	private int _wearedMask;
	
	// Recorder of alterations in inventory
	private static class ChangeRecorder implements PaperdollListener
	{
		private final Inventory _inventory;
		private final Collection<Item> _changed = new ArrayDeque<>(1);
		
		/**
		 * Constructor of the ChangeRecorder
		 * @param inventory
		 */
		ChangeRecorder(Inventory inventory)
		{
			_inventory = inventory;
			_inventory.addPaperdollListener(this);
		}
		
		/**
		 * Add alteration in inventory when item equipped
		 * @param slot
		 * @param item
		 * @param inventory
		 */
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			_changed.add(item);
		}
		
		/**
		 * Add alteration in inventory when item unequipped
		 * @param slot
		 * @param item
		 * @param inventory
		 */
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			_changed.add(item);
		}
		
		/**
		 * Returns alterations in inventory
		 * @return Collection<Item> : Collection of altered items
		 */
		public Collection<Item> getChangedItems()
		{
			return _changed;
		}
	}
	
	private static class BowCrossRodListener implements PaperdollListener
	{
		private static BowCrossRodListener instance = new BowCrossRodListener();
		
		public static BowCrossRodListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			if (slot != PAPERDOLL_RHAND)
			{
				return;
			}
			
			if (item.getItemType() == WeaponType.BOW)
			{
				final Item arrow = inventory.getPaperdollItem(PAPERDOLL_LHAND);
				if (arrow != null)
				{
					inventory.setPaperdollItem(PAPERDOLL_LHAND, null);
				}
			}
			else if (item.getItemType() == WeaponType.CROSSBOW)
			{
				final Item bolts = inventory.getPaperdollItem(PAPERDOLL_LHAND);
				if (bolts != null)
				{
					inventory.setPaperdollItem(PAPERDOLL_LHAND, null);
				}
			}
			else if (item.getItemType() == WeaponType.FISHINGROD)
			{
				final Item lure = inventory.getPaperdollItem(PAPERDOLL_LHAND);
				if (lure != null)
				{
					inventory.setPaperdollItem(PAPERDOLL_LHAND, null);
				}
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			if (slot != PAPERDOLL_RHAND)
			{
				return;
			}
			
			if (item.getItemType() == WeaponType.BOW)
			{
				final Item arrow = inventory.findArrowForBow(item.getTemplate());
				if (arrow != null)
				{
					inventory.setPaperdollItem(PAPERDOLL_LHAND, arrow);
				}
			}
			else if (item.getItemType() == WeaponType.CROSSBOW)
			{
				final Item bolts = inventory.findBoltForCrossBow(item.getTemplate());
				if (bolts != null)
				{
					inventory.setPaperdollItem(PAPERDOLL_LHAND, bolts);
				}
			}
		}
	}
	
	private static class StatsListener implements PaperdollListener
	{
		private static StatsListener instance = new StatsListener();
		
		public static StatsListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			inventory.getOwner().getStat().recalculateStats(true);
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			inventory.getOwner().getStat().recalculateStats(true);
		}
	}
	
	private static class ItemSkillsListener implements PaperdollListener
	{
		private static ItemSkillsListener instance = new ItemSkillsListener();
		
		public static ItemSkillsListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayer())
			{
				return;
			}
			
			final Player player = inventory.getOwner().asPlayer();
			Skill enchant4Skill;
			Skill itemSkill;
			final ItemTemplate it = item.getTemplate();
			boolean update = false;
			boolean updateTimeStamp = false;
			
			// Remove augmentation bonuses on unequip.
			if (item.isAugmented())
			{
				item.getAugmentation().removeBonus(player);
			}
			
			item.removeElementAttrBonus(player);
			
			// Remove skills bestowed from +4 armor.
			if (item.getEnchantLevel() >= 4)
			{
				enchant4Skill = it.getEnchant4Skill();
				if (enchant4Skill != null)
				{
					player.removeSkill(enchant4Skill, false, enchant4Skill.isPassive());
					update = true;
				}
			}
			
			item.clearEnchantStats();
			
			final SkillHolder[] skills = it.getSkills();
			if (skills != null)
			{
				for (SkillHolder skillInfo : skills)
				{
					if (skillInfo == null)
					{
						continue;
					}
					
					itemSkill = skillInfo.getSkill();
					if (itemSkill != null)
					{
						player.removeSkill(itemSkill, false, itemSkill.isPassive());
						update = true;
					}
					else
					{
						LOGGER.warning("Inventory.ItemSkillsListener.Weapon: Incorrect skill: " + skillInfo + ".");
					}
				}
			}
			
			if (item.isArmor())
			{
				for (Item itm : inventory.getItems())
				{
					if (!itm.isEquipped() || (itm.getTemplate().getSkills() == null) || itm.equals(item))
					{
						continue;
					}
					
					for (SkillHolder sk : itm.getTemplate().getSkills())
					{
						if (player.getSkillLevel(sk.getSkillId()) != 0)
						{
							continue;
						}
						
						itemSkill = sk.getSkill();
						if (itemSkill != null)
						{
							player.addSkill(itemSkill, false);
							if (itemSkill.isActive())
							{
								if (!player.hasSkillReuse(itemSkill.getReuseHashCode()))
								{
									final int equipDelay = itm.getEquipReuseDelay();
									if (equipDelay > 0)
									{
										player.addTimeStamp(itemSkill, equipDelay);
										player.disableSkill(itemSkill, equipDelay);
									}
								}
								
								updateTimeStamp = true;
							}
							
							update = true;
						}
					}
				}
			}
			
			// Apply skill, if weapon have "skills on unequip".
			final Skill unequipSkill = it.getUnequipSkill();
			if (unequipSkill != null)
			{
				unequipSkill.activateSkill(player, Collections.singletonList(player));
			}
			
			if (update)
			{
				player.sendSkillList();
				
				if (updateTimeStamp)
				{
					player.sendPacket(new SkillCoolTime(player));
				}
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayer())
			{
				return;
			}
			
			final Player player = inventory.getOwner().asPlayer();
			Skill enchant4Skill;
			Skill itemSkill;
			final ItemTemplate it = item.getTemplate();
			boolean update = false;
			boolean updateTimeStamp = false;
			
			// Apply augmentation bonuses on equip.
			if (item.isAugmented())
			{
				item.getAugmentation().applyBonus(player);
			}
			
			item.updateElementAttrBonus(player);
			
			// Add skills bestowed from +4 armor.
			if (item.getEnchantLevel() >= 4)
			{
				enchant4Skill = it.getEnchant4Skill();
				if (enchant4Skill != null)
				{
					player.addSkill(enchant4Skill, false);
					update = true;
				}
			}
			
			item.applyEnchantStats();
			
			final SkillHolder[] skills = it.getSkills();
			if (skills != null)
			{
				for (SkillHolder skillInfo : skills)
				{
					if (skillInfo == null)
					{
						continue;
					}
					
					itemSkill = skillInfo.getSkill();
					if (itemSkill != null)
					{
						itemSkill.setReferenceItemId(item.getId());
						player.addSkill(itemSkill, false);
						if (itemSkill.isActive())
						{
							if (!player.hasSkillReuse(itemSkill.getReuseHashCode()))
							{
								final int equipDelay = item.getEquipReuseDelay();
								if (equipDelay > 0)
								{
									player.addTimeStamp(itemSkill, equipDelay);
									player.disableSkill(itemSkill, equipDelay);
								}
							}
							
							updateTimeStamp = true;
						}
						
						update = true;
					}
					else
					{
						LOGGER.warning("Inventory.ItemSkillsListener.Weapon: Incorrect skill: " + skillInfo + ".");
					}
				}
			}
			
			if (update)
			{
				player.sendSkillList();
				
				if (updateTimeStamp)
				{
					player.sendPacket(new SkillCoolTime(player));
				}
			}
		}
	}
	
	private static class ArmorSetListener implements PaperdollListener
	{
		private static ArmorSetListener instance = new ArmorSetListener();
		
		public static ArmorSetListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayer())
			{
				return;
			}
			
			final Player player = inventory.getOwner().asPlayer();
			
			// Checks if player is wearing a chest item.
			final Item chestItem = inventory.getPaperdollItem(PAPERDOLL_CHEST);
			if (chestItem == null)
			{
				return;
			}
			
			// Checks for armor set for the equipped chest.
			if (!ArmorSetData.getInstance().isArmorSet(chestItem.getId()))
			{
				return;
			}
			
			final ArmorSet armorSet = ArmorSetData.getInstance().getSet(chestItem.getId());
			boolean update = false;
			boolean updateTimeStamp = false;
			
			// Checks if equipped item is part of set.
			if (armorSet.containItem(slot, item.getId()))
			{
				if (armorSet.containAll(player))
				{
					Skill itemSkill;
					final List<SkillHolder> skills = armorSet.getSkills();
					if (skills != null)
					{
						for (SkillHolder holder : skills)
						{
							itemSkill = holder.getSkill();
							if (itemSkill != null)
							{
								player.addSkill(itemSkill, false);
								if (itemSkill.isActive())
								{
									if (!player.hasSkillReuse(itemSkill.getReuseHashCode()))
									{
										final int equipDelay = item.getEquipReuseDelay();
										if (equipDelay > 0)
										{
											player.addTimeStamp(itemSkill, equipDelay);
											player.disableSkill(itemSkill, equipDelay);
										}
									}
									
									updateTimeStamp = true;
								}
								
								update = true;
							}
							else
							{
								LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
							}
						}
					}
					
					if (armorSet.containShield(player)) // has shield from set
					{
						for (SkillHolder holder : armorSet.getShieldSkillId())
						{
							if (holder.getSkill() != null)
							{
								player.addSkill(holder.getSkill(), false);
								update = true;
							}
							else
							{
								LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
							}
						}
					}
					
					if (armorSet.isEnchanted6(player)) // has all parts of set enchanted to 6 or more
					{
						for (SkillHolder holder : armorSet.getEnchant6skillId())
						{
							if (holder.getSkill() != null)
							{
								player.addSkill(holder.getSkill(), false);
								update = true;
							}
							else
							{
								LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
							}
						}
					}
				}
			}
			else if (armorSet.containShield(item.getId()) && armorSet.containAll(player))
			{
				for (SkillHolder holder : armorSet.getShieldSkillId())
				{
					if (holder.getSkill() != null)
					{
						player.addSkill(holder.getSkill(), false);
						update = true;
					}
					else
					{
						LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
					}
				}
			}
			
			if (update)
			{
				player.sendSkillList();
				
				if (updateTimeStamp)
				{
					player.sendPacket(new SkillCoolTime(player));
				}
			}
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayer())
			{
				return;
			}
			
			final Player player = inventory.getOwner().asPlayer();
			boolean remove = false;
			Skill itemSkill;
			List<SkillHolder> skills = null;
			List<SkillHolder> shieldSkill = null; // shield skill
			List<SkillHolder> skillId6 = null; // enchant +6 skill
			if (slot == PAPERDOLL_CHEST)
			{
				if (!ArmorSetData.getInstance().isArmorSet(item.getId()))
				{
					return;
				}
				
				final ArmorSet armorSet = ArmorSetData.getInstance().getSet(item.getId());
				remove = true;
				skills = armorSet.getSkills();
				shieldSkill = armorSet.getShieldSkillId();
				skillId6 = armorSet.getEnchant6skillId();
			}
			else
			{
				final Item chestItem = inventory.getPaperdollItem(PAPERDOLL_CHEST);
				if (chestItem == null)
				{
					return;
				}
				
				final ArmorSet armorSet = ArmorSetData.getInstance().getSet(chestItem.getId());
				if (armorSet == null)
				{
					return;
				}
				
				if (armorSet.containItem(slot, item.getId())) // removed part of set
				{
					remove = true;
					skills = armorSet.getSkills();
					shieldSkill = armorSet.getShieldSkillId();
					skillId6 = armorSet.getEnchant6skillId();
				}
				else if (armorSet.containShield(item.getId())) // removed shield
				{
					remove = true;
					shieldSkill = armorSet.getShieldSkillId();
				}
			}
			
			if (remove)
			{
				if (skills != null)
				{
					for (SkillHolder holder : skills)
					{
						itemSkill = holder.getSkill();
						if (itemSkill != null)
						{
							player.removeSkill(itemSkill, false, itemSkill.isPassive());
						}
						else
						{
							LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
						}
					}
				}
				
				if (shieldSkill != null)
				{
					for (SkillHolder holder : shieldSkill)
					{
						itemSkill = holder.getSkill();
						if (itemSkill != null)
						{
							player.removeSkill(itemSkill, false, itemSkill.isPassive());
						}
						else
						{
							LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
						}
					}
				}
				
				if (skillId6 != null)
				{
					for (SkillHolder holder : skillId6)
					{
						itemSkill = holder.getSkill();
						if (itemSkill != null)
						{
							player.removeSkill(itemSkill, false, itemSkill.isPassive());
						}
						else
						{
							LOGGER.warning("Inventory.ArmorSetListener: Incorrect skill: " + holder + ".");
						}
					}
				}
				
				player.checkItemRestriction();
				player.sendSkillList();
			}
		}
	}
	
	private static class BraceletListener implements PaperdollListener
	{
		private static BraceletListener instance = new BraceletListener();
		
		public static BraceletListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Player player = item.asPlayer();
			if ((player != null) && player.isChangingClass())
			{
				return;
			}
			
			if (item.getTemplate().getBodyPart() == BodyPart.R_BRACELET)
			{
				inventory.unEquipItemInSlot(PAPERDOLL_DECO1);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO2);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO3);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO4);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO5);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO6);
			}
		}
		
		// Note (April 3, 2009): Currently on equip, talismans do not display properly, do we need checks here to fix this?
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	/**
	 * Initializes a new instance of the {@code Inventory} class.<br>
	 * Sets up the internal paperdoll slots and listener lists.<br>
	 * Registers specific listeners if the inventory belongs to a {@code Player}.
	 */
	protected Inventory()
	{
		_paperdoll = new Item[PAPERDOLL_TOTALSLOTS];
		_paperdollListeners = new ArrayList<>();
		if (this instanceof PlayerInventory)
		{
			addPaperdollListener(ArmorSetListener.getInstance());
			addPaperdollListener(BowCrossRodListener.getInstance());
			addPaperdollListener(ItemSkillsListener.getInstance());
			addPaperdollListener(BraceletListener.getInstance());
		}
		
		// common
		addPaperdollListener(StatsListener.getInstance());
	}
	
	protected abstract ItemLocation getEquipLocation();
	
	/**
	 * Creates a new instance of {@code ChangeRecorder}.<br>
	 * This recorder is linked to the current inventory.
	 * @return A new {@code ChangeRecorder} object.
	 */
	private ChangeRecorder newRecorder()
	{
		return new ChangeRecorder(this);
	}
	
	/**
	 * Removes an {@code Item} from the container and drops it into the world.<br>
	 * The method updates the owner, location, and database status of the item.<br>
	 * It returns the modified {@code Item} or {@code null} if the item is not found.
	 * @param process The type of process used to handle the item drop.
	 * @param item The {@code Item} instance to be removed from the container.
	 * @param actor The {@code Player} performing the action.
	 * @param reference An optional object used as a reference for the operation.
	 * @return The dropped {@code Item} or {@code null}.
	 */
	public Item dropItem(ItemProcessType process, Item item, Player actor, Object reference)
	{
		if (item == null)
		{
			return null;
		}
		
		synchronized (item)
		{
			if (!_items.contains(item))
			{
				return null;
			}
			
			removeItem(item);
			item.setOwnerId(process, 0, actor, reference);
			item.setItemLocation(ItemLocation.VOID);
			item.setLastChange(Item.REMOVED);
			
			item.updateDatabase();
			refreshWeight();
		}
		
		return item;
	}
	
	/**
	 * Drops a specific quantity of an item from the container.<br>
	 * This method finds the item by its {@code objectId}.<br>
	 * It handles both partial and full item drops based on the provided {@code count}.
	 * @param process The type of process used for the drop operation.
	 * @param objectId The unique identifier of the item to drop.
	 * @param count The amount of the item to remove from the container.
	 * @param actor The player performing the action.
	 * @param reference An optional object used as a context reference for the operation.
	 * @return The {@code Item} that was dropped, or {@code null} if the item was not found.
	 */
	public Item dropItem(ItemProcessType process, int objectId, long count, Player actor, Object reference)
	{
		Item item = getItemByObjectId(objectId);
		if (item == null)
		{
			return null;
		}
		
		synchronized (item)
		{
			if (!_items.contains(item))
			{
				return null;
			}
			
			// Adjust item quantity and create new instance to drop.
			// Directly drop entire item.
			if (item.getCount() > count)
			{
				item.changeCount(process, -count, actor, reference);
				item.setLastChange(Item.MODIFIED);
				item.updateDatabase();
				
				final Item newItem = ItemManager.createItem(process, item.getId(), count, actor, reference);
				newItem.updateDatabase();
				refreshWeight();
				return newItem;
			}
		}
		
		return dropItem(process, item, actor, reference);
	}
	
	/**
	 * Adds an {@code Item} to the container.<br>
	 * If the item is already equipped, it calls {@code equipItem}.<br>
	 * If the item has skills, it refreshes the skill list for the owner.
	 * @param item The {@code Item} to be added.
	 */
	@Override
	protected void addItem(Item item)
	{
		super.addItem(item);
		if (item.isEquipped())
		{
			equipItem(item);
		}
		
		if (item.getTemplate().getSkills() != null)
		{
			final Player owner = getOwner().asPlayer();
			if (owner != null)
			{
				owner.sendSkillList(); // Refresh client skill window.
			}
		}
	}
	
	/**
	 * Removes an {@code Item} from the container.<br>
	 * This method checks if the item is currently equipped and unequips it first.<br>
	 * It then calls the parent class to perform the removal.
	 * @param item The {@code Item} to be removed.
	 * @return {@code true} if the item was successfully removed, or {@code false} otherwise.
	 */
	@Override
	protected boolean removeItem(Item item)
	{
		// Unequip item if equiped.
		for (int i = 0; i < _paperdoll.length; i++)
		{
			if (_paperdoll[i] == item)
			{
				unEquipItemInSlot(i);
			}
		}
		
		if (item.getTemplate().getSkills() != null)
		{
			final Player owner = getOwner().asPlayer();
			if (owner != null)
			{
				owner.sendSkillList(); // Refresh client skill window.
			}
		}
		
		return super.removeItem(item);
	}
	
	/**
	 * Retrieves the {@code Item} located at a specific paperdoll slot.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The {@code Item} in the specified slot, or {@code null} if empty.
	 */
	public Item getPaperdollItem(int slot)
	{
		return _paperdoll[slot];
	}
	
	/**
	 * Checks if a specific item is currently equipped on the paperdoll.<br>
	 * It searches through all equipped items to find a match for the given ID.
	 * @param itemId The unique identifier of the item to check.
	 * @return {@code true} if the item is equipped, otherwise {@code false}.
	 */
	public boolean isItemEquipped(int itemId)
	{
		for (Item item : _paperdoll)
		{
			if ((item != null) && (item.getId() == itemId))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if a specific paperdoll slot is currently empty.<br>
	 * It returns {@code true} if the slot contains no item.<br>
	 * It returns {@code false} if an item is equipped in that slot.
	 * @param slot The index of the paperdoll slot to check.
	 * @return {@code true} if the slot is empty, otherwise {@code false}.
	 */
	public boolean isPaperdollSlotEmpty(int slot)
	{
		return _paperdoll[slot] == null;
	}
	
	/**
	 * Retrieves the paperdoll slot index for a specific body part.<br>
	 * This method maps a {@code BodyPart} to its corresponding integer position.
	 * @param bodyPart The {@code BodyPart} to look up.
	 * @return The integer index of the slot, or -1 if the provided {@code bodyPart} is {@code null}.
	 */
	public static int getPaperdollIndex(BodyPart bodyPart)
	{
		if (bodyPart == null)
		{
			return -1;
		}
		
		return bodyPart.getPaperdollSlot();
	}
	
	/**
	 * Retrieves the {@code Item} currently equipped on a specific body part.<br>
	 * This method finds the correct slot index based on the provided {@code BodyPart}.<br>
	 * It returns {@code null} if no item is found or the part is invalid.
	 * @param bodyPart The {@code BodyPart} to check for an equipped item.
	 * @return The {@code Item} object located in that slot, or {@code null} if empty.
	 */
	public Item getPaperdollItemByBodyPart(BodyPart bodyPart)
	{
		final int index = getPaperdollIndex(bodyPart);
		if (index == -1)
		{
			return null;
		}
		
		return _paperdoll[index];
	}
	
	/**
	 * Retrieves the unique identifier for an item in a specific paperdoll slot.<br>
	 * This method checks if the slot contains an item first.<br>
	 * If transmog is enabled, it returns the transmog ID if one exists.<br>
	 * It returns 0 if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The item ID or transmog ID, or 0 if no item is present.
	 */
	public int getPaperdollItemId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item != null)
		{
			if (TransmogConfig.ENABLE_TRANSMOG)
			{
				final int transmogId = item.getTransmogId();
				if (transmogId > 0)
				{
					return transmogId;
				}
			}
			
			return item.getId();
		}
		
		return 0;
	}
	
	/**
	 * Finds an {@code Item} in the paperdoll based on its unique ID.<br>
	 * This method searches through all equipped slots to find a match.
	 * @param itemId The unique identifier of the item to search for.
	 * @return The matching {@code Item} object, or {@code null} if no match is found.
	 */
	public Item getPaperdollItemByItemId(int itemId)
	{
		for (int i = 0; i < _paperdoll.length; i++)
		{
			final Item item = _paperdoll[i];
			if ((item != null) && (item.getId() == itemId))
			{
				return item;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the display ID of the item in a specific paperdoll slot.<br>
	 * This method checks if transmog is enabled and returns the transmog ID if available.<br>
	 * If no transmog is active, it returns the standard display ID of the item.<br>
	 * It returns 0 if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The display ID of the item or 0 if the slot is empty.
	 */
	public int getPaperdollItemDisplayId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item != null)
		{
			if (TransmogConfig.ENABLE_TRANSMOG)
			{
				final int transmogId = item.getTransmogId();
				if (transmogId > 0)
				{
					return transmogId;
				}
			}
			
			return item.getDisplayId();
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the augmentation ID for an item in a specific paperdoll slot.<br>
	 * It checks if the item exists and has an augmentation attached.<br>
	 * If no item or augmentation is found, it returns {@code 0}.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The unique ID of the augmentation or {@code 0} if none exists.
	 */
	public int getPaperdollAugmentationId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item != null)
		{
			final Augmentation augmentation = item.getAugmentation();
			if (augmentation != null)
			{
				return augmentation.getAugmentationId();
			}
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the object ID of the item in a specific paperdoll slot.<br>
	 * It returns {@code 0} if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The unique object ID of the item, or {@code 0} if no item exists.
	 */
	public int getPaperdollObjectId(int slot)
	{
		final Item item = _paperdoll[slot];
		return (item != null) ? item.getObjectId() : 0;
	}
	
	/**
	 * Registers a new listener for paperdoll events.<br>
	 * This method adds the provided {@code PaperdollListener} to the internal list of listeners.<br>
	 * It ensures that the same listener is not added more than once.
	 * @param listener The {@code PaperdollListener} to be registered.
	 */
	public synchronized void addPaperdollListener(PaperdollListener listener)
	{
		if (!_paperdollListeners.contains(listener))
		{
			_paperdollListeners.add(listener);
		}
	}
	
	/**
	 * Removes a specific listener from the paperdoll event system.<br>
	 * This method ensures that the provided {@code PaperdollListener} no longer receives updates.
	 * @param listener The {@code PaperdollListener} instance to remove.
	 */
	public synchronized void removePaperdollListener(PaperdollListener listener)
	{
		_paperdollListeners.remove(listener);
	}
	
	/**
	 * Sets an {@code Item} in a specific paperdoll slot.<br>
	 * This method replaces the existing item with a new one if provided.<br>
	 * It updates the character's stats and notifies all registered listeners.
	 * @param slot The index of the paperdoll slot to modify.
	 * @param item The {@code Item} to place in the slot, or {@code null} to remove it.
	 * @return The {@code Item} that was previously in the slot before this operation.
	 */
	public synchronized Item setPaperdollItem(int slot, Item item)
	{
		final Item old = _paperdoll[slot];
		if (old != item)
		{
			if (old != null)
			{
				_paperdoll[slot] = null;
				_paperdollCache.getPaperdollItems().remove(old);
				
				// Put old item from paperdoll slot to base location.
				old.setItemLocation(getBaseLocation());
				old.setLastChange(Item.MODIFIED);
				
				// Get the mask for paperdoll.
				int mask = 0;
				for (int i = 0; i < PAPERDOLL_TOTALSLOTS; i++)
				{
					final Item pi = _paperdoll[i];
					if (pi != null)
					{
						mask |= pi.getTemplate().getItemMask();
					}
				}
				
				_wearedMask = mask;
				
				// Notify all paperdoll listener in order to unequip old item in slot.
				for (PaperdollListener listener : _paperdollListeners)
				{
					if (listener == null)
					{
						continue;
					}
					
					listener.notifyUnequiped(slot, old, this);
				}
				
				old.updateDatabase();
			}
			
			// Add new item in slot of paperdoll.
			if (item != null)
			{
				_paperdoll[slot] = item;
				_paperdollCache.getPaperdollItems().add(item);
				item.setItemLocation(getEquipLocation(), slot);
				item.setLastChange(Item.MODIFIED);
				_wearedMask |= item.getTemplate().getItemMask();
				for (PaperdollListener listener : _paperdollListeners)
				{
					if (listener == null)
					{
						continue;
					}
					
					listener.notifyEquiped(slot, item, this);
				}
				
				item.updateDatabase();
			}
			
			_paperdollCache.clearCachedStats();
			final Creature owner = getOwner();
			owner.getStat().recalculateStats(!owner.isPlayer());
		}
		
		// Notify to scripts
		if (old != null)
		{
			final Creature owner = getOwner();
			final ItemTemplate oldTemplate = old.getTemplate();
			if ((owner != null) && owner.isPlayer() && EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_UNEQUIP, oldTemplate))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemUnequip(owner.asPlayer(), old), oldTemplate);
			}
		}
		
		return old;
	}
	
	/**
	 * Retrieves the current mask being worn by the entity.<br>
	 * This returns the unique identifier for the mask item.
	 * @return The {@code int} ID of the worn mask.
	 */
	public int getWearedMask()
	{
		return _wearedMask;
	}
	
	/**
	 * Removes an item from a specific body slot and records the changes.<br>
	 * This method handles the unequip logic and returns all affected items.
	 * @param bodyPart The {@code BodyPart} where the item is currently equipped.
	 * @return A {@code Collection} of {@code Item} objects that were changed during this process.
	 */
	public Collection<Item> unEquipItemInBodySlotAndRecord(BodyPart bodyPart)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			unEquipItemInBodySlot(bodyPart);
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Removes the item from a specific paperdoll slot.<br>
	 * This method sets the item in the given slot to {@code null}.
	 * @param pdollSlot The index of the paperdoll slot to clear.
	 * @return The {@code Item} that was removed from the slot, or {@code null} if the slot was already empty.
	 */
	public Item unEquipItemInSlot(int pdollSlot)
	{
		return setPaperdollItem(pdollSlot, null);
	}
	
	/**
	 * Removes an item from a specific slot and records the change.<br>
	 * This method also refreshes expertise penalties if the owner is a {@code Player}.
	 * @param slot The index of the paperdoll slot to clear.
	 * @return A {@code Collection} of {@code Item} objects that were changed during this operation.
	 */
	public Collection<Item> unEquipItemInSlotAndRecord(int slot)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			unEquipItemInSlot(slot);
			if (getOwner().isPlayer())
			{
				getOwner().asPlayer().refreshExpertisePenalty();
			}
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Removes an item from a specific body part slot.<br>
	 * This method handles special logic for {@code BodyPart.HAIRALL}.<br>
	 * It also refreshes expertise penalties if the owner is a {@code Player}.
	 * @param bodyPart The {@code BodyPart} to remove the item from.
	 * @return The {@code Item} that was removed, or {@code null} if no item existed.
	 */
	public Item unEquipItemInBodySlot(BodyPart bodyPart)
	{
		// Special handling for HAIRALL.
		if (bodyPart == BodyPart.HAIRALL)
		{
			setPaperdollItem(PAPERDOLL_HAIR, null);
		}
		
		final int pdollSlot = BodyPart.getPaperdollIndex(bodyPart);
		if (pdollSlot >= 0)
		{
			final Item old = setPaperdollItem(pdollSlot, null);
			if ((old != null) && getOwner().isPlayer())
			{
				getOwner().asPlayer().refreshExpertisePenalty();
			}
			
			return old;
		}
		
		return null;
	}
	
	/**
	 * Equips a specific item and records all resulting changes.<br>
	 * This method handles the equipment logic and returns a list of modified items.
	 * @param item The {@code Item} to be equipped.
	 * @return A {@code Collection} of {@code Item} objects that were changed during the process.
	 */
	public Collection<Item> equipItemAndRecord(Item item)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			equipItem(item);
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Equips the specified {@code Item} to the owner's paperdoll.<br>
	 * This method validates if the player can wear the item based on specific rules.<br>
	 * It handles special logic for weapons, arrows, and formal wear.<br>
	 * The item is placed into the correct slot based on its body part.
	 * @param item The {@code Item} to be equipped.
	 */
	public void equipItem(Item item)
	{
		if (getOwner().isPlayer())
		{
			final Player player = getOwner().asPlayer();
			if (player.isInStoreMode())
			{
				return;
			}
			
			if (!player.isGM() && !player.isHero() && item.isHeroItem())
			{
				return;
			}
		}
		
		final BodyPart bodyPart = item.getTemplate().getBodyPart();
		
		// Check if player is using Formal Wear and item isn't Wedding Bouquet.
		final Item formal = getPaperdollItem(PAPERDOLL_CHEST);
		if ((item.getId() != 21163 /* Wedding Bouquet */) && (formal != null) && (formal.getTemplate().getBodyPart() == BodyPart.ALLDRESS))
		{
			// Only chest target can pass this.
			switch (bodyPart)
			{
				case LR_HAND:
				case L_HAND:
				case R_HAND:
				case LEGS:
				case FEET:
				case GLOVES:
				case HEAD:
				{
					return;
				}
			}
		}
		
		// Handle special cases.
		switch (bodyPart)
		{
			case LR_HAND:
			{
				setPaperdollItem(PAPERDOLL_LHAND, null);
				setPaperdollItem(PAPERDOLL_RHAND, item);
				break;
			}
			case L_HAND:
			{
				final Item rh = getPaperdollItem(PAPERDOLL_RHAND);
				if ((rh != null) && (rh.getTemplate().getBodyPart() == BodyPart.LR_HAND) && !(((rh.getItemType() == WeaponType.BOW) && (item.getItemType() == EtcItemType.ARROW)) || ((rh.getItemType() == WeaponType.CROSSBOW) && (item.getItemType() == EtcItemType.BOLT)) || ((rh.getItemType() == WeaponType.FISHINGROD) && (item.getItemType() == EtcItemType.LURE))))
				{
					setPaperdollItem(PAPERDOLL_RHAND, null);
				}
				
				setPaperdollItem(PAPERDOLL_LHAND, item);
				break;
			}
			case R_HAND:
			{
				// Don't care about arrows, listener will unequip them (hopefully).
				setPaperdollItem(PAPERDOLL_RHAND, item);
				break;
			}
			case L_EAR:
			case R_EAR:
			case LR_EAR:
			{
				if (_paperdoll[PAPERDOLL_LEAR] == null)
				{
					setPaperdollItem(PAPERDOLL_LEAR, item);
				}
				else if (_paperdoll[PAPERDOLL_REAR] == null)
				{
					setPaperdollItem(PAPERDOLL_REAR, item);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_LEAR, item);
				}
				break;
			}
			case L_FINGER:
			case R_FINGER:
			case LR_FINGER:
			{
				if (_paperdoll[PAPERDOLL_LFINGER] == null)
				{
					setPaperdollItem(PAPERDOLL_LFINGER, item);
				}
				else if (_paperdoll[PAPERDOLL_RFINGER] == null)
				{
					setPaperdollItem(PAPERDOLL_RFINGER, item);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_LFINGER, item);
				}
				break;
			}
			case NECK:
			{
				setPaperdollItem(PAPERDOLL_NECK, item);
				break;
			}
			case FULL_ARMOR:
			{
				setPaperdollItem(PAPERDOLL_LEGS, null);
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			case CHEST:
			{
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			case LEGS:
			{
				final Item chest = getPaperdollItem(PAPERDOLL_CHEST);
				if ((chest != null) && (chest.getTemplate().getBodyPart() == BodyPart.FULL_ARMOR))
				{
					setPaperdollItem(PAPERDOLL_CHEST, null);
				}
				
				setPaperdollItem(PAPERDOLL_LEGS, item);
				break;
			}
			case FEET:
			{
				setPaperdollItem(PAPERDOLL_FEET, item);
				break;
			}
			case GLOVES:
			{
				setPaperdollItem(PAPERDOLL_GLOVES, item);
				break;
			}
			case HEAD:
			{
				setPaperdollItem(PAPERDOLL_HEAD, item);
				break;
			}
			case HAIR:
			{
				final Item hair = getPaperdollItem(PAPERDOLL_HAIR);
				if ((hair != null) && (hair.getTemplate().getBodyPart() == BodyPart.HAIRALL))
				{
					setPaperdollItem(PAPERDOLL_HAIR2, null);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_HAIR, null);
				}
				
				setPaperdollItem(PAPERDOLL_HAIR, item);
				break;
			}
			case HAIR2:
			{
				final Item hair2 = getPaperdollItem(PAPERDOLL_HAIR);
				if ((hair2 != null) && (hair2.getTemplate().getBodyPart() == BodyPart.HAIRALL))
				{
					setPaperdollItem(PAPERDOLL_HAIR, null);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_HAIR2, null);
				}
				
				setPaperdollItem(PAPERDOLL_HAIR2, item);
				break;
			}
			case HAIRALL:
			{
				setPaperdollItem(PAPERDOLL_HAIR2, null);
				setPaperdollItem(PAPERDOLL_HAIR, item);
				break;
			}
			case UNDERWEAR:
			{
				setPaperdollItem(PAPERDOLL_UNDER, item);
				break;
			}
			case BACK:
			{
				setPaperdollItem(PAPERDOLL_CLOAK, item);
				break;
			}
			case L_BRACELET:
			{
				setPaperdollItem(PAPERDOLL_LBRACELET, item);
				break;
			}
			case R_BRACELET:
			{
				setPaperdollItem(PAPERDOLL_RBRACELET, item);
				break;
			}
			case DECO:
			{
				equipTalisman(item);
				break;
			}
			case BELT:
			{
				setPaperdollItem(PAPERDOLL_BELT, item);
				break;
			}
			case ALLDRESS:
			{
				setPaperdollItem(PAPERDOLL_LEGS, null);
				setPaperdollItem(PAPERDOLL_LHAND, null);
				setPaperdollItem(PAPERDOLL_RHAND, null);
				setPaperdollItem(PAPERDOLL_HEAD, null);
				setPaperdollItem(PAPERDOLL_FEET, null);
				setPaperdollItem(PAPERDOLL_GLOVES, null);
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			default:
			{
				LOGGER.warning("Unknown body slot " + bodyPart + " for Item ID: " + item.getId());
				break;
			}
		}
	}
	
	/**
	 * Recalculates the total weight of all items in this container.<br>
	 * It iterates through every {@code Item} and multiplies its template weight by its count.<br>
	 * The final value is stored in {@code _totalWeight} as an integer.
	 */
	@Override
	protected void refreshWeight()
	{
		long weight = 0;
		for (Item item : _items)
		{
			if ((item != null) && (item.getTemplate() != null))
			{
				weight += item.getTemplate().getWeight() * item.getCount();
			}
		}
		
		_totalWeight = (int) Math.min(weight, Integer.MAX_VALUE);
	}
	
	/**
	 * Calculates the total weight of all items in this container.<br>
	 * This value is used to determine if a player can carry more items.
	 * @return The current total weight as an {@code int}.
	 */
	public int getTotalWeight()
	{
		return _totalWeight;
	}
	
	/**
	 * Finds an arrow in the inventory that matches the bow's crystal type.<br>
	 * This method searches for an {@code EtcItem} of type {@code ARROW}.<br>
	 * It ensures the arrow's crystal type matches the provided bow template.
	 * @param bow The {@code ItemTemplate} of the bow to match against.
	 * @return The matching {@code Item} if found, or {@code null} if no match exists.
	 */
	public Item findArrowForBow(ItemTemplate bow)
	{
		if (bow == null)
		{
			return null;
		}
		
		Item arrow = null;
		for (Item item : _items)
		{
			if (item.isEtcItem() && (item.getTemplate().getCrystalTypePlus() == bow.getCrystalTypePlus()) && (item.getEtcItem().getItemType() == EtcItemType.ARROW))
			{
				arrow = item;
				break;
			}
		}
		
		// Get the Item corresponding to the item identifier and return it.
		return arrow;
	}
	
	/**
	 * Searches for a specific bolt in the inventory.<br>
	 * The bolt must match the crystal type of the provided {@code crossbow}.<br>
	 * It returns the first matching {@code EtcItem} found.
	 * @param crossbow The {@code ItemTemplate} used to determine the required crystal type.
	 * @return The matching {@code Item} or {@code null} if no bolt is found.
	 */
	public Item findBoltForCrossBow(ItemTemplate crossbow)
	{
		Item bolt = null;
		for (Item item : _items)
		{
			if (item.isEtcItem() && (item.getTemplate().getCrystalTypePlus() == crossbow.getCrystalTypePlus()) && (item.getEtcItem().getItemType() == EtcItemType.BOLT))
			{
				bolt = item;
				break;
			}
		}
		
		// Get the Item corresponding to the item identifier and return it.
		return bolt;
	}
	
	/**
	 * Restores the items for the owner from the database.<br>
	 * This method fetches all items belonging to the owner and adds them back to the container.<br>
	 * It handles stackable items by merging quantities where applicable.<br>
	 * The weight of the container is updated after the restoration process.
	 */
	@Override
	public void restore()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("SELECT object_id, item_id, count, enchant_level, loc, loc_data, custom_type1, custom_type2, mana_left, time FROM items WHERE owner_id=? AND (loc=? OR loc=?) ORDER BY loc_data"))
		{
			final int ownerId = getOwnerId();
			statement.setInt(1, ownerId);
			statement.setString(2, getBaseLocation().name());
			statement.setString(3, getEquipLocation().name());
			try (ResultSet inv = statement.executeQuery())
			{
				Item item;
				while (inv.next())
				{
					item = Item.restoreFromDb(ownerId, inv);
					if (item == null)
					{
						continue;
					}
					
					if (getOwner().isPlayer())
					{
						final Player player = getOwner().asPlayer();
						if (!player.isGM() && !player.isHero() && item.isHeroItem())
						{
							item.setItemLocation(ItemLocation.INVENTORY);
						}
					}
					
					World.addObject(item);
					
					// If stackable item is found in inventory just add to current quantity.
					if (item.isStackable() && (getItemByItemId(item.getId()) != null))
					{
						addItem(ItemProcessType.RESTORE, item, getOwner().asPlayer(), null);
					}
					else
					{
						addItem(item);
					}
				}
			}
			
			refreshWeight();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore inventory: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the total number of talisman slots available to the owner.<br>
	 * This value is fetched from the player's statistics.
	 * @return The number of talisman slots as an {@code int}.
	 */
	public int getTalismanSlots()
	{
		return getOwner().asPlayer().getStat().getTalismanSlots();
	}
	
	/**
	 * Equips a talisman to the player's paperdoll.<br>
	 * This method checks for available talisman slots and places the {@code item}.<br>
	 * It overwrites existing items of the same type if necessary.<br>
	 * If no free slots are found, it replaces the first available slot.
	 * @param item The {@code Item} to be equipped.
	 */
	private void equipTalisman(Item item)
	{
		final int talismanSlots = getTalismanSlots();
		if (talismanSlots == 0)
		{
			return;
		}
		
		// Find same (or incompatible) talisman type.
		for (int i = PAPERDOLL_DECO1; i < (PAPERDOLL_DECO1 + talismanSlots); i++)
		{
			if ((_paperdoll[i] != null) && (getPaperdollItemId(i) == item.getId()))
			{
				// overwrite
				setPaperdollItem(i, item);
				return;
			}
		}
		
		// no free slot found - put on first free
		for (int i = PAPERDOLL_DECO1; i < (PAPERDOLL_DECO1 + talismanSlots); i++)
		{
			if (_paperdoll[i] == null)
			{
				setPaperdollItem(i, item);
				return;
			}
		}
		
		// no free slots - put on first
		setPaperdollItem(PAPERDOLL_DECO1, item);
	}
	
	/**
	 * Checks if the owner of this container is allowed to wear a cloak.<br>
	 * This method retrieves the player's stats to verify the requirement.
	 * @return {@code true} if the player can equip a cloak, {@code false} otherwise.
	 */
	public boolean canEquipCloak()
	{
		return getOwner().asPlayer().getStat().canEquipCloak();
	}
	
	/**
	 * Refreshes the list of equipped items for this container.<br>
	 * It notifies all registered {@code PaperdollListener} instances of equipment changes.<br>
	 * If the owner is a {@code Player}, it sends an {@code ExUserInfoEquipSlot} packet to update their view.
	 */
	public void reloadEquippedItems()
	{
		int slot;
		for (Item item : _paperdoll)
		{
			if (item == null)
			{
				continue;
			}
			
			slot = item.getLocationSlot();
			for (PaperdollListener listener : _paperdollListeners)
			{
				if (listener == null)
				{
					continue;
				}
				
				listener.notifyUnequiped(slot, item, this);
				listener.notifyEquiped(slot, item, this);
			}
		}
	}
	
	/**
	 * Retrieves a collection of items from the paperdoll.<br>
	 * You can provide multiple {@code Predicate} filters to narrow down the results.<br>
	 * If no filters are provided, all items are returned.
	 * @param filters A variable number of predicates used to filter the {@code Item} objects.
	 * @return A {@code Collection} of {@code Item} objects that match all provided filters.
	 */
	@SafeVarargs
	public final Collection<Item> getPaperdollItems(Predicate<Item>... filters)
	{
		if (filters.length == 0)
		{
			return _paperdollCache.getPaperdollItems();
		}
		
		Predicate<Item> filter = Objects::nonNull;
		for (Predicate<Item> additionalFilter : filters)
		{
			filter = filter.and(additionalFilter);
		}
		
		final Collection<Item> items = new ArrayDeque<>();
		for (Item item : _paperdoll)
		{
			if (filter.test(item))
			{
				items.add(item);
			}
		}
		
		return items;
	}
	
	/**
	 * Counts the number of items in the paperdoll that match specific criteria.<br>
	 * If no filters are provided, it returns the total size of the paperdoll cache.<br>
	 * Multiple filters can be combined to narrow down the count.
	 * @param filters A variable list of {@code Predicate} objects used to filter the items.
	 * @return The number of items that satisfy all provided conditions.
	 */
	@SafeVarargs
	public final int getPaperdollItemCount(Predicate<Item>... filters)
	{
		if (filters.length == 0)
		{
			return _paperdollCache.getPaperdollItems().size();
		}
		
		Predicate<Item> filter = Objects::nonNull;
		for (Predicate<Item> additionalFilter : filters)
		{
			filter = filter.and(additionalFilter);
		}
		
		int count = 0;
		for (Item item : _paperdoll)
		{
			if (filter.test(item))
			{
				count++;
			}
		}
		
		return count;
	}
	
	/**
	 * Retrieves the current {@code PaperdollCache} instance.<br>
	 * This cache stores information regarding player equipment and appearances.
	 * @return The {@code PaperdollCache} object.
	 */
	public PaperdollCache getPaperdollCache()
	{
		return _paperdollCache;
	}
}
