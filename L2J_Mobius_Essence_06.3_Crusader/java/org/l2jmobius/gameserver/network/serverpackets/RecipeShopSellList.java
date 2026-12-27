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
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.recipe.ManufactureItem;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends a list of items that can be sold back to the recipe shop.<br>
 * It is used to inform the client about available sellable recipes.
 * @author Mobius
 */
public class RecipeShopSellList extends ServerPacket
{
	private final Player _buyer;
	private final Player _manufacturer;
	private final double _craftRate;
	private final double _craftCritical;
	private final List<ManufactureItem> _items;
	
	/**
	 * Creates a new {@code RecipeShopSellList} packet.<br>
	 * This packet identifies the players involved in a recipe sale.
	 * @param buyer The {@code Player} who is purchasing the item.
	 * @param manufacturer The {@code Player} who created the item.
	 */
	public RecipeShopSellList(Player buyer, Player manufacturer)
	{
		_buyer = buyer;
		_manufacturer = manufacturer;
		_craftRate = _manufacturer.getStat().getValue(Stat.CRAFT_RATE, 0);
		_craftCritical = _manufacturer.getStat().getValue(Stat.CRAFTING_CRITICAL, 0);
		_items = new ArrayList<>(manufacturer.getRecipeBook().getShopItems().values());
		buyer.addScript(new ShownWorkshop(manufacturer.getObjectId(), _items));
	}
	
	/**
	 * Checks if the workshop still offers a recipe at the price the buyer saw in the last list.
	 * @param buyer The {@code Player} who is purchasing the item.
	 * @param manufacturer The {@code Player} who owns the workshop.
	 * @param recipeId The unique identifier for the recipe.
	 * @return {@code true} if the price is the same, {@code false} if it changed or the recipe is not offered.
	 */
	public static boolean isShownPrice(Player buyer, Player manufacturer, int recipeId)
	{
		final ShownWorkshop shown = buyer.getScript(ShownWorkshop.class);
		final ManufactureItem offered = manufacturer.getRecipeBook().getShopItems().get(recipeId);
		if ((shown == null) || (offered == null) || (shown.manufacturerId() != manufacturer.getObjectId()))
		{
			return false;
		}
		
		for (ManufactureItem item : shown.items())
		{
			if (item.getRecipeId() == recipeId)
			{
				return item.getCost() == offered.getCost();
			}
		}
		
		return false;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.RECIPE_SHOP_SELL_LIST.writeId(this, buffer);
		buffer.writeInt(_manufacturer.getObjectId());
		buffer.writeInt((int) _manufacturer.getCurrentMp()); // Creator's MP
		buffer.writeInt(_manufacturer.getMaxMp()); // Creator's MP
		buffer.writeLong(_buyer.getAdena()); // Buyer Adena
		buffer.writeInt(_items.size());
		for (ManufactureItem item : _items)
		{
			buffer.writeInt(item.getRecipeId());
			buffer.writeInt(0); // CanCreate?
			buffer.writeLong(item.getCost());
			buffer.writeDouble(Math.min(_craftRate, 100.0));
			buffer.writeByte(_craftCritical > 0);
			buffer.writeDouble(Math.min(_craftCritical, 100.0));
		}
	}
	
	/**
	 * The last workshop list a buyer saw, a craft is refused when its price changed since.
	 * @param manufacturerId the object id of the workshop owner
	 * @param items the offered recipes with their prices
	 */
	private record ShownWorkshop(int manufacturerId, List<ManufactureItem> items)
	{
	}
}
