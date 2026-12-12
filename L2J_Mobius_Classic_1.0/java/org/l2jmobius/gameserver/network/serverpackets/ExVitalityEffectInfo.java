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
import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet provides information regarding the vitality effect to the client.<br>
 * It is used by {@code ExVitalityEffectInfo} to synchronize visual effects with the game state.
 * @author Sdw
 */
public class ExVitalityEffectInfo extends ServerPacket
{
	private final int _vitalityBonus;
	private final int _vitalityItemsRemaining;
	private final int _points;
	
	/**
	 * Creates a new {@code ExVitalityEffectInfo} packet for a specific player.<br>
	 * This constructor calculates the vitality bonus, remaining items, and current points.<br>
	 * It uses data from the {@code Player} object to populate the packet fields.
	 * @param player The {@code Player} instance used to gather vitality statistics.
	 */
	public ExVitalityEffectInfo(Player player)
	{
		_points = player.getVitalityPoints();
		_vitalityBonus = (int) player.getStat().getVitalityExpBonus() * 100;
		_vitalityItemsRemaining = RatesConfig.VITALITY_MAX_ITEMS_ALLOWED - player.getVitalityItemsUsed();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_VITALITY_EFFECT_INFO.writeId(this, buffer);
		buffer.writeInt(_points);
		buffer.writeInt(_vitalityBonus); // Vitality Bonus
		// buffer.writeShort(0); // Vitality additional bonus in %
		buffer.writeShort(_vitalityItemsRemaining); // How much vitality items remaining for use
		buffer.writeShort(RatesConfig.VITALITY_MAX_ITEMS_ALLOWED); // Max number of items for use
	}
}
