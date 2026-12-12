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
package org.l2jmobius.gameserver.data;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * This utility class handles the conversion of NPC identifiers between different formats.<br>
 * It ensures consistent mapping of {@code int} IDs across various data structures.
 * @author Mobius
 */
public class NpcIdConverter
{
	private static final Logger LOGGER = Logger.getLogger(NpcIdConverter.class.getName());
	
	private static final Map<Integer, Integer> CONVERTED_IDS = new HashMap<>();
	
	/**
	 * Initializes the NPC ID conversion data.<br>
	 * This method reads mappings from a text file into memory.<br>
	 * It handles missing files and formatting errors gracefully.
	 */
	public static void init()
	{
		final File file = new File("data/stats/npcs/NpcIdConversion.txt");
		if (!file.exists())
		{
			LOGGER.warning(NpcIdConverter.class.getSimpleName() + ": File not found: " + file.getAbsolutePath());
			return;
		}
		
		try (BufferedReader reader = new BufferedReader(new FileReader(file)))
		{
			String line;
			while ((line = reader.readLine()) != null)
			{
				if (line.isEmpty() || line.startsWith("#"))
				{
					continue;
				}
				
				final String[] parts = line.split(";");
				CONVERTED_IDS.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
			}
			
			LOGGER.info(NpcIdConverter.class.getSimpleName() + ": Loaded " + CONVERTED_IDS.size() + " replacements.");
		}
		catch (IOException e)
		{
			LOGGER.warning(NpcIdConverter.class.getSimpleName() + ": Error reading file: " + file.getAbsolutePath());
		}
	}
	
	/**
	 * Checks if a specific NPC ID exists in the conversion map.<br>
	 * This is used to verify if an ID can be processed by {@code convert}.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return {@code true} if the ID exists, otherwise {@code false}.
	 */
	public static boolean exists(int npcId)
	{
		return CONVERTED_IDS.containsKey(npcId);
	}
	
	/**
	 * Converts an {@code npcId} to its corresponding value.<br>
	 * It checks the internal mapping for a known conversion.<br>
	 * If no mapping exists, it returns the original {@code npcId}.
	 * @param npcId The original NPC identifier to convert.
	 * @return The converted NPC identifier or the original value if no mapping is found.
	 */
	public static int convert(int npcId)
	{
		final int id = CONVERTED_IDS.getOrDefault(npcId, -1);
		if (id == -1)
		{
			// LOGGER.warning(NpcIdConverter.class.getSimpleName() + ": Could not find proper NPC id for: " + npcId);
			return npcId;
		}
		
		return id;
	}
}
