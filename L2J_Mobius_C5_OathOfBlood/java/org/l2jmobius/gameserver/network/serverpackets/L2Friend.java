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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This class handles the server-to-client communication for friend list updates.<br>
 * It informs the client about changes to a player's social connections.
 */
public class L2Friend extends ServerPacket
{
	private final int _action; // 1 - add, 2 - modify, 3 - remove.
	private final String _name;
	private final int _objectId;
	private final int _isOnline;
	
	/**
	 * Creates a new {@code L2Friend} packet for a specific player.<br>
	 * This constructor sets the action type and extracts data from the {@code Player}.
	 * @param player The {@code Player} object to retrieve information from.
	 * @param action The action type to perform, such as 1 for add, 2 for modify, or 3 for remove.
	 */
	public L2Friend(Player player, int action)
	{
		_action = action;
		_name = player.getName();
		_objectId = player.getObjectId();
		_isOnline = player.isOnline() ? 1 : 0;
	}
	
	/**
	 * Creates a new {@code L2Friend} packet.<br>
	 * This constructor initializes the friend with a specific name and action type.<br>
	 * The object ID and online status are set to default values.
	 * @param name The name of the friend.
	 * @param action The action to perform, such as 1 for add, 2 for modify, or 3 for remove.
	 */
	public L2Friend(String name, int action)
	{
		_action = action;
		_name = name;
		_objectId = 0;
		_isOnline = 0;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.L2_FRIEND.writeId(this, buffer);
		buffer.writeInt(_action);
		buffer.writeInt(0); // (Character PK) Not zero. Unknown.
		buffer.writeString(_name);
		buffer.writeInt(_isOnline);
		buffer.writeInt(_objectId);
	}
}
