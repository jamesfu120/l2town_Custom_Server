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
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.siege.TerritoryWard;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to display the position of the player's own object.<br>
 * It helps synchronize the visual location of an entity for the local user.
 * @author Gigiikun
 */
public class ExShowOwnthingPos extends ServerPacket
{
	public static final ExShowOwnthingPos STATIC_PACKET = new ExShowOwnthingPos();
	
	/**
	 * Private constructor for the {@code ExShowOwnthingPos} packet.<br>
	 * This prevents other classes from creating new instances of this packet.
	 */
	private ExShowOwnthingPos()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SHOW_OWNTHING_POS.writeId(this, buffer);
		if (TerritoryWarManager.getInstance().isTWInProgress())
		{
			final Collection<TerritoryWard> territoryWardList = TerritoryWarManager.getInstance().getAllTerritoryWards();
			buffer.writeInt(territoryWardList.size());
			for (TerritoryWard ward : territoryWardList)
			{
				buffer.writeInt(ward.getTerritoryId());
				if (ward.getNpc() != null)
				{
					final Npc npc = ward.getNpc();
					buffer.writeInt(npc.getX());
					buffer.writeInt(npc.getY());
					buffer.writeInt(npc.getZ());
				}
				else if (ward.getPlayer() != null)
				{
					final Player player = ward.getPlayer();
					buffer.writeInt(player.getX());
					buffer.writeInt(player.getY());
					buffer.writeInt(player.getZ());
				}
				else
				{
					buffer.writeInt(0);
					buffer.writeInt(0);
					buffer.writeInt(0);
				}
			}
		}
		else
		{
			buffer.writeInt(0);
		}
	}
}
