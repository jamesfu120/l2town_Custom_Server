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
package org.l2jmobius.gameserver.data;

import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.instance.Merchant;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.siege.Castle;

/**
 * Loads and exposes merchant price configurations from the datapack XML.<br>
 * This class publishes a validated snapshot of prices while preserving the previous state if a reload fails. It resolves merchant profiles by identifier or town zone and validates data against an XSD.
 * @author KenM, BazookaRpm
 */
public class MerchantPriceConfigTable implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(MerchantPriceConfigTable.class.getName());
	
	// Data Files.
	private static final String DATA_FILE = "data/MerchantPriceConfig.xml";
	
	// XML Nodes and Attributes.
	private static final String ROOT_NODE = "merchantPriceConfig";
	private static final String PRICE_CONFIG_NODE = "priceConfig";
	private static final String DEFAULT_PRICE_CONFIG_ATTRIBUTE = "defaultPriceConfig";
	private static final String ID_ATTRIBUTE = "id";
	private static final String NAME_ATTRIBUTE = "name";
	private static final String BASE_TAX_ATTRIBUTE = "baseTax";
	private static final String CASTLE_ID_ATTRIBUTE = "castleId";
	private static final String ZONE_ID_ATTRIBUTE = "zoneId";
	
	// Merchant Price State.
	private volatile MerchantPriceState _state = MerchantPriceState.EMPTY;
	private MerchantPriceState _parsedState;
	
	/**
	 * Loads the merchant price configurations from the data file.<br>
	 * This method parses the configuration and updates the internal state.<br>
	 * If the parsing fails, the previous state is kept unchanged.
	 */
	@Override
	public synchronized void load()
	{
		_parsedState = null;
		try
		{
			parseDatapackFile(DATA_FILE);
			if (_parsedState == null)
			{
				LOGGER.warning(getClass().getSimpleName() + ": Merchant price configurations were not reloaded because " + DATA_FILE + " could not be parsed or validated.");
				return;
			}
			
			_state = _parsedState;
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _state.getCount() + " merchant price configs.");
		}
		finally
		{
			_parsedState = null;
		}
	}
	
	/**
	 * Parses the provided {@code Document} into a pending state snapshot.<br>
	 * The snapshot is published by {@code load()} once parsing has succeeded.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		_parsedState = parseState(document, file);
	}
	
	/**
	 * Loads the merchant price configurations from the data files.<br>
	 * This method calls {@code load()} and catches any exceptions.<br>
	 * If an error occurs, it logs a severe message to the logger.
	 */
	public void loadInstances()
	{
		try
		{
			load();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, getClass().getSimpleName() + ": Failed loading merchant price configurations.", e);
		}
	}
	
	/**
	 * Retrieves the price configuration for a specific merchant.<br>
	 * This method looks up settings based on the zones where the {@code Merchant} is located.
	 * @param npc The {@code Merchant} entity to check.
	 * @return The {@code MerchantPriceConfig} associated with the merchant's location.
	 */
	public MerchantPriceConfig getMerchantPriceConfig(Merchant npc)
	{
		return _state.findByZones(ZoneManager.getInstance().getRegion(npc).getZones());
	}
	
	/**
	 * Retrieves the price configuration for a specific merchant.<br>
	 * This method looks up the data using the provided unique identifier.
	 * @param id The unique ID of the merchant to look up.
	 * @return The {@code MerchantPriceConfig} associated with the given ID, or {@code null} if not found.
	 */
	public MerchantPriceConfig getMerchantPriceConfig(int id)
	{
		return _state.getById(id);
	}
	
	/**
	 * Updates the internal references for castle data.<br>
	 * This method calls {@code _state.resolveCastles()} to refresh the links between castles and their properties.
	 */
	public void updateReferences()
	{
		_state.resolveCastles();
	}
	
	/**
	 * Parses the merchant price configurations from an XML document.<br>
	 * This method validates all required fields and ensures no duplicate IDs exist.<br>
	 * It returns a new {@code MerchantPriceState} containing the parsed data.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the configuration.
	 * @return A new {@code MerchantPriceState} instance.
	 */
	private MerchantPriceState parseState(Document document, File file)
	{
		if (document == null)
		{
			throw new IllegalArgumentException("Merchant price configuration document is null for " + getFilePath(file) + ".");
		}
		
		final Element rootElement = document.getDocumentElement();
		if ((rootElement == null) || !ROOT_NODE.equals(rootElement.getNodeName()))
		{
			throw new IllegalArgumentException("Invalid merchant price configuration root in " + getFilePath(file) + ". Expected " + ROOT_NODE + ".");
		}
		
		final int defaultConfigId = getRequiredInteger(rootElement, DEFAULT_PRICE_CONFIG_ATTRIBUTE, file);
		if (defaultConfigId <= 0)
		{
			throw new IllegalArgumentException("Merchant price default configuration ID must be positive in " + getFilePath(file) + ": " + defaultConfigId + ".");
		}
		
		final Map<Integer, MerchantPriceConfig> configurations = new LinkedHashMap<>();
		final Set<Integer> configuredZones = new HashSet<>();
		for (Node node = rootElement.getFirstChild(); node != null; node = node.getNextSibling())
		{
			if ((node.getNodeType() != Node.ELEMENT_NODE) || !PRICE_CONFIG_NODE.equals(node.getNodeName()))
			{
				continue;
			}
			
			final Element element = (Element) node;
			final int id = getRequiredInteger(element, ID_ATTRIBUTE, file);
			final String name = getRequiredString(element, NAME_ATTRIBUTE, file);
			final int baseTax = getRequiredInteger(element, BASE_TAX_ATTRIBUTE, file);
			final int castleId = getOptionalInteger(element, CASTLE_ID_ATTRIBUTE, file);
			final int zoneId = getOptionalInteger(element, ZONE_ID_ATTRIBUTE, file);
			if (baseTax <= 0)
			{
				throw new IllegalArgumentException("Merchant price configuration " + id + " has an invalid base tax in " + getFilePath(file) + ": " + baseTax + ".");
			}
			
			if ((castleId != -1) && ((castleId < 1) || (castleId > 9)))
			{
				throw new IllegalArgumentException("Merchant price configuration " + id + " has an invalid castle ID in " + getFilePath(file) + ": " + castleId + ".");
			}
			
			if ((zoneId != -1) && (zoneId <= 0))
			{
				throw new IllegalArgumentException("Merchant price configuration " + id + " has an invalid zone ID in " + getFilePath(file) + ": " + zoneId + ".");
			}
			
			final MerchantPriceConfig configuration = new MerchantPriceConfig(id, name, baseTax, castleId, zoneId);
			if (configurations.put(id, configuration) != null)
			{
				throw new IllegalArgumentException("Duplicate merchant price configuration ID " + id + " in " + getFilePath(file) + ".");
			}
			
			if ((zoneId > 0) && !configuredZones.add(zoneId))
			{
				throw new IllegalArgumentException("Duplicate merchant price configuration zone ID " + zoneId + " in " + getFilePath(file) + ".");
			}
		}
		
		if (configurations.isEmpty())
		{
			throw new IllegalStateException("No merchant price configurations were loaded from " + getFilePath(file) + ".");
		}
		
		final MerchantPriceConfig defaultConfiguration = configurations.get(defaultConfigId);
		if (defaultConfiguration == null)
		{
			throw new IllegalStateException("Merchant price default configuration ID " + defaultConfigId + " does not reference a loaded configuration in " + getFilePath(file) + ".");
		}
		
		return new MerchantPriceState(configurations, defaultConfiguration);
	}
	
	/**
	 * Retrieves a required integer value from an XML element attribute.<br>
	 * This method first fetches the string value and then parses it into an integer.
	 * @param element The {@code Element} containing the data.
	 * @param attributeName The name of the attribute to read.
	 * @param file The {@code File} associated with the XML document.
	 * @return The parsed integer value.
	 */
	private int getRequiredInteger(Element element, String attributeName, File file)
	{
		return parseInteger(getRequiredString(element, attributeName, file), attributeName, file);
	}
	
	/**
	 * Retrieves an integer value from a specific attribute of an {@code Element}.<br>
	 * It returns the parsed value if the attribute exists.<br>
	 * If the attribute is missing, it returns -1.
	 * @param element The XML {@code Element} to check.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param file The {@code File} associated with the current configuration.
	 * @return The parsed integer value or -1 if not found.
	 */
	private int getOptionalInteger(Element element, String attributeName, File file)
	{
		return element.hasAttribute(attributeName) ? parseInteger(element.getAttribute(attributeName), attributeName, file) : -1;
	}
	
	/**
	 * Retrieves a required string value from an XML element attribute.<br>
	 * This method throws an {@code IllegalArgumentException} if the attribute is missing or empty.
	 * @param element The {@code Element} to read from.
	 * @param attributeName The name of the attribute to retrieve.
	 * @param file The {@code File} associated with the current XML document.
	 * @return The trimmed string value of the attribute.
	 */
	private String getRequiredString(Element element, String attributeName, File file)
	{
		if (!element.hasAttribute(attributeName))
		{
			throw new IllegalArgumentException("Missing merchant price attribute '" + attributeName + "' in " + getFilePath(file) + ".");
		}
		
		final String value = element.getAttribute(attributeName).trim();
		if (value.isEmpty())
		{
			throw new IllegalArgumentException("Empty merchant price attribute '" + attributeName + "' in " + getFilePath(file) + ".");
		}
		
		return value;
	}
	
	/**
	 * Converts a string value into an integer.<br>
	 * This method throws an {@code IllegalArgumentException} if the conversion fails.
	 * @param value The string to be parsed.
	 * @param attributeName The name of the XML attribute being processed.
	 * @param file The {@code File} object representing the source data file.
	 * @return The parsed integer value.
	 */
	private int parseInteger(String value, String attributeName, File file)
	{
		try
		{
			return Integer.parseInt(value);
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException("Invalid integer value '" + value + "' for merchant price attribute '" + attributeName + "' in " + getFilePath(file) + ".", e);
		}
	}
	
	/**
	 * Converts a {@code File} object into its absolute path string.<br>
	 * Returns the string {@code <unknown>} if the provided file is {@code null}.
	 * @param file The {@code File} object to process.
	 * @return The absolute path of the file or {@code <unknown>}.
	 */
	private String getFilePath(File file)
	{
		return (file != null) ? file.getAbsolutePath() : "<unknown>";
	}
	
	/**
	 * Represents one merchant tax profile and its optional controlling castle.<br>
	 * Exposes the tax values consumed by merchant buy and sell operations.
	 * <ul>
	 * <li>Stores base tax, castle and zone identifiers.</li>
	 * <li>Resolves the controlling castle after residence initialization.</li>
	 * <li>Calculates base, castle and combined tax rates.</li>
	 * </ul>
	 * @author Mobius
	 */
	public static class MerchantPriceConfig
	{
		// Tax Profile.
		private final int _id;
		private final String _name;
		private final int _baseTax;
		private final int _castleId;
		private final int _zoneId;
		
		// Resolved Castle.
		private volatile Castle _castle;
		
		/**
		 * Creates a merchant price configuration.
		 * @param id
		 * @param name
		 * @param baseTax
		 * @param castleId
		 * @param zoneId
		 */
		public MerchantPriceConfig(int id, String name, int baseTax, int castleId, int zoneId)
		{
			_id = id;
			_name = name;
			_baseTax = baseTax;
			_castleId = castleId;
			_zoneId = zoneId;
		}
		
		/**
		 * Gets the configuration identifier.
		 * @return configuration identifier.
		 */
		public int getId()
		{
			return _id;
		}
		
		/**
		 * Gets the configuration name.
		 * @return configuration name.
		 */
		public String getName()
		{
			return _name;
		}
		
		/**
		 * Gets the base tax percentage.
		 * @return base tax percentage.
		 */
		public int getBaseTax()
		{
			return _baseTax;
		}
		
		/**
		 * Gets the base tax rate.
		 * @return base tax rate.
		 */
		public double getBaseTaxRate()
		{
			return _baseTax / 100.0;
		}
		
		/**
		 * Gets the controlling castle.
		 * @return controlling castle or {@code null}.
		 */
		public Castle getCastle()
		{
			return _castle;
		}
		
		/**
		 * Gets the assigned zone identifier.
		 * @return zone identifier or {@code -1}.
		 */
		public int getZoneId()
		{
			return _zoneId;
		}
		
		/**
		 * Checks whether a controlling castle is resolved.
		 * @return {@code true} when a castle is resolved.
		 */
		public boolean hasCastle()
		{
			return _castle != null;
		}
		
		/**
		 * Gets the controlling castle tax rate.
		 * @return castle tax rate or zero.
		 */
		public double getCastleTaxRate()
		{
			final Castle castle = _castle;
			return (castle != null) ? castle.getTaxRate() : 0.0;
		}
		
		/**
		 * Gets the combined base and castle tax percentage.
		 * @return total tax percentage.
		 */
		public int getTotalTax()
		{
			final Castle castle = _castle;
			return (castle != null) ? (_baseTax + castle.getTaxPercent()) : _baseTax;
		}
		
		/**
		 * Gets the combined tax rate.
		 * @return total tax rate.
		 */
		public double getTotalTaxRate()
		{
			return getTotalTax() / 100.0;
		}
		
		/**
		 * Resolves the controlling castle from the configured identifier.
		 */
		public void updateReferences()
		{
			if (_castleId > 0)
			{
				_castle = CastleManager.getInstance().getCastleById(_castleId);
			}
		}
	}
	
	/**
	 * Stores one immutable merchant price configuration snapshot.<br>
	 * Publishes identifier lookup, zone selection order and the default profile together.
	 * <ul>
	 * <li>Provides constant-time lookup by configuration ID.</li>
	 * <li>Resolves merchant profiles from configured region zones.</li>
	 * <li>Updates castle references for every published profile.</li>
	 * </ul>
	 */
	private static final class MerchantPriceState
	{
		private static final MerchantPriceState EMPTY = new MerchantPriceState(Collections.emptyMap(), null);
		
		private final Map<Integer, MerchantPriceConfig> _configurations;
		private final MerchantPriceConfig[] _selectionOrder;
		private final MerchantPriceConfig _defaultConfiguration;
		
		private MerchantPriceState(Map<Integer, MerchantPriceConfig> configurations, MerchantPriceConfig defaultConfiguration)
		{
			_configurations = Collections.unmodifiableMap(configurations);
			_selectionOrder = configurations.values().toArray(new MerchantPriceConfig[configurations.size()]);
			_defaultConfiguration = defaultConfiguration;
		}
		
		private MerchantPriceConfig getById(int id)
		{
			return _configurations.get(id);
		}
		
		private MerchantPriceConfig findByZones(Map<Integer, ?> regionZones)
		{
			for (MerchantPriceConfig configuration : _selectionOrder)
			{
				final int zoneId = configuration.getZoneId();
				if ((zoneId > 0) && regionZones.containsKey(zoneId))
				{
					return configuration;
				}
			}
			
			return _defaultConfiguration;
		}
		
		private void resolveCastles()
		{
			for (MerchantPriceConfig configuration : _selectionOrder)
			{
				configuration.updateReferences();
			}
		}
		
		private int getCount()
		{
			return _configurations.size();
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code MerchantPriceConfigTable}.<br>
	 * This provides a global access point to the merchant price configurations.
	 * @return The singleton instance of {@code MerchantPriceConfigTable}.
	 */
	public static MerchantPriceConfigTable getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * Holds the lazily initialized singleton instance.<br>
	 * Uses class initialization for thread-safe publication.
	 * <ul>
	 * <li>Creates the table on first access.</li>
	 * <li>Publishes exactly one instance.</li>
	 * </ul>
	 */
	private static class SingletonHolder
	{
		protected static final MerchantPriceConfigTable INSTANCE = new MerchantPriceConfigTable();
	}
}
