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
package instances.ChambersOfDelusion;

import org.l2jmobius.gameserver.entity.Location;

/**
 * Represents the northern section of the {@code ChambersOfDelusion} instance.<br>
 * This class defines the layout and specific properties for this area.
 * @author GKR
 */
public class ChamberOfDelusionNorth extends Chamber
{
	// NPCs
	private static final int ENTRANCE_GATEKEEPER = 32661;
	private static final int ROOM_GATEKEEPER_FIRST = 32679;
	private static final int ROOM_GATEKEEPER_LAST = 32683;
	private static final int AENKINEL = 25693;
	private static final int BOX = 18838;
	
	// Misc
	private static final Location[] ENTER_POINTS =
	{
		new Location(-108976, -207772, -6720),
		new Location(-108976, -206972, -6720),
		new Location(-108960, -209164, -6720),
		new Location(-108048, -207340, -6720),
		new Location(-108048, -209020, -6720), // Raid room
	};
	private static final int INSTANCEID = 130; // this is the client number
	
	/**
	 * Initializes the {@code ChamberOfDelusionNorth} instance.<br>
	 * Sets up the required NPCs and entry points for this specific area.
	 */
	private ChamberOfDelusionNorth()
	{
		super(INSTANCEID, ENTRANCE_GATEKEEPER, ROOM_GATEKEEPER_FIRST, ROOM_GATEKEEPER_LAST, AENKINEL, BOX);
		ROOM_ENTER_POINTS = ENTER_POINTS;
	}
	
	/**
	 * This method serves as the entry point for the application.<br>
	 * It initializes a new instance of {@code ChamberOfDelusionNorth}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ChamberOfDelusionNorth();
	}
}
