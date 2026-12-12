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

import org.l2jmobius.gameserver.data.holders.ArmorSet;
import org.l2jmobius.gameserver.data.xml.ArmorSetData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.mechanics.stats.IStatFunction;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class serves as a base implementation for finalising {@code Stat} calculations.<br>
 * It provides the foundation for applying final modifications to various character statistics.
 * @author UnAfraid, Mobius
 */
public class BaseStatFinalizer implements IStatFunction
{
	@Override
	public double calc(Creature creature, OptionalDouble base, Stat stat)
	{
		throwIfPresent(base);
		
		// Apply template value.
		double baseValue = creature.getTemplate().getBaseValue(stat, 0);
		
		// Should not apply armor set and henna bonus to summons.
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			
			// Armor set calculation.
			final Item chest = player.getChestArmorInstance();
			if (chest != null)
			{
				final ArmorSet set = ArmorSetData.getInstance().getSet(chest.getId());
				if ((set != null) && set.containAll(player))
				{
					switch (stat)
					{
						case STAT_STR:
						{
							baseValue += set.getSTR();
							break;
						}
						case STAT_CON:
						{
							baseValue += set.getCON();
							break;
						}
						case STAT_DEX:
						{
							baseValue += set.getDEX();
							break;
						}
						case STAT_INT:
						{
							baseValue += set.getINT();
							break;
						}
						case STAT_WIT:
						{
							baseValue += set.getWIT();
							break;
						}
						case STAT_MEN:
						{
							baseValue += set.getMEN();
							break;
						}
						default:
						{
							break;
						}
					}
				}
			}
			
			// Henna calculation.
			final HennaList hennas = player.getHennaList();
			switch (stat)
			{
				case STAT_STR:
				{
					baseValue += hennas.getStatSTR();
					break;
				}
				case STAT_CON:
				{
					baseValue += hennas.getStatCON();
					break;
				}
				case STAT_DEX:
				{
					baseValue += hennas.getStatDEX();
					break;
				}
				case STAT_INT:
				{
					baseValue += hennas.getStatINT();
					break;
				}
				case STAT_WIT:
				{
					baseValue += hennas.getStatWIT();
					break;
				}
				case STAT_MEN:
				{
					baseValue += hennas.getStatMEN();
					break;
				}
				default:
				{
					break;
				}
			}
		}
		
		return validateValue(creature, Stat.defaultValue(creature, stat, baseValue), 1, BaseStat.MAX_STAT_VALUE - 1);
	}
}
