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
import org.l2jmobius.gameserver.entity.actor.holders.player.CubicList;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet handles the transmission of extended user information for cubic data.<br>
 * It allows the server to send specific player details to the client.
 * @author Sdw
 */
public class ExUserInfoCubic extends ServerPacket
{
	private final Player _player;
	
	/**
	 * Creates a new {@code ExUserInfoCubic} packet for a specific player.<br>
	 * This constructor initializes the internal player reference.
	 * @param player The {@code Player} object associated with this packet.
	 */
	public ExUserInfoCubic(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_USER_INFO_CUBIC.writeId(this, buffer);
		buffer.writeInt(_player.getObjectId());
		final CubicList cubicList = _player.getCubicList();
		buffer.writeShort(cubicList.size());
		cubicList.getCubics().keySet().forEach(buffer::writeShort);
		buffer.writeInt(_player.getAgathionId());
	}
}
