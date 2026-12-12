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
package handlers.skill.effects;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Chest;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the logic for opening a {@code Chest} object.<br>
 * This class manages the interaction between a {@code Creature} and a chest instance.
 * @author Adry_85, Mobius
 */
public class OpenChest extends AbstractEffect
{
	// @formatter:off
	// Unlock (27) success cap by skill level, starting at level 1.
	// private static final int[] UNLOCK_CAPS =
	// {
	// 98, 84, 99, 84, 88, 90, 89, 88, 86, 90, 87, 89, 89, 89, 89
	// };

	// Key of treasure box (2229) factors a, b, c of (a * x^2 - b * x + c) by key level 1-7, x being the chest levels above the key range; level 8 always opens.
	private static final double[][] BOX_KEY_FACTORS =
	{
		{ 0.0002, 0.0264, 0.7695 },
		{ 0.0003, 0.0279, 0.7568 },
		{ 0.0003, 0.0269, 0.7334 },
		{ 0.0003, 0.0284, 0.8034 },
		{ 0.0005, 0.0356, 0.9065 },
		{ 0.0009, 0.0373, 0.8572 },
		{ 0.0043, 0.0671, 0.9593 }
	};
	// @formatter:on
	
	// Retail treasureMaxDropChance: the share of the computed chance that really opens the chest.
	private static final int TREASURE_MAX_DROP_CHANCE = 10;
	
	/**
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public OpenChest(StatSet params)
	{
	}
	
	/**
	 * Checks if this effect happens immediately.<br>
	 * This method returns {@code true} for instant effects.
	 * @return {@code true} if the effect is instant, otherwise {@code false}.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Handles the logic when an effect starts on a chest.<br>
	 * This method checks if the target is a valid {@code Chest} and determines if it can be opened.<br>
	 * It calculates success chances based on the {@code Skill} used and handles rewards or failures.
	 * @param effector The {@code Creature} who triggered the effect.
	 * @param effected The {@code Creature} (or object) receiving the effect.
	 * @param skill The {@code Skill} that was cast to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!(effected instanceof Chest))
		{
			return;
		}
		
		final Player player = effector.asPlayer();
		final Chest chest = (Chest) effected;
		if (chest.isDead() || (player.getInstanceId() != chest.getInstanceId()))
		{
			return;
		}
		
		final int playerLevel = player.getLevel();
		final int chestLevel = chest.getLevel();
		final int levelDiff = Math.abs(chestLevel - playerLevel);
		final int skillLevel = skill.getLevel();
		int successChance;
		switch (skill.getId())
		{
			case 27: // Unlock
			{
				final int levelsAbove = (chestLevel - (skillLevel * 4)) + ((playerLevel <= 77) ? 22 : 21);
				successChance = 100 - (levelDiff * ((levelsAbove <= 0) ? 3 : 6));
				break;
			}
			case 2065: // Key of box
			{
				successChance = Math.min(60, 60 - (chestLevel - ((skillLevel - 1) * 15)));
				break;
			}
			case 22271:
			{
				successChance = 100 - (levelDiff * 3);
				break;
			}
			case 2229: // Key of treasure box
			{
				final int levelsAbove = chestLevel - (19 + ((skillLevel - 1) * 10));
				if ((skillLevel > BOX_KEY_FACTORS.length) || (levelsAbove <= 0))
				{
					successChance = 100;
				}
				else
				{
					final double[] factors = BOX_KEY_FACTORS[skillLevel - 1];
					successChance = (int) ((((factors[0] * levelsAbove * levelsAbove) - (factors[1] * levelsAbove)) + factors[2]) * 100);
				}
				break;
			}
			case 3155:
			{
				successChance = 90;
				break;
			}
			default:
			{
				// Other unlock skills.
				successChance = 100;
				break;
			}
		}
		
		// Nothing opens a chest more than 6 levels (5 from level 78) away from the player.
		if (((playerLevel <= 77) && (levelDiff > 6)) || ((playerLevel >= 78) && (levelDiff > 5)))
		{
			successChance = 0;
		}
		
		if (Rnd.get(100) < ((successChance * TREASURE_MAX_DROP_CHANCE) / 100))
		{
			player.broadcastSocialAction(3);
			chest.setSpecialDrop();
			chest.setMustRewardExpSp(false);
			chest.reduceCurrentHp(chest.getMaxHp(), player, skill);
		}
		else
		{
			// A failed unlock destroys the box.
			player.broadcastSocialAction(13);
			chest.deleteMe();
		}
	}
}
