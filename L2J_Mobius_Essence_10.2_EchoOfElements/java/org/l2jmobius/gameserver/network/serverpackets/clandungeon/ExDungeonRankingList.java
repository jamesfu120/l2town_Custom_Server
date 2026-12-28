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
package org.l2jmobius.gameserver.network.serverpackets.clandungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.events.ClanDungeonRankingManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends the clan dungeon ranking list to the client.<br>
 * It contains data retrieved from the {@code ClanDungeonRankingManager}.
 * @author Serenitty
 */
public class ExDungeonRankingList extends ServerPacket
{
	private static final int TOP_LIMIT = 150;
	private static final int SCOPE_MY_RANKING = 1;
	private static final int MY_RANKING_RANGE = 10;
	
	private final List<Entry<Integer, Integer>> _rankingData = new ArrayList<>();
	private final int _currentSeason;
	private final int _rankingscope;
	private final int _rankingId;
	
	/**
	 * Creates a new {@code ExDungeonRankingList} packet.<br>
	 * This constructor initializes the ranking data based on the provided parameters.
	 * @param season {@code 1} for the current week, {@code 0} for the previous one.
	 * @param scope {@code 0} for the top players, {@code 1} for the players ranked around the receiver.
	 * @param rankingid The unique identifier for the ranking.
	 */
	public ExDungeonRankingList(int season, int scope, int rankingid)
	{
		_currentSeason = season;
		_rankingscope = scope;
		_rankingId = rankingid;
		
		// The previous week is not stored, so its list is empty instead of repeating the current one.
		if (season != 0)
		{
			final int limit = scope == SCOPE_MY_RANKING ? Integer.MAX_VALUE : TOP_LIMIT;
			_rankingData.addAll(ClanDungeonRankingManager.getInstance().getTopPlayers(limit).entrySet());
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		int start = 0;
		int end = _rankingData.size();
		if (_rankingscope == SCOPE_MY_RANKING)
		{
			final int index = getRankingIndex(client.getPlayer());
			if (index < 0)
			{
				end = 0;
			}
			else
			{
				start = Math.max(0, index - MY_RANKING_RANGE);
				end = Math.min(end, index + MY_RANKING_RANGE);
			}
		}
		
		ServerPackets.EX_INZONE_RANKING_LIST.writeId(this, buffer);
		buffer.writeInt(_rankingId);
		buffer.writeByte(_rankingscope);
		buffer.writeByte(_currentSeason);
		buffer.writeInt(end - start);
		
		for (int i = start; i < end; i++)
		{
			final Entry<Integer, Integer> entry = _rankingData.get(i);
			final int rank = i + 1;
			final int playerObjectId = entry.getKey();
			final int score = entry.getValue();
			final String playerName = PlayerInfoTable.getInstance().getNameById(playerObjectId);
			final int playerClass = PlayerInfoTable.getInstance().getClassIdById(playerObjectId);
			final int level = PlayerInfoTable.getInstance().getLevelById(playerObjectId);
			final int race = PlayerInfoTable.getInstance().getRaceById(playerObjectId);
			final int pledgeClan = PlayerInfoTable.getInstance().getClanIdById(playerObjectId);
			final Clan clan = ClanTable.getInstance().getClan(pledgeClan);
			
			buffer.writeSizedString(playerName);
			buffer.writeInt(race);
			buffer.writeInt(playerClass);
			buffer.writeInt(level);
			
			if (clan != null)
			{
				buffer.writeSizedString(clan.getName());
				buffer.writeInt(clan.getLevel());
			}
			else
			{
				buffer.writeSizedString("");
				buffer.writeInt(0);
			}
			
			buffer.writeLong(score);
			buffer.writeInt(rank);
			buffer.writeInt(rank); // Previous rank is not stored, 0 would mark everyone as new.
		}
	}
	
	/**
	 * Finds the position of a player in the ranking.
	 * @param player The {@code Player} to look for, can be {@code null}.
	 * @return The zero based position, or {@code -1} if the player is not ranked.
	 */
	private int getRankingIndex(Player player)
	{
		if (player == null)
		{
			return -1;
		}
		
		final int objectId = player.getObjectId();
		for (int i = 0; i < _rankingData.size(); i++)
		{
			if (_rankingData.get(i).getKey() == objectId)
			{
				return i;
			}
		}
		
		return -1;
	}
}