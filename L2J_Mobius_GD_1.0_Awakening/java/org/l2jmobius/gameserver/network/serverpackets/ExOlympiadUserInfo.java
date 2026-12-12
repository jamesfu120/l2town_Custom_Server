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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.olympiad.Participant;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends information about a {@code Participant} in an Olympiad to the client.<br>
 * It is used to synchronize participant data during active events.
 * @author godson
 */
public class ExOlympiadUserInfo extends ServerPacket
{
	private final Player _player;
	private Participant _par = null;
	private int _curHp;
	private int _maxHp;
	private int _curCp;
	private int _maxCp;
	
	/**
	 * Creates a new {@code ExOlympiadUserInfo} packet for a specific player.<br>
	 * This constructor initializes the health and mana values from the {@code Player} object.<br>
	 * If the provided {@code Player} is {@code null}, it sets default values.
	 * @param player The {@code Player} whose information will be included in the packet.
	 */
	public ExOlympiadUserInfo(Player player)
	{
		_player = player;
		if (_player != null)
		{
			_curHp = (int) _player.getCurrentHp();
			_maxHp = _player.getMaxHp();
			_curCp = (int) _player.getCurrentCp();
			_maxCp = _player.getMaxCp();
		}
		else
		{
			_curHp = 0;
			_maxHp = 100;
			_curCp = 0;
			_maxCp = 100;
		}
	}
	
	/**
	 * Creates a new {@code ExOlympiadUserInfo} object using a {@code Participant}.<br>
	 * This constructor initializes the health and mana values from the participant's player.<br>
	 * If no player is associated with the participant, it sets default values.
	 * @param par The {@code Participant} used to populate the information.
	 */
	public ExOlympiadUserInfo(Participant par)
	{
		_par = par;
		_player = par.getPlayer();
		if (_player != null)
		{
			_curHp = (int) _player.getCurrentHp();
			_maxHp = _player.getMaxHp();
			_curCp = (int) _player.getCurrentCp();
			_maxCp = _player.getMaxCp();
		}
		else
		{
			_curHp = 0;
			_maxHp = 100;
			_curCp = 0;
			_maxCp = 100;
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_OLYMPIAD_USER_INFO.writeId(this, buffer);
		if (_player != null)
		{
			buffer.writeByte(_player.getOlympiadSide());
			buffer.writeInt(_player.getObjectId());
			buffer.writeString(_player.getName());
			buffer.writeInt(_player.getPlayerClass().getOriginalAwakenId());
		}
		else
		{
			buffer.writeByte(_par.getSide());
			buffer.writeInt(_par.getObjectId());
			buffer.writeString(_par.getName());
			buffer.writeInt(PlayerClass.getOriginalAwakenId(_par.getBaseClass()));
		}
		
		buffer.writeInt(_curHp);
		buffer.writeInt(_maxHp);
		buffer.writeInt(_curCp);
		buffer.writeInt(_maxCp);
	}
}
