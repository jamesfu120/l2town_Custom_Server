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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for applying a healing effect based on a percentage.<br>
 * It calculates and applies health restoration to a {@code Creature} based on its current maximum health.
 * @author UnAfraid, JankisLT
 */
public class HealPercent extends AbstractEffect
{
	private final double _power;
	
	/**
	 * Creates a new {@code HealPercent} effect.<br>
	 * This constructor initializes the healing power from a {@code StatSet}.<br>
	 * It ensures that the {@code power} value is used instead of an {@code amount} value.
	 * @param params The {@code StatSet} containing the effect configuration.
	 */
	public HealPercent(StatSet params)
	{
		_power = params.getDouble("power", 0);
		
		if (params.contains("amount"))
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " should use power instead of amount.");
		}
	}
	
	/**
	 * Returns the type of effect associated with this instance.<br>
	 * This method identifies the effect as a healing action.
	 * @return the {@code EffectType} for this effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.HEAL;
	}
	
	/**
	 * Checks if the effect is applied instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect happens immediately.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Applies the heal effect to a target creature immediately.<br>
	 * This method calculates the healing amount based on the power of this effect.<br>
	 * It also accounts for potion bonuses and specific character stats.<br>
	 * If the result is negative, it applies damage instead.
	 * @param effector The {@code Creature} who performs the action.
	 * @param effected The {@code Creature} who receives the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} used to trigger this effect, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isDead() || effected.isDoor() || effected.isHpBlocked() || effected.isRaid())
		{
			return;
		}
		
		double amount = 0;
		final double power = _power;
		final boolean full = (power == 100.0);
		
		final long maxHp = effected.getMaxHp();
		amount = full ? maxHp : (maxHp * power) / 100.0;
		if ((item != null) && (item.isPotion() || item.isElixir()))
		{
			// Potion Mastery raises the percent, some debuffs lower it or the flat bonus, but a potion never deals damage.
			amount = Math.max(0, (amount * Math.max(0, 1 + (effected.getStat().getValue(Stat.ADDITIONAL_POTION_HP_PER, 0) / 100))) + effected.getStat().getValue(Stat.ADDITIONAL_POTION_HP, 0));
		}
		
		if (amount > 0)
		{
			final double healEffectVal = effected.getStat().getValue(Stat.HEAL_EFFECT, 1);
			if (healEffectVal > 1)
			{
				amount *= healEffectVal;
			}
			
			final double healEffectAddVal = effected.getStat().getValue(Stat.HEAL_EFFECT_ADD, 0);
			if (healEffectAddVal > 0)
			{
				amount += healEffectAddVal;
			}
		}
		
		// Prevents overheal
		final double currentHp = effected.getCurrentHp();
		amount = Math.min(amount, Math.max(0, effected.getMaxRecoverableHp() - currentHp));
		if (amount >= 0)
		{
			if (amount != 0)
			{
				final double newHp = amount + currentHp;
				effected.setCurrentHp(newHp, false);
				effected.broadcastStatusUpdate(effector);
			}
			
			SystemMessage sm;
			if (effector.getObjectId() != effected.getObjectId())
			{
				sm = new SystemMessage(SystemMessageId.S2_HP_HAS_BEEN_RECOVERED_BY_C1);
				sm.addString(effector.getName());
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.YOU_VE_RECOVERED_S1_HP);
			}
			
			sm.addInt((int) amount);
			effected.sendPacket(sm);
		}
		else
		{
			final double damage = -amount;
			effected.reduceCurrentHp(damage, effector, skill, false, false, false, false);
			effector.sendDamageMessage(effected, skill, (int) damage, 0, false, false, false);
		}
	}
}
