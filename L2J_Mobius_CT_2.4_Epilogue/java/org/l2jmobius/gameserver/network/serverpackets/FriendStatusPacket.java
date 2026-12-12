/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to update the status of a friend.<br>
 * It provides information regarding whether a specific friend is currently online or offline.
 * @author JIV
 */
public class FriendStatusPacket extends ServerPacket
{
	private final boolean _online;
	private final int _objid;
	private final String _name;
	
	/**
	 * Creates a new {@code FriendStatusPacket} for a specific player.<br>
	 * This constructor retrieves the name and online status based on the provided ID.
	 * @param objId The unique identifier of the player.
	 */
	public FriendStatusPacket(int objId)
	{
		_objid = objId;
		_name = PlayerInfoTable.getInstance().getNameById(objId);
		_online = World.getPlayer(objId) != null;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.L2_FRIEND_STATUS.writeId(this, buffer);
		buffer.writeInt(_online);
		buffer.writeString(_name);
		buffer.writeInt(_objid);
	}
}
