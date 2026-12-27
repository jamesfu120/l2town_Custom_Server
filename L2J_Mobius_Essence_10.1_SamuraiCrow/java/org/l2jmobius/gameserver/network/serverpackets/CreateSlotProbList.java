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

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.RandomCraftRewardDataHolder;
import org.l2jmobius.gameserver.data.xml.RandomCraftData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send a list of slots and their associated probabilities to the client.<br>
 * It helps the client understand how items are distributed during random crafting processes.
 * @author Mobius
 */
public class CreateSlotProbList extends ServerPacket
{
	private final Map<RandomCraftRewardDataHolder, Double> _rewards;
	private final int _slot;
	
	/**
	 * This constructor initializes a new {@code CreateSlotProbList} packet.<br>
	 * The client asks only once, on game start, so it gets every possible reward and not the current item of the slot.
	 * @param player The {@code Player} who is receiving the packet.
	 * @param slot The integer ID of the slot to be processed.
	 */
	public CreateSlotProbList(Player player, int slot)
	{
		_slot = slot;
		_rewards = RandomCraftData.getInstance().getRewardProbabilities();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CRAFT_SLOT_PROB_LIST.writeId(this, buffer);
		buffer.writeInt(_slot);
		
		buffer.writeInt(_rewards.size());
		for (Entry<RandomCraftRewardDataHolder, Double> entry : _rewards.entrySet())
		{
			final RandomCraftRewardDataHolder reward = entry.getKey();
			buffer.writeInt(reward.getItemId());
			buffer.writeLong(reward.getCount());
			buffer.writeInt((int) Math.round(entry.getValue() * 1000000)); // The client shows 6 decimals.
		}
	}
}
