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
package org.l2jmobius.gameserver.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.ai.AttackableAI;
import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.Fence;
import org.l2jmobius.gameserver.taskmanagers.RandomAnimationTaskManager;

/**
 * Represents a specific geographical area within the game world.<br>
 * It tracks the visible objects, doors and fences within a localized region of the map.<br>
 * Like the retail user map density, a region is active while a player stands in it or in one of its eight neighbors, and its NPCs freeze in place otherwise.
 * @author Mobius
 */
public class WorldRegion
{
	/** Set containing visible objects in this world region. */
	private final Set<WorldObject> _visibleObjects = ConcurrentHashMap.newKeySet();
	/** Set containing doors in this world region. Allocated on first use, most regions hold none. */
	private volatile Set<Door> _doors = null;
	/** Set containing fences in this world region. Allocated on first use, most regions hold none. */
	private volatile Set<Fence> _fences = null;
	/** Array containing nearby regions forming this world region's effective area. */
	private volatile WorldRegion[] _surroundingRegions;
	private final int _regionX;
	private final int _regionY;
	/** Players standing in this region or in one of its eight neighbors. */
	private final AtomicInteger _nearbyPlayers = new AtomicInteger();
	/** Whether the AI of this region's objects currently runs. */
	private boolean _aiActive = false;
	
	/**
	 * Creates a new {@code WorldRegion} instance.<br>
	 * This constructor initializes the region with specific coordinates.
	 * @param regionX The X coordinate of the region.
	 * @param regionY The Y coordinate of the region.
	 */
	public WorldRegion(int regionX, int regionY)
	{
		_regionX = regionX;
		_regionY = regionY;
	}
	
	/**
	 * Freezes or wakes the NPCs of this region.<br>
	 * A frozen monster stops moving, attacking, thinking and regenerating but keeps its target, hate and effects, as retail stops the heartbeat of an NPC with no player near it.<br>
	 * A woken monster regenerates again and resumes its AI when it was busy.
	 * @param isOn {@code true} to wake the NPCs, {@code false} to freeze them.
	 */
	private void switchAI(boolean isOn)
	{
		if (_visibleObjects.isEmpty())
		{
			return;
		}
		
		if (!isOn)
		{
			for (WorldObject wo : _visibleObjects)
			{
				if (wo.isAttackable())
				{
					final Attackable mob = wo.asAttackable();
					mob.stopMove(null);
					mob.abortAttack();
					if (mob.hasAI())
					{
						mob.getAI().stopAITask();
					}
					
					mob.getStatus().stopHpMpRegeneration();
					RandomAnimationTaskManager.getInstance().remove(mob);
				}
				else if (wo.isNpc())
				{
					RandomAnimationTaskManager.getInstance().remove(wo.asNpc());
				}
			}
		}
		else
		{
			for (WorldObject wo : _visibleObjects)
			{
				if (wo.isAttackable())
				{
					final Attackable mob = wo.asAttackable();
					mob.getStatus().startHpMpRegeneration();
					RandomAnimationTaskManager.getInstance().add(mob);
					if (mob.hasAI() && (mob.getAI() instanceof AttackableAI ai) && (ai.getIntention() != Intention.IDLE))
					{
						ai.startAITask();
					}
				}
				else if (wo.isNpc())
				{
					RandomAnimationTaskManager.getInstance().add(wo.asNpc());
				}
			}
		}
	}
	
	/**
	 * Checks if a player stands in this region or in one of its eight neighbors.
	 * @return {@code true} if the region is active, {@code false} otherwise.
	 */
	public boolean isActive()
	{
		return _nearbyPlayers.get() > 0;
	}
	
	/**
	 * Counts a player entering this region or one of its eight neighbors, waking the NPCs when it is the first.
	 */
	private void addNearbyPlayer()
	{
		if (_nearbyPlayers.incrementAndGet() == 1)
		{
			ThreadPool.execute(this::refreshAI);
		}
	}
	
	/**
	 * Counts a player leaving this region and its eight neighbors, freezing the NPCs when it was the last.
	 */
	private void removeNearbyPlayer()
	{
		if (_nearbyPlayers.decrementAndGet() == 0)
		{
			ThreadPool.execute(this::refreshAI);
		}
	}
	
	/**
	 * Brings the NPCs in line with the current player count.<br>
	 * Runs outside the caller's region lock, and reads the count again so that a quick leave and enter settles on the final state.
	 */
	private synchronized void refreshAI()
	{
		final boolean active = _nearbyPlayers.get() > 0;
		if (_aiActive != active)
		{
			_aiActive = active;
			switchAI(active);
		}
	}
	
	/**
	 * Adds a {@code WorldObject} to this region's visible objects.<br>
	 * Doors and fences are also registered with the surrounding regions.<br>
	 * Adding a player counts it for this region and its eight neighbors.
	 * @param object The {@code WorldObject} to add.
	 */
	public synchronized void addVisibleObject(WorldObject object)
	{
		if ((object == null) || !_visibleObjects.add(object))
		{
			return;
		}
		
		if (object.isDoor())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].addDoor(object.asDoor());
			}
		}
		else if (object.isFence())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].addFence((Fence) object);
			}
		}
		else if (object.isPlayer())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].addNearbyPlayer();
			}
		}
	}
	
	/**
	 * Removes a {@code WorldObject} from this region's visible objects.<br>
	 * Doors and fences are also removed from the surrounding regions.<br>
	 * Removing a player uncounts it from this region and its eight neighbors.
	 * @param object The {@code WorldObject} to remove.
	 */
	public synchronized void removeVisibleObject(WorldObject object)
	{
		if ((object == null) || !_visibleObjects.remove(object))
		{
			return;
		}
		
		if (object.isDoor())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].removeDoor(object.asDoor());
			}
		}
		else if (object.isFence())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].removeFence((Fence) object);
			}
		}
		else if (object.isPlayer())
		{
			final WorldRegion[] surroundingRegions = getSurroundingRegions();
			for (int i = 0; i < surroundingRegions.length; i++)
			{
				surroundingRegions[i].removeNearbyPlayer();
			}
		}
	}
	
	/**
	 * Retrieves all objects currently visible in this world region.
	 * @return a {@code Collection} of {@code WorldObject} instances.
	 */
	public Collection<WorldObject> getVisibleObjects()
	{
		return _visibleObjects;
	}
	
	/**
	 * Registers a {@code Door} with this region.
	 * @param door The {@code Door} to add.
	 */
	public synchronized void addDoor(Door door)
	{
		if (_doors == null)
		{
			_doors = ConcurrentHashMap.newKeySet();
		}
		
		_doors.add(door);
	}
	
	/**
	 * Removes a {@code Door} from this region.
	 * @param door The {@code Door} to remove.
	 */
	private void removeDoor(Door door)
	{
		final Set<Door> doors = _doors;
		if (doors != null)
		{
			doors.remove(door);
		}
	}
	
	/**
	 * Retrieves all doors located in this world region.
	 * @return A {@code Collection} of {@code Door} objects, empty when none are registered.
	 */
	public Collection<Door> getDoors()
	{
		final Set<Door> doors = _doors;
		return doors == null ? Collections.emptySet() : doors;
	}
	
	/**
	 * Registers a {@code Fence} with this region.
	 * @param fence The {@code Fence} to add.
	 */
	public synchronized void addFence(Fence fence)
	{
		if (_fences == null)
		{
			_fences = ConcurrentHashMap.newKeySet();
		}
		
		_fences.add(fence);
	}
	
	/**
	 * Removes a {@code Fence} from this region.
	 * @param fence The {@code Fence} to remove.
	 */
	private void removeFence(Fence fence)
	{
		final Set<Fence> fences = _fences;
		if (fences != null)
		{
			fences.remove(fence);
		}
	}
	
	/**
	 * Retrieves all fences located in this world region.
	 * @return a {@code Collection} of {@code Fence} objects, empty when none are registered.
	 */
	public Collection<Fence> getFences()
	{
		final Set<Fence> fences = _fences;
		return fences == null ? Collections.emptySet() : fences;
	}
	
	/**
	 * Retrieves the regions that are adjacent to this one.<br>
	 * These regions form the effective area of the current {@code WorldRegion}.<br>
	 * The array is built once on first access, creating every adjacent region that does not exist yet.<br>
	 * Adjacent regions are created without linking their own surroundings, to avoid cascading creation across the grid.
	 * @return an array of {@code WorldRegion} objects representing the surrounding areas.
	 */
	public WorldRegion[] getSurroundingRegions()
	{
		WorldRegion[] surroundingRegions = _surroundingRegions;
		if (surroundingRegions == null)
		{
			synchronized (this)
			{
				surroundingRegions = _surroundingRegions;
				if (surroundingRegions == null)
				{
					// This region is always first, to improve bulk operations when this region should be updated first.
					final List<WorldRegion> regionList = new ArrayList<>();
					regionList.add(this);
					for (int sx = _regionX - 1; sx <= (_regionX + 1); sx++)
					{
						for (int sy = _regionY - 1; sy <= (_regionY + 1); sy++)
						{
							if (((sx == _regionX) && (sy == _regionY)) || (sx < 0) || (sx >= World.REGIONS_X) || (sy < 0) || (sy >= World.REGIONS_Y))
							{
								continue;
							}
							
							final int index = (sx * (World.REGIONS_Y + 1)) + sy;
							WorldRegion region = World.getWorldRegions().get(index);
							if (region == null)
							{
								final WorldRegion newRegion = new WorldRegion(sx, sy);
								final WorldRegion existingRegion = World.getWorldRegions().compareAndExchange(index, null, newRegion);
								region = existingRegion == null ? newRegion : existingRegion;
							}
							
							regionList.add(region);
						}
					}
					
					surroundingRegions = regionList.toArray(new WorldRegion[regionList.size()]);
					_surroundingRegions = surroundingRegions;
				}
			}
		}
		
		return surroundingRegions;
	}
	
	/**
	 * Checks whether the given {@code WorldRegion} is adjacent to this one.<br>
	 * Two regions are adjacent when their coordinates differ by at most one on each axis.
	 * @param region The {@code WorldRegion} to check.
	 * @return {@code true} if the region is adjacent to this one, {@code false} if it is not or is {@code null}.
	 */
	public boolean isSurroundingRegion(WorldRegion region)
	{
		if (region == null)
		{
			return false;
		}
		
		return (Math.abs(_regionX - region._regionX) <= 1) && (Math.abs(_regionY - region._regionY) <= 1);
	}
	
	/**
	 * Retrieves the X coordinate of this region in the world grid.
	 * @return The {@code int} X coordinate.
	 */
	public int getRegionX()
	{
		return _regionX;
	}
	
	/**
	 * Retrieves the Y coordinate of this region in the world grid.
	 * @return The {@code int} Y coordinate.
	 */
	public int getRegionY()
	{
		return _regionY;
	}
	
	/**
	 * Returns this region's coordinates in {@code (x, y)} form.
	 * @return A string representation of this region's coordinates.
	 */
	@Override
	public String toString()
	{
		return "(" + _regionX + ", " + _regionY + ")";
	}
}
