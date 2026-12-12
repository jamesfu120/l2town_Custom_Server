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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.RecipeData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.WarehouseItem;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.recipe.RecipeList;
import org.l2jmobius.gameserver.entity.item.type.CrystalType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.MaterialType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.enums.WarehouseListType;

/**
 * This packet sends a sorted list of items to the client for warehouse withdrawal.<br>
 * It allows the client to display items in an organized manner based on specific criteria.
 */
public class SortedWareHouseWithdrawalList extends ServerPacket
{
	public static final int PRIVATE = 1;
	public static final int CLAN = 2;
	public static final int CASTLE = 3; // not sure
	public static final int FREIGHT = 4; // not sure
	
	/** sort order A..Z */
	public static final byte A2Z = 1;
	/** sort order Z..A */
	public static final byte Z2A = -1;
	/** sort order Grade non..S */
	public static final byte GRADE = 2;
	/** sort order Recipe Level 1..9 */
	public static final byte LEVEL = 3;
	/** sort order type */
	public static final byte TYPE = 4;
	/** sort order body part (wearing) */
	public static final byte WEAR = 5;
	/** Maximum Items to put into list */
	public static final int MAX_SORT_LIST_ITEMS = 300;
	
	private long _playerAdena;
	private List<WarehouseItem> _objects = new ArrayList<>();
	private int _whType;
	
	/**
	 * Creates a sorted list of items for the warehouse withdrawal screen.<br>
	 * This constructor filters items based on the specified type and applies sorting rules.
	 * @param player The {@code Player} who owns the warehouse.
	 * @param type The integer identifier for the warehouse category.
	 * @param itemtype The {@code WarehouseListType} used to filter specific item categories.
	 * @param sortorder The byte value determining how the resulting list is sorted.
	 */
	public SortedWareHouseWithdrawalList(Player player, int type, WarehouseListType itemtype, byte sortorder)
	{
		_whType = type;
		_playerAdena = player.getAdena();
		if (player.getActiveWarehouse() == null)
		{
			// Something went wrong!
			PacketLogger.warning("Error while sending withdraw request to: " + player.getName());
			return;
		}
		
		final Collection<Item> warehouseItems = player.getActiveWarehouse().getItems();
		
		switch (itemtype)
		{
			case WEAPON:
			{
				_objects = createWeaponList(warehouseItems);
				break;
			}
			case ARMOR:
			{
				_objects = createArmorList(warehouseItems);
				break;
			}
			case ETCITEM:
			{
				_objects = createEtcItemList(warehouseItems);
				break;
			}
			case MATERIAL:
			{
				_objects = createMatList(warehouseItems);
				break;
			}
			case RECIPE:
			{
				_objects = createRecipeList(warehouseItems);
				break;
			}
			case AMULETT:
			{
				_objects = createAmulettList(warehouseItems);
				break;
			}
			case SPELLBOOK:
			{
				_objects = createSpellbookList(warehouseItems);
				break;
			}
			case CONSUMABLE:
			{
				_objects = createConsumableList(warehouseItems);
				break;
			}
			case SHOT:
			{
				_objects = createShotList(warehouseItems);
				break;
			}
			case SCROLL:
			{
				_objects = createScrollList(warehouseItems);
				break;
			}
			case SEED:
			{
				_objects = createSeedList(warehouseItems);
				break;
			}
			case OTHER:
			{
				_objects = createOtherList(warehouseItems);
				break;
			}
			case ALL:
			default:
			{
				_objects = createAllList(warehouseItems);
				break;
			}
		}
		
		try
		{
			switch (sortorder)
			{
				case A2Z:
				case Z2A:
				{
					_objects.sort(new WarehouseItemNameComparator(sortorder));
					break;
				}
				case GRADE:
				{
					if ((itemtype == WarehouseListType.ARMOR) || (itemtype == WarehouseListType.WEAPON))
					{
						_objects.sort(new WarehouseItemNameComparator(A2Z));
						_objects.sort(new WarehouseItemGradeComparator(A2Z));
					}
					break;
				}
				case LEVEL:
				{
					if (itemtype == WarehouseListType.RECIPE)
					{
						_objects.sort(new WarehouseItemNameComparator(A2Z));
						_objects.sort(new WarehouseItemRecipeComparator(A2Z));
					}
					break;
				}
				case TYPE:
				{
					if (itemtype == WarehouseListType.MATERIAL)
					{
						_objects.sort(new WarehouseItemNameComparator(A2Z));
						_objects.sort(new WarehouseItemTypeComparator(A2Z));
					}
					break;
				}
				case WEAR:
				{
					if (itemtype == WarehouseListType.ARMOR)
					{
						_objects.sort(new WarehouseItemNameComparator(A2Z));
						_objects.sort(new WarehouseItemBodypartComparator(A2Z));
					}
					break;
				}
			}
		}
		catch (Exception e)
		{
			// Ignore.
		}
	}
	
	/**
	 * Converts a string representation of an order into its corresponding byte value.<br>
	 * It checks for specific prefixes like {@code A2Z}, {@code Z2A}, {@code GRADE}, {@code TYPE}, and {@code WEAR}.<br>
	 * If the input is {@code null} or invalid, it defaults to {@code A2Z}.
	 * @param order The string representing the desired sort order.
	 * @return The byte value corresponding to the provided order string.
	 */
	public static byte getOrder(String order)
	{
		if (order == null)
		{
			return A2Z;
		}
		else if (order.startsWith("A2Z"))
		{
			return A2Z;
		}
		else if (order.startsWith("Z2A"))
		{
			return Z2A;
		}
		else if (order.startsWith("GRADE"))
		{
			return GRADE;
		}
		else if (order.startsWith("TYPE"))
		{
			return TYPE;
		}
		else if (order.startsWith("WEAR"))
		{
			return WEAR;
		}
		else
		{
			try
			{
				return Byte.parseByte(order);
			}
			catch (NumberFormatException ex)
			{
				return A2Z;
			}
		}
	}
	
	/**
	 * This is the common Comparator to sort the items by Name
	 */
	private static class WarehouseItemNameComparator implements Comparator<WarehouseItem>
	{
		private byte order = 0;
		
		protected WarehouseItemNameComparator(byte sortOrder)
		{
			order = sortOrder;
		}
		
		@Override
		public int compare(WarehouseItem o1, WarehouseItem o2)
		{
			if ((o1.getType2() == ItemTemplate.TYPE2_MONEY) && (o2.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? Z2A : A2Z);
			}
			
			if ((o2.getType2() == ItemTemplate.TYPE2_MONEY) && (o1.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? A2Z : Z2A);
			}
			
			final String s1 = o1.getItemName();
			final String s2 = o2.getItemName();
			return (order == A2Z ? s1.compareTo(s2) : s2.compareTo(s1));
		}
	}
	
	/**
	 * This Comparator is used to sort by Recipe Level
	 */
	private static class WarehouseItemRecipeComparator implements Comparator<WarehouseItem>
	{
		private int order = 0;
		private RecipeData rd = null;
		
		protected WarehouseItemRecipeComparator(int sortOrder)
		{
			order = sortOrder;
			rd = RecipeData.getInstance();
		}
		
		@Override
		public int compare(WarehouseItem o1, WarehouseItem o2)
		{
			if ((o1.getType2() == ItemTemplate.TYPE2_MONEY) && (o2.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? Z2A : A2Z);
			}
			
			if ((o2.getType2() == ItemTemplate.TYPE2_MONEY) && (o1.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? A2Z : Z2A);
			}
			
			if ((o1.isEtcItem() && (o1.getItemType() == EtcItemType.RECIPE)) && (o2.isEtcItem() && (o2.getItemType() == EtcItemType.RECIPE)))
			{
				try
				{
					final RecipeList rp1 = rd.getRecipeByItemId(o1.getItemId());
					if (rp1 == null)
					{
						return (order == A2Z ? A2Z : Z2A);
					}
					
					final RecipeList rp2 = rd.getRecipeByItemId(o2.getItemId());
					if (rp2 == null)
					{
						return (order == A2Z ? Z2A : A2Z);
					}
					
					final Integer i1 = rp1.getLevel();
					final Integer i2 = rp2.getLevel();
					return (order == A2Z ? i1.compareTo(i2) : i2.compareTo(i1));
				}
				catch (Exception e)
				{
					return 0;
				}
			}
			
			final String s1 = o1.getItemName();
			final String s2 = o2.getItemName();
			return (order == A2Z ? s1.compareTo(s2) : s2.compareTo(s1));
		}
	}
	
	/**
	 * This Comparator is used to sort the Items by BodyPart
	 */
	private static class WarehouseItemBodypartComparator implements Comparator<WarehouseItem>
	{
		private byte order = 0;
		
		protected WarehouseItemBodypartComparator(byte sortOrder)
		{
			order = sortOrder;
		}
		
		@Override
		public int compare(WarehouseItem o1, WarehouseItem o2)
		{
			if ((o1.getType2() == ItemTemplate.TYPE2_MONEY) && (o2.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? Z2A : A2Z);
			}
			
			if ((o2.getType2() == ItemTemplate.TYPE2_MONEY) && (o1.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? A2Z : Z2A);
			}
			
			final Integer i1 = o1.getBodyPart().getMask();
			final Integer i2 = o2.getBodyPart().getMask();
			return (order == A2Z ? i1.compareTo(i2) : i2.compareTo(i1));
		}
	}
	
	/**
	 * This Comparator is used to sort by the Item Grade (e.g. Non..S-Grade)
	 */
	private static class WarehouseItemGradeComparator implements Comparator<WarehouseItem>
	{
		byte order = 0;
		
		protected WarehouseItemGradeComparator(byte sortOrder)
		{
			order = sortOrder;
		}
		
		@Override
		public int compare(WarehouseItem o1, WarehouseItem o2)
		{
			if ((o1.getType2() == ItemTemplate.TYPE2_MONEY) && (o2.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? Z2A : A2Z);
			}
			
			if ((o2.getType2() == ItemTemplate.TYPE2_MONEY) && (o1.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? A2Z : Z2A);
			}
			
			final CrystalType i1 = o1.getItemGrade();
			final CrystalType i2 = o2.getItemGrade();
			return (order == A2Z ? i1.compareTo(i2) : i2.compareTo(i1));
		}
	}
	
	/**
	 * This Comparator will sort by Item Type. Unfortunatly this will only have a good result if the Database Table for the ETCITEM.TYPE column is fixed!
	 */
	private static class WarehouseItemTypeComparator implements Comparator<WarehouseItem>
	{
		byte order = 0;
		
		protected WarehouseItemTypeComparator(byte sortOrder)
		{
			order = sortOrder;
		}
		
		@Override
		public int compare(WarehouseItem o1, WarehouseItem o2)
		{
			if ((o1.getType2() == ItemTemplate.TYPE2_MONEY) && (o2.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? Z2A : A2Z);
			}
			
			if ((o2.getType2() == ItemTemplate.TYPE2_MONEY) && (o1.getType2() != ItemTemplate.TYPE2_MONEY))
			{
				return (order == A2Z ? A2Z : Z2A);
			}
			
			try
			{
				final MaterialType i1 = o1.getItem().getMaterialType();
				final MaterialType i2 = o2.getItem().getMaterialType();
				return (order == A2Z ? i1.compareTo(i2) : i2.compareTo(i1));
			}
			catch (Exception e)
			{
				return 0;
			}
		}
	}
	
	/**
	 * Filters and converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method specifically identifies weapons, arrows, and money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of {@code WarehouseItem} objects that match the weapon criteria.
	 */
	private List<WarehouseItem> createWeaponList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if ((item.isWeapon() || (item.getTemplate().getType2() == ItemTemplate.TYPE2_WEAPON) || (item.isEtcItem() && (item.getItemType() == EtcItemType.ARROW)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Filters and converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method specifically selects armor types or money items.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createArmorList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if ((item.isArmor() || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method filters for items that are considered "Etc" items or money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A filtered list of {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createEtcItemList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if ((item.isEtcItem() || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method filters for materials and money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createMatList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.MATERIAL)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method filters for recipe types and money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createRecipeList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.RECIPE)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Filters a collection of items to find amulets and money.<br>
	 * It checks if an item is an {@code EtcItem} starting with "AMULET" or has the {@code TYPE2_MONEY} type.<br>
	 * The resulting list is capped at {@code MAX_SORT_LIST_ITEMS}.
	 * @param items The collection of {@code Item} objects to filter.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createAmulettList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getItemName().toUpperCase().startsWith("AMULET"))) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of {@code Item} objects into a list of {@code WarehouseItem} objects.<br>
	 * This method filters the items to include only specific types like spellbooks or money.<br>
	 * The resulting list is capped at a maximum size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A filtered list of {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createSpellbookList(Collection<Item> items)
	{
		// Books are the items required to learn class skills.
		final Set<Integer> bookIds = new HashSet<>();
		for (PlayerClass playerClass : PlayerClass.values())
		{
			for (SkillLearn skillLearn : SkillTreeData.getInstance().getCompleteClassSkillTree(playerClass).values())
			{
				for (ItemHolder requiredItem : skillLearn.getRequiredItems())
				{
					bookIds.add(requiredItem.getId());
				}
			}
		}
		
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && bookIds.contains(item.getId()) && (!item.getItemName().toUpperCase().startsWith("AMULET"))) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Filters a collection of items to find consumables.<br>
	 * This method identifies scrolls, shots, and money types.<br>
	 * It limits the result size to {@code MAX_SORT_LIST_ITEMS}.
	 * @param items The collection of {@code Item} objects to filter.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createConsumableList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && ((item.getEtcItem().getItemType() == EtcItemType.SCROLL) || (item.getEtcItem().getItemType() == EtcItemType.SHOT))) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Filters and converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method specifically identifies shot items and money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createShotList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.SHOT)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Filters and converts a collection of items into a list of {@code WarehouseItem} objects.<br>
	 * This method specifically identifies scrolls and money types.<br>
	 * It limits the resulting list to a maximum size defined by {@code MAX_SORT_LIST_ITEMS}.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A filtered list of {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createScrollList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.SCROLL)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of {@code Item} objects into a list of {@code WarehouseItem} objects.<br>
	 * This method filters for items that are seeds or money types.<br>
	 * The resulting list is capped at the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A list of filtered {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createSeedList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.SEED)) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Creates a list of {@code WarehouseItem} objects from the provided collection.<br>
	 * This method filters for specific items like money or certain types of miscellaneous items.<br>
	 * The resulting list is capped by the maximum allowed size.
	 * @param items The collection of {@code Item} objects to process.
	 * @return A filtered list of {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createOtherList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (((item.isEtcItem() && ((item.getEtcItem().getItemType() != EtcItemType.MATERIAL) && (item.getEtcItem().getItemType() != EtcItemType.RECIPE) && (item.getEtcItem().getItemType() != EtcItemType.SCROLL) && (item.getEtcItem().getItemType() != EtcItemType.SHOT))) || (item.getTemplate().getType2() == ItemTemplate.TYPE2_MONEY)) && (list.size() < MAX_SORT_LIST_ITEMS))
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	/**
	 * Converts a collection of {@code Item} objects into a list of {@code WarehouseItem} objects.<br>
	 * This method limits the resulting list size to {@code MAX_SORT_LIST_ITEMS}.
	 * @param items The collection of {@code Item} instances to process.
	 * @return A new {@code List} containing the converted {@code WarehouseItem} objects.
	 */
	private List<WarehouseItem> createAllList(Collection<Item> items)
	{
		final List<WarehouseItem> list = new ArrayList<>();
		for (Item item : items)
		{
			if (list.size() < MAX_SORT_LIST_ITEMS)
			{
				list.add(new WarehouseItem(item));
			}
		}
		
		return list;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.WAREHOUSE_WITHDRAW_LIST.writeId(this, buffer);
		/*
		 * 0x01-Private Warehouse 0x02-Clan Warehouse 0x03-Castle Warehouse 0x04-Warehouse
		 */
		buffer.writeShort(_whType);
		buffer.writeLong(_playerAdena);
		buffer.writeShort(_objects.size());
		for (WarehouseItem item : _objects)
		{
			buffer.writeShort(item.getItem().getType1());
			final int objectId = item.getObjectId();
			buffer.writeInt(objectId);
			buffer.writeInt(item.getItemId());
			buffer.writeLong(item.getCount());
			buffer.writeShort(item.getItem().getType2());
			buffer.writeShort(item.getCustomType1());
			buffer.writeInt(item.getItem().getBodyPart().getMask());
			buffer.writeShort(item.getEnchantLevel());
			buffer.writeShort(0);
			buffer.writeShort(item.getCustomType2());
			buffer.writeInt(objectId);
			if (item.isAugmented())
			{
				final int augmentationId = item.getAugmentationId();
				buffer.writeInt(0x0000FFFF & augmentationId);
				buffer.writeInt(augmentationId >> 16);
			}
			else
			{
				buffer.writeLong(0);
			}
			
			buffer.writeShort(item.getAttackElementType());
			buffer.writeShort(item.getAttackElementPower());
			for (byte i = 0; i < 6; i++)
			{
				buffer.writeShort(item.getElementDefAttr(i));
			}
			
			buffer.writeInt(item.getMana());
			buffer.writeInt(item.getTime());
			for (int op : item.getEnchantOptions())
			{
				buffer.writeShort(op);
			}
		}
	}
}
