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
package org.l2jmobius.gameserver.network.clientpackets.prison;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.prison.Prisoner;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.prison.ExPrisonUserInfo;

/**
 * This packet is sent by the client to request information about a specific prison.<br>
 * It allows the server to identify which player's data needs to be retrieved and sent back as an {@code ExPrisonUserInfo} packet.
 * @author Liamxroy
 */
public class RequestPrisonUserInfo extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readByte(); // Dummy.
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Prisoner prisoner = player.getPrisonerInfo();
		final ItemHolder bail = prisoner.getBailHolder();
		if (!player.isPrisoner() || (bail == null))
		{
			player.sendPacket(new ExPrisonUserInfo(0, 0, 0)); // Type 0 hides the window.
			return;
		}
		
		final long itemCount = player.getInventory().getInventoryItemCount(bail.getId(), -1);
		player.sendPacket(new ExPrisonUserInfo(prisoner.getZoneId(), (int) Math.min(itemCount, Integer.MAX_VALUE), (int) Math.max(prisoner.getTimeLeft(), 0)));
	}
}
