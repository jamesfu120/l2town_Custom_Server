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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.StatueData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.appearance.PlayerAppearance;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.instance.Statue;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.WorldStatisticsManager.Ranking;
import org.l2jmobius.gameserver.mechanics.statistics.RankEntry;
import org.l2jmobius.gameserver.mechanics.statistics.StatueAppearance;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;

/**
 * Spawns the museum statues of the top ranked players and refreshes them every hour.
 * @author Mobius
 */
public class MuseumStatueManager
{
	private static final Logger LOGGER = Logger.getLogger(MuseumStatueManager.class.getName());
	
	private static final long FIRST_REFRESH = 60 * 1000;
	private static final long REFRESH_INTERVAL = 60 * 60 * 1000;
	private static final int SOCIAL_NO = 5;
	
	// The pedestal base is in the data, the top is looked up in geodata above it.
	private static final int GEO_PROBE_HEIGHT = 200;
	
	// Client statue item slots: neck, head, right hand, left hand, gloves, chest, legs, feet, both hands, hair, hair2.
	private static final int[] STATUE_SLOTS =
	{
		Inventory.PAPERDOLL_NECK,
		Inventory.PAPERDOLL_HEAD,
		Inventory.PAPERDOLL_RHAND,
		Inventory.PAPERDOLL_LHAND,
		Inventory.PAPERDOLL_GLOVES,
		Inventory.PAPERDOLL_CHEST,
		Inventory.PAPERDOLL_LEGS,
		Inventory.PAPERDOLL_FEET,
		Inventory.PAPERDOLL_RHAND,
		Inventory.PAPERDOLL_HAIR,
		Inventory.PAPERDOLL_HAIR2
	};
	
	// Frozen animation frame from the official statue data: [victory or no][race][male or female][fighter or mage].
	// @formatter:off
	private static final int[][][][] FRAMES =
	{
		{ // Victory.
			{{32, 19}, {22, 19}}, // Human.
			{{20, 20}, {25, 25}}, // Elf.
			{{0, 0}, {22, 22}}, // Dark elf.
			{{19, 22}, {20, 14}}, // Orc.
			{{30, 30}, {22, 22}}, // Dwarf.
			{{10, 10}, {10, 10}} // Kamael.
		},
		{ // No.
			{{16, 4}, {19, 6}}, // Human.
			{{8, 8}, {28, 28}}, // Elf.
			{{9, 9}, {13, 13}}, // Dark elf.
			{{14, 11}, {18, 13}}, // Orc.
			{{39, 39}, {10, 10}}, // Dwarf.
			{{10, 10}, {10, 10}} // Kamael.
		}
	};
	// @formatter:on
	
	private static final String LOAD_CHARACTER = "SELECT char_name, classid, race, sex, face, hairStyle, hairColor FROM characters WHERE charId=?";
	private static final String LOAD_ITEMS = "SELECT loc_data, item_id FROM items WHERE owner_id=? AND loc=?";
	private static final String PAPERDOLL_LOCATION = "PAPERDOLL";
	
	// Spawned statues by pedestal id.
	private final Map<Integer, Statue> _statues = new ConcurrentHashMap<>();
	
	protected MuseumStatueManager()
	{
		ThreadPool.scheduleAtFixedRate(this::refresh, FIRST_REFRESH, REFRESH_INTERVAL);
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + StatueData.getInstance().getStatues().size() + " pedestals.");
	}
	
	/**
	 * Puts the current top ranked player on every pedestal, replacing statues whose player changed.
	 */
	public synchronized void refresh()
	{
		for (StatueHolder holder : StatueData.getInstance().getStatues())
		{
			final int holderId = holder.getId();
			final RankEntry top = topEntry(holder);
			if (top == null)
			{
				remove(holderId);
				continue;
			}
			
			final int topId = top.getId();
			final Statue current = _statues.get(holderId);
			if (holder.getType().isClan())
			{
				if ((current == null) || (current.getClanId() != topId))
				{
					spawnClan(holder, topId, top.getName());
				}
				
				continue;
			}
			
			final StatueAppearance currentAppearance = current != null ? current.getAppearance() : null;
			if ((currentAppearance != null) && (currentAppearance.getCharId() == topId))
			{
				continue;
			}
			
			final StatueAppearance appearance = loadAppearance(topId);
			if (appearance != null)
			{
				spawn(holder, appearance);
			}
		}
	}
	
	public synchronized void clear()
	{
		for (Statue statue : _statues.values())
		{
			statue.decayMe();
		}
		
		_statues.clear();
	}
	
	public synchronized void remove(int holderId)
	{
		final Statue statue = _statues.remove(holderId);
		if (statue != null)
		{
			statue.decayMe();
		}
	}
	
	/**
	 * Spawns a statue on a pedestal, replacing any statue already there.
	 * @param holder The pedestal.
	 * @param appearance The look of the honored player.
	 * @return The spawned {@code Statue}.
	 */
	public synchronized Statue spawn(StatueHolder holder, StatueAppearance appearance)
	{
		final int holderId = holder.getId();
		remove(holderId);
		
		final int x = holder.getX();
		final int y = holder.getY();
		final Statue statue = new Statue(holder, appearance, frame(holder.getSocialAction(), appearance));
		statue.setHeading(holder.getHeading());
		statue.spawnMe(x, y, GeoEngine.getInstance().getHeight(x, y, holder.getZ() + GEO_PROBE_HEIGHT));
		_statues.put(holderId, statue);
		return statue;
	}
	
	/**
	 * Spawns a clan statue on a pedestal, replacing any statue already there.
	 * @param holder The pedestal.
	 * @param clanId The honored clan id.
	 * @param clanName The honored clan name.
	 * @return The spawned {@code Statue}.
	 */
	public synchronized Statue spawnClan(StatueHolder holder, int clanId, String clanName)
	{
		final int holderId = holder.getId();
		remove(holderId);
		
		final int x = holder.getX();
		final int y = holder.getY();
		final Statue statue = new Statue(holder, clanId, clanName);
		statue.setHeading(holder.getHeading());
		statue.spawnMe(x, y, GeoEngine.getInstance().getHeight(x, y, holder.getZ() + GEO_PROBE_HEIGHT));
		_statues.put(holderId, statue);
		return statue;
	}
	
	private static RankEntry topEntry(StatueHolder holder)
	{
		final Ranking ranking = WorldStatisticsManager.getInstance().getRanking(holder.getType(), holder.getParam());
		final List<RankEntry> month = ranking.getMonth();
		if (!month.isEmpty())
		{
			return month.get(0);
		}
		
		final List<RankEntry> total = ranking.getTotal();
		if (!total.isEmpty())
		{
			return total.get(0);
		}
		
		return null;
	}
	
	/**
	 * Reads the look of a possibly offline character from the database.
	 * @param charId The character id.
	 * @return The {@code StatueAppearance}, or {@code null} when the character does not exist.
	 */
	public StatueAppearance loadAppearance(int charId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement character = con.prepareStatement(LOAD_CHARACTER);
			PreparedStatement items = con.prepareStatement(LOAD_ITEMS))
		{
			character.setInt(1, charId);
			try (ResultSet rs = character.executeQuery())
			{
				if (!rs.next())
				{
					return null;
				}
				
				final int[] paperdoll = new int[Inventory.PAPERDOLL_TOTALSLOTS];
				items.setInt(1, charId);
				items.setString(2, PAPERDOLL_LOCATION);
				try (ResultSet itemRows = items.executeQuery())
				{
					while (itemRows.next())
					{
						final int slot = itemRows.getInt("loc_data");
						if ((slot >= 0) && (slot < paperdoll.length))
						{
							paperdoll[slot] = itemRows.getInt("item_id");
						}
					}
				}
				
				final int[] statueItems = new int[STATUE_SLOTS.length];
				for (int i = 0; i < STATUE_SLOTS.length; i++)
				{
					statueItems[i] = paperdoll[STATUE_SLOTS[i]];
				}
				
				return new StatueAppearance(charId, rs.getString("char_name"), baseClassId(rs.getInt("classid")), rs.getInt("race"), rs.getInt("sex"), rs.getInt("hairStyle"), rs.getInt("hairColor"), rs.getInt("face"), statueItems);
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load appearance of " + charId + ".", e);
		}
		
		return null;
	}
	
	/**
	 * Builds the look of an online player, used by the admin test command.
	 * @param player The {@code Player}.
	 * @return The {@code StatueAppearance}.
	 */
	public static StatueAppearance appearanceOf(Player player)
	{
		final Inventory inventory = player.getInventory();
		final int[] statueItems = new int[STATUE_SLOTS.length];
		for (int i = 0; i < STATUE_SLOTS.length; i++)
		{
			statueItems[i] = inventory.getPaperdollItemId(STATUE_SLOTS[i]);
		}
		
		final PlayerAppearance appearance = player.getAppearance();
		return new StatueAppearance(player.getObjectId(), player.getName(), baseClassId(player.getActiveClass()), player.getRace().ordinal(), appearance.isFemale() ? 1 : 0, appearance.getHairStyle(), appearance.getHairColor(), appearance.getFace(), statueItems);
	}
	
	private static int baseClassId(int classId)
	{
		final PlayerClass playerClass = PlayerClass.getPlayerClass(classId);
		if (playerClass == null)
		{
			return classId;
		}
		
		final PlayerClass root = playerClass.getRootClass();
		return root != null ? root.getId() : classId;
	}
	
	private static int frame(int socialAction, StatueAppearance appearance)
	{
		final int[][][] frames = FRAMES[socialAction == SOCIAL_NO ? 1 : 0];
		final int race = appearance.getRace();
		if ((race < 0) || (race >= frames.length))
		{
			return 0;
		}
		
		final PlayerClass playerClass = PlayerClass.getPlayerClass(appearance.getClassId());
		return frames[race][appearance.getSex() == 1 ? 1 : 0][(playerClass != null) && playerClass.isMage() ? 1 : 0];
	}
	
	public static MuseumStatueManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final MuseumStatueManager INSTANCE = new MuseumStatueManager();
	}
}
