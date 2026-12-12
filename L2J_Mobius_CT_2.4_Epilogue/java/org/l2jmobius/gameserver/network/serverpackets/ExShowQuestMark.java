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
 * This packet is sent to the client to display a quest mark on the map.<br>
 * It helps players identify specific locations related to their active quests.
 * @author Luca Baldi
 */
public class ExShowQuestMark extends ServerPacket
{
	private final int _questId;
	
	/**
	 * Creates a new {@code ExShowQuestMark} packet.<br>
	 * This packet is used to display a quest mark to the client.<br>
	 * It stores the specific ID of the quest to be shown.
	 * @param questId The unique identifier for the quest.
	 */
	public ExShowQuestMark(int questId)
	{
		_questId = questId;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SHOW_QUEST_MARK.writeId(this, buffer);
		buffer.writeInt(_questId);
	}
}
