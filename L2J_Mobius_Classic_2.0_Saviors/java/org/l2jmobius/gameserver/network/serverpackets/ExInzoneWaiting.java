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

import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to a {@code Player} who is waiting to enter an instance.<br>
 * It informs the client about the current status of the {@code Instance} queue.
 * @author UnAfraid
 */
public class ExInzoneWaiting extends ServerPacket
{
	private final int _currentTemplateId;
	private final Map<Integer, Long> _instanceTimes;
	
	/**
	 * Creates a new {@code ExInzoneWaiting} packet for a specific player.<br>
	 * This method retrieves the current instance data and template IDs.<br>
	 * It also collects all instance times associated with the player.
	 * @param player The {@code Player} object to retrieve data from.
	 */
	public ExInzoneWaiting(Player player)
	{
		final Instance instance = InstanceManager.getInstance().getPlayerInstance(player, false);
		if (instance != null)
		{
			final int templateId = instance.getTemplateId();
			_currentTemplateId = (templateId >= 0) ? templateId : -1;
		}
		else
		{
			_currentTemplateId = -1;
		}
		_instanceTimes = InstanceManager.getInstance().getAllInstanceTimes(player);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_INZONE_WAITING_INFO.writeId(this, buffer);
		buffer.writeInt(_currentTemplateId);
		buffer.writeInt(_instanceTimes.size());
		for (Entry<Integer, Long> entry : _instanceTimes.entrySet())
		{
			final long instanceTime = TimeUnit.MILLISECONDS.toSeconds(entry.getValue() - System.currentTimeMillis());
			buffer.writeInt(entry.getKey());
			buffer.writeInt((int) instanceTime);
		}
	}
}
