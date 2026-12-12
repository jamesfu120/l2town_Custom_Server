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
package org.l2jmobius.gameserver.network.clientpackets.newhenna;

import java.util.Map.Entry;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.HennaPatternPotentialData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.henna.DyePotentialFee;
import org.l2jmobius.gameserver.entity.item.henna.HennaPoten;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerHennaEnchant;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.newhenna.NewHennaPotenEnchant;

/**
 * Handles the client request to enchant a new henna with potential.<br>
 * This packet triggers the processing of {@code HennaPoten} and updates the player's inventory.
 * @author Index, Serenitty
 */
public class RequestNewHennaPotenEnchant extends ClientPacket
{
	private int _slotId;
	private int _costItemId;
	
	@Override
	protected void readImpl()
	{
		_slotId = readByte();
		_costItemId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_slotId < 1) || (_slotId > 4))
		{
			return;
		}
		
		final HennaList hennas = player.getHennaList();
		int dailyStep = hennas.getDyePotentialDailyStep();
		int dailyCount = hennas.getDyePotentialDailyCount();
		int privateStep = hennas.getDyePotentialPrivateStep(_slotId);
		int privateCount = hennas.getDyePotentialPrivateCount(_slotId);
		
		final HennaPoten hennaPattern = hennas.getPoten(_slotId);
		int enchantExp = hennaPattern.getEnchantExp();
		final int fullExpNeeded = HennaPatternPotentialData.getInstance().getExpForLevel(hennaPattern.getEnchantLevel());
		if ((enchantExp >= fullExpNeeded) && (hennaPattern.getEnchantLevel() == 20))
		{
			player.sendPacket(new NewHennaPotenEnchant(_slotId, hennaPattern.getEnchantLevel(), hennaPattern.getEnchantExp(), dailyStep, dailyCount, hennaPattern.getActiveStep(), privateStep, privateCount, true));
			return;
		}
		
		// Private attempts of the slot once all common attempts of the day are spent.
		final HennaPatternPotentialData potentialData = HennaPatternPotentialData.getInstance();
		final boolean isPrivate = (dailyCount <= 0) && (dailyStep == potentialData.getMaxPotenEnchantStep()) && (hennaPattern.getEnchantLevel() <= potentialData.getPrivateMaxLevel());
		final DyePotentialFee currentFee = isPrivate ? potentialData.getPrivateFee(privateStep) : potentialData.getFee(dailyStep);
		if ((currentFee == null) || ((isPrivate ? privateCount : dailyCount) <= 0))
		{
			return;
		}
		
		int costItemID = 0;
		if ((_costItemId == 97147) && !isPrivate) // Dye Powder
		{
			costItemID = _costItemId;
		}
		else
		{
			costItemID = currentFee.getItem().getId();
		}
		
		if (!player.destroyItemByItemId(ItemProcessType.FEE, costItemID, currentFee.getItem().getCount(), player, true))
		{
			return;
		}
		
		if (isPrivate)
		{
			privateCount -= 1;
			if ((privateCount <= 0) && (privateStep < potentialData.getMaxPrivateStep()))
			{
				privateStep += 1;
				final DyePotentialFee newFee = potentialData.getPrivateFee(privateStep);
				if (newFee != null)
				{
					privateCount = newFee.getDailyCount();
				}
				
				hennas.setDyePotentialPrivateStep(_slotId, privateStep);
			}
			
			hennas.setDyePotentialPrivateCount(_slotId, privateCount);
		}
		else
		{
			dailyCount -= 1;
			if ((dailyCount <= 0) && (dailyStep != potentialData.getMaxPotenEnchantStep()))
			{
				dailyStep += 1;
				final DyePotentialFee newFee = potentialData.getFee(dailyStep);
				if (newFee != null)
				{
					dailyCount = newFee.getDailyCount();
				}
				
				hennas.setDyePotentialDailyCount(dailyCount);
				hennas.setDyePotentialDailyStep(dailyStep);
			}
			else
			{
				hennas.setDyePotentialDailyCount(dailyCount);
			}
		}
		
		double totalChance = 0;
		double random = Rnd.nextDouble() * 100;
		for (Entry<Integer, Double> entry : currentFee.getEnchantExp().entrySet())
		{
			totalChance += entry.getValue();
			if (random <= totalChance)
			{
				final int increase = entry.getKey();
				int newEnchantExp = hennaPattern.getEnchantExp() + increase;
				final int PatternExpNeeded = HennaPatternPotentialData.getInstance().getExpForLevel(hennaPattern.getEnchantLevel());
				if ((newEnchantExp >= PatternExpNeeded) && (hennaPattern.getEnchantLevel() < 20))
				{
					newEnchantExp -= PatternExpNeeded;
					if (hennaPattern.getEnchantLevel() < HennaPatternPotentialData.getInstance().getMaxPotenLevel())
					{
						hennaPattern.setEnchantLevel(hennaPattern.getEnchantLevel() + 1);
						hennas.applyDyePotenSkills();
					}
				}
				
				hennaPattern.setEnchantExp(newEnchantExp);
				hennaPattern.setSlotPosition(_slotId);
				player.sendPacket(new NewHennaPotenEnchant(_slotId, hennaPattern.getEnchantLevel(), hennaPattern.getEnchantExp(), dailyStep, dailyCount, hennaPattern.getActiveStep(), privateStep, privateCount, true));
				
				// Notify to scripts.
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_HENNA_ENCHANT, player))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerHennaEnchant(player), player);
				}
				return;
			}
		}
	}
}
