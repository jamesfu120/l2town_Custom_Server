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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.holders.InitialEquipment;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading of initial equipment data from XML files.<br>
 * It maps specific items to different {@code PlayerClass} types for new characters.<br>
 * The loaded data is used to populate the {@code InitialEquipment} of a player.
 * @author Zoey76
 */
public class InitialEquipmentData implements IXmlReader
{
	private final Map<PlayerClass, List<InitialEquipment>> _classEquipmentList = new EnumMap<>(PlayerClass.class);
	
	/**
	 * This is the default constructor for {@code InitialEquipmentData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected InitialEquipmentData()
	{
		load();
	}
	
	/**
	 * Loads the initial equipment data from the XML file.<br>
	 * This method clears existing data before parsing the configuration.<br>
	 * It logs a message once the loading process is complete.
	 */
	@Override
	public void load()
	{
		_classEquipmentList.clear();
		parseDatapackFile("data/stats/players/initialEquipment.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _classEquipmentList.size() + " initial equipment data.");
	}
	
	/**
	 * This method reads data from an XML file to populate the initial equipment list.<br>
	 * It iterates through all classes and their corresponding items in the {@code Document}.<br>
	 * The parsed information is stored in the internal class equipment map.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} source of the XML data.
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
					if ("equipment".equalsIgnoreCase(d.getNodeName()))
					{
						parseEquipment(d);
					}
				}
			}
		}
	}
	
	/**
	 * Parses the equipment data for a specific player class from an XML node.<br>
	 * It extracts item attributes and stores them in the internal list.
	 * @param d The {@code Node} containing the class information and items.
	 */
	private void parseEquipment(Node d)
	{
		NamedNodeMap attrs = d.getAttributes();
		final PlayerClass classId = PlayerClass.getPlayerClass(Integer.parseInt(attrs.getNamedItem("classId").getNodeValue()));
		final List<InitialEquipment> equipList = new ArrayList<>();
		for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
		{
			if ("item".equalsIgnoreCase(c.getNodeName()))
			{
				final StatSet set = new StatSet();
				attrs = c.getAttributes();
				for (int i = 0; i < attrs.getLength(); i++)
				{
					final Node attr = attrs.item(i);
					set.set(attr.getNodeName(), attr.getNodeValue());
				}
				
				equipList.add(new InitialEquipment(set));
			}
		}
		
		_classEquipmentList.put(classId, equipList);
	}
	
	/**
	 * Retrieves the list of initial equipment for a specific player class.<br>
	 * This method looks up the items assigned to the provided {@code PlayerClass}.
	 * @param cId The {@code PlayerClass} used to identify the character type.
	 * @return A {@code List} of {@code InitialEquipment} objects associated with the class.
	 */
	public List<InitialEquipment> getEquipmentList(PlayerClass cId)
	{
		return _classEquipmentList.get(cId);
	}
	
	/**
	 * Retrieves the list of initial equipment for a specific character class.<br>
	 * It uses the provided {@code cId} to find the correct class mapping.
	 * @param cId The unique identifier for the player class.
	 * @return A {@code List} of {@code InitialEquipment} objects assigned to that class.
	 */
	public List<InitialEquipment> getEquipmentList(int cId)
	{
		return _classEquipmentList.get(PlayerClass.getPlayerClass(cId));
	}
	
	/**
	 * Retrieves the singleton instance of {@code InitialEquipmentData}.<br>
	 * This method provides a global access point to the data.
	 * @return The single instance of {@code InitialEquipmentData}.
	 */
	public static InitialEquipmentData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final InitialEquipmentData INSTANCE = new InitialEquipmentData();
	}
}
