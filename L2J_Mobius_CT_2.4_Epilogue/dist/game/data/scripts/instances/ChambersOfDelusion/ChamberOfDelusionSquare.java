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
 * Represents the square area within the Chambers of Delusion instance.<br>
 * This class defines the layout and properties for this specific zone.
 * @author GKR
 */
public class ChamberOfDelusionSquare extends Chamber
{
	// NPCs
	private static final int ENTRANCE_GATEKEEPER = 32662;
	private static final int ROOM_GATEKEEPER_FIRST = 32684;
	private static final int ROOM_GATEKEEPER_LAST = 32692;
	private static final int AENKINEL = 25694;
	private static final int BOX = 18820;
	
	// Misc
	private static final Location[] ENTER_POINTS =
	{
		new Location(-122368, -153388, -6688),
		new Location(-122368, -152524, -6688),
		new Location(-120480, -155116, -6688),
		new Location(-120480, -154236, -6688),
		new Location(-121440, -151212, -6688),
		new Location(-120464, -152908, -6688),
		new Location(-122368, -154700, -6688),
		new Location(-121440, -152908, -6688),
		new Location(-121440, -154572, -6688), // Raid room
	};
	private static final int INSTANCEID = 131;
	
	/**
	 * This is the private constructor for {@code ChamberOfDelusionSquare}.<br>
	 * It initializes the instance with required IDs and entry points.<br>
	 * It calls the superclass constructor to set up the environment.
	 */
	private ChamberOfDelusionSquare()
	{
		super(INSTANCEID, ENTRANCE_GATEKEEPER, ROOM_GATEKEEPER_FIRST, ROOM_GATEKEEPER_LAST, AENKINEL, BOX);
		ROOM_ENTER_POINTS = ENTER_POINTS;
	}
	
	/**
	 * This is the entry point for the {@code ChamberOfDelusionSquare} class.<br>
	 * It initializes a new instance of the chamber.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ChamberOfDelusionSquare();
	}
}
