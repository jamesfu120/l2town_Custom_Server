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
package org.l2jmobius.gameserver.network.serverpackets.virtualItem;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.IllusoryEquipmentConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.IllusoryEquipmentManager;
import org.l2jmobius.gameserver.managers.IllusoryEquipmentManager.Entry;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * @author CostyKiller, Notorion
 */
public class ExVirtualItemSystem extends ServerPacket
{
	private final Player _player;
	private final int _type;
	private final int _selectIndexMain;
	private final int _selectIndexSub;
	private final long _selectSlot;
	private final List<Entry> _active;
	private final int _used;
	
	public ExVirtualItemSystem(Player player, int type, int selectIndexMain, int selectIndexSub, long selectSlot)
	{
		_player = player;
		_type = type;
		_selectIndexMain = selectIndexMain;
		_selectIndexSub = selectIndexSub;
		_selectSlot = selectSlot;
		_active = IllusoryEquipmentManager.getInstance().getActiveEntries(player);
		_used = IllusoryEquipmentManager.getInstance().getUsedPoints(player);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_VIRTUALITEM_SYSTEM.writeId(this, buffer);
		final int acquired = _player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_ACQUIRED, 0);
		final int cap = IllusoryEquipmentManager.getInstance().getPointCap(_player);
		
		buffer.writeByte(_type);
		buffer.writeByte(true);
		buffer.writeInt(IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_EVENT_DURATION * 2592000);
		buffer.writeInt(Math.min(acquired, cap));
		buffer.writeInt(_used);
		buffer.writeInt(_selectIndexMain);
		buffer.writeInt(_selectIndexSub);
		buffer.writeLong(_selectSlot);
		buffer.writeInt(_active.size());
		for (Entry e : _active)
				{
					buffer.writeInt(e.main);
			buffer.writeInt(e.sub);
			buffer.writeInt(e.slot);
			buffer.writeInt(e.cost);
			buffer.writeInt(e.itemId);
			buffer.writeInt(e.enchant);

		}
		
		_player.sendPacket(new ExVirtualItemSystemBaseInfo(_player));
		_player.sendPacket(new ExVirtualItemSystemPointInfo(_player, cap - _used));
	}
}
