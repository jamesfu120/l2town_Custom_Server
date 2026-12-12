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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.costumes.Costume;
import org.l2jmobius.gameserver.mechanics.costumes.CostumeGrade;
import org.l2jmobius.gameserver.mechanics.costumes.Costumes;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the loading and parsing of costume data from XML files.<br>
 * It populates the {@code Costumes} registry with information for various in-game costumes.
 * @author GolbergSoft
 */
public class CostumesData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(CostumesData.class.getName());
	
	private final Map<Integer, Costume> _costumes;
	private final EnumMap<CostumeGrade, Set<Costume>> _costumesGrade;
	
	/**
	 * Loads the costume data from the configuration files.<br>
	 * This method initializes the internal maps for {@code Costume} objects.<br>
	 * It triggers the parsing of the XML documents.
	 */
	@Override
	public void load()
	{
	}
	
	/**
	 * Reads the costume data from the XML file.<br>
	 * This method triggers the loading of {@code data/Costumes.xml}.<br>
	 * It populates the internal costume collections.
	 */
	public void parseCostumeDocument()
	{
		parseDatapackFile("data/Costumes.xml");
	}
	
	/**
	 * Parses costume data from an XML file.<br>
	 * This method iterates through the {@code Document} to find all costume entries.<br>
	 * It uses the provided {@code File} for reference during the parsing process.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} object representing the source of the data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode ->
		{
			for (Node node = listNode.getFirstChild(); node != null; node = node.getNextSibling())
			{
				if ("costume".equals(node.getNodeName()))
				{
					parseCostume(node);
				}
			}
		});
	}
	
	/**
	 * Parses a single costume entry from an XML node.<br>
	 * This method extracts attributes like id and skill to create a new {@code Costume}.<br>
	 * It also handles evolution fees, extraction costs, and grade assignments.
	 * @param node The {@code Node} containing the costume data.
	 */
	private void parseCostume(Node node)
	{
		final NamedNodeMap attrs = node.getAttributes();
		final int id = parseInteger(attrs, "id");
		final int skillId = parseInteger(attrs, "skill");
		final int evolutionFee = parseInteger(attrs, "evolution-fee");
		
		final Node extractNode = Costumes.findChildNodeByName(node, "extract");
		final int extractItem = parseInteger(extractNode.getAttributes(), "item");
		final Set<ItemHolder> extractCost = Costumes.parseExtractCost(extractNode);
		final Skill skill = SkillData.getInstance().getSkill(skillId, 1);
		
		if (skill != null)
		{
			final Costume costume = new Costume(id, skill, evolutionFee, extractItem, extractCost);
			_costumes.put(id, costume);
			final CostumeGrade grade = parseEnum(attrs, CostumeGrade.class, "grade", CostumeGrade.STANDARD);
			_costumesGrade.computeIfAbsent(grade, _ -> new HashSet<>()).add(costume);
		}
		else
		{
			LOGGER.warning("Skill with ID " + skillId + " not found, costume not added.");
		}
	}
	
	/**
	 * Initializes a new instance of {@code CostumesData}.<br>
	 * This constructor sets the internal costume maps.
	 * @param costumes A map linking unique IDs to {@code Costume} objects.
	 * @param costumesGrade A map grouping {@code Costume} objects by their {@code CostumeGrade}.
	 */
	public CostumesData(Map<Integer, Costume> costumes, EnumMap<CostumeGrade, Set<Costume>> costumesGrade)
	{
		_costumes = costumes;
		_costumesGrade = costumesGrade;
	}
}
