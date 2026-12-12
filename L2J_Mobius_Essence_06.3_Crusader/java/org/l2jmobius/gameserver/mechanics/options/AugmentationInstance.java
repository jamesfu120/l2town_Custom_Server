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

import org.l2jmobius.gameserver.data.xml.OptionData;
import org.l2jmobius.gameserver.entity.actor.Playable;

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
	 * Both ids are resolved through {@code OptionData} and unresolved ids are kept as {@code null}.
	 * @param mineralId The item id of the mineral used.
	 * @param option1Id The id of the first option.
	 * @param option2Id The id of the second option.
	 */
	public AugmentationInstance(int mineralId, int option1Id, int option2Id)
	{
		_mineralId = mineralId;
		_option1 = OptionData.getInstance().getOptions(option1Id);
		_option2 = OptionData.getInstance().getOptions(option2Id);
	}
	
	/**
	 * Creates an augmentation from already resolved options.
	 * @param mineralId The item id of the mineral used.
	 * @param op1 The first option, may be {@code null}.
	 * @param op2 The second option, may be {@code null}.
	 */
	public AugmentationInstance(int mineralId, Options op1, Options op2)
	{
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
	 * @return The first option id, or -1 when absent.
	 */
	public int getOption1Id()
	{
		return _option1 == null ? -1 : _option1.getId();
	}
	
	/**
	 * Returns the id of the second granted option.
	 * @return The second option id, or -1 when absent.
	 */
	public int getOption2Id()
	{
		return _option2 == null ? -1 : _option2.getId();
	}
	
	/**
	 * Applies the bonuses of every present option to the given playable.
	 * @param playable The playable receiving the bonuses.
	 */
	public void applyBonus(Playable playable)
	{
		if (_option1 != null)
		{
			_option1.apply(playable);
		}
		
		if (_option2 != null)
		{
			_option2.apply(playable);
		}
	}
	
	/**
	 * Removes the bonuses of every present option from the given playable.
	 * @param playable The playable losing the bonuses.
	 */
	public void removeBonus(Playable playable)
	{
		if (_option1 != null)
		{
			_option1.remove(playable);
		}
		
		if (_option2 != null)
		{
			_option2.remove(playable);
		}
	}
}
