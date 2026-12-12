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

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;

/**
 * Holds the skill learning data for all {@code NPC} entities.<br>
 * The catalog is published as an immutable snapshot only after the source XML passes validation.<br>
 * A failed load therefore keeps the previously active data instead of leaving readers with partial entries.
 * @author BazookaRpm
 */
public class SkillLearnData implements IXmlReader
{
	// Catalog State.
	private volatile Map<Integer, List<PlayerClass>> _skillLearn = Collections.emptyMap();
	
	/**
	 * Initializes the {@code SkillLearnData} object.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected SkillLearnData()
	{
		load();
	}
	
	/**
	 * Loads the skill learn data from the XML file.<br>
	 * The active catalog is replaced only when the file parses and validates successfully.
	 */
	@Override
	public synchronized void load()
	{
		final Map<Integer, List<PlayerClass>> previous = _skillLearn;
		parseDatapackFile("data/SkillLearn.xml");
		if (_skillLearn == previous)
		{
			LOGGER.warning("SkillLearnData: No skill learn data was loaded. Keeping the active catalog.");
			return;
		}
		
		LOGGER.info("SkillLearnData: Loaded " + _skillLearn.size() + " skill learn data.");
	}
	
	/**
	 * Parses the XML content from a {@code Document} and publishes a validated catalog.<br>
	 * It reads NPC IDs and their associated player classes from the file structure.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		if (document == null)
		{
			LOGGER.warning("SkillLearnData: Cannot parse a null XML document.");
			return;
		}
		
		final Node rootNode = document.getDocumentElement();
		if ((rootNode == null) || !"list".equalsIgnoreCase(rootNode.getNodeName()))
		{
			throw new IllegalArgumentException("SkillLearnData: Invalid root node in " + getFilePath(file) + ". Expected list.");
		}
		
		final Map<Integer, List<PlayerClass>> skillLearn = new HashMap<>();
		for (Node npcNode = rootNode.getFirstChild(); npcNode != null; npcNode = npcNode.getNextSibling())
		{
			if (!"npc".equalsIgnoreCase(npcNode.getNodeName()))
			{
				continue;
			}
			
			final Integer npcId = parseInteger(npcNode.getAttributes(), "id");
			if ((npcId == null) || (npcId.intValue() <= 0))
			{
				throw new IllegalArgumentException("SkillLearnData: Missing or invalid NPC ID in " + getFilePath(file) + ".");
			}
			
			if (skillLearn.containsKey(npcId))
			{
				throw new IllegalArgumentException("SkillLearnData: Duplicate NPC ID " + npcId + " in " + getFilePath(file) + ".");
			}
			
			skillLearn.put(npcId, parseClassIds(npcNode, npcId, file));
		}
		
		if (skillLearn.isEmpty())
		{
			throw new IllegalArgumentException("SkillLearnData: No NPC entries were found in " + getFilePath(file) + ".");
		}
		
		_skillLearn = Collections.unmodifiableMap(skillLearn);
	}
	
	/**
	 * Retrieves the list of {@code PlayerClass} types that can learn skills from a specific NPC.<br>
	 * This method looks up data based on the provided {@code npcId}.<br>
	 * It returns {@code null} if no data is found for the given ID.
	 * @param npcId The unique identifier of the NPC.
	 * @return An unmodifiable {@code List} of {@code PlayerClass} objects, or {@code null} if not found.
	 */
	public List<PlayerClass> getSkillLearnData(int npcId)
	{
		return _skillLearn.get(npcId);
	}
	
	/**
	 * Reads every {@code classId} child of an NPC node.<br>
	 * Unknown and duplicate class IDs are rejected, as well as NPC entries without any class.
	 * @param npcNode The XML node representing a single NPC.
	 * @param npcId The identifier of the NPC being parsed.
	 * @param file The {@code File} source of the XML data.
	 * @return An unmodifiable {@code List} holding the classes taught by the NPC.
	 */
	private List<PlayerClass> parseClassIds(Node npcNode, Integer npcId, File file)
	{
		final List<PlayerClass> classIds = new ArrayList<>();
		for (Node classNode = npcNode.getFirstChild(); classNode != null; classNode = classNode.getNextSibling())
		{
			if (!"classId".equalsIgnoreCase(classNode.getNodeName()))
			{
				continue;
			}
			
			final String classIdValue = classNode.getTextContent().trim();
			final int classId;
			try
			{
				classId = Integer.parseInt(classIdValue);
			}
			catch (NumberFormatException e)
			{
				throw new IllegalArgumentException("SkillLearnData: Invalid class ID \"" + classIdValue + "\" for NPC " + npcId + " in " + getFilePath(file) + ".", e);
			}
			
			final PlayerClass playerClass = PlayerClass.getPlayerClass(classId);
			if (playerClass == null)
			{
				throw new IllegalArgumentException("SkillLearnData: Unknown class ID " + classId + " for NPC " + npcId + " in " + getFilePath(file) + ".");
			}
			
			if (classIds.contains(playerClass))
			{
				throw new IllegalArgumentException("SkillLearnData: Duplicate class ID " + classId + " for NPC " + npcId + " in " + getFilePath(file) + ".");
			}
			
			classIds.add(playerClass);
		}
		
		if (classIds.isEmpty())
		{
			throw new IllegalArgumentException("SkillLearnData: NPC " + npcId + " has no class IDs in " + getFilePath(file) + ".");
		}
		
		return Collections.unmodifiableList(classIds);
	}
	
	/**
	 * Converts a {@code File} object into its absolute path string.<br>
	 * Returns the string {@code <unknown>} if the input is {@code null}.
	 * @param file The {@code File} to describe.
	 * @return The absolute path, or {@code <unknown>} when the file is not available.
	 */
	private String getFilePath(File file)
	{
		return file != null ? file.getAbsolutePath() : "<unknown>";
	}
	
	/**
	 * Provides access to the singleton instance of {@code SkillLearnData}.<br>
	 * Use this method to get the global data container for skill learning.
	 * @return The single instance of {@code SkillLearnData}.
	 */
	public static SkillLearnData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SkillLearnData INSTANCE = new SkillLearnData();
	}
}
