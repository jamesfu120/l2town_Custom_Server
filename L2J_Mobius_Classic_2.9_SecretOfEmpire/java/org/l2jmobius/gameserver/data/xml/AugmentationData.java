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
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.options.Augmentation;
import org.l2jmobius.gameserver.mechanics.options.AugmentationFee;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.mechanics.options.AugmentationWeaponType;
import org.l2jmobius.gameserver.mechanics.options.OptionDataCategory;
import org.l2jmobius.gameserver.mechanics.options.OptionDataGroup;
import org.l2jmobius.gameserver.mechanics.options.Options;

/**
 * This class handles the loading and storage of {@code Augmentation} data from XML files.<br>
 * It provides a structured way to manage game mechanics related to item augmentations.
 * @author Mobius
 */
public class AugmentationData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(AugmentationData.class.getSimpleName());
	
	private final Map<Integer, Augmentation> _augmentations = new ConcurrentHashMap<>();
	private final Map<Integer, Map<Integer, AugmentationFee>> _fees = new ConcurrentHashMap<>();
	
	protected AugmentationData()
	{
		load();
	}
	
	@Override
	public void load()
	{
		_augmentations.clear();
		_fees.clear();
		parseDatapackFile("data/stats/augmentation/Augmentations.xml");
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + _augmentations.size() + " augmentations.");
		LOGGER.info(simpleName + ": Loaded " + _fees.size() + " fees.");
	}
	
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode ->
		{
			forEach(listNode, "augmentations", augmentationsNode -> forEach(augmentationsNode, "augmentation", augmentationNode ->
			{
				final Integer mineralId = parseInteger(augmentationNode.getAttributes(), "mineralId");
				if (ItemData.getInstance().getTemplate(mineralId) == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": Could not find mineral item with id " + mineralId + ".");
				}
				
				final Augmentation augmentation = new Augmentation(mineralId);
				
				forEach(augmentationNode, "optionGroup", groupNode ->
				{
					final NamedNodeMap groupAttrs = groupNode.getAttributes();
					final AugmentationWeaponType weaponType = AugmentationWeaponType.valueOf(parseString(groupAttrs, "weaponType").toUpperCase());
					final int order = parseInteger(groupAttrs, "order");
					final List<OptionDataCategory> categories = new ArrayList<>();
					forEach(groupNode, "optionCategory", categoryNode ->
					{
						final double categoryChance = parseDouble(categoryNode.getAttributes(), "chance");
						final Map<Options, Double> optionChances = new HashMap<>();
						forEach(categoryNode, "option", optionNode ->
						{
							final NamedNodeMap optionAttrs = optionNode.getAttributes();
							final int optionId = parseInteger(optionAttrs, "id");
							final Options options = OptionData.getInstance().getOptions(optionId);
							if (options == null)
							{
								LOGGER.warning(getClass().getSimpleName() + ": Missing option " + optionId + " for mineral " + mineralId + ".");
								return;
							}
							
							optionChances.put(options, parseDouble(optionAttrs, "chance"));
						});
						forEach(categoryNode, "optionRange", rangeNode ->
						{
							final NamedNodeMap rangeAttrs = rangeNode.getAttributes();
							final Double optionChance = parseDouble(rangeAttrs, "chance");
							final int fromId = parseInteger(rangeAttrs, "from");
							final int toId = parseInteger(rangeAttrs, "to");
							for (int optionId = fromId; optionId <= toId; optionId++)
							{
								final Options options = OptionData.getInstance().getOptions(optionId);
								if (options == null)
								{
									LOGGER.warning(getClass().getSimpleName() + ": Missing option " + optionId + " for mineral " + mineralId + ".");
									return;
								}
								
								optionChances.put(options, optionChance);
							}
						});
						
						categories.add(new OptionDataCategory(optionChances, categoryChance));
					});
					
					augmentation.setEffectGroup(weaponType, order, new OptionDataGroup(categories));
				});
				
				_augmentations.put(mineralId, augmentation);
			}));
			
			final Map<Integer, List<Integer>> itemGroups = new HashMap<>();
			forEach(listNode, "itemGroups", itemGroupsNode -> forEach(itemGroupsNode, "itemGroup", itemGroupNode ->
			{
				final Integer groupId = parseInteger(itemGroupNode.getAttributes(), "id");
				final List<Integer> groupItemIds = new ArrayList<>();
				forEach(itemGroupNode, "item", itemNode ->
				{
					final Integer groupItemId = parseInteger(itemNode.getAttributes(), "id");
					if (ItemData.getInstance().getTemplate(groupItemId) == null)
					{
						LOGGER.warning(getClass().getSimpleName() + ": Could not find item with id " + groupItemId + ".");
					}
					
					groupItemIds.add(groupItemId);
				});
				
				itemGroups.put(groupId, groupItemIds);
			}));
			
			forEach(listNode, "fees", feesNode -> forEach(feesNode, "fee", feeNode ->
			{
				final NamedNodeMap feeAttrs = feeNode.getAttributes();
				final List<Integer> groupItemIds = itemGroups.get(parseInteger(feeAttrs, "itemGroup"));
				final int feeItemId = parseInteger(feeAttrs, "itemId");
				final int feeItemCount = parseInteger(feeAttrs, "itemCount");
				final int cancelFee = parseInteger(feeAttrs, "cancelFee");
				if (ItemData.getInstance().getTemplate(feeItemId) == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": Could not find item with id " + feeItemId + ".");
				}
				
				final AugmentationFee fee = new AugmentationFee(feeItemId, feeItemCount, cancelFee);
				final Map<Integer, AugmentationFee> mineralFees = new HashMap<>();
				forEach(feeNode, "mineral", mineralNode ->
				{
					mineralFees.put(parseInteger(mineralNode.getAttributes(), "id"), fee);
				});
				forEach(feeNode, "mineralRange", rangeNode ->
				{
					final NamedNodeMap rangeAttrs = rangeNode.getAttributes();
					final int fromId = parseInteger(rangeAttrs, "from");
					final int toId = parseInteger(rangeAttrs, "to");
					for (int id = fromId; id <= toId; id++)
					{
						mineralFees.put(id, fee);
					}
				});
				
				if (groupItemIds == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": Missing item group for fee item " + feeItemId + ".");
					return;
				}
				
				for (Integer groupItemId : groupItemIds)
				{
					_fees.computeIfAbsent(groupItemId, k -> new HashMap<>()).putAll(mineralFees);
				}
			}));
		});
	}
	
	/**
	 * Returns the number of loaded augmentation templates.
	 * @return The augmentation template count.
	 */
	public int getAugmentationCount()
	{
		return _augmentations.size();
	}
	
	/**
	 * Returns the number of items with fee data.
	 * @return The fee entry count.
	 */
	public int getFeeCount()
	{
		return _fees.size();
	}
	
	/**
	 * Rolls a random augmentation for the given item.<br>
	 * The weapon discipline is taken from the item, magic weapons roll the mage group.
	 * @param augmentation The augmentation template to roll from.
	 * @param targetItem The item being augmented.
	 * @return A new {@code AugmentationInstance}, or {@code null} when either option slot rolls nothing.
	 */
	public AugmentationInstance generateRandomAugmentation(Augmentation augmentation, Item targetItem)
	{
		final AugmentationWeaponType weaponType = ((targetItem.getWeaponItem() != null) && targetItem.getWeaponItem().isMagicWeapon()) ? AugmentationWeaponType.MAGE : AugmentationWeaponType.WARRIOR;
		return generateRandomAugmentation(augmentation, weaponType);
	}
	
	/**
	 * Rolls a random augmentation for the given weapon discipline.
	 * @param augmentation The augmentation template to roll from.
	 * @param weaponType The weapon discipline to roll for.
	 * @return A new {@code AugmentationInstance}, or {@code null} when either option slot rolls nothing.
	 */
	private AugmentationInstance generateRandomAugmentation(Augmentation augmentation, AugmentationWeaponType weaponType)
	{
		final Options option1 = augmentation.getRandomEffect(weaponType, 0);
		final Options option2 = augmentation.getRandomEffect(weaponType, 1);
		return ((option1 != null) && (option2 != null)) ? new AugmentationInstance(augmentation.getMineralId(), option1, option2) : null;
	}
	
	/**
	 * Returns the augmentation template of the given mineral.
	 * @param mineralId The item id of the mineral.
	 * @return The augmentation template, or {@code null} when none is loaded.
	 */
	public Augmentation getAugmentation(int mineralId)
	{
		return _augmentations.get(mineralId);
	}
	
	/**
	 * Returns the fee for augmenting the given item with the given mineral.
	 * @param itemId The id of the item being augmented.
	 * @param mineralId The item id of the mineral.
	 * @return The fee entry, or {@code null} when none is loaded.
	 */
	public AugmentationFee getFee(int itemId, int mineralId)
	{
		return _fees.getOrDefault(itemId, Collections.emptyMap()).get(mineralId);
	}
	
	/**
	 * Returns the cost of removing an augmentation from the given item.<br>
	 * When the mineral has no fee entry, the first fee of the item is used as a fallback.
	 * @param itemId The id of the augmented item.
	 * @param mineralId The item id of the mineral used.
	 * @return The cancellation cost, or -1 when no fee data exists.
	 */
	public long getCancelFee(int itemId, int mineralId)
	{
		final Map<Integer, AugmentationFee> mineralFees = _fees.get(itemId);
		if (mineralFees == null)
		{
			return -1;
		}
		
		AugmentationFee fee = mineralFees.get(mineralId);
		if (fee == null)
		{
			// Happens when the data is pre-rework or the augmentation was manually given.
			LOGGER.warning(getClass().getSimpleName() + ": Cancellation fee not found for item [" + itemId + "] and mineral [" + mineralId + "]");
			if (mineralFees.isEmpty())
			{
				return -1;
			}
			
			fee = mineralFees.values().iterator().next();
		}
		
		return fee.getCancelFee();
	}
	
	/**
	 * Checks whether the given item has any fee data.
	 * @param itemId The id of the item to check.
	 * @return {@code true} when at least one fee entry exists.
	 */
	public boolean hasFeeData(int itemId)
	{
		final Map<Integer, AugmentationFee> mineralFees = _fees.get(itemId);
		return (mineralFees != null) && !mineralFees.isEmpty();
	}
	
	public static AugmentationData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final AugmentationData INSTANCE = new AugmentationData();
	}
}
