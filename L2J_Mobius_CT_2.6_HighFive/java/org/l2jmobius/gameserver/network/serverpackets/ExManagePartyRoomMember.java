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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchRoom;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet handles the management of members within a party room.<br>
 * It supports three modes: {@code 0} to add, {@code 1} to modify, and {@code 2} to quit.
 * @author Gnacik
 */
public class ExManagePartyRoomMember extends ServerPacket
{
	private final Player _player;
	private final PartyMatchRoom _room;
	private final int _mode;
	
	/**
	 * Creates a new {@code ExManagePartyRoomMember} packet.<br>
	 * This packet handles actions for members in a party match room.<br>
	 * It supports adding, modifying, or quitting members.
	 * @param player The {@code Player} who is performing the action.
	 * @param room The {@code PartyMatchRoom} where the action takes place.
	 * @param mode The operation type: 0 for add, 1 for modify, and 2 for quit.
	 */
	public ExManagePartyRoomMember(Player player, PartyMatchRoom room, int mode)
	{
		_player = player;
		_room = room;
		_mode = mode;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MANAGE_PARTY_ROOM_MEMBER.writeId(this, buffer);
		buffer.writeInt(_mode);
		buffer.writeInt(_player.getObjectId());
		buffer.writeString(_player.getName());
		buffer.writeInt(_player.getActiveClass());
		buffer.writeInt(_player.getLevel());
		buffer.writeInt(_room.getLocation());
		if (_room.getOwner().equals(_player))
		{
			buffer.writeInt(1);
		}
		else
		{
			if ((_room.getOwner().isInParty() && _player.isInParty()) && (_room.getOwner().getParty().getLeaderObjectId() == _player.getParty().getLeaderObjectId()))
			{
				buffer.writeInt(2);
			}
			else
			{
				buffer.writeInt(0);
			}
		}
	}
}
