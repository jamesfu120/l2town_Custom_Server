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
package org.l2jmobius.gameserver.geoengine;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel.MapMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.GeoEngineConfig;
import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.data.xml.FenceData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.templates.DoorTemplate;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.geoengine.regions.GeoRegion;
import org.l2jmobius.gameserver.geoengine.regions.Region;
import org.l2jmobius.gameserver.interfaces.ILocational;
import org.l2jmobius.gameserver.util.GeoUtils;

/**
 * Loads geodata and answers movement, height and line-of-sight queries for the game world.
 * @author Mobius
 */
public class GeoEngine
{
	private static final Logger LOGGER = Logger.getLogger(GeoEngine.class.getName());
	
	// Constants.
	public static final String FILE_NAME_FORMAT = "%d_%d.l2j";
	private static final int SPAWN_Z_DELTA_LIMIT = 100;
	private static final int WORLD_MIN_X = -655360;
	private static final int WORLD_MIN_Y = -589824;
	private static final int GEO_REGIONS_X = 32;
	private static final int GEO_REGIONS_Y = 32;
	private static final int GEO_REGIONS = GEO_REGIONS_X * GEO_REGIONS_Y;
	private static final int COORDINATE_SCALE = 16;
	private static final int COORDINATE_OFFSET = 8;
	private static final int SPAWN_HEIGHT_OFFSET = 20;
	
	// Region Management.
	private static final AtomicReferenceArray<Region> REGIONS = new AtomicReferenceArray<>(GEO_REGIONS);
	
	/**
	 * Loads every available geodata region from the configured path, disabling pathfinding when none are found.
	 */
	protected GeoEngine()
	{
		// Initially set all regions to Region.
		for (int i = 0; i < GEO_REGIONS; i++)
		{
			REGIONS.set(i, Region.INSTANCE);
		}
		
		int loadedRegions = 0;
		try
		{
			for (int regionX = World.TILE_X_MIN; regionX <= World.TILE_X_MAX; regionX++)
			{
				for (int regionY = World.TILE_Y_MIN; regionY <= World.TILE_Y_MAX; regionY++)
				{
					final Path geoFilePath = GeoEngineConfig.GEODATA_PATH.resolve(String.format(FILE_NAME_FORMAT, regionX, regionY));
					if (Files.exists(geoFilePath))
					{
						try
						{
							// LOGGER.info(getClass().getSimpleName() + ": Loading " + geoFilePath.getFileName() + "...");
							loadRegion(geoFilePath, regionX, regionY);
							loadedRegions++;
						}
						catch (Exception e)
						{
							LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to load " + geoFilePath.getFileName() + "!", e);
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Critical error during geodata initialization!", e);
			System.exit(1);
		}
		
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + loadedRegions + " regions.");
		
		// Avoid wrong configuration when no files are loaded.
		if ((loadedRegions == 0) && (GeoEngineConfig.PATHFINDING > 0))
		{
			GeoEngineConfig.PATHFINDING = 0;
			LOGGER.info(simpleName + ": Pathfinding is disabled.");
		}
	}
	
	/**
	 * Memory-maps a region file and stores it as a {@code Region}.
	 * @param filePath The path to the region file.
	 * @param regionX The region X tile.
	 * @param regionY The region Y tile.
	 * @throws IOException If the file cannot be read.
	 */
	private void loadRegion(Path filePath, int regionX, int regionY) throws IOException
	{
		final int regionOffset = (regionX * GEO_REGIONS_Y) + regionY;
		try (RandomAccessFile randomAccessFile = new RandomAccessFile(filePath.toFile(), "r"))
		{
			REGIONS.set(regionOffset, new GeoRegion(randomAccessFile.getChannel().map(MapMode.READ_ONLY, 0, randomAccessFile.length()).order(ByteOrder.LITTLE_ENDIAN)));
		}
	}
	
	/**
	 * Reloads a region's geodata from disk.
	 * @param regionX The region X tile.
	 * @param regionY The region Y tile.
	 * @return {@code true} if reloaded, {@code false} if the file is missing or an error occurs.
	 */
	public boolean reloadRegion(int regionX, int regionY)
	{
		final Path geoFilePath = GeoEngineConfig.GEODATA_PATH.resolve(String.format(FILE_NAME_FORMAT, regionX, regionY));
		if (!Files.exists(geoFilePath))
		{
			LOGGER.warning(getClass().getSimpleName() + ": Cannot reload, file not found for region " + regionX + "_" + regionY);
			return false;
		}
		
		final int regionOffset = (regionX * GEO_REGIONS_Y) + regionY;
		try
		{
			final Region region = REGIONS.get(regionOffset);
			if (region instanceof GeoRegion)
			{
				final ByteBuffer buffer = ByteBuffer.wrap(Files.readAllBytes(geoFilePath)).order(ByteOrder.LITTLE_ENDIAN);
				((GeoRegion) region).load(buffer);
				LOGGER.info(getClass().getSimpleName() + ": Reloaded region " + regionX + "_" + regionY + " from bytes.");
				return true;
			}
			
			// Not a real region? fallback load.
			loadRegion(geoFilePath, regionX, regionY);
			LOGGER.info(getClass().getSimpleName() + ": Replaced Region with new region " + regionX + "_" + regionY);
			return true;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to reload region " + regionX + "_" + regionY + "!", e);
			return false;
		}
	}
	
	/**
	 * Assigns a {@code Region} to the given region tile.
	 * @param regionX The region X tile.
	 * @param regionY The region Y tile.
	 * @param region The {@code Region} to assign.
	 */
	public void setRegion(int regionX, int regionY, GeoRegion region)
	{
		final int regionOffset = (regionX * GEO_REGIONS_Y) + regionY;
		REGIONS.set(regionOffset, region);
	}
	
	/**
	 * Retrieves the region covering the given geo coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @return The {@code Region} at the coordinate.
	 */
	public Region getRegion(int geoX, int geoY)
	{
		return REGIONS.get(((geoX / Region.REGION_CELLS_X) * GEO_REGIONS_Y) + (geoY / Region.REGION_CELLS_Y));
	}
	
	/**
	 * Checks whether geodata exists at the given geo coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @return {@code true} if geodata exists, {@code false} otherwise.
	 */
	public boolean hasGeoPos(int geoX, int geoY)
	{
		return getRegion(geoX, geoY).hasGeo();
	}
	
	/**
	 * Checks the NSWE passability at the given coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @param nswe The NSWE flags to check.
	 * @return {@code true} if every requested flag is set, {@code false} otherwise.
	 */
	public boolean checkNearestNswe(int geoX, int geoY, int worldZ, int nswe)
	{
		return getRegion(geoX, geoY).checkNearestNswe(geoX, geoY, worldZ, nswe);
	}
	
	/**
	 * Checks NSWE passability while forbidding diagonal moves that cut across blocked corners.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @param nswe The NSWE flags to check.
	 * @return {@code true} if the move is allowed, {@code false} otherwise.
	 */
	public boolean checkNearestNsweAntiCornerCut(int geoX, int geoY, int worldZ, int nswe)
	{
		boolean canMove = true;
		
		final Region region = getRegion(geoX, geoY);
		if ((nswe & Region.NSWE_NORTH_EAST) == Region.NSWE_NORTH_EAST)
		{
			canMove = region.checkNearestNswe(geoX, geoY - 1, worldZ, Region.NSWE_EAST) && region.checkNearestNswe(geoX + 1, geoY, worldZ, Region.NSWE_NORTH);
		}
		
		if (canMove && ((nswe & Region.NSWE_NORTH_WEST) == Region.NSWE_NORTH_WEST))
		{
			canMove = region.checkNearestNswe(geoX, geoY - 1, worldZ, Region.NSWE_WEST) && region.checkNearestNswe(geoX - 1, geoY, worldZ, Region.NSWE_NORTH);
		}
		
		if (canMove && ((nswe & Region.NSWE_SOUTH_EAST) == Region.NSWE_SOUTH_EAST))
		{
			canMove = region.checkNearestNswe(geoX, geoY + 1, worldZ, Region.NSWE_EAST) && region.checkNearestNswe(geoX + 1, geoY, worldZ, Region.NSWE_SOUTH);
		}
		
		if (canMove && ((nswe & Region.NSWE_SOUTH_WEST) == Region.NSWE_SOUTH_WEST))
		{
			canMove = region.checkNearestNswe(geoX, geoY + 1, worldZ, Region.NSWE_WEST) && region.checkNearestNswe(geoX - 1, geoY, worldZ, Region.NSWE_SOUTH);
		}
		
		return canMove && region.checkNearestNswe(geoX, geoY, worldZ, nswe);
	}
	
	/**
	 * Sets the given NSWE flags at the coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @param nswe The NSWE flags to set.
	 */
	public void setNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		getRegion(geoX, geoY).setNearestNswe(geoX, geoY, worldZ, nswe);
	}
	
	/**
	 * Clears the given NSWE flags at the coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @param nswe The NSWE flags to unset.
	 */
	public void unsetNearestNswe(int geoX, int geoY, int worldZ, byte nswe)
	{
		getRegion(geoX, geoY).unsetNearestNswe(geoX, geoY, worldZ, nswe);
	}
	
	/**
	 * Retrieves the nearest geodata height to {@code worldZ} at the coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @return The nearest Z as an {@code int}.
	 */
	public int getNearestZ(int geoX, int geoY, int worldZ)
	{
		return getRegion(geoX, geoY).getNearestZ(geoX, geoY, worldZ);
	}
	
	/**
	 * Retrieves the next geodata height at or below {@code worldZ} at the coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @return The resulting Z as an {@code int}.
	 */
	public int getNextLowerZ(int geoX, int geoY, int worldZ)
	{
		return getRegion(geoX, geoY).getNextLowerZ(geoX, geoY, worldZ);
	}
	
	/**
	 * Retrieves the next geodata height at or above {@code worldZ} at the coordinate.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @return The resulting Z as an {@code int}.
	 */
	public int getNextHigherZ(int geoX, int geoY, int worldZ)
	{
		return getRegion(geoX, geoY).getNextHigherZ(geoX, geoY, worldZ);
	}
	
	/**
	 * Converts a world X coordinate to a geo X coordinate.
	 * @param worldX The world X coordinate.
	 * @return The geo X coordinate as an {@code int}.
	 */
	public static int getGeoX(int worldX)
	{
		return (worldX - WORLD_MIN_X) / COORDINATE_SCALE;
	}
	
	/**
	 * Converts a world Y coordinate to a geo Y coordinate.
	 * @param worldY The world Y coordinate.
	 * @return The geo Y coordinate as an {@code int}.
	 */
	public static int getGeoY(int worldY)
	{
		return (worldY - WORLD_MIN_Y) / COORDINATE_SCALE;
	}
	
	/**
	 * Converts a geo X coordinate to its world X coordinate.
	 * @param geoX The geo X coordinate.
	 * @return The world X coordinate as an {@code int}.
	 */
	public static int getWorldX(int geoX)
	{
		return (geoX * COORDINATE_SCALE) + WORLD_MIN_X + COORDINATE_OFFSET;
	}
	
	/**
	 * Converts a geo Y coordinate to its world Y coordinate.
	 * @param geoY The geo Y coordinate.
	 * @return The world Y coordinate as an {@code int}.
	 */
	public static int getWorldY(int geoY)
	{
		return (geoY * COORDINATE_SCALE) + WORLD_MIN_Y + COORDINATE_OFFSET;
	}
	
	/**
	 * Retrieves the geodata height at the given world position, picking the ground layer like retail.
	 * @param x The world X coordinate.
	 * @param y The world Y coordinate.
	 * @param z The world Z coordinate.
	 * @return The height as an {@code int}.
	 */
	public int getHeight(int x, int y, int z)
	{
		final int geoX = getGeoX(x);
		final int geoY = getGeoY(y);
		return getGroundZ(geoX, geoY, z);
	}
	
	/**
	 * Calculates a safe spawn height near the given world position, falling back to {@code z} where there is no geodata.
	 * @param x The world X coordinate.
	 * @param y The world Y coordinate.
	 * @param z The world Z coordinate.
	 * @return The spawn height as an {@code int}.
	 */
	public int getSpawnHeight(int x, int y, int z)
	{
		final int geoX = getGeoX(x);
		final int geoY = getGeoY(y);
		
		if (!hasGeoPos(geoX, geoY))
		{
			return z;
		}
		
		final int nextLowerZ = getNextLowerZ(geoX, geoY, z + SPAWN_HEIGHT_OFFSET);
		return Math.abs(nextLowerZ - z) <= SPAWN_Z_DELTA_LIMIT ? nextLowerZ : z;
	}
	
	/**
	 * Calculates a safe spawn height for the given {@code Location}.
	 * @param location The {@code Location} to check.
	 * @return The spawn height as an {@code int}.
	 */
	public int getSpawnHeight(Location location)
	{
		return getSpawnHeight(location.getX(), location.getY(), location.getZ());
	}
	
	/**
	 * Checks whether the creature has line of sight to the target, with artefacts always visible.
	 * @param creature The observing {@code WorldObject}.
	 * @param target The target {@code WorldObject}.
	 * @return {@code true} if the target is visible, {@code false} otherwise.
	 */
	public boolean canSeeTarget(WorldObject creature, WorldObject target)
	{
		if (target == null)
		{
			return false;
		}
		
		if (target.isArtefact())
		{
			return true;
		}
		
		if (target.isDoor())
		{
			final Door door = target.asDoor();
			final DoorTemplate doorTemplate = door.getTemplate();
			final int[] nodeX = doorTemplate.getNodeX();
			final int[] nodeY = doorTemplate.getNodeY();
			final int middleX = (nodeX[0] + nodeX[1] + nodeX[2] + nodeX[3]) / 4;
			final int middleY = (nodeY[0] + nodeY[1] + nodeY[2] + nodeY[3]) / 4;
			final int bottomZ = door.getZMin() + (door.getHeight() / 4);
			return canSeeTarget(creature.getX(), creature.getY(), creature.getZ(), middleX, middleY, bottomZ);
		}
		
		return canSeeTarget(creature.getX(), creature.getY(), creature.getZ(), creature.getInstanceWorld(), target.getX(), target.getY(), target.getZ(), target.getInstanceWorld());
	}
	
	/**
	 * Checks whether the creature has line of sight to the given position.
	 * @param creature The observing {@code WorldObject}.
	 * @param worldPosition The target {@code ILocational} position.
	 * @return {@code true} if the position is visible, {@code false} otherwise.
	 */
	public boolean canSeeTarget(WorldObject creature, ILocational worldPosition)
	{
		return canSeeTarget(creature.getX(), creature.getY(), creature.getZ(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), creature.getInstanceWorld());
	}
	
	/**
	 * Checks line of sight between two points, requiring both to share the same instance.
	 * @param x The observer world X coordinate.
	 * @param y The observer world Y coordinate.
	 * @param z The observer world Z coordinate.
	 * @param instance The observer {@code Instance}.
	 * @param targetX The target world X coordinate.
	 * @param targetY The target world Y coordinate.
	 * @param targetZ The target world Z coordinate.
	 * @param targetInstance The target {@code Instance}.
	 * @return {@code true} if the target is visible, {@code false} otherwise.
	 */
	public boolean canSeeTarget(int x, int y, int z, Instance instance, int targetX, int targetY, int targetZ, Instance targetInstance)
	{
		return (instance == targetInstance) && canSeeTarget(x, y, z, targetX, targetY, targetZ, instance);
	}
	
	/**
	 * Checks line of sight between two points, blocked by doors, fences or terrain.
	 * @param x The observer world X coordinate.
	 * @param y The observer world Y coordinate.
	 * @param z The observer world Z coordinate.
	 * @param targetX The target world X coordinate.
	 * @param targetY The target world Y coordinate.
	 * @param targetZ The target world Z coordinate.
	 * @param instance The {@code Instance} to check within.
	 * @return {@code true} if the target is visible, {@code false} otherwise.
	 */
	public boolean canSeeTarget(int x, int y, int z, int targetX, int targetY, int targetZ, Instance instance)
	{
		// Door checks.
		if (DoorData.getInstance().checkIfDoorsBetween(x, y, z, targetX, targetY, targetZ, instance, true))
		{
			return false;
		}
		
		// Fence checks.
		if (FenceData.getInstance().checkIfFenceBetween(x, y, z, targetX, targetY, targetZ, instance))
		{
			return false;
		}
		
		return canSeeTarget(x, y, z, targetX, targetY, targetZ);
	}
	
	/**
	 * Checks terrain line of sight between two points like retail.<br>
	 * Both ends are raised to eye level under the ceiling, a probe 64 units from the higher end toward the lower end and 16 above it must see the higher end and the lower end in both directions.
	 * @param x The observer world X coordinate.
	 * @param y The observer world Y coordinate.
	 * @param z The observer world Z coordinate.
	 * @param targetX The target world X coordinate.
	 * @param targetY The target world Y coordinate.
	 * @param targetZ The target world Z coordinate.
	 * @return {@code true} if the target is visible, {@code false} otherwise.
	 */
	public boolean canSeeTarget(int x, int y, int z, int targetX, int targetY, int targetZ)
	{
		final boolean observerIsUpper = targetZ < z;
		final int upperX = observerIsUpper ? x : targetX;
		final int upperY = observerIsUpper ? y : targetY;
		final int upperZ = observerIsUpper ? z : targetZ;
		final int lowerX = observerIsUpper ? targetX : x;
		final int lowerY = observerIsUpper ? targetY : y;
		final int lowerZ = observerIsUpper ? targetZ : z;
		final double offsetX = lowerX - upperX;
		final double offsetY = lowerY - upperY;
		final double offsetZ = lowerZ - upperZ;
		if (((offsetX * offsetX) + (offsetY * offsetY) + (offsetZ * offsetZ)) < 0.5)
		{
			return true;
		}
		
		final double horizontal = Math.sqrt((offsetX * offsetX) + (offsetY * offsetY));
		final double probeRatio = horizontal > 0 ? Math.min(64, horizontal) / horizontal : 0;
		final double upperEyeZ = getVerticalLimit(upperX, upperY, upperZ);
		final double lowerEyeZ = getVerticalLimit(lowerX, lowerY, lowerZ);
		final double probeX = upperX + (offsetX * probeRatio);
		final double probeY = upperY + (offsetY * probeRatio);
		final double probeZ = upperEyeZ + 16;
		return checkSightLine(probeX, probeY, probeZ, upperX, upperY, upperEyeZ) && checkSightLine(upperX, upperY, upperEyeZ, probeX, probeY, probeZ) && checkSightLine(probeX, probeY, probeZ, lowerX, lowerY, lowerEyeZ) && checkSightLine(lowerX, lowerY, lowerEyeZ, probeX, probeY, probeZ);
	}
	
	/**
	 * Computes the eye height of a position like retail: 40 above it, kept 5 under a layer above in multilayer blocks and never under the ground.
	 * @param x The world X coordinate.
	 * @param y The world Y coordinate.
	 * @param z The world Z coordinate.
	 * @return The eye height as a {@code double}.
	 */
	private double getVerticalLimit(int x, int y, int z)
	{
		final int geoX = getGeoX(x);
		final int geoY = getGeoY(y);
		final Region region = getRegion(geoX, geoY);
		if (!region.isMultilayer(geoX, geoY))
		{
			return z + 40;
		}
		
		final int ceilingZ = region.getUpperZ(geoX, geoY, z + 1);
		if (ceilingZ == Integer.MAX_VALUE)
		{
			return z + 40;
		}
		
		return Math.max(Math.min(ceilingZ - 5, z + 40), region.getBaseZ(geoX, geoY, z));
	}
	
	/**
	 * Steps a sight line through the geodata cells like retail, top down.<br>
	 * Every cell must not hide the line under its ground, and every step must reach the next cell on sight, diagonals through either neighbour.
	 * @param fromX The start world X coordinate.
	 * @param fromY The start world Y coordinate.
	 * @param fromZ The start height.
	 * @param toX The end world X coordinate.
	 * @param toY The end world Y coordinate.
	 * @param toZ The end height.
	 * @return {@code true} if the line is clear, {@code false} otherwise.
	 */
	private boolean checkSightLine(double fromX, double fromY, double fromZ, double toX, double toY, double toZ)
	{
		final double deltaX = toX - fromX;
		final double deltaY = toY - fromY;
		final double deltaZ = toZ - fromZ;
		if (((deltaX * deltaX) + (deltaY * deltaY) + (deltaZ * deltaZ)) < 0.5)
		{
			return true;
		}
		
		int geoX = getGeoX((int) fromX);
		int geoY = getGeoY((int) fromY);
		final int targetGeoX = getGeoX((int) toX);
		final int targetGeoY = getGeoY((int) toY);
		final int stepX = geoX < targetGeoX ? 1 : -1;
		final int stepY = geoY < targetGeoY ? 1 : -1;
		final int distanceX = Math.abs(targetGeoX - geoX);
		final int distanceY = Math.abs(targetGeoY - geoY);
		final boolean xDominant = distanceY <= distanceX;
		final int major = xDominant ? distanceX : distanceY;
		final int minor = xDominant ? distanceY : distanceX;
		final double stepZ = major > 0 ? deltaZ / major : deltaZ;
		final double collisionDistance = Math.abs(stepZ);
		double sightZ = fromZ;
		if (major == 0)
		{
			return !isUnderGround(geoX, geoY, sightZ, collisionDistance);
		}
		
		int error = (minor * 2) - major;
		int cellZ = getBaseZ(geoX, geoY, (int) fromZ);
		for (int i = 0; i < major; i++)
		{
			if (isUnderGround(geoX, geoY, sightZ, collisionDistance))
			{
				return false;
			}
			
			int nextZ;
			if (error < 1)
			{
				if (xDominant)
				{
					nextZ = getNextSightZ(geoX, geoY, cellZ, geoX + stepX, geoY, (int) sightZ);
					geoX += stepX;
				}
				else
				{
					nextZ = getNextSightZ(geoX, geoY, cellZ, geoX, geoY + stepY, (int) sightZ);
					geoY += stepY;
				}
				
				if (nextZ == Integer.MIN_VALUE)
				{
					return false;
				}
				
				error += minor * 2;
			}
			else
			{
				final int middleXZ = getNextSightZ(geoX, geoY, cellZ, geoX + stepX, geoY, (int) sightZ);
				nextZ = middleXZ == Integer.MIN_VALUE ? Integer.MIN_VALUE : getNextSightZ(geoX + stepX, geoY, middleXZ, geoX + stepX, geoY + stepY, (int) sightZ);
				if (nextZ == Integer.MIN_VALUE)
				{
					final int middleYZ = getNextSightZ(geoX, geoY, cellZ, geoX, geoY + stepY, (int) sightZ);
					if (middleYZ == Integer.MIN_VALUE)
					{
						return false;
					}
					
					nextZ = getNextSightZ(geoX, geoY + stepY, middleYZ, geoX + stepX, geoY + stepY, (int) sightZ);
					if (nextZ == Integer.MIN_VALUE)
					{
						return false;
					}
				}
				
				geoX += stepX;
				geoY += stepY;
				error += (minor - major) * 2;
			}
			
			cellZ = nextZ;
			sightZ += stepZ;
		}
		
		return true;
	}
	
	/**
	 * Checks whether a sight line runs under the ground of a cell, the ground taken one vertical step further like retail.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param sightZ The sight line height.
	 * @param distance The vertical step of the line.
	 * @return {@code true} if the line is under the ground, {@code false} otherwise.
	 */
	private boolean isUnderGround(int geoX, int geoY, double sightZ, double distance)
	{
		if ((distance <= 0) || !hasGeoPos(geoX, geoY))
		{
			return false;
		}
		
		final int z = (int) sightZ;
		return z < getBaseZ(geoX, geoY, z + (int) distance);
	}
	
	/**
	 * Computes the cell reached by a horizontal sight step like retail.<br>
	 * An open side gives the base layer at the sight height, a closed side a layer up to 32 above it, else a base layer under the sight line from which stepping back reaches the current cell.
	 * @param fromX The current geo X coordinate.
	 * @param fromY The current geo Y coordinate.
	 * @param fromZ The current cell height.
	 * @param toX The next geo X coordinate.
	 * @param toY The next geo Y coordinate.
	 * @param sightZ The sight line height.
	 * @return The next cell height, or {@link Integer#MIN_VALUE} when the sight is blocked.
	 */
	private int getNextSightZ(int fromX, int fromY, int fromZ, int toX, int toY, int sightZ)
	{
		final int nextZ = getNextCellZ(fromX, fromY, fromZ, toX, toY, sightZ);
		if (nextZ != Integer.MIN_VALUE)
		{
			return nextZ;
		}
		
		final int baseZ = getBaseZ(toX, toY, sightZ);
		if (sightZ < baseZ)
		{
			return Integer.MIN_VALUE;
		}
		
		return getNextCellZ(toX, toY, baseZ, fromX, fromY, baseZ) == fromZ ? baseZ : Integer.MIN_VALUE;
	}
	
	/**
	 * Computes the next cell like the retail jumpable step: the base layer when the side is open, else a layer at most 32 above.
	 * @param fromX The current geo X coordinate.
	 * @param fromY The current geo Y coordinate.
	 * @param fromZ The current cell height.
	 * @param toX The next geo X coordinate.
	 * @param toY The next geo Y coordinate.
	 * @param z The height the next cell is looked up from.
	 * @return The next cell height, or {@link Integer#MIN_VALUE} when there is none.
	 */
	private int getNextCellZ(int fromX, int fromY, int fromZ, int toX, int toY, int z)
	{
		if (checkNearestNswe(fromX, fromY, fromZ, GeoUtils.computeNswe(fromX, fromY, toX, toY)))
		{
			return getBaseZ(toX, toY, z);
		}
		
		final int upperZ = getRegion(toX, toY).getUpperZ(toX, toY, z);
		return (upperZ != Integer.MAX_VALUE) && (upperZ <= (z + 32)) ? upperZ : Integer.MIN_VALUE;
	}
	
	/**
	 * Retrieves the retail base layer of a geo cell.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @return The base layer height as an {@code int}.
	 */
	private int getBaseZ(int geoX, int geoY, int worldZ)
	{
		return getRegion(geoX, geoY).getBaseZ(geoX, geoY, worldZ);
	}
	
	/**
	 * Walks a straight move like retail: 16 unit steps along the line, steps of 2 once under 16 remain, every cell change checked with {@link #getNextGroundZ}.
	 * @param x The start world X coordinate.
	 * @param y The start world Y coordinate.
	 * @param z The start ground Z.
	 * @param targetX The target world X coordinate.
	 * @param targetY The target world Y coordinate.
	 * @return The destination at the reached ground height, or the last valid position when a step is blocked.
	 */
	private Location moveStraight(int x, int y, int z, int targetX, int targetY)
	{
		final double distance = Math.hypot(targetX - x, targetY - y);
		if (distance < 0.001)
		{
			return new Location(targetX, targetY, z);
		}
		
		double stepX = ((targetX - x) / distance) * 16;
		double stepY = ((targetY - y) / distance) * 16;
		double stepSquared = (stepX * stepX) + (stepY * stepY);
		double currentX = x;
		double currentY = y;
		int currentZ = z;
		int geoX = getGeoX(x);
		int geoY = getGeoY(y);
		double travelled = 0;
		boolean reducedStep = false;
		boolean reached = false;
		while ((travelled < distance) && !reached)
		{
			if (!reducedStep && ((distance - travelled) < 16))
			{
				reducedStep = true;
				stepX *= 0.125;
				stepY *= 0.125;
				stepSquared = (stepX * stepX) + (stepY * stepY);
			}
			
			double candidateX = currentX + stepX;
			double candidateY = currentY + stepY;
			final double remainingX = targetX - currentX;
			final double remainingY = targetY - currentY;
			final double remainingSquared = (remainingX * remainingX) + (remainingY * remainingY);
			if (stepSquared > remainingSquared)
			{
				candidateX = targetX;
				candidateY = targetY;
				stepSquared = remainingSquared;
				reached = true;
			}
			
			final int nextGeoX = getGeoX((int) candidateX);
			final int nextGeoY = getGeoY((int) candidateY);
			if ((nextGeoX != geoX) || (nextGeoY != geoY))
			{
				final int nextZ = getNextGroundZ(geoX, geoY, currentZ, nextGeoX, nextGeoY);
				if (nextZ == Integer.MIN_VALUE)
				{
					return new Location((int) currentX, (int) currentY, currentZ);
				}
				
				currentZ = nextZ;
				geoX = nextGeoX;
				geoY = nextGeoY;
			}
			
			travelled += Math.sqrt(stepSquared);
			currentX = candidateX;
			currentY = candidateY;
		}
		
		return new Location(targetX, targetY, currentZ);
	}
	
	/**
	 * Computes the ground Z of the next cell on a straight move like retail.<br>
	 * A side step needs the current cell's NSWE flag toward the next cell, a diagonal step must pass x then y and y then x, and the next cell's ground is picked at the current height.
	 * @param fromX The current geo X coordinate.
	 * @param fromY The current geo Y coordinate.
	 * @param fromZ The current ground Z.
	 * @param toX The next geo X coordinate.
	 * @param toY The next geo Y coordinate.
	 * @return The next ground Z, or {@link Integer#MIN_VALUE} when the step is blocked.
	 */
	private int getNextGroundZ(int fromX, int fromY, int fromZ, int toX, int toY)
	{
		if ((fromY == toY) || (fromX == toX))
		{
			return checkNearestNswe(fromX, fromY, fromZ, GeoUtils.computeNswe(fromX, fromY, toX, toY)) ? getBaseZ(toX, toY, fromZ) : Integer.MIN_VALUE;
		}
		
		final int nsweX = GeoUtils.computeNswe(fromX, fromY, toX, fromY);
		final int nsweY = GeoUtils.computeNswe(fromX, fromY, fromX, toY);
		if (!checkNearestNswe(fromX, fromY, fromZ, nsweX) || !checkNearestNswe(fromX, fromY, fromZ, nsweY))
		{
			return Integer.MIN_VALUE;
		}
		
		final int middleXZ = getBaseZ(toX, fromY, fromZ);
		final int middleYZ = getBaseZ(fromX, toY, fromZ);
		if (!checkNearestNswe(toX, fromY, middleXZ, nsweY) || !checkNearestNswe(fromX, toY, middleYZ, nsweX))
		{
			return Integer.MIN_VALUE;
		}
		
		return getBaseZ(toX, toY, middleYZ);
	}
	
	/**
	 * Retrieves the ground height of a geo cell, picking the layer like retail.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param worldZ The world Z coordinate.
	 * @return The ground height as an {@code int}.
	 */
	private int getGroundZ(int geoX, int geoY, int worldZ)
	{
		return getRegion(geoX, geoY).getGroundZ(geoX, geoY, worldZ);
	}
	
	/**
	 * Retrieves the furthest reachable {@code Location} from the origin toward the destination.
	 * @param origin The starting {@code ILocational}.
	 * @param destination The target {@code ILocational}.
	 * @return The furthest reachable {@code Location}.
	 */
	public Location getValidLocation(ILocational origin, ILocational destination)
	{
		return getValidLocation(origin.getX(), origin.getY(), origin.getZ(), destination.getX(), destination.getY(), destination.getZ(), null);
	}
	
	/**
	 * Retrieves the furthest reachable {@code Location} toward the target, stopping at doors, fences or walls.
	 * @param x The start world X coordinate.
	 * @param y The start world Y coordinate.
	 * @param z The start world Z coordinate.
	 * @param targetX The target world X coordinate.
	 * @param targetY The target world Y coordinate.
	 * @param targetZ The target world Z coordinate.
	 * @param instance The {@code Instance} to move within.
	 * @return The furthest reachable {@code Location}.
	 */
	public Location getValidLocation(int x, int y, int z, int targetX, int targetY, int targetZ, Instance instance)
	{
		final int geoX = getGeoX(x);
		final int geoY = getGeoY(y);
		final int nearestFromZ = getBaseZ(geoX, geoY, z);
		final int targetGeoX = getGeoX(targetX);
		final int targetGeoY = getGeoY(targetY);
		final int nearestToZ = getBaseZ(targetGeoX, targetGeoY, targetZ);
		
		// Door checks.
		if (DoorData.getInstance().checkIfDoorsBetween(x, y, nearestFromZ, targetX, targetY, nearestToZ, instance, false))
		{
			return new Location(x, y, getHeight(x, y, nearestFromZ));
		}
		
		// Fence checks.
		if (FenceData.getInstance().checkIfFenceBetween(x, y, nearestFromZ, targetX, targetY, nearestToZ, instance))
		{
			return new Location(x, y, getHeight(x, y, nearestFromZ));
		}
		
		final Location reached = moveStraight(x, y, nearestFromZ, targetX, targetY);
		
		// Retail: the move ends on the destination at the ground height reached, or where a step is blocked.
		return ((reached.getX() == targetX) && (reached.getY() == targetY) && !hasGeoPos(targetGeoX, targetGeoY)) ? new Location(targetX, targetY, nearestToZ) : reached;
	}
	
	/**
	 * Checks whether a straight move between two points is unobstructed by doors, fences, walls or corner cuts.
	 * @param fromX The start world X coordinate.
	 * @param fromY The start world Y coordinate.
	 * @param fromZ The start world Z coordinate.
	 * @param toX The target world X coordinate.
	 * @param toY The target world Y coordinate.
	 * @param toZ The target world Z coordinate.
	 * @param instance The {@code Instance} to move within.
	 * @return {@code true} if the move is unobstructed, {@code false} otherwise.
	 */
	public boolean canMoveToTarget(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, Instance instance)
	{
		final int geoX = getGeoX(fromX);
		final int geoY = getGeoY(fromY);
		final int nearestFromZ = getBaseZ(geoX, geoY, fromZ);
		final int targetGeoX = getGeoX(toX);
		final int targetGeoY = getGeoY(toY);
		final int nearestToZ = getBaseZ(targetGeoX, targetGeoY, toZ);
		
		// Door checks.
		if (DoorData.getInstance().checkIfDoorsBetween(fromX, fromY, nearestFromZ, toX, toY, nearestToZ, instance, false))
		{
			return false;
		}
		
		// Fence checks.
		if (FenceData.getInstance().checkIfFenceBetween(fromX, fromY, nearestFromZ, toX, toY, nearestToZ, instance))
		{
			return false;
		}
		
		return reachesStraight(fromX, fromY, nearestFromZ, toX, toY, toZ, targetGeoX, targetGeoY);
	}
	
	/**
	 * Checks whether a straight move between two points is unobstructed by the geodata alone, without doors and fences.
	 * @param fromX The start world X coordinate.
	 * @param fromY The start world Y coordinate.
	 * @param fromZ The start world Z coordinate.
	 * @param toX The target world X coordinate.
	 * @param toY The target world Y coordinate.
	 * @param toZ The target world Z coordinate.
	 * @return {@code true} if the move is unobstructed, {@code false} otherwise.
	 */
	public boolean canMoveStraight(int fromX, int fromY, int fromZ, int toX, int toY, int toZ)
	{
		return reachesStraight(fromX, fromY, getBaseZ(getGeoX(fromX), getGeoY(fromY), fromZ), toX, toY, toZ, getGeoX(toX), getGeoY(toY));
	}
	
	/**
	 * Walks a straight move from a base height and checks it reaches the target.
	 * @param fromX The start world X coordinate.
	 * @param fromY The start world Y coordinate.
	 * @param baseFromZ The start base Z coordinate.
	 * @param toX The target world X coordinate.
	 * @param toY The target world Y coordinate.
	 * @param toZ The target world Z coordinate.
	 * @param targetGeoX The target geo X coordinate.
	 * @param targetGeoY The target geo Y coordinate.
	 * @return {@code true} if the move reaches the target, {@code false} otherwise.
	 */
	private boolean reachesStraight(int fromX, int fromY, int baseFromZ, int toX, int toY, int toZ, int targetGeoX, int targetGeoY)
	{
		final Location reached = moveStraight(fromX, fromY, baseFromZ, toX, toY);
		
		// Retail: the move must reach the destination and end within 48 of its height.
		return (reached.getX() == toX) && (reached.getY() == toY) && (!hasGeoPos(targetGeoX, targetGeoY) || (Math.abs(reached.getZ() - toZ) <= 48));
	}
	
	/**
	 * Checks whether a straight move from the given location to the target coordinate is unobstructed.
	 * @param from The starting {@code ILocational}.
	 * @param toX The target world X coordinate.
	 * @param toY The target world Y coordinate.
	 * @param toZ The target world Z coordinate.
	 * @return {@code true} if the move is unobstructed, {@code false} otherwise.
	 */
	public boolean canMoveToTarget(ILocational from, int toX, int toY, int toZ)
	{
		return canMoveToTarget(from.getX(), from.getY(), from.getZ(), toX, toY, toZ, null);
	}
	
	/**
	 * Checks whether a straight move between the two locations is unobstructed.
	 * @param from The starting {@code ILocational}.
	 * @param to The target {@code ILocational}.
	 * @return {@code true} if the move is unobstructed, {@code false} otherwise.
	 */
	public boolean canMoveToTarget(ILocational from, ILocational to)
	{
		return canMoveToTarget(from, to.getX(), to.getY(), to.getZ());
	}
	
	/**
	 * Checks whether geodata exists at the given world position.
	 * @param x The world X coordinate.
	 * @param y The world Y coordinate.
	 * @return {@code true} if geodata exists, {@code false} otherwise.
	 */
	public boolean hasGeo(int x, int y)
	{
		return hasGeoPos(getGeoX(x), getGeoY(y));
	}
	
	/**
	 * Checks whether every direction is blocked at the coordinate; always {@code false} when pathfinding is disabled.
	 * @param geoX The geo X coordinate.
	 * @param geoY The geo Y coordinate.
	 * @param geoZ The geo Z coordinate.
	 * @return {@code true} if fully blocked, {@code false} otherwise.
	 */
	public boolean isCompletelyBlocked(int geoX, int geoY, int geoZ)
	{
		if (GeoEngineConfig.PATHFINDING < 1)
		{
			return false;
		}
		
		final Region region = getRegion(geoX, geoY);
		if (region != null)
		{
			return region.hasGeo() && !region.checkNearestNswe(geoX, geoY, geoZ, Region.NSWE_NORTH) && !region.checkNearestNswe(geoX, geoY, geoZ, Region.NSWE_SOUTH) && !region.checkNearestNswe(geoX, geoY, geoZ, Region.NSWE_EAST) && !region.checkNearestNswe(geoX, geoY, geoZ, Region.NSWE_WEST);
		}
		
		return true;
	}
	
	/**
	 * Retrieves the singleton {@code GeoEngine} instance.
	 * @return The single {@code GeoEngine} instance.
	 */
	public static GeoEngine getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final GeoEngine INSTANCE = new GeoEngine();
	}
}
