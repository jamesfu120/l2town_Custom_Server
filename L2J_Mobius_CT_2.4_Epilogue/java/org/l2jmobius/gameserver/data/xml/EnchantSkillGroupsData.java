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
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillGroup;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillGroup.EnchantSkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillLearn;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and management of enchantment skill groups from XML data.<br>
 * It maps specific skills to their respective categories for use in the game's enchantment system.
 * @author Micr0, BazookaRpm
 */
public class EnchantSkillGroupsData implements IXmlReader
{
	public static final int NORMAL_ENCHANT_COST_MULTIPLIER = GeneralConfig.NORMAL_ENCHANT_COST_MULTIPLIER;
	public static final int SAFE_ENCHANT_COST_MULTIPLIER = GeneralConfig.SAFE_ENCHANT_COST_MULTIPLIER;
	
	public static final int NORMAL_ENCHANT_BOOK = 6622;
	public static final int SAFE_ENCHANT_BOOK = 9627;
	public static final int CHANGE_ENCHANT_BOOK = 9626;
	public static final int UNTRAIN_ENCHANT_BOOK = 9625;
	
	private final Map<Integer, EnchantSkillGroup> _enchantSkillGroups = new HashMap<>();
	private final Map<Integer, EnchantSkillLearn> _enchantSkillTrees = new HashMap<>();
	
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
	 * This method creates an {@code EnchantSkillLearn} object if it does not exist.<br>
	 * It then links the provided route to the specified group.
	 * @param skillId The unique identifier of the skill.
	 * @param maxLvL The maximum level for the skill.
	 * @param route The specific route value to assign.
	 * @param group The ID of the enchantment group.
	 * @return The total number of routes in the group, or 0 if the group is missing.
	 */
	public int addNewRouteForSkill(int skillId, int maxLvL, int route, int group)
	{
		EnchantSkillLearn enchantableSkill = _enchantSkillTrees.get(skillId);
		if (enchantableSkill == null)
		{
			enchantableSkill = new EnchantSkillLearn(skillId, maxLvL);
			_enchantSkillTrees.put(skillId, enchantableSkill);
		}
		
		final EnchantSkillGroup groupData = _enchantSkillGroups.get(group);
		if (groupData != null)
		{
			enchantableSkill.addNewEnchantRoute(route, group);
			return groupData.getEnchantGroupDetails().size();
		}
		
		LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Error while loading generating enchant skill id: " + skillId + "; route: " + route + "; missing group: " + group);
		return 0;
	}
	
	/**
	 * Retrieves the enchantment data for a specific skill.<br>
	 * It checks if an enchantment exists and if the skill level is high enough.
	 * @param skill The {@code Skill} object to check.
	 * @return The {@code EnchantSkillLearn} object or {@code null} if requirements are not met.
	 */
	public EnchantSkillLearn getSkillEnchantmentForSkill(Skill skill)
	{
		// There is enchantment for this skill and we have the required level of it.
		final EnchantSkillLearn esl = getSkillEnchantmentBySkillId(skill.getId());
		return (esl != null) && (skill.getLevel() >= esl.getBaseLevel()) ? esl : null;
	}
	
	/**
	 * Retrieves the {@code EnchantSkillLearn} data for a specific skill.<br>
	 * This method looks up the enchantment information using the provided ID.
	 * @param skillId The unique identifier of the skill to search for.
	 * @return The {@code EnchantSkillLearn} object associated with the ID, or {@code null} if not found.
	 */
	public EnchantSkillLearn getSkillEnchantmentBySkillId(int skillId)
	{
		return _enchantSkillTrees.get(skillId);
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
	 * Retrieves the SP cost for a specific enchantment skill.<br>
	 * It looks up the skill in the enchantment trees based on its level.<br>
	 * If the skill is not found, it returns {@code Integer.MAX_VALUE}.
	 * @param skill The {@code Skill} object to check for costs.
	 * @return The SP cost as an {@code int}.
	 */
	public int getEnchantSkillSpCost(Skill skill)
	{
		final EnchantSkillLearn enchantSkillLearn = _enchantSkillTrees.get(skill.getId());
		if (enchantSkillLearn != null)
		{
			final EnchantSkillHolder esh = enchantSkillLearn.getEnchantSkillHolder(skill.getLevel());
			if (esh != null)
			{
				return esh.getSpCost();
			}
		}
		
		return Integer.MAX_VALUE;
	}
	
	/**
	 * Retrieves the adena cost for a specific enchantment skill.<br>
	 * It looks up the cost based on the current level of the {@code Skill}.<br>
	 * If no valid data is found, it returns {@code Integer.MAX_VALUE}.
	 * @param skill The {@code Skill} to check for costs.
	 * @return The adena cost as an {@code int}.
	 */
	public int getEnchantSkillAdenaCost(Skill skill)
	{
		final EnchantSkillLearn enchantSkillLearn = _enchantSkillTrees.get(skill.getId());
		if (enchantSkillLearn != null)
		{
			final EnchantSkillHolder esh = enchantSkillLearn.getEnchantSkillHolder(skill.getLevel());
			if (esh != null)
			{
				return esh.getAdenaCost();
			}
		}
		
		return Integer.MAX_VALUE;
	}
	
	/**
	 * Retrieves the enchantment success rate for a specific skill.<br>
	 * This method checks if the {@code Skill} belongs to an enchantment tree.<br>
	 * It calculates the rate based on the {@code Player} stats and current skill level.
	 * @param player The {@code Player} performing the action.
	 * @param skill The {@code Skill} being enchanted.
	 * @return The success rate as a {@code byte}, or 0 if no enchantment data exists.
	 */
	public byte getEnchantSkillRate(Player player, Skill skill)
	{
		final EnchantSkillLearn enchantSkillLearn = _enchantSkillTrees.get(skill.getId());
		if (enchantSkillLearn != null)
		{
			final EnchantSkillHolder esh = enchantSkillLearn.getEnchantSkillHolder(skill.getLevel());
			if (esh != null)
			{
				return esh.getRate(player);
			}
		}
		
		return 0;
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
