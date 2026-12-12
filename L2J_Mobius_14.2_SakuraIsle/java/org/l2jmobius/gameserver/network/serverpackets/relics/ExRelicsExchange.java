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
package org.l2jmobius.gameserver.network.serverpackets.relics;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.RelicSystemConfig;
import org.l2jmobius.gameserver.data.holders.RelicCouponHolder;
import org.l2jmobius.gameserver.data.holders.RelicDataHolder;
import org.l2jmobius.gameserver.data.holders.RelicReplaceChanceHolder;
import org.l2jmobius.gameserver.data.xml.RelicCouponData;
import org.l2jmobius.gameserver.data.xml.RelicData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.RelicGrade;
import org.l2jmobius.gameserver.entity.actor.holders.player.PlayerRelicData;
import org.l2jmobius.gameserver.entity.actor.holders.player.RelicList;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Handles the exchange of relics between players.<br>
 * This packet is sent to the client to notify them of a successful relic trade.
 * @author CostyKiller
 */
public class ExRelicsExchange extends ServerPacket
{
	private final Player _player;
	private final int _index;
	private int _relicId;
	private boolean _success;
	
	/**
	 * Creates a new {@code ExRelicsExchange} packet.<br>
	 * This packet handles the exchange of relics for a specific player.
	 * @param player The {@code Player} who is performing the exchange.
	 * @param index The position or index of the relic in the UI.
	 * @param relicId The unique identifier of the relic to be exchanged.
	 */
	public ExRelicsExchange(Player player, int index, int relicId)
	{
		_player = player;
		_index = index;
		_relicId = relicId;
		_success = false;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_RELICS_EXCHANGE.writeId(this, buffer);
		
		final RelicList relicList = _player.getRelicList();
		final PlayerRelicData pendingRelic = relicList.getPendingRelic(_index, _relicId);
		int maxAttempts = 0;
		int attemptsRemaining = 0;
		if (pendingRelic != null)
		{
			final RelicDataHolder relicData = RelicData.getInstance().getRelic(_relicId);
			if (relicData != null)
			{
				final RelicGrade grade = relicData.getGrade();
				maxAttempts = RelicData.getInstance().getReplaceAttempts(grade);
				final int usedAttempts = pendingRelic.getReplaceAttemptsUsed();
				attemptsRemaining = Math.max(0, maxAttempts - usedAttempts);
				final List<ItemHolder> feeList = RelicData.getInstance().getReplaceFees(grade);
				if ((attemptsRemaining > 0) && !feeList.isEmpty())
				{
					final int feeIndex = Math.min(usedAttempts, feeList.size() - 1);
					final ItemHolder fee = feeList.get(feeIndex);
					final int obtainedRelicId = getRandomRelicId(_relicId, grade);
					if ((obtainedRelicId != 0) && relicList.replacePendingRelic(pendingRelic, obtainedRelicId, fee, usedAttempts))
					{
						_relicId = obtainedRelicId;
						attemptsRemaining--;
						_success = true;
					}
					
					if (RelicSystemConfig.RELIC_SYSTEM_DEBUG_ENABLED)
					{
						_player.sendMessage("Replace fee index: " + feeIndex + ", item: " + fee.getId() + " x" + fee.getCount());
					}
				}
			}
		}
		
		buffer.writeInt(_index);
		buffer.writeByte(_success);
		buffer.writeInt(attemptsRemaining); // Exchange attempts remaining.
		buffer.writeInt(maxAttempts); // Exchange attempts max.
		buffer.writeInt(_relicId);
		_player.sendPacket(new ExRelicsExchangeList(_player));
	}
	
	/**
	 * Selects a random relic ID based on the provided grade and current relic.<br>
	 * It filters out disabled IDs from coupons and determines if the result is shining or common.<br>
	 * The method uses weighted probabilities to pick a new relic from the available pool.
	 * @param currentRelicId The ID of the relic currently being replaced.
	 * @param grade The {@code RelicGrade} used to determine the loot pool and chances.
	 * @return The randomly selected relic ID or the original ID if no other options exist.
	 */
	private int getRandomRelicId(int currentRelicId, RelicGrade grade)
	{
		// Use disabled list from the grade ticket coupons:
		// 83009 = B-grade ticket, 83010 = A-grade ticket
		final int ticketItemId = grade == RelicGrade.BGRADE ? 83009 : 83010;
		final RelicCouponHolder coupon = RelicCouponData.getInstance().getCouponFromCouponItemId(ticketItemId);
		final Set<Integer> disabledIds = coupon != null ? (Set<Integer>) coupon.getDisabledIds() : Set.of();
		
		// Determine result type using XML replace chances
		final RelicReplaceChanceHolder replaceChances = RelicData.getInstance().getReplaceChances(grade);
		boolean shining = false;
		if (replaceChances != null)
		{
			final int roll = Rnd.get(100);
			final int failTop = replaceChances.getFailChance();
			final int commonTop = failTop + replaceChances.getSuccessCommonChance();
			// roll < failTop → failed replace, still give common (fallback)
			// roll < commonTop → COMMON result
			// else → SHINING result
			shining = roll >= commonTop;
		}
		
		// Build pool filtered by type and disabled list
		final List<RelicDataHolder> pool;
		if (shining)
		{
			final Collection<RelicDataHolder> shiningPool = RelicData.getInstance().getShiningRelicsByGrade(grade);
			pool = (shiningPool != null ? shiningPool.stream() : RelicData.getInstance().getRelicsByGrade(grade).stream()).filter(r -> (r.getRelicId() != currentRelicId) && !disabledIds.contains(r.getRelicId())).toList();
		}
		else
		{
			final Collection<RelicDataHolder> commonPool = RelicData.getInstance().getCommonRelicsByGrade(grade);
			pool = (commonPool != null ? commonPool.stream() : RelicData.getInstance().getRelicsByGrade(grade).stream()).filter(r -> (r.getRelicId() != currentRelicId) && !disabledIds.contains(r.getRelicId())).toList();
		}
		
		if (pool.isEmpty())
		{
			// Fall back to full grade pool if the type pool is empty after filtering
			final List<RelicDataHolder> fallback = RelicData.getInstance().getRelicsByGrade(grade).stream().filter(r -> (r.getRelicId() != currentRelicId) && !disabledIds.contains(r.getRelicId())).toList();
			if (fallback.isEmpty())
			{
				return currentRelicId;
			}
			final long totalFallback = fallback.stream().mapToLong(RelicDataHolder::getSummonChance).sum();
			long rng = Rnd.get(totalFallback);
			for (RelicDataHolder relic : fallback)
			{
				rng -= relic.getSummonChance();
				if (rng < 0)
				{
					return relic.getRelicId();
				}
			}
			return fallback.get(fallback.size() - 1).getRelicId();
		}
		
		// Weighted pick by summonChance within the selected pool
		final long totalWeight = pool.stream().mapToLong(RelicDataHolder::getSummonChance).sum();
		long rng = Rnd.get(totalWeight);
		for (RelicDataHolder relic : pool)
		{
			rng -= relic.getSummonChance();
			if (rng < 0)
			{
				return relic.getRelicId();
			}
		}
		
		return pool.get(pool.size() - 1).getRelicId();
	}
}
