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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * This class manages the bonus values associated with a player's recommendation.<br>
 * It stores data related to rewards granted for referring new players to the game.
 * @author Gnacik
 */
public class RecoBonus
{
	private static final int[][] _recoBonus =
	{
		// @formatter:off
		{ 25, 50, 50, 50, 50, 50, 50, 50, 50, 50 },
		{ 16, 33, 50, 50, 50, 50, 50, 50, 50, 50 },
		{ 12, 25, 37, 50, 50, 50, 50, 50, 50, 50 },
		{ 10, 20, 30, 40, 50, 50, 50, 50, 50, 50 },
		{ 8, 16, 25, 33, 41, 50, 50, 50, 50, 50 },
		{ 7, 14, 21, 28, 35, 42, 50, 50, 50, 50 },
		{ 6, 12, 18, 25, 31, 37, 43, 50, 50, 50 },
		{ 5, 11, 16, 22, 27, 33, 38, 44, 50, 50 },
		{ 5, 10, 15, 20, 25, 30, 35, 40, 45, 50 }
		// @formatter:on
	};
	
	/**
	 * Calculates the recommendation bonus for a specific player.<br>
	 * This value depends on the player's level and current recommendation amount.<br>
	 * It returns {@code 0} if the player is offline or has no recommendations.
	 * @param player The {@code Player} object to check.
	 * @return The calculated bonus as an {@code int}.
	 */
	public static int getRecoBonus(Player player)
	{
		if (player != null)
		{
			final Recommendations recommendations = player.getRecommendations();
			if (player.isOnline() && (recommendations.getHave() != 0) && (player.getNevitHourglassTime() > 0))
			{
				final int level = player.getLevel() / 10;
				final int exp = (Math.min(100, recommendations.getHave()) - 1) / 10;
				return _recoBonus[level][exp];
			}
		}
		
		return 0;
	}
	
	/**
	 * Calculates the recommendation multiplier for a specific player.<br>
	 * This method retrieves the bonus value and converts it into a decimal multiplier.<br>
	 * The base multiplier is always {@code 1.0}.
	 * @param player The {@code Player} object to check for bonuses.
	 * @return The final calculated multiplier as a {@code double}.
	 */
	public static double getRecoMultiplier(Player player)
	{
		double multiplier = 1.0;
		final double bonus = getRecoBonus(player);
		if (bonus > 0)
		{
			multiplier += (bonus / 100);
		}
		
		return multiplier;
	}
}
