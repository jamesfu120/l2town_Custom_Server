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
package org.l2jmobius.gameserver.network.serverpackets.augmentation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.AugmentationData;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.options.Augmentation;
import org.l2jmobius.gameserver.mechanics.options.OptionDataCategory;
import org.l2jmobius.gameserver.mechanics.options.OptionDataGroup;
import org.l2jmobius.gameserver.mechanics.options.Options;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This class represents a list of {@code Augmentation} objects and their associated probabilities.<br>
 * It is used to send augmentation data from the server to the client for proper rendering.
 * @author Mobius
 */
public class VariationProbList extends ServerPacket
{
	private final int _refineryId;
	private final Item _targetItem;
	private final Map<Options, Double> _options1 = new TreeMap<>(Comparator.comparingInt(Options::getId));
	private final Map<Options, Double> _options2 = new TreeMap<>(Comparator.comparingInt(Options::getId));
	private final Map<Options, Double> _options3 = new TreeMap<>(Comparator.comparingInt(Options::getId));
	
	/**
	 * Creates a new {@code VariationProbList} for a specific refinery and item.<br>
	 * This constructor populates the option probabilities from the augmentation data.
	 * @param refineryId The unique identifier of the refinery.
	 * @param targetItem The {@code Item} being processed by the refinery.
	 */
	public VariationProbList(int refineryId, Item targetItem)
	{
		_refineryId = refineryId;
		_targetItem = targetItem;
		
		final Augmentation augmentation = AugmentationData.getInstance().getAugmentation(_refineryId, targetItem);
		final OptionDataGroup[] groups = augmentation.getOptionDataGroup();
		addOptions(_options1, groups[0]);
		addOptions(_options2, groups[1]);
		addOptions(_options3, groups[2]);
	}
	
	/**
	 * Adds the options of a group with their real chance: the category is rolled first, then the option within it.<br>
	 * Categories of other items are never rolled, so they are skipped and the rest share the full chance.
	 * @param options The map to fill with the options and their chance in percent.
	 * @param group The {@code OptionDataGroup} to read, it can be {@code null}.
	 */
	private void addOptions(Map<Options, Double> options, OptionDataGroup group)
	{
		if (group == null)
		{
			return;
		}
		
		final List<OptionDataCategory> categories = new ArrayList<>();
		double totalChance = 0;
		for (OptionDataCategory category : group.getCategories())
		{
			if (category.getItemIds().isEmpty() || category.getItemIds().contains(_targetItem.getId()))
			{
				categories.add(category);
				totalChance += category.getChance();
			}
		}
		
		for (OptionDataCategory category : categories)
		{
			if (category.isEmptyCategory())
			{
				continue;
			}
			
			for (Entry<Options, Double> entry : category.getOptions().entrySet())
			{
				options.merge(entry.getKey(), (entry.getValue() * category.getChance()) / totalChance, Double::sum);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_VARIATION_PROB_LIST.writeId(this, buffer);
		buffer.writeInt(_refineryId);
		buffer.writeInt(_targetItem.getId());
		
		// With 0 values the output is doubled at each checked augmented item.
		buffer.writeInt(1); // CurrentPage
		buffer.writeInt(1); // MaxPage
		
		buffer.writeInt(_options1.size() + _options2.size() + _options3.size());
		for (Entry<Options, Double> entry : _options1.entrySet())
		{
			buffer.writeInt(1);
			buffer.writeInt(entry.getKey().getId());
			buffer.writeLong((long) (entry.getValue() * 1000000));
		}
		
		for (Entry<Options, Double> entry : _options2.entrySet())
		{
			buffer.writeInt(2);
			buffer.writeInt(entry.getKey().getId());
			buffer.writeLong((long) (entry.getValue() * 1000000));
		}
		
		for (Entry<Options, Double> entry : _options3.entrySet())
		{
			buffer.writeInt(3);
			buffer.writeInt(entry.getKey().getId());
			buffer.writeLong((long) (entry.getValue() * 1000000));
		}
	}
}
