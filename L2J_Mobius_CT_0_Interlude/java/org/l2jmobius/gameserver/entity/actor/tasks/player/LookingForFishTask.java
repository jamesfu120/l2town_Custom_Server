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
package org.l2jmobius.gameserver.entity.actor.tasks.player;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This task handles the logic for a player searching for fish.<br>
 * It manages the progression of the fishing activity for the {@code Player}.
 * @author UnAfraid
 */
public class LookingForFishTask implements Runnable
{
	private final Player _player;
	private final boolean _isNoob;
	private final boolean _isUpperGrade;
	private final int _fishGroup;
	private final double _fishGutsCheck;
	private final long _endTaskTime;
	
	/**
	 * Initializes a new task for a player looking for fish.<br>
	 * Sets up the required parameters for the fishing process.
	 * @param player The {@code Player} who will perform the action.
	 * @param startCombatTime The time in milliseconds to wait before starting.
	 * @param fishGutsCheck The probability value used for checking fish guts.
	 * @param fishGroup The group identifier for the fish being sought.
	 * @param isNoob A boolean flag indicating if the player is a beginner.
	 * @param isUpperGrade A boolean flag indicating if the fish are of upper grade.
	 */
	public LookingForFishTask(Player player, int startCombatTime, double fishGutsCheck, int fishGroup, boolean isNoob, boolean isUpperGrade)
	{
		_player = player;
		_fishGutsCheck = fishGutsCheck;
		_endTaskTime = System.currentTimeMillis() + (startCombatTime * 1000) + 10000;
		_fishGroup = fishGroup;
		_isNoob = isNoob;
		_isUpperGrade = isUpperGrade;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			if (System.currentTimeMillis() >= _endTaskTime)
			{
				_player.endFishing(false);
				return;
			}
			
			if (_fishGroup == -1)
			{
				return;
			}
			
			final int check = Rnd.get(100);
			if (_fishGutsCheck > check)
			{
				_player.stopLookingForFishTask();
				_player.startFishCombat(_isNoob, _isUpperGrade);
			}
		}
	}
}
