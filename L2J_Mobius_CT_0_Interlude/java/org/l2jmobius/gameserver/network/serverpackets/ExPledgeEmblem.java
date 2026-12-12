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
import org.l2jmobius.gameserver.data.sql.CrestTable;
import org.l2jmobius.gameserver.entity.clan.Crest;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet handles the exchange of pledge emblems between players.<br>
 * It is used to synchronize emblem data across the network.
 * @author -Wooden-
 */
public class ExPledgeEmblem extends ServerPacket
{
	private final int _crestId;
	private final byte[] _data;
	
	/**
	 * Creates a new {@code ExPledgeEmblem} packet using a specific crest identifier.<br>
	 * This constructor retrieves the corresponding data from the {@code CrestTable}.<br>
	 * If no crest is found, the internal data will be set to {@code null}.
	 * @param crestId The unique identifier for the crest.
	 */
	public ExPledgeEmblem(int crestId)
	{
		_crestId = crestId;
		final Crest crest = CrestTable.getInstance().getCrest(crestId);
		_data = crest != null ? crest.getData() : null;
	}
	
	/**
	 * Creates a new {@code ExPledgeEmblem} packet.<br>
	 * This constructor initializes the emblem with specific identification and raw data.
	 * @param crestId The unique identifier for the crest.
	 * @param data The byte array containing the emblem information.
	 */
	public ExPledgeEmblem(int crestId, byte[] data)
	{
		_crestId = crestId;
		_data = data;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PLEDGE_EMBLEM.writeId(this, buffer);
		buffer.writeInt(0);
		buffer.writeInt(_crestId);
		if (_data != null)
		{
			buffer.writeInt(_data.length);
			buffer.writeBytes(_data);
		}
		else
		{
			buffer.writeInt(0);
		}
	}
}
