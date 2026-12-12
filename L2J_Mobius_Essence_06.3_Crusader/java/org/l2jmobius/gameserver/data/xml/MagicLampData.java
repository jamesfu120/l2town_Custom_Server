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

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.MagicLampConfig;
import org.l2jmobius.gameserver.data.holders.GreaterMagicLampHolder;
import org.l2jmobius.gameserver.data.holders.MagicLampDataHolder;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.serverpackets.magiclamp.ExMagicLampExpInfoUI;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of {@code MagicLampData} from XML files.<br>
 * It populates a {@code MagicLampDataHolder} with configuration values defined in the data files.
 * @author L2CCCP
 */
public class MagicLampData implements IXmlReader
{
	private static final List<MagicLampDataHolder> LAMPS = new ArrayList<>();
	private static final List<GreaterMagicLampHolder> GREATER_LAMPS = new ArrayList<>();
	
	/**
	 * This is the default constructor for {@code MagicLampData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected MagicLampData()
	{
		load();
	}
	
	/**
	 * Loads the magic lamp data from the configuration files.<br>
	 * This method clears existing lists and parses the {@code data/MagicLampData.xml} file.<br>
	 * It logs the total number of lamps loaded to the server console.
	 */
	@Override
	public void load()
	{
		LAMPS.clear();
		GREATER_LAMPS.clear();
		parseDatapackFile("data/MagicLampData.xml");
		LOGGER.info("MagicLampData: Loaded " + (LAMPS.size() + GREATER_LAMPS.size()) + " magic lamps.");
	}
	
	/**
	 * Parses the XML content from a file to populate lamp data.<br>
	 * It reads nodes from the {@code Document} and adds them to internal lists.
	 * @param document The {@code Document} object containing the parsed XML structure.
	 * @param file The {@code File} source used for the parsing operation.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, node ->
		{
			final String nodeName = node.getNodeName();
			if (nodeName.equalsIgnoreCase("greater_lamp_mode"))
			{
				GREATER_LAMPS.add(new GreaterMagicLampHolder(new StatSet(parseAttributes(node))));
			}
			else if (nodeName.equalsIgnoreCase("lamp"))
			{
				LAMPS.add(new MagicLampDataHolder(new StatSet(parseAttributes(node))));
			}
		}));
	}
	
	/**
	 * Adds experience to a player's magic lamp.<br>
	 * This method checks if the feature is enabled and if the player has space for more lamps.<br>
	 * It calculates the new experience based on multipliers and updates the player's data.
	 * @param player The {@code Player} receiving the experience.
	 * @param exp The base amount of experience to add.
	 * @param rateModifiers Whether to apply additional rate modifiers to the calculation.
	 */
	public void addLampExp(Player player, double exp, boolean rateModifiers)
	{
		if (MagicLampConfig.ENABLE_MAGIC_LAMP)
		{
			final int lampCount = player.getLampCount();
			if (lampCount < player.getMaxLampCount())
			{
				final int lampExp = (int) ((exp * player.getStat().getExpBonusMultiplier()) * (rateModifiers ? MagicLampConfig.MAGIC_LAMP_CHARGE_RATE * player.getStat().getMul(Stat.MAGIC_LAMP_EXP_RATE, 1) : 1));
				int calc = lampExp + player.getLampExp();
				if (calc > MagicLampConfig.MAGIC_LAMP_MAX_LEVEL_EXP)
				{
					calc %= MagicLampConfig.MAGIC_LAMP_MAX_LEVEL_EXP;
					player.setLampCount(lampCount + 1);
				}
				
				player.setLampExp(calc);
				player.sendPacket(new ExMagicLampExpInfoUI(player));
			}
		}
	}
	
	/**
	 * Retrieves the list of all magic lamps.<br>
	 * This method returns the internal collection of {@code MagicLampDataHolder} objects.
	 * @return a {@code List} containing all loaded {@code MagicLampDataHolder} instances.
	 */
	public List<MagicLampDataHolder> getLamps()
	{
		return LAMPS;
	}
	
	/**
	 * Retrieves the list of all greater magic lamps.<br>
	 * This method returns the internal collection of {@code GreaterMagicLampHolder} objects.
	 * @return a {@code List} containing all {@code GreaterMagicLampHolder} instances.
	 */
	public List<GreaterMagicLampHolder> getGreaterLamps()
	{
		return GREATER_LAMPS;
	}
	
	/**
	 * Retrieves the global instance of {@code MagicLampData}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access shared lamp data throughout the server.
	 * @return The single instance of {@code MagicLampData}.
	 */
	public static MagicLampData getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final MagicLampData INSTANCE = new MagicLampData();
	}
}
