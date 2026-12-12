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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends information about spells cast during an Olympiad event to the client.<br>
 * It contains a list of {@code BuffInfo} objects associated with the specific event.
 * @author godson
 */
public class ExOlympiadSpelledInfo extends ServerPacket
{
	private final int _playerId;
	private final List<BuffInfo> _effects = new ArrayList<>();
	
	/**
	 * Creates a new {@code ExOlympiadSpelledInfo} object for a specific player.<br>
	 * This constructor initializes the internal ID using the provided {@code Player}.
	 * @param player The {@code Player} instance used to set the ID.
	 */
	public ExOlympiadSpelledInfo(Player player)
	{
		_playerId = player.getObjectId();
	}
	
	/**
	 * Adds a new buff effect to the list of effects.<br>
	 * This method updates the internal {@code _effects} collection.
	 * @param info The {@code BuffInfo} object to be added.
	 */
	public void addSkill(BuffInfo info)
	{
		if ((info != null) && info.isInUse())
		{
			_effects.add(info);
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_OLYMPIAD_SPELLED_INFO.writeId(this, buffer);
		buffer.writeInt(_playerId);
		buffer.writeInt(_effects.size());
		for (BuffInfo info : _effects)
		{
			buffer.writeInt(info.getSkill().getDisplayId());
			buffer.writeShort(info.getSkill().getDisplayLevel());
			buffer.writeInt(info.getTime());
		}
	}
}
