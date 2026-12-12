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
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillGroup;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillGroup.EnchantSkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and management of enchantment skill groups from XML data.<br>
 * It maps specific skills to their respective categories for use in the game's enchantment system.
 * @author Micr0, BazookaRpm
 */
public class EnchantSkillGroupsData implements IXmlReader
{
	private final Map<Integer, EnchantSkillGroup> _enchantSkillGroups = new HashMap<>();
	private final Map<Integer, Map<Integer, Integer>> _enchantSkillTrees = new HashMap<>();
	
	/**
	 * Initializes a new instance of {@code EnchantSkillGroupsData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It prepares the data for use by loading necessary configurations.
	 */
	protected EnchantSkillGroupsData()
	{
		load();
	}
	
	/**
	 * This method initializes the data for enchantment skills.<br>
	 * It clears existing holders and parses the {@code data/EnchantSkillGroups.xml} file.<br>
	 * The {@code MAX_ENCHANT_LEVEL} is updated based on the loaded routes.
	 */
	@Override
	public void load()
	{
		_enchantSkillGroups.clear();
		_enchantSkillTrees.clear();
		parseDatapackFile("data/EnchantSkillGroups.xml");
		int routes = 0;
		for (EnchantSkillGroup group : _enchantSkillGroups.values())
		{
			routes += group.getEnchantGroupDetails().size();
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _enchantSkillGroups.size() + " groups and " + routes + " routes.");
	}
	
	/**
	 * Parses the XML document to load enchantment skill data.<br>
	 * It populates the internal maps with skills, stats, and requirements.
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
					if ("group".equalsIgnoreCase(d.getNodeName()))
					{
						final int id = parseInteger(d.getAttributes(), "id");
						EnchantSkillGroup group = _enchantSkillGroups.get(id);
						if (group == null)
						{
							group = new EnchantSkillGroup(id);
							_enchantSkillGroups.put(id, group);
						}
						
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							if ("enchant".equalsIgnoreCase(b.getNodeName()))
							{
								group.addEnchantDetail(new EnchantSkillHolder(new StatSet(parseAttributes(b))));
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * Adds a new enchantment route for a specific skill.<br>
	 * This method creates a route map for the skill if it does not exist.<br>
	 * It then links the provided route to the specified group.
	 * @param skillId The unique identifier of the skill.
	 * @param maxLvL The maximum level for the skill.
	 * @param route The specific route value to assign.
	 * @param group The ID of the enchantment group.
	 * @return The total number of routes in the group, or 0 if the group is missing.
	 */
	public int addNewRouteForSkill(int skillId, int maxLvL, int route, int group)
	{
		Map<Integer, Integer> enchantableSkill = _enchantSkillTrees.get(skillId);
		if (enchantableSkill == null)
		{
			enchantableSkill = new HashMap<>();
			_enchantSkillTrees.put(skillId, enchantableSkill);
		}
		
		final EnchantSkillGroup groupData = _enchantSkillGroups.get(group);
		if (groupData != null)
		{
			enchantableSkill.put(route, group);
			return groupData.getEnchantGroupDetails().size();
		}
		
		LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error while loading generating enchant skill id: " + skillId + "; route: " + route + "; missing group: " + group);
		return 0;
	}
	
	/**
	 * Checks whether enchant routes were registered for a specific skill.<br>
	 * Routes are registered from the {@code enchantGroup} attributes during skill load.
	 * @param skillId The unique identifier of the skill to search for.
	 * @return {@code true} if the skill has at least one enchant route, {@code false} otherwise.
	 */
	public boolean isEnchantable(int skillId)
	{
		return _enchantSkillTrees.containsKey(skillId);
	}
	
	/**
	 * Retrieves a specific {@code EnchantSkillGroup} using its unique identifier.<br>
	 * This method looks up the group in the internal data map.
	 * @param id The unique integer ID of the enchant skill group.
	 * @return The corresponding {@code EnchantSkillGroup} object, or {@code null} if not found.
	 */
	public EnchantSkillGroup getEnchantSkillGroupById(int id)
	{
		return _enchantSkillGroups.get(id);
	}
	
	/**
	 * Provides access to the singleton instance of {@code EnchantSkillGroupsData}.<br>
	 * Use this method to retrieve the global data holder for enchant skills.
	 * @return The single instance of {@code EnchantSkillGroupsData}.
	 */
	public static EnchantSkillGroupsData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final EnchantSkillGroupsData INSTANCE = new EnchantSkillGroupsData();
	}
}
