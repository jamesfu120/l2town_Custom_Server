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
package org.l2jmobius.gameserver.mechanics.options;

import java.util.Objects;

import org.l2jmobius.gameserver.data.xml.OptionData;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Augmentation rolled onto a specific item, holding the two granted options.
 * @author Mobius
 */
public class AugmentationInstance
{
	private final int _mineralId;
	private final Options _option1;
	private final Options _option2;
	
	/**
	 * Creates an augmentation from stored option ids.<br>
	 * Both ids are resolved through {@code OptionData}.
	 * @param mineralId The item id of the mineral used.
	 * @param option1Id The id of the first option.
	 * @param option2Id The id of the second option.
	 * @throws IllegalArgumentException When either id resolves to no option.
	 */
	public AugmentationInstance(int mineralId, int option1Id, int option2Id)
	{
		_mineralId = mineralId;
		_option1 = OptionData.getInstance().getOptions(option1Id);
		_option2 = OptionData.getInstance().getOptions(option2Id);
		if ((_option1 == null) || (_option2 == null))
		{
			throw new IllegalArgumentException("Missing option for id: " + option1Id + " or id: " + option2Id);
		}
	}
	
	/**
	 * Creates an augmentation from already resolved options.
	 * @param mineralId The item id of the mineral used.
	 * @param op1 The first option, never {@code null}.
	 * @param op2 The second option, never {@code null}.
	 */
	public AugmentationInstance(int mineralId, Options op1, Options op2)
	{
		Objects.requireNonNull(op1);
		Objects.requireNonNull(op2);
		
		_mineralId = mineralId;
		_option1 = op1;
		_option2 = op2;
	}
	
	/**
	 * Returns the item id of the mineral used for this augmentation.
	 * @return The mineral item id.
	 */
	public int getMineralId()
	{
		return _mineralId;
	}
	
	/**
	 * Returns the id of the first granted option.
	 * @return The first option id.
	 */
	public int getOption1Id()
	{
		return _option1.getId();
	}
	
	/**
	 * Returns the id of the second granted option.
	 * @return The second option id.
	 */
	public int getOption2Id()
	{
		return _option2.getId();
	}
	
	/**
	 * Applies both option bonuses to the given player.
	 * @param player The player receiving the bonuses.
	 */
	public void applyBonus(Player player)
	{
		_option1.apply(player);
		_option2.apply(player);
	}
	
	/**
	 * Removes both option bonuses from the given player.
	 * @param player The player losing the bonuses.
	 */
	public void removeBonus(Player player)
	{
		_option1.remove(player);
		_option2.remove(player);
	}
}
