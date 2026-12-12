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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.l2jmobius.gameserver.config.GeoEngineConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.WorldRegion;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.Fence;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.geoengine.GeoEngine;

/**
 * Pathfinding entry point: the pathnode search when PathFinding is 1 or 3 and world.pn is loaded, the geodata cell search otherwise.<br>
 * Both share the waypoint post-filter and the door and fence blockers.
 * @author Mobius
 */
public abstract class PathFinding
{
	/** Height a fence blocks above and below its own Z coordinate, matching the fence check of {@code FenceData}. */
	private static final int FENCE_MAX_Z_DIFF = 100;
	
	/**
	 * Finds a world-coordinate path between two points, applying post-filtering when enabled.
	 * @param x The start X coordinate.
	 * @param y The start Y coordinate.
	 * @param z The start Z coordinate.
	 * @param tx The target X coordinate.
	 * @param ty The target Y coordinate.
	 * @param tz The target Z coordinate.
	 * @param instance The {@code Instance} to path within.
	 * @param playable {@code true} for playable-character moves.
	 * @return The path as a {@code List} of {@code GeoLocation}, or {@code null} if none is found.
	 */
	public abstract List<GeoLocation> findPath(int x, int y, int z, int tx, int ty, int tz, Instance instance, boolean playable);
	
	/**
	 * @return The longest straight distance a search is asked to cover, in world units.
	 */
	public abstract int getMaxPathDistance();
	
	/**
	 * Removes waypoints reachable by a direct move, repeating up to the configured pass limit.
	 * @param initialPath The unfiltered list of {@code GeoLocation} points.
	 * @param startX The start X coordinate.
	 * @param startY The start Y coordinate.
	 * @param startZ The start Z coordinate.
	 * @param instance The {@code Instance} to path within.
	 * @param playable {@code true} to apply playable-character filtering.
	 * @return The filtered list of {@code GeoLocation} points.
	 */
	protected List<GeoLocation> applyPostFiltering(List<GeoLocation> initialPath, int startX, int startY, int startZ, Instance instance, boolean playable)
	{
		List<GeoLocation> path = initialPath;
		
		int pass = 0;
		boolean changed;
		do
		{
			pass++;
			changed = false;
			int currentX = startX;
			int currentY = startY;
			int currentZ = startZ;
			
			final List<GeoLocation> optimizedPath = new ArrayList<>();
			for (int i = 0; i < (path.size() - 1); i++)
			{
				final GeoLocation current = path.get(i);
				final GeoLocation next = path.get(i + 1);
				
				// Check if we can move directly to the next waypoint with enough wall clearance.
				if (canSkipWaypoint(currentX, currentY, currentZ, next, instance))
				{
					// Skip current waypoint.
					changed = true;
				}
				else
				{
					// Keep current waypoint.
					optimizedPath.add(current);
					currentX = current.getX();
					currentY = current.getY();
					currentZ = current.getZ();
				}
			}
			
			// Always add the final destination.
			if (!path.isEmpty())
			{
				optimizedPath.add(path.get(path.size() - 1));
			}
			
			path = optimizedPath;
		}
		while (playable && changed && (path.size() > 2) && (pass < GeoEngineConfig.MAX_POSTFILTER_PASSES));
		
		return path;
	}
	
	/**
	 * Checks whether a waypoint can be removed by moving straight to the next one without grazing a wall.<br>
	 * Besides the direct line, two lines shifted sideways by one geo cell must also be walkable,<br>
	 * keeping the smoothed path far enough from corners for the client collision radius.
	 * @param fromX The segment start world X coordinate.
	 * @param fromY The segment start world Y coordinate.
	 * @param fromZ The segment start world Z coordinate.
	 * @param next The following waypoint as a {@code GeoLocation}.
	 * @param instance The {@code Instance} to path within.
	 * @return {@code true} if the intermediate waypoint can be skipped, {@code false} otherwise.
	 */
	private boolean canSkipWaypoint(int fromX, int fromY, int fromZ, GeoLocation next, Instance instance)
	{
		if (!GeoEngine.getInstance().canMoveToTarget(fromX, fromY, fromZ, next.getX(), next.getY(), next.getZ(), instance))
		{
			return false;
		}
		
		final int dx = next.getX() - fromX;
		final int dy = next.getY() - fromY;
		final double length = Math.sqrt((dx * dx) + (dy * dy));
		if (length < 1)
		{
			return true;
		}
		
		// Perpendicular offset of one geo cell (16 world units).
		final int offsetX = (int) Math.round((-dy / length) * 16);
		final int offsetY = (int) Math.round((dx / length) * 16);
		return GeoEngine.getInstance().canMoveToTarget(fromX + offsetX, fromY + offsetY, fromZ, next.getX() + offsetX, next.getY() + offsetY, next.getZ(), instance) //
			&& GeoEngine.getInstance().canMoveToTarget(fromX - offsetX, fromY - offsetY, fromZ, next.getX() - offsetX, next.getY() - offsetY, next.getZ(), instance);
	}
	
	/**
	 * Collects the closed doors and fences of the square window a search covers around the start and target cells.
	 * @param gx The start geo X coordinate.
	 * @param gy The start geo Y coordinate.
	 * @param gtx The target geo X coordinate.
	 * @param gty The target geo Y coordinate.
	 * @param mapSize The window side in geo cells.
	 * @param instance The {@code Instance} to path within.
	 * @return The blockers inside the window, or {@code null} when there are none.
	 */
	protected List<PathBlocker> collectBlockers(int gx, int gy, int gtx, int gty, int mapSize, Instance instance)
	{
		// The window is the one NodeBuffer centers on the start and target cells.
		final int baseGeoX = gx + ((gtx - gx - mapSize) / 2);
		final int baseGeoY = gy + ((gty - gy - mapSize) / 2);
		final int minX = GeoEngine.getWorldX(baseGeoX);
		final int minY = GeoEngine.getWorldY(baseGeoY);
		final int maxX = GeoEngine.getWorldX(baseGeoX + mapSize);
		final int maxY = GeoEngine.getWorldY(baseGeoY + mapSize);
		final int instanceId = instance == null ? 0 : instance.getId();
		final int regionXMin = minX >> World.SHIFT_BY;
		final int regionXMax = maxX >> World.SHIFT_BY;
		final int regionYMin = minY >> World.SHIFT_BY;
		final int regionYMax = maxY >> World.SHIFT_BY;
		
		List<PathBlocker> blockers = null;
		Set<WorldObject> visited = null;
		for (int regionX = regionXMin; regionX <= regionXMax; regionX++)
		{
			for (int regionY = regionYMin; regionY <= regionYMax; regionY++)
			{
				final int worldX = regionX << World.SHIFT_BY;
				final int worldY = regionY << World.SHIFT_BY;
				
				final WorldRegion region = World.getRegion(worldX, worldY);
				if (region == null)
				{
					continue;
				}
				
				for (Door door : region.getDoors())
				{
					if (door.isOpen() || door.isDead() || !door.checkCollision() || (door.getInstanceWorld() != instance) || (door.getX(0) == 0))
					{
						continue;
					}
					
					if (visited == null)
					{
						visited = new HashSet<>();
					}
					
					if (!visited.add(door))
					{
						continue;
					}
					
					final PathBlocker blocker = new PathBlocker(door.getTemplate().getNodeX(), door.getTemplate().getNodeY(), door.getZMin(), door.getZMax());
					if (blocker.isWithin(minX, minY, maxX, maxY))
					{
						if (blockers == null)
						{
							blockers = new ArrayList<>();
						}
						
						blockers.add(blocker);
					}
				}
				
				for (Fence fence : region.getFences())
				{
					if (!fence.getState().isGeodataEnabled() || (fence.getInstanceId() != instanceId))
					{
						continue;
					}
					
					if (visited == null)
					{
						visited = new HashSet<>();
					}
					
					if (!visited.add(fence))
					{
						continue;
					}
					
					final int fenceMinX = fence.getXMin();
					final int fenceMaxX = fence.getXMax();
					final int fenceMinY = fence.getYMin();
					final int fenceMaxY = fence.getYMax();
					final int fenceZ = fence.getZ();
					final PathBlocker blocker = new PathBlocker(new int[]
					{
						fenceMinX,
						fenceMaxX,
						fenceMaxX,
						fenceMinX
					}, new int[]
					{
						fenceMinY,
						fenceMinY,
						fenceMaxY,
						fenceMaxY
					}, fenceZ - FENCE_MAX_Z_DIFF, fenceZ + FENCE_MAX_Z_DIFF);
					if (blocker.isWithin(minX, minY, maxX, maxY))
					{
						if (blockers == null)
						{
							blockers = new ArrayList<>();
						}
						
						blockers.add(blocker);
					}
				}
			}
		}
		
		return blockers;
	}
	
	/**
	 * Retrieves the active pathfinding: the pathnode search when PathFinding is 1 or 3 and world.pn is loaded, the geodata cell search otherwise.
	 * @return The active {@code PathFinding}.
	 */
	public static PathFinding getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PathFinding INSTANCE = (((GeoEngineConfig.PATHFINDING == 1) || (GeoEngineConfig.PATHFINDING == 3)) && NodePathFinding.getInstance().isLoaded()) ? NodePathFinding.getInstance() : CellPathFinding.getInstance();
	}
}
