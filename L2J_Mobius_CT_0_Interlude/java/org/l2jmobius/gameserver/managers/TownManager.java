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

import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.TownZone;
import org.l2jmobius.gameserver.mechanics.siege.Castle;

/**
 * Manages the lifecycle and data of all town zones within the game world.<br>
 * This class handles the registration and retrieval of {@code TownZone} instances.
 */
public class TownManager
{
	/**
	 * Retrieves the castle ID associated with a specific town.<br>
	 * This method maps a {@code townId} to its corresponding castle number.<br>
	 * It returns {@code 0} if no castle is found for the given ID.
	 * @param townId The unique identifier of the town.
	 * @return The integer ID of the castle or 0 if none exists.
	 */
	public static int getTownCastle(int townId)
	{
		switch (townId)
		{
			case 912:
			{
				return 1;
			}
			case 916:
			{
				return 2;
			}
			case 918:
			{
				return 3;
			}
			case 922:
			{
				return 4;
			}
			case 924:
			{
				return 5;
			}
			case 926:
			{
				return 6;
			}
			case 1538:
			{
				return 7;
			}
			case 1537:
			{
				return 8;
			}
			case 1714:
			{
				return 9;
			}
			default:
			{
				return 0;
			}
		}
	}
	
	/**
	 * Checks if a town contains a castle that is currently under siege.<br>
	 * This method retrieves the castle associated with the given {@code townId}.<br>
	 * It returns {@code true} only if the castle exists and a siege is active.
	 * @param townId The unique identifier of the town to check.
	 * @return {@code true} if the town's castle is in a siege, otherwise {@code false}.
	 */
	public static boolean townHasCastleInSiege(int townId)
	{
		final int castleIndex = getTownCastle(townId);
		if (castleIndex > 0)
		{
			final Castle castle = CastleManager.getInstance().getCastles().get(CastleManager.getInstance().getCastleIndex(castleIndex));
			if (castle != null)
			{
				return castle.getSiege().isInProgress();
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if a castle is currently in siege at the given coordinates.<br>
	 * This method identifies the map region and verifies its siege status.
	 * @param x The x-coordinate of the location.
	 * @param y The y-coordinate of the location.
	 * @return {@code true} if a castle in that area is under siege, otherwise {@code false}.
	 */
	public static boolean townHasCastleInSiege(int x, int y)
	{
		return townHasCastleInSiege(MapRegionData.getInstance().getMapRegionLocId(x, y));
	}
	
	/**
	 * Retrieves a {@code TownZone} based on its unique identifier.<br>
	 * This method searches through all active zones to find a match.<br>
	 * It returns {@code null} if no town is found with the given ID.
	 * @param townId The unique ID of the town to retrieve.
	 * @return The corresponding {@code TownZone} object or {@code null}.
	 */
	public static TownZone getTown(int townId)
	{
		for (TownZone temp : ZoneManager.getInstance().getAllZones(TownZone.class))
		{
			if (temp.getTownId() == townId)
			{
				return temp;
			}
		}
		
		return null;
	}
	
	/**
	 * Finds the {@code TownZone} at a specific location.<br>
	 * It checks all zones at the given coordinates.<br>
	 * Returns {@code null} if no town is found.
	 * @param x The x-coordinate of the location.
	 * @param y The y-coordinate of the location.
	 * @param z The z-coordinate of the location.
	 * @return The {@code TownZone} at the coordinates, or {@code null}.
	 */
	public static TownZone getTown(int x, int y, int z)
	{
		for (ZoneType temp : ZoneManager.getInstance().getZones(x, y, z))
		{
			if (temp instanceof TownZone)
			{
				return (TownZone) temp;
			}
		}
		
		return null;
	}
}
