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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.mechanics.fishing.Fish;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class holds the configuration data for fish.<br>
 * It is used to load and store fish properties from XML files.
 * @author nonom
 */
public class FishData implements IXmlReader
{
	private final Map<Integer, Fish> _fishNormal = new HashMap<>();
	private final Map<Integer, Fish> _fishEasy = new HashMap<>();
	private final Map<Integer, Fish> _fishHard = new HashMap<>();
	
	/**
	 * Creates a new instance of {@code FishData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It initializes the fish data from the configuration files.
	 */
	protected FishData()
	{
		load();
	}
	
	/**
	 * Loads fish data from the XML configuration file.<br>
	 * This method clears existing maps and populates them with new data.<br>
	 * It logs the total number of fishes loaded to the console.
	 */
	@Override
	public void load()
	{
		_fishEasy.clear();
		_fishNormal.clear();
		_fishHard.clear();
		parseDatapackFile("data/stats/fishing/fishes.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + (_fishEasy.size() + _fishNormal.size() + _fishHard.size()) + " fishes.");
	}
	
	/**
	 * Parses the provided {@code Document} to populate fish data.<br>
	 * This method reads all fish entries from the XML structure.<br>
	 * It categorizes each {@code Fish} into easy, normal, or hard groups.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("fish".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final StatSet set = new StatSet();
						for (int i = 0; i < attrs.getLength(); i++)
						{
							final Node att = attrs.item(i);
							set.set(att.getNodeName(), att.getNodeValue());
						}
						
						final Fish fish = new Fish(set);
						final int fishId = fish.getFishId();
						switch (fish.getFishGrade())
						{
							case 0:
							{
								_fishEasy.put(fishId, fish);
								break;
							}
							case 1:
							{
								_fishNormal.put(fishId, fish);
								break;
							}
							case 2:
							{
								_fishHard.put(fishId, fish);
								break;
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves a list of {@code Fish} objects based on specific criteria.<br>
	 * The method filters fish by their level, group, and difficulty grade.
	 * @param level The required level for the fish.
	 * @param group The required group ID for the fish.
	 * @param grade The difficulty grade of the fish.
	 * @return A {@code List} containing the matching {@code Fish} objects.
	 */
	public List<Fish> getFish(int level, int group, int grade)
	{
		final List<Fish> result = new ArrayList<>();
		Map<Integer, Fish> fish = null;
		switch (grade)
		{
			case 0:
			{
				fish = _fishEasy;
				break;
			}
			case 1:
			{
				fish = _fishNormal;
				break;
			}
			case 2:
			{
				fish = _fishHard;
				break;
			}
			default:
			{
				LOGGER.warning(getClass().getSimpleName() + ": Unmanaged fish grade!");
				return result;
			}
		}
		
		for (Fish f : fish.values())
		{
			if ((f.getFishLevel() != level) || (f.getFishGroup() != group))
			{
				continue;
			}
			
			result.add(f);
		}
		
		if (result.isEmpty())
		{
			LOGGER.warning(getClass().getSimpleName() + ": Cannot find any fish for level: " + level + " group: " + group + " and grade: " + grade + "!");
		}
		
		return result;
	}
	
	/**
	 * Retrieves the singleton instance of {@code FishData}.<br>
	 * This method provides a global access point to the fish data.
	 * @return The single instance of {@code FishData}.
	 */
	public static FishData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final FishData INSTANCE = new FishData();
	}
}
