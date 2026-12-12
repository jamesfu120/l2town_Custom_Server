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

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to provide a list of available party matches.<br>
 * It contains the necessary data for the client to display matching options.
 * @author Mobius
 */
public class PartyMatchList extends ServerPacket
{
	private final Collection<Player> _players;
	
	/**
	 * Creates a new {@code PartyMatchList} object.<br>
	 * This constructor initializes the list of players for a party match.
	 * @param players The collection of {@code Player} objects to include in the match.
	 */
	public PartyMatchList(Collection<Player> players)
	{
		_players = players;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.PARTY_MATCH_LIST.writeId(this, buffer);
		buffer.writeInt(_players.size());
		for (Player player : _players)
		{
			buffer.writeInt(player.getObjectId());
			buffer.writeString(player.getName());
			buffer.writeInt(player.getLevel());
			buffer.writeInt(player.getPlayerClass().getId());
			buffer.writeInt(player.getKarma() < 0);
			buffer.writeInt(player.getClanId());
			buffer.writeInt(player.isInParty()); // PartyMatchingAffilation 0 - no affilation 1-party 2-pending 3-?
			buffer.writeInt(player.getX());
			buffer.writeInt(player.getY());
			buffer.writeInt(player.getZ());
		}
	}
}
