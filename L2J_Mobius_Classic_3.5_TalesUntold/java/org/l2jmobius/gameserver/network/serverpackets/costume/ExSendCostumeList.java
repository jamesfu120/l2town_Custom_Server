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
package org.l2jmobius.gameserver.network.serverpackets.costume;

import java.util.Collection;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.CostumeTable;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Sends a list of available costumes to the client.<br>
 * This packet is used to synchronize costume data with the user interface.
 * @author JoeAlisson
 */
public class ExSendCostumeList extends ServerPacket
{
	private final Collection<CostumeTable> _costumes;
	
	/**
	 * Creates a new {@code ExSendCostumeList} packet for a single costume.<br>
	 * This constructor wraps the provided {@code CostumeTable} into a set.
	 * @param playerCostume The {@code CostumeTable} to be included in the packet.
	 */
	public ExSendCostumeList(CostumeTable playerCostume)
	{
		_costumes = Set.of(playerCostume);
	}
	
	/**
	 * Creates a new {@code ExSendCostumeList} packet.<br>
	 * This constructor initializes the list of costumes to be sent.
	 * @param costumes A {@code Set} of {@code CostumeTable} objects to include in the packet.
	 */
	public ExSendCostumeList(Set<CostumeTable> costumes)
	{
		_costumes = costumes;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SEND_COSTUME_LIST.writeId(this, buffer);
		buffer.writeInt(_costumes.size());
		for (CostumeTable costume : _costumes)
		{
			buffer.writeInt(costume.getId());
			buffer.writeLong(costume.getAmount());
			buffer.writeByte(costume.isLocked());
			buffer.writeByte(costume.checkIsNewAndChange());
		}
	}
}
