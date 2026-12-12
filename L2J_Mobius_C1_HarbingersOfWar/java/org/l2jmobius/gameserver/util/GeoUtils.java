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
package org.l2jmobius.gameserver.util;

import org.l2jmobius.gameserver.geoengine.regions.Region;

/**
 * Utility methods for geodata debug visualization and coordinate direction calculations.
 * @author HorridoJoho, Mobius
 */
public class GeoUtils
{
	/**
	 * Computes the cardinal NSWE direction constant of movement between two points.
	 * @param lastX previous x-coordinate
	 * @param lastY previous y-coordinate
	 * @param x current x-coordinate
	 * @param y current y-coordinate
	 * @return the {@code Cell} direction constant
	 */
	public static int computeNswe(int lastX, int lastY, int x, int y)
	{
		if (x > lastX) // east
		{
			if (y > lastY)
			{
				return Region.NSWE_SOUTH_EAST;
			}
			else if (y < lastY)
			{
				return Region.NSWE_NORTH_EAST;
			}
			else
			{
				return Region.NSWE_EAST;
			}
		}
		else if (x < lastX) // west
		{
			if (y > lastY)
			{
				return Region.NSWE_SOUTH_WEST;
			}
			else if (y < lastY)
			{
				return Region.NSWE_NORTH_WEST;
			}
			else
			{
				return Region.NSWE_WEST;
			}
		}
		else // unchanged x
		{
			if (y > lastY)
			{
				return Region.NSWE_SOUTH;
			}
			else if (y < lastY)
			{
				return Region.NSWE_NORTH;
			}
			else
			{
				throw new RuntimeException();
			}
		}
	}
}
