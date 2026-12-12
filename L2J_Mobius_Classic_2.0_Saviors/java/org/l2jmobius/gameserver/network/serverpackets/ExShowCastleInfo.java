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

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.CastleTaxType;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends information about a castle to the client.<br>
 * It is used to display details such as ownership and tax types for siege castles.
 * @author KenM
 */
public class ExShowCastleInfo extends ServerPacket
{
	private final Collection<Castle> _castles;
	
	/**
	 * Initializes a new instance of {@code ExShowCastleInfo}.<br>
	 * This constructor retrieves all current castles from the {@code CastleManager}.<br>
	 * It prepares the data needed to send castle information to the client.
	 */
	public ExShowCastleInfo()
	{
		_castles = CastleManager.getInstance().getCastles();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SHOW_CASTLE_INFO.writeId(this, buffer);
		buffer.writeInt(_castles.size());
		for (Castle castle : _castles)
		{
			buffer.writeInt(castle.getResidenceId());
			if (castle.getOwnerId() > 0)
			{
				final int ownerId = castle.getOwnerId();
				if (ClanTable.getInstance().getClan(ownerId) != null)
				{
					buffer.writeString(ClanTable.getInstance().getClan(ownerId).getName());
				}
				else
				{
					PacketLogger.warning("Castle owner with no name! Castle: " + castle.getName() + " has an OwnerId = " + ownerId + " who does not have a  name!");
					buffer.writeString("");
				}
			}
			else
			{
				buffer.writeString("");
			}
			
			buffer.writeInt(castle.getTaxPercent(CastleTaxType.BUY));
			buffer.writeInt((int) (castle.getSiege().getSiegeDate().getTimeInMillis() / 1000));
		}
	}
}
