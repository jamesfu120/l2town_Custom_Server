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
package org.l2jmobius.gameserver.network.serverpackets.ranking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.RankManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This packet contains information regarding the rankings for the Olympiad event.<br>
 * It provides data about players categorized by their specific ranking scope and category.
 * @author Berezkin Nikolay, Mobius
 */
public class ExOlympiadRankingInfo extends ServerPacket
{
	private final Player _player;
	private final int _tabId;
	private final int _rankingType;
	private final int _currentSeason;
	private final int _classId;
	private final int _serverId;
	private final Map<Integer, StatSet> _playerList;
	private final Map<Integer, StatSet> _snapshotList;
	
	/**
	 * Creates a new {@code ExOlympiadRankingInfo} packet.<br>
	 * This constructor initializes the ranking data for a specific player.<br>
	 * It retrieves the ranking lists of the requested season from the {@code RankManager}.
	 * @param player The {@code Player} object associated with this ranking info.
	 * @param tabId The ranking tab: 0 server, 1 class, 2 class on one selected server.
	 * @param rankingType The type of ranking to display: 0 the best players, 1 the places around the player.
	 * @param currentSeason 0 for the previous season, otherwise the current one.
	 * @param classId The unique identifier for the character class.
	 * @param serverId The unique identifier for the server.
	 */
	public ExOlympiadRankingInfo(Player player, int tabId, int rankingType, int currentSeason, int classId, int serverId)
	{
		_player = player;
		_tabId = tabId;
		_rankingType = rankingType;
		_currentSeason = currentSeason;
		_classId = classId;
		_serverId = serverId;
		
		final RankManager rankManager = RankManager.getInstance();
		_playerList = currentSeason == 0 ? rankManager.getPreviousOlyList() : rankManager.getOlyRankList();
		_snapshotList = currentSeason == 0 ? _playerList : rankManager.getSnapshotOlyList(); // A finished season has no rank changes.
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_OLYMPIAD_RANKING_INFO.writeId(this, buffer);
		buffer.writeByte(_tabId); // cRankingType
		buffer.writeByte(_rankingType); // cRankingScope
		buffer.writeByte(_currentSeason); // bCurrentSeason
		buffer.writeInt(_classId); // class id (default 148) or caller class id for personal rank
		buffer.writeInt(_serverId); // 0 - all servers, server id - for caller server
		
		// Another server selected in tab 2 has no players here.
		final boolean otherServer = (_tabId == 2) && (_serverId != 0) && (_serverId != ServerConfig.SERVER_ID);
		final List<StatSet> list = otherServer ? Collections.emptyList() : getRanking(_playerList);
		buffer.writeInt(list.size()); // nTotalUser, the client divides each rank by it
		buffer.writeInt(OlympiadConfig.OLYMPIAD_MIN_MATCHES); // nElectionMatchCount
		
		int fromIndex = 0;
		int toIndex = Math.min(list.size(), _tabId == 0 ? 100 : 50);
		if (_rankingType != 0)
		{
			final int playerRank = getRank(list, _player.getObjectId());
			fromIndex = Math.max(0, playerRank - 11);
			toIndex = playerRank == 0 ? 0 : Math.min(list.size(), playerRank + 9);
		}
		
		// The size is written for an empty list too, or the client drops the packet.
		buffer.writeInt(toIndex - fromIndex);
		
		final List<StatSet> snapshot = getRanking(_snapshotList);
		for (int index = fromIndex; index < toIndex; index++)
		{
			final StatSet player = list.get(index);
			final int rank = index + 1;
			final int previousRank = getRank(snapshot, player.getInt("charId"));
			buffer.writeSizedString(player.getString("name")); // name
			buffer.writeSizedString(player.getString("clanName")); // clan name
			buffer.writeInt(rank); // rank
			buffer.writeInt(previousRank == 0 ? rank : previousRank); // previous rank
			buffer.writeInt(OlympiadConfig.OLYMPIAD_MIN_MATCHES); // ElectionRank (474)
			buffer.writeInt(ServerConfig.SERVER_ID); // server id
			buffer.writeInt(player.getInt("level")); // level
			buffer.writeInt(player.getInt("classId")); // class id
			buffer.writeInt(player.getInt("clanLevel")); // clan level
			buffer.writeInt(player.getInt("competitions_won")); // win count
			buffer.writeInt(player.getInt("competitions_lost")); // lose count
			buffer.writeInt(player.getInt("competitions_drawn")); // DrawCount (474)
			buffer.writeInt(player.getInt("olympiad_points")); // points
			buffer.writeInt(player.getInt("count")); // hero count
			buffer.writeInt(player.getInt("legend_count")); // legend count
		}
	}
	
	/**
	 * Gets the participants of the requested tab in ranking order, so the rank within the tab is the index plus one.
	 * @param ranks The participants of the season by their place on the server.
	 * @return The ordered {@code List} of participants, only those of the requested class in the class tabs.
	 */
	private List<StatSet> getRanking(Map<Integer, StatSet> ranks)
	{
		final List<StatSet> ranking = new ArrayList<>();
		for (int place = 1; place <= ranks.size(); place++)
		{
			final StatSet participant = ranks.get(place);
			if ((_tabId == 0) || (participant.getInt("classId") == _classId))
			{
				ranking.add(participant);
			}
		}
		
		return ranking;
	}
	
	/**
	 * Gets the rank of a character in an ordered list.
	 * @param list The ordered list of participants.
	 * @param charId The object id of the character.
	 * @return The rank starting from 1, or 0 if the character is not in the list.
	 */
	private static int getRank(List<StatSet> list, int charId)
	{
		for (int index = 0; index < list.size(); index++)
		{
			if (list.get(index).getInt("charId") == charId)
			{
				return index + 1;
			}
		}
		
		return 0;
	}
}
