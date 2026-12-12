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
package org.l2jmobius.tools.map;

import java.nio.file.Path;

import org.l2jmobius.gameserver.config.GeoEngineConfig;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.geoengine.regions.Region;

/**
 * Line-of-sight probe over generated .l2j regions: loads the folder of the probed file into {@code GeoEngine} and runs {@code GeoEngine.canSeeTarget}, so the answer is the one the server gives.<br>
 * It also prints the layer stacks of both end cells.
 * @author Mobius
 */
public class GeoLos
{
	/**
	 * Loads the geodata folder of a region file and checks the sight line between two world points with the server check.
	 * @param file a .l2j region file, every region file of its folder is loaded
	 * @param x the observer world X
	 * @param y the observer world Y
	 * @param z the observer world Z
	 * @param targetX the target world X
	 * @param targetY the target world Y
	 * @param targetZ the target world Z
	 */
	public static void probe(Path file, int x, int y, int z, int targetX, int targetY, int targetZ)
	{
		// The engine maps every region file of the folder, like the server does from GeoDataPath.
		GeoEngineConfig.GEODATA_PATH = file.toAbsolutePath().getParent();
		final GeoEngine engine = GeoEngine.getInstance();
		final int geoX = GeoEngine.getGeoX(x);
		final int geoY = GeoEngine.getGeoY(y);
		final int targetGeoX = GeoEngine.getGeoX(targetX);
		final int targetGeoY = GeoEngine.getGeoY(targetY);
		System.out.println("Geodata folder: " + GeoEngineConfig.GEODATA_PATH);
		System.out.println("Observer cell [" + geoX + ", " + geoY + "] asked z " + z + " layers " + layers(engine.getRegion(geoX, geoY), geoX, geoY));
		System.out.println("Target   cell [" + targetGeoX + ", " + targetGeoY + "] asked z " + targetZ + " layers " + layers(engine.getRegion(targetGeoX, targetGeoY), targetGeoX, targetGeoY));
		System.out.println();
		System.out.println("Visible: " + engine.canSeeTarget(x, y, z, targetX, targetY, targetZ));
	}
	
	/**
	 * Lists a cell's layers bottom-up by climbing getNextHigherZ, which stops repeating itself once the top layer is reached.
	 * @param region the region holding the cell
	 * @param geoX the geo X coordinate
	 * @param geoY the geo Y coordinate
	 * @return the layer heights with their NSWE bits as a {@code String}
	 */
	private static String layers(Region region, int geoX, int geoY)
	{
		final StringBuilder sb = new StringBuilder("{");
		int probeZ = -32000;
		for (int i = 0; i < 64; i++)
		{
			// Probe one unit up: getNextHigherZ returns worldZ itself on an exact layer hit, which would stop the climb on the first layer.
			// Layer heights are multiples of 8, so a reply of exactly probeZ + 1 is the "nothing higher" answer and ends the climb.
			final int higher = region.getNextHigherZ(geoX, geoY, probeZ + 1);
			if (higher <= (probeZ + 1))
			{
				break;
			}
			
			sb.append(i > 0 ? ", " : "").append(higher).append(" ").append(nsweText(nsweOf(region, geoX, geoY, higher)));
			probeZ = higher;
		}
		
		return sb.append("}").toString();
	}
	
	/**
	 * Reads back a layer's open directions one bit at a time, the only NSWE view the region exposes.
	 * @param region the region holding the cell
	 * @param geoX the geo X coordinate
	 * @param geoY the geo Y coordinate
	 * @param worldZ the world Z coordinate
	 * @return the open direction bits as an {@code int}
	 */
	private static int nsweOf(Region region, int geoX, int geoY, int worldZ)
	{
		int nswe = 0;
		for (int bit = Region.NSWE_EAST; bit <= Region.NSWE_NORTH; bit <<= 1)
		{
			if (region.checkNearestNswe(geoX, geoY, worldZ, bit))
			{
				nswe |= bit;
			}
		}
		
		return nswe;
	}
	
	private static String nsweText(int nswe)
	{
		return ((nswe & Region.NSWE_NORTH) != 0 ? "N" : "-") + ((nswe & Region.NSWE_SOUTH) != 0 ? "S" : "-") + ((nswe & Region.NSWE_WEST) != 0 ? "W" : "-") + ((nswe & Region.NSWE_EAST) != 0 ? "E" : "-");
	}
}
