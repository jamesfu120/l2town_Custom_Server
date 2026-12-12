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
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.templates.CubicTemplate;
import org.l2jmobius.gameserver.entity.cubic.CubicSkill;
import org.l2jmobius.gameserver.entity.cubic.ICubicConditionHolder;
import org.l2jmobius.gameserver.entity.cubic.conditions.HealthCondition;
import org.l2jmobius.gameserver.entity.cubic.conditions.HpCondition;
import org.l2jmobius.gameserver.entity.cubic.conditions.HpCondition.HpConditionType;
import org.l2jmobius.gameserver.entity.cubic.conditions.RangeCondition;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of cubic data from XML files.<br>
 * It provides a structured way to initialize {@code CubicTemplate} objects for use in the game server.
 * @author UnAfraid
 */
public class CubicData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(CubicData.class.getName());
	
	private volatile Map<Integer, Map<Integer, CubicTemplate>> _cubics = Collections.emptyMap();
	private volatile Map<Integer, Map<Integer, CubicTemplate>> _loadingCubics;
	
	/**
	 * Initializes a new instance of the {@code CubicData} class.<br>
	 * This constructor automatically calls the {@code load()} method to populate data.
	 */
	protected CubicData()
	{
		load();
	}
	
	/**
	 * Loads all cubic templates from the data directory.<br>
	 * This method parses the XML files and updates the internal cache.<br>
	 * It ensures that only valid data is loaded into the {@code _cubics} map.
	 */
	@Override
	public synchronized void load()
	{
		final Map<Integer, Map<Integer, CubicTemplate>> loadedCubics = new ConcurrentHashMap<>();
		_loadingCubics = loadedCubics;
		try
		{
			parseDatapackDirectory("data/stats/cubics", true);
			int count = 0;
			for (Map<Integer, CubicTemplate> levels : loadedCubics.values())
			{
				count += levels.size();
			}
			
			if (count == 0)
			{
				LOGGER.warning(getClass().getSimpleName() + ": No cubic templates loaded. Keeping previous data.");
				return;
			}
			
			_cubics = loadedCubics;
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + count + " cubic templates.");
		}
		finally
		{
			_loadingCubics = null;
		}
	}
	
	/**
	 * Parses the XML content from a {@code Document} to populate cubic templates.<br>
	 * This method iterates through all {@code cubic} nodes within the {@code list} element.<br>
	 * It creates new {@code CubicTemplate} objects for each entry found.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed XML content.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "cubic", cubicNode -> parseTemplate(cubicNode, new CubicTemplate(new StatSet(parseAttributes(cubicNode))))));
	}
	
	/**
	 * Parses the XML data for a specific cubic entry.<br>
	 * It identifies and processes conditions and skills within the {@code Node}.<br>
	 * The resulting {@code CubicTemplate} is then stored in the internal map.
	 * @param cubicNode The XML node containing the cubic data.
	 * @param template The {@code CubicTemplate} object to be populated.
	 */
	private void parseTemplate(Node cubicNode, CubicTemplate template)
	{
		forEach(cubicNode, IXmlReader::isNode, innerNode ->
		{
			switch (innerNode.getNodeName())
			{
				case "conditions":
				{
					parseConditions(innerNode, template, template);
					break;
				}
				case "skills":
				{
					parseSkills(innerNode, template);
					break;
				}
			}
		});
		
		final Map<Integer, Map<Integer, CubicTemplate>> loadingCubics = _loadingCubics;
		if (loadingCubics == null)
		{
			LOGGER.warning("Skipping cubic template outside loading context. cubicId: " + template.getId() + " level: " + template.getLevel());
			return;
		}
		
		loadingCubics.computeIfAbsent(template.getId(), key -> new ConcurrentHashMap<>()).put(template.getLevel(), template);
	}
	
	/**
	 * Parses the conditions for a {@code CubicTemplate} from an XML node.<br>
	 * It identifies different condition types like hp, range, and healthPercent.<br>
	 * Each valid condition is added to the provided {@code ICubicConditionHolder}.
	 * @param conditionsNode The XML {@code Node} containing the condition definitions.
	 * @param template The {@code CubicTemplate} being processed.
	 * @param holder The {@code ICubicConditionHolder} where new conditions are stored.
	 */
	private void parseConditions(Node conditionsNode, CubicTemplate template, ICubicConditionHolder holder)
	{
		forEach(conditionsNode, IXmlReader::isNode, conditionNode ->
		{
			switch (conditionNode.getNodeName())
			{
				case "hp":
				{
					final NamedNodeMap hpAttrs = conditionNode.getAttributes();
					final HpConditionType type = parseEnum(hpAttrs, HpConditionType.class, "type");
					holder.addCondition(new HpCondition(type, parseInteger(hpAttrs, "percent")));
					break;
				}
				case "range":
				{
					holder.addCondition(new RangeCondition(parseInteger(conditionNode.getAttributes(), "value")));
					break;
				}
				case "healthPercent":
				{
					final NamedNodeMap hpAttrs = conditionNode.getAttributes();
					final int min = parseInteger(hpAttrs, "min");
					final int max = parseInteger(hpAttrs, "max");
					holder.addCondition(new HealthCondition(min, max));
					break;
				}
				default:
				{
					LOGGER.warning("Unsupported cubic condition: " + conditionNode.getNodeName() + " cubicId: " + template.getId() + " level: " + template.getLevel());
					break;
				}
			}
		});
	}
	
	/**
	 * Parses the skills section from an XML node.<br>
	 * It creates {@code CubicSkill} objects and adds them to a {@code CubicTemplate}.<br>
	 * This method also handles nested conditions for each skill.
	 * @param skillsNode The {@code Node} containing the skill definitions.
	 * @param template The {@code CubicTemplate} where skills will be stored.
	 */
	private void parseSkills(Node skillsNode, CubicTemplate template)
	{
		forEach(skillsNode, "skill", skillNode ->
		{
			final CubicSkill skill = new CubicSkill(new StatSet(parseAttributes(skillNode)));
			forEach(skillNode, "conditions", conditionsNode -> parseConditions(conditionsNode, template, skill));
			template.addCubicSkill(skill);
		});
	}
	
	/**
	 * Retrieves a specific {@code CubicTemplate} based on its ID and level.<br>
	 * This method looks up the template in the internal data map.<br>
	 * It returns {@code null} if no matching template is found.
	 * @param id The unique identifier for the cubic.
	 * @param level The specific level of the cubic.
	 * @return The corresponding {@code CubicTemplate} object or {@code null}.
	 */
	public CubicTemplate getCubicTemplate(int id, int level)
	{
		return _cubics.getOrDefault(id, Collections.emptyMap()).get(level);
	}
	
	/**
	 * Provides access to the singleton instance of {@code CubicData}.<br>
	 * Use this method to retrieve the global data manager.
	 * @return The singleton instance of {@code CubicData}.
	 */
	public static CubicData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final CubicData INSTANCE = new CubicData();
	}
}
