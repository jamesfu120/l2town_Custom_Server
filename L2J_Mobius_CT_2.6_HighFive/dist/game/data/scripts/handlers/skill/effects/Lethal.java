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
package handlers.skill.effects;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the {@code Lethal} effect implementation.<br>
 * It defines how lethal mechanics are applied to entities within the game.
 * @author Adry_85
 */
public class Lethal extends AbstractEffect
{
	private final int _fullLethal;
	private final int _halfLethal;
	
	/**
	 * Creates a new {@code Lethal} effect.<br>
	 * This constructor initializes the effect with specific conditions and stat sets.<br>
	 * It also extracts lethal values from the provided parameters.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public Lethal(StatSet params)
	{
		_fullLethal = params.getInt("fullLethal", 0);
		_halfLethal = params.getInt("halfLethal", 0);
	}
	
	/**
	 * Checks if the effect is applied instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Handles the logic for lethal and half-kill effects when an effect starts.<br>
	 * It checks if the target can be hit by a lethal strike based on level and status.<br>
	 * The method calculates chances and applies damage or reduces health accordingly.
	 * @param effector The {@code Creature} who performed the action.
	 * @param effected The {@code Creature} who received the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effector.isPlayer() && !effector.getAccessLevel().canGiveDamage())
		{
			return;
		}
		
		if (skill.getMagicLevel() < (effected.getLevel() - 6))
		{
			return;
		}
		
		if (!effected.isLethalable() || effected.isInvul())
		{
			return;
		}
		
		final double chanceMultiplier = Formulas.calcAttributeBonus(effector, effected, skill) * Formulas.calcGeneralTraitBonus(effector, effected, skill.getTraitType(), false);
		
		// Lethal Strike
		if (Rnd.get(100) < (_fullLethal * chanceMultiplier))
		{
			// for Players CP and HP is set to 1.
			if (effected.isPlayer())
			{
				effected.notifyDamageReceived(effected.getCurrentHp() - 1, effector, skill, true, false);
				effected.setCurrentCp(1);
				effected.setCurrentHp(1);
				effected.sendPacket(SystemMessageId.LETHAL_STRIKE);
			}
			// For Monsters HP is set to 1.
			else if (effected.isMonster() || effected.isSummon())
			{
				effected.notifyDamageReceived(effected.getCurrentHp() - 1, effector, skill, true, false);
				effected.setCurrentHp(1);
			}
			
			effector.sendPacket(SystemMessageId.YOUR_LETHAL_STRIKE_WAS_SUCCESSFUL);
		}
		// Half-Kill
		else if (Rnd.get(100) < (_halfLethal * chanceMultiplier))
		{
			// for Players CP is set to 1.
			if (effected.isPlayer())
			{
				effected.setCurrentCp(1);
				effected.sendPacket(SystemMessageId.HALF_KILL);
				effected.sendPacket(SystemMessageId.YOUR_CP_WAS_DRAINED_BECAUSE_YOU_WERE_HIT_WITH_A_HALF_KILL_SKILL);
			}
			// For Monsters HP is set to 50%.
			else if (effected.isMonster() || effected.isSummon())
			{
				final double currentHp = effected.getCurrentHp();
				effected.notifyDamageReceived(currentHp * 0.5, effector, skill, true, false);
				effected.setCurrentHp(currentHp * 0.5);
			}
			
			effector.sendPacket(SystemMessageId.HALF_KILL);
		}
	}
}
