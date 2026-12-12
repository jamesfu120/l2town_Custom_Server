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

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/**
 * A scout box the size of the LineageWarrior.FFighter collision cylinder is swept against the region's collision triangles and terrain. Every cell seeds the scout on the first surface under Z 15000; from every node the scout walks to the four neighbor cell centers, first with a 10 unit step (the side opens), then with a 20 unit step (the floor is kept, the side stays closed). Landings under -16200 are dropped.<br>
 * Closed underground areas (instances, boss lairs) have no way in from the surface: player starts, ambient sounds and zone infos the level designers placed inside them seed their own floods.
 * @author Mobius
 */
public class WorldBuilder
{
	private static final double DEFAULT_SCOUT_RADIUS = 8;
	private static final double DEFAULT_SCOUT_HEIGHT = 23.5;
	private static final double SKIN = 2; // Moves stop this short of a contact.
	private static final double TOP = 15000; // Seed drops start here.
	private static final double BOTTOM = -16200; // Landings under it fell out of the world.
	private static final double ACTOR_DROP = 2048; // How far under a seed actor the scout looks for its floor.
	private static final double STAIR_STEP = 16; // Stair mesh faces up to this tall are climbed with a step this high.
	private static final String[] SEED_ACTORS =
	{
		"PlayerStart",
		"AmbientSoundObject",
		"ZoneInfo"
	};
	private static final int FLOOD_BATCH = 1 << 18; // Nodes walked in parallel before their landings are applied in order.
	private static final int SLICE = 32; // Batch entries one worker takes at a time: small, because late flood waves are short.
	private static final int TILE = 64;
	private static final int TILES = (32768 / TILE) + 2; // One spare tile on each side for triangles reaching past the region.
	private static final int[][] DIRS =
	{
		// @formatter:off
		{ 1, 0, 1 },
		{ -1, 0, 2 },
		{ 0, 1, 4 },
		{ 0, -1, 8 }
		// @formatter:on
	}; // E W S N.
	
	private final double _scoutRadius;
	private final double _scoutHeight;
	private final double _tileOriginX;
	private final double _tileOriginY;
	private final BooleanSupplier _stopRequested;
	private final List<float[]> _seedActors; // Locations of the actors that seed closed areas.
	
	// Triangles, 18 values each: three vertices, the unit normal, the bounding box (min xyz, max xyz).
	private double[] _triangles = new double[18 * 1024];
	private int _triangleCount;
	private final BitSet _stairTriangles;
	private final BitSet _floorTriangles;
	private final int[][] _index;
	private int[] _stamp = new int[0];
	private int _stampId;
	
	// Scout state.
	private double _px;
	private double _py;
	private double _pz;
	private double _hitTime;
	private double _hitNz;
	private boolean _hitStair;
	private boolean _hitFloor;
	private double _contactNz;
	
	// Nodes: one per reached floor, chained per cell.
	private final int[] _cellHead;
	private double[] _nodeX;
	private double[] _nodeY;
	private double[] _nodeZ;
	private int[] _nodeNext;
	private int[] _nodeCell;
	private byte[] _nodeNswe;
	private int _nodeCount;
	
	// Worker scouts: one per thread, sharing the triangles with its own position and stamps.
	private WorldBuilder[] _workers;
	private ExecutorService _executor;
	
	/**
	 * Work on one slice of a batch, done by the scout that owns the slice.
	 */
	private interface SliceTask
	{
		void run(WorldBuilder scout, int from, int to);
	}
	
	/**
	 * Builds a geodata grid without a cancellation signal.
	 * @param clientRoot the client root directory
	 * @param map the map basename
	 * @return the generated geodata grid
	 * @throws IOException when client data cannot be read
	 */
	public static GeoGrid buildGrid(Path clientRoot, String map) throws IOException
	{
		return buildGrid(clientRoot, map, () -> false);
	}
	
	/**
	 * Builds a geodata grid while periodically checking a cooperative cancellation signal.
	 * @param clientRoot the client root directory
	 * @param map the map basename
	 * @param stopRequested cancellation signal
	 * @return the generated geodata grid
	 * @throws IOException when client data cannot be read
	 */
	public static GeoGrid buildGrid(Path clientRoot, String map, BooleanSupplier stopRequested) throws IOException
	{
		return new WorldBuilder(clientRoot, map, stopRequested).build();
	}
	
	/**
	 * Loads the scout size, the region's collision triangles, its terrain as triangles and the seed actors.
	 * @param clientRoot the client root directory
	 * @param map the map basename
	 * @param stopRequested cancellation signal
	 * @throws IOException when client data cannot be read
	 */
	private WorldBuilder(Path clientRoot, String map, BooleanSupplier stopRequested) throws IOException
	{
		_stopRequested = stopRequested;
		_stairTriangles = new BitSet();
		_floorTriangles = new BitSet();
		_index = new int[TILES * TILES][];
		_cellHead = new int[GeoConfig.CELLS * GeoConfig.CELLS];
		_nodeX = new double[1 << 20];
		_nodeY = new double[1 << 20];
		_nodeZ = new double[1 << 20];
		_nodeNext = new int[1 << 20];
		_nodeCell = new int[1 << 20];
		_nodeNswe = new byte[1 << 20];
		final String[] xy = map.split("_");
		_tileOriginX = (Integer.parseInt(xy[0]) - 20) * 32768;
		_tileOriginY = (Integer.parseInt(xy[1]) - 18) * 32768;
		final double[] scout = readScoutSize(clientRoot);
		_scoutRadius = scout[0];
		_scoutHeight = scout[1];
		
		System.out.println("Collecting triangles...");
		for (double[] t : GeometryCollector.collectTriangles(clientRoot, map, stopRequested))
		{
			addTriangle(t[0], t[1], t[2], t[3], t[4], t[5], t[6], t[7], t[8], (t.length > 9) && ((((int) t[9]) & 1) != 0), (t.length > 9) && ((((int) t[9]) & 2) != 0));
		}
		
		final int meshTriangles = _triangleCount;
		Terrain terrain = null;
		try
		{
			terrain = Terrain.load(clientRoot, map, false);
		}
		catch (IOException e)
		{
			// Some blank ocean tiles ship without a heightmap texture: build from BSP/meshes only.
			System.out.println("No terrain for " + map + " (" + e.getMessage() + ") - using geometry only.");
		}
		
		if (terrain != null)
		{
			// Quad (i, j) spans texels i to i + 1, the last row included: past the last texel heightAt holds the edge line, so the region is covered to its border.
			for (int i = 0; i < terrain.uSize; i++)
			{
				checkCancelled();
				for (int j = 0; j < terrain.vSize; j++)
				{
					if (!terrain.isQuadVisible(i, j))
					{
						continue;
					}
					
					final double x0 = terrain.texelToWorldX(i);
					final double x1 = x0 + 128;
					final double y0 = terrain.texelToWorldY(j);
					final double y1 = y0 + 128;
					final double z00 = terrain.heightAt(x0, y0) - GeoConfig.GEODATA_Z_OFFSET;
					final double z10 = terrain.heightAt(x1 - 0.001, y0) - GeoConfig.GEODATA_Z_OFFSET;
					final double z01 = terrain.heightAt(x0, y1 - 0.001) - GeoConfig.GEODATA_Z_OFFSET;
					final double z11 = terrain.heightAt(x1 - 0.001, y1 - 0.001) - GeoConfig.GEODATA_Z_OFFSET;
					if ((terrain.edgeTurn != null) && terrain.edgeTurn.get((j * terrain.uSize) + i))
					{
						addTriangle(x0, y0, z00, x1, y0, z10, x0, y1, z01, false, false);
						addTriangle(x1, y0, z10, x1, y1, z11, x0, y1, z01, false, false);
					}
					else
					{
						addTriangle(x0, y0, z00, x1, y0, z10, x1, y1, z11, false, false);
						addTriangle(x0, y0, z00, x1, y1, z11, x0, y1, z01, false, false);
					}
				}
			}
		}
		
		buildIndex();
		System.out.println("World builder: " + meshTriangles + " mesh and " + (_triangleCount - meshTriangles) + " terrain triangles, scout " + _scoutRadius + " x " + _scoutHeight);
		_seedActors = readSeedActors(new UnrealPackage(UnrealCrypt.decrypt(clientRoot.resolve("maps").resolve(map + ".unr"))));
	}
	
	/**
	 * Creates a worker scout: it shares the builder's triangles and index, and owns its position and stamps. It never touches the nodes.
	 * @param shared the builder whose geometry the scout walks
	 */
	private WorldBuilder(WorldBuilder shared)
	{
		_stopRequested = shared._stopRequested;
		_tileOriginX = shared._tileOriginX;
		_tileOriginY = shared._tileOriginY;
		_scoutRadius = shared._scoutRadius;
		_scoutHeight = shared._scoutHeight;
		_seedActors = null;
		_triangles = shared._triangles;
		_triangleCount = shared._triangleCount;
		_stairTriangles = shared._stairTriangles;
		_floorTriangles = shared._floorTriangles;
		_index = shared._index;
		_stamp = new int[shared._triangleCount];
		_cellHead = null;
	}
	
	/**
	 * Reads the scout size from the client's LineageWarrior.FFighter defaults.
	 * @param clientRoot the client root directory
	 * @return {collision radius, collision half-height}
	 */
	private static double[] readScoutSize(Path clientRoot)
	{
		final double[] result =
		{
			DEFAULT_SCOUT_RADIUS,
			DEFAULT_SCOUT_HEIGHT
		};
		final Path file = clientRoot.resolve("system").resolve("LineageWarrior.u");
		if (!Files.exists(file))
		{
			return result;
		}
		
		try
		{
			final UnrealPackage p = new UnrealPackage(UnrealCrypt.decrypt(file));
			for (Export ex : p.exports)
			{
				if (!p.names[ex.nameIdx].equals("FFighter"))
				{
					continue;
				}
				
				// Default properties are tagged: the compact name index, a float tag (type 4, size 4 = 0x24), then the value.
				final ByteBuffer b = p.buf.duplicate().order(ByteOrder.LITTLE_ENDIAN);
				for (int pos = ex.offset; pos < ((ex.offset + ex.size) - 6); pos++)
				{
					b.position(pos);
					final int name = UnrealPackage.readIndex(b);
					if ((name < 0) || (name >= p.names.length) || ((b.get() & 0xFF) != 0x24))
					{
						continue;
					}
					
					if (p.names[name].equals("CollisionRadius"))
					{
						result[0] = b.getFloat();
					}
					else if (p.names[name].equals("CollisionHeight"))
					{
						result[1] = b.getFloat();
					}
				}
			}
		}
		catch (IOException | RuntimeException e)
		{
			System.out.println("Scout size not read from " + file + " (" + e.getMessage() + "), using " + DEFAULT_SCOUT_RADIUS + " x " + DEFAULT_SCOUT_HEIGHT + ".");
		}
		
		return result;
	}
	
	/**
	 * @param unr the map package
	 * @return the locations of the actors that seed closed areas
	 */
	private static List<float[]> readSeedActors(UnrealPackage unr)
	{
		final List<String> classes = Arrays.asList(SEED_ACTORS);
		final List<float[]> result = new ArrayList<>();
		for (Export ex : unr.exports)
		{
			if (!classes.contains(unr.objName(ex.classRef)))
			{
				continue;
			}
			
			final Map<String, Object> props;
			try
			{
				props = UnrealPackage.readProps(unr, ex);
			}
			catch (RuntimeException e)
			{
				continue;
			}
			
			final Object location = props.get("Location");
			if (location instanceof float[])
			{
				result.add((float[]) location);
			}
		}
		
		return result;
	}
	
	/**
	 * Stores one triangle with its unit normal and bounding box; degenerate triangles are skipped.
	 * @param ax the first vertex X
	 * @param ay the first vertex Y
	 * @param az the first vertex Z
	 * @param bx the second vertex X
	 * @param by the second vertex Y
	 * @param bz the second vertex Z
	 * @param cx the third vertex X
	 * @param cy the third vertex Y
	 * @param cz the third vertex Z
	 * @param stair true when the triangle belongs to a stair mesh
	 * @param floor true when the triangle belongs to a floor mesh
	 */
	private void addTriangle(double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, boolean stair, boolean floor)
	{
		final double ex = bx - ax;
		final double ey = by - ay;
		final double ez = bz - az;
		final double fx = cx - ax;
		final double fy = cy - ay;
		final double fz = cz - az;
		final double nx = (ey * fz) - (ez * fy);
		final double ny = (ez * fx) - (ex * fz);
		final double nz = (ex * fy) - (ey * fx);
		final double length = Math.sqrt((nx * nx) + (ny * ny) + (nz * nz));
		if (length < 1e-6)
		{
			return;
		}
		
		if (((_triangleCount + 1) * 18) > _triangles.length)
		{
			_triangles = Arrays.copyOf(_triangles, _triangles.length * 2);
		}
		
		final int o = _triangleCount * 18;
		_triangles[o] = ax;
		_triangles[o + 1] = ay;
		_triangles[o + 2] = az;
		_triangles[o + 3] = bx;
		_triangles[o + 4] = by;
		_triangles[o + 5] = bz;
		_triangles[o + 6] = cx;
		_triangles[o + 7] = cy;
		_triangles[o + 8] = cz;
		_triangles[o + 9] = nx / length;
		_triangles[o + 10] = ny / length;
		_triangles[o + 11] = nz / length;
		_triangles[o + 12] = Math.min(ax, Math.min(bx, cx));
		_triangles[o + 13] = Math.min(ay, Math.min(by, cy));
		_triangles[o + 14] = Math.min(az, Math.min(bz, cz));
		_triangles[o + 15] = Math.max(ax, Math.max(bx, cx));
		_triangles[o + 16] = Math.max(ay, Math.max(by, cy));
		_triangles[o + 17] = Math.max(az, Math.max(bz, cz));
		_stairTriangles.set(_triangleCount, stair && ((_triangles[o + 17] - _triangles[o + 14]) <= STAIR_STEP)); // A taller face of a stair mesh is a wall, like the Gludio castle stair rim.
		_floorTriangles.set(_triangleCount, floor);
		_triangleCount++;
	}
	
	/**
	 * @param v the world coordinate
	 * @param origin the region origin on the same axis
	 * @return the index tile holding the coordinate, shifted by the spare tile on the low side
	 */
	private static int tile(double v, double origin)
	{
		return (int) Math.floor((v - origin) / TILE) + 1;
	}
	
	/**
	 * Lists every triangle in each index tile its bounding box touches: one pass counts, the second fills.
	 */
	private void buildIndex()
	{
		final int[] counts = new int[TILES * TILES];
		for (int pass = 0; pass < 2; pass++)
		{
			for (int t = 0; t < _triangleCount; t++)
			{
				final int o = t * 18;
				final int tx0 = Math.max(0, tile(_triangles[o + 12], _tileOriginX));
				final int tx1 = Math.min(TILES - 1, tile(_triangles[o + 15], _tileOriginX));
				final int ty0 = Math.max(0, tile(_triangles[o + 13], _tileOriginY));
				final int ty1 = Math.min(TILES - 1, tile(_triangles[o + 16], _tileOriginY));
				for (int tx = tx0; tx <= tx1; tx++)
				{
					for (int ty = ty0; ty <= ty1; ty++)
					{
						final int k = (tx * TILES) + ty;
						if (pass == 0)
						{
							counts[k]++;
						}
						else
						{
							_index[k][--counts[k]] = t;
						}
					}
				}
			}
			
			if (pass == 0)
			{
				for (int k = 0; k < counts.length; k++)
				{
					if (counts[k] > 0)
					{
						_index[k] = new int[counts[k]];
					}
				}
			}
		}
		
		_stamp = new int[_triangleCount];
	}
	
	/**
	 * Sweeps the scout box from its position by (dx, dy, dz).
	 * @param dx the X move
	 * @param dy the Y move
	 * @param dz the Z move
	 * @return the earliest contact fraction in [0, 1), or 1 when the path is free; sets {@code _hitNz} and {@code _hitStair}
	 */
	private double sweep(double dx, double dy, double dz)
	{
		final double minX = Math.min(_px, _px + dx) - _scoutRadius;
		final double maxX = Math.max(_px, _px + dx) + _scoutRadius;
		final double minY = Math.min(_py, _py + dy) - _scoutRadius;
		final double maxY = Math.max(_py, _py + dy) + _scoutRadius;
		final double minZ = Math.min(_pz, _pz + dz) - _scoutHeight;
		final double maxZ = Math.max(_pz, _pz + dz) + _scoutHeight;
		final int tx0 = Math.max(0, tile(minX, _tileOriginX));
		final int tx1 = Math.min(TILES - 1, tile(maxX, _tileOriginX));
		final int ty0 = Math.max(0, tile(minY, _tileOriginY));
		final int ty1 = Math.min(TILES - 1, tile(maxY, _tileOriginY));
		_stampId++;
		double best = 1;
		double bestNz = 0;
		boolean bestStair = false;
		boolean bestFloor = false;
		for (int tx = tx0; tx <= tx1; tx++)
		{
			for (int ty = ty0; ty <= ty1; ty++)
			{
				final int[] ids = _index[(tx * TILES) + ty];
				if (ids == null)
				{
					continue;
				}
				
				for (int t : ids)
				{
					if (_stamp[t] == _stampId)
					{
						continue;
					}
					
					_stamp[t] = _stampId;
					final int o = t * 18;
					if ((_triangles[o + 15] <= minX) || (_triangles[o + 12] >= maxX) || (_triangles[o + 16] <= minY) || (_triangles[o + 13] >= maxY) || (_triangles[o + 17] <= minZ) || (_triangles[o + 14] >= maxZ))
					{
						continue;
					}
					
					final double time = contact(o, dx, dy, dz);
					if (time < best)
					{
						best = time;
						bestNz = _contactNz;
						bestStair = _stairTriangles.get(t);
						bestFloor = _floorTriangles.get(t);
					}
					else if ((time == best) && (time < 1) && !_stairTriangles.get(t))
					{
						bestStair = false; // A wall touched at the same time as a stair face stops the stair climb.
					}
				}
			}
		}
		
		_hitNz = bestNz;
		_hitStair = bestStair;
		_hitFloor = bestFloor;
		return best;
	}
	
	/**
	 * Separating axis test of the moving box against one triangle: the box axes, the face normal and the nine box axis by edge crosses.
	 * @param o the triangle's offset in {@code _triangles}
	 * @param dx the X move
	 * @param dy the Y move
	 * @param dz the Z move
	 * @return the first overlap fraction in [0, 1), or 1 when they never overlap on the way; sets {@code _contactNz} to the Z of the axis that touched last
	 */
	private double contact(int o, double dx, double dy, double dz)
	{
		double t0 = Double.NEGATIVE_INFINITY;
		double t1 = Double.POSITIVE_INFINITY;
		final double v0x = _triangles[o] - _px;
		final double v0y = _triangles[o + 1] - _py;
		final double v0z = _triangles[o + 2] - _pz;
		final double v1x = _triangles[o + 3] - _px;
		final double v1y = _triangles[o + 4] - _py;
		final double v1z = _triangles[o + 5] - _pz;
		final double v2x = _triangles[o + 6] - _px;
		final double v2y = _triangles[o + 7] - _py;
		final double v2z = _triangles[o + 8] - _pz;
		final double e0x = _triangles[o + 3] - _triangles[o];
		final double e0y = _triangles[o + 4] - _triangles[o + 1];
		final double e0z = _triangles[o + 5] - _triangles[o + 2];
		final double e1x = _triangles[o + 6] - _triangles[o + 3];
		final double e1y = _triangles[o + 7] - _triangles[o + 4];
		final double e1z = _triangles[o + 8] - _triangles[o + 5];
		final double e2x = _triangles[o] - _triangles[o + 6];
		final double e2y = _triangles[o + 1] - _triangles[o + 7];
		final double e2z = _triangles[o + 2] - _triangles[o + 8];
		for (int a = 0; a < 13; a++)
		{
			final double ax;
			final double ay;
			final double az;
			if (a < 3)
			{
				ax = a == 0 ? 1 : 0;
				ay = a == 1 ? 1 : 0;
				az = a == 2 ? 1 : 0;
			}
			else if (a == 3)
			{
				ax = _triangles[o + 9];
				ay = _triangles[o + 10];
				az = _triangles[o + 11];
			}
			else
			{
				// Box axis (a - 4) / 3 crossed with triangle edge (a - 4) % 3.
				final int edge = (a - 4) % 3;
				final double ex = edge == 0 ? e0x : edge == 1 ? e1x : e2x;
				final double ey = edge == 0 ? e0y : edge == 1 ? e1y : e2y;
				final double ez = edge == 0 ? e0z : edge == 1 ? e1z : e2z;
				final int box = (a - 4) / 3;
				ax = box == 0 ? 0 : box == 1 ? ez : -ey;
				ay = box == 0 ? -ez : box == 1 ? 0 : ex;
				az = box == 0 ? ey : box == 1 ? -ex : 0;
			}
			
			final double axisSq = (ax * ax) + (ay * ay) + (az * az);
			if (axisSq < 1e-12)
			{
				continue;
			}
			
			final double r = (_scoutRadius * Math.abs(ax)) + (_scoutRadius * Math.abs(ay)) + (_scoutHeight * Math.abs(az));
			final double p0 = (v0x * ax) + (v0y * ay) + (v0z * az);
			final double p1 = (v1x * ax) + (v1y * ay) + (v1z * az);
			final double p2 = (v2x * ax) + (v2y * ay) + (v2z * az);
			final double lo = Math.min(p0, Math.min(p1, p2)) - r;
			final double hi = Math.max(p0, Math.max(p1, p2)) + r;
			final double speed = (dx * ax) + (dy * ay) + (dz * az);
			if (Math.abs(speed) < 1e-12)
			{
				if ((lo >= 0) || (hi <= 0))
				{
					return 1;
				}
				
				continue;
			}
			
			final double ta = lo / speed;
			final double tb = hi / speed;
			final double enter = Math.min(ta, tb);
			if (enter > t0)
			{
				// The last axis to start overlapping is the contact normal, turned against the motion: a box landing on a riser edge stands on it.
				t0 = enter;
				_contactNz = (speed > 0 ? -az : az) / Math.sqrt(axisSq);
			}
			
			t1 = Math.min(t1, Math.max(ta, tb));
			if (t0 >= t1)
			{
				return 1;
			}
		}
		
		if ((t1 <= 0) || (t0 >= 1))
		{
			return 1;
		}
		
		if (t0 < 0)
		{
			// Starting inside a face only blocks a move into it.
			return ((((dx * _triangles[o + 9]) + (dy * _triangles[o + 10]) + (dz * _triangles[o + 11])) * ((_triangles[o + 9] * (_px - _triangles[o])) + (_triangles[o + 10] * (_py - _triangles[o + 1])) + (_triangles[o + 11] * (_pz - _triangles[o + 2])))) < 0) ? 0 : 1;
		}
		
		return t0;
	}
	
	/**
	 * Moves the scout by the delta, stopping the skin short of the first contact.
	 * @param dx the X move
	 * @param dy the Y move
	 * @param dz the Z move
	 * @return true when blocked (sets {@code _hitTime} and {@code _hitNz})
	 */
	private boolean move(double dx, double dy, double dz)
	{
		final double size = Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
		if (size < 1e-6)
		{
			_hitTime = 1; // A zero move is free.
			return false;
		}
		
		final double ux = dx / size;
		final double uy = dy / size;
		final double uz = dz / size;
		final double time = sweep(dx + (ux * SKIN), dy + (uy * SKIN), dz + (uz * SKIN));
		if (time >= 1)
		{
			_px += dx;
			_py += dy;
			_pz += dz;
			_hitTime = 1;
			return false;
		}
		
		final double dist = (size + SKIN) * time;
		if (dist > SKIN)
		{
			_px += ux * (dist - SKIN);
			_py += uy * (dist - SKIN);
			_pz += uz * (dist - SKIN);
			_hitTime = (dist - SKIN) / size;
		}
		else
		{
			_hitTime = 0;
		}
		
		return true;
	}
	
	/**
	 * Moves; when blocked steps up, moves the rest, steps down (a landing steeper than the client floor limit stops), then drops to the floor.
	 * @param dx the X move
	 * @param dy the Y move
	 * @param threshold the horizontal distance under which the scout counts as stopped
	 * @param scale the step height in tens of units
	 * @return 0 stopped, 1 moved, 2 fell
	 */
	private int walkMove(double dx, double dy, double threshold, double scale)
	{
		final double startX = _px;
		final double startY = _py;
		final double step = 10 * scale;
		if (move(dx, dy, 0) && (_hitTime < 1))
		{
			final double hitX = _px;
			final double hitY = _py;
			final double hitZ = _pz;
			final double rest = 1 - _hitTime;
			final double climb = _hitStair ? Math.max(step, STAIR_STEP) : step; // A stair step is climbed with the stair step height.
			move(0, 0, climb);
			move(dx * rest, dy * rest, 0);
			if (move(0, 0, -climb) && (_hitTime < 1) && (_hitNz < 0.7) && ((_pz - hitZ) >= (_hitFloor ? 5 : 1))) // A landing under 1 unit up crossed a lip, under 5 on a floor mesh (Gods' Mountain floor inlays).
			{
				_px = hitX;
				_py = hitY;
				_pz = hitZ;
				return 0;
			}
		}
		
		final double dropX = _px;
		final double dropY = _py;
		final double dropZ = _pz;
		while (!move(0, 0, -(step + 2)))
		{
			if (_pz < (BOTTOM - 1000))
			{
				_px = dropX;
				_py = dropY;
				_pz = dropZ;
				return 2;
			}
		}
		
		final double mx = _px - startX;
		final double my = _py - startY;
		return ((threshold * threshold) > ((mx * mx) + (my * my))) ? 0 : 1;
	}
	
	/**
	 * Walks toward the target in 10 unit steps, then one last short step; reached when the scout stops within 0.6 of it.
	 * @param tx the world X of the target
	 * @param ty the world Y of the target
	 * @param scale the step height in tens of units
	 * @return true when the target is reached
	 */
	private boolean reachable(double tx, double ty, double scale)
	{
		for (int i = 0; i < 100; i++)
		{
			final double dx = tx - _px;
			final double dy = ty - _py;
			final double distSq = (dx * dx) + (dy * dy);
			final int result;
			if (distSq < 100)
			{
				result = walkMove(dx, dy, 0.6, scale);
			}
			else
			{
				final double dist = Math.sqrt(distSq);
				result = walkMove((dx / dist) * 10, (dy / dist) * 10, 4.1, scale);
			}
			
			if (result == 1)
			{
				continue;
			}
			
			final double ex = _px - tx;
			final double ey = _py - ty;
			return (result == 0) && (((ex * ex) + (ey * ey)) < 0.36);
		}
		
		return false;
	}
	
	/**
	 * @param cell the cell index
	 * @param z the raw height
	 * @return true when the cell holds a node within one 8 unit height bucket of z, either side
	 */
	private boolean hasNode(int cell, double z)
	{
		final int bucket = (int) (z / 8);
		for (int n = _cellHead[cell] - 1; n >= 0; n = _nodeNext[n] - 1)
		{
			if (Math.abs(((int) (_nodeZ[n] / 8)) - bucket) <= 1)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Adds a node at the scout's landing and chains it to its cell.
	 * @param cell the cell index
	 * @param x the world X
	 * @param y the world Y
	 * @param z the raw height of the scout center
	 */
	private void newNode(int cell, double x, double y, double z)
	{
		if (_nodeCount == _nodeX.length)
		{
			final int size = _nodeX.length * 2;
			_nodeX = Arrays.copyOf(_nodeX, size);
			_nodeY = Arrays.copyOf(_nodeY, size);
			_nodeZ = Arrays.copyOf(_nodeZ, size);
			_nodeNext = Arrays.copyOf(_nodeNext, size);
			_nodeCell = Arrays.copyOf(_nodeCell, size);
			_nodeNswe = Arrays.copyOf(_nodeNswe, size);
		}
		
		final int n = _nodeCount++;
		_nodeX[n] = x;
		_nodeY[n] = y;
		_nodeZ[n] = z;
		_nodeCell[n] = cell;
		_nodeNext[n] = _cellHead[cell];
		_cellHead[cell] = n + 1;
	}
	
	/**
	 * Walks every node from n on to its four neighbor cell centers; new landings become nodes and are walked in turn.
	 * @param n the first node to walk
	 */
	private void flood(int n)
	{
		// A walk depends only on the triangles and its start, so a batch of nodes is walked on every core and the landings are then applied in node order, exactly as a one by one flood would.
		final byte[] reached = new byte[FLOOD_BATCH * DIRS.length];
		final double[] landing = new double[FLOOD_BATCH * DIRS.length * 3];
		int count;
		for (int start = n; start < _nodeCount; start += count)
		{
			checkCancelled();
			final int first = start;
			count = Math.min(FLOOD_BATCH, _nodeCount - start);
			final int size = count;
			final double[] nodeX = _nodeX;
			final double[] nodeY = _nodeY;
			final double[] nodeZ = _nodeZ;
			final int[] nodeCell = _nodeCell;
			runSlices(size, (scout, from, to) ->
			{
				for (int i = from; i < to; i++)
				{
					scout.walkNode(nodeX[first + i], nodeY[first + i], nodeZ[first + i], nodeCell[first + i], reached, landing, i * DIRS.length);
				}
			});
			
			for (int i = 0; i < count; i++)
			{
				final int node = start + i;
				final int cell = _nodeCell[node];
				final int cx = cell / GeoConfig.CELLS;
				final int cy = cell % GeoConfig.CELLS;
				for (int d = 0; d < DIRS.length; d++)
				{
					final int nx = cx + DIRS[d][0];
					final int ny = cy + DIRS[d][1];
					if ((nx < 0) || (ny < 0) || (nx >= GeoConfig.CELLS) || (ny >= GeoConfig.CELLS))
					{
						_nodeNswe[node] |= DIRS[d][2]; // The region border stays open.
						continue;
					}
					
					final int slot = (i * DIRS.length) + d;
					final double z = landing[(slot * 3) + 2];
					if ((reached[slot] == 0) || (z <= BOTTOM))
					{
						continue;
					}
					
					final int ncell = (nx * GeoConfig.CELLS) + ny;
					if (!hasNode(ncell, z))
					{
						newNode(ncell, landing[slot * 3], landing[(slot * 3) + 1], z);
					}
					
					// Only the normal step opens the side: a floor the 20 unit step reaches exists, but its side stays closed.
					if (reached[slot] == 1)
					{
						_nodeNswe[node] |= DIRS[d][2];
					}
				}
			}
		}
	}
	
	/**
	 * Walks from one node to its four neighbor cell centers, each with the normal step first and the 20 unit step when that fails.
	 * @param x the node world X
	 * @param y the node world Y
	 * @param z the node raw height
	 * @param cell the node cell index
	 * @param reached receives per direction the step scale that reached the neighbor, 0 for none
	 * @param landing receives per direction the scout landing X, Y and Z
	 * @param slot the node's first entry in {@code reached}
	 */
	private void walkNode(double x, double y, double z, int cell, byte[] reached, double[] landing, int slot)
	{
		final int cx = cell / GeoConfig.CELLS;
		final int cy = cell % GeoConfig.CELLS;
		for (int d = 0; d < DIRS.length; d++)
		{
			reached[slot + d] = 0;
			final int nx = cx + DIRS[d][0];
			final int ny = cy + DIRS[d][1];
			if ((nx < 0) || (ny < 0) || (nx >= GeoConfig.CELLS) || (ny >= GeoConfig.CELLS))
			{
				continue;
			}
			
			for (int scale = 1; scale <= 2; scale++)
			{
				_px = x;
				_py = y;
				_pz = z + 1;
				if (!reachable(x + (DIRS[d][0] * 16), y + (DIRS[d][1] * 16), scale))
				{
					continue;
				}
				
				reached[slot + d] = (byte) scale;
				landing[(slot + d) * 3] = _px;
				landing[((slot + d) * 3) + 1] = _py;
				landing[((slot + d) * 3) + 2] = _pz;
				break;
			}
		}
	}
	
	/**
	 * Runs a task over the entries [0, count), split in slices across the worker scouts. Every slice is done by one scout alone and results are stored by entry, so the outcome does not depend on the thread count.
	 * @param count the number of entries
	 * @param task the work on one slice
	 */
	private void runSlices(int count, SliceTask task)
	{
		if ((_workers == null) || (count <= SLICE))
		{
			task.run(this, 0, count);
			return;
		}
		
		final AtomicInteger next = new AtomicInteger();
		final List<Future<?>> futures = new ArrayList<>(_workers.length);
		for (WorldBuilder scout : _workers)
		{
			futures.add(_executor.submit(() ->
			{
				for (int from = next.getAndAdd(SLICE); from < count; from = next.getAndAdd(SLICE))
				{
					task.run(scout, from, Math.min(count, from + SLICE));
				}
			}));
		}
		
		for (Future<?> future : futures)
		{
			try
			{
				future.get();
			}
			catch (InterruptedException e)
			{
				Thread.currentThread().interrupt();
				throw new CancellationException("Map extraction interrupted.");
			}
			catch (ExecutionException e)
			{
				throw new IllegalStateException("Scout worker failed.", e.getCause());
			}
		}
	}
	
	/**
	 * Seeds every cell from above, floods the surface, seeds and floods the closed areas, then writes each cell's nodes as layers, highest first.
	 * @return the generated geodata grid
	 */
	private GeoGrid build()
	{
		final int threads = Runtime.getRuntime().availableProcessors();
		_executor = Executors.newFixedThreadPool(threads);
		_workers = new WorldBuilder[threads];
		for (int w = 0; w < threads; w++)
		{
			_workers[w] = new WorldBuilder(this);
		}
		
		try
		{
			return buildNodes();
		}
		finally
		{
			_executor.shutdownNow();
			_executor = null;
			_workers = null;
		}
	}
	
	/**
	 * Seeds, floods and writes the grid with the worker scouts running.
	 * @return the generated geodata grid
	 */
	private GeoGrid buildNodes()
	{
		// Every cell drops the scout from the top: the drops run on every core and the landings become nodes in cell order.
		final double[] seedZ = new double[GeoConfig.CELLS * GeoConfig.CELLS];
		runSlices(seedZ.length, (scout, from, to) ->
		{
			for (int cell = from; cell < to; cell++)
			{
				scout._px = _tileOriginX + ((cell / GeoConfig.CELLS) * 16) + 8;
				scout._py = _tileOriginY + ((cell % GeoConfig.CELLS) * 16) + 8;
				scout._pz = TOP;
				seedZ[cell] = scout.move(0, 0, BOTTOM - TOP) && (scout._pz > BOTTOM) ? scout._pz : Double.NaN;
			}
		});
		
		checkCancelled();
		for (int cell = 0; cell < seedZ.length; cell++)
		{
			if (!Double.isNaN(seedZ[cell]))
			{
				newNode(cell, _tileOriginX + ((cell / GeoConfig.CELLS) * 16) + 8, _tileOriginY + ((cell % GeoConfig.CELLS) * 16) + 8, seedZ[cell]);
			}
		}
		
		final int seeds = _nodeCount;
		flood(0);
		final int surface = _nodeCount;
		
		// Closed areas: each seed actor drops the scout onto the floor under it, unless the actor sits inside solid geometry.
		for (float[] location : _seedActors)
		{
			final int cx = (int) Math.floor((location[0] - _tileOriginX) / 16);
			final int cy = (int) Math.floor((location[1] - _tileOriginY) / 16);
			if ((cx < 0) || (cy < 0) || (cx >= GeoConfig.CELLS) || (cy >= GeoConfig.CELLS))
			{
				continue;
			}
			
			final int cell = (cx * GeoConfig.CELLS) + cy;
			_px = _tileOriginX + (cx * 16) + 8;
			_py = _tileOriginY + (cy * 16) + 8;
			_pz = location[2];
			if (move(0, 0, 1) && (_hitTime == 0))
			{
				continue;
			}
			
			_pz = location[2];
			if (move(0, 0, -ACTOR_DROP) && (_hitTime > 0) && (_pz > BOTTOM) && !hasNode(cell, _pz) && !hasNode(cell, _pz + 8) && !hasNode(cell, _pz - 8))
			{
				newNode(cell, _px, _py, _pz);
			}
		}
		
		flood(surface);
		System.out.println("World builder: " + seeds + " surface seeds, " + (_nodeCount - seeds) + " walked floors, " + (_nodeCount - surface) + " in closed areas from " + _seedActors.size() + " seed actors.");
		
		final GeoGrid grid = new GeoGrid();
		final double[] heights = new double[GeoConfig.MAX_LAYERS * 4];
		final byte[] nswe = new byte[heights.length];
		for (int cell = 0; cell < _cellHead.length; cell++)
		{
			int count = 0;
			for (int n = _cellHead[cell] - 1; (n >= 0) && (count < heights.length); n = _nodeNext[n] - 1)
			{
				heights[count] = _nodeZ[n];
				nswe[count] = _nodeNswe[n];
				count++;
			}
			
			// Highest first.
			for (int i = 1; i < count; i++)
			{
				for (int j = i; (j > 0) && (heights[j] > heights[j - 1]); j--)
				{
					final double height = heights[j];
					heights[j] = heights[j - 1];
					heights[j - 1] = height;
					final byte sides = nswe[j];
					nswe[j] = nswe[j - 1];
					nswe[j - 1] = sides;
				}
			}
			
			count = Math.min(count, GeoConfig.MAX_LAYERS);
			for (int layer = 0; layer < count; layer++)
			{
				// The height is the scout center, rounded down to the 8 unit height step.
				final int id = (cell * GeoConfig.MAX_LAYERS) + layer;
				grid.layerZ[id] = (short) (Math.floor(heights[layer] / 8) * 8);
				grid.layerNswe[id] = nswe[layer];
			}
			
			grid.layerCount[cell] = (byte) count;
		}
		
		return grid;
	}
	
	/**
	 * Stops the build when cancellation was requested.
	 */
	private void checkCancelled()
	{
		if ((_stopRequested != null) && _stopRequested.getAsBoolean())
		{
			throw new CancellationException("Map extraction stopped.");
		}
	}
}
