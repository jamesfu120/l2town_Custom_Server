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
package org.l2jmobius.gameserver.mechanics.options;

import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Augmentation template of a single mineral.<br>
 * Holds the option groups that can be rolled for each weapon discipline.
 * @author Mobius
 */
public class Augmentation
{
	private static final Logger LOGGER = Logger.getLogger(Augmentation.class.getSimpleName());
	
	private final int _mineralId;
	private final Map<AugmentationWeaponType, OptionDataGroup[]> _effects = new EnumMap<>(AugmentationWeaponType.class);
	
	/**
	 * Creates an augmentation template for the given mineral.
	 * @param mineralId The item id of the mineral.
	 */
	public Augmentation(int mineralId)
	{
		_mineralId = mineralId;
	}
	
	/**
	 * Returns the item id of the mineral this template belongs to.
	 * @return The mineral item id.
	 */
	public int getMineralId()
	{
		return _mineralId;
	}
	
	/**
	 * Stores an option group under the given weapon discipline and slot.
	 * @param type The weapon discipline the group applies to.
	 * @param order The slot index the group occupies.
	 * @param group The option group to store.
	 */
	public void setEffectGroup(AugmentationWeaponType type, int order, OptionDataGroup group)
	{
		final OptionDataGroup[] groups = _effects.computeIfAbsent(type, k -> new OptionDataGroup[2]);
		groups[order] = group;
	}
	
	/**
	 * Rolls a random option from the group stored under the given weapon discipline and slot.
	 * @param type The weapon discipline to roll for.
	 * @param order The slot index to roll from.
	 * @return A randomly selected {@code Options} entry, or {@code null} when no group is stored.
	 */
	public Options getRandomEffect(AugmentationWeaponType type, int order)
	{
		final OptionDataGroup[] groups = _effects.get(type);
		if ((groups == null) || (groups[order] == null))
		{
			LOGGER.warning("Missing effect group for type " + type + " order " + order + ".");
			return null;
		}
		
		return groups[order].getRandomEffect();
	}
}
