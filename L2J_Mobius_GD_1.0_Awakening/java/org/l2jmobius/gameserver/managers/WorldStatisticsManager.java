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
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.item.enchant.EnchantResultType;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenersContainer;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageDealt;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnAttackableKill;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayableExpChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerClanJoin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerClanLeft;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerEnchantItem;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemAdd;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogout;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPKChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPrivateStoreSale;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPvPChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerQuestComplete;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerResurrect;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerShotUse;
import org.l2jmobius.gameserver.mechanics.events.holders.clan.OnClanWarFinish;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.statistics.RankEntry;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType.ValueMode;
import org.l2jmobius.gameserver.mechanics.statistics.UserStatEntry;
import org.l2jmobius.gameserver.network.GameClient;

/**
 * Collects the museum world statistics through event listeners and a minute tick,<br>
 * keeps the current month values in memory and serves ranking lists from the database.<br>
 * Values are keyed by (id type, id, statistic, parameter, month) in the world_statistics table.
 * @author Mobius
 */
public class WorldStatisticsManager
{
	private static final Logger LOGGER = Logger.getLogger(WorldStatisticsManager.class.getName());
	
	private static final int ID_TYPE_PLAYER = 0;
	private static final int ID_TYPE_CLAN = 1;
	private static final int MAX_RANK = 200;
	private static final long RANKING_CACHE_TIME = 5 * 60 * 1000;
	private static final long SAVE_INTERVAL = 5 * 60 * 1000;
	private static final long TICK_INTERVAL = 60 * 1000;
	private static final long TICK_SECONDS = TICK_INTERVAL / 1000;
	
	private static final String LOAD_VALUES = "SELECT stat_type, param, value FROM world_statistics WHERE id=? AND id_type=? AND month=?";
	private static final String SAVE_VALUE = "INSERT INTO world_statistics (id, id_type, stat_type, param, month, value) VALUES (?,?,?,?,?,?) ON DUPLICATE KEY UPDATE value=VALUES(value)";
	private static final String LOAD_RANKS = "SELECT id, rank, day FROM world_statistics_rank WHERE id_type=? AND stat_type=? AND param=? AND period=?";
	private static final String DELETE_RANKS = "DELETE FROM world_statistics_rank WHERE id_type=? AND stat_type=? AND param=? AND period=?";
	private static final String SAVE_RANK = "INSERT INTO world_statistics_rank (id_type, stat_type, param, period, id, rank, day) VALUES (?,?,?,?,?,?,?)";
	private static final String LOAD_USER = "SELECT stat_type, param, month, value FROM world_statistics WHERE id=? AND id_type=? ORDER BY month";
	
	/**
	 * Month and all time ranking lists of one statistic.
	 */
	public static class Ranking
	{
		private final List<RankEntry> _month;
		private final List<RankEntry> _total;
		private final long _time;
		
		protected Ranking(List<RankEntry> month, List<RankEntry> total)
		{
			_month = month;
			_total = total;
			_time = System.currentTimeMillis();
		}
		
		public List<RankEntry> getMonth()
		{
			return _month;
		}
		
		public List<RankEntry> getTotal()
		{
			return _total;
		}
		
		protected long getTime()
		{
			return _time;
		}
	}
	
	/**
	 * Ranks stored on a previous day, the base the rank change arrows are measured from.
	 */
	private static class RankSnapshot
	{
		private final Map<Integer, Integer> _ranks = new HashMap<>();
		private int _day = 0;
	}
	
	// Current month values, id -> (statistic key -> value).
	private final Map<Integer, Map<Long, Long>> _playerValues = new ConcurrentHashMap<>();
	private final Map<Integer, Map<Long, Long>> _clanValues = new ConcurrentHashMap<>();
	
	// Statistic keys changed since the last save, id -> keys.
	private final Map<Integer, Set<Long>> _dirtyPlayers = new ConcurrentHashMap<>();
	private final Map<Integer, Set<Long>> _dirtyClans = new ConcurrentHashMap<>();
	
	// Last seen adena per player object id, used to measure acquired adena.
	private final Map<Integer, Long> _lastAdena = new ConcurrentHashMap<>();
	
	// Ranking cache by statistic key.
	private final Map<Long, Ranking> _rankings = new ConcurrentHashMap<>();
	private volatile int _month = currentMonth();
	
	private final Consumer<OnPlayerLogin> _onPlayerLogin = event -> onLogin(event.getPlayer());
	private final Consumer<OnPlayerLogout> _onPlayerLogout = event -> onLogout(event.getPlayer());
	private final Consumer<OnPlayableExpChanged> _onExpChanged = event -> onExpChanged(event);
	private final Consumer<OnPlayerItemAdd> _onItemAdd = event -> onItemAdd(event.getPlayer(), event.getItem());
	private final Consumer<OnCreatureDeath> _onCreatureDeath = event -> onCreatureDeath(event.getAttacker(), event.getTarget());
	private final Consumer<OnCreatureDamageDealt> _onDamageDealt = event -> onDamageDealt(event.getAttacker(), event.getTarget(), event.getDamage());
	private final Consumer<OnCreatureDamageReceived> _onDamageReceived = event -> onDamageReceived(event.getAttacker(), event.getTarget(), event.getDamage());
	private final Consumer<OnAttackableKill> _onAttackableKill = event -> onAttackableKill(event.getAttacker(), event.getTarget());
	private final Consumer<OnPlayerPvPChanged> _onPvpChanged = event -> onPvpChanged(event.getPlayer(), event.getNewPoints() - event.getOldPoints());
	private final Consumer<OnPlayerPKChanged> _onPkChanged = event -> add(event.getPlayer(), StatisticType.PK_VICTORIES, 0, event.getNewPoints() - event.getOldPoints());
	private final Consumer<OnPlayerQuestComplete> _onQuestComplete = event -> add(event.getPlayer(), StatisticType.QUEST_CLEAR, 0, 1);
	private final Consumer<OnPlayerClanJoin> _onClanJoin = event -> add(event.getClan(), StatisticType.CLAN_JOINS, 1);
	private final Consumer<OnPlayerClanLeft> _onClanLeft = event -> add(event.getClan(), StatisticType.CLAN_WITHDRAWALS, 1);
	private final Consumer<OnClanWarFinish> _onClanWarFinish = event -> add(ClanTable.getInstance().getClan(event.getWinnerClanId()), StatisticType.CLAN_WARS_WON, 1);
	private final Consumer<OnPlayerEnchantItem> _onEnchantItem = event -> onEnchantItem(event.getPlayer(), event.getItem(), event.getResult());
	private final Consumer<OnPlayerShotUse> _onShotUse = event -> onShotUse(event.getPlayer(), event.getItem(), event.getShotType(), event.getCount());
	private final Consumer<OnPlayerResurrect> _onResurrect = event -> onResurrect(event.getReviver(), event.getPlayer());
	private final Consumer<OnPlayerPrivateStoreSale> _onStoreSale = event -> add(event.getSeller(), StatisticType.PRIVATE_STORE_SALES, 0, 1);
	
	protected WorldStatisticsManager()
	{
		// Events dispatched on a player container.
		listen(Containers.Players(), EventType.ON_PLAYER_LOGIN, _onPlayerLogin);
		listen(Containers.Players(), EventType.ON_PLAYER_LOGOUT, _onPlayerLogout);
		listen(Containers.Players(), EventType.ON_PLAYABLE_EXP_CHANGED, _onExpChanged);
		listen(Containers.Players(), EventType.ON_PLAYER_ITEM_ADD, _onItemAdd);
		listen(Containers.Players(), EventType.ON_CREATURE_DEATH, _onCreatureDeath);
		listen(Containers.Players(), EventType.ON_CREATURE_DAMAGE_DEALT, _onDamageDealt);
		listen(Containers.Players(), EventType.ON_CREATURE_DAMAGE_RECEIVED, _onDamageReceived);
		listen(Containers.Players(), EventType.ON_PLAYER_PVP_CHANGED, _onPvpChanged);
		listen(Containers.Players(), EventType.ON_PLAYER_PK_CHANGED, _onPkChanged);
		listen(Containers.Players(), EventType.ON_PLAYER_QUEST_COMPLETE, _onQuestComplete);
		listen(Containers.Players(), EventType.ON_PLAYER_ENCHANT_ITEM, _onEnchantItem);
		listen(Containers.Players(), EventType.ON_PLAYER_SHOT_USE, _onShotUse);
		listen(Containers.Players(), EventType.ON_PLAYER_RESURRECT, _onResurrect);
		listen(Containers.Players(), EventType.ON_PLAYER_PRIVATE_STORE_SALE, _onStoreSale);
		
		// Events dispatched on npc containers or without a container.
		listen(Containers.Global(), EventType.ON_ATTACKABLE_KILL, _onAttackableKill);
		listen(Containers.Global(), EventType.ON_PLAYER_CLAN_JOIN, _onClanJoin);
		listen(Containers.Global(), EventType.ON_PLAYER_CLAN_LEFT, _onClanLeft);
		listen(Containers.Global(), EventType.ON_CLAN_WAR_FINISH, _onClanWarFinish);
		
		ThreadPool.scheduleAtFixedRate(this::onTick, TICK_INTERVAL, TICK_INTERVAL);
		ThreadPool.scheduleAtFixedRate(this::save, SAVE_INTERVAL, SAVE_INTERVAL);
		LOGGER.info(getClass().getSimpleName() + ": Enabled.");
	}
	
	private void listen(ListenersContainer container, EventType type, Consumer<? extends IBaseEvent> consumer)
	{
		container.addListener(new ConsumerEventListener(container, type, consumer, this));
	}
	
	// ---------------------------------------------------------------- Value storage.
	
	private static int currentMonth()
	{
		final LocalDate today = LocalDate.now();
		return (today.getYear() * 100) + today.getMonthValue();
	}
	
	private static long statKey(int typeId, int param)
	{
		return (((long) typeId) << 32) | (param & 0xFFFFFFFFL);
	}
	
	private static int keyType(long key)
	{
		return (int) (key >> 32);
	}
	
	private static int keyParam(long key)
	{
		return (int) key;
	}
	
	private Map<Integer, Map<Long, Long>> valueMap(int idType)
	{
		return idType == ID_TYPE_CLAN ? _clanValues : _playerValues;
	}
	
	private Map<Integer, Set<Long>> dirtyMap(int idType)
	{
		return idType == ID_TYPE_CLAN ? _dirtyClans : _dirtyPlayers;
	}
	
	private Map<Long, Long> values(int idType, int id)
	{
		final Map<Integer, Map<Long, Long>> map = valueMap(idType);
		Map<Long, Long> values = map.get(id);
		if (values == null)
		{
			values = load(idType, id);
			final Map<Long, Long> existing = map.putIfAbsent(id, values);
			if (existing != null)
			{
				values = existing;
			}
		}
		
		return values;
	}
	
	private Map<Long, Long> load(int idType, int id)
	{
		final Map<Long, Long> values = new HashMap<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(LOAD_VALUES))
		{
			ps.setInt(1, id);
			ps.setInt(2, idType);
			ps.setInt(3, _month);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					values.put(statKey(rs.getInt("stat_type"), rs.getInt("param")), rs.getLong("value"));
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load statistics of " + id + ".", e);
		}
		
		return values;
	}
	
	/**
	 * Applies a value to a statistic following the statistic value mode.
	 * @param idType Player or clan.
	 * @param id The character or clan id.
	 * @param type The {@code StatisticType}.
	 * @param param The statistic parameter.
	 * @param value The delta for accumulated statistics, the candidate for max and current statistics.
	 */
	private void change(int idType, int id, StatisticType type, int param, long value)
	{
		if (value <= 0)
		{
			return;
		}
		
		final Map<Long, Long> values = values(idType, id);
		final Long statisticKey = Long.valueOf(statKey(type.getId(), param));
		synchronized (values)
		{
			final Long stored = values.get(statisticKey);
			final long old = stored != null ? stored.longValue() : 0;
			final ValueMode mode = type.getValueMode();
			long updated;
			if (mode == ValueMode.ACCUMULATE)
			{
				updated = old + value;
			}
			else if (mode == ValueMode.MAX)
			{
				updated = Math.max(old, value);
			}
			else
			{
				updated = value;
			}
			
			if (updated == old)
			{
				return;
			}
			
			values.put(statisticKey, Long.valueOf(updated));
		}
		
		Set<Long> dirty = dirtyMap(idType).get(id);
		if (dirty == null)
		{
			dirty = ConcurrentHashMap.newKeySet();
			final Set<Long> existing = dirtyMap(idType).putIfAbsent(id, dirty);
			if (existing != null)
			{
				dirty = existing;
			}
		}
		
		dirty.add(statisticKey);
	}
	
	/**
	 * Applies a value to a player statistic.
	 * @param player The {@code Player}.
	 * @param type The {@code StatisticType}.
	 * @param param The statistic parameter.
	 * @param value The delta, or the candidate value for max and current statistics.
	 */
	public void add(Player player, StatisticType type, int param, long value)
	{
		if (player == null)
		{
			return;
		}
		
		change(ID_TYPE_PLAYER, player.getObjectId(), type, param, value);
	}
	
	/**
	 * Applies a value to a clan statistic.
	 * @param clan The {@code Clan}.
	 * @param type The {@code StatisticType}.
	 * @param value The delta, or the candidate value for max and current statistics.
	 */
	public void add(Clan clan, StatisticType type, long value)
	{
		if (clan == null)
		{
			return;
		}
		
		change(ID_TYPE_CLAN, clan.getId(), type, 0, value);
	}
	
	/**
	 * Writes every changed value to the database and rolls the in memory values over on a new month.
	 */
	public synchronized void save()
	{
		final int month = _month;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SAVE_VALUE))
		{
			saveDirty(ps, ID_TYPE_PLAYER, month);
			saveDirty(ps, ID_TYPE_CLAN, month);
			ps.executeBatch();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not save statistics.", e);
		}
		
		final int now = currentMonth();
		if (now != month)
		{
			_playerValues.clear();
			_clanValues.clear();
			_rankings.clear();
			_month = now;
		}
	}
	
	private void saveDirty(PreparedStatement ps, int idType, int month) throws SQLException
	{
		final Map<Integer, Set<Long>> dirtyMap = dirtyMap(idType);
		final Map<Integer, Map<Long, Long>> valueMap = valueMap(idType);
		for (Entry<Integer, Set<Long>> entry : dirtyMap.entrySet())
		{
			final int id = entry.getKey();
			final Map<Long, Long> values = valueMap.get(id);
			final Set<Long> dirty = entry.getValue();
			final Set<Long> keys = new HashSet<>(dirty);
			dirty.removeAll(keys);
			if (values == null)
			{
				continue;
			}
			
			for (Long dirtyKey : keys)
			{
				final Long storedValue = values.get(dirtyKey);
				if (storedValue == null)
				{
					continue;
				}
				
				ps.setInt(1, id);
				ps.setInt(2, idType);
				ps.setInt(3, keyType(dirtyKey.longValue()));
				ps.setInt(4, keyParam(dirtyKey.longValue()));
				ps.setInt(5, month);
				ps.setLong(6, storedValue.longValue());
				ps.addBatch();
			}
		}
	}
	
	// ---------------------------------------------------------------- Rankings.
	
	/**
	 * Returns the cached ranking lists of a statistic, reloading them from the database every few minutes.
	 * @param type The {@code StatisticType}.
	 * @param param The statistic parameter.
	 * @return The {@code Ranking} with month and total lists.
	 */
	public Ranking getRanking(StatisticType type, int param)
	{
		final long key = statKey(type.getId(), param);
		Ranking ranking = _rankings.get(key);
		if ((ranking != null) && ((System.currentTimeMillis() - ranking.getTime()) < RANKING_CACHE_TIME))
		{
			return ranking;
		}
		
		ranking = new Ranking(loadRanking(type, param, true), loadRanking(type, param, false));
		_rankings.put(key, ranking);
		return ranking;
	}
	
	private List<RankEntry> loadRanking(StatisticType type, int param, boolean monthOnly)
	{
		final ValueMode mode = type.getValueMode();
		final boolean clan = type.isClan();
		final int typeId = type.getId();
		final boolean grouped = !monthOnly && (mode != ValueMode.CURRENT);
		String valueExpression = "w.value";
		if (grouped)
		{
			valueExpression = mode == ValueMode.MAX ? "MAX(w.value)" : "SUM(w.value)";
		}
		
		final StringBuilder sql = new StringBuilder("SELECT w.id, ");
		sql.append(valueExpression);
		sql.append(" AS total");
		if (clan)
		{
			sql.append(" FROM world_statistics w WHERE w.id_type=");
			sql.append(ID_TYPE_CLAN);
		}
		else
		{
			sql.append(", c.char_name, c.clanid FROM world_statistics w JOIN characters c ON c.charId=w.id WHERE w.id_type=");
			sql.append(ID_TYPE_PLAYER);
		}
		
		sql.append(" AND w.stat_type=? AND w.param=?");
		if (monthOnly)
		{
			sql.append(" AND w.month=?");
		}
		else if (mode == ValueMode.CURRENT)
		{
			sql.append(" AND w.month=(SELECT MAX(x.month) FROM world_statistics x WHERE x.id=w.id AND x.id_type=w.id_type AND x.stat_type=w.stat_type AND x.param=w.param)");
		}
		
		if (grouped)
		{
			sql.append(clan ? " GROUP BY w.id" : " GROUP BY w.id, c.char_name, c.clanid");
		}
		
		sql.append(" ORDER BY total DESC LIMIT ");
		sql.append(MAX_RANK);
		
		final int idType = clan ? ID_TYPE_CLAN : ID_TYPE_PLAYER;
		final int period = monthOnly ? 0 : 1;
		final RankSnapshot previous = loadSnapshot(idType, typeId, param, period);
		final List<RankEntry> entries = new ArrayList<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(sql.toString()))
		{
			ps.setInt(1, typeId);
			ps.setInt(2, param);
			if (monthOnly)
			{
				ps.setInt(3, _month);
			}
			
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final int id = rs.getInt("id");
					final long value = rs.getLong("total");
					if (value <= 0)
					{
						continue;
					}
					
					final int rank = entries.size() + 1;
					if (clan)
					{
						final Clan rankedClan = ClanTable.getInstance().getClan(id);
						if (rankedClan != null)
						{
							entries.add(new RankEntry(rank, id, rankedClan.getName(), value, id, rankedClan.getCrestId(), rankChange(previous, id, rank)));
						}
					}
					else
					{
						final int clanId = rs.getInt("clanid");
						final Clan rankedClan = clanId > 0 ? ClanTable.getInstance().getClan(clanId) : null;
						entries.add(new RankEntry(rank, id, rs.getString("char_name"), value, clanId, rankedClan != null ? rankedClan.getCrestId() : 0, rankChange(previous, id, rank)));
					}
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load ranking " + type + " " + param + ".", e);
		}
		
		if (previous._day != currentDay())
		{
			saveSnapshot(idType, typeId, param, period, entries);
		}
		
		return entries;
	}
	
	private static int currentDay()
	{
		final LocalDate today = LocalDate.now();
		return (today.getYear() * 10000) + (today.getMonthValue() * 100) + today.getDayOfMonth();
	}
	
	/**
	 * Rank change arrow against the stored snapshot: newcomers rise, an empty snapshot shows no arrows.
	 * @param previous The {@code RankSnapshot} of a previous day.
	 * @param id The character or clan id.
	 * @param rank The current rank.
	 * @return -1 down, 0 same, 1 up.
	 */
	private static int rankChange(RankSnapshot previous, int id, int rank)
	{
		if (previous._ranks.isEmpty())
		{
			return 0;
		}
		
		final Integer old = previous._ranks.get(id);
		return old != null ? Integer.signum(old.intValue() - rank) : 1;
	}
	
	private RankSnapshot loadSnapshot(int idType, int typeId, int param, int period)
	{
		final RankSnapshot snapshot = new RankSnapshot();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(LOAD_RANKS))
		{
			ps.setInt(1, idType);
			ps.setInt(2, typeId);
			ps.setInt(3, param);
			ps.setInt(4, period);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					snapshot._ranks.put(rs.getInt("id"), rs.getInt("rank"));
					snapshot._day = rs.getInt("day");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load rank snapshot " + typeId + " " + param + ".", e);
		}
		
		return snapshot;
	}
	
	private void saveSnapshot(int idType, int typeId, int param, int period, List<RankEntry> entries)
	{
		final int day = currentDay();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement delete = con.prepareStatement(DELETE_RANKS);
			PreparedStatement insert = con.prepareStatement(SAVE_RANK))
		{
			delete.setInt(1, idType);
			delete.setInt(2, typeId);
			delete.setInt(3, param);
			delete.setInt(4, period);
			delete.executeUpdate();
			for (RankEntry entry : entries)
			{
				insert.setInt(1, idType);
				insert.setInt(2, typeId);
				insert.setInt(3, param);
				insert.setInt(4, period);
				insert.setInt(5, entry.getId());
				insert.setInt(6, entry.getRank());
				insert.setInt(7, day);
				insert.addBatch();
			}
			
			insert.executeBatch();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not save rank snapshot " + typeId + " " + param + ".", e);
		}
	}
	
	/**
	 * Returns the month and total value of every statistic the player has a record for.
	 * @param player The {@code Player}.
	 * @return The list of {@code UserStatEntry}.
	 */
	public List<UserStatEntry> getUserStatistics(Player player)
	{
		save();
		
		final Map<Long, Long> monthValues = new HashMap<>();
		final Map<Long, Long> totalValues = new HashMap<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(LOAD_USER))
		{
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, ID_TYPE_PLAYER);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final int typeId = rs.getInt("stat_type");
					final StatisticType type = StatisticType.getById(typeId);
					if (type == null)
					{
						continue;
					}
					
					final Long statisticKey = Long.valueOf(statKey(typeId, rs.getInt("param")));
					final Long rowValue = Long.valueOf(rs.getLong("value"));
					if (rs.getInt("month") == _month)
					{
						monthValues.put(statisticKey, rowValue);
					}
					
					final Long stored = totalValues.get(statisticKey);
					final long old = stored != null ? stored.longValue() : 0;
					final ValueMode mode = type.getValueMode();
					if (mode == ValueMode.ACCUMULATE)
					{
						totalValues.put(statisticKey, Long.valueOf(old + rowValue.longValue()));
					}
					else if (mode == ValueMode.MAX)
					{
						totalValues.put(statisticKey, Long.valueOf(Math.max(old, rowValue.longValue())));
					}
					else
					{
						totalValues.put(statisticKey, rowValue); // Rows arrive ordered by month, the last one is current.
					}
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load statistics of " + player + ".", e);
		}
		
		final List<UserStatEntry> entries = new ArrayList<>(totalValues.size());
		for (Entry<Long, Long> entry : totalValues.entrySet())
		{
			final Long statisticKey = entry.getKey();
			final Long month = monthValues.get(statisticKey);
			entries.add(new UserStatEntry(keyType(statisticKey.longValue()), keyParam(statisticKey.longValue()), month != null ? month.longValue() : 0, entry.getValue().longValue()));
		}
		
		return entries;
	}
	
	// ---------------------------------------------------------------- Event handlers.
	
	private void onLogin(Player player)
	{
		final Integer objectId = Integer.valueOf(player.getObjectId());
		_playerValues.put(objectId, load(ID_TYPE_PLAYER, objectId.intValue()));
		_lastAdena.put(objectId, Long.valueOf(player.getAdena()));
	}
	
	private void onLogout(Player player)
	{
		save();
		final Integer objectId = Integer.valueOf(player.getObjectId());
		_playerValues.remove(objectId);
		_dirtyPlayers.remove(objectId);
		_lastAdena.remove(objectId);
	}
	
	private void onExpChanged(OnPlayableExpChanged event)
	{
		final Playable playable = event.getPlayable();
		if (!playable.isPlayer())
		{
			return;
		}
		
		add(playable.asPlayer(), StatisticType.ACQUIRED_XP, 0, event.getNewExp() - event.getOldExp());
	}
	
	private void onItemAdd(Player player, Item item)
	{
		if ((player == null) || (item == null) || (item.getId() != Inventory.ADENA_ID))
		{
			return;
		}
		
		final Long adena = Long.valueOf(player.getAdena());
		final Long last = _lastAdena.put(Integer.valueOf(player.getObjectId()), adena);
		if (last != null)
		{
			add(player, StatisticType.ACQUIRED_ADENA, 0, adena.longValue() - last.longValue());
		}
	}
	
	private void onCreatureDeath(Creature attacker, Creature target)
	{
		if ((target == null) || !target.isPlayer())
		{
			return;
		}
		
		final Player player = target.asPlayer();
		add(player, StatisticType.DEATHS, 0, 1);
		if (attacker == null)
		{
			return;
		}
		
		final Player killer = attacker.isPlayable() ? attacker.asPlayer() : null;
		if ((killer != null) && (killer != player))
		{
			add(player, ((player.getPvpFlag() > 0) || (player.getReputation() < 0)) ? StatisticType.PVP_DEFEATS : StatisticType.PK_DEFEATS, 0, 1);
		}
		else if (attacker.isMonster())
		{
			add(player, StatisticType.DEATHS_BY_MONSTERS, 0, 1);
		}
	}
	
	private static int classParam(Player player)
	{
		return PlayerClass.getOriginalAwakenId(player.getActiveClass());
	}
	
	private void onDamageDealt(Creature attacker, Creature target, double damage)
	{
		if ((attacker == null) || (target == null) || !attacker.isPlayer() || (damage < 1))
		{
			return;
		}
		
		final Player player = attacker.asPlayer();
		final int param = classParam(player);
		final long value = (long) damage;
		if (target.isMonster())
		{
			add(player, StatisticType.MAX_MONSTER_HIT, param, value);
			add(player, StatisticType.MONSTER_DAMAGE_DEALT, param, value);
		}
		else if (target.isPlayer())
		{
			add(player, StatisticType.MAX_PVP_HIT, param, value);
			add(player, StatisticType.PVP_DAMAGE_DEALT, param, value);
		}
	}
	
	private void onDamageReceived(Creature attacker, Creature target, double damage)
	{
		if ((attacker == null) || (target == null) || !target.isPlayer() || (damage < 1))
		{
			return;
		}
		
		final Player player = target.asPlayer();
		final int param = classParam(player);
		final long value = (long) damage;
		if (attacker.isMonster())
		{
			add(player, StatisticType.MONSTER_DAMAGE_RECEIVED, param, value);
		}
		else if (attacker.isPlayer())
		{
			add(player, StatisticType.PVP_DAMAGE_RECEIVED, param, value);
		}
	}
	
	private void onAttackableKill(Player attacker, Attackable target)
	{
		if ((attacker == null) || (target == null) || !target.isMonster())
		{
			return;
		}
		
		add(attacker, StatisticType.MONSTER_KILLS, 0, 1);
		add(attacker, StatisticType.MONSTER_KILL_XP, 0, (long) target.getExpReward(attacker.getLevel()));
		if (target.isRaid())
		{
			add(attacker, StatisticType.RAID_KILLS, target.getId(), 1);
		}
	}
	
	private void onPvpChanged(Player player, int delta)
	{
		add(player, StatisticType.PVP_VICTORIES, 0, delta);
		add(player.getClan(), StatisticType.CLAN_PVP_COUNT, delta);
	}
	
	private void onEnchantItem(Player player, Item item, EnchantResultType result)
	{
		if ((player == null) || (item == null) || (result == EnchantResultType.ERROR))
		{
			return;
		}
		
		final int grade = StatisticType.gradeParam(item.getTemplate().getCrystalType());
		if (item.isWeapon())
		{
			add(player, StatisticType.WEAPON_ENCHANT_ATTEMPTS, grade, 1);
			if (result == EnchantResultType.SUCCESS)
			{
				add(player, StatisticType.WEAPON_MAX_ENCHANT, grade, item.getEnchantLevel());
			}
		}
		else if (item.isArmor())
		{
			add(player, StatisticType.ARMOR_ENCHANT_ATTEMPTS, grade, 1);
			if (result == EnchantResultType.SUCCESS)
			{
				add(player, StatisticType.ARMOR_MAX_ENCHANT, grade, item.getEnchantLevel());
			}
		}
	}
	
	private void onShotUse(Player player, Item item, ShotType shotType, long count)
	{
		if ((player == null) || (item == null) || (shotType == null))
		{
			return;
		}
		
		add(player, ((shotType == ShotType.SOULSHOTS) || (shotType == ShotType.BLESSED_SOULSHOTS)) ? StatisticType.SOULSHOT_USAGE : StatisticType.SPIRITSHOT_USAGE, StatisticType.gradeParam(item.getTemplate().getCrystalType()), count);
	}
	
	private void onResurrect(Player reviver, Player player)
	{
		if ((reviver != null) && (reviver != player))
		{
			add(reviver, StatisticType.RESURRECTIONS_CAST, 0, 1);
		}
		
		add(player, StatisticType.RESURRECTIONS_RECEIVED, 0, 1);
	}
	
	/**
	 * Minute tick: play, battle and party durations, adena snapshots and current clan values.
	 */
	private void onTick()
	{
		final Set<Integer> clans = new HashSet<>();
		for (Player player : World.getPlayers())
		{
			final GameClient client = player.getClient();
			if ((client == null) || client.isDetached())
			{
				continue;
			}
			
			add(player, StatisticType.PLAY_DURATION, 0, TICK_SECONDS);
			if (player.isInCombat())
			{
				add(player, StatisticType.BATTLE_DURATION, 0, TICK_SECONDS);
			}
			
			final Party party = player.getParty();
			if (party != null)
			{
				add(player, StatisticType.PARTY_DURATION, 0, TICK_SECONDS);
				if (party.getMemberCount() >= PlayerConfig.ALT_PARTY_MAX_MEMBERS)
				{
					add(player, StatisticType.FULL_PARTY_DURATION, 0, TICK_SECONDS);
				}
			}
			
			_lastAdena.put(Integer.valueOf(player.getObjectId()), Long.valueOf(player.getAdena()));
			
			final Clan clan = player.getClan();
			if ((clan != null) && clans.add(clan.getId()))
			{
				add(clan, StatisticType.CLAN_MEMBERS, clan.getMembersCount());
				add(clan, StatisticType.CLAN_FAME, clan.getReputationScore());
				add(clan, StatisticType.CLAN_ASSET, clan.getWarehouse().getAdena());
			}
		}
	}
	
	public static WorldStatisticsManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final WorldStatisticsManager INSTANCE = new WorldStatisticsManager();
	}
}
