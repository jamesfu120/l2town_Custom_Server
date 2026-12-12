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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.templates.PlayerTemplate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of player template data from XML files.<br>
 * It maps configuration values to {@code PlayerTemplate} objects for use in the game server.
 * @author Forsaiken, Mobius
 */
public class PlayerTemplateData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PlayerTemplateData.class.getName());
	
	private final Map<PlayerClass, PlayerTemplate> _playerTemplates = new ConcurrentHashMap<>();
	final AtomicInteger _levelUpGainCount = new AtomicInteger();
	
	/**
	 * Initializes a new instance of {@code PlayerTemplateData}.<br>
	 * This constructor automatically calls the {@code load} method.<br>
	 * It prepares the data for use by the game server.
	 */
	protected PlayerTemplateData()
	{
		load();
	}
	
	/**
	 * Loads all player templates from the data directory.<br>
	 * This method clears existing data and resets internal counters.<br>
	 * It then parses the template files and logs the results.
	 */
	@Override
	public void load()
	{
		_playerTemplates.clear();
		_levelUpGainCount.set(0);
		parseDatapackDirectory("data/stats/players/templates", true);
		
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + _playerTemplates.size() + " player templates.");
		LOGGER.info(simpleName + ": Loaded " + _levelUpGainCount.get() + " level up gain records.");
	}
	
	/**
	 * Parses the player template data from an XML document.<br>
	 * This method populates the internal template map using the provided file and document.<br>
	 * It handles static data, level up gains, and auto-generates missing stats.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final int maxLevel = ExperienceData.getInstance().getMaxLevel();
		
		NamedNodeMap attributes;
		int classId = 0;
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					final String dName = d.getNodeName();
					if ("classId".equalsIgnoreCase(dName))
					{
						classId = Integer.parseInt(d.getTextContent());
					}
					else if ("staticData".equalsIgnoreCase(dName))
					{
						final StatSet set = new StatSet();
						set.set("classId", classId);
						final List<Location> creationPoints = new ArrayList<>();
						for (Node nd = d.getFirstChild(); nd != null; nd = nd.getNextSibling())
						{
							final String ndName = nd.getNodeName();
							// Skip odd nodes.
							if (ndName.equals("#text"))
							{
								continue;
							}
							
							if (nd.getChildNodes().getLength() > 1)
							{
								final boolean isCollisionMale = ndName.equalsIgnoreCase("collisionMale");
								for (Node cnd = nd.getFirstChild(); cnd != null; cnd = cnd.getNextSibling())
								{
									final String cndName = cnd.getNodeName();
									// Use CreatureTemplate(superclass) fields for male collision height and collision radius.
									if (isCollisionMale)
									{
										if (cndName.equalsIgnoreCase("radius"))
										{
											set.set("collisionRadius", cnd.getTextContent());
										}
										else if (cndName.equalsIgnoreCase("height"))
										{
											set.set("collisionHeight", cnd.getTextContent());
										}
									}
									
									if ("node".equalsIgnoreCase(cndName))
									{
										attributes = cnd.getAttributes();
										creationPoints.add(new Location(parseInteger(attributes, "x"), parseInteger(attributes, "y"), parseInteger(attributes, "z")));
									}
									else if ("walk".equalsIgnoreCase(cndName))
									{
										set.set("baseWalkSpd", cnd.getTextContent());
									}
									else if ("run".equalsIgnoreCase(cndName))
									{
										set.set("baseRunSpd", cnd.getTextContent());
									}
									else if ("slowSwim".equals(cndName))
									{
										set.set("baseSwimWalkSpd", cnd.getTextContent());
									}
									else if ("fastSwim".equals(cndName))
									{
										set.set("baseSwimRunSpd", cnd.getTextContent());
									}
									else if (!cndName.equals("#text"))
									{
										set.set(ndName + cndName, cnd.getTextContent());
									}
								}
							}
							else
							{
								set.set(ndName, nd.getTextContent());
							}
						}
						
						// Calculate total pdef and mdef from parts.
						set.set("basePDef", set.getInt("basePDefchest", 0) + set.getInt("basePDeflegs", 0) + set.getInt("basePDefhead", 0) + set.getInt("basePDeffeet", 0) + set.getInt("basePDefgloves", 0) + set.getInt("basePDefunderwear", 0) + set.getInt("basePDefcloak", 0));
						set.set("baseMDef", set.getInt("baseMDefrear", 0) + set.getInt("baseMDeflear", 0) + set.getInt("baseMDefrfinger", 0) + set.getInt("baseMDefrfinger", 0) + set.getInt("baseMDefneck", 0));
						_playerTemplates.put(PlayerClass.getPlayerClass(classId), new PlayerTemplate(set, creationPoints));
					}
					else if ("lvlUpgainData".equalsIgnoreCase(dName))
					{
						int level = 0;
						final PlayerTemplate template = _playerTemplates.get(PlayerClass.getPlayerClass(classId));
						for (Node lvlNode = d.getFirstChild(); lvlNode != null; lvlNode = lvlNode.getNextSibling())
						{
							if ("level".equalsIgnoreCase(lvlNode.getNodeName()))
							{
								attributes = lvlNode.getAttributes();
								level = parseInteger(attributes, "val");
								if (level > (maxLevel - 1))
								{
									return;
								}
								
								for (Node valNode = lvlNode.getFirstChild(); valNode != null; valNode = valNode.getNextSibling())
								{
									final String nodeName = valNode.getNodeName();
									if (nodeName.startsWith("hp") || nodeName.startsWith("mp") || nodeName.startsWith("cp"))
									{
										template.setUpgainValue(nodeName, level, Double.parseDouble(valNode.getTextContent()));
										_levelUpGainCount.incrementAndGet();
									}
								}
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the {@code PlayerTemplate} for a specific player class.<br>
	 * This method looks up the template in the internal cache.
	 * @param playerClass The {@code PlayerClass} to search for.
	 * @return The corresponding {@code PlayerTemplate} or {@code null} if not found.
	 */
	public PlayerTemplate getTemplate(PlayerClass playerClass)
	{
		return _playerTemplates.get(playerClass);
	}
	
	/**
	 * Retrieves a {@code PlayerTemplate} based on the provided class ID.<br>
	 * This method looks up the template in the internal cache.
	 * @param classId The unique identifier for the player class.
	 * @return The {@code PlayerTemplate} associated with the given ID, or {@code null} if not found.
	 */
	public PlayerTemplate getTemplate(int classId)
	{
		return _playerTemplates.get(PlayerClass.getPlayerClass(classId));
	}
	
	/**
	 * Retrieves the singleton instance of {@code PlayerTemplateData}.<br>
	 * Use this method to access the global data manager.
	 * @return The single instance of {@code PlayerTemplateData}.
	 */
	public static PlayerTemplateData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PlayerTemplateData INSTANCE = new PlayerTemplateData();
	}
}
