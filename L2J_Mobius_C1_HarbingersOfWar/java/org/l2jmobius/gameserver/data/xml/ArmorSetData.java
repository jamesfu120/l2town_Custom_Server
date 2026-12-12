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
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.ArmorSet;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * Loads armor-set definitions from the datapack XML directory.<br>
 * This class provides constant-time lookups by chest item ID and ensures that only successful loads update the active catalog.
 * @author BazookaRpm, Mobius
 */
public class ArmorSetData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(ArmorSetData.class.getName());
	
	// Data Paths.
	private static final String DATA_DIRECTORY = "data/stats/armorsets";
	
	// XML Nodes.
	private static final String LIST_NODE = "list";
	private static final String SET_NODE = "set";
	private static final String CHEST_NODE = "chest";
	private static final String LEGS_NODE = "legs";
	private static final String HEAD_NODE = "head";
	private static final String GLOVES_NODE = "gloves";
	private static final String FEET_NODE = "feet";
	private static final String SHIELD_NODE = "shield";
	private static final String SKILL_NODE = "skill";
	private static final String SHIELD_SKILL_NODE = "shield_skill";
	private static final String ENCHANT6_SKILL_NODE = "enchant6skill";
	private static final String CON_NODE = "con";
	private static final String DEX_NODE = "dex";
	private static final String STR_NODE = "str";
	private static final String MEN_NODE = "men";
	private static final String WIT_NODE = "wit";
	private static final String INT_NODE = "int";
	private static final String ADD_NODE = "add";
	private static final String MUL_NODE = "mul";
	
	// XML Attributes.
	private static final String ID_ATTRIBUTE = "id";
	private static final String LEVEL_ATTRIBUTE = "level";
	private static final String VALUE_ATTRIBUTE = "val";
	private static final String STAT_ATTRIBUTE = "stat";
	private static final String SHIELD_ATTRIBUTE = "shield";
	
	// Catalog State.
	private static final ArmorSetState EMPTY_STATE = new ArmorSetState(new ArmorSet[0], 0);
	private final Map<Integer, ArmorSet> _armorSets = new ConcurrentHashMap<>();
	private volatile ArmorSetState _state = EMPTY_STATE;
	
	/**
	 * Initializes a new instance of the {@code ArmorSetData} class.<br>
	 * This constructor automatically triggers the {@code load()} method to populate data.
	 */
	protected ArmorSetData()
	{
		load();
	}
	
	/**
	 * Loads all armor set definitions from the data directory.<br>
	 * This method parses all XML files into a new internal state.<br>
	 * If no armor sets are loaded, the current active catalog is preserved.
	 */
	@Override
	public void load()
	{
		_armorSets.clear();
		parseDatapackDirectory(DATA_DIRECTORY, false);
		if (_armorSets.isEmpty())
		{
			LOGGER.warning("ArmorSetData: No armor sets were loaded. Keeping the active armor-set catalog.");
			return;
		}
		
		_state = createState(_armorSets);
		_armorSets.clear();
		LOGGER.info("ArmorSetData: Loaded " + _state.getCount() + " armor sets.");
	}
	
	/**
	 * Parses an XML document and adds its armor set definitions to the load buffer.<br>
	 * The buffer is converted into the active state once the whole directory is parsed.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		if (document == null)
		{
			LOGGER.warning("ArmorSetData: Cannot parse a null XML document.");
			return;
		}
		
		parseArmorSets(document, file, _armorSets);
	}
	
	/**
	 * Checks if a specific chest item belongs to an armor set.<br>
	 * This method verifies the existence of the ID in the current data state.
	 * @param chestId The unique identifier for the chest piece.
	 * @return {@code true} if the ID is part of an armor set, {@code false} otherwise.
	 */
	public boolean isArmorSet(int chestId)
	{
		return _state.contains(chestId);
	}
	
	/**
	 * Retrieves an {@code ArmorSet} based on the provided chest ID.<br>
	 * This method searches the current data state for a matching set.
	 * @param chestId The unique identifier of the chest item.
	 * @return The corresponding {@code ArmorSet} object, or {@code null} if not found.
	 */
	public ArmorSet getSet(int chestId)
	{
		return _state.find(chestId);
	}
	
	/**
	 * Parses armor set definitions from an XML document.<br>
	 * Validates the root node and iterates through all set nodes.<br>
	 * Adds each valid {@code ArmorSet} to the provided map using its chest ID as the key.
	 * @param document The {@code Document} containing the XML data.
	 * @param file The {@code File} associated with the current document.
	 * @param armorSets The map where parsed {@code ArmorSet} objects are stored.
	 */
	private void parseArmorSets(Document document, File file, Map<Integer, ArmorSet> armorSets)
	{
		final Node rootNode = document.getDocumentElement();
		if ((rootNode == null) || !LIST_NODE.equalsIgnoreCase(rootNode.getNodeName()))
		{
			throw new IllegalArgumentException("ArmorSetData: Invalid root node in " + getFilePath(file) + ". Expected " + LIST_NODE + ".");
		}
		
		for (Node setNode = rootNode.getFirstChild(); setNode != null; setNode = setNode.getNextSibling())
		{
			if (!SET_NODE.equalsIgnoreCase(setNode.getNodeName()))
			{
				continue;
			}
			
			final ArmorSet armorSet = parseArmorSet(setNode, file);
			final int chestId = armorSet.getChestId();
			if (chestId <= 0)
			{
				throw new IllegalArgumentException("ArmorSetData: Missing or invalid chest ID in " + getFilePath(file) + ".");
			}
			
			if (armorSets.put(chestId, armorSet) != null)
			{
				throw new IllegalArgumentException("ArmorSetData: Duplicate chest ID " + chestId + " in " + getFilePath(file) + ".");
			}
		}
	}
	
	/**
	 * Converts an XML node into an {@code ArmorSet} object.<br>
	 * This method iterates through all child nodes of the provided {@code setNode}.<br>
	 * It calls {@code parseComponent} for each valid component found in the XML.
	 * @param setNode The XML node representing a single armor set.
	 * @param file The source file where the data is located.
	 * @return A new {@code ArmorSet} populated with components from the node.
	 */
	private ArmorSet parseArmorSet(Node setNode, File file)
	{
		final ArmorSet armorSet = new ArmorSet();
		for (Node componentNode = setNode.getFirstChild(); componentNode != null; componentNode = componentNode.getNextSibling())
		{
			final NamedNodeMap attributes = componentNode.getAttributes();
			if (attributes != null)
			{
				parseComponent(armorSet, componentNode.getNodeName(), attributes, file);
			}
		}
		
		return armorSet;
	}
	
	/**
	 * Parses a specific component from an armor set definition.<br>
	 * It identifies the component type and calls the appropriate handler.
	 * @param armorSet The {@code ArmorSet} object being populated.
	 * @param componentName The name of the component to parse.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param file The {@code File} source of the data.
	 */
	private void parseComponent(ArmorSet armorSet, String componentName, NamedNodeMap attributes, File file)
	{
		switch (componentName)
		{
			case CHEST_NODE:
			case LEGS_NODE:
			case HEAD_NODE:
			case GLOVES_NODE:
			case FEET_NODE:
			case SHIELD_NODE:
			{
				addEquipmentComponent(armorSet, componentName, getRequiredPositiveInteger(attributes, ID_ATTRIBUTE, componentName, file));
				break;
			}
			case SKILL_NODE:
			case SHIELD_SKILL_NODE:
			case ENCHANT6_SKILL_NODE:
			{
				addSkillComponent(armorSet, componentName, attributes, file);
				break;
			}
			case CON_NODE:
			case DEX_NODE:
			case STR_NODE:
			case MEN_NODE:
			case WIT_NODE:
			case INT_NODE:
			{
				addStatComponent(armorSet, componentName, getRequiredInteger(attributes, VALUE_ATTRIBUTE, componentName, file));
				break;
			}
			case ADD_NODE:
			case MUL_NODE:
			{
				addStatBonusComponent(armorSet, componentName, attributes, file);
				break;
			}
			default:
			{
				throw new IllegalArgumentException("ArmorSetData: Unsupported component " + componentName + " in " + getFilePath(file) + ".");
			}
		}
	}
	
	/**
	 * Adds a specific equipment piece to an {@code ArmorSet}.<br>
	 * This method identifies the slot based on the provided component name.
	 * @param armorSet The {@code ArmorSet} object to modify.
	 * @param componentName The name of the slot, such as {@code CHEST_NODE} or {@code HEAD_NODE}.
	 * @param itemId The unique identifier for the item to add.
	 */
	private void addEquipmentComponent(ArmorSet armorSet, String componentName, int itemId)
	{
		switch (componentName)
		{
			case CHEST_NODE:
			{
				armorSet.addChest(itemId);
				break;
			}
			case LEGS_NODE:
			{
				armorSet.addLegs(itemId);
				break;
			}
			case HEAD_NODE:
			{
				armorSet.addHead(itemId);
				break;
			}
			case GLOVES_NODE:
			{
				armorSet.addGloves(itemId);
				break;
			}
			case FEET_NODE:
			{
				armorSet.addFeet(itemId);
				break;
			}
			case SHIELD_NODE:
			{
				armorSet.addShield(itemId);
				break;
			}
		}
	}
	
	/**
	 * Adds a skill component to an {@code ArmorSet}.<br>
	 * It extracts the ID and level from the provided attributes.<br>
	 * The skill is then added to the appropriate slot based on the {@code componentName}.
	 * @param armorSet The {@code ArmorSet} object to modify.
	 * @param componentName The name of the node identifying where to add the skill.
	 * @param attributes The map of XML attributes containing the skill data.
	 * @param file The source {@code File} used for error reporting.
	 */
	private void addSkillComponent(ArmorSet armorSet, String componentName, NamedNodeMap attributes, File file)
	{
		final int skillId = getRequiredPositiveInteger(attributes, ID_ATTRIBUTE, componentName, file);
		final int skillLevel = getRequiredPositiveInteger(attributes, LEVEL_ATTRIBUTE, componentName, file);
		final SkillHolder skill = new SkillHolder(skillId, skillLevel);
		switch (componentName)
		{
			case SKILL_NODE:
			{
				armorSet.addSkill(skill);
				break;
			}
			case SHIELD_SKILL_NODE:
			{
				armorSet.addShieldSkill(skill);
				break;
			}
			case ENCHANT6_SKILL_NODE:
			{
				armorSet.addEnchant6Skill(skill);
				break;
			}
		}
	}
	
	/**
	 * Adds a specific statistic value to an {@code ArmorSet}.<br>
	 * This method updates the stats based on the provided {@code componentName}.
	 * @param armorSet The {@code ArmorSet} object to modify.
	 * @param componentName The name of the stat node, such as {@code STR_NODE} or {@code DEX_NODE}.
	 * @param value The numeric amount to add to the statistic.
	 */
	private void addStatComponent(ArmorSet armorSet, String componentName, int value)
	{
		switch (componentName)
		{
			case CON_NODE:
			{
				armorSet.addCon(value);
				break;
			}
			case DEX_NODE:
			{
				armorSet.addDex(value);
				break;
			}
			case STR_NODE:
			{
				armorSet.addStr(value);
				break;
			}
			case MEN_NODE:
			{
				armorSet.addMen(value);
				break;
			}
			case WIT_NODE:
			{
				armorSet.addWit(value);
				break;
			}
			case INT_NODE:
			{
				armorSet.addInt(value);
				break;
			}
		}
	}
	
	/**
	 * Adds a numeric set bonus to an {@code ArmorSet}.<br>
	 * This method reads the stat, value and shield flag from the attributes.<br>
	 * It applies the bonus additively or multiplicatively based on the {@code componentName}.
	 * @param armorSet The {@code ArmorSet} object to modify.
	 * @param componentName The name of the node, either {@code ADD_NODE} or {@code MUL_NODE}.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param file The {@code File} source of the data.
	 */
	private void addStatBonusComponent(ArmorSet armorSet, String componentName, NamedNodeMap attributes, File file)
	{
		final Stat stat = Stat.valueOfXml(getRequiredString(attributes, STAT_ATTRIBUTE, componentName, file));
		final double value = getRequiredDouble(attributes, VALUE_ATTRIBUTE, componentName, file);
		final boolean shield = getOptionalBoolean(attributes, SHIELD_ATTRIBUTE, false);
		if (ADD_NODE.equals(componentName))
		{
			armorSet.addStatAdd(stat, value, shield);
		}
		else
		{
			armorSet.addStatMul(stat, value, shield);
		}
	}
	
	/**
	 * Retrieves and parses an integer value from a specific XML attribute.<br>
	 * It checks if the attribute exists before attempting to decode it.<br>
	 * Throws an exception if the attribute is missing or not a valid number.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param componentName The name of the component for error reporting.
	 * @param file The {@code File} object representing the source data file.
	 * @return The decoded integer value of the attribute.
	 */
	private int getRequiredInteger(NamedNodeMap attributes, String attributeName, String componentName, File file)
	{
		final Node attribute = attributes.getNamedItem(attributeName);
		if (attribute == null)
		{
			throw new IllegalArgumentException("ArmorSetData: Missing attribute " + attributeName + " for " + componentName + " in " + getFilePath(file) + ".");
		}
		
		try
		{
			return Integer.decode(attribute.getNodeValue());
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException("ArmorSetData: Invalid attribute " + attributeName + " for " + componentName + " in " + getFilePath(file) + ".", e);
		}
	}
	
	/**
	 * Retrieves a positive integer from the specified attributes.<br>
	 * This method validates that the retrieved value is greater than {@code 0}.<br>
	 * It throws an {@code IllegalArgumentException} if the value is not positive.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param componentName The name of the component being processed.
	 * @param file The {@code File} object representing the source data file.
	 * @return The validated positive integer value.
	 */
	private int getRequiredPositiveInteger(NamedNodeMap attributes, String attributeName, String componentName, File file)
	{
		final int value = getRequiredInteger(attributes, attributeName, componentName, file);
		if (value <= 0)
		{
			throw new IllegalArgumentException("ArmorSetData: Attribute " + attributeName + " for " + componentName + " must be positive in " + getFilePath(file) + ": " + value + ".");
		}
		
		return value;
	}
	
	/**
	 * Retrieves a string value from a specific XML attribute.<br>
	 * Throws an exception if the attribute is missing.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param componentName The name of the component for error reporting.
	 * @param file The {@code File} object representing the source data file.
	 * @return The string value of the attribute.
	 */
	private String getRequiredString(NamedNodeMap attributes, String attributeName, String componentName, File file)
	{
		final Node attribute = attributes.getNamedItem(attributeName);
		if (attribute == null)
		{
			throw new IllegalArgumentException("ArmorSetData: Missing attribute " + attributeName + " for " + componentName + " in " + getFilePath(file) + ".");
		}
		
		return attribute.getNodeValue();
	}
	
	/**
	 * Retrieves and parses a double value from a specific XML attribute.<br>
	 * Throws an exception if the attribute is missing or not a valid number.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param componentName The name of the component for error reporting.
	 * @param file The {@code File} object representing the source data file.
	 * @return The parsed double value of the attribute.
	 */
	private double getRequiredDouble(NamedNodeMap attributes, String attributeName, String componentName, File file)
	{
		final String value = getRequiredString(attributes, attributeName, componentName, file);
		try
		{
			return Double.parseDouble(value);
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException("ArmorSetData: Invalid attribute " + attributeName + " for " + componentName + " in " + getFilePath(file) + ".", e);
		}
	}
	
	/**
	 * Retrieves an optional boolean value from a specific XML attribute.<br>
	 * Returns the default value when the attribute is absent.
	 * @param attributes The {@code NamedNodeMap} containing the XML attributes.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param defaultValue The value returned when the attribute is missing.
	 * @return The parsed boolean value, or {@code defaultValue} when absent.
	 */
	private boolean getOptionalBoolean(NamedNodeMap attributes, String attributeName, boolean defaultValue)
	{
		final Node attribute = attributes.getNamedItem(attributeName);
		if (attribute == null)
		{
			return defaultValue;
		}
		
		return Boolean.parseBoolean(attribute.getNodeValue());
	}
	
	/**
	 * Creates a new {@code ArmorSetState} from the loaded map.<br>
	 * This method validates that the map is not empty.<br>
	 * It converts the map into an array indexed by chest ID.
	 * @param armorSets A map containing the loaded {@code ArmorSet} objects.
	 * @return A new {@code ArmorSetState} instance.
	 */
	private ArmorSetState createState(Map<Integer, ArmorSet> armorSets)
	{
		if (armorSets.isEmpty())
		{
			throw new IllegalStateException("ArmorSetData: No valid armor sets were loaded.");
		}
		
		int highestChestId = 0;
		for (Integer chestId : armorSets.keySet())
		{
			final int chest = chestId.intValue();
			if (chest > highestChestId)
			{
				highestChestId = chest;
			}
		}
		
		final ArmorSet[] armorSetsByChestId = new ArmorSet[highestChestId + 1];
		for (Entry<Integer, ArmorSet> entry : armorSets.entrySet())
		{
			armorSetsByChestId[entry.getKey().intValue()] = entry.getValue();
		}
		
		return new ArmorSetState(armorSetsByChestId, armorSets.size());
	}
	
	/**
	 * Converts a {@code File} object into its absolute path string.<br>
	 * Returns the string {@code <unknown>} if the input is {@code null}.
	 * @param file The {@code File} to convert.
	 * @return The absolute path of the file as a {@code String}.
	 */
	private String getFilePath(File file)
	{
		return file != null ? file.getAbsolutePath() : "<unknown>";
	}
	
	/**
	 * Stores a stable lookup index for armor-set readers.<br>
	 * Publishes a complete array and its registered entry count together.
	 * <ul>
	 * <li>Provides constant-time lookup by chest item ID.</li>
	 * <li>Rejects negative and out-of-range chest item IDs.</li>
	 * </ul>
	 */
	private static final class ArmorSetState
	{
		private final ArmorSet[] _armorSets;
		private final int _count;
		
		/**
		 * Creates an armor-set lookup state.
		 * @param armorSets
		 * @param count
		 */
		private ArmorSetState(ArmorSet[] armorSets, int count)
		{
			_armorSets = armorSets;
			_count = count;
		}
		
		/**
		 * Checks whether an armor set exists for a chest item ID.
		 * @param chestId
		 * @return {@code true} when the armor set exists.
		 */
		private boolean contains(int chestId)
		{
			return find(chestId) != null;
		}
		
		/**
		 * Finds an armor set by chest item ID.
		 * @param chestId
		 * @return the armor set, or {@code null} when absent.
		 */
		private ArmorSet find(int chestId)
		{
			if ((chestId < 0) || (chestId >= _armorSets.length))
			{
				return null;
			}
			
			return _armorSets[chestId];
		}
		
		/**
		 * Gets the number of armor sets in this state.
		 * @return the armor-set count.
		 */
		private int getCount()
		{
			return _count;
		}
	}
	
	/**
	 * Retrieves the singleton instance of {@code ArmorSetData}.<br>
	 * This provides a global access point to the loaded armor set data.
	 * @return The single instance of {@code ArmorSetData}.
	 */
	public static ArmorSetData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * Holds the lazily initialized singleton instance.<br>
	 * Uses class initialization for thread-safe publication.
	 * <ul>
	 * <li>Creates the loader on first access.</li>
	 * <li>Publishes exactly one instance.</li>
	 * </ul>
	 */
	private static class SingletonHolder
	{
		protected static final ArmorSetData INSTANCE = new ArmorSetData();
	}
}
