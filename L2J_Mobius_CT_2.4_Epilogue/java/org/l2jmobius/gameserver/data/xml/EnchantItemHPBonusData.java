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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.CrystalType;

/**
 * This class handles the loading and parsing of HP bonus data for enchanted items from XML files.<br>
 * It maps specific {@code CrystalType} effects to their corresponding health point increases.
 * @author MrPoke, Zoey76, Mobius
 */
public class EnchantItemHPBonusData implements IXmlReader
{
	private final Map<CrystalType, List<Integer>> _armorHPBonuses = new EnumMap<>(CrystalType.class);
	
	private static final float FULL_ARMOR_MODIFIER = 1.5f; // TODO: Move it to config!
	
	/**
	 * This is the default constructor for {@code EnchantItemHPBonusData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected EnchantItemHPBonusData()
	{
		load();
	}
	
	/**
	 * This method reads data from an XML file.<br>
	 * It populates the internal bonus maps using the provided {@code Document}.<br>
	 * The process identifies specific enchant nodes and their associated values.
	 * @param document The {@code Document} object containing the parsed XML content.
	 * @param file The {@code File} source used for identifying the data context.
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
					if ("enchantHP".equalsIgnoreCase(d.getNodeName()))
					{
						final List<Integer> bonuses = new ArrayList<>(12);
						for (Node e = d.getFirstChild(); e != null; e = e.getNextSibling())
						{
							if ("bonus".equalsIgnoreCase(e.getNodeName()))
							{
								bonuses.add(Integer.parseInt(e.getTextContent()));
							}
						}
						
						_armorHPBonuses.put(parseEnum(d.getAttributes(), CrystalType.class, "grade"), bonuses);
					}
				}
			}
		}
	}
	
	/**
	 * Loads the enchantment HP bonus data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of bonuses loaded to the server log.
	 */
	@Override
	public void load()
	{
		_armorHPBonuses.clear();
		parseDatapackFile("data/stats/enchantHPBonus.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _armorHPBonuses.size() + " enchant HP bonuses.");
	}
	
	/**
	 * Calculates the HP bonus provided by an enchanted item.<br>
	 * This method checks the crystal type and enchantment level of the {@code Item}.<br>
	 * It returns a value based on the defined bonuses for that specific item type.
	 * @param item The {@code Item} to check for bonuses.
	 * @return The total HP bonus as an {@code int}.
	 */
	public int getHPBonus(Item item)
	{
		final ItemTemplate template = item.getTemplate();
		final List<Integer> values = _armorHPBonuses.get(template.getCrystalTypePlus());
		if ((values == null) || values.isEmpty())
		{
			return 0;
		}
		
		final int olyEnchantLevel = item.getOlyEnchantLevel();
		if (olyEnchantLevel <= 0)
		{
			return 0;
		}
		
		final int bonus = values.get(Math.min(olyEnchantLevel, values.size()) - 1);
		if (template.getBodyPart() == BodyPart.FULL_ARMOR)
		{
			return (int) (bonus * FULL_ARMOR_MODIFIER);
		}
		
		return bonus;
	}
	
	/**
	 * Provides access to the singleton instance of this class.<br>
	 * Use this method to get the shared data for enchant item HP bonuses.
	 * @return The single {@code EnchantItemHPBonusData} instance.
	 */
	public static EnchantItemHPBonusData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final EnchantItemHPBonusData INSTANCE = new EnchantItemHPBonusData();
	}
}
