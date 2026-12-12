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
import java.util.Map.Entry;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.AbsorbCrystalType;
import org.l2jmobius.gameserver.data.holders.LevelingSoulCrystalInfo;
import org.l2jmobius.gameserver.data.holders.SoulCrystal;
import org.l2jmobius.gameserver.data.holders.SoulCrystalDisplay;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;

/**
 * This class loads and publishes Soul Crystal progression data from an XML datapack.<br>
 * It builds a local state to manage crystal levels, absorption rules, and display entries for quests and admin commands.
 * @author BazookaRpm
 */
public class LevelUpCrystalData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(LevelUpCrystalData.class.getName());
	
	// XML Configuration.
	private static final String DATA_FILE = "data/LevelUpCrystalData.xml";
	private static final String ROOT_NODE = "list";
	private static final String CRYSTAL_NODE = "crystal";
	private static final String NPC_NODE = "npc";
	private static final String ITEM_NODE = "item";
	private static final String DETAIL_NODE = "detail";
	private static final String ITEM_ID_ATTRIBUTE = "itemId";
	private static final String LEVEL_ATTRIBUTE = "level";
	private static final String LEVELED_ITEM_ID_ATTRIBUTE = "leveledItemId";
	private static final String NPC_ID_ATTRIBUTE = "npcId";
	private static final String ABSORB_TYPE_ATTRIBUTE = "absorbType";
	private static final String CHANCE_ATTRIBUTE = "chance";
	private static final String SKILL_ATTRIBUTE = "skill";
	private static final String MAX_LEVEL_ATTRIBUTE = "maxLevel";
	private static final String LEVEL_LIST_ATTRIBUTE = "levelList";
	
	// Default Absorption Values.
	private static final int DEFAULT_CHANCE = 5;
	private static final int MAXIMUM_CHANCE = 100;
	private static final AbsorbCrystalType DEFAULT_ABSORB_TYPE = AbsorbCrystalType.LAST_HIT;
	
	// Loaded Data.
	private static volatile CrystalDataState _data = CrystalDataState.EMPTY;
	
	// Reload Processing.
	private CrystalDataState _parsedData;
	
	/**
	 * Initializes the {@code LevelUpCrystalData} object.<br>
	 * This constructor calls the {@code load()} method to populate the data.
	 */
	protected LevelUpCrystalData()
	{
		load();
	}
	
	/**
	 * Loads the Soul Crystal data from the configuration file.<br>
	 * This method parses the XML and updates the internal state.<br>
	 * It ensures that only valid data is applied to the system.
	 */
	@Override
	public synchronized void load()
	{
		_parsedData = null;
		try
		{
			parseDatapackFile(DATA_FILE);
			if (_parsedData == null)
			{
				LOGGER.warning("Soul Crystal data was not reloaded because the XML could not be parsed: " + DATA_FILE + ".");
				return;
			}
			
			_data = _parsedData;
			LOGGER.info("Soul Crystal data: loaded " + _data.getSoulCrystals().size() + " crystal entries.");
			LOGGER.info("Soul Crystal data: loaded " + _data.getNpcLevelingInfo().size() + " NPC progression entries.");
		}
		finally
		{
			_parsedData = null;
		}
	}
	
	/**
	 * Retrieves the mapping of NPC IDs to their leveling soul crystal information.<br>
	 * This data is loaded from the configuration files during initialization.
	 * @return a {@code Map<Integer, Map<Integer, LevelingSoulCrystalInfo>>} containing the NPC soul info.
	 */
	public Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> getNpcsSoulInfo()
	{
		return _data.getNpcLevelingInfo();
	}
	
	/**
	 * Retrieves the leveling soul crystal information for a specific NPC.<br>
	 * This method looks up data based on the provided unique identifier.
	 * @param npcId The unique ID of the NPC to query.
	 * @return A {@code Map} containing the leveling info, or {@code null} if not found.
	 */
	public Map<Integer, LevelingSoulCrystalInfo> getNpcSoulInfo(int npcId)
	{
		return _data.getNpcLevelingInfo().get(npcId);
	}
	
	/**
	 * Retrieves the collection of all loaded soul crystals.<br>
	 * This method returns a map where the key is the item ID.
	 * @return A {@code Map} containing {@code Integer} IDs and their corresponding {@code SoulCrystal} objects.
	 */
	public Map<Integer, SoulCrystal> getSoulCrystals()
	{
		return _data.getSoulCrystals();
	}
	
	/**
	 * Retrieves a specific {@code SoulCrystal} based on its item ID.<br>
	 * This method looks up the data in the internal crystal map.
	 * @param itemId The unique identifier for the soul crystal.
	 * @return The {@code SoulCrystal} object associated with the provided {@code itemId}, or {@code null} if not found.
	 */
	public SoulCrystal getSoulCrystal(int itemId)
	{
		return _data.getSoulCrystals().get(itemId);
	}
	
	/**
	 * Retrieves the list of soul crystal display information.<br>
	 * This method returns data used for displaying crystals in the game.
	 * @return a {@code List} of {@code SoulCrystalDisplay} objects.
	 */
	public List<SoulCrystalDisplay> getSoulCrystalInfo()
	{
		return _data.getCrystalDisplayInfo();
	}
	
	/**
	 * Parses the provided {@code Document} and updates the internal data state.<br>
	 * This method uses the {@code File} to identify the source of the data.<br>
	 * If the parsing fails, the current data remains unchanged.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final CrystalDataState parsedData = parseData(document, file);
		if (parsedData == null)
		{
			return;
		}
		
		_parsedData = parsedData;
	}
	
	/**
	 * Parses the XML document to extract soul crystal and NPC leveling data.<br>
	 * This method validates the root node and populates the internal data maps.<br>
	 * It returns a new {@code CrystalDataState} object containing the parsed information.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the loaded XML.
	 * @return A {@code CrystalDataState} object, or {@code null} if validation fails.
	 */
	private CrystalDataState parseData(Document document, File file)
	{
		if ((file == null) || !file.exists())
		{
			LOGGER.warning("Soul Crystal data file is missing: " + ((file != null) ? file.getPath() : DATA_FILE) + ".");
			return null;
		}
		
		if (document == null)
		{
			LOGGER.warning("Soul Crystal data document is null for file: " + file.getPath() + ".");
			return null;
		}
		
		final Node rootNode = document.getFirstChild();
		if ((rootNode == null) || !ROOT_NODE.equalsIgnoreCase(rootNode.getNodeName()))
		{
			LOGGER.warning("Invalid Soul Crystal XML root in file: " + file.getPath() + ". Expected: " + ROOT_NODE + ".");
			return null;
		}
		
		final Map<Integer, SoulCrystal> soulCrystals = new HashMap<>();
		final Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> npcLevelingInfo = new HashMap<>();
		for (Node sectionNode = rootNode.getFirstChild(); sectionNode != null; sectionNode = sectionNode.getNextSibling())
		{
			final String sectionName = sectionNode.getNodeName();
			if (CRYSTAL_NODE.equalsIgnoreCase(sectionName))
			{
				parseCrystalSection(sectionNode, soulCrystals, file);
			}
			else if (NPC_NODE.equalsIgnoreCase(sectionName))
			{
				parseNpcSection(sectionNode, npcLevelingInfo, file);
			}
		}
		
		return new CrystalDataState(soulCrystals, npcLevelingInfo, createDisplayInfo(npcLevelingInfo, file));
	}
	
	/**
	 * Parses the crystal section of an XML file.<br>
	 * It populates the {@code soulCrystals} map with new {@code SoulCrystal} objects.<br>
	 * This method validates that each item ID is unique within the provided file.
	 * @param sectionNode The {@code Node} representing the crystal section in the XML.
	 * @param soulCrystals A map to store the parsed {@code SoulCrystal} data.
	 * @param file The {@code File} object used for error reporting during parsing.
	 */
	private void parseCrystalSection(Node sectionNode, Map<Integer, SoulCrystal> soulCrystals, File file)
	{
		for (Node itemNode = sectionNode.getFirstChild(); itemNode != null; itemNode = itemNode.getNextSibling())
		{
			if (!ITEM_NODE.equalsIgnoreCase(itemNode.getNodeName()))
			{
				continue;
			}
			
			final NamedNodeMap attributes = itemNode.getAttributes();
			final Integer itemId = getRequiredIntegerAttribute(attributes, ITEM_ID_ATTRIBUTE, "crystal entry", file);
			if (itemId == null)
			{
				continue;
			}
			
			final String entryDescription = "crystal item " + itemId;
			final Integer level = getRequiredIntegerAttribute(attributes, LEVEL_ATTRIBUTE, entryDescription, file);
			final Integer leveledItemId = getRequiredIntegerAttribute(attributes, LEVELED_ITEM_ID_ATTRIBUTE, entryDescription, file);
			if ((level == null) || (leveledItemId == null))
			{
				continue;
			}
			
			if (soulCrystals.put(itemId, new SoulCrystal(level, itemId, leveledItemId)) != null)
			{
				throw new IllegalArgumentException("Duplicate Soul Crystal item ID " + itemId + " in " + file.getPath() + ".");
			}
		}
	}
	
	/**
	 * Parses the NPC section of the XML data to populate leveling information.<br>
	 * It iterates through each item node and extracts progression details for every unique NPC ID.
	 * @param sectionNode The {@code Node} representing the current XML section being parsed.
	 * @param npcLevelingInfo A map used to store the gathered {@code LevelingSoulCrystalInfo} indexed by NPC ID.
	 * @param file The {@code File} object representing the source of the data for error reporting.
	 */
	private void parseNpcSection(Node sectionNode, Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> npcLevelingInfo, File file)
	{
		for (Node itemNode = sectionNode.getFirstChild(); itemNode != null; itemNode = itemNode.getNextSibling())
		{
			if (!ITEM_NODE.equalsIgnoreCase(itemNode.getNodeName()))
			{
				continue;
			}
			
			final Integer npcId = getRequiredIntegerAttribute(itemNode.getAttributes(), NPC_ID_ATTRIBUTE, "NPC entry", file);
			if (npcId == null)
			{
				continue;
			}
			
			final Map<Integer, LevelingSoulCrystalInfo> levelInfo = new HashMap<>();
			for (Node detailNode = itemNode.getFirstChild(); detailNode != null; detailNode = detailNode.getNextSibling())
			{
				if (DETAIL_NODE.equalsIgnoreCase(detailNode.getNodeName()))
				{
					parseNpcDetail(detailNode, npcId, levelInfo, file);
				}
			}
			
			if (levelInfo.isEmpty())
			{
				LOGGER.warning("Soul Crystal NPC entry " + npcId + " has no valid progression details in " + file.getPath() + ".");
				continue;
			}
			
			if (npcLevelingInfo.put(npcId, levelInfo) != null)
			{
				throw new IllegalArgumentException("Duplicate Soul Crystal NPC ID " + npcId + " in " + file.getPath() + ".");
			}
		}
	}
	
	/**
	 * Parses the specific details of an NPC's soul crystal progression from a node.<br>
	 * It extracts attributes like absorption type, chance, and required skills.<br>
	 * The method populates the {@code levelInfo} map based on either a maximum level or a comma-separated list.
	 * @param detailNode The XML {@code Node} containing the NPC's crystal details.
	 * @param npcId The unique identifier for the NPC being processed.
	 * @param levelInfo A map used to store the {@code LevelingSoulCrystalInfo} for each level.
	 * @param file The {@code File} object representing the source XML file.
	 */
	private void parseNpcDetail(Node detailNode, int npcId, Map<Integer, LevelingSoulCrystalInfo> levelInfo, File file)
	{
		final NamedNodeMap attributes = detailNode.getAttributes();
		final AbsorbCrystalType absorbType = getAbsorbType(attributes, npcId, file);
		final int chance = getChance(attributes, npcId, file);
		final boolean skillNeeded = getBooleanAttribute(attributes, SKILL_ATTRIBUTE);
		final LevelingSoulCrystalInfo crystalInfo = new LevelingSoulCrystalInfo(absorbType, skillNeeded, chance);
		
		final String maxLevelValue = getAttributeValue(attributes, MAX_LEVEL_ATTRIBUTE);
		final String levelListValue = getAttributeValue(attributes, LEVEL_LIST_ATTRIBUTE);
		if ((maxLevelValue == null) && (levelListValue == null))
		{
			LOGGER.warning("Soul Crystal NPC entry " + npcId + " is missing " + MAX_LEVEL_ATTRIBUTE + " or " + LEVEL_LIST_ATTRIBUTE + " in " + file.getPath() + ".");
			return;
		}
		
		if (maxLevelValue != null)
		{
			final Integer maxLevel = parseInteger(maxLevelValue, MAX_LEVEL_ATTRIBUTE, "NPC " + npcId, file);
			if (maxLevel == null)
			{
				return;
			}
			
			for (int level = 0; level <= maxLevel; level++)
			{
				levelInfo.put(level, crystalInfo);
			}
			return;
		}
		
		final StringTokenizer levels = new StringTokenizer(levelListValue, ",");
		int tokenIndex = 0;
		while (levels.hasMoreTokens())
		{
			final String token = levels.nextToken().trim();
			try
			{
				levelInfo.put(Integer.decode(token), crystalInfo);
			}
			catch (NumberFormatException e)
			{
				LOGGER.log(Level.WARNING, "Invalid Soul Crystal level token '" + token + "' for NPC " + npcId + " at index " + tokenIndex + " in " + file.getPath() + ".", e);
			}
			
			tokenIndex++;
		}
	}
	
	/**
	 * Converts the raw NPC leveling data into a list of display objects.<br>
	 * This method maps each entry to an {@code NpcTemplate} and creates a {@code SoulCrystalDisplay}.<br>
	 * The resulting list is sorted by level and then by chance.
	 * @param npcLevelingInfo A map containing the leveling information for various NPCs.
	 * @param file The source file used for loading the data.
	 * @return A {@code List} of {@code SoulCrystalDisplay} objects.
	 */
	private List<SoulCrystalDisplay> createDisplayInfo(Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> npcLevelingInfo, File file)
	{
		final List<SoulCrystalDisplay> displayInfo = new ArrayList<>();
		for (Entry<Integer, Map<Integer, LevelingSoulCrystalInfo>> npcEntry : npcLevelingInfo.entrySet())
		{
			final int npcId = npcEntry.getKey();
			final NpcTemplate npcTemplate = NpcData.getInstance().getTemplate(npcId);
			if (npcTemplate == null)
			{
				LOGGER.warning("Soul Crystal NPC entry " + npcId + " has no NPC template while loading " + file.getPath() + ".");
				continue;
			}
			
			for (Entry<Integer, LevelingSoulCrystalInfo> levelEntry : npcEntry.getValue().entrySet())
			{
				final LevelingSoulCrystalInfo crystalInfo = levelEntry.getValue();
				displayInfo.add(new SoulCrystalDisplay(levelEntry.getKey(), crystalInfo.getChance(), crystalInfo.getAbsorbCrystalType(), npcTemplate.getLevel(), npcTemplate.getName()));
			}
		}
		
		Collections.sort(displayInfo, (first, second) ->
		{
			final int levelComparison = Integer.compare(first.getFromLevel(), second.getFromLevel());
			if (levelComparison != 0)
			{
				return levelComparison;
			}
			
			return Integer.compare(second.getChance(), first.getChance());
		});
		
		return displayInfo;
	}
	
	/**
	 * Retrieves the {@code AbsorbCrystalType} from the XML attributes.<br>
	 * It returns a default value if the attribute is missing or invalid.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param npcId The unique identifier for the NPC.
	 * @param file The {@code File} object representing the data source.
	 * @return The parsed {@code AbsorbCrystalType} or the default type.
	 */
	private AbsorbCrystalType getAbsorbType(NamedNodeMap attributes, int npcId, File file)
	{
		final String value = getAttributeValue(attributes, ABSORB_TYPE_ATTRIBUTE);
		if (value == null)
		{
			return DEFAULT_ABSORB_TYPE;
		}
		
		try
		{
			return AbsorbCrystalType.valueOf(value);
		}
		catch (IllegalArgumentException e)
		{
			LOGGER.log(Level.WARNING, "Invalid Soul Crystal absorb type '" + value + "' for NPC " + npcId + " in " + file.getPath() + ". Using " + DEFAULT_ABSORB_TYPE + ".", e);
			return DEFAULT_ABSORB_TYPE;
		}
	}
	
	/**
	 * Retrieves the drop or occurrence chance for a specific NPC.<br>
	 * It looks for the {@code CHANCE_ATTRIBUTE} in the provided attributes.<br>
	 * If the attribute is missing or invalid, it returns a scaled default value.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param npcId The unique identifier of the NPC.
	 * @param file The {@code File} object representing the source data file.
	 * @return The calculated chance as an {@code int}.
	 */
	private int getChance(NamedNodeMap attributes, int npcId, File file)
	{
		final String value = getAttributeValue(attributes, CHANCE_ATTRIBUTE);
		if (value == null)
		{
			return scaleChance(DEFAULT_CHANCE);
		}
		
		final Integer chance = parseInteger(value, CHANCE_ATTRIBUTE, "NPC " + npcId, file);
		return scaleChance((chance != null) ? chance : DEFAULT_CHANCE);
	}
	
	/**
	 * Calculates a modified chance based on the player configuration.<br>
	 * This method applies a multiplier and ensures the result does not exceed {@code MAXIMUM_CHANCE}.
	 * @param chance The original chance value to be scaled.
	 * @return The final scaled chance as an {@code int}.
	 */
	private int scaleChance(int chance)
	{
		final int scaledChance = (int) (chance * PlayerConfig.SOUL_CRYSTAL_CHANCE_MULTIPLIER);
		return (scaledChance > MAXIMUM_CHANCE) ? MAXIMUM_CHANCE : scaledChance;
	}
	
	/**
	 * Retrieves a boolean value from the specified attributes.<br>
	 * It checks if the attribute exists and parses its string content.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @return {@code true} if the attribute is present and evaluates to true, otherwise {@code false}.
	 */
	private boolean getBooleanAttribute(NamedNodeMap attributes, String attributeName)
	{
		final String value = getAttributeValue(attributes, attributeName);
		return (value != null) && Boolean.parseBoolean(value);
	}
	
	/**
	 * Retrieves and parses an integer value from a specific XML attribute.<br>
	 * It logs a warning if the required attribute is missing.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param entryDescription A description used for logging purposes.
	 * @param file The {@code File} object representing the source data file.
	 * @return The parsed {@code Integer} value, or {@code null} if the attribute is missing.
	 */
	private Integer getRequiredIntegerAttribute(NamedNodeMap attributes, String attributeName, String entryDescription, File file)
	{
		final String value = getAttributeValue(attributes, attributeName);
		if (value == null)
		{
			LOGGER.warning("Soul Crystal " + entryDescription + " is missing required attribute '" + attributeName + "' in " + file.getPath() + ".");
			return null;
		}
		
		return parseInteger(value, attributeName, entryDescription, file);
	}
	
	/**
	 * Converts a string value into an {@code Integer}.<br>
	 * Logs a warning if the string is not a valid number.
	 * @param value The string to be parsed.
	 * @param attributeName The name of the XML attribute being read.
	 * @param entryDescription A description of the data entry for logging purposes.
	 * @param file The {@code File} object representing the source of the data.
	 * @return The parsed {@code Integer} value, or {@code null} if parsing fails.
	 */
	private Integer parseInteger(String value, String attributeName, String entryDescription, File file)
	{
		try
		{
			return Integer.valueOf(value);
		}
		catch (NumberFormatException e)
		{
			LOGGER.log(Level.WARNING, "Invalid Soul Crystal attribute '" + attributeName + "' value '" + value + "' for " + entryDescription + " in " + file.getPath() + ".", e);
			return null;
		}
	}
	
	/**
	 * Retrieves the value of a specific attribute from a {@code NamedNodeMap}.<br>
	 * Returns {@code null} if the map or the attribute is missing.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @return The string value of the attribute, or {@code null}.
	 */
	private String getAttributeValue(NamedNodeMap attributes, String attributeName)
	{
		if (attributes == null)
		{
			return null;
		}
		
		final Node attribute = attributes.getNamedItem(attributeName);
		return (attribute != null) ? attribute.getNodeValue() : null;
	}
	
	/**
	 * Holds published Soul Crystal data as one complete snapshot.<br>
	 * Copies and protects every collection before publication.
	 * <ul>
	 * <li>Indexes Soul Crystal definitions by item ID.</li>
	 * <li>Indexes NPC absorption rules by NPC ID and crystal level.</li>
	 * <li>Exposes an immutable administrative display list.</li>
	 * </ul>
	 */
	private static class CrystalDataState
	{
		private static final CrystalDataState EMPTY = new CrystalDataState(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList());
		
		private final Map<Integer, SoulCrystal> _soulCrystals;
		private final Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> _npcLevelingInfo;
		private final List<SoulCrystalDisplay> _crystalDisplayInfo;
		
		private CrystalDataState(Map<Integer, SoulCrystal> soulCrystals, Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> npcLevelingInfo, List<SoulCrystalDisplay> crystalDisplayInfo)
		{
			_soulCrystals = Collections.unmodifiableMap(new HashMap<>(soulCrystals));
			
			final Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> immutableNpcLevelingInfo = new HashMap<>(npcLevelingInfo.size());
			for (Entry<Integer, Map<Integer, LevelingSoulCrystalInfo>> entry : npcLevelingInfo.entrySet())
			{
				immutableNpcLevelingInfo.put(entry.getKey(), Collections.unmodifiableMap(new HashMap<>(entry.getValue())));
			}
			
			_npcLevelingInfo = Collections.unmodifiableMap(immutableNpcLevelingInfo);
			_crystalDisplayInfo = Collections.unmodifiableList(new ArrayList<>(crystalDisplayInfo));
		}
		
		private Map<Integer, SoulCrystal> getSoulCrystals()
		{
			return _soulCrystals;
		}
		
		private Map<Integer, Map<Integer, LevelingSoulCrystalInfo>> getNpcLevelingInfo()
		{
			return _npcLevelingInfo;
		}
		
		private List<SoulCrystalDisplay> getCrystalDisplayInfo()
		{
			return _crystalDisplayInfo;
		}
	}
	
	/**
	 * Retrieves the singleton instance of {@code LevelUpCrystalData}.<br>
	 * This provides a global access point to the loaded crystal data.
	 * @return The single instance of {@code LevelUpCrystalData}.
	 */
	public static LevelUpCrystalData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final LevelUpCrystalData INSTANCE = new LevelUpCrystalData();
	}
}
