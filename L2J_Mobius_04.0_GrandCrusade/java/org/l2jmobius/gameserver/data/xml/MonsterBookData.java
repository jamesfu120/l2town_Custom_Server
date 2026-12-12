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
import java.util.List;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.MonsterBookCardHolder;
import org.l2jmobius.gameserver.data.holders.MonsterBookRewardHolder;
import org.l2jmobius.gameserver.mechanics.script.Faction;

/**
 * This class handles the parsing and storage of monster book data from XML files.<br>
 * It maps configuration values to {@code MonsterBookCardHolder} and {@code MonsterBookRewardHolder} objects.
 * @author Mobius
 */
public class MonsterBookData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(MonsterBookData.class.getName());
	private final List<MonsterBookCardHolder> _monsterBook = new ArrayList<>();
	
	/**
	 * Initializes a new instance of {@code MonsterBookData}.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected MonsterBookData()
	{
		load();
	}
	
	/**
	 * Loads the monster book data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of cards loaded to the logger.
	 */
	@Override
	public void load()
	{
		_monsterBook.clear();
		parseDatapackFile("data/MonsterBook.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _monsterBook.size() + " monster data.");
	}
	
	/**
	 * Parses the XML content from a {@code Document} and populates the monster book data.<br>
	 * This method reads card information and rewards from the provided file structure.
	 * @param document The {@code Document} object containing the XML data to be parsed.
	 * @param file The {@code File} associated with the loaded XML content.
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
					if ("card".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final int itemId = parseInteger(attrs, "id");
						final int monster = parseInteger(attrs, "monster");
						final String faction = parseString(attrs, "faction");
						final MonsterBookCardHolder card = new MonsterBookCardHolder(itemId, monster, Faction.valueOf(faction));
						if (NpcData.getInstance().getTemplate(monster) == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Could not find NPC template with id " + monster + ".");
						}
						
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							if ("rewards".equalsIgnoreCase(b.getNodeName()))
							{
								final NamedNodeMap rewardAttrs = b.getAttributes();
								final int kills = parseInteger(rewardAttrs, "kills");
								final Long exp = parseLong(rewardAttrs, "exp");
								final int sp = parseInteger(rewardAttrs, "sp");
								final int points = parseInteger(rewardAttrs, "points");
								card.addReward(new MonsterBookRewardHolder(kills, exp, sp, points));
							}
						}
						
						_monsterBook.add(card);
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the list of all monster book cards.<br>
	 * This method returns the internal collection of {@code MonsterBookCardHolder} objects.
	 * @return a {@code List} containing all loaded {@code MonsterBookCardHolder} instances.
	 */
	public List<MonsterBookCardHolder> getMonsterBookCards()
	{
		return _monsterBook;
	}
	
	/**
	 * Retrieves a specific {@code MonsterBookCardHolder} based on the provided ID.<br>
	 * This method searches through all loaded cards to find a match.<br>
	 * It returns {@code null} if no card is found for that ID.
	 * @param monsterId The unique identifier of the monster to search for.
	 * @return The matching {@code MonsterBookCardHolder} or {@code null}.
	 */
	public MonsterBookCardHolder getMonsterBookCardByMonsterId(int monsterId)
	{
		for (MonsterBookCardHolder card : _monsterBook)
		{
			if (card.getMonsterId() == monsterId)
			{
				return card;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a specific monster book card from the loaded data.<br>
	 * It searches for a card that matches the provided unique identifier.
	 * @param cardId The unique ID of the card to find.
	 * @return The matching {@code MonsterBookCardHolder} object, or {@code null} if no match is found.
	 */
	public MonsterBookCardHolder getMonsterBookCardById(int cardId)
	{
		for (MonsterBookCardHolder card : _monsterBook)
		{
			if (card.getId() == cardId)
			{
				return card;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the global instance of {@code MonsterBookData}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access monster book data from anywhere in the code.
	 * @return The single instance of {@code MonsterBookData}.
	 */
	public static MonsterBookData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final MonsterBookData INSTANCE = new MonsterBookData();
	}
}
