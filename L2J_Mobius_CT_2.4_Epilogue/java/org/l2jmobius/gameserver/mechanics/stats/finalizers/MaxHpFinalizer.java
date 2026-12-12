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

import org.l2jmobius.gameserver.data.xml.EnchantItemHPBonusData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.stat.CreatureStat;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class calculates the final {@code maxHp} value for a creature.<br>
 * It applies various modifiers and bonuses from equipment and other sources to determine the total health capacity.
 * @author UnAfraid, Mobius
 */
public class MaxHpFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		final boolean isPlayer = creature.isPlayer();
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		if (creature.isPet())
		{
			baseValue = creature.asPet().getPetLevelData().getPetMaxHP();
		}
		else if (isPlayer)
		{
			final Player player = creature.asPlayer();
			baseValue = player.getTemplate().getBaseHpMax(player.getLevel());
		}
		
		baseValue *= creature.getCON() > 0 ? BaseStat.CON.calcBonus(creature) : 1;
		
		final CreatureStat creatureStat = creature.getStat();
		double value = (creatureStat.getMulValue(stat) * baseValue) + creatureStat.getAddValue(stat);
		
		// Add the enchanted armor HP bonus after all modifiers, matching the old ENCHANTHP function order.
		if (isPlayer)
		{
			final Inventory inv = creature.getInventory();
			if (inv != null)
			{
				for (Item item : inv.getPaperdollItems(Item::isEnchanted))
				{
					if (!item.isArmor())
					{
						continue;
					}
					
					switch (item.getTemplate().getBodyPart())
					{
						case BodyPart.CHEST:
						case BodyPart.FEET:
						case BodyPart.GLOVES:
						case BodyPart.HEAD:
						case BodyPart.LEGS:
						case BodyPart.BACK:
						case BodyPart.FULL_ARMOR:
						case BodyPart.UNDERWEAR:
						case BodyPart.L_HAND:
						case BodyPart.BELT:
						{
							value += EnchantItemHPBonusData.getInstance().getHPBonus(item);
							break;
						}
						default:
						{
							break;
						}
					}
				}
			}
		}
		
		return Math.max(value, 1);
	}
}
