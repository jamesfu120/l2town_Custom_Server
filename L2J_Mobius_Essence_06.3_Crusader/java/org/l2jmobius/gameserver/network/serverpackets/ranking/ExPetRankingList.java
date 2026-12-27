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
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.RankingCategory;
import org.l2jmobius.gameserver.entity.actor.enums.player.RankingScope;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.RankManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This packet is sent to the client to display a list of rankings for ExPets.<br>
 * It contains data retrieved from the {@code RankManager} based on specific categories and scopes.
 * @author Mobius
 */
public class ExPetRankingList extends ServerPacket
{
	// The tabs of the client window in their order, it has no class tab.
	private static final RankingCategory[] TABS =
	{
		RankingCategory.SERVER,
		RankingCategory.RACE,
		RankingCategory.CLAN,
		RankingCategory.FRIEND
	};
	
	private final Player _player;
	private final int _group;
	private final int _scope;
	private final int _type;
	private final int _petItemObjectId;
	private final Map<Integer, StatSet> _playerList;
	private final Map<Integer, StatSet> _snapshotList;
	
	/**
	 * Creates a new ranking list packet for extra pets.<br>
	 * This constructor initializes the data needed to send rankings to a player.
	 * @param player The {@code Player} who will receive this packet.
	 * @param group The tab, 0 server, 1 race, 2 clan and 3 friends.
	 * @param scope The list of the tab, 0 top and 1 around the selected pet.
	 * @param type The category or type of pet being ranked.
	 * @param petItemObjectId The unique object ID for the pet item.
	 */
	public ExPetRankingList(Player player, int group, int scope, int type, int petItemObjectId)
	{
		_player = player;
		_group = group;
		_scope = scope;
		_type = type;
		_petItemObjectId = petItemObjectId;
		_playerList = RankManager.getInstance().getPetRankList();
		_snapshotList = RankManager.getInstance().getSnapshotPetRankList();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PET_RANKING_LIST.writeId(this, buffer);
		buffer.writeByte(_group);
		buffer.writeByte(_scope);
		buffer.writeShort(_type);
		buffer.writeInt(_petItemObjectId);
		if (!_playerList.isEmpty())
		{
			// The group comes from the client; an out-of-range one threw here.
			final RankingCategory category = (_group >= 0) && (_group < TABS.length) ? TABS[_group] : null;
			final RankingScope scope = category == null ? null : category.getScopeByGroup(_scope);
			if (scope == null)
			{
				buffer.writeInt(0);
				return;
			}
			
			writeFilteredRankingData(buffer, category, scope);
		}
		else
		{
			buffer.writeInt(0);
		}
	}
	
	/**
	 * Writes the filtered ranking data into the provided buffer.<br>
	 * This method selects data based on the specified category and scope.<br>
	 * It handles filtering for server, race, clan, and friend categories.
	 * @param buffer The {@code WriteBuffer} to write the data into.
	 * @param category The {@code RankingCategory} used to determine the filter type.
	 * @param scope The {@code RankingScope} used to define the visibility of the data.
	 */
	private void writeFilteredRankingData(WriteBuffer buffer, RankingCategory category, RankingScope scope)
	{
		switch (category)
		{
			case SERVER:
			{
				writeScopeData(buffer, scope, new ArrayList<>(_playerList.entrySet()), new ArrayList<>(_snapshotList.entrySet()));
				break;
			}
			case RACE:
			{
				// Around the selected pet the client hides its type list but still sends the type selected there before.
				final Entry<Integer, StatSet> ownPet = scope == RankingScope.SELF ? findPet(_playerList.entrySet()) : null;
				final int type = ownPet == null ? _type : ownPet.getValue().getInt("petType");
				writeScopeData(buffer, scope, _playerList.entrySet().stream().filter(it -> it.getValue().getInt("petType") == type).toList(), _snapshotList.entrySet().stream().filter(it -> it.getValue().getInt("petType") == type).toList());
				break;
			}
			case CLAN:
			{
				final Clan playerClan = _player.getClan();
				writeScopeData(buffer, scope, playerClan == null ? Collections.emptyList() : _playerList.entrySet().stream().filter(it -> it.getValue().getString("clanName").equals(playerClan.getName())).toList(), playerClan == null ? Collections.emptyList() : _snapshotList.entrySet().stream().filter(it -> it.getValue().getString("clanName").equals(playerClan.getName())).toList());
				break;
			}
			case FRIEND:
			{
				// Pet rows store the owner as "ownerId"; reading "charId" threw and the tab never filled.
				final Set<Integer> friendList = _player.getFriends().getIds();
				writeScopeData(buffer, scope, _playerList.entrySet().stream().filter(it -> friendList.contains(it.getValue().getInt("ownerId"))).toList(), _snapshotList.entrySet().stream().filter(it -> friendList.contains(it.getValue().getInt("ownerId"))).toList());
				break;
			}
		}
	}
	
	/**
	 * Finds the pet selected in the window, or the first pet of the player when none is selected.
	 * @param pets The ranking entries to search.
	 * @return The entry of the pet, or {@code null} if it is not ranked.
	 */
	private Entry<Integer, StatSet> findPet(Collection<Entry<Integer, StatSet>> pets)
	{
		final String key = _petItemObjectId > 0 ? "controlledItemObjId" : "ownerId";
		final int objectId = _petItemObjectId > 0 ? _petItemObjectId : _player.getObjectId();
		for (Entry<Integer, StatSet> pet : pets)
		{
			if (pet.getValue().getInt(key, 0) == objectId)
			{
				return pet;
			}
		}
		
		return null;
	}
	
	/**
	 * Writes the ranking data to the provided {@code WriteBuffer}.<br>
	 * It filters and sorts the list based on the specified {@code RankingScope}.<br>
	 * The method handles different display limits like top ranks or a self-centered view.
	 * @param buffer The buffer used to write the packet data.
	 * @param scope The ranking scope determining which entries are included.
	 * @param list The full list of ranking entries.
	 * @param snapshot A secondary list of snapshots for comparison.
	 */
	private void writeScopeData(WriteBuffer buffer, RankingScope scope, List<Entry<Integer, StatSet>> list, List<Entry<Integer, StatSet>> snapshot)
	{
		// SELF centres on the requested pet (else the player's first); "charId" is not in pet rows, so it was always empty.
		final Entry<Integer, StatSet> playerData = findPet(list);
		final int indexOf = list.indexOf(playerData);
		int rank = 1;
		final List<Entry<Integer, StatSet>> limited;
		switch (scope)
		{
			case TOP_100:
			{
				limited = list.stream().limit(100).toList();
				break;
			}
			case ALL:
			{
				limited = list;
				break;
			}
			case TOP_150:
			{
				limited = list.stream().limit(150).toList();
				break;
			}
			case SELF:
			{
				final int start = Math.max(0, indexOf - 10);
				limited = playerData == null ? Collections.emptyList() : list.subList(start, Math.min(list.size(), indexOf + 10));
				rank = start + 1; // The place in this list, the key is the place on the server.
				break;
			}
			default:
			{
				limited = Collections.emptyList();
				break;
			}
		}
		
		// The previous rank is the position in the snapshot of the same filter, 0 = new. Non-SELF scopes wrote the
		// current rank (no change ever shown), and a pet missing from the snapshot wrote no field and shifted the rest of the packet.
		final Map<Integer, Integer> previousRanks = new HashMap<>();
		int position = 0;
		for (Entry<Integer, StatSet> ssData : snapshot.stream().sorted(Entry.comparingByKey()).toList())
		{
			position++;
			previousRanks.put(ssData.getValue().getInt("controlledItemObjId", 0), position);
		}
		
		buffer.writeInt(limited.size());
		for (Entry<Integer, StatSet> data : limited.stream().sorted(Entry.comparingByKey()).toList())
		{
			final StatSet pet = data.getValue();
			buffer.writeSizedString(pet.getString("name", ""));
			buffer.writeSizedString(pet.getString("owner_name", ""));
			buffer.writeSizedString(pet.getString("clanName", ""));
			buffer.writeInt(1000000 + pet.getInt("npcId", 16104));
			buffer.writeShort(pet.getInt("petType", 0));
			buffer.writeShort(pet.getInt("level", 1));
			buffer.writeShort(pet.getInt("owner_race", 0));
			buffer.writeShort(pet.getInt("owner_level", 1));
			buffer.writeInt(rank++); // rank
			buffer.writeInt(previousRanks.getOrDefault(pet.getInt("controlledItemObjId", 0), 0)); // previous rank
		}
	}
}
