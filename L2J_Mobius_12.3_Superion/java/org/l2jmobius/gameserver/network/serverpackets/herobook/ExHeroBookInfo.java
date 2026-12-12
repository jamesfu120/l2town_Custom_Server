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
package org.l2jmobius.gameserver.network.serverpackets.herobook;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.mechanics.herobook.HeroBookInfoHolder;
import org.l2jmobius.gameserver.mechanics.herobook.HeroBookManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about an extended hero book to the client.<br>
 * It is used by {@code HeroBookManager} to synchronize specific book data.
 * @author Atronic
 */
public class ExHeroBookInfo extends ServerPacket
{
	private final int _level;
	private final int _points;
	private final int _chance;
	private final int _maxPoints;
	
	/**
	 * Creates a new {@code ExHeroBookInfo} packet from a hero book holder.<br>
	 * This constructor initializes the level and points based on the current state of the holder.
	 * @param holder The {@code HeroBookInfoHolder} containing the data to be sent to the client.
	 */
	public ExHeroBookInfo(HeroBookInfoHolder holder)
	{
		final int currentLevel = holder.getCurrentLevel();
		_level = currentLevel;
		final int currentExp = holder.getCurrentExp();
		_points = Math.min(HeroBookManager.getExpForNextLevel(_level), currentExp);
		final int expForNextLevel = HeroBookManager.getExpForNextLevel(Math.min(currentLevel, 300));
		_chance = (int) Math.min(((double) currentExp / expForNextLevel) * 10000, 10000);
		_maxPoints = HeroBookManager.getExpForNextLevel(_level);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_HERO_BOOK_INFO.writeId(this, buffer);
		buffer.writeInt(_points);
		buffer.writeInt(_level);
		buffer.writeInt(_chance);
		buffer.writeInt(_maxPoints);
	}
}
