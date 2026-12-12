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
package ai.areas.Hellbound;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;

/**
 * This class parses point data for the {@code Hellbound} area.<br>
 * It implements {@code IXmlReader} to load configuration from XML files.
 * @author Zoey76
 */
public class HellboundPointData implements IXmlReader
{
	private final Map<Integer, int[]> _pointsInfo = new HashMap<>();
	
	/**
	 * Creates a new instance of {@code HellboundPointData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It initializes the point data from the configuration files.
	 */
	public HellboundPointData()
	{
		load();
	}
	
	/**
	 * Loads the trust point reward data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of points loaded to the console.
	 */
	@Override
	public void load()
	{
		_pointsInfo.clear();
		parseDatapackFile("data/scripts/ai/areas/Hellbound/hellboundTrustPoints.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _pointsInfo.size() + " trust point reward data.");
	}
	
	/**
	 * Parses the XML content from a {@code Document}.<br>
	 * It reads all point data defined in the file.
	 * @param document The {@code Document} object containing the XML structure.
	 * @param file The {@code File} source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equals(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					parsePoint(d);
				}
			}
		}
	}
	
	/**
	 * Parses a specific {@code Node} to extract NPC point data.<br>
	 * It checks for required attributes like {@code id}, {@code points}, and levels.<br>
	 * If all required data is present, it stores the values in the internal map.
	 * @param d The {@code Node} containing the NPC information to parse.
	 */
	private void parsePoint(Node d)
	{
		if ("npc".equals(d.getNodeName()))
		{
			final NamedNodeMap attrs = d.getAttributes();
			Node att = attrs.getNamedItem("id");
			if (att == null)
			{
				LOGGER.severe(getClass().getSimpleName() + ": Missing NPC ID, skipping record!");
				return;
			}
			
			final int npcId = Integer.parseInt(att.getNodeValue());
			att = attrs.getNamedItem("points");
			if (att == null)
			{
				LOGGER.severe("[Hellbound Trust Points Info] Missing reward point info for NPC ID " + npcId + ", skipping record");
				return;
			}
			
			final int points = Integer.parseInt(att.getNodeValue());
			att = attrs.getNamedItem("minHellboundLvl");
			if (att == null)
			{
				LOGGER.severe("[Hellbound Trust Points Info] Missing minHellboundLvl info for NPC ID " + npcId + ", skipping record");
				return;
			}
			
			final int minHbLvl = Integer.parseInt(att.getNodeValue());
			att = attrs.getNamedItem("maxHellboundLvl");
			if (att == null)
			{
				LOGGER.severe("[Hellbound Trust Points Info] Missing maxHellboundLvl info for NPC ID " + npcId + ", skipping record");
				return;
			}
			
			final int maxHbLvl = Integer.parseInt(att.getNodeValue());
			att = attrs.getNamedItem("lowestTrustLimit");
			final int lowestTrustLimit = (att == null) ? 0 : Integer.parseInt(att.getNodeValue());
			_pointsInfo.put(npcId, new int[]
			{
				points,
				minHbLvl,
				maxHbLvl,
				lowestTrustLimit
			});
		}
	}
	
	/**
	 * Retrieves the map of point information.<br>
	 * This method returns all parsed data stored in {@code _pointsInfo}.
	 * @return a {@code Map} where keys are IDs and values are coordinate arrays.
	 */
	public Map<Integer, int[]> getPointsInfo()
	{
		return _pointsInfo;
	}
	
	/**
	 * Retrieves the total points amount for a specific NPC.<br>
	 * This method looks up the data based on the provided {@code npcId}.
	 * @param npcId The unique identifier of the NPC.
	 * @return The number of points associated with the NPC.
	 */
	public int getPointsAmount(int npcId)
	{
		return _pointsInfo.get(npcId)[0];
	}
	
	/**
	 * Retrieves the minimum Hellbound level for a specific NPC.<br>
	 * This value is looked up using the provided {@code npcId}.
	 * @param npcId The unique identifier of the NPC.
	 * @return The minimum Hellbound level as an {@code int}.
	 */
	public int getMinHbLvl(int npcId)
	{
		return _pointsInfo.get(npcId)[1];
	}
	
	/**
	 * Retrieves the maximum Hellbound level for a specific NPC.<br>
	 * This value is stored in the third index of the point information array.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return The maximum Hellbound level as an {@code int}.
	 */
	public int getMaxHbLvl(int npcId)
	{
		return _pointsInfo.get(npcId)[2];
	}
	
	/**
	 * Retrieves the minimum trust limit for a specific NPC.<br>
	 * This value is stored in the fourth index of the point information array.
	 * @param npcId The unique identifier of the NPC.
	 * @return The lowest trust limit as an {@code int}.
	 */
	public int getLowestTrustLimit(int npcId)
	{
		return _pointsInfo.get(npcId)[3];
	}
	
	/**
	 * Retrieves the singleton instance of {@code HellboundPointData}.<br>
	 * This method provides a global access point to the data.
	 * @return The single instance of {@code HellboundPointData}.
	 */
	public static HellboundPointData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HellboundPointData INSTANCE = new HellboundPointData();
	}
}
