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
package handlers.items;

import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * This class handles the logic for special items that trigger a map display.<br>
 * It is activated when a player double-clicks the item in their inventory.
 */
public class Disguise implements IItemHandler
{
	/**
	 * Handles the logic for using a disguise item.<br>
	 * Checks if the user is a player and belongs to the correct territory.<br>
	 * Validates clan ownership and timing restrictions before applying the disguise.
	 * @param playable The {@code Playable} entity attempting to use the item.
	 * @param item The {@code Item} being used by the entity.
	 * @param forceUse A boolean indicating if the use is forced.
	 * @return {@code true} if the disguise was successfully applied, otherwise {@code false}.
	 */
	@Override
	public boolean onItemUse(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.YOUR_PET_CANNOT_CARRY_THIS_ITEM);
			return false;
		}
		
		final Player player = playable.asPlayer();
		final int regId = TerritoryWarManager.getInstance().getRegisteredTerritoryId(player);
		if ((regId > 0) && (regId == (item.getId() - 13596)))
		{
			if ((player.getClan() != null) && (player.getClan().getCastleId() > 0))
			{
				player.sendPacket(SystemMessageId.A_TERRITORY_OWNING_CLAN_MEMBER_CANNOT_USE_A_DISGUISE_SCROLL);
				return false;
			}
			
			TerritoryWarManager.getInstance().addDisguisedPlayer(player.getObjectId());
			player.broadcastUserInfo();
			playable.destroyItem(ItemProcessType.NONE, item.getObjectId(), 1, null, false);
			return true;
		}
		else if (regId > 0)
		{
			player.sendPacket(SystemMessageId.THE_DISGUISE_SCROLL_CANNOT_BE_USED_BECAUSE_IT_IS_MEANT_FOR_USE_IN_A_DIFFERENT_TERRITORY);
			return false;
		}
		else
		{
			player.sendPacket(SystemMessageId.THE_TERRITORY_WAR_EXCLUSIVE_DISGUISE_AND_TRANSFORMATION_CAN_BE_USED_20_MINUTES_BEFORE_THE_START_OF_THE_TERRITORY_WAR_TO_10_MINUTES_AFTER_ITS_END);
			return false;
		}
	}
}
