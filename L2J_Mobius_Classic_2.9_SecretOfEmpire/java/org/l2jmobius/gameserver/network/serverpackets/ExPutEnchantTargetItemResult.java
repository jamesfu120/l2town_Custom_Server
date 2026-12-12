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
 * This packet informs the client of the result when an item is placed as a target for enchanting.<br>
 * It handles the feedback sent from the server to the player after the {@code ExPutEnchantTargetItem} action.
 * @author nBd
 */
public class ExPutEnchantTargetItemResult extends ServerPacket
{
	private final int _result;
	
	/**
	 * Creates a new instance of {@code ExPutEnchantTargetItemResult}.<br>
	 * This constructor sets the final result value.
	 * @param result The integer result code to be sent to the client.
	 */
	public ExPutEnchantTargetItemResult(int result)
	{
		_result = result;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PUT_ENCHANT_TARGET_ITEM_RESULT.writeId(this, buffer);
		buffer.writeInt(_result);
	}
}
