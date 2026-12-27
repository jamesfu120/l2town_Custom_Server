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

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.managers.RankManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This packet sends the personal ranking information of a player's pet to the client.<br>
 * It contains specific data regarding the user's own entry in the {@code ExPetRanking} system.
 * @author Berezkin Nikolay
 */
public class ExPetRankingMyInfo extends ServerPacket
{
	private final int _petId;
	private final Entry<Integer, StatSet> _ranking;
	private final Entry<Integer, StatSet> _snapshotRanking;
	private final Map<Integer, StatSet> _rankingList;
	private final Map<Integer, StatSet> _snapshotList;
	
	/**
	 * Creates a new {@code ExPetRankingMyInfo} packet for a specific pet.<br>
	 * This constructor retrieves the ranking data for the given {@code petId}.<br>
	 * It fetches both current and snapshot rankings from the {@code RankManager}.
	 * @param petId The unique identifier of the pet to rank.
	 */
	public ExPetRankingMyInfo(int petId)
	{
		_petId = petId;
		
		final Map<Integer, StatSet> rankingList = RankManager.getInstance().getPetRankList();
		_ranking = rankingList.entrySet().stream().filter(it -> it.getValue().getInt("controlledItemObjId") == petId).findFirst().orElse(null);
		
		final Map<Integer, StatSet> snapshotList = RankManager.getInstance().getSnapshotPetRankList();
		_snapshotRanking = snapshotList.entrySet().stream().filter(it -> it.getValue().getInt("controlledItemObjId") == petId).findFirst().orElse(null);
		
		_rankingList = rankingList;
		_snapshotList = snapshotList;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PET_RANKING_MY_INFO.writeId(this, buffer);
		final StatSet pet = _ranking != null ? _ranking.getValue() : null;
		buffer.writeSizedString(pet != null ? pet.getString("name", "") : "");
		buffer.writeInt(_petId);
		buffer.writeInt(pet != null ? 1000000 + pet.getInt("npcId", 0) : 0);
		buffer.writeShort(pet != null ? pet.getInt("petType", 0) : 0);
		buffer.writeShort(pet != null ? pet.getInt("level", 0) : 0);
		buffer.writeInt(_ranking != null ? _ranking.getKey() : 0); // server rank
		buffer.writeInt(_snapshotRanking != null ? _snapshotRanking.getKey() : 0); // snapshot server rank
		buffer.writeInt(getTypeRank(_ranking, _rankingList)); // type rank
		buffer.writeInt(getTypeRank(_snapshotRanking, _snapshotList)); // snapshot type rank
	}
	
	/**
	 * Counts the place of a pet among the pets of its own type.
	 * @param ranking The entry of the pet, or {@code null} if it is not ranked.
	 * @param list The server ranking the entry belongs to.
	 * @return The place starting from 1, or {@code 0} if the pet is not ranked.
	 */
	private static int getTypeRank(Entry<Integer, StatSet> ranking, Map<Integer, StatSet> list)
	{
		if (ranking == null)
		{
			return 0;
		}
		
		final int place = ranking.getKey();
		final int type = ranking.getValue().getInt("petType", 0);
		int rank = 1;
		for (Entry<Integer, StatSet> entry : list.entrySet())
		{
			if ((entry.getKey() < place) && (entry.getValue().getInt("petType", 0) == type))
			{
				rank++;
			}
		}
		
		return rank;
	}
}
