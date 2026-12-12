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
import java.util.List;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Loads the museum statue pedestals from Statues.xml.
 * @author Mobius
 */
public class StatueData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(StatueData.class.getName());
	
	private List<StatueHolder> _statues = Collections.emptyList();
	
	protected StatueData()
	{
		load();
	}
	
	@Override
	public synchronized void load()
	{
		final List<StatueHolder> statues = new ArrayList<>();
		_statues = statues;
		parseDatapackFile("data/Statues.xml");
		_statues = Collections.unmodifiableList(statues);
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + statues.size() + " museum statues.");
	}
	
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if (!"list".equalsIgnoreCase(n.getNodeName()))
			{
				continue;
			}
			
			for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
			{
				if (!"statue".equalsIgnoreCase(d.getNodeName()))
				{
					continue;
				}
				
				final NamedNodeMap attrs = d.getAttributes();
				final StatSet set = new StatSet();
				for (int i = 0; i < attrs.getLength(); i++)
				{
					final Node att = attrs.item(i);
					set.set(att.getNodeName(), att.getNodeValue());
				}
				
				final StatisticType type = StatisticType.getById(set.getInt("stat"));
				if (type == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": Unknown statistic " + set.getInt("stat") + " for statue " + set.getInt("id") + ".");
					continue;
				}
				
				_statues.add(new StatueHolder(set.getInt("id"), type, set.getInt("param", 0), set.getInt("x"), set.getInt("y"), set.getInt("z"), set.getInt("heading", 0), set.getInt("social", 3)));
			}
		}
	}
	
	public List<StatueHolder> getStatues()
	{
		return _statues;
	}
	
	public static StatueData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final StatueData INSTANCE = new StatueData();
	}
}
