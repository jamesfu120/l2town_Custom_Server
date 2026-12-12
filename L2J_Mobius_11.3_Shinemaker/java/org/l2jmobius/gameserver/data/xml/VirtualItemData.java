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
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.IllusoryEquipmentConfig;
import org.l2jmobius.gameserver.data.holders.VirtualItemHolder;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of virtual item data from XML files.<br>
 * It maps configuration values to {@code VirtualItemHolder} objects for use in the game server.
 * @author CostyKiller
 */
public class VirtualItemData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(VirtualItemData.class.getName());
	
	private static final Map<Integer, VirtualItemHolder> VIRTUAL_ITEMS = new HashMap<>();
	
	/**
	 * This is the default constructor for {@code VirtualItemData}.<br>
	 * It initializes the data object and checks if illusory equipment is enabled.<br>
	 * If enabled, it calls the {@code load()} method to populate the items.
	 */
	protected VirtualItemData()
	{
		if (IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			load();
		}
	}
	
	/**
	 * Loads the virtual item data from the configuration files.<br>
	 * This method clears existing data before parsing new values.<br>
	 * It checks if {@code IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED} is true before loading.<br>
	 * A log message is printed to indicate the number of items loaded or if the system is disabled.
	 */
	@Override
	public void load()
	{
		VIRTUAL_ITEMS.clear();
		
		if (IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED)
		{
			parseDatapackFile("data/VirtualItemData.xml");
		}
		
		if (!VIRTUAL_ITEMS.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + VIRTUAL_ITEMS.size() + " virtual items.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": System is disabled.");
		}
	}
	
	/**
	 * Parses the provided {@code Document} to load virtual items.<br>
	 * It reads data from the XML file and populates the internal item map.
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
					if ("virtualItem".equalsIgnoreCase(d.getNodeName()))
					{
						NamedNodeMap attrs = d.getAttributes();
						Node att;
						final StatSet set = new StatSet();
						for (int i = 0; i < attrs.getLength(); i++)
						{
							att = attrs.item(i);
							set.set(att.getNodeName(), att.getNodeValue());
						}
						
						final int indexMain = parseInteger(attrs, "indexMain");
						int indexSub = 0;
						long slot = 0;
						int itemId = 0;
						int enchant = 0;
						int costVISPoint = 0;
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							attrs = b.getAttributes();
							if ("virtualItemStat".equalsIgnoreCase(b.getNodeName()))
							{
								slot = parseLong(attrs, "slot");
								indexSub = parseInteger(attrs, "indexSub");
								itemId = parseInteger(attrs, "itemId");
								enchant = parseInteger(attrs, "enchant");
								costVISPoint = parseInteger(attrs, "costVISPoint");
							}
						}
						
						final ItemTemplate itemTemplate = ItemData.getInstance().getTemplate(itemId);
						if (itemTemplate != null)
						{
							final VirtualItemHolder template = new VirtualItemHolder(indexMain, slot, indexSub, itemId, enchant, costVISPoint);
							VIRTUAL_ITEMS.put(indexMain, template);
						}
						else
						{
							LOGGER.warning(getClass().getSimpleName() + ": Could not find item template for id " + itemId);
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves a specific virtual item based on its index.<br>
	 * This method looks up the data in the internal map.
	 * @param mainIndex The unique identifier for the virtual item.
	 * @return The {@code VirtualItemHolder} associated with the given index, or {@code null} if not found.
	 */
	public VirtualItemHolder getVirtualItem(int mainIndex)
	{
		return VIRTUAL_ITEMS.get(mainIndex);
	}
	
	/**
	 * Retrieves the unique item ID for a specific virtual item.<br>
	 * This method looks up the item based on its provided index.
	 * @param mainIndex The index of the virtual item to look up.
	 * @return The {@code int} ID of the requested virtual item.
	 */
	public int getVirtualItemId(int mainIndex)
	{
		return VIRTUAL_ITEMS.get(mainIndex).getItemId();
	}
	
	/**
	 * Retrieves the enchantment level of a virtual item.<br>
	 * This method looks up the item using the provided index.
	 * @param mainIndex The unique identifier for the virtual item.
	 * @return The enchantment value of the requested item.
	 */
	public int getVirtualItemEnchant(int mainIndex)
	{
		return VIRTUAL_ITEMS.get(mainIndex).getEnchant();
	}
	
	/**
	 * Retrieves all loaded virtual items.<br>
	 * This method returns a collection of every {@code VirtualItemHolder} stored in the system.
	 * @return A {@code Collection} containing all {@code VirtualItemHolder} objects.
	 */
	public Collection<VirtualItemHolder> getVirtualItems()
	{
		return VIRTUAL_ITEMS.values();
	}
	
	/**
	 * Retrieves the singleton instance of {@code VirtualItemData}.<br>
	 * Use this method to access the global data manager.
	 * @return The single instance of {@code VirtualItemData}.
	 */
	public static VirtualItemData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final VirtualItemData INSTANCE = new VirtualItemData();
	}
}
