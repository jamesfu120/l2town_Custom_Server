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
package org.l2jmobius.gameserver.geoengine.pathfinding;

import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileChannel.MapMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.GeoEngineConfig;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.tools.map.PathNodeBuilder;

/**
 * Retail pathnode search over the world.pn network built by the Map Extractor.<br>
 * The start and destination snap to the closest reachable node of each of 16 directions in the 3 x 3 sections around them, the queue is ordered by the travelled distance plus the straight distance to the destination, a search visits at most 400 nodes for player moves and 1000 for the others, and while the search is still beside the start every node the start reaches in a straight line becomes a new start.<br>
 * The file layout is described in {@code PathNodeBuilder}.
 * @author Mobius
 */
public class NodePathFinding extends PathFinding
{
	private static final Logger LOGGER = Logger.getLogger(NodePathFinding.class.getName());
	
	private static final int SECTION_SIZE = 256;
	private static final int REGION_SECTIONS = 128;
	private static final int SECTIONS = REGION_SECTIONS * REGION_SECTIONS;
	private static final int GEO_REGIONS = 32;
	private static final int NODE_BYTES = 20;
	private static final int NO_LINK = 0xFFFF;
	private static final int LINK_SECTIONS = 2;
	private static final int PLAYER_VISITS = 400;
	private static final int FOLLOW_VISITS = 1000;
	private static final int CLOSEST_SECTORS = 16;
	private static final int BLOCKER_MARGIN = 1024;
	private static final int MAX_PATH_DISTANCE = 8192;
	
	private final ThreadLocal<VisitHash> _visits = ThreadLocal.withInitial(VisitHash::new);
	private final int[] _regionSlots = new int[GEO_REGIONS * GEO_REGIONS];
	private final int _worldMinX = GeoEngine.getWorldX(0) - 8;
	private final int _worldMinY = GeoEngine.getWorldY(0) - 8;
	private MappedByteBuffer _data;
	private int _indexOffset;
	private int _nodeOffset;
	
	/**
	 * One queued node of a search.
	 */
	private static class Step
	{
		final int index;
		final int sectionX;
		final int sectionY;
		final int x;
		final int y;
		final int z;
		final double distance;
		final double cost;
		final int depth;
		final Step parent;
		
		Step(int index, int sectionX, int sectionY, int x, int y, int z, double distance, double lowerBound, int depth, Step parent)
		{
			this.index = index;
			this.sectionX = sectionX;
			this.sectionY = sectionY;
			this.x = x;
			this.y = y;
			this.z = z;
			this.distance = distance;
			this.cost = distance + lowerBound;
			this.depth = depth;
			this.parent = parent;
		}
	}
	
	/**
	 * Retail visit table: the shortest distance a search reached each node with, cleared by a touch counter instead of a refill.
	 */
	private static class VisitHash
	{
		private static final int SIZE = 1 << 15;
		
		private final int[] _keys = new int[SIZE];
		private final double[] _distances = new double[SIZE];
		private final int[] _touches = new int[SIZE];
		private int _touch;
		private int _count;
		
		void reset()
		{
			_touch++;
			_count = 0;
		}
		
		/**
		 * Checks a node against its best distance so far.
		 * @param index the node index
		 * @param distance the distance it is reached with
		 * @param update {@code true} to store the distance when it is better
		 * @return {@code true} when the node was not reached yet or is reached shorter now
		 */
		boolean visit(int index, double distance, boolean update)
		{
			int slot = (index * 0x9E3779B1) >>> 17;
			while (_touches[slot] == _touch)
			{
				if (_keys[slot] == index)
				{
					if (_distances[slot] <= distance)
					{
						return false;
					}
					
					if (update)
					{
						_distances[slot] = distance;
					}
					
					return true;
				}
				
				slot = (slot + 1) & (SIZE - 1);
			}
			
			if (update && (_count < (SIZE / 2)))
			{
				_touches[slot] = _touch;
				_keys[slot] = index;
				_distances[slot] = distance;
				_count++;
			}
			
			return true;
		}
	}
	
	protected NodePathFinding()
	{
		Arrays.fill(_regionSlots, -1);
		final Path file = GeoEngineConfig.GEODATA_PATH.resolve(PathNodeBuilder.FILE_NAME);
		if (!Files.exists(file))
		{
			// Build world.pn from the loaded geodata once, like the Map Extractor does.
			LOGGER.info(getClass().getSimpleName() + ": " + PathNodeBuilder.FILE_NAME + " was not found, generating it from the geodata.");
			try
			{
				PathNodeBuilder.generate(GeoEngineConfig.GEODATA_PATH, null, LOGGER::info);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not generate " + PathNodeBuilder.FILE_NAME + ", the geodata cell pathfinding is used.", e);
				return;
			}
		}
		
		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ))
		{
			final MappedByteBuffer data = channel.map(MapMode.READ_ONLY, 0, channel.size());
			data.order(ByteOrder.LITTLE_ENDIAN);
			if ((data.get(0) != 'P') || (data.get(1) != 'N'))
			{
				LOGGER.warning(getClass().getSimpleName() + ": " + PathNodeBuilder.FILE_NAME + " is not a pathnode file, the geodata cell pathfinding is used.");
				return;
			}
			
			final int regionCount = data.getShort(2);
			final int nodeCount = data.getInt(4);
			for (int slot = 0; slot < regionCount; slot++)
			{
				_regionSlots[(data.get(8 + (slot * 2)) * GEO_REGIONS) + data.get(9 + (slot * 2))] = slot;
			}
			
			_indexOffset = 8 + (regionCount * 2);
			_nodeOffset = _indexOffset + (((regionCount * SECTIONS) + 1) * 4);
			if (data.capacity() != (_nodeOffset + ((long) nodeCount * NODE_BYTES)))
			{
				LOGGER.warning(getClass().getSimpleName() + ": " + PathNodeBuilder.FILE_NAME + " is damaged, the geodata cell pathfinding is used.");
				return;
			}
			
			_data = data;
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + nodeCount + " pathnodes in " + regionCount + " regions.");
		}
		catch (IOException e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not load " + PathNodeBuilder.FILE_NAME + ", the geodata cell pathfinding is used.", e);
		}
	}
	
	/**
	 * @return {@code true} when world.pn is loaded
	 */
	public boolean isLoaded()
	{
		return _data != null;
	}
	
	@Override
	public List<GeoLocation> findPath(int x, int y, int z, int tx, int ty, int tz, Instance instance, boolean playable)
	{
		final GeoEngine geoEngine = GeoEngine.getInstance();
		if (!geoEngine.hasGeo(x, y) || !geoEngine.hasGeo(tx, ty))
		{
			return null;
		}
		
		// Retail: the start and the target snap to the closest nodes they reach, no search runs when either has none.
		final List<Step> starts = closestNodes(x, y, z, true, tx, ty, tz, instance);
		final List<Step> ends = starts.isEmpty() ? starts : closestNodes(tx, ty, tz, false, tx, ty, tz, instance);
		List<GeoLocation> path = null;
		if (!ends.isEmpty())
		{
			// The search may leave the straight line, so doors and fences are collected in a wider window than the cell search uses.
			final int gx = GeoEngine.getGeoX(x);
			final int gy = GeoEngine.getGeoY(y);
			final int gtx = GeoEngine.getGeoX(tx);
			final int gty = GeoEngine.getGeoY(ty);
			path = search(x, y, z, tx, ty, tz, starts, ends, instance, playable, collectBlockers(gx, gy, gtx, gty, 64 + (2 * Math.max(Math.abs(gx - gtx), Math.abs(gy - gty))) + BLOCKER_MARGIN, instance));
		}
		
		if (path == null)
		{
			// PathFinding 3: the geodata cell search covers the routes the pathnode network misses.
			return GeoEngineConfig.PATHFINDING == 3 ? CellPathFinding.getInstance().findPath(x, y, z, tx, ty, tz, instance, playable) : null;
		}
		
		if ((path.size() < 3) || (GeoEngineConfig.MAX_POSTFILTER_PASSES <= 0))
		{
			return path;
		}
		
		return applyPostFiltering(path, x, y, z, instance, playable);
	}
	
	/**
	 * Retail: a search tests straight moves of up to 8192 units.
	 * @return The longest straight distance a search is asked to cover, in world units.
	 */
	@Override
	public int getMaxPathDistance()
	{
		return MAX_PATH_DISTANCE;
	}
	
	/**
	 * Searches the pathnode network like retail.
	 * @param x The start X coordinate.
	 * @param y The start Y coordinate.
	 * @param z The start Z coordinate.
	 * @param tx The target X coordinate.
	 * @param ty The target Y coordinate.
	 * @param tz The target Z coordinate.
	 * @param starts The closest nodes the start reaches, queued as they are.
	 * @param ends The closest nodes that reach the target.
	 * @param instance The {@code Instance} to path within.
	 * @param player {@code true} for a player move, which visits fewer nodes.
	 * @param blockers The closed doors and fences around the route, or {@code null}.
	 * @return The nodes to walk followed by the target as {@code GeoLocation}, or {@code null} if none is found.
	 */
	private List<GeoLocation> search(int x, int y, int z, int tx, int ty, int tz, List<Step> starts, List<Step> ends, Instance instance, boolean player, List<PathBlocker> blockers)
	{
		final GeoEngine geoEngine = GeoEngine.getInstance();
		final VisitHash visits = _visits.get();
		visits.reset();
		final PriorityQueue<Step> queue = new PriorityQueue<>((a, b) -> Double.compare(a.cost, b.cost));
		for (Step start : starts)
		{
			queue.add(start);
			visits.visit(start.index, start.distance, true);
		}
		
		final int maximumVisits = player ? PLAYER_VISITS : FOLLOW_VISITS;
		int visitCount = 0;
		while (!queue.isEmpty())
		{
			if (visitCount++ > maximumVisits)
			{
				break;
			}
			
			final Step current = queue.poll();
			for (Step end : ends)
			{
				if (end.index == current.index)
				{
					return toPath(current, tx, ty, tz);
				}
			}
			
			final int linkOffset = _nodeOffset + (current.index * NODE_BYTES) + 4;
			for (int slot = 0; slot < 8; slot++)
			{
				final int link = _data.getShort(linkOffset + (slot * 2)) & 0xFFFF;
				if (link == NO_LINK)
				{
					continue;
				}
				
				final int sectionX = (current.sectionX + ((link >> 11) / 5)) - LINK_SECTIONS;
				final int sectionY = (current.sectionY + ((link >> 11) % 5)) - LINK_SECTIONS;
				final int first = firstNode(sectionX, sectionY);
				if (first < 0)
				{
					continue;
				}
				
				final int index = first + (link & 0x7FF);
				final int nodeX = nodeX(sectionX, index);
				final int nodeY = nodeY(sectionY, index);
				final int nodeZ = nodeZ(index);
				if (current.depth == 1)
				{
					// Retail: while beside the start, a node the start reaches in a straight line becomes a new start.
					final double distance = distance(x, y, z, nodeX, nodeY, nodeZ);
					if (!visits.visit(index, distance, false))
					{
						continue;
					}
					
					if ((distance > 0.1) && geoEngine.canMoveToTarget(x, y, z, nodeX, nodeY, nodeZ, instance))
					{
						visits.visit(index, distance, true);
						queue.add(new Step(index, sectionX, sectionY, nodeX, nodeY, nodeZ, distance, distance(tx, ty, tz, nodeX, nodeY, nodeZ), 1, null));
						continue;
					}
				}
				
				if (isBlocked(blockers, current.x, current.y, current.z, nodeX, nodeY, nodeZ))
				{
					continue;
				}
				
				final double distance = current.distance + distance(current.x, current.y, current.z, nodeX, nodeY, nodeZ);
				if (!visits.visit(index, distance, true))
				{
					continue;
				}
				
				queue.add(new Step(index, sectionX, sectionY, nodeX, nodeY, nodeZ, distance, distance(tx, ty, tz, nodeX, nodeY, nodeZ), current.depth + 1, current));
			}
		}
		
		return null;
	}
	
	/**
	 * Retail FindClosestPathNode: the closest node of each of 16 directions in the 3 x 3 sections around a point that a straight move joins.
	 * @param x The point X coordinate.
	 * @param y The point Y coordinate.
	 * @param z The point Z coordinate.
	 * @param fromPoint {@code true} to test the move from the point to the node, {@code false} from the node to the point.
	 * @param tx The target X coordinate a chosen node keeps its straight distance to.
	 * @param ty The target Y coordinate a chosen node keeps its straight distance to.
	 * @param tz The target Z coordinate a chosen node keeps its straight distance to.
	 * @param instance The {@code Instance} to test the moves within.
	 * @return The chosen nodes as search steps of depth 1, carrying their distance to the point.
	 */
	private List<Step> closestNodes(int x, int y, int z, boolean fromPoint, int tx, int ty, int tz, Instance instance)
	{
		final GeoEngine geoEngine = GeoEngine.getInstance();
		final int[] indexes = new int[CLOSEST_SECTORS];
		final int[] sectionXs = new int[CLOSEST_SECTORS];
		final int[] sectionYs = new int[CLOSEST_SECTORS];
		final double[] distances = new double[CLOSEST_SECTORS];
		Arrays.fill(indexes, -1);
		final int centreSectionX = Math.floorDiv(x - _worldMinX, SECTION_SIZE);
		final int centreSectionY = Math.floorDiv(y - _worldMinY, SECTION_SIZE);
		for (int sectionX = centreSectionX - 1; sectionX <= (centreSectionX + 1); sectionX++)
		{
			for (int sectionY = centreSectionY - 1; sectionY <= (centreSectionY + 1); sectionY++)
			{
				final int first = firstNode(sectionX, sectionY);
				if (first < 0)
				{
					continue;
				}
				
				final int end = endNode(sectionX, sectionY);
				for (int index = first; index < end; index++)
				{
					final int nodeX = nodeX(sectionX, index);
					final int nodeY = nodeY(sectionY, index);
					final int nodeZ = nodeZ(index);
					final int sector = Math.clamp(8 - (int) ((Math.atan2(nodeY - y, nodeX - x) / -3.141592) * 8), 0, CLOSEST_SECTORS - 1);
					final double distance = distance(x, y, z, nodeX, nodeY, nodeZ);
					if ((distance <= 0.1) || ((indexes[sector] >= 0) && (distances[sector] <= distance)))
					{
						continue;
					}
					
					if (fromPoint ? geoEngine.canMoveToTarget(x, y, z, nodeX, nodeY, nodeZ, instance) : geoEngine.canMoveToTarget(nodeX, nodeY, nodeZ, x, y, z, instance))
					{
						indexes[sector] = index;
						sectionXs[sector] = sectionX;
						sectionYs[sector] = sectionY;
						distances[sector] = distance;
					}
				}
			}
		}
		
		final List<Step> result = new ArrayList<>(CLOSEST_SECTORS);
		for (int sector = 0; sector < CLOSEST_SECTORS; sector++)
		{
			final int index = indexes[sector];
			if (index >= 0)
			{
				final int nodeX = nodeX(sectionXs[sector], index);
				final int nodeY = nodeY(sectionYs[sector], index);
				final int nodeZ = nodeZ(index);
				result.add(new Step(index, sectionXs[sector], sectionYs[sector], nodeX, nodeY, nodeZ, distances[sector], distance(tx, ty, tz, nodeX, nodeY, nodeZ), 1, null));
			}
		}
		
		return result;
	}
	
	private List<GeoLocation> toPath(Step last, int tx, int ty, int tz)
	{
		final List<GeoLocation> path = new ArrayList<>();
		path.add(new GeoLocation(GeoEngine.getGeoX(tx), GeoEngine.getGeoY(ty), tz));
		for (Step step = last; step != null; step = step.parent)
		{
			path.add(new GeoLocation(GeoEngine.getGeoX(step.x), GeoEngine.getGeoY(step.y), step.z));
		}
		
		Collections.reverse(path);
		return path;
	}
	
	private static boolean isBlocked(List<PathBlocker> blockers, int x, int y, int z, int tx, int ty, int tz)
	{
		if (blockers == null)
		{
			return false;
		}
		
		for (PathBlocker blocker : blockers)
		{
			if (blocker.intersects(x, y, z, tx, ty, tz))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * @param sectionX The world section X.
	 * @param sectionY The world section Y.
	 * @return The first node index of the section, or -1 when its region has no pathnodes.
	 */
	private int firstNode(int sectionX, int sectionY)
	{
		final int entry = sectionEntry(sectionX, sectionY);
		return entry < 0 ? -1 : _data.getInt(_indexOffset + (entry * 4));
	}
	
	private int endNode(int sectionX, int sectionY)
	{
		return _data.getInt(_indexOffset + ((sectionEntry(sectionX, sectionY) + 1) * 4));
	}
	
	private int sectionEntry(int sectionX, int sectionY)
	{
		final int regionX = Math.floorDiv(sectionX, REGION_SECTIONS);
		final int regionY = Math.floorDiv(sectionY, REGION_SECTIONS);
		if ((regionX < 0) || (regionY < 0) || (regionX >= GEO_REGIONS) || (regionY >= GEO_REGIONS))
		{
			return -1;
		}
		
		final int slot = _regionSlots[(regionX * GEO_REGIONS) + regionY];
		return slot < 0 ? -1 : (slot * SECTIONS) + ((Math.floorMod(sectionX, REGION_SECTIONS) * REGION_SECTIONS) + Math.floorMod(sectionY, REGION_SECTIONS));
	}
	
	private int nodeX(int sectionX, int index)
	{
		return _worldMinX + (sectionX * SECTION_SIZE) + (_data.get(_nodeOffset + (index * NODE_BYTES)) & 0xFF);
	}
	
	private int nodeY(int sectionY, int index)
	{
		return _worldMinY + (sectionY * SECTION_SIZE) + (_data.get(_nodeOffset + (index * NODE_BYTES) + 1) & 0xFF);
	}
	
	private int nodeZ(int index)
	{
		return _data.getShort(_nodeOffset + (index * NODE_BYTES) + 2);
	}
	
	private static double distance(int x, int y, int z, int tx, int ty, int tz)
	{
		final double dx = x - tx;
		final double dy = y - ty;
		final double dz = z - tz;
		return Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
	}
	
	public static NodePathFinding getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final NodePathFinding INSTANCE = new NodePathFinding();
	}
}
