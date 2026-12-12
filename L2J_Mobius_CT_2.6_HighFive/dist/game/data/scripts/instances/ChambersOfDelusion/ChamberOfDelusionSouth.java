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
 * Represents the south section of the {@code ChambersOfDelusion} instance.<br>
 * This class defines the layout and specific properties for this area.
 * @author GKR
 */
public class ChamberOfDelusionSouth extends Chamber
{
	// NPCs
	private static final int ENTRANCE_GATEKEEPER = 32660;
	private static final int ROOM_GATEKEEPER_FIRST = 32674;
	private static final int ROOM_GATEKEEPER_LAST = 32678;
	private static final int AENKINEL = 25692;
	private static final int BOX = 18838;
	
	// Misc
	private static final Location[] ENTER_POINTS =
	{
		new Location(-122368, -207820, -6720),
		new Location(-122368, -206940, -6720),
		new Location(-122368, -209116, -6720),
		new Location(-121456, -207356, -6720),
		new Location(-121440, -209004, -6720), // Raid room
	};
	private static final int INSTANCEID = 129; // this is the client number
	
	/**
	 * Private constructor for the {@code ChamberOfDelusionSouth} class.<br>
	 * It initializes the instance with specific NPC IDs and entry points.<br>
	 * This constructor is used to set up the internal state of the chamber.
	 */
	private ChamberOfDelusionSouth()
	{
		super(INSTANCEID, ENTRANCE_GATEKEEPER, ROOM_GATEKEEPER_FIRST, ROOM_GATEKEEPER_LAST, AENKINEL, BOX);
		ROOM_ENTER_POINTS = ENTER_POINTS;
	}
	
	/**
	 * This is the main entry point for the {@code ChamberOfDelusionSouth} class.<br>
	 * It initializes a new instance of the chamber.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ChamberOfDelusionSouth();
	}
}
