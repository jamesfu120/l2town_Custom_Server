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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.Friends;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * Supports the "Chat with Friends" dialog functionality.<br>
 * This {@code FriendList} packet is sent to the client only during the login process.
 * @author Tempy
 */
public class FriendList extends ServerPacket
{
	private final List<FriendInfo> _info;
	
	private static class FriendInfo
	{
		int _objId;
		String _name;
		boolean _online;
		
		public FriendInfo(int objId, String name, boolean online)
		{
			_objId = objId;
			_name = name;
			_online = online;
		}
	}
	
	/**
	 * Creates a new {@code FriendList} for a specific player.<br>
	 * This method populates the friend list with names and online statuses.
	 * @param player The {@code Player} object used to retrieve the friend data.
	 */
	public FriendList(Player player)
	{
		final Friends friends = player.getFriends();
		_info = new ArrayList<>(friends.getIds().size());
		for (int objId : friends.getIds())
		{
			final String name = PlayerInfoTable.getInstance().getNameById(objId);
			final Player player1 = World.getPlayer(objId);
			boolean online = false;
			if ((player1 != null) && player1.isOnline())
			{
				online = true;
			}
			
			_info.add(new FriendInfo(objId, name, online));
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.L2_FRIEND_LIST.writeId(this, buffer);
		buffer.writeInt(_info.size());
		for (FriendInfo info : _info)
		{
			buffer.writeInt(info._objId); // character id
			buffer.writeString(info._name);
			buffer.writeInt(info._online); // online
			buffer.writeInt(info._online ? info._objId : 0); // object id if online
		}
	}
}
