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

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet updates the client on the current positions of all members within a {@code Party}.<br>
 * It is used to synchronize movement data for party members in real-time.
 * @author Mobius
 */
public class PartyMemberPosition extends ServerPacket
{
	private final Set<Player> _players = new HashSet<>();
	
	/**
	 * Creates a new {@code PartyMemberPosition} packet.<br>
	 * This constructor initializes the packet using the provided {@code Party} object.<br>
	 * It calls the {@code reuse} method to set up the internal data.
	 * @param party The {@code Party} containing the member locations.
	 */
	public PartyMemberPosition(Party party)
	{
		reuse(party);
	}
	
	/**
	 * Updates the internal location map for a {@code Party}.<br>
	 * This method clears existing data and populates it with current member positions.
	 * @param party The {@code Party} object to refresh.
	 */
	public void reuse(Party party)
	{
		_players.clear();
		for (Player member : party.getMembers())
		{
			if (member != null)
			{
				_players.add(member);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.PARTY_MEMBER_POSITION.writeId(this, buffer);
		buffer.writeInt(Math.min(40, _players.size()));
		for (Player player : _players)
		{
			buffer.writeInt(player.getObjectId());
			buffer.writeString(player.getName());
			buffer.writeInt(player.getLevel());
			buffer.writeInt(player.getPlayerClass().getId());
			buffer.writeInt(0);
			buffer.writeInt(player.getClanId());
			buffer.writeInt(0);
			buffer.writeInt(player.getX());
			buffer.writeInt(player.getY());
			buffer.writeInt(player.getZ());
		}
	}
}
