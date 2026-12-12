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
package org.l2jmobius.gameserver.mechanics.stats.functions;

import java.lang.reflect.Constructor;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.conditions.Condition;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class serves as a base template for defining various functions.<br>
 * It provides a structured way to handle logic within the stats system.
 * @author mkizub, Zoey76
 */
public class FuncTemplate
{
	private static final Logger LOG = Logger.getLogger(FuncTemplate.class.getName());
	
	private final Condition _attachCond;
	private final Condition _applyCond;
	private final Constructor<?> _constructor;
	private final Stat _stat;
	private final int _order;
	private final double _value;
	
	/**
	 * Creates a new instance of a {@code FuncTemplate}.<br>
	 * This constructor initializes the function with specific conditions, stats, and values.<br>
	 * It also determines the correct class to load based on the provided name.
	 * @param attachCond The condition required to attach this template.
	 * @param applyCond The condition required to apply this template.
	 * @param functionName The name of the function used to identify the class.
	 * @param order The priority order for this function.
	 * @param stat The {@code Stat} type associated with this template.
	 * @param value The numerical value assigned to this template.
	 */
	public FuncTemplate(Condition attachCond, Condition applyCond, String functionName, int order, Stat stat, double value)
	{
		final StatFunction function = StatFunction.valueOf(functionName.toUpperCase());
		if (order >= 0)
		{
			_order = order;
		}
		else
		{
			_order = function.getOrder();
		}
		
		_attachCond = attachCond;
		_applyCond = applyCond;
		_stat = stat;
		_value = value;
		
		try
		{
			final Class<?> functionClass = Class.forName("org.l2jmobius.gameserver.mechanics.stats.functions.Func" + function.getName());
			_constructor = functionClass.getConstructor(Stat.class, // Stats to update
				Integer.TYPE, // Order of execution
				Object.class, // Owner
				Double.TYPE, // Value for function
				Condition.class // Condition
			);
		}
		catch (ClassNotFoundException | NoSuchMethodException e)
		{
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Retrieves the {@code Stat} associated with this template.
	 * @return the {@code Stat} object.
	 */
	public Stat getStat()
	{
		return _stat;
	}
	
	/**
	 * Retrieves the execution order of this template.<br>
	 * This value determines the sequence in which functions are processed.
	 * @return The integer representing the order.
	 */
	public int getOrder()
	{
		return _order;
	}
	
	/**
	 * Retrieves the numerical value associated with this template.<br>
	 * This value is used during stat calculations.
	 * @return The {@code double} value of the function.
	 */
	public double getValue()
	{
		return _value;
	}
	
	/**
	 * Retrieves the {@code AbstractFunction} associated with a specific skill.<br>
	 * This method uses the provided {@code caster}, {@code target}, and {@code skill} to find the correct function.<br>
	 * It also considers the {@code owner} object for context.
	 * @param caster The creature casting the skill.
	 * @param target The creature receiving the effect.
	 * @param skill The skill being executed.
	 * @param owner The owner of the function or effect.
	 * @return The resulting {@code AbstractFunction} object.
	 */
	public AbstractFunction getFunc(Creature caster, Creature target, Skill skill, Object owner)
	{
		return getFunc(caster, target, skill, null, owner);
	}
	
	/**
	 * Retrieves the {@code AbstractFunction} associated with an {@code Item}.<br>
	 * This method is used to determine specific logic based on a provided item.
	 * @param caster The creature performing the action.
	 * @param target The creature receiving the action.
	 * @param item The item involved in the calculation.
	 * @param owner The object that owns the function or item.
	 * @return The resulting {@code AbstractFunction} for this context.
	 */
	public AbstractFunction getFunc(Creature caster, Creature target, Item item, Object owner)
	{
		return getFunc(caster, target, null, item, owner);
	}
	
	/**
	 * Creates and returns a new {@code AbstractFunction} instance.<br>
	 * It checks if the {@code caster} meets the required attachment conditions.<br>
	 * If valid, it uses a constructor to initialize the function with provided values.
	 * @param caster The creature performing the action.
	 * @param target The creature receiving the action.
	 * @param skill The skill being used.
	 * @param item The item involved in the calculation.
	 * @param owner The object that owns the function template.
	 * @return A new {@code AbstractFunction} instance or {@code null} if conditions fail or an error occurs.
	 */
	private AbstractFunction getFunc(Creature caster, Creature target, Skill skill, Item item, Object owner)
	{
		if ((_attachCond != null) && !_attachCond.test(caster, target, skill))
		{
			return null;
		}
		
		try
		{
			return (AbstractFunction) _constructor.newInstance(_stat, _order, owner, _value, _applyCond);
		}
		catch (Exception e)
		{
			LOG.warning(FuncTemplate.class.getSimpleName() + ": " + e.getMessage());
		}
		
		return null;
	}
}
