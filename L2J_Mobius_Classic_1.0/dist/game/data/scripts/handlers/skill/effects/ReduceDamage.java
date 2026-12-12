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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.events.listeners.FunctionEventListener;
import org.l2jmobius.gameserver.mechanics.events.returns.DamageReturn;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the reduction of incoming damage for a {@code Creature}.<br>
 * It listens for {@code OnCreatureDamageReceived} events to modify the final damage amount.<br>
 * The effect applies a modifier based on the character's stats or specific skill properties.
 * @author Sdw
 */
public class ReduceDamage extends AbstractEffect
{
	private final double _amount;
	
	/**
	 * Creates a new {@code ReduceDamage} effect.<br>
	 * This constructor initializes the damage reduction amount from the provided stats.
	 * @param params The {@code StatSet} containing the configuration values.
	 */
	public ReduceDamage(StatSet params)
	{
		_amount = params.getDouble("amount");
	}
	
	/**
	 * Handles the logic for reducing damage received by a creature.<br>
	 * This method ignores damage over time effects.<br>
	 * It calculates the final damage based on the defined percentage.
	 * @param event The {@code OnCreatureDamageReceived} event containing damage details.
	 * @return A new {@code DamageReturn} object with the modified damage value.
	 */
	private DamageReturn onDamageReceivedEvent(OnCreatureDamageReceived event)
	{
		// DOT effects are not taken into account.
		if (event.isDamageOverTime())
		{
			return null;
		}
		
		final double newDamage = event.getDamage() * (_amount / 100);
		
		return new DamageReturn(false, true, false, newDamage);
	}
	
	/**
	 * This method is called when the effect ends.<br>
	 * It removes the damage reduction listener from the {@code effected} creature.
	 * @param effector The creature that cast the skill.
	 * @param effected The creature that received the effect.
	 * @param skill The skill used to apply the effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.removeListenerIf(EventType.ON_CREATURE_DAMAGE_RECEIVED, listener -> listener.getOwner() == this);
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It attaches a damage listener to the {@code effected} creature.<br>
	 * The listener handles the {@code ON_CREATURE_DAMAGE_RECEIVED} event.
	 * @param effector The creature that cast the skill.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill used to trigger this effect.
	 * @param item The item used to trigger this effect, if any.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.addListener(new FunctionEventListener(effected, EventType.ON_CREATURE_DAMAGE_RECEIVED, (OnCreatureDamageReceived event) -> onDamageReceivedEvent(event), this));
	}
}
