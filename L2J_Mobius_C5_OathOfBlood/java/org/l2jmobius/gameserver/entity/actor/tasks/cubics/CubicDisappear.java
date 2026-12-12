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
package org.l2jmobius.gameserver.entity.actor.tasks.cubics;

import org.l2jmobius.gameserver.entity.actor.instance.Cubic;

/**
 * Handles the logic for making a {@code Cubic} entity disappear.<br>
 * This task is executed to remove the object from the game world.
 * @author Zoey76
 */
public class CubicDisappear implements Runnable
{
	private final Cubic _cubic;
	
	/**
	 * Creates a new {@code CubicDisappear} task.<br>
	 * This constructor initializes the task with a specific {@code Cubic} object.
	 * @param cubic The {@code Cubic} instance to be processed by this task.
	 */
	public CubicDisappear(Cubic cubic)
	{
		_cubic = cubic;
	}
	
	@Override
	public void run()
	{
		if (_cubic != null)
		{
			_cubic.getOwner().getCubicList().remove(_cubic.getId());
			_cubic.getOwner().broadcastUserInfo();
		}
	}
}
