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
package org.l2jmobius.gameserver.mechanics.stats.finalizers;

import java.util.OptionalDouble;

import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.transform.Transform;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class handles the final calculation of the Magic Defense stat.<br>
 * It applies specific modifiers to determine the final value used by {@code Creature}.
 * @author UnAfraid, Mobius
 */
public class MDefenseFinalizer implements IStatFunction
{
	private static final int[] SLOTS =
	{
		Inventory.PAPERDOLL_LFINGER,
		Inventory.PAPERDOLL_RFINGER,
		Inventory.PAPERDOLL_LEAR,
		Inventory.PAPERDOLL_REAR,
		Inventory.PAPERDOLL_NECK
	};
	
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		if (creature.isDoor())
		{
			final int sealOwner = SevenSigns.getInstance().getSealOwner(SevenSigns.SEAL_STRIFE);
			if (sealOwner == SevenSigns.CABAL_DAWN)
			{
				baseValue *= FeatureConfig.ALT_SIEGE_DAWN_GATES_MDEF_MULT;
			}
			else if (sealOwner == SevenSigns.CABAL_DUSK)
			{
				baseValue *= FeatureConfig.ALT_SIEGE_DUSK_GATES_MDEF_MULT;
			}
			
			return Stat.defaultValue(creature, stat, baseValue);
		}
		
		if (creature.isPet())
		{
			baseValue = creature.asPet().getPetLevelData().getPetMDef();
		}
		
		if (creature.isRaid())
		{
			baseValue *= NpcConfig.RAID_MDEFENCE_MULTIPLIER;
		}
		
		final Inventory inv = creature.getInventory();
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			final Transform transform = player.getTransformation();
			for (int slot : SLOTS)
			{
				if (!inv.isPaperdollSlotEmpty(slot))
				{
					baseValue -= player.getTemplate().getBaseDefBySlot(transform != null ? transform.getBaseDefBySlot(player, slot) : slot);
				}
			}
		}
		else if (creature.isPet() && (inv.getPaperdollObjectId(Inventory.PAPERDOLL_NECK) != 0))
		{
			baseValue -= 13;
		}
		
		if (creature.isPlayable() && (inv != null))
		{
			baseValue += inv.getPaperdollCache().getStats(stat);
		}
		
		baseValue += calcEnchantedItemBonus(creature, stat);
		baseValue *= BaseStat.MEN.calcBonus(creature) * creature.getLevelMod();
		return validateValue(creature, Stat.defaultValue(creature, stat, baseValue), 1, Double.MAX_VALUE);
	}
}
