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
package org.l2jmobius.gameserver.mechanics.stats.finalizers;

/**
 * Defines the types of mathematical operations used to calculate final statistics.<br>
 * This enum helps determine how different modifiers are applied to a base value.
 * @author Zealar
 */
public enum StatFunction
{
	ADD("Add", 30),
	DIV("Div", 20),
	ENCHANT("Enchant", 0),
	ENCHANTHP("EnchantHp", 40),
	MUL("Mul", 20),
	SET("Set", 0),
	SUB("Sub", 30);
	
	private final String _name;
	private final int _order;
	
	/**
	 * Creates a new instance of the {@code StatFunction} enum.<br>
	 * This constructor sets the display name and processing priority.
	 * @param name The string used to identify the function.
	 * @param order The integer value determining the execution sequence.
	 */
	StatFunction(String name, int order)
	{
		_name = name;
		_order = order;
	}
	
	/**
	 * Returns the display name of the {@code StatFunction}.<br>
	 * This is used to identify the function type.
	 * @return The string representation of the name.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the execution priority of this {@code StatFunction}.<br>
	 * Lower values are processed before higher values.
	 * @return The integer order value.
	 */
	public int getOrder()
	{
		return _order;
	}
}
