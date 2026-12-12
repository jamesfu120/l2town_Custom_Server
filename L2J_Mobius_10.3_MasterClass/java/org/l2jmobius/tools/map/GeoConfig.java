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

/**
 * Constants shared by the map tools.
 * @author Mobius
 */
public class GeoConfig
{
	public static final double GEODATA_Z_OFFSET = 28.3;
	public static final int CELLS = 2048; // cells per region axis (16 game units each)
	
	public static final int MAX_LAYERS = 16; // The Giran clan hall stacks 5 real floors and the Orc King Hall mountain shell stacks 8 surfaces above its entrance corridor.
	public static final double STEEP_NZ = 0.707; // Collisionless architecture keeps only faces steeper than 45 degrees as walls.
	public static final double WALL_NZ = 0.5; // Faces steeper than 60 degrees inside a door box are door panels and stay out of the collision.
}
