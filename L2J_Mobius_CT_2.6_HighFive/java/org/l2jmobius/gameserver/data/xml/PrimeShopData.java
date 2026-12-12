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
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.holders.PrimeShopProductHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of {@code PrimeShop} data from XML files.<br>
 * It maps configuration entries to {@code PrimeShopItem} objects for use in the game server.
 * @author Mobius, BazookaRpm
 */
public class PrimeShopData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PrimeShopData.class.getName());
	private final Map<Integer, PrimeShopProductHolder> _products = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code PrimeShopData} class.<br>
	 * This constructor automatically calls the {@code load()} method to populate data.
	 */
	protected PrimeShopData()
	{
		load();
	}
	
	/**
	 * Loads the prime shop data from the configuration file.<br>
	 * This method clears existing items and parses {@code data/PrimeShop.xml}.<br>
	 * It logs a message indicating how many items were loaded or if the system is disabled.
	 */
	@Override
	public void load()
	{
		_products.clear();
		
		if (!GeneralConfig.ENABLE_PRIME_SHOP)
		{
			return;
		}
		
		parseDatapackFile("data/PrimeShop.xml");
	}
	
	/**
	 * Parses the provided {@code Document} to load shop data.<br>
	 * This method reads XML nodes and populates the internal item map.<br>
	 * It checks for enabled lists and processes each item entry.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node a = document.getFirstChild(); a != null; a = a.getNextSibling())
		{
			if ("list".equalsIgnoreCase(a.getNodeName()))
			{
				for (Node b = a.getFirstChild(); b != null; b = b.getNextSibling())
				{
					if ("product".equalsIgnoreCase(b.getNodeName()))
					{
						final StatSet set = new StatSet(parseAttributes(b));
						final Integer productId = set.getInt("id");
						_products.put(productId, new PrimeShopProductHolder(productId, set.getInt("category"), set.getInt("points"), set.getInt("item"), set.getInt("count")));
					}
				}
			}
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _products.size() + " products.");
	}
	
	/**
	 * Retrieves all products from the shop.<br>
	 * This method returns a collection of every item loaded into the data.
	 * @return A {@code Collection} containing all {@code PrimeShopProductHolder} objects.
	 */
	public Collection<PrimeShopProductHolder> getAllItems()
	{
		return _products.values();
	}
	
	/**
	 * Retrieves a product from the shop based on its unique identifier.<br>
	 * This method looks up the ID in the internal product map.
	 * @param id The unique integer ID of the product to find.
	 * @return The {@code PrimeShopProductHolder} associated with the ID, or {@code null} if not found.
	 */
	public PrimeShopProductHolder getProduct(int id)
	{
		return _products.get(id);
	}
	
	/**
	 * Provides access to the singleton instance of {@code PrimeShopData}.<br>
	 * This method ensures that only one instance of the data is used throughout the application.
	 * @return The global instance of {@code PrimeShopData}.
	 */
	public static PrimeShopData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PrimeShopData INSTANCE = new PrimeShopData();
	}
}
