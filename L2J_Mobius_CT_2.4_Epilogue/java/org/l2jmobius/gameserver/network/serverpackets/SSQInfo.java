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
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet updates the client's sky color based on the result of the {@code SevenSigns} competition.<br>
 * It ensures that the visual environment reflects the current state of the event.
 * @author Tempy
 */
public class SSQInfo extends ServerPacket
{
	private int _state = 0;
	
	/**
	 * Initializes a new {@code SSQInfo} object.<br>
	 * This constructor determines the competition state based on the Seven Signs results.<br>
	 * It checks if the seal validation period is active to set the internal state.
	 */
	public SSQInfo()
	{
		final int compWinner = SevenSigns.getInstance().getCabalHighestScore();
		if (SevenSigns.getInstance().isSealValidationPeriod())
		{
			if (compWinner == SevenSigns.CABAL_DAWN)
			{
				_state = 2;
			}
			else if (compWinner == SevenSigns.CABAL_DUSK)
			{
				_state = 1;
			}
		}
	}
	
	/**
	 * Creates a new {@code SSQInfo} object.<br>
	 * Sets the internal state of the packet.
	 * @param state The integer value representing the competition outcome.
	 */
	public SSQInfo(int state)
	{
		_state = state;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.SSQ_INFO.writeId(this, buffer);
		buffer.writeShort(256 + _state);
	}
}
