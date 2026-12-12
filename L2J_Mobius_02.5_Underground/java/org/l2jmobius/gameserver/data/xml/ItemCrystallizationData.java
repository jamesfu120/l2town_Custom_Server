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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.enums.CrystallizationType;
import org.l2jmobius.gameserver.data.holders.CrystallizationDataHolder;
import org.l2jmobius.gameserver.entity.item.Armor;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.CrystalType;

/**
 * This class handles the loading and storage of crystallization data from XML files.<br>
 * It defines how items are transformed or modified during the crystallization process.
 * @author UnAfraid
 */
public class ItemCrystallizationData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(ItemCrystallizationData.class.getName());
	
	private final Map<CrystalType, Map<CrystallizationType, List<ItemChanceHolder>>> _crystallizationTemplates = new EnumMap<>(CrystalType.class);
	private final Map<Integer, CrystallizationDataHolder> _items = new HashMap<>();
	
	/**
	 * This is a protected constructor for the {@code ItemCrystallizationData} class.<br>
	 * It automatically calls the {@code load()} method to initialize data.<br>
	 * Use this constructor when creating an instance of {@code ItemCrystallizationData}.
	 */
	protected ItemCrystallizationData()
	{
		load();
	}
	
	/**
	 * Loads the crystallization data from the configuration files.<br>
	 * This method clears existing data and parses the required XML files.<br>
	 * It then generates all necessary internal data structures.
	 */
	@Override
	public void load()
	{
		_crystallizationTemplates.clear();
		for (CrystalType crystalType : CrystalType.values())
		{
			_crystallizationTemplates.put(crystalType, new EnumMap<>(CrystallizationType.class));
		}
		
		_items.clear();
		parseDatapackFile("data/CrystallizableItems.xml");
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + _crystallizationTemplates.size() + " crystallization templates.");
		LOGGER.info(simpleName + ": Loaded " + _items.size() + " pre-defined crystallizable items.");
		
		// Generate remaining data.
		generateCrystallizationData();
	}
	
	/**
	 * Parses the XML data from a {@code Document} to populate crystallization templates.<br>
	 * This method reads both template and item definitions from the provided file structure.
	 * @param document The {@code Document} object containing the parsed XML content.
	 * @param file The {@code File} source used for identifying the data being processed.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node o = n.getFirstChild(); o != null; o = o.getNextSibling())
				{
					if ("templates".equalsIgnoreCase(o.getNodeName()))
					{
						for (Node d = o.getFirstChild(); d != null; d = d.getNextSibling())
						{
							if ("crystallizable_template".equalsIgnoreCase(d.getNodeName()))
							{
								final NamedNodeMap dAttrs = d.getAttributes();
								final CrystalType crystalType = parseEnum(dAttrs, CrystalType.class, "crystalType");
								final CrystallizationType crystallizationType = parseEnum(dAttrs, CrystallizationType.class, "crystallizationType");
								final List<ItemChanceHolder> crystallizeRewards = new ArrayList<>();
								for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
								{
									if ("item".equalsIgnoreCase(c.getNodeName()))
									{
										final NamedNodeMap attrs = c.getAttributes();
										final int itemId = parseInteger(attrs, "id");
										final long itemCount = parseLong(attrs, "count");
										final double itemChance = parseDouble(attrs, "chance");
										crystallizeRewards.add(new ItemChanceHolder(itemId, itemChance, itemCount));
									}
								}
								
								_crystallizationTemplates.get(crystalType).put(crystallizationType, crystallizeRewards);
							}
						}
					}
					else if ("items".equalsIgnoreCase(o.getNodeName()))
					{
						for (Node d = o.getFirstChild(); d != null; d = d.getNextSibling())
						{
							if ("crystallizable_item".equalsIgnoreCase(d.getNodeName()))
							{
								final NamedNodeMap dAttrs = d.getAttributes();
								final int id = parseInteger(dAttrs, "id");
								final List<ItemChanceHolder> crystallizeRewards = new ArrayList<>();
								for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
								{
									if ("item".equalsIgnoreCase(c.getNodeName()))
									{
										final NamedNodeMap attrs = c.getAttributes();
										final int itemId = parseInteger(attrs, "id");
										final long itemCount = parseLong(attrs, "count");
										final double itemChance = parseDouble(attrs, "chance");
										crystallizeRewards.add(new ItemChanceHolder(itemId, itemChance, itemCount));
									}
								}
								
								_items.put(id, new CrystallizationDataHolder(id, crystallizeRewards));
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * Returns the total number of crystallization templates loaded.<br>
	 * This count represents the size of the {@code _crystallizationTemplates} map.
	 * @return The number of loaded templates as an {@code int}.
	 */
	public int getLoadedCrystallizationTemplateCount()
	{
		return _crystallizationTemplates.size();
	}
	
	/**
	 * Calculates the final reward list for an item crystallization.<br>
	 * This method adjusts the drop chances and counts based on the crystal count of the {@code ItemTemplate}.<br>
	 * It ensures that if a chance exceeds 100.0, both the chance and the count are scaled proportionally.
	 * @param item The {@code ItemTemplate} being crystallized.
	 * @param crystallizeRewards The base list of {@code ItemChanceHolder} rewards to process.
	 * @return A new {@code List} containing the calculated {@code ItemChanceHolder} rewards, or {@code null} if the input list is null.
	 */
	private List<ItemChanceHolder> calculateCrystallizeRewards(ItemTemplate item, List<ItemChanceHolder> crystallizeRewards)
	{
		if (crystallizeRewards == null)
		{
			return null;
		}
		
		final List<ItemChanceHolder> rewards = new ArrayList<>();
		for (ItemChanceHolder reward : crystallizeRewards)
		{
			double chance = reward.getChance() * item.getCrystalCount();
			long count = reward.getCount();
			if (chance > 100.)
			{
				final double countMul = Math.ceil(chance / 100.);
				chance /= countMul;
				count *= countMul;
			}
			
			rewards.add(new ItemChanceHolder(reward.getId(), chance, count));
		}
		
		return rewards;
	}
	
	/**
	 * Populates the internal item map with crystallization data.<br>
	 * This method iterates through all items in {@code ItemData}.<br>
	 * It identifies weapons and armor that are marked as crystallizable.<br>
	 * New entries are added to the {@code _items} map based on existing templates.
	 */
	private void generateCrystallizationData()
	{
		final int previousCount = _items.size();
		for (ItemTemplate item : ItemData.getInstance().getAllItems())
		{
			// Check if the data has not been generated.
			if (((item instanceof Weapon) || (item instanceof Armor)) && item.isCrystallizable())
			{
				final Integer itemId = item.getId();
				if (!_items.containsKey(itemId))
				{
					final List<ItemChanceHolder> holder = _crystallizationTemplates.get(item.getCrystalType()).get((item instanceof Weapon) ? CrystallizationType.WEAPON : CrystallizationType.ARMOR);
					if (holder != null)
					{
						_items.put(itemId, new CrystallizationDataHolder(itemId, calculateCrystallizeRewards(item, holder)));
					}
				}
			}
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Generated " + (_items.size() - previousCount) + " crystallizable items from templates.");
	}
	
	/**
	 * Retrieves the list of possible rewards for a specific crystallization.<br>
	 * This method looks up the template based on the provided crystal and type.
	 * @param crystalType The type of crystal used for the process.
	 * @param crystallizationType The specific category of crystallization.
	 * @return A {@code List} of {@code ItemChanceHolder} objects representing the rewards.
	 */
	public List<ItemChanceHolder> getCrystallizationTemplate(CrystalType crystalType, CrystallizationType crystallizationType)
	{
		return _crystallizationTemplates.get(crystalType).get(crystallizationType);
	}
	
	/**
	 * Retrieves the crystallization data for a specific item.<br>
	 * This method looks up the data using the provided unique identifier.
	 * @param itemId The unique ID of the item to look up.
	 * @return The {@code CrystallizationDataHolder} associated with the item, or {@code null} if not found.
	 */
	public CrystallizationDataHolder getCrystallizationData(int itemId)
	{
		return _items.get(itemId);
	}
	
	/**
	 * Retrieves the list of rewards for crystallizing a specific item.<br>
	 * This method checks if the item has defined crystallization data.<br>
	 * If no data exists, it returns a default crystal reward based on the item template.
	 * @param item The {@code Item} instance to check for rewards.
	 * @return A {@code List} of {@code ItemChanceHolder} objects containing the rewards.
	 */
	public List<ItemChanceHolder> getCrystallizationRewards(Item item)
	{
		final List<ItemChanceHolder> result = new ArrayList<>();
		final int crystalItemId = item.getTemplate().getCrystalItemId();
		final CrystallizationDataHolder data = getCrystallizationData(item.getId());
		if (data != null)
		{
			// If there are no crystals on the template, add such.
			boolean found = false;
			final List<ItemChanceHolder> items = data.getItems();
			for (ItemChanceHolder holder : items)
			{
				if (holder.getId() == crystalItemId)
				{
					found = true;
					break;
				}
			}
			
			if (!found)
			{
				result.add(new ItemChanceHolder(crystalItemId, 100, item.getCrystalCount()));
			}
			
			result.addAll(items);
		}
		else
		{
			// Add basic crystal reward.
			result.add(new ItemChanceHolder(crystalItemId, 100, item.getCrystalCount()));
		}
		
		return result;
	}
	
	/**
	 * Retrieves the singleton instance of {@code ItemCrystallizationData}.<br>
	 * This method provides a global access point to the crystallization data.
	 * @return The single instance of {@code ItemCrystallizationData}.
	 */
	public static ItemCrystallizationData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final ItemCrystallizationData INSTANCE = new ItemCrystallizationData();
	}
}
