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
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillLearn;

/**
 * This class handles the loading and parsing of enchantment skill tree data from XML files.<br>
 * It provides the necessary structure for defining how skills are unlocked within the enchantment system.
 * @author Mobius
 */
public class EnchantSkillTreeData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(EnchantSkillTreeData.class.getName());
	
	private final List<EnchantSkillLearn> _enchantSkillTrees = new ArrayList<>();
	
	/**
	 * Initializes a new instance of {@code EnchantSkillTreeData}.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected EnchantSkillTreeData()
	{
		load();
	}
	
	/**
	 * Loads the enchantment skill tree data from the configuration file.<br>
	 * This method clears existing data before parsing the XML file.
	 */
	@Override
	public void load()
	{
		_enchantSkillTrees.clear();
		parseDatapackFile("data/EnchantSkillTreeData.xml");
	}
	
	/**
	 * Parses the provided {@code Document} to load enchant skill data.<br>
	 * This method reads the XML structure and populates the internal list of skills.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the loaded XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		int prevSkillId = -1;
		
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equals(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("skill".equals(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final int id = parseInteger(attrs, "id");
						final int level = parseInteger(attrs, "level");
						final String name = parseString(attrs, "name");
						final int baseLevel = parseInteger(attrs, "baseLevel");
						final int minskillLevel = parseInteger(attrs, "minSkillLevel");
						final int sp = parseInteger(attrs, "sp");
						final int exp = parseInteger(attrs, "exp");
						final byte rate76 = parseByte(attrs, "rate76");
						final byte rate77 = parseByte(attrs, "rate77");
						final byte rate78 = parseByte(attrs, "rate78");
						final byte rate79 = parseByte(attrs, "rate79");
						final byte rate80 = parseByte(attrs, "rate80");
						if (prevSkillId != id)
						{
							prevSkillId = id;
						}
						
						_enchantSkillTrees.add(new EnchantSkillLearn(id, level, minskillLevel, baseLevel, name, sp, exp, rate76, rate77, rate78, rate79, rate80));
					}
				}
			}
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _enchantSkillTrees.size() + " enchant skills.");
	}
	
	/**
	 * Retrieves the list of enchant skills a player can currently learn.<br>
	 * The player must be at least level {@code 76} to see any results.<br>
	 * It checks which skills from the tree meet the required minimum levels based on the player's known skills.
	 * @param player The {@code Player} object to check for skill requirements.
	 * @return A {@code List} of {@code EnchantSkillLearn} objects that are available to the player.
	 */
	public List<EnchantSkillLearn> getAvailableEnchantSkills(Player player)
	{
		if (player.getLevel() < 76)
		{
			return Collections.emptyList();
		}
		
		final List<EnchantSkillLearn> result = new ArrayList<>();
		final List<EnchantSkillLearn> skills = new ArrayList<>();
		skills.addAll(_enchantSkillTrees);
		
		final Collection<Skill> knownSkills = player.getAllSkills();
		for (EnchantSkillLearn skillLearn : skills)
		{
			SEARCH: for (Skill skill : knownSkills)
			{
				if (skill.getId() == skillLearn.getId())
				{
					if ((skill.getSubLevel() > 0 ? skill.getSubLevel() : skill.getLevel()) == skillLearn.getMinSkillLevel())
					{
						// This is the next level of a skill that we know.
						result.add(skillLearn);
					}
					break SEARCH;
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Calculates the SP cost for a specific skill.<br>
	 * This method checks if the player meets the level requirements.<br>
	 * It returns a default value if no matching skill is found.
	 * @param player The {@code Player} object to check.
	 * @param skill The {@code Skill} object to calculate the cost for.
	 * @return The SP cost as an {@code int}.
	 */
	public int getSkillSpCost(Player player, Skill skill)
	{
		int skillCost = 100000000;
		for (EnchantSkillLearn enchantSkillLearn : getAvailableEnchantSkills(player))
		{
			if (enchantSkillLearn.getId() != skill.getId())
			{
				continue;
			}
			
			if (enchantSkillLearn.getLevel() != (skill.getSubLevel() > 0 ? skill.getSubLevel() : skill.getLevel()))
			{
				continue;
			}
			
			if (76 > player.getLevel())
			{
				continue;
			}
			
			skillCost = enchantSkillLearn.getSpCost();
		}
		
		return skillCost;
	}
	
	/**
	 * Calculates the experience cost for a specific skill.<br>
	 * This method checks if the {@code Player} meets the level requirements.<br>
	 * It returns the experience value from the matching {@code EnchantSkillLearn} data.<br>
	 * If no match is found, it returns a default high value.
	 * @param player The {@code Player} object to check for requirements.
	 * @param skill The {@code Skill} being queried for its cost.
	 * @return The experience cost as an {@code int}.
	 */
	public int getSkillExpCost(Player player, Skill skill)
	{
		int skillCost = 100000000;
		for (EnchantSkillLearn enchantSkillLearn : getAvailableEnchantSkills(player))
		{
			if (enchantSkillLearn.getId() != skill.getId())
			{
				continue;
			}
			
			if (enchantSkillLearn.getLevel() != (skill.getSubLevel() > 0 ? skill.getSubLevel() : skill.getLevel()))
			{
				continue;
			}
			
			if (76 > player.getLevel())
			{
				continue;
			}
			
			skillCost = enchantSkillLearn.getExp();
		}
		
		return skillCost;
	}
	
	/**
	 * Retrieves the specific learning rate for a skill.<br>
	 * This method checks if the {@code Skill} belongs to an available enchantment tree for the {@code Player}.<br>
	 * It returns the rate associated with that specific skill level.
	 * @param player The {@code Player} who is attempting to learn the skill.
	 * @param skill The {@code Skill} being checked for its learning rate.
	 * @return The learning rate as a {@code byte}, or 0 if no rate is found.
	 */
	public byte getSkillRate(Player player, Skill skill)
	{
		for (EnchantSkillLearn enchantSkillLearn : getAvailableEnchantSkills(player))
		{
			if (enchantSkillLearn.getId() != skill.getId())
			{
				continue;
			}
			
			if (enchantSkillLearn.getLevel() != (skill.getSubLevel() > 0 ? skill.getSubLevel() : skill.getLevel()))
			{
				continue;
			}
			
			return enchantSkillLearn.getRate(player);
		}
		
		return 0;
	}
	
	/**
	 * Provides access to the singleton instance of {@code EnchantSkillTreeData}.<br>
	 * Use this method to get the global data for enchantment skills.
	 * @return The single instance of {@code EnchantSkillTreeData}.
	 */
	public static EnchantSkillTreeData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final EnchantSkillTreeData INSTANCE = new EnchantSkillTreeData();
	}
}
