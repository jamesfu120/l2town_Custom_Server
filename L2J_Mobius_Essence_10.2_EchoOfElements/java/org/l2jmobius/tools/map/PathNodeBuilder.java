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
import java.nio.channels.FileChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.l2jmobius.gameserver.config.GeoEngineConfig;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.geoengine.regions.Region;

/**
 * Builds the world.pn pathnode network from the .l2j regions of a folder.<br>
 * Open ground gets one node per 256 x 256 section, ground near walls and obstacles is split down to 64 x 64 squares, every floor gets its own nodes, where two neighbouring nodes cannot join in a straight line a chain of nodes one cell apart follows the walkable route between them like retail, and each node links to the nearest node it can reach in a straight line in each of 8 directions.<br>
 * File layout, little endian: "PN", region count (short), node count (int), region X and Y bytes per region, the first node index of every section (int) for each region plus a closing node count, then 20 bytes per node: x and y inside the section (unsigned bytes), z (short) and 8 links (short, 0xFFFF for none).<br>
 * A link holds the section offset (dx + 2) * 5 + (dy + 2) in its high 5 bits and the node index inside that section in its low 11 bits.
 * @author Mobius
 */
public class PathNodeBuilder
{
	public static final String FILE_NAME = "world.pn";
	
	private static final Pattern REGION_FILE = Pattern.compile("(\\d+)_(\\d+)\\.l2j");
	private static final int SECTION_CELLS = 16;
	private static final int REGION_SECTIONS = Region.REGION_CELLS_X / SECTION_CELLS;
	private static final int SECTIONS = REGION_SECTIONS * REGION_SECTIONS;
	private static final int PARTIAL_SQUARE = 4;
	private static final int MAX_LAYERS = 64;
	private static final int LINK_SECTIONS = 2;
	private static final int LINK_TRIES = 4;
	private static final int MAX_SECTION_NODES = 2048;
	private static final int INITIAL_REGION_NODES = 1 << 16;
	private static final short NO_LINK = (short) 0xFFFF;
	private static final int NODE_BYTES = 20;
	private static final int STRIPS = 16; // Slices of a region worked on side by side, so a few regions still use every core.
	private static final int STRIP_SECTIONS = SECTIONS / STRIPS;
	private static final int[][] STEPS =
	{
		{
			1,
			0
		},
		{
			-1,
			0
		},
		{
			0,
			1
		},
		{
			0,
			-1
		}
	};
	private static final int[][] FORWARD_STEPS =
	{
		{
			1,
			0
		},
		{
			0,
			1
		}
	};
	
	private static final ThreadLocal<RouteScratch[]> ROUTE_SCRATCHES = ThreadLocal.withInitial(() ->
	{
		final RouteScratch[] scratches = new RouteScratch[STEPS.length];
		for (int s = 0; s < STEPS.length; s++)
		{
			scratches[s] = new RouteScratch();
		}
		
		return scratches;
	});
	
	private static boolean _engineLoaded = false;
	
	/**
	 * The nodes of one region, ordered by section.
	 */
	private static class RegionNodes
	{
		final int regionX;
		final int regionY;
		final int[] sectionStart = new int[SECTIONS + 1];
		byte[] cells;
		short[] heights;
		short[] links;
		int count;
		
		RegionNodes(int regionX, int regionY)
		{
			this.regionX = regionX;
			this.regionY = regionY;
		}
	}
	
	/**
	 * The nodes of one strip of sections, before the strips of a region are joined.
	 */
	private static class StripNodes
	{
		final int[] sectionCounts = new int[STRIP_SECTIONS];
		byte[] cells;
		short[] heights;
		int count;
	}
	
	/**
	 * Builds world.pn from every .l2j region of the folder and writes it into the same folder.
	 * @param geodataFolder the folder with the .l2j regions, world.pn is written there
	 * @param stopRequested polled between regions to stop the run
	 * @param logger receives progress lines
	 * @return the number of nodes written
	 * @throws IOException when the folder cannot be read or world.pn cannot be written
	 */
	public static int generate(Path geodataFolder, BooleanSupplier stopRequested, Consumer<String> logger) throws IOException
	{
		final List<int[]> regions = new ArrayList<>();
		try (DirectoryStream<Path> files = Files.newDirectoryStream(geodataFolder))
		{
			for (Path file : files)
			{
				final Matcher matcher = REGION_FILE.matcher(file.getFileName().toString());
				if (matcher.matches())
				{
					regions.add(new int[]
					{
						Integer.parseInt(matcher.group(1)),
						Integer.parseInt(matcher.group(2))
					});
				}
			}
		}
		
		if (regions.isEmpty())
		{
			throw new IOException("No .l2j regions found in " + geodataFolder + ".");
		}
		
		regions.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
		final GeoEngine engine = loadEngine(geodataFolder, regions);
		logger.accept("Pathnode: placing nodes in " + regions.size() + " regions.");
		final Map<Integer, RegionNodes> byRegion = new HashMap<>();
		final List<RegionNodes> ordered = new ArrayList<>();
		for (int[] region : regions)
		{
			final RegionNodes nodes = new RegionNodes(region[0], region[1]);
			byRegion.put(key(region[0], region[1]), nodes);
			ordered.add(nodes);
		}
		
		final int regionCount = ordered.size();
		final AtomicInteger done = new AtomicInteger();
		final ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
		try
		{
			final StripNodes[][] strips = new StripNodes[regionCount][STRIPS];
			final List<Future<?>> placing = new ArrayList<>(regionCount * STRIPS);
			for (int r = 0; r < regionCount; r++)
			{
				final RegionNodes nodes = ordered.get(r);
				final StripNodes[] regionStrips = strips[r];
				for (int s = 0; s < STRIPS; s++)
				{
					final int strip = s;
					placing.add(executor.submit(() ->
					{
						checkStop(stopRequested);
						regionStrips[strip] = placeNodes(engine, nodes, strip * STRIP_SECTIONS, logger);
					}));
				}
			}
			
			waitAll(placing);
			for (int r = 0; r < regionCount; r++)
			{
				final RegionNodes nodes = ordered.get(r);
				joinStrips(nodes, strips[r]);
				logger.accept("Pathnode: " + nodes.regionX + "_" + nodes.regionY + " has " + nodes.count + " nodes (" + (r + 1) + "/" + regionCount + ").");
			}
			
			logger.accept("Pathnode: adding chains.");
			final AtomicReferenceArray<List<int[]>> chainParts = new AtomicReferenceArray<>(regionCount * STRIPS);
			final List<Future<?>> chaining = new ArrayList<>(regionCount * STRIPS);
			for (int r = 0; r < regionCount; r++)
			{
				final RegionNodes nodes = ordered.get(r);
				for (int s = 0; s < STRIPS; s++)
				{
					final int part = (r * STRIPS) + s;
					final int firstSection = s * STRIP_SECTIONS;
					chaining.add(executor.submit(() ->
					{
						checkStop(stopRequested);
						chainParts.set(part, chains(engine, nodes, byRegion, firstSection));
						final int chained = done.incrementAndGet();
						if ((chained % (10 * STRIPS)) == 0)
						{
							logger.accept("Pathnode: chained " + (chained / STRIPS) + "/" + regionCount + " regions.");
						}
					}));
				}
			}
			
			waitAll(chaining);
			
			// The chain cells join in region and section order, so the result never depends on which thread finished first.
			final List<int[]> additions = new ArrayList<>();
			for (int part = 0; part < chainParts.length(); part++)
			{
				additions.addAll(chainParts.get(part));
			}
			
			mergeChains(byRegion, additions, logger);
			logger.accept("Pathnode: linking nodes.");
			done.set(0);
			final List<Future<?>> linking = new ArrayList<>(regionCount * STRIPS);
			for (RegionNodes nodes : ordered)
			{
				for (int s = 0; s < STRIPS; s++)
				{
					final int firstSection = s * STRIP_SECTIONS;
					linking.add(executor.submit(() ->
					{
						checkStop(stopRequested);
						linkNodes(engine, nodes, byRegion, firstSection);
						final int linked = done.incrementAndGet();
						if ((linked % (10 * STRIPS)) == 0)
						{
							logger.accept("Pathnode: linked " + (linked / STRIPS) + "/" + regionCount + " regions.");
						}
					}));
				}
			}
			
			waitAll(linking);
		}
		finally
		{
			executor.shutdownNow();
		}
		
		checkStop(stopRequested);
		final int total = write(geodataFolder.resolve(FILE_NAME), ordered);
		logger.accept("Pathnode: wrote " + FILE_NAME + " with " + total + " nodes.");
		return total;
	}
	
	/**
	 * Maps the folder into the server geodata engine, reloading the regions when the engine was already loaded in this run.
	 * @param geodataFolder the folder with the .l2j regions
	 * @param regions the region X and Y pairs found in the folder
	 * @return the loaded {@code GeoEngine}
	 */
	private static synchronized GeoEngine loadEngine(Path geodataFolder, List<int[]> regions)
	{
		GeoEngineConfig.GEODATA_PATH = geodataFolder.toAbsolutePath();
		final GeoEngine engine = GeoEngine.getInstance();
		if (_engineLoaded)
		{
			for (int[] region : regions)
			{
				engine.reloadRegion(region[0], region[1]);
			}
		}
		
		_engineLoaded = true;
		return engine;
	}
	
	/**
	 * Places the nodes of one strip of sections of a region: each floor of a section becomes one node when it covers the whole square, otherwise the square is split down to 64 x 64 squares that get one node per floor piece.
	 * @param engine the loaded geodata engine
	 * @param nodes the region the strip belongs to
	 * @param firstSection the first section of the strip
	 * @param logger receives warnings
	 * @return the nodes of the strip
	 */
	private static StripNodes placeNodes(GeoEngine engine, RegionNodes nodes, int firstSection, Consumer<String> logger)
	{
		final StripNodes strip = new StripNodes();
		final int baseGeoX = nodes.regionX * Region.REGION_CELLS_X;
		final int baseGeoY = nodes.regionY * Region.REGION_CELLS_Y;
		final Region region = engine.getRegion(baseGeoX, baseGeoY);
		byte[] cells = new byte[INITIAL_REGION_NODES / STRIPS];
		short[] heights = new short[INITIAL_REGION_NODES / STRIPS];
		final int[][] layers = new int[SECTION_CELLS * SECTION_CELLS][MAX_LAYERS];
		final int[] layerCounts = new int[SECTION_CELLS * SECTION_CELLS];
		final int[] cellFirst = new int[(SECTION_CELLS * SECTION_CELLS) + 1];
		final List<int[]> all = new ArrayList<>();
		final List<int[]> placed = new ArrayList<>();
		int count = 0;
		for (int section = firstSection; section < (firstSection + STRIP_SECTIONS); section++)
		{
			if (!region.hasGeo())
			{
				continue;
			}
			
			final int sectionGeoX = baseGeoX + ((section / REGION_SECTIONS) * SECTION_CELLS);
			final int sectionGeoY = baseGeoY + ((section % REGION_SECTIONS) * SECTION_CELLS);
			for (int cell = 0; cell < layers.length; cell++)
			{
				layerCounts[cell] = walkableLayers(region, sectionGeoX + (cell / SECTION_CELLS), sectionGeoY + (cell % SECTION_CELLS), layers[cell]);
			}
			
			placed.clear();
			all.clear();
			for (int cell = 0; cell < layers.length; cell++)
			{
				cellFirst[cell] = all.size();
				for (int layer = 0; layer < layerCounts[cell]; layer++)
				{
					final int z = layers[cell][layer];
					all.add(new int[]
					{
						cell / SECTION_CELLS,
						cell % SECTION_CELLS,
						z,
						all.size()
					});
				}
			}
			
			cellFirst[layers.length] = all.size();
			placeSquare(engine, sectionGeoX, sectionGeoY, 0, 0, SECTION_CELLS, all, all, adjacency(engine, sectionGeoX, sectionGeoY, all, cellFirst), placed);
			final int placedCount = placed.size();
			if (placedCount > MAX_SECTION_NODES)
			{
				logger.accept("Pathnode: " + nodes.regionX + "_" + nodes.regionY + " section " + section + " has " + placedCount + " nodes, only " + MAX_SECTION_NODES + " are kept.");
				placed.subList(MAX_SECTION_NODES, placedCount).clear();
			}
			
			strip.sectionCounts[section - firstSection] = Math.min(placedCount, MAX_SECTION_NODES);
			for (int[] node : placed)
			{
				if (count == cells.length)
				{
					cells = Arrays.copyOf(cells, count * 2);
					heights = Arrays.copyOf(heights, count * 2);
				}
				
				cells[count] = (byte) ((node[0] << 4) | node[1]);
				heights[count] = (short) node[2];
				count++;
			}
		}
		
		strip.cells = cells;
		strip.heights = heights;
		strip.count = count;
		return strip;
	}
	
	/**
	 * Joins the strips of a region, in section order, into its node arrays.
	 * @param nodes the region to fill
	 * @param strips the strips of the region, first sections first
	 */
	private static void joinStrips(RegionNodes nodes, StripNodes[] strips)
	{
		int count = 0;
		for (StripNodes strip : strips)
		{
			count += strip.count;
		}
		
		final byte[] cells = new byte[count];
		final short[] heights = new short[count];
		int section = 0;
		int start = 0;
		for (StripNodes strip : strips)
		{
			System.arraycopy(strip.cells, 0, cells, start, strip.count);
			System.arraycopy(strip.heights, 0, heights, start, strip.count);
			for (int sectionCount : strip.sectionCounts)
			{
				nodes.sectionStart[section++] = start;
				start += sectionCount;
			}
		}
		
		nodes.sectionStart[SECTIONS] = count;
		nodes.count = count;
		nodes.cells = cells;
		nodes.heights = heights;
		nodes.links = new short[count * 8];
		Arrays.fill(nodes.links, NO_LINK);
	}
	
	/**
	 * Lists the heights of a cell's layers a creature can leave, bottom-up, climbing getNextHigherZ like {@code GeoLos}.
	 * @param region the region holding the cell
	 * @param geoX the geo X coordinate
	 * @param geoY the geo Y coordinate
	 * @param found receives the walkable layer heights, at least {@code MAX_LAYERS} long
	 * @return the number of walkable layers
	 */
	private static int walkableLayers(Region region, int geoX, int geoY, int[] found)
	{
		int count = 0;
		int probeZ = -32000;
		for (int i = 0; i < MAX_LAYERS; i++)
		{
			final int higher = region.getNextHigherZ(geoX, geoY, probeZ + 1);
			if (higher <= (probeZ + 1))
			{
				break;
			}
			
			if (region.checkNearestNswe(geoX, geoY, higher, Region.NSWE_EAST) || region.checkNearestNswe(geoX, geoY, higher, Region.NSWE_WEST) || region.checkNearestNswe(geoX, geoY, higher, Region.NSWE_SOUTH) || region.checkNearestNswe(geoX, geoY, higher, Region.NSWE_NORTH))
			{
				found[count++] = higher;
			}
			
			probeZ = higher;
		}
		
		return count;
	}
	
	/**
	 * Splits the floor cells of a square into pieces joined by straight one-cell moves, gives every piece covering the whole square (or any piece of a 64 x 64 square) one node at its most central cell and splits the other pieces into four smaller squares.
	 * @param engine the loaded geodata engine
	 * @param sectionGeoX the geo X of the section corner
	 * @param sectionGeoY the geo Y of the section corner
	 * @param squareX the square corner inside the section, in cells
	 * @param squareY the square corner inside the section, in cells
	 * @param size the square side in cells
	 * @param floor the floor cells inside the square as cell X, cell Y, z and section cell index
	 * @param all every floor cell of the section, by section cell index
	 * @param adjacency the section cell indexes each section cell joins in one straight move
	 * @param placed receives the nodes as cell X, cell Y and z
	 */
	private static void placeSquare(GeoEngine engine, int sectionGeoX, int sectionGeoY, int squareX, int squareY, int size, List<int[]> floor, List<int[]> all, int[][] adjacency, List<int[]> placed)
	{
		for (List<int[]> piece : pieces(floor, all, adjacency))
		{
			final int[] centre = central(piece, squareX + (size / 2), squareY + (size / 2));
			if ((size == PARTIAL_SQUARE) || (piece.size() == (size * size)))
			{
				placed.add(centre);
				continue;
			}
			
			final int half = size / 2;
			for (int quarter = 0; quarter < 4; quarter++)
			{
				final int quarterX = squareX + ((quarter / 2) * half);
				final int quarterY = squareY + ((quarter % 2) * half);
				final List<int[]> inside = new ArrayList<>();
				for (int[] cell : piece)
				{
					if ((cell[0] >= quarterX) && (cell[0] < (quarterX + half)) && (cell[1] >= quarterY) && (cell[1] < (quarterY + half)))
					{
						inside.add(cell);
					}
				}
				
				if (!inside.isEmpty())
				{
					placeSquare(engine, sectionGeoX, sectionGeoY, quarterX, quarterY, half, inside, all, adjacency, placed);
				}
			}
		}
	}
	
	/**
	 * Finds which floor cells of a section join in one straight move either way, once per section for every subdivision level.
	 * @param engine the loaded geodata engine
	 * @param sectionGeoX the geo X of the section corner
	 * @param sectionGeoY the geo Y of the section corner
	 * @param all every floor cell of the section as cell X, cell Y, z and section cell index, ordered by cell
	 * @param cellFirst the index in {@code all} of the first layer of each cell, with the total at the end
	 * @return the section cell indexes each section cell joins
	 */
	private static int[][] adjacency(GeoEngine engine, int sectionGeoX, int sectionGeoY, List<int[]> all, int[] cellFirst)
	{
		final int total = all.size();
		final int[][] links = new int[total][4];
		final int[] counts = new int[total];
		for (int[] cell : all)
		{
			final int worldX = GeoEngine.getWorldX(sectionGeoX + cell[0]);
			final int worldY = GeoEngine.getWorldY(sectionGeoY + cell[1]);
			for (int[] step : FORWARD_STEPS)
			{
				final int nextX = cell[0] + step[0];
				final int nextY = cell[1] + step[1];
				if ((nextX >= SECTION_CELLS) || (nextY >= SECTION_CELLS))
				{
					continue;
				}
				
				final int nextCell = (nextX * SECTION_CELLS) + nextY;
				for (int entry = cellFirst[nextCell]; entry < cellFirst[nextCell + 1]; entry++)
				{
					final int[] other = all.get(entry);
					final int otherX = GeoEngine.getWorldX(sectionGeoX + other[0]);
					final int otherY = GeoEngine.getWorldY(sectionGeoY + other[1]);
					if (engine.canMoveStraight(worldX, worldY, cell[2], otherX, otherY, other[2]) || engine.canMoveStraight(otherX, otherY, other[2], worldX, worldY, cell[2]))
					{
						addLink(links, counts, cell[3], other[3]);
						addLink(links, counts, other[3], cell[3]);
					}
				}
			}
		}
		
		for (int i = 0; i < total; i++)
		{
			links[i] = Arrays.copyOf(links[i], counts[i]);
		}
		
		return links;
	}
	
	private static void addLink(int[][] links, int[] counts, int from, int to)
	{
		if (counts[from] == links[from].length)
		{
			links[from] = Arrays.copyOf(links[from], counts[from] * 2);
		}
		
		links[from][counts[from]++] = to;
	}
	
	/**
	 * Groups floor cells into pieces, two side by side cells belong together when a straight move works either way.
	 * @param floor the floor cells to group as cell X, cell Y, z and section cell index
	 * @param all every floor cell of the section, by section cell index
	 * @param adjacency the section cell indexes each section cell joins
	 * @return the pieces
	 */
	private static List<List<int[]>> pieces(List<int[]> floor, List<int[]> all, int[][] adjacency)
	{
		final int total = all.size();
		final boolean[] member = new boolean[total];
		for (int[] cell : floor)
		{
			member[cell[3]] = true;
		}
		
		final boolean[] seen = new boolean[total];
		final List<List<int[]>> result = new ArrayList<>();
		final List<int[]> open = new ArrayList<>();
		for (int[] start : floor)
		{
			if (seen[start[3]])
			{
				continue;
			}
			
			final List<int[]> piece = new ArrayList<>();
			seen[start[3]] = true;
			open.add(start);
			while (!open.isEmpty())
			{
				final int[] cell = open.remove(open.size() - 1);
				piece.add(cell);
				for (int other : adjacency[cell[3]])
				{
					if (member[other] && !seen[other])
					{
						seen[other] = true;
						open.add(all.get(other));
					}
				}
			}
			
			result.add(piece);
		}
		
		return result;
	}
	
	/**
	 * Picks the cell of a piece closest to the square centre.
	 * @param piece the cells as cell X, cell Y and z
	 * @param centreX the square centre in cells
	 * @param centreY the square centre in cells
	 * @return the chosen cell
	 */
	private static int[] central(List<int[]> piece, int centreX, int centreY)
	{
		int[] best = piece.get(0);
		int bestDistance = Integer.MAX_VALUE;
		for (int[] cell : piece)
		{
			final int dx = (cell[0] * 2) + 1 - (centreX * 2);
			final int dy = (cell[1] * 2) + 1 - (centreY * 2);
			final int distance = (dx * dx) + (dy * dy);
			if (distance < bestDistance)
			{
				best = cell;
				bestDistance = distance;
			}
		}
		
		return best;
	}
	
	/**
	 * Retail chains: where a node joins no node of a side by side section in a straight line either way although the ground between them connects, the walkable route to the first node of that section it reaches becomes a chain of nodes.
	 * @param engine the loaded geodata engine
	 * @param nodes the region to chain
	 * @param byRegion every region by key
	 * @param firstSection the first section of the strip to chain
	 * @return the chain cells as geo X, geo Y and z
	 */
	private static List<int[]> chains(GeoEngine engine, RegionNodes nodes, Map<Integer, RegionNodes> byRegion, int firstSection)
	{
		final List<int[]> result = new ArrayList<>();
		
		// One scratch per direction: every node of a section searches the same window toward a neighbor section, so that window is worked out once. The scratches belong to the thread and start every strip with no window.
		final RouteScratch[] scratches = ROUTE_SCRATCHES.get();
		for (RouteScratch scratch : scratches)
		{
			scratch.windowX = Integer.MIN_VALUE;
		}
		
		final Set<Long> goals = new HashSet<>();
		for (int section = firstSection; section < (firstSection + STRIP_SECTIONS); section++)
		{
			final int sectionX = (nodes.regionX * REGION_SECTIONS) + (section / REGION_SECTIONS);
			final int sectionY = (nodes.regionY * REGION_SECTIONS) + (section % REGION_SECTIONS);
			for (int node = nodes.sectionStart[section]; node < nodes.sectionStart[section + 1]; node++)
			{
				final int geoX = (sectionX * SECTION_CELLS) + ((nodes.cells[node] >> 4) & 0x0F);
				final int geoY = (sectionY * SECTION_CELLS) + (nodes.cells[node] & 0x0F);
				final int z = nodes.heights[node];
				for (int s = 0; s < STEPS.length; s++)
				{
					final int[] step = STEPS[s];
					final int otherSectionX = sectionX + step[0];
					final int otherSectionY = sectionY + step[1];
					final RegionNodes other = byRegion.get(key(Math.floorDiv(otherSectionX, REGION_SECTIONS), Math.floorDiv(otherSectionY, REGION_SECTIONS)));
					if (other == null)
					{
						continue;
					}
					
					final int otherSection = (Math.floorMod(otherSectionX, REGION_SECTIONS) * REGION_SECTIONS) + Math.floorMod(otherSectionY, REGION_SECTIONS);
					goals.clear();
					boolean joined = false;
					for (int candidate = other.sectionStart[otherSection]; candidate < other.sectionStart[otherSection + 1]; candidate++)
					{
						final int candidateGeoX = (otherSectionX * SECTION_CELLS) + ((other.cells[candidate] >> 4) & 0x0F);
						final int candidateGeoY = (otherSectionY * SECTION_CELLS) + (other.cells[candidate] & 0x0F);
						if (joins(engine, geoX, geoY, z, candidateGeoX, candidateGeoY, other.heights[candidate]))
						{
							joined = true;
							break;
						}
						
						goals.add(routeKey(candidateGeoX, candidateGeoY, other.heights[candidate]));
					}
					
					if (!joined && !goals.isEmpty())
					{
						route(engine, scratches[s], geoX, geoY, z, goals, Math.min(sectionX, otherSectionX) * SECTION_CELLS, Math.min(sectionY, otherSectionY) * SECTION_CELLS, SECTION_CELLS * (1 + Math.abs(step[0])), SECTION_CELLS * (1 + Math.abs(step[1])), result);
					}
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Checks whether two cells join in a straight move one way or the other.
	 * @param engine the loaded geodata engine
	 * @param geoX the first geo X
	 * @param geoY the first geo Y
	 * @param z the first z
	 * @param otherGeoX the second geo X
	 * @param otherGeoY the second geo Y
	 * @param otherZ the second z
	 * @return {@code true} when a straight move joins them
	 */
	private static boolean joins(GeoEngine engine, int geoX, int geoY, int z, int otherGeoX, int otherGeoY, int otherZ)
	{
		final int x = GeoEngine.getWorldX(geoX);
		final int y = GeoEngine.getWorldY(geoY);
		final int otherX = GeoEngine.getWorldX(otherGeoX);
		final int otherY = GeoEngine.getWorldY(otherGeoY);
		return engine.canMoveStraight(x, y, z, otherX, otherY, otherZ) || engine.canMoveStraight(otherX, otherY, otherZ, x, y, z);
	}
	
	/**
	 * Breadth-first route over the cells of a window from one floor cell to the nearest goal cell, one-cell steps joining one way or the other; the route cells a straight move cannot skip are added to the chain cells when a route exists.
	 * @param engine the loaded geodata engine
	 * @param scratch the reusable search buffers
	 * @param fromX the start geo X
	 * @param fromY the start geo Y
	 * @param fromZ the start z
	 * @param goals the end cells as route keys, the first one reached ends the route
	 * @param minX the window corner geo X
	 * @param minY the window corner geo Y
	 * @param width the window width in cells
	 * @param height the window height in cells
	 * @param result receives the route cells as geo X, geo Y and z
	 */
	private static void route(GeoEngine engine, RouteScratch scratch, int fromX, int fromY, int fromZ, Set<Long> goals, int minX, int minY, int width, int height, List<int[]> result)
	{
		scratch.open(minX, minY);
		final int start = scratch.state(fromX - minX, fromY - minY, scratch.layer(engine, fromX, fromY, minX, minY, height, fromZ), height);
		if (start < 0)
		{
			return;
		}
		
		int head = 0;
		int tail = 0;
		scratch.queue[tail++] = start;
		scratch.visit(start, -1);
		while (head < tail)
		{
			final int state = scratch.queue[head++];
			final int cellX = state / (height * MAX_LAYERS);
			final int cellY = (state / MAX_LAYERS) % height;
			final int z = scratch.layers[(cellX * height) + cellY][state % MAX_LAYERS];
			if (goals.contains(routeKey(cellX + minX, cellY + minY, z)))
			{
				// The route from the start, then only the cells a straight move cannot skip, so consecutive chain nodes still join.
				final List<int[]> path = new ArrayList<>();
				for (int previous = state; previous >= 0; previous = scratch.parents[previous])
				{
					final int previousX = previous / (height * MAX_LAYERS);
					final int previousY = (previous / MAX_LAYERS) % height;
					path.add(new int[]
					{
						previousX + minX,
						previousY + minY,
						scratch.layers[(previousX * height) + previousY][previous % MAX_LAYERS]
					});
				}
				
				Collections.reverse(path);
				final int last = path.size() - 1;
				int kept = 0;
				while (kept < last)
				{
					final int[] from = path.get(kept);
					int next = kept + 1;
					while ((next < last) && joins(engine, from[0], from[1], from[2], path.get(next + 1)[0], path.get(next + 1)[1], path.get(next + 1)[2]))
					{
						next++;
					}
					
					if (next < last)
					{
						result.add(path.get(next));
					}
					
					kept = next;
				}
				
				return;
			}
			
			if (scratch.joinTouches[state] != scratch.window)
			{
				// The states this one joins, in step and layer order, kept for the later searches of the window.
				scratch.joinTouches[state] = scratch.window;
				scratch.joinStarts[state] = scratch.joinUsed;
				for (int[] step : STEPS)
				{
					final int nextX = cellX + step[0];
					final int nextY = cellY + step[1];
					if ((nextX < 0) || (nextY < 0) || (nextX >= width) || (nextY >= height))
					{
						continue;
					}
					
					final int nextIndex = (nextX * height) + nextY;
					final int nextCount = scratch.layerCount(engine, nextX + minX, nextY + minY, nextIndex);
					for (int layer = 0; layer < nextCount; layer++)
					{
						if (joins(engine, cellX + minX, cellY + minY, z, nextX + minX, nextY + minY, scratch.layers[nextIndex][layer]))
						{
							scratch.addJoin(scratch.state(nextX, nextY, layer, height));
						}
					}
				}
				
				scratch.joinCounts[state] = scratch.joinUsed - scratch.joinStarts[state];
			}
			
			final int joinEnd = scratch.joinStarts[state] + scratch.joinCounts[state];
			for (int j = scratch.joinStarts[state]; j < joinEnd; j++)
			{
				final int next = scratch.joins[j];
				if (!scratch.visited(next))
				{
					scratch.visit(next, state);
					scratch.queue[tail++] = next;
				}
			}
		}
	}
	
	/**
	 * Adds the chain cells to their sections, skipping cells that already hold a node, and rebuilds the node arrays of the regions.
	 * @param byRegion every region by key
	 * @param additions the chain cells as geo X, geo Y and z
	 * @param logger receives warnings
	 */
	private static void mergeChains(Map<Integer, RegionNodes> byRegion, List<int[]> additions, Consumer<String> logger)
	{
		final Map<Integer, List<int[]>> added = new HashMap<>();
		for (int[] cell : additions)
		{
			added.computeIfAbsent(key(cell[0] / Region.REGION_CELLS_X, cell[1] / Region.REGION_CELLS_Y), k -> new ArrayList<>()).add(cell);
		}
		
		for (Map.Entry<Integer, List<int[]>> entry : added.entrySet())
		{
			final RegionNodes nodes = byRegion.get(entry.getKey());
			if (nodes == null)
			{
				continue;
			}
			
			final List<int[]> chainCells = entry.getValue();
			final Map<Integer, List<int[]>> bySection = new HashMap<>();
			for (int[] cell : chainCells)
			{
				final int section = (((cell[0] % Region.REGION_CELLS_X) / SECTION_CELLS) * REGION_SECTIONS) + ((cell[1] % Region.REGION_CELLS_Y) / SECTION_CELLS);
				bySection.computeIfAbsent(section, k -> new ArrayList<>()).add(new int[]
				{
					((cell[0] % SECTION_CELLS) << 4) | (cell[1] % SECTION_CELLS),
					cell[2]
				});
			}
			
			final byte[] cells = new byte[nodes.count + chainCells.size()];
			final short[] heights = new short[cells.length];
			final int[] starts = new int[SECTIONS + 1];
			final Set<Integer> present = new HashSet<>();
			int count = 0;
			for (int section = 0; section < SECTIONS; section++)
			{
				starts[section] = count;
				present.clear();
				for (int node = nodes.sectionStart[section]; node < nodes.sectionStart[section + 1]; node++)
				{
					present.add(((nodes.cells[node] & 0xFF) << 16) | (nodes.heights[node] & 0xFFFF));
					cells[count] = nodes.cells[node];
					heights[count] = nodes.heights[node];
					count++;
				}
				
				final List<int[]> chain = bySection.get(section);
				if (chain == null)
				{
					continue;
				}
				
				for (int[] cell : chain)
				{
					if (((count - starts[section]) < MAX_SECTION_NODES) && present.add((cell[0] << 16) | (cell[1] & 0xFFFF)))
					{
						cells[count] = (byte) cell[0];
						heights[count] = (short) cell[1];
						count++;
					}
				}
				
				if ((count - starts[section]) == MAX_SECTION_NODES)
				{
					logger.accept("Pathnode: " + nodes.regionX + "_" + nodes.regionY + " section " + section + " reached " + MAX_SECTION_NODES + " nodes with chains.");
				}
			}
			
			starts[SECTIONS] = count;
			System.arraycopy(starts, 0, nodes.sectionStart, 0, starts.length);
			nodes.count = count;
			nodes.cells = Arrays.copyOf(cells, count);
			nodes.heights = Arrays.copyOf(heights, count);
			nodes.links = new short[count * 8];
			Arrays.fill(nodes.links, NO_LINK);
		}
	}
	
	/**
	 * Reusable buffers of a chain route search over a window of at most 2 sections.
	 */
	private static class RouteScratch
	{
		private static final int CELLS = SECTION_CELLS * SECTION_CELLS * 2;
		
		final int[] queue = new int[CELLS * MAX_LAYERS];
		final int[] parents = new int[CELLS * MAX_LAYERS];
		final int[] touches = new int[CELLS * MAX_LAYERS];
		final int[][] layers = new int[CELLS][MAX_LAYERS];
		final int[] layerCounts = new int[CELLS];
		final int[] layerTouches = new int[CELLS];
		final int[] joinStarts = new int[CELLS * MAX_LAYERS];
		final int[] joinCounts = new int[CELLS * MAX_LAYERS];
		final int[] joinTouches = new int[CELLS * MAX_LAYERS];
		int[] joins = new int[1 << 12];
		int joinUsed;
		int touch;
		int window;
		int windowX = Integer.MIN_VALUE;
		int windowY = Integer.MIN_VALUE;
		
		/**
		 * Starts a search: the visits reset every time, the cell layers and joins only when the window moved.
		 * @param minX the window corner geo X
		 * @param minY the window corner geo Y
		 */
		void open(int minX, int minY)
		{
			touch++;
			if ((minX != windowX) || (minY != windowY))
			{
				windowX = minX;
				windowY = minY;
				window++;
				joinUsed = 0;
			}
		}
		
		void addJoin(int state)
		{
			if (joinUsed == joins.length)
			{
				joins = Arrays.copyOf(joins, joinUsed * 2);
			}
			
			joins[joinUsed++] = state;
		}
		
		int state(int cellX, int cellY, int layer, int height)
		{
			return layer < 0 ? -1 : (((cellX * height) + cellY) * MAX_LAYERS) + layer;
		}
		
		boolean visited(int state)
		{
			return touches[state] == touch;
		}
		
		void visit(int state, int parent)
		{
			touches[state] = touch;
			parents[state] = parent;
		}
		
		int layerCount(GeoEngine engine, int geoX, int geoY, int index)
		{
			if (layerTouches[index] != window)
			{
				layerTouches[index] = window;
				layerCounts[index] = walkableLayers(engine.getRegion(geoX, geoY), geoX, geoY, layers[index]);
			}
			
			return layerCounts[index];
		}
		
		int layer(GeoEngine engine, int geoX, int geoY, int minX, int minY, int height, int z)
		{
			final int index = ((geoX - minX) * height) + (geoY - minY);
			final int count = layerCount(engine, geoX, geoY, index);
			for (int i = 0; i < count; i++)
			{
				if (layers[index][i] == z)
				{
					return i;
				}
			}
			
			return -1;
		}
	}
	
	/**
	 * Links every node of a region to the nearest node it can reach in a straight line in each of 8 directions.<br>
	 * The sections around the node are searched first and the ring 2 sections away only for directions still unlinked, keeping the nearest few candidates of each direction in fixed arrays.
	 * @param engine the loaded geodata engine
	 * @param nodes the region to link
	 * @param byRegion every region by key
	 * @param firstSection the first section of the strip to link
	 */
	private static void linkNodes(GeoEngine engine, RegionNodes nodes, Map<Integer, RegionNodes> byRegion, int firstSection)
	{
		final long[] distances = new long[8 * LINK_TRIES];
		final int[] targets = new int[8 * LINK_TRIES * 4];
		final int[] found = new int[8];
		for (int section = firstSection; section < (firstSection + STRIP_SECTIONS); section++)
		{
			final int sectionX = (nodes.regionX * REGION_SECTIONS) + (section / REGION_SECTIONS);
			final int sectionY = (nodes.regionY * REGION_SECTIONS) + (section % REGION_SECTIONS);
			for (int node = nodes.sectionStart[section]; node < nodes.sectionStart[section + 1]; node++)
			{
				final int x = worldOf(sectionX, (nodes.cells[node] >> 4) & 0x0F);
				final int y = worldOfY(sectionY, nodes.cells[node] & 0x0F);
				final int z = nodes.heights[node];
				for (int ring = 1; ring <= LINK_SECTIONS; ring++)
				{
					Arrays.fill(found, 0);
					for (int dx = -ring; dx <= ring; dx++)
					{
						for (int dy = -ring; dy <= ring; dy++)
						{
							// The first ring covers the sections around the node, the next one only adds its outer sections.
							if ((ring > 1) && (Math.max(Math.abs(dx), Math.abs(dy)) < ring))
							{
								continue;
							}
							
							collect(nodes, node, sectionX + dx, sectionY + dy, dx, dy, x, y, byRegion, distances, targets, found);
						}
					}
					
					boolean unlinked = false;
					for (int octant = 0; octant < 8; octant++)
					{
						if (nodes.links[(node * 8) + octant] != NO_LINK)
						{
							continue;
						}
						
						for (int i = 0; i < found[octant]; i++)
						{
							final int target = ((octant * LINK_TRIES) + i) * 4;
							if (engine.canMoveStraight(x, y, z, targets[target], targets[target + 1], targets[target + 2]))
							{
								nodes.links[(node * 8) + octant] = (short) targets[target + 3];
								break;
							}
						}
						
						if (nodes.links[(node * 8) + octant] == NO_LINK)
						{
							unlinked = true;
						}
					}
					
					if (!unlinked)
					{
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Adds the nodes of one section to the nearest candidates of each direction, keeping the closest few sorted by distance.
	 * @param nodes the region of the node being linked
	 * @param node the node being linked
	 * @param otherSectionX the world section X searched
	 * @param otherSectionY the world section Y searched
	 * @param dx the section offset X from the node section
	 * @param dy the section offset Y from the node section
	 * @param x the node world X
	 * @param y the node world Y
	 * @param byRegion every region by key
	 * @param distances the squared distances of the kept candidates, per direction
	 * @param targets the kept candidates as world X, world Y, z and link value, per direction
	 * @param found the number of kept candidates per direction
	 */
	private static void collect(RegionNodes nodes, int node, int otherSectionX, int otherSectionY, int dx, int dy, int x, int y, Map<Integer, RegionNodes> byRegion, long[] distances, int[] targets, int[] found)
	{
		final RegionNodes other = byRegion.get(key(Math.floorDiv(otherSectionX, REGION_SECTIONS), Math.floorDiv(otherSectionY, REGION_SECTIONS)));
		if (other == null)
		{
			return;
		}
		
		final int otherSection = (Math.floorMod(otherSectionX, REGION_SECTIONS) * REGION_SECTIONS) + Math.floorMod(otherSectionY, REGION_SECTIONS);
		final int first = other.sectionStart[otherSection];
		for (int candidate = first; candidate < other.sectionStart[otherSection + 1]; candidate++)
		{
			if ((other == nodes) && (candidate == node))
			{
				continue;
			}
			
			final int candidateX = worldOf(otherSectionX, (other.cells[candidate] >> 4) & 0x0F);
			final int candidateY = worldOfY(otherSectionY, other.cells[candidate] & 0x0F);
			if ((candidateX == x) && (candidateY == y))
			{
				continue;
			}
			
			final int octant = Math.floorMod((int) Math.round(Math.atan2(candidateY - y, candidateX - x) / (Math.PI / 4)), 8);
			final long distance = ((long) (candidateX - x) * (candidateX - x)) + ((long) (candidateY - y) * (candidateY - y));
			int position = found[octant];
			if ((position == LINK_TRIES) && (distance >= distances[(octant * LINK_TRIES) + LINK_TRIES - 1]))
			{
				continue;
			}
			
			if (position == LINK_TRIES)
			{
				position--;
			}
			else
			{
				found[octant]++;
			}
			
			// Insertion keeps the kept candidates of a direction nearest first.
			while ((position > 0) && (distances[(octant * LINK_TRIES) + position - 1] > distance))
			{
				distances[(octant * LINK_TRIES) + position] = distances[(octant * LINK_TRIES) + position - 1];
				System.arraycopy(targets, ((octant * LINK_TRIES) + position - 1) * 4, targets, ((octant * LINK_TRIES) + position) * 4, 4);
				position--;
			}
			
			final int target = ((octant * LINK_TRIES) + position) * 4;
			distances[(octant * LINK_TRIES) + position] = distance;
			targets[target] = candidateX;
			targets[target + 1] = candidateY;
			targets[target + 2] = other.heights[candidate];
			targets[target + 3] = ((((dx + LINK_SECTIONS) * ((LINK_SECTIONS * 2) + 1)) + (dy + LINK_SECTIONS)) << 11) | (candidate - first);
		}
	}
	
	/**
	 * Writes the network in the world.pn layout.
	 * @param file the output file
	 * @param ordered the regions in file order
	 * @return the number of nodes written
	 * @throws IOException when the file cannot be written
	 */
	private static int write(Path file, List<RegionNodes> ordered) throws IOException
	{
		final int regionCount = ordered.size();
		int total = 0;
		for (RegionNodes nodes : ordered)
		{
			total += nodes.count;
		}
		
		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE))
		{
			final ByteBuffer header = ByteBuffer.allocate(8 + (regionCount * 2)).order(ByteOrder.LITTLE_ENDIAN);
			header.put((byte) 'P').put((byte) 'N').putShort((short) regionCount).putInt(total);
			for (RegionNodes nodes : ordered)
			{
				header.put((byte) nodes.regionX).put((byte) nodes.regionY);
			}
			
			writeFully(channel, header.flip());
			final ByteBuffer index = ByteBuffer.allocate(SECTIONS * 4).order(ByteOrder.LITTLE_ENDIAN);
			int base = 0;
			for (RegionNodes nodes : ordered)
			{
				index.clear();
				for (int section = 0; section < SECTIONS; section++)
				{
					index.putInt(base + nodes.sectionStart[section]);
				}
				
				writeFully(channel, index.flip());
				base += nodes.count;
			}
			
			writeFully(channel, ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(total).flip());
			final ByteBuffer records = ByteBuffer.allocate(NODE_BYTES * 65536).order(ByteOrder.LITTLE_ENDIAN);
			for (RegionNodes nodes : ordered)
			{
				for (int node = 0; node < nodes.count; node++)
				{
					if (records.remaining() < NODE_BYTES)
					{
						writeFully(channel, records.flip());
						records.clear();
					}
					
					records.put((byte) ((((nodes.cells[node] >> 4) & 0x0F) * 16) + 8));
					records.put((byte) (((nodes.cells[node] & 0x0F) * 16) + 8));
					records.putShort(nodes.heights[node]);
					for (int link = 0; link < 8; link++)
					{
						records.putShort(nodes.links[(node * 8) + link]);
					}
				}
			}
			
			writeFully(channel, records.flip());
		}
		
		return total;
	}
	
	private static void waitAll(List<Future<?>> tasks) throws IOException
	{
		try
		{
			for (Future<?> task : tasks)
			{
				task.get();
			}
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new CancellationException("Pathnode generation interrupted.");
		}
		catch (ExecutionException e)
		{
			final Throwable cause = e.getCause();
			if (cause instanceof CancellationException cancellation)
			{
				throw cancellation;
			}
			
			throw new IOException("Pathnode generation failed: " + cause, cause);
		}
	}
	
	private static void writeFully(FileChannel channel, ByteBuffer buffer) throws IOException
	{
		while (buffer.hasRemaining())
		{
			channel.write(buffer);
		}
	}
	
	private static int worldOf(int sectionX, int cellX)
	{
		return GeoEngine.getWorldX((sectionX * SECTION_CELLS) + cellX);
	}
	
	private static int worldOfY(int sectionY, int cellY)
	{
		return GeoEngine.getWorldY((sectionY * SECTION_CELLS) + cellY);
	}
	
	private static long routeKey(int geoX, int geoY, int z)
	{
		return ((long) geoX << 36) | ((long) geoY << 16) | (z & 0xFFFF);
	}
	
	private static int key(int regionX, int regionY)
	{
		return (regionX << 8) | regionY;
	}
	
	private static void checkStop(BooleanSupplier stopRequested)
	{
		if ((stopRequested != null) && stopRequested.getAsBoolean())
		{
			throw new CancellationException("Pathnode generation stopped.");
		}
	}
}
