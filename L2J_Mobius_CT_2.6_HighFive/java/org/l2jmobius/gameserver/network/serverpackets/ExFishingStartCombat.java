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
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client when a creature starts combat while fishing.<br>
 * It informs the {@code GameClient} that an entity has entered a hostile state during the fishing action.
 * @author -Wooden-
 */
public class ExFishingStartCombat extends ServerPacket
{
	private final Creature _creature;
	private final int _time;
	private final int _hp;
	private final int _lureType;
	private final int _deceptiveMode;
	private final int _mode;
	
	/**
	 * Initializes a new {@code ExFishingStartCombat} packet.<br>
	 * This packet is used to start combat for a fishing creature.<br>
	 * It sets the initial state of the encounter.
	 * @param creature The {@code Creature} that will enter combat.
	 * @param time The duration or timestamp associated with the combat.
	 * @param hp The health points of the creature.
	 * @param mode The specific combat mode identifier.
	 * @param lureType The type of lure used to catch the creature.
	 * @param deceptiveMode The status of the deceptive mode for this encounter.
	 */
	public ExFishingStartCombat(Creature creature, int time, int hp, int mode, int lureType, int deceptiveMode)
	{
		_creature = creature;
		_time = time;
		_hp = hp;
		_mode = mode;
		_lureType = lureType;
		_deceptiveMode = deceptiveMode;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_FISHING_START_COMBAT.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeInt(_time);
		buffer.writeInt(_hp);
		buffer.writeByte(_mode); // mode: 0 = resting, 1 = fighting
		buffer.writeByte(_lureType); // 0 = newbie lure, 1 = normal lure, 2 = night lure
		buffer.writeByte(_deceptiveMode); // Fish Deceptive Mode: 0 = no, 1 = yes
	}
}
