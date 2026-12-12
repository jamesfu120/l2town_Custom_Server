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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This packet is sent to the client to provide a list of heroes participating in an {@code Olympiad}.<br>
 * It contains information about each {@code Hero} and their current statistics.<br>
 * Use this class to synchronize the hero list with the game client.
 * @author -Wooden-, KenM, godson
 */
public class ExHeroList extends ServerPacket
{
	private final Map<Integer, StatSet> _heroList;
	
	/**
	 * Creates a new instance of {@code ExHeroList}.<br>
	 * This constructor initializes the internal hero list.<br>
	 * It retrieves data from the {@code Hero} singleton.
	 */
	public ExHeroList()
	{
		_heroList = Hero.getInstance().getHeroes();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_HERO_LIST.writeId(this, buffer);
		buffer.writeInt(_heroList.size());
		for (StatSet hero : _heroList.values())
		{
			buffer.writeString(hero.getString(Olympiad.CHAR_NAME));
			buffer.writeInt(hero.getInt(Olympiad.CLASS_ID));
			buffer.writeString(hero.getString(Hero.CLAN_NAME, ""));
			buffer.writeInt(hero.getInt(Hero.CLAN_CREST, 0));
			buffer.writeString(hero.getString(Hero.ALLY_NAME, ""));
			buffer.writeInt(hero.getInt(Hero.ALLY_CREST, 0));
			buffer.writeInt(hero.getInt(Hero.COUNT));
			buffer.writeInt(0);
		}
	}
}
