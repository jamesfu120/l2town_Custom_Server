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
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.RelicCouponHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and storage of relic coupon data from XML files.<br>
 * It provides the necessary information for creating {@code RelicCouponHolder} objects.
 * @author Liamxroy
 */
public class RelicCouponData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(RelicCouponData.class.getName());
	
	private static final Map<Integer, RelicCouponHolder> RELIC_COUPONS = new HashMap<>();
	
	/**
	 * This is the default constructor for {@code RelicCouponData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected RelicCouponData()
	{
		load();
	}
	
	/**
	 * Loads the relic coupon data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs a message if any coupons are successfully loaded.
	 */
	@Override
	public void load()
	{
		RELIC_COUPONS.clear();
		parseDatapackFile("data/RelicCouponData.xml");
		
		if (!RELIC_COUPONS.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + RELIC_COUPONS.size() + " relic coupon data.");
		}
	}
	
	/**
	 * Parses a {@code Document} to load relic coupon data.<br>
	 * This method reads the XML structure and populates the internal map.<br>
	 * It validates that each item ID exists in the system.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "coupon", couponNode ->
		{
			// Initialize a StatSet with attributes from the coupon element.
			final StatSet set = new StatSet(parseAttributes(couponNode));
			
			// Retrieve the itemId and check if the item exists.
			final int itemId = set.getInt("itemId");
			if (ItemData.getInstance().getTemplate(itemId) == null)
			{
				LOGGER.info(getClass().getSimpleName() + ": Could not find coupon with item id " + itemId + ".");
				return; // Skip processing if item does not exist.
			}
			
			// Retrieve relicId with a default of 0 if not specified.
			final int relicId = set.getInt("relicId", 0);
			
			// Store the RelicCouponHolder in the RELIC_COUPONS map.
			RELIC_COUPONS.put(itemId, new RelicCouponHolder(itemId, relicId));
		}));
	}
	
	/**
	 * Retrieves a {@code RelicCouponHolder} based on a specific coupon ID.<br>
	 * This method looks up the data in the internal map.
	 * @param itemId The unique identifier for the coupon.
	 * @return The corresponding {@code RelicCouponHolder} or {@code null} if not found.
	 */
	public RelicCouponHolder getRelicIdFromCouponId(int itemId)
	{
		return RELIC_COUPONS.get(itemId);
	}
	
	/**
	 * Provides access to the singleton instance of {@code RelicCouponData}.<br>
	 * Use this method to retrieve the global data holder.
	 * @return The single instance of {@code RelicCouponData}.
	 */
	public static RelicCouponData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RelicCouponData INSTANCE = new RelicCouponData();
	}
}
