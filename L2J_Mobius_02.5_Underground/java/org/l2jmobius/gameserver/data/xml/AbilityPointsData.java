/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.RangeAbilityPointsHolder;

/**
 * This class handles the loading and parsing of ability point data from XML files.<br>
 * It maps configuration values into {@code RangeAbilityPointsHolder} objects for use in the game server.
 * @author UnAfraid
 */
public class AbilityPointsData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(AbilityPointsData.class.getName());
	
	private final List<RangeAbilityPointsHolder> _points = new ArrayList<>();
	
	/**
	 * This is a protected constructor for the {@code AbilityPointsData} class.<br>
	 * It initializes the data by calling the {@code load()} method.<br>
	 * Use this constructor only when creating internal instances of the data.
	 */
	protected AbilityPointsData()
	{
		load();
	}
	
	/**
	 * Loads the ability points data from the configuration file.<br>
	 * This method clears existing data before parsing the XML file.<br>
	 * It logs the total number of range fees loaded to the logger.
	 */
	@Override
	public synchronized void load()
	{
		_points.clear();
		parseDatapackFile("config/AbilityPoints.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _points.size() + " range fees.");
	}
	
	/**
	 * Parses the XML data from a {@code Document} object.<br>
	 * This method populates the internal list of ability points.<br>
	 * It reads values from the file structure provided by the {@code File} parameter.
	 * @param document The {@code Document} containing the XML content to parse.
	 * @param file The {@code File} associated with the parsed data.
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
					if ("points".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final int from = parseInteger(attrs, "from");
						final int to = parseInteger(attrs, "to");
						final int costs = parseInteger(attrs, "costs");
						_points.add(new RangeAbilityPointsHolder(from, to, costs));
					}
				}
			}
		}
	}
	
	/**
	 * Finds the correct {@code RangeAbilityPointsHolder} for a specific point value.<br>
	 * It searches through all loaded holders to find one that contains the given points.
	 * @param points The number of points to check.
	 * @return The matching {@code RangeAbilityPointsHolder} or {@code null} if no range is found.
	 */
	public RangeAbilityPointsHolder getHolder(int points)
	{
		for (RangeAbilityPointsHolder holder : _points)
		{
			if ((holder.getMin() <= points) && (holder.getMax() >= points))
			{
				return holder;
			}
		}
		
		return null;
	}
	
	/**
	 * Calculates the cost for a specific amount of ability points.<br>
	 * This method determines the price based on the provided {@code value}.<br>
	 * It looks up the corresponding data in the internal list.<br>
	 * If no specific data is found, it returns a default fallback price.
	 * @param value The current number of ability points.
	 * @return The cost as a {@code long} value.
	 */
	public long getPrice(int value)
	{
		final int points = value + 1; // for next point
		final RangeAbilityPointsHolder holder = getHolder(points);
		if (holder == null)
		{
			final RangeAbilityPointsHolder prevHolder = getHolder(points - 1);
			if (prevHolder != null)
			{
				return prevHolder.getSP();
			}
			
			// No data found
			return points >= 13 ? 1000000000 : points >= 9 ? 750000000 : points >= 5 ? 500000000 : 250000000;
		}
		
		return holder.getSP();
	}
	
	/**
	 * Retrieves the singleton instance of {@code AbilityPointsData}.<br>
	 * This method provides a global access point to the data.
	 * @return The single instance of {@code AbilityPointsData}.
	 */
	public static AbilityPointsData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final AbilityPointsData INSTANCE = new AbilityPointsData();
	}
}
