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
package org.l2jmobius.gameserver.mechanics.stats;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.functions.AbstractFunction;

/**
 * Manages and dynamically calculates character properties such as {@code MAX_HP} or {@code REGENERATE_HP_RATE}.<br>
 * It executes a collection of mathematical functions in a specific priority order to determine the final value.<br>
 * The result is stored within an {@code Env} instance.
 */
public class Calculator
{
	/** Empty Func table definition */
	private static final AbstractFunction[] EMPTY_FUNCS = new AbstractFunction[0];
	
	/** Table of Func object */
	private AbstractFunction[] _functions;
	
	/**
	 * Creates a new instance of the {@code Calculator} class.<br>
	 * This constructor initializes the internal function table to be empty.
	 */
	public Calculator()
	{
		_functions = EMPTY_FUNCS;
	}
	
	/**
	 * Creates a new {@code Calculator} instance by copying the functions from another one.<br>
	 * This constructor clones the internal function table of the provided object.
	 * @param c The source {@code Calculator} to copy from.
	 */
	public Calculator(Calculator c)
	{
		_functions = c._functions;
	}
	
	/**
	 * Compares two {@code Calculator} objects for equality.<br>
	 * It checks if both calculators contain the same functions in the same order.<br>
	 * Returns {@code true} if they are identical or both {@code null}.
	 * @param c1 The first calculator to compare.
	 * @param c2 The second calculator to compare.
	 * @return {@code true} if the calculators are equal, otherwise {@code false}.
	 */
	public static boolean equalsCals(Calculator c1, Calculator c2)
	{
		if (c1 == c2)
		{
			return true;
		}
		
		if ((c1 == null) || (c2 == null))
		{
			return false;
		}
		
		final AbstractFunction[] funcs1 = c1._functions;
		final AbstractFunction[] funcs2 = c2._functions;
		if (funcs1 == funcs2)
		{
			return true;
		}
		
		if (funcs1.length != funcs2.length)
		{
			return false;
		}
		
		if (funcs1.length == 0)
		{
			return true;
		}
		
		for (int i = 0; i < funcs1.length; i++)
		{
			if (funcs1[i] != funcs2[i])
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Returns the total number of functions in this calculator.<br>
	 * This count represents the size of the internal {@code _functions} array.
	 * @return The number of functions currently stored.
	 */
	public int size()
	{
		return _functions.length;
	}
	
	/**
	 * Adds a new {@code AbstractFunction} to the calculator.<br>
	 * The function is inserted into the correct position based on its order.<br>
	 * This method is thread-safe.
	 * @param function The {@code AbstractFunction} to be added.
	 */
	public synchronized void addFunc(AbstractFunction function)
	{
		final AbstractFunction[] funcs = _functions;
		final AbstractFunction[] tmp = new AbstractFunction[funcs.length + 1];
		final int order = function.getOrder();
		int i;
		for (i = 0; (i < funcs.length) && (order >= funcs[i].getOrder()); i++)
		{
			tmp[i] = funcs[i];
		}
		
		tmp[i] = function;
		for (; i < funcs.length; i++)
		{
			tmp[i + 1] = funcs[i];
		}
		
		_functions = tmp;
	}
	
	/**
	 * Removes a specific function from the calculator.<br>
	 * This method updates the internal list of {@code AbstractFunction} objects.<br>
	 * If the provided function is not found, no changes are made.
	 * @param function The {@code AbstractFunction} to be removed.
	 */
	public synchronized void removeFunc(AbstractFunction function)
	{
		final AbstractFunction[] funcs = _functions;
		final AbstractFunction[] tmp = new AbstractFunction[funcs.length - 1];
		int i;
		for (i = 0; (i < (funcs.length - 1)) && (function != funcs[i]); i++)
		{
			tmp[i] = funcs[i];
		}
		
		if (i == funcs.length)
		{
			return;
		}
		
		for (i++; i < funcs.length; i++)
		{
			tmp[i - 1] = funcs[i];
		}
		
		if (tmp.length == 0)
		{
			_functions = EMPTY_FUNCS;
		}
		else
		{
			_functions = tmp;
		}
	}
	
	/**
	 * Removes all functions from the calculator that belong to a specific owner.<br>
	 * This method identifies functions where the owner matches the provided {@code owner}.<br>
	 * It removes these functions and collects their associated stats into a list.
	 * @param owner The object used to identify which functions should be removed.
	 * @return A {@code List} of {@code Stat} objects that were removed from the calculator.
	 */
	public synchronized List<Stat> removeOwner(Object owner)
	{
		final List<Stat> modifiedStats = new ArrayList<>();
		for (AbstractFunction func : _functions)
		{
			if (func.getFuncOwner() == owner)
			{
				modifiedStats.add(func.getStat());
				removeFunc(func);
			}
		}
		
		return modifiedStats;
	}
	
	/**
	 * Calculates the final value of a statistic based on various functions.<br>
	 * It applies each {@code AbstractFunction} in the calculator to the initial value.<br>
	 * The calculation considers the caster, target, and skill involved.
	 * @param caster The {@code Creature} performing the action.
	 * @param target The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} being used for the calculation.
	 * @param initVal The starting value to be modified by the functions.
	 * @return The final calculated double value.
	 */
	public double calc(Creature caster, Creature target, Skill skill, double initVal)
	{
		double value = initVal;
		for (AbstractFunction func : _functions)
		{
			value = func.calc(caster, target, skill, value);
		}
		
		return value;
	}
	
	/**
	 * Retrieves the list of functions associated with this calculator.<br>
	 * These functions are used to calculate character properties.
	 * @return an array of {@code AbstractFunction} objects.
	 */
	public AbstractFunction[] getFunctions()
	{
		return _functions;
	}
}
