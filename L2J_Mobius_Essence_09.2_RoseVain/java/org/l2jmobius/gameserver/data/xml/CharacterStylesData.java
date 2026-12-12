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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the loading and management of character style data from XML files.<br>
 * It provides a centralized repository for mapping styles to various game entities like items and skills.
 * @author Brado
 */
public class CharacterStylesData implements IXmlReader
{
	private final Map<CharacterStyleCategoryType, List<CharacterStyleDataHolder>> STYLES = new HashMap<>();
	private final Map<CharacterStyleCategoryType, ItemHolder> SWAP_COST_HOLDER = new HashMap<>();
	
	private final ConcurrentMap<Integer, Integer> _cachedWeaponMap = new ConcurrentHashMap<>();
	private final ConcurrentMap<Integer, SkillHolder> _cachedKillEffectMap = new ConcurrentHashMap<>();
	
	/**
	 * Initializes a new instance of {@code CharacterStylesData}.<br>
	 * This constructor calls the {@code load()} method.<br>
	 * It also triggers the {@code buildCacheMaps()} method.
	 */
	public CharacterStylesData()
	{
		load();
		buildCacheMaps();
	}
	
	/**
	 * Loads the character style data from the default XML file.<br>
	 * This method clears existing data and parses {@code data/CharacterStylesData.xml}.<br>
	 * It logs the total number of styles loaded to the console.
	 */
	@Override
	public void load()
	{
		STYLES.clear();
		SWAP_COST_HOLDER.clear();
		parseDatapackFile("data/CharacterStylesData.xml");
		
		final String className = getClass().getSimpleName();
		LOGGER.info(className + ": Loaded " + STYLES.size() + " Character Styles.");
		for (CharacterStyleCategoryType type : STYLES.keySet())
		{
			LOGGER.info(className + ":   " + type + " -> " + STYLES.get(type).size() + " styles.");
		}
	}
	
	/**
	 * Loads a specific datapack from the file system.<br>
	 * This method uses the provided {@code relativePath} to locate and parse the data.
	 * @param relativePath The path to the datapack file.
	 */
	public void loadDatapack(String relativePath)
	{
		parseDatapackFile(relativePath);
	}
	
	/**
	 * Parses the provided {@code Document} to populate character style data.<br>
	 * This method reads categories and styles from an XML file structure.<br>
	 * It populates internal maps with style information and costs.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final Node root = document.getDocumentElement();
		if (root == null)
		{
			return;
		}
		
		forEach(root, "category", categoryNode ->
		{
			final NamedNodeMap catAttr = categoryNode.getAttributes();
			final String typeStr = parseString(catAttr, "type", null);
			if ((typeStr == null) || typeStr.isEmpty())
			{
				return;
			}
			
			final CharacterStyleCategoryType type = CharacterStyleCategoryType.from(typeStr);
			final List<CharacterStyleDataHolder> stylesList = STYLES.computeIfAbsent(type, k -> new ArrayList<>());
			
			final Integer styleCostId = parseInteger(catAttr, "swapCostId", 0);
			final Long styleCostCount = parseLong(catAttr, "swapCostCount", 0L);
			if ((styleCostId != null) && (styleCostCount != null) && (styleCostId > 0) && (styleCostCount > 0))
			{
				SWAP_COST_HOLDER.put(type, new ItemHolder(styleCostId, styleCostCount));
			}
			forEach(categoryNode, "style", styleNode ->
			{
				final NamedNodeMap sAttr = styleNode.getAttributes();
				final Integer styleId = parseInteger(sAttr, "styleId");
				if (styleId == null)
				{
					return;
				}
				final String name = parseString(sAttr, "name", "");
				final Integer shiftWeaponId = parseInteger(sAttr, "shiftWeaponId", 0);
				final WeaponType weaponType = parseEnum(sAttr, WeaponType.class, "weaponType", WeaponType.NONE);
				final Integer skillId = parseInteger(sAttr, "skillId", 0);
				final Integer skillLevel = parseInteger(sAttr, "skillLevel", 0);
				
				final List<ItemHolder> cost = new ArrayList<>();
				forEach(styleNode, "cost", costNode -> forEach(costNode, "item", itemNode ->
				{
					final NamedNodeMap iAttr = itemNode.getAttributes();
					final Integer itemId = parseInteger(iAttr, "id");
					final Long count = parseLong(iAttr, "count", 1L);
					if (itemId != null)
					{
						cost.add(new ItemHolder(itemId, (count != null) ? count : 1L));
					}
				}));
				CharacterStyleDataHolder holder = null;
				switch (type)
				{
					case APPEARANCE_WEAPON:
					{
						holder = new CharacterStyleDataHolder(styleId, name, shiftWeaponId, weaponType, cost);
						break;
					}
					case KILL_EFFECT:
					{
						final SkillHolder sHolder = new SkillHolder(skillId, skillLevel);
						holder = new CharacterStyleDataHolder(styleId, name, sHolder, cost);
						break;
					}
					default:
					{
						holder = new CharacterStyleDataHolder(styleId, name, cost);
						break;
					}
				}
				stylesList.add(holder);
			});
		});
	}
	
	/**
	 * Initializes the internal cache maps for weapon and kill effect styles.<br>
	 * This method clears existing data and populates {@code _cachedWeaponMap} and {@code _cachedKillEffectMap}.<br>
	 * It iterates through all {@code CharacterStyleCategoryType} values to build these caches.
	 */
	public void buildCacheMaps()
	{
		_cachedWeaponMap.clear();
		_cachedKillEffectMap.clear();
		for (CharacterStyleCategoryType styleType : CharacterStyleCategoryType.values())
		{
			final List<CharacterStyleDataHolder> list = STYLES.get(styleType);
			if (!list.isEmpty())
			{
				if (styleType == CharacterStyleCategoryType.APPEARANCE_WEAPON)
				{
					for (CharacterStyleDataHolder listEntry : list)
					{
						_cachedWeaponMap.putIfAbsent(listEntry.getStyleId(), listEntry.getShiftWeaponId());
					}
				}
				else if (styleType == CharacterStyleCategoryType.KILL_EFFECT)
				{
					for (CharacterStyleDataHolder listEntry : list)
					{
						_cachedKillEffectMap.putIfAbsent(listEntry.getStyleId(), listEntry.getSkillHolder());
					}
				}
			}
		}
		
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Cached " + _cachedWeaponMap.size() + " Weapon Styles.");
		LOGGER.info(simpleName + ": Cached " + _cachedKillEffectMap.size() + " Kill Effect Styles.");
	}
	
	/**
	 * Retrieves the weapon style associated with a specific style ID.<br>
	 * This method looks up the value in the internal cache.<br>
	 * It returns {@code 0} if no matching style is found.
	 * @param styleId The unique identifier for the character style.
	 * @return The integer representing the weapon style or {@code 0}.
	 */
	public int getWeaponStyleByStyleId(int styleId)
	{
		return _cachedWeaponMap.getOrDefault(styleId, 0);
	}
	
	/**
	 * Retrieves the kill effect style associated with a specific ID.<br>
	 * This method looks up the data in the internal cache.
	 * @param styleId The unique identifier for the style.
	 * @return The {@code SkillHolder} corresponding to the provided {@code styleId}, or {@code null} if not found.
	 */
	public SkillHolder getKillEffectStyleByStyleId(int styleId)
	{
		return _cachedKillEffectMap.get(styleId);
	}
	
	/**
	 * Retrieves a list of styles based on the provided category.<br>
	 * If no styles exist for the category, an empty list is returned.
	 * @param category The {@code CharacterStyleCategoryType} to filter by.
	 * @return A {@code List} of {@code CharacterStyleDataHolder} objects.
	 */
	public List<CharacterStyleDataHolder> getStylesByCategory(CharacterStyleCategoryType category)
	{
		return STYLES.getOrDefault(category, Collections.emptyList());
	}
	
	/**
	 * Retrieves a specific character style based on its category and unique ID.<br>
	 * This method searches through all styles in the provided {@code category}.<br>
	 * It returns the matching {@code CharacterStyleDataHolder} if found.
	 * @param category The {@code CharacterStyleCategoryType} to search within.
	 * @param styleId The unique integer identifier for the style.
	 * @return The matching {@code CharacterStyleDataHolder} or {@code null} if no match exists.
	 */
	public CharacterStyleDataHolder getSpecificStyleByCategoryAndId(CharacterStyleCategoryType category, int styleId)
	{
		for (CharacterStyleDataHolder holder : getStylesByCategory(category))
		{
			if (holder._styleId == styleId)
			{
				return holder;
			}
		}
		return null;
	}
	
	/**
	 * Retrieves the item used for swapping costs based on a specific category.<br>
	 * This method looks up the {@code ItemHolder} associated with the provided {@code CharacterStyleCategoryType}.
	 * @param category The category type to look up.
	 * @return The {@code ItemHolder} for the given category, or {@code null} if not found.
	 */
	public ItemHolder getSwapCostItemByCategory(CharacterStyleCategoryType category)
	{
		return SWAP_COST_HOLDER.get(category);
	}
	
	/**
	 * Provides access to the singleton instance of {@code CharacterStylesData}.<br>
	 * Use this method to retrieve the global data manager for character styles.
	 * @return The single shared instance of {@code CharacterStylesData}.
	 */
	public static CharacterStylesData getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final CharacterStylesData INSTANCE = new CharacterStylesData();
	}
}
