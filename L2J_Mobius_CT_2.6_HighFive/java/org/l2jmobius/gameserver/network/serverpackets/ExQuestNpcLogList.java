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
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send a list of NPC logs to the client.<br>
 * It contains data related to {@code NpcLogListHolder} for quest-related NPCs.
 * @author UnAfraid
 */
public class ExQuestNpcLogList extends ServerPacket
{
	private final int _questId;
	private final List<NpcHolder> _npcs = new ArrayList<>();
	
	/**
	 * Creates a new {@code ExQuestNpcLogList} for a specific quest.<br>
	 * This constructor initializes the internal quest identifier.
	 * @param questId The unique ID of the quest.
	 */
	public ExQuestNpcLogList(int questId)
	{
		_questId = questId;
	}
	
	/**
	 * Adds a new NPC entry to the quest log list.<br>
	 * This method creates a new {@code NpcHolder} and stores it in the internal list.
	 * @param npcId The unique identifier for the NPC.
	 * @param count The number of times this NPC appears in the log.
	 */
	public void addNpc(int npcId, int count)
	{
		_npcs.add(new NpcHolder(npcId, 0, count));
	}
	
	/**
	 * Adds a new NPC entry to the quest log list.<br>
	 * This method creates an {@code NpcHolder} and stores it in the internal list.
	 * @param npcId The unique identifier for the NPC.
	 * @param unknown A value representing the unknown status of the NPC.
	 * @param count The number of items or instances required for this NPC.
	 */
	public void addNpc(int npcId, int unknown, int count)
	{
		_npcs.add(new NpcHolder(npcId, unknown, count));
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_QUEST_NPC_LOG_LIST.writeId(this, buffer);
		buffer.writeInt(_questId);
		buffer.writeByte(_npcs.size());
		for (NpcHolder holder : _npcs)
		{
			buffer.writeInt((holder.getNpcId() + 1000000));
			buffer.writeByte(holder.getUnknown());
			buffer.writeInt(holder.getCount());
		}
	}
	
	private class NpcHolder
	{
		private final int _npcId;
		private final int _unknown;
		private final int _count;
		
		public NpcHolder(int npcId, int unknown, int count)
		{
			_npcId = npcId;
			_unknown = unknown;
			_count = count;
		}
		
		public int getNpcId()
		{
			return _npcId;
		}
		
		public int getUnknown()
		{
			return _unknown;
		}
		
		public int getCount()
		{
			return _count;
		}
	}
}
