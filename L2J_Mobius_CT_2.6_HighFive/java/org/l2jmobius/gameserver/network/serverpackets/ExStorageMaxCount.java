/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.RecipeBook;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet informs the client about the maximum storage capacity.<br>
 * It is used to synchronize the {@code max_count} limit for external storage.
 * @author -Wooden-, KenM
 */
public class ExStorageMaxCount extends ServerPacket
{
	private final int _inventory;
	private final int _warehouse;
	private final int _clan;
	private final int _privateSell;
	private final int _privateBuy;
	private final int _receipeD;
	private final int _recipe;
	private final int _inventoryExtraSlots;
	private final int _inventoryQuestItems;
	
	/**
	 * Creates a new {@code ExStorageMaxCount} packet for a specific player.<br>
	 * This method populates the storage limits based on the {@code Player} data.<br>
	 * It checks if the player's class is unlocked before setting values.
	 * @param player The {@code Player} object used to retrieve storage limits.
	 */
	public ExStorageMaxCount(Player player)
	{
		_inventory = player.getInventoryLimit();
		_warehouse = player.getWareHouseLimit();
		_privateSell = player.getPrivateSellStoreLimit();
		_privateBuy = player.getPrivateBuyStoreLimit();
		_clan = PlayerConfig.WAREHOUSE_SLOTS_CLAN;
		final RecipeBook recipeBook = player.getRecipeBook();
		_receipeD = recipeBook.getDwarfLimit();
		_recipe = recipeBook.getCommonLimit();
		_inventoryExtraSlots = (int) player.getStat().getValue(Stat.INV_LIM, 0);
		_inventoryQuestItems = PlayerConfig.INVENTORY_MAXIMUM_QUEST_ITEMS;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_STORAGE_MAX_COUNT.writeId(this, buffer);
		buffer.writeInt(_inventory);
		buffer.writeInt(_warehouse);
		buffer.writeInt(_clan);
		buffer.writeInt(_privateSell);
		buffer.writeInt(_privateBuy);
		buffer.writeInt(_receipeD);
		buffer.writeInt(_recipe);
		buffer.writeInt(_inventoryExtraSlots); // Belt inventory slots increase count
		buffer.writeInt(_inventoryQuestItems);
	}
}
