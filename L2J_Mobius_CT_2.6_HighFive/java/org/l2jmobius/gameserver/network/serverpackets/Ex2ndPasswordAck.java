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
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet acknowledges the successful completion of a second password change.<br>
 * It is sent to the {@code GameClient} to confirm that the operation was processed.
 * @author mrTJO
 */
public class Ex2ndPasswordAck extends ServerPacket
{
	public static final int SUCCESS = 0;
	public static final int WRONG_PATTERN = 1;
	
	int _response;
	
	/**
	 * Creates a new {@code Ex2ndPasswordAck} packet.<br>
	 * This method sets the internal response code.
	 * @param response The integer status returned by the server.
	 */
	public Ex2ndPasswordAck(int response)
	{
		_response = response;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_2ND_PASSWORD_ACK.writeId(this, buffer);
		buffer.writeByte(0);
		buffer.writeInt(_response == WRONG_PATTERN);
		buffer.writeInt(0);
	}
}
