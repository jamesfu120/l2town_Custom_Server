/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.mechanics.stats;

import java.io.File;
import java.util.NoSuchElementException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;

/**
 * Represents the fundamental base statistics for entities in the game.<br>
 * This enum defines the core attributes used to calculate various mechanics and properties.
 * @author DS
 */
public enum BaseStat
{
	STR(new STR()),
	INT(new INT()),
	DEX(new DEX()),
	WIT(new WIT()),
	CON(new CON()),
	MEN(new MEN()),
	NONE(new NONE());
	
	private static final Logger LOGGER = Logger.getLogger(BaseStat.class.getName());
	
	public static final int MAX_STAT_VALUE = 100;
	
	protected static final double[] STRbonus = new double[MAX_STAT_VALUE];
	protected static final double[] INTbonus = new double[MAX_STAT_VALUE];
	protected static final double[] DEXbonus = new double[MAX_STAT_VALUE];
	protected static final double[] WITbonus = new double[MAX_STAT_VALUE];
	protected static final double[] CONbonus = new double[MAX_STAT_VALUE];
	protected static final double[] MENbonus = new double[MAX_STAT_VALUE];
	
	private final IBaseStatFunction _stat;
	
	/**
	 * Retrieves the name of the stat.<br>
	 * This method returns the simple name of the internal {@code IBaseStatFunction}.
	 * @return The name of the stat as a {@code String}.
	 */
	public String getValue()
	{
		return _stat.getClass().getSimpleName();
	}
	
	/**
	 * Initializes a new {@code BaseStat} instance.<br>
	 * This constructor assigns the provided function to the internal field.
	 * @param s The {@code IBaseStatFunction} used to calculate the stat value.
	 */
	private BaseStat(IBaseStatFunction s)
	{
		_stat = s;
	}
	
	/**
	 * Calculates the bonus value for a specific stat.<br>
	 * This method uses the {@code Creature} object to determine the result.<br>
	 * It returns a default value of {@code 1} if the actor is {@code null}.
	 * @param actor The {@code Creature} used to calculate the bonus.
	 * @return The calculated bonus as a {@code double}.
	 */
	public double calcBonus(Creature actor)
	{
		if (actor != null)
		{
			return _stat.calcBonus(actor);
		}
		
		return 1;
	}
	
	/**
	 * Converts a string name into its corresponding {@code BaseStat} enum value.<br>
	 * This method searches through all available stats to find a match.<br>
	 * It is case-insensitive when comparing the provided name.
	 * @param name The name of the stat as it appears in the XML configuration.
	 * @return The matching {@code BaseStat} constant.
	 * @throws NoSuchElementException If no matching stat name is found.
	 */
	public static BaseStat valueOfXml(String name)
	{
		final String internName = name.intern();
		for (BaseStat s : values())
		{
			if (s.getValue().equalsIgnoreCase(internName))
			{
				return s;
			}
		}
		
		throw new NoSuchElementException("Unknown name '" + internName + "' for enum BaseStats");
	}
	
	protected static class STR implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return STRbonus[actor.getSTR()];
		}
	}
	
	protected static class INT implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return INTbonus[actor.getINT()];
		}
	}
	
	protected static class DEX implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return DEXbonus[actor.getDEX()];
		}
	}
	
	protected static class WIT implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return WITbonus[actor.getWIT()];
		}
	}
	
	protected static class CON implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return CONbonus[actor.getCON()];
		}
	}
	
	protected static class MEN implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return MENbonus[actor.getMEN()];
		}
	}
	
	protected static class NONE implements IBaseStatFunction
	{
		@Override
		public double calcBonus(Creature actor)
		{
			return 1f;
		}
	}
	
	static
	{
		final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setValidating(false);
		factory.setIgnoringComments(true);
		final File file = new File(ServerConfig.DATAPACK_ROOT, "data/stats/statBonus.xml");
		Document document = null;
		
		if (file.exists())
		{
			try
			{
				document = factory.newDocumentBuilder().parse(file);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "[BaseStats] Could not parse file: " + e.getMessage(), e);
			}
			
			if (document != null)
			{
				String statName;
				int val;
				double bonus;
				NamedNodeMap attrs;
				for (Node list = document.getFirstChild(); list != null; list = list.getNextSibling())
				{
					if ("list".equalsIgnoreCase(list.getNodeName()))
					{
						for (Node stat = list.getFirstChild(); stat != null; stat = stat.getNextSibling())
						{
							statName = stat.getNodeName();
							for (Node value = stat.getFirstChild(); value != null; value = value.getNextSibling())
							{
								if ("stat".equalsIgnoreCase(value.getNodeName()))
								{
									attrs = value.getAttributes();
									try
									{
										val = Integer.parseInt(attrs.getNamedItem("value").getNodeValue());
										bonus = Double.parseDouble(attrs.getNamedItem("bonus").getNodeValue());
									}
									catch (Exception e)
									{
										LOGGER.severe("[BaseStats] Invalid stats value: " + value.getNodeValue() + ", skipping");
										continue;
									}
									
									if ("STR".equalsIgnoreCase(statName))
									{
										STRbonus[val] = bonus;
									}
									else if ("INT".equalsIgnoreCase(statName))
									{
										INTbonus[val] = bonus;
									}
									else if ("DEX".equalsIgnoreCase(statName))
									{
										DEXbonus[val] = bonus;
									}
									else if ("WIT".equalsIgnoreCase(statName))
									{
										WITbonus[val] = bonus;
									}
									else if ("CON".equalsIgnoreCase(statName))
									{
										CONbonus[val] = bonus;
									}
									else if ("MEN".equalsIgnoreCase(statName))
									{
										MENbonus[val] = bonus;
									}
									else
									{
										LOGGER.severe("[BaseStats] Invalid stats name: " + statName + ", skipping");
									}
								}
							}
						}
					}
				}
			}
		}
		else
		{
			throw new Error("[BaseStats] File not found: " + file.getName());
		}
	}
}
