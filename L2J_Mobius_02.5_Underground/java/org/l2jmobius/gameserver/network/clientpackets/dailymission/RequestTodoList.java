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
package org.l2jmobius.gameserver.network.clientpackets.dailymission;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.dailymission.ExOneDayReceiveRewardList;

/**
 * This packet is sent by the client to request a list of daily missions.<br>
 * It allows the server to identify which tasks should be displayed to the player.
 * @author UnAfraid
 */
public class RequestTodoList extends ClientPacket
{
	private int _tab;
	@SuppressWarnings("unused")
	private int _showAllLevels;
	
	@Override
	protected void readImpl()
	{
		_tab = readByte(); // Daily Reward = 9, Event = 1, Instance Zone = 2
		_showAllLevels = readByte(); // Disabled = 0, Enabled = 1
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		switch (_tab)
		{
			// case 1:
			// {
			// player.sendPacket(new ExTodoListInzone());
			// break;
			// }
			// case 2:
			// {
			// player.sendPacket(new ExTodoListInzone());
			// break;
			// }
			case 9:
			{
				player.sendPacket(new ExOneDayReceiveRewardList(player));
				break;
			}
		}
	}
}
