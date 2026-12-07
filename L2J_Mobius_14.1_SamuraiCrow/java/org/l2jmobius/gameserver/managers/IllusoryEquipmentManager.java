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
package org.l2jmobius.gameserver.managers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.IllusoryEquipmentConfig;
import org.l2jmobius.gameserver.data.holders.VirtualItemHolder;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.VirtualItemData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillConditionScope;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoEquipSlot;
import org.l2jmobius.gameserver.network.serverpackets.virtualItem.ExVirtualItemSystem;
import org.l2jmobius.gameserver.network.serverpackets.virtualItem.ExVirtualItemSystemBaseInfo;
import org.l2jmobius.gameserver.network.serverpackets.virtualItem.ExVirtualItemSystemPointInfo;

/**
 * Manages server-authoritative Illusory Equipment (Virtual Item System) state, persistence, and inventory hooks.
 * @author Notorion
 */
public class IllusoryEquipmentManager
{
	private static final String VAR_EQUIPPED = "ILLUSORY_EQUIPPED_ITEMS";
	private static final String VAR_EVENT_START = "VIRTUAL_ITEM_EVENT_START";
	private static final String VAR_PLAYER_SEASON = "ILLUSORY_SEASON_STAMP";
	private static final long MONTH_MILLIS = 2592000000L;
	private static final int[] SEASON_ITEM_IDS = { 60786, 60787, 60788, 60789, 60790, 60791, 60792, 60793, 60893, 60894, 60907, 60909 };
	private static final int[] SEASON_BUFF_IDS = { 29646, 29647, 29648, 29649, 29650, 29651 };
	private ScheduledFuture<?> _seasonEndTask;
	private static final ThreadLocal<Boolean> INTERNAL_OP = ThreadLocal.withInitial(() -> Boolean.FALSE);
	
	public static final class Entry
	{
		public int main;
		public int sub;
		public int slot;
		public int cost;
		public int itemId;
		public int enchant;
		public boolean skill;
	}
	
	protected IllusoryEquipmentManager()
	{
	}
	
	public static boolean isInternalOperation()
	{
		return INTERNAL_OP.get();
	}
	
	public synchronized void initEventLifecycle()
	{
		if (_seasonEndTask != null)
		{
			_seasonEndTask.cancel(false);
			_seasonEndTask = null;
		}
		
		if (!IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			GlobalVariablesManager.getInstance().remove(VAR_EVENT_START);
			return;
		}
		
		long start = GlobalVariablesManager.getInstance().getLong(VAR_EVENT_START, 0);
		if (start <= 0)
		{
			start = System.currentTimeMillis();
			GlobalVariablesManager.getInstance().set(VAR_EVENT_START, start);
		}
		
		final long end = start + (MONTH_MILLIS * IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_EVENT_DURATION);
		final long remaining = end - System.currentTimeMillis();
		if (remaining > 0)
		{
			_seasonEndTask = ThreadPool.schedule(this::expireOnlinePlayers, remaining);
		}
	}
	
	public boolean isEventActive()
	{
		if (!IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			return false;
		}
		final long start = GlobalVariablesManager.getInstance().getLong(VAR_EVENT_START, 0);
		if (start <= 0)
		{
			return true;
		}
		return System.currentTimeMillis() < (start + (MONTH_MILLIS * IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_EVENT_DURATION));
	}
	
	public void onPlayerEnter(Player player)
	{
		if (player == null)
		{
			return;
		}
		if (!IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			return;
		}
		
		if (!isEventActive())
		{
			cleanupSeasonData(player);
			return;
		}
		final long eventStart = GlobalVariablesManager.getInstance().getLong(VAR_EVENT_START, 0);
		if ((eventStart > 0) && (player.getVariables().getLong(VAR_PLAYER_SEASON, 0) != eventStart))
		{
			cleanupSeasonData(player);
			player.getVariables().set(VAR_PLAYER_SEASON, eventStart);
			return;
		}
		validateSession(player);
	}
	
	private void expireOnlinePlayers()
	{
		for (Player player : World.getInstance().getPlayers())
		{
			if ((player != null) && player.isOnline())
			{
				cleanupSeasonData(player);
			}
		}
	}
	
	private void cleanupSeasonData(Player player)
	{
		synchronized (player)
		{
			INTERNAL_OP.set(Boolean.TRUE);
			try
			{
				final List<Entry> list = loadSaved(player);
				boolean changed = !list.isEmpty();
				for (Item item : new ArrayList<>(player.getInventory().getItems()))
				{
					if (item.isVirtual())
					{
						changed = true;
						break;
					}
				}
				if (changed)
				{
					removeAllVirtual(player, list);
				}
				for (int itemId : SEASON_ITEM_IDS)
				{
					for (Item seasonItem : player.getInventory().getAllItemsByItemId(itemId))
					{
						player.destroyItem(ItemProcessType.DESTROY, seasonItem, seasonItem.getCount(), player, false);
						changed = true;
					}
				}
				for (int buffId : SEASON_BUFF_IDS)
				{
					player.stopSkillEffects(SkillFinishType.REMOVED, buffId);
				}
				if (player.getAccountVariables().hasVariable(AccountVariables.LCOIN_SHOP_PRODUCT_COUNT + 60907))
				{
					player.getAccountVariables().remove(AccountVariables.LCOIN_SHOP_PRODUCT_COUNT + 60907);
					changed = true;
				}
				if (player.getVariables().hasVariable(VAR_EQUIPPED) || player.getVariables().hasVariable(PlayerVariables.ILLUSORY_POINTS_BONUS) || player.getVariables().hasVariable(VAR_PLAYER_SEASON) || player.getVariables().hasVariable(PlayerVariables.ILLUSORY_POINTS_ACQUIRED) || player.getVariables().hasVariable(PlayerVariables.ILLUSORY_POINTS_USED))
				{
					player.getVariables().remove(VAR_EQUIPPED);
					player.getVariables().remove(PlayerVariables.ILLUSORY_POINTS_BONUS);
					player.getVariables().remove(VAR_PLAYER_SEASON);
					player.getVariables().remove(PlayerVariables.ILLUSORY_POINTS_ACQUIRED);
					player.getVariables().remove(PlayerVariables.ILLUSORY_POINTS_USED);
					changed = true;
				}
				if (changed)
				{
					player.flushInventoryUpdate();
					player.sendSkillList();
					player.sendItemList();
					player.broadcastUserInfo();
					player.sendPacket(new ExUserInfoEquipSlot(player));
				}
			}
			finally
			{
				INTERNAL_OP.set(Boolean.FALSE);
			}
		}
	}
	
	public void validateSession(Player player)
	{
		if ((player == null) || !isEventActive())
		{
			return;
		}
		
		synchronized (player)
		{
			INTERNAL_OP.set(Boolean.TRUE);
			try
			{
				final List<Entry> list = loadSaved(player);
				int used = 0;
				for (Entry e : list)
				{
					used += e.cost;
				}
				
				final int cap = getPointCap(player);
				boolean hasVirtualInventory = false;
				for (Item item : player.getInventory().getItems())
				{
					if (item.isVirtual())
					{
						hasVirtualInventory = true;
						break;
					}
				}
				
				if ((cap <= 0) || (used > cap))
				{
					if (!list.isEmpty() || hasVirtualInventory || (player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_USED, 0) > 0))
					{
						removeAllVirtual(player, list);
						saveList(player, Collections.emptyList());
						player.getVariables().set(PlayerVariables.ILLUSORY_POINTS_USED, 0);
						player.flushInventoryUpdate();
						player.sendSkillList();
						player.sendItemList();
						player.broadcastUserInfo();
						player.sendPacket(new ExUserInfoEquipSlot(player));
					}
				}
			}
			finally
			{
				INTERNAL_OP.set(Boolean.FALSE);
			}
		}
	}
	
	public int getPointCap(Player player)
	{
		if ((player == null) || !isEventActive())
		{
			return 0;
		}
		return IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_EVENT_POINTS_LIMIT + player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_BONUS, 0);
	}
	
	public List<Entry> getActiveEntries(Player player)
	{
		if (player == null)
		{
			return Collections.emptyList();
		}
		return loadSaved(player);
	}
	
	public int getUsedPoints(Player player)
	{
		if (player == null)
		{
			return 0;
		}
		return player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_USED, 0);
	}
	
	public void handleRequest(Player player, int type, int selectIndexMain, int selectIndexSub, long selectSlot, List<VirtualItemHolder> updateVisItemInfo)
	{
		if (player == null)
		{
			return;
		}
		
		if (!IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			return;
		}
		
		if (!isEventActive())
		{
			cleanupSeasonData(player);
			return;
		}
		final long eventStart = GlobalVariablesManager.getInstance().getLong(VAR_EVENT_START, 0);
		if ((eventStart > 0) && (player.getVariables().getLong(VAR_PLAYER_SEASON, 0) != eventStart))
		{
			cleanupSeasonData(player);
			player.getVariables().set(VAR_PLAYER_SEASON, eventStart);
			return;
		}
		validateSession(player);
		
		final List<VirtualItemHolder> items = updateVisItemInfo == null ? Collections.emptyList() : updateVisItemInfo;
		synchronized (player)
		{
			INTERNAL_OP.set(Boolean.TRUE);
			try
			{
				apply(player, type, selectIndexMain, selectIndexSub, selectSlot, items);
			}
			finally
			{
				INTERNAL_OP.set(Boolean.FALSE);
			}
		}
		
		player.sendPacket(new ExVirtualItemSystem(player, type, selectIndexMain, selectIndexSub, selectSlot));
	}
	
	private static List<Entry> loadSaved(Player player)
	{
		final List<Entry> list = new ArrayList<>();
		final String raw = player.getVariables().getString(VAR_EQUIPPED, "");
		if (raw.isEmpty())
		{
			return list;
		}
		
		for (String part : raw.split(";"))
		{
			final String[] seg = part.split(",");
			if (seg.length < 7)
			{
				continue;
			}
			
			try
			{
				final Entry e = new Entry();
				e.main = Integer.parseInt(seg[0]);
				e.sub = Integer.parseInt(seg[1]);
				e.slot = Integer.parseInt(seg[2]);
				e.cost = Integer.parseInt(seg[3]);
				e.itemId = Integer.parseInt(seg[4]);
				e.enchant = Integer.parseInt(seg[5]);
				e.skill = Integer.parseInt(seg[6]) == 1;
				if ((e.main > 0) && (e.itemId > 0))
				{
					list.add(e);
				}
			}
			catch (NumberFormatException ignored)
			{
			}
		}
		
		return list;
	}
	
	private static void saveList(Player player, List<Entry> list)
	{
		if (list.isEmpty())
		{
			player.getVariables().remove(VAR_EQUIPPED);
			return;
		}
		
		final StringBuilder sb = new StringBuilder();
		for (Entry e : list)
		{
			if (sb.length() > 0)
			{
				sb.append(';');
			}
			sb.append(e.main).append(',').append(e.sub).append(',').append(e.slot).append(',').append(e.cost).append(',').append(e.itemId).append(',').append(e.enchant).append(',').append(e.skill ? 1 : 0);
		}
		player.getVariables().set(VAR_EQUIPPED, sb.toString());
	}
	
	public void onManualUnequip(Player player, Item item)
	{
		if ((player == null) || (item == null) || !item.isVirtual())
		{
			return;
		}
		
		synchronized (player)
		{
			INTERNAL_OP.set(Boolean.TRUE);
			try
			{
				final int pdollSlot = item.getLocationSlot();
				if (item.isEquipped())
				{
					player.getInventory().unEquipItemInSlotAndRecord(pdollSlot);
				}
				player.destroyItem(ItemProcessType.DESTROY, item, player, false);
				syncRemovedVirtualEntry(player, item, pdollSlot);
				
				player.flushInventoryUpdate();
				player.sendItemList();
				player.broadcastUserInfo();
				player.sendPacket(new ExUserInfoEquipSlot(player));
			}
			finally
			{
				INTERNAL_OP.set(Boolean.FALSE);
			}
		}
	}
	
	public void onVirtualReplaced(Player player, Item item, int pdollSlot)
	{
		if ((player == null) || (item == null) || !item.isVirtual() || isInternalOperation())
		{
			return;
		}
		
		synchronized (player)
		{
			syncRemovedVirtualEntry(player, item, pdollSlot);
			player.flushInventoryUpdate();
			player.sendItemList();
		}
	}
	
	private void syncRemovedVirtualEntry(Player player, Item item, int pdollSlot)
	{
		final List<Entry> list = loadSaved(player);
		final int slotIdx = paperdollToVirtualSlot(item.getTemplate().getBodyPart(), pdollSlot);
		boolean removed = false;
		final Iterator<Entry> it = list.iterator();
		while (it.hasNext())
		{
			final Entry e = it.next();
			if (!e.skill && (e.itemId == item.getId()) && ((slotIdx <= 0) || (e.slot == slotIdx)))
			{
				it.remove();
				removed = true;
				break;
			}
		}
		if (!removed)
		{
			final Iterator<Entry> it2 = list.iterator();
			while (it2.hasNext())
			{
				final Entry e = it2.next();
				if (!e.skill && (e.itemId == item.getId()))
				{
					it2.remove();
					removed = true;
					break;
				}
			}
		}
		
		if (removed)
		{
			saveList(player, list);
			int used = 0;
			for (Entry e : list)
			{
				used += e.cost;
			}
			player.getVariables().set(PlayerVariables.ILLUSORY_POINTS_USED, used);
			player.sendPacket(new ExVirtualItemSystemBaseInfo(player));
			player.sendPacket(new ExVirtualItemSystemPointInfo(player, getPointCap(player) - used));
		}
	}
	
	private static int paperdollToVirtualSlot(BodyPart bp, int pdollSlot)
	{
		switch (bp)
		{
			case LR_EAR:
			case R_EAR:
			case L_EAR:
				return pdollSlot == Inventory.PAPERDOLL_LEAR ? 2 : (pdollSlot == Inventory.PAPERDOLL_REAR ? 1 : 0);
			case LR_FINGER:
			case R_FINGER:
			case L_FINGER:
				return pdollSlot == Inventory.PAPERDOLL_LFINGER ? 2 : (pdollSlot == Inventory.PAPERDOLL_RFINGER ? 1 : 0);
			case BROOCH_JEWEL:
				return ((pdollSlot >= Inventory.PAPERDOLL_BROOCH_JEWEL1) && (pdollSlot <= Inventory.PAPERDOLL_BROOCH_JEWEL6)) ? (pdollSlot - Inventory.PAPERDOLL_BROOCH_JEWEL1 + 1) : 0;
			case AGATHION:
				return ((pdollSlot >= Inventory.PAPERDOLL_AGATHION1) && (pdollSlot <= Inventory.PAPERDOLL_AGATHION5)) ? (pdollSlot - Inventory.PAPERDOLL_AGATHION1 + 1) : 0;
			case DECO:
				return ((pdollSlot >= Inventory.PAPERDOLL_DECO1) && (pdollSlot <= Inventory.PAPERDOLL_DECO6)) ? (pdollSlot - Inventory.PAPERDOLL_DECO1 + 1) : 0;
			default:
				return 0;
		}
	}
	
	private static int resolveTargetPaperdollSlot(Player player, Entry e)
	{
		final ItemTemplate template = ItemData.getInstance().getTemplate(e.itemId);
		if (template == null)
		{
			return -1;
		}
		
		switch (template.getBodyPart())
		{
			case LR_EAR:
			case R_EAR:
			case L_EAR:
			{
				if (e.slot == 1)
				{
					return Inventory.PAPERDOLL_REAR;
				}
				if (e.slot == 2)
				{
					return Inventory.PAPERDOLL_LEAR;
				}
				return -1;
			}
			case LR_FINGER:
			case R_FINGER:
			case L_FINGER:
			{
				if (e.slot == 1)
				{
					return Inventory.PAPERDOLL_RFINGER;
				}
				if (e.slot == 2)
				{
					return Inventory.PAPERDOLL_LFINGER;
				}
				return -1;
			}
			case BROOCH_JEWEL:
			{
				if (player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_BROOCH) == null)
				{
					return -2;
				}
				if ((e.slot >= 1) && (e.slot <= 6))
				{
					return e.slot <= player.getInventory().getBroochJewelSlots() ? (Inventory.PAPERDOLL_BROOCH_JEWEL1 + (e.slot - 1)) : -2;
				}
				return -1;
			}
			case AGATHION:
			{
				if (player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_LBRACELET) == null)
				{
					return -2;
				}
				if ((e.slot >= 1) && (e.slot <= 5))
				{
					return e.slot <= player.getInventory().getAgathionSlots() ? (Inventory.PAPERDOLL_AGATHION1 + (e.slot - 1)) : -2;
				}
				return -1;
			}
			case DECO:
			{
				if (player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_RBRACELET) == null)
				{
					return -2;
				}
				if ((e.slot >= 1) && (e.slot <= 6))
				{
					return e.slot <= player.getInventory().getTalismanSlots() ? (Inventory.PAPERDOLL_DECO1 + (e.slot - 1)) : -2;
				}
				return -1;
			}
			default:
			{
				return -1;
			}
		}
	}
	
	private static Entry buildEntry(int main, int sub, int slot)
	{
		if (main <= 0)
		{
			return null;
		}
		
		final VirtualItemHolder xml = VirtualItemData.getInstance().getVirtualItem(main, sub);
		if (xml == null)
		{
			return null;
		}
		
		final Entry e = new Entry();
		e.main = main;
		e.sub = sub;
		e.slot = slot;
		e.itemId = xml.getItemId();
		e.enchant = xml.getEnchant();
		if (e.itemId <= 0)
		{
			return null;
		}
		
		e.skill = xml.getSlot() == 0;
		if (e.skill && (SkillData.getInstance().getMaxLevel(e.itemId) <= 0))
		{
			return null;
		}
		
		if (!e.skill && (ItemData.getInstance().getTemplate(e.itemId) == null))
		{
			return null;
		}
		
		int cost = xml.getCostVISPoint();
		if (sub > 0)
		{
			int sum = 0;
			for (int i = 1; i <= sub; i++)
			{
				final VirtualItemHolder h = VirtualItemData.getInstance().getVirtualItem(main, i);
				if (h == null)
				{
					return null;
				}
				sum += h.getCostVISPoint();
			}
			cost = sum;
		}
		
		e.cost = Math.max(0, cost);
		return e;
	}
	
	private static boolean hasSkillInList(List<Entry> list, int skillId)
	{
		for (Entry e : list)
		{
			if (e.skill && (e.itemId == skillId))
			{
				return true;
			}
		}
		return false;
	}
	
	private static void removeEntry(Player player, Entry e)
	{
		if (e.skill)
		{
			player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, e.itemId);
			final Skill known = player.getKnownSkill(e.itemId);
			if (known != null)
			{
				player.removeSkill(known, true);
			}
			return;
		}
		
		final int targetSlot = resolveTargetPaperdollSlot(player, e);
		Item found = null;
		if (targetSlot >= 0)
		{
			final Item inSlot = player.getInventory().getPaperdollItem(targetSlot);
			if ((inSlot != null) && inSlot.isVirtual() && (inSlot.getId() == e.itemId))
			{
				found = inSlot;
			}
		}
		
		if (found == null)
		{
			for (Item item : new ArrayList<>(player.getInventory().getItems()))
			{
				if (item.isVirtual() && (item.getId() == e.itemId))
				{
					if (item.isEquipped())
					{
						found = item;
						break;
					}
					if (found == null)
					{
						found = item;
					}
				}
			}
		}
		
		if (found != null)
		{
			if (found.isEquipped())
			{
				player.getInventory().unEquipItemInSlotAndRecord(found.getLocationSlot());
			}
			player.destroyItem(ItemProcessType.DESTROY, found, player, false);
		}
	}
	
	private static void removeAllVirtual(Player player, List<Entry> list)
	{
		for (Entry e : list)
		{
			if (e.skill)
			{
				removeEntry(player, e);
			}
		}
		
		for (Item item : new ArrayList<>(player.getInventory().getItems()))
		{
			if (item.isVirtual())
			{
				if (item.isEquipped())
				{
					player.getInventory().unEquipItemInSlotAndRecord(item.getLocationSlot());
				}
				player.destroyItem(ItemProcessType.DESTROY, item, player, false);
			}
		}
	}
	
	private static boolean applyEntry(Player player, Entry e)
	{
		if (e.skill)
		{
			final Skill skill = SkillData.getInstance().getSkill(e.itemId, Math.max(1, e.enchant));
			if ((skill == null) || (player.isDualClassActive() && (player.getLevel() >= 115)) || !skill.checkConditions(SkillConditionScope.GENERAL, player, player))
			{
				return false;
			}
			player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, e.itemId);
			if (skill.isPassive())
			{
				player.addSkill(skill, true);
			}
			else
			{
				skill.applyEffects(player, player);
			}
			return true;
		}
		
		final int targetSlot = resolveTargetPaperdollSlot(player, e);
		if (targetSlot == -2)
		{
			return false;
		}
		
		final Item item = player.getInventory().addItem(ItemProcessType.REWARD, e.itemId, 1, player, null, false);
		if (item == null)
		{
			return false;
		}
		
		item.setVirtual(true);
		if (e.enchant > 0)
		{
			item.setEnchantLevel(e.enchant);
		}
		
		if (targetSlot >= 0)
		{
			final Item existing = player.getInventory().getPaperdollItem(targetSlot);
			if ((existing != null) && existing.isVirtual())
			{
				player.getInventory().unEquipItemInSlotAndRecord(targetSlot);
				player.destroyItem(ItemProcessType.DESTROY, existing, player, false);
			}
			player.getInventory().setPaperdollItem(targetSlot, item);
		}
		else
		{
			player.getInventory().equipItemAndRecord(item);
		}
		
		if (!item.isEquipped())
		{
			player.destroyItem(ItemProcessType.DESTROY, item, player, false);
			return false;
		}
		
		return true;
	}
	
	private void apply(Player player, int type, int selectIndexMain, int selectIndexSub, long selectSlot, List<VirtualItemHolder> updateVisItemInfo)
	{
		List<Entry> list = loadSaved(player);
		final int acquired = player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_ACQUIRED, 0);
		boolean changed = false;
		
		if (type == 3)
		{
			if (selectIndexMain <= 0)
			{
				removeAllVirtual(player, list);
				list = new ArrayList<>();
				changed = true;
			}
			else
			{
				final List<Entry> toRemove = new ArrayList<>();
				final Iterator<Entry> it = list.iterator();
				while (it.hasNext())
				{
					final Entry e = it.next();
					if ((e.main == selectIndexMain) && ((e.slot == (int) selectSlot) || (selectSlot == 0)))
					{
						toRemove.add(e);
						it.remove();
						changed = true;
					}
				}
				for (Entry e : toRemove)
				{
					if (!e.skill || !hasSkillInList(list, e.itemId))
					{
						removeEntry(player, e);
					}
				}
			}
		}
		else if (type == 2)
		{
			final List<Entry> requests = new ArrayList<>();
			if (!updateVisItemInfo.isEmpty())
			{
				for (VirtualItemHolder h : updateVisItemInfo)
				{
					final Entry e = buildEntry(h.getIndexMain(), h.getIndexSub(), (int) h.getSlot());
					if (e != null)
					{
						requests.add(e);
					}
				}
			}
			else if (selectIndexMain > 0)
			{
				final Entry e = buildEntry(selectIndexMain, selectIndexSub, (int) selectSlot);
				if (e != null)
				{
					requests.add(e);
				}
			}
			
			if (!requests.isEmpty())
			{
				final List<Entry> next = new ArrayList<>(list);
				final List<Entry> replaced = new ArrayList<>();
				boolean hasDuplicateEffect = false;
				for (Entry r : requests)
				{
					if (r.skill && hasSkillInList(next, r.itemId))
					{
						boolean replacingSameSlot = false;
						for (Entry ex : next)
						{
							if ((ex.main == r.main) && (ex.slot == r.slot))
							{
								replacingSameSlot = true;
								break;
							}
						}
						if (!replacingSameSlot)
						{
							hasDuplicateEffect = true;
						}
					}
					
					final Iterator<Entry> it = next.iterator();
					while (it.hasNext())
					{
						final Entry ex = it.next();
						if ((ex.main == r.main) && (ex.slot == r.slot))
						{
							replaced.add(ex);
							it.remove();
						}
					}
					next.add(r);
				}
				
				int totalCost = 0;
				for (Entry e : next)
				{
					totalCost += e.cost;
				}
				
				final int usable = Math.min(acquired, getPointCap(player));
				if (totalCost <= usable)
				{
					for (Entry old : replaced)
					{
						removeEntry(player, old);
					}
					boolean appliedAny = false;
					for (Entry r : requests)
					{
						if (!applyEntry(player, r))
						{
							next.remove(r);
						}
						else
						{
							appliedAny = true;
						}
					}
					
					if (appliedAny && !hasDuplicateEffect)
					{
						player.sendPacket(SystemMessageId.THE_SELECTED_ILLUSORY_EFFECT_IS_APPLIED);
					}
					
					list = next;
					changed = true;
				}
			}
		}
		
		int used = 0;
		for (Entry e : list)
		{
			used += e.cost;
		}
		
		if (changed)
		{
			saveList(player, list);
			player.getVariables().set(PlayerVariables.ILLUSORY_POINTS_USED, used);
			refreshPlayer(player);
		}
	}
	
	private static void refreshPlayer(Player player)
	{
		player.flushInventoryUpdate();
		player.sendSkillList();
		player.sendItemList();
		player.broadcastUserInfo();
		player.broadcastInfo();
		
		ThreadPool.schedule(() ->
		{
			if (player.isOnline())
			{
				player.sendPacket(new ExUserInfoEquipSlot(player));
				player.sendPacket(new ExVirtualItemSystem(player, 1, 0, 0, 0));
			}
		}, 600);
	}
	
	public static IllusoryEquipmentManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final IllusoryEquipmentManager INSTANCE = new IllusoryEquipmentManager();
	}
}
