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
package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.groups.PartyDistributionType;
import org.l2jmobius.gameserver.entity.groups.matching.MatchingRoom;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchingRoom;
import org.l2jmobius.gameserver.network.serverpackets.ExSetPartyLooting;

/**
 * This packet handles requests from the client to modify party loot distribution.<br>
 * It allows players to change how loot is shared among members of a {@code Party}.
 * @author JIV, JankisLT
 */
public class RequestPartyLootModification extends ClientPacket
{
	private int _partyDistributionTypeId;
	
	@Override
	protected void readImpl()
	{
		_partyDistributionTypeId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PartyDistributionType partyDistributionType = PartyDistributionType.findById(_partyDistributionTypeId);
		if (partyDistributionType == null)
		{
			return;
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			// The master of a party room can change the type before forming a party.
			final MatchingRoom room = player.getMatchingRoom();
			final boolean changed = (room instanceof PartyMatchingRoom) && room.isLeader(player);
			if (changed)
			{
				((PartyMatchingRoom) room).changeLootType(partyDistributionType);
			}
			
			// The client locks the selection until this answer.
			player.sendPacket(new ExSetPartyLooting(changed ? 1 : 0, partyDistributionType));
			return;
		}
		
		if (!party.isLeader(player) || (partyDistributionType == party.getDistributionType()))
		{
			player.sendPacket(new ExSetPartyLooting(0, party.getDistributionType()));
			return;
		}
		
		party.requestLootChange(partyDistributionType);
	}
}
